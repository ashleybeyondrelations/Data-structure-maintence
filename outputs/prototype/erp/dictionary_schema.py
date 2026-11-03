"""One SQL schema compiler from AZ1001/AZ1002 and relational SQL attributes.

SQL names/types/sizes/scale always come from the ordinary dictionary. Additional
SQL properties have normalized rows, never a JSON schema or migration descriptor.
The metadata kernel reads its own named columns to avoid recursive compilation.
"""
import copy,hashlib,json,re,threading
from decimal import Decimal,InvalidOperation
from .db import query
LOCK=threading.RLock();STATE=None;REVISION=None;CACHE={}
TABLES=('sql_dictionary_tables','sql_dictionary_fields','sql_dictionary_keys','sql_dictionary_key_parts','sql_dictionary_rules','sql_dictionary_choices','sql_dictionary_technical_columns','sql_dictionary_reference_parts')
def invalidate():
 global STATE,REVISION
 with LOCK:STATE=None;REVISION=None;CACHE.clear()
def available():
 if not query("SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sql_dictionary_state'"):return False
 return bool(query("SELECT 1 FROM sql_dictionary_state WHERE id=1 AND status='complete'"))
def refresh():
 global STATE
 if STATE is not None and query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']!=REVISION:
  with LOCK:STATE=None;CACHE.clear()

def data():
 global STATE,REVISION
 with LOCK:
  if STATE is not None:return STATE
  revision=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']
  if not available():return None
  result={name:query('SELECT * FROM '+name) for name in TABLES}
  result['headers']={r['tableKey'].strip():r for r in query('SELECT tableKey,sqlName,tableDesc,screenFormLabel,qualifiedName FROM azTable')}
  result['fields']={r['fieldKey'].strip():r for r in query('SELECT fieldKey,sqlName,fieldDesc,fieldTypeId,sQLDataType,maximumLength,dataPrecision,beginSubstring,fieldLength,relatedModule,relatedTableId FROM azField')}
  result['fieldTypes']={r['fieldTypeKey'].strip():r['sqlDataTypeId'].strip() for r in query('SELECT fieldTypeKey,sqlDataTypeId FROM azFieldType')}
  result['sqlTypes']={r['sqlDataTypeKey'].strip():r['sqlDataTypeDesc'].strip() for r in query('SELECT sqlDataTypeKey,sqlDataTypeDesc FROM azSqlDataType')}
  from collections import defaultdict
  result['fieldsByTable']=defaultdict(dict)
  for fid,f in result['fields'].items():result['fieldsByTable'][fid[:6]][fid]=f
  for name in TABLES:
   groups=defaultdict(list)
   for r in result[name]:groups[r.get('table_id') or r.get('field_id','')[:6]].append(r)
   result[name+'ByTable']=groups
  result['sqlOwners']={}
  for table,h in result['headers'].items():result['sqlOwners'].setdefault(h['sqlName'].strip().casefold(),[]).append(table)
  result['sourceTables']={r['source_id']:r['table_id'] for r in result['sql_dictionary_tables'] if r['source_id'] is not None}
  result['tableRows']={r['table_id']:r for r in result['sql_dictionary_tables']}
  result['attributes']={r['field_id']:r for r in result['sql_dictionary_fields']}
  STATE=result;REVISION=revision;CACHE.clear();return result

def sql_type(field,attributes):
 kind=str(field['sQLDataType'] or '').strip().lower();width=int(field['maximumLength'] or 0);scale=int(field['dataPrecision'] or 0)
 if not kind:
  state=data();type_id=state['fieldTypes'].get(str(field.get('fieldTypeId') or '').strip()) if state else None
  kind=state['sqlTypes'].get(type_id,'').lower() if state else ''
 if not kind:raise ValueError('SQL data type is missing: '+field['fieldKey'])
 kind={'number':'decimal','numeric':'decimal','bool':'boolean','bit':'boolean','integer':'int','ct':'text','time':'decimal'}.get(kind,kind)
 if attributes.get('encoding')=='julian' and kind=='date':kind='decimal'
 if kind=='boolean':result='tinyint(1)'
 elif kind=='decimal':
  if not 1<=width+1<=65 or not 0<=scale<=min(width+1,30):raise ValueError('Invalid decimal length/precision: '+field['fieldKey'])
  result='decimal('+str(width+1)+','+str(scale)+')'
 elif kind in ['char','varchar','binary','varbinary']:
  if width<=0:raise ValueError('SQL length must be positive: '+field['fieldKey'])
  result=kind+'('+str(width)+')'
 elif kind in ['datetime','timestamp']:result=kind+('('+str(scale)+')' if scale else '')
 else:result=kind
 if attributes.get('unsigned'):result+=' unsigned'
 from .native import sql_type as validate
 return validate(result)

def definition(table,_refresh=True):
 if _refresh:refresh()
 state=data()
 if state is None:return None
 with LOCK:
  if table in CACHE:return copy.deepcopy(CACHE[table])
 row=state['tableRows'].get(table)
 if not row:return None
 h=state['headers'].get(table)
 if not h:raise ValueError('Missing table dictionary: '+table)
 from .native import ident,PLATFORM_TABLES
 name=h['sqlName'].strip();ident(name)
 if len(state['sqlOwners'].get(name.casefold(),[]))>1:raise ValueError('SQL table name has multiple dictionary owners: '+name)
 if name in PLATFORM_TABLES and row['role']!='platform':raise ValueError('Protected SQL storage requires platform ownership.')
 spec={'version':2,'storage':'native','table':table,'sqlName':name,'title':h['tableDesc'].strip(),'adapter':row['adapter'],'source':row['source_id'],'role':row['role'],'engine':row['engine'],'charset':row['charset'],'collation':row['collation'],'descriptionField':row['description_field'],'access':{'read':row['read_policy'],'write':row['write_policy']},'allowCreate':bool(row['allow_create']),'allowDelete':bool(row['allow_delete']),'affectsMenus':bool(row['affects_menus']),'editor':row['editor'],'hooks':{'metadataEpoch':bool(row['metadata_hook'])},'columns':[],'foreignKeys':[],'indexes':[],'checks':[],'physicalKeys':[],'technicalColumns':[],'insertDefaults':{},'onWrite':{}}
 attrs=list(state['sql_dictionary_fieldsByTable'][table])
 # Added and removed dictionary fields must be visible to reconciliation.
 declared={k:v for k,v in state['fieldsByTable'][table].items() if re.fullmatch('(?:[ACN][0-9]{3}|MD[0-9]{2})',k[6:])}
 missing=set(declared)-{r['field_id'] for r in attrs}
 for offset,fid in enumerate(sorted(missing),1):
  if fid[6]=='C':spec.setdefault('unboundFields',[]).append(fid);continue
  a={'field_id':fid,'ordinal_position':max([r['ordinal_position'] for r in attrs] or [0])+offset,'nullable':True,'default_kind':'null','default_value':None,'extra':'','charset':None,'collation':None,'read_only':False,'sensitive':False,'browse':False,'blank_is_null':False,'unsigned':False,'encoding':None,'converted':False,'reverse_source':None,'json_type':None}
  typ=sql_type(declared[fid],a)
  if typ.startswith(('char','varchar','text','mediumtext','longtext')):a.update(charset=row['charset'],collation=row['collation'])
  attrs.append(a)
  spec.setdefault('newFields',[]).append(fid)

 for a in attrs:
  f=declared.get(a['field_id'])
  if not f:spec.setdefault('removedFields',[]).append(a['field_id']);continue
  code=a['field_id'][6:];column=f['sqlName'].strip();ident(column)
  default={'kind':a['default_kind']}
  if a['default_kind'] in ['literal','expression']:default['value']=a['default_value']
  binding={'kind':'native','column':column} if row['adapter']=='columns' or code.startswith('MD') else {'kind':'key','start':max(0,int(f['beginSubstring'] or 1)-1),'length':int(f['fieldLength'] or 0)} if code.startswith('C') else {'kind':'strings' if code.startswith('A') else 'numbers','index':int(code[1:])}
  c={'version':2,'code':code,'field':a['field_id'],'name':column,'label':f['fieldDesc'].strip() or code,'position':a['ordinal_position'],'sqlType':sql_type(f,a),'nullable':bool(a['nullable']),'default':default,'extra':a['extra'],'charset':a['charset'],'collation':a['collation'],'readOnly':bool(a['read_only']),'sensitive':bool(a['sensitive']),'browse':bool(a['browse']),'blankIsNull':bool(a['blank_is_null']),'binding':binding,'converted':bool(a['converted']),'encoding':a['encoding']}
  if a['json_type']:c['jsonType']=a['json_type']
  if a['encoding']=='datetime':c['codec']={'kind':'datetime','precision':int(f['dataPrecision'] or 0)}
  if a['encoding']=='numeric_text':c['preserveNumericEncoding']=True
  if a['reverse_source'] is not None:
   pairs=[];remote_table=state['sourceTables'][a['reverse_source']]
   for r in sorted(state['sql_dictionary_reference_partsByTable'][table],key=lambda r:r['ordinal_position']):
    if r['field_id']!=a['field_id']:continue
    if 'local_field' in r:pairs.append((state['fields'][table+r['local_field']]['sqlName'].strip(),state['fields'][remote_table+r['remote_field']]['sqlName'].strip()))
    else:pairs.append((r['local_column'],r['remote_column']))
   c['reverse']={'source':a['reverse_source'],'binding':{'start':a['reverse_start'],'length':a['reverse_length']},'columns':pairs}
  c['choices']=[r['scalar_value'] for r in state['sql_dictionary_choicesByTable'][table] if r['field_id']==a['field_id']]
  spec['columns'].append(c)
 spec['columns'].sort(key=lambda c:c['position']);cols={c['code']:c for c in spec['columns']}
 for k in [r for r in state['sql_dictionary_keysByTable'][table] if r['table_id']==table]:
  parts=sorted([r for r in state['sql_dictionary_key_partsByTable'][table] if r['table_id']==table and r['key_name']==k['key_name']],key=lambda r:r['ordinal_position'])
  fields=[p['field_code'] for p in parts];sql_name=k['key_name'].split(':',1)[-1] if k['kind'] in ['FOREIGN','CHECK'] else k['key_name']
  spec['physicalKeys'].append({**k,'sqlName':sql_name,'parts':parts})
  if k['kind']=='PRIMARY':spec['primaryKey']=fields
  elif k['kind']=='CHECK':spec['checks'].append({'name':sql_name,'expression':k['check_expression']})
  elif k['kind']=='FOREIGN':spec['foreignKeys'].append({'name':sql_name,'fields':fields,'targetTable':k['target_table'],'targetFields':[p['target_field'] for p in parts],'targetSqlName':k['target_sql_name'],'onUpdate':k['on_update'],'onDelete':k['on_delete']})
  else:spec['indexes'].append({'name':k['key_name'],'unique':k['kind']=='UNIQUE','fields':[{'field':p['field_code'],'prefix':p['prefix_length']} for p in parts]})
 if row['adapter']=='record':spec['primaryKey']=sorted(c for c in cols if c.startswith('C'))
 for r in state['sql_dictionary_rulesByTable'][table]:
  if r['table_id']==table:spec['insertDefaults' if r['phase']=='insert' else 'onWrite'][r['field_code']]=json.loads(r['scalar_value'])
 for r in state['sql_dictionary_technical_columnsByTable'][table]:
  if r['table_id']==table:spec['technicalColumns'].append(r)
 spec['token']=hashlib.sha256(json.dumps(spec,sort_keys=True,default=str).encode()).hexdigest()
 with LOCK:CACHE[table]=spec
 return copy.deepcopy(spec)

def column(record):
 state=data()
 row=state['tableRows'].get(record['key_text'][:6]) if state else None
 if not row or row['adapter']!='columns' and not record['key_text'][6:].startswith('MD'):return None
 spec=definition(record['key_text'][:6],_refresh=False)
 if not spec:return None
 c=next((c for c in spec['columns'] if c['field']==record['key_text']),None)
 if c:
  # Callers which already loaded a newer/mocked dictionary use that definition.
  c.update(name=record['strings'][3].strip(),label=record['strings'][1].strip())
  f={'fieldKey':record['key_text'],'sQLDataType':record['strings'][16],'maximumLength':record['numbers'][2],'dataPrecision':record['numbers'][5]}
  c['sqlType']=sql_type(f,{'encoding':c['encoding'],'unsigned':'unsigned' in c['sqlType']})
 return c


def _storage_entry(spec):
 fields={c['code']:{'column':c['name'],'binding':c['binding'],'sqlType':c['sqlType'],**({'codec':c['codec']} if c.get('codec') else {}),**({'reverse':c['reverse']} if c.get('reverse') else {}),**({'preserveNumericEncoding':True} if c.get('preserveNumericEncoding') else {})} for c in spec['columns']}
 return {'source':spec['source'],'table':spec['table'],'sqlName':spec['sqlName'],'fields':fields,'converted':[c['code'] for c in spec['columns'] if c['converted']],'sqlLifecycleInstalled':True,'nativeAutoKey':any('auto_increment' in c.get('extra','') for c in spec['columns']),'schemaToken':spec['token']}

def storage_definition(source):
 state=data()
 if state is None:raise ValueError('The native SQL dictionary is not initialized; archival storage is never a runtime fallback.')
 table=state['sourceTables'].get(int(source))
 if not table or state['tableRows'][table]['adapter']!='record':return None
 return _storage_entry(definition(table,_refresh=False))

def storage_catalog():
 state=data()
 if state is None:return None
 return {row['source_id']:_storage_entry(definition(table,_refresh=False)) for table,row in state['tableRows'].items() if row['adapter']=='record'}


def _part_name(spec,code):
 if code.startswith('@'):return code[1:]
 column=next((c for c in spec['columns'] if c['code']==code),None)
 if not column:raise ValueError('SQL key references an undeclared field: '+spec['table']+code)
 return column['name']

def canonical_default(sql_type,value,kind):
 if value is None:return None
 if kind=='literal' and re.match(r'^(?:tinyint|smallint|mediumint|int|bigint|decimal|float|double)\b',sql_type.lower()):
  try:return Decimal(int(value) if isinstance(value,bool) else str(value))
  except (InvalidOperation,ValueError):pass
 return str(value)


def plan(table,spec=None):
 """Compare every declared SQL property; never infer agreement from a journal."""
 from .native import ident,Conflict
 from . import native_schema as ddl
 spec=spec or definition(table)
 if not spec:raise ValueError('No SQL dictionary is defined for '+table)
 name=spec['sqlName'];blocked=[];steps=[]
 columns=query('SELECT COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,EXTRA,CHARACTER_SET_NAME,COLLATION_NAME,GENERATION_EXPRESSION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY ORDINAL_POSITION',[name])
 tables=query('SELECT TABLE_TYPE,ENGINE,TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])
 wanted={c['name']:c for c in spec['columns']}
 if len(wanted)!=len(spec['columns']):blocked.append('Duplicate dictionary SQL column names.')
 for c in spec['technicalColumns']:
  wanted[c['column_name']]={'name':c['column_name'],'sqlType':c['sql_type'],'nullable':bool(c['nullable']),'default':{'kind':c['default_kind'],**({'value':c['default_value']} if c['default_value'] is not None else {})},'extra':c['extra'],'charset':c['charset'],'collation':c['collation'],'generation':c['generation_expression']}
 existing={c['COLUMN_NAME']:c for c in columns}
 if spec.get('unboundFields'):blocked.append('New dictionary fields need SQL attributes: '+', '.join(spec['unboundFields']))
 if spec.get('removedFields'):blocked.append('SQL fields removed from dictionary: '+', '.join(spec['removedFields']))
 if not tables:blocked.append('The declared SQL base table is missing: '+name)
 elif tables[0]['TABLE_TYPE']!='BASE TABLE':blocked.append('The declared SQL object is not a base table.')
 for name_,c in wanted.items():
  if name_ not in existing:
   if spec['adapter']=='record' and c['binding']['kind'] in ['strings','numbers']:
    binding=c['binding'];snapshot='_bdk_'+binding['kind'];path='$['+str(binding['index'])+']'
    populated=query('SELECT 1 FROM '+ident(name)+' WHERE JSON_UNQUOTE(JSON_EXTRACT('+ident(snapshot)+',%s)) NOT IN (%s,%s,%s) LIMIT 1',[path,'','0','null']) if tables and snapshot in existing else []
    if populated:blocked.append('New field '+name_+' overlaps preserved record data; explicit backfill required.');continue
   if c.get('generation'):blocked.append('Generated column migration required: '+name_)
   elif c['nullable'] or c.get('default',{}).get('kind') not in ['none',None]:steps.append('ALTER TABLE '+ident(name)+' ADD COLUMN '+ddl.column_sql(c))
   else:blocked.append('Required column '+name_+' needs an explicit data migration.')
   continue
  actual=existing[name_];default=actual['COLUMN_DEFAULT'];default_kind='expression' if default is not None and 'DEFAULT_GENERATED' in actual['EXTRA'] else 'literal' if default is not None else 'null' if actual['IS_NULLABLE']=='YES' else 'none'
  expected_default=c.get('default',{'kind':'none'})
  if (actual['COLUMN_TYPE'].lower(),actual['IS_NULLABLE']=='YES',default_kind,canonical_default(c['sqlType'],default,default_kind),ddl.extra(actual['EXTRA']),actual['CHARACTER_SET_NAME'],actual['COLLATION_NAME'],actual['GENERATION_EXPRESSION'] or '')!=(c['sqlType'].lower(),c['nullable'],expected_default['kind'],canonical_default(c['sqlType'],expected_default.get('value'),expected_default['kind']),ddl.extra(c.get('extra','')),c.get('charset'),c.get('collation'),c.get('generation') or ''):blocked.append('SQL column definition changed: '+name_+'. Review a data-preserving migration.')
 if set(existing)-set(wanted):blocked.append('Live columns missing from dictionary: '+', '.join(sorted(set(existing)-set(wanted))))
 actual_indexes=query('SELECT INDEX_NAME,NON_UNIQUE,COLUMN_NAME,SEQ_IN_INDEX,SUB_PART FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY INDEX_NAME,SEQ_IN_INDEX',[name]);index_groups={}
 for i in actual_indexes:index_groups.setdefault(i['INDEX_NAME'],[]).append(i)
 actual_fks=query('SELECT k.CONSTRAINT_NAME,k.COLUMN_NAME,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME,r.UPDATE_RULE,r.DELETE_RULE FROM information_schema.KEY_COLUMN_USAGE k JOIN information_schema.REFERENTIAL_CONSTRAINTS r ON r.CONSTRAINT_SCHEMA=k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME=k.CONSTRAINT_NAME AND r.TABLE_NAME=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() AND k.TABLE_NAME=%s ORDER BY k.CONSTRAINT_NAME,k.ORDINAL_POSITION',[name]);fk_groups={}
 for f in actual_fks:fk_groups.setdefault(f['CONSTRAINT_NAME'],[]).append(f)
 actual_checks={r['CONSTRAINT_NAME']:r['CHECK_CLAUSE'] for r in query('SELECT c.CONSTRAINT_NAME,c.CHECK_CLAUSE FROM information_schema.CHECK_CONSTRAINTS c JOIN information_schema.TABLE_CONSTRAINTS t ON t.CONSTRAINT_SCHEMA=c.CONSTRAINT_SCHEMA AND t.CONSTRAINT_NAME=c.CONSTRAINT_NAME WHERE t.TABLE_SCHEMA=DATABASE() AND t.TABLE_NAME=%s',[name])}
 expected_indexes=set();expected_fks=set();expected_checks=set()
 keys=spec['physicalKeys']
 if spec['adapter']=='columns':
  keys=[{'key_name':'PRIMARY','kind':'PRIMARY','parts':[{'field_code':c,'prefix_length':None} for c in spec['primaryKey']]}]
  for i in spec.get('indexes',[]):keys.append({'key_name':i['name'],'kind':'UNIQUE' if i['unique'] else 'INDEX','parts':[{'field_code':p['field'],'prefix_length':p.get('prefix')} for p in i['fields']]})
  for f in spec.get('foreignKeys',[]):keys.append({'key_name':f['name'],'kind':'FOREIGN','target_table':f['targetTable'],'target_sql_name':f.get('targetSqlName'),'on_update':f['onUpdate'],'on_delete':f['onDelete'],'parts':[{'field_code':c,'target_field':r,'prefix_length':None} for c,r in zip(f['fields'],f['targetFields'])]})
  for c in spec.get('checks',[]):keys.append({'key_name':c['name'],'kind':'CHECK','check_expression':c['expression'],'parts':[]})
 for key in keys:
  k=key.get('sqlName',key['key_name']);parts=key['parts'];local=[_part_name(spec,p['field_code']) for p in parts]
  if key['kind']=='CHECK':
   expected_checks.add(k)
   if re.sub(r'\s+','',actual_checks.get(k,'')).lower()!=re.sub(r'\s+','',key['check_expression']).lower():blocked.append('SQL CHECK changed: '+k)
  elif key['kind']=='FOREIGN':
   expected_fks.add(k);target=definition(key['target_table']) if key['target_table'] else None;target_name=target['sqlName'] if target else key['target_sql_name'];remote=[_part_name(target,p['target_field']) if target else p['target_field'].lstrip('@') for p in parts];a=fk_groups.get(k,[])
   if not a or (local,target_name,remote,key['on_update'],key['on_delete'])!=([r['COLUMN_NAME'] for r in a],a[0]['REFERENCED_TABLE_NAME'],[r['REFERENCED_COLUMN_NAME'] for r in a],a[0]['UPDATE_RULE'],a[0]['DELETE_RULE']):blocked.append('SQL foreign key changed: '+k)
  else:
   expected_indexes.add(k);a=index_groups.get(k,[])
   if not a or (local,[p['prefix_length'] for p in parts],key['kind']=='INDEX')!=([r['COLUMN_NAME'] for r in a],[r['SUB_PART'] for r in a],bool(a[0]['NON_UNIQUE'])):blocked.append('SQL key/index changed: '+k)
 if set(index_groups)!=expected_indexes:blocked.append('SQL index set differs from dictionary.')
 if set(fk_groups)!=expected_fks:blocked.append('SQL foreign-key set differs from dictionary.')
 if set(actual_checks)!=expected_checks:blocked.append('SQL CHECK set differs from dictionary.')
 if tables and (tables[0]['ENGINE']!=spec['engine'] or tables[0]['TABLE_COLLATION']!=spec['collation']):blocked.append('SQL engine/collation differs from dictionary.')
 if spec['hooks']['metadataEpoch']:
  hooks=query('SELECT EVENT_MANIPULATION FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() AND EVENT_OBJECT_TABLE=%s AND ACTION_TIMING="AFTER" AND ACTION_STATEMENT LIKE %s',[name,'%metadata_epoch%'])
  if {r['EVENT_MANIPULATION'] for r in hooks}!={'INSERT','UPDATE','DELETE'}:blocked.append('Metadata invalidation hooks are incomplete.')
 sql=query('SHOW CREATE TABLE '+ident(name))[0]['Create Table'] if tables and tables[0]['TABLE_TYPE']=='BASE TABLE' else ''
 token=hashlib.sha256(json.dumps([spec['token'],sql,steps,blocked],sort_keys=True,default=str).encode()).hexdigest()
 return {'table':table,'view':name,'storage':'native','sql':sql,'sqlNameSource':'AZ1001 string[3] (SQL Name)','schemaToken':spec['token'],'nativePlanToken':token,'columns':[{'name':c['name'],'legacyField':c['field'],'type':c['sqlType'].split('(')[0].split()[0],'sqlType':c['sqlType'],'nullable':c['nullable']} for c in spec['columns']],'steps':steps,'blocked':blocked,'matches':bool(tables) and not steps and not blocked,'strategy':'One relational SQL dictionary compiler for every persistent table.'}

def require_current(table):
 from .native import Conflict
 result=plan(table)
 if not result['matches']:raise Conflict('SQL schema differs from current dictionary. Review the schema plan before saving. '+ ' '.join(result['blocked']))
 return result
