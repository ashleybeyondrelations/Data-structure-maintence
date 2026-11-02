"""Read-only schema/catalog and source-usage audit; never reads account/session values."""
import ast,collections,json,re,sys
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query,ROOT
base=ROOT.parents[1]
objects=query('SELECT TABLE_NAME,TABLE_TYPE,TABLE_ROWS FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME')
registry=query('SELECT source_id,table_id,backing_table,sql_name,active,column_map,key_columns FROM c5_migration_sources')
headers=m.records('AZ1001');fields=m.records('AZ1002')
by_sql=collections.defaultdict(list)
for r in headers:
 if r['strings'][3].strip():by_sql[r['strings'][3].strip().casefold()].append({'id':r['key_text'],'description':r['strings'][1].strip(),'sqlName':r['strings'][3].strip()})
backing={r['backing_table'] for r in registry};canonical={r['sql_name'] for r in registry if r['sql_name']};names={r['TABLE_NAME'] for r in objects};usage=collections.defaultdict(list)
pattern=re.compile(r'\b(?:FROM|JOIN|INTO|UPDATE|REFERENCES|(?:CREATE|ALTER|DROP|TRUNCATE)\s+(?:TABLE|VIEW)(?:\s+IF\s+(?:NOT\s+)?EXISTS)?)\s+`?([A-Za-z_][A-Za-z_0-9]*)`?',re.I)
files=list(ROOT.rglob('*.py'))+list((base/'work').glob('*.py'))
for path in files:
 if any(v in path.parts for v in ['__pycache__','venv']):continue
 role='runtime' if path.parent.name=='erp' or path.name=='server.py' else 'test' if path.name.startswith('test_') or path.name.startswith('check_') else 'bootstrap' if path.name in ['start.py','start_mysql.py','import_data.py'] else 'migration_or_audit'
 try:tree=ast.parse(path.read_text())
 except (SyntaxError,UnicodeError):continue
 for node in ast.walk(tree):
  if not isinstance(node,ast.Constant) or not isinstance(node.value,str):continue
  for match in pattern.finditer(node.value):
   name=match[1]
   if name not in names:continue
   entry={'file':str(path.relative_to(base)),'line':node.lineno,'role':role}
   if entry not in usage[name]:usage[name].append(entry)
# Dependencies of runtime views extend usage to underlying base tables.
views={r['TABLE_NAME']:r['VIEW_DEFINITION'] for r in query('SELECT TABLE_NAME,VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE()')}
deps={name:sorted({x[1] for x in pattern.finditer(sql or '') if x[1] in names}) for name,sql in views.items()}
# MySQL view definitions qualify names as `bdk`.`table`; parse those as well.
for name,sql in views.items():deps[name]=sorted(set(deps[name])|{x for x in re.findall(r'`bdk`\.`([^`]+)`',sql or '') if x in names})
new=[];classified=collections.Counter()
for obj in objects:
 name=obj['TABLE_NAME'];definition=by_sql.get(name.casefold(),[])
 alias=re.fullmatch(r'erp_([a-z0-9]{6})',name)
 if definition:kind='catalog_named'
 elif name in backing:kind='mapped_native_backing'
 elif name in canonical:kind='mapped_canonical_projection'
 elif alias and any(r['key_text']==alias[1].upper() for r in headers):kind='legacy_projection_alias'
 elif re.fullmatch(r'c5_(?:numeric|data)_\d+',name):kind='unmapped_migration_backing'
 else:kind='uncataloged_new_object'
 classified[kind]+=1
 if kind!='uncataloged_new_object':continue
 cols=query('SELECT COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,EXTRA,COLUMN_KEY FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY ORDINAL_POSITION',(name,))
 keys=query('SELECT CONSTRAINT_NAME,COLUMN_NAME,ORDINAL_POSITION,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY CONSTRAINT_NAME,ORDINAL_POSITION',(name,))
 indirect=[]
 for view,dependencies in deps.items():
  runtime_refs=[r for r in usage[view] if r['role']=='runtime']
  if name in dependencies and runtime_refs:indirect.append({'viaView':view,'evidence':runtime_refs})
 field_matches=[]
 for d in definition:
  fs=[f for f in fields if f['key_text'].startswith(d['id'])];field_matches.append({'tableId':d['id'],'fields':[f['strings'][3].strip() for f in fs]})
 item={'name':name,'type':obj['TABLE_TYPE'],'az1001':definition,'az1002':field_matches,'usage':usage[name],'runtimeIndirect':indirect,'dependencies':deps.get(name,[]),'columns':cols,'constraints':keys}
 if obj['TABLE_TYPE']=='BASE TABLE':item['rowCount']=query('SELECT COUNT(*) n FROM `'+name+'`')[0]['n']
 new.append(item)
report={'scope':'Live bdk schema compared with AZ1001 SQL Name and AZ1002 field definitions; Python source references and view dependencies establish observed code use. No user record values inspected.','schemaObjects':len(objects),'classifications':dict(classified),'catalogTables':len(headers),'catalogFields':len(fields),'newObjects':new,'mappedNativeBackingCount':len(backing),'limitations':['Static source evidence establishes code dependencies, not execution frequency. Dynamic migration backing-table use is classified using c5_migration_sources.','An AZ1001 SQL-name match identifies catalog coverage; generic native storage and DDL support require separate review.']}
(base/'work/new-table-metadata-inventory.json').write_text(json.dumps(report,indent=2,default=str))
print(json.dumps({'objects':len(objects),'classifications':dict(classified),'newObjects':[{'name':r['name'],'type':r['type'],'rows':r.get('rowCount'),'runtimeDirect':any(x['role']=='runtime' for x in r['usage']),'runtimeIndirect':bool(r['runtimeIndirect'])} for r in new]},indent=2))
