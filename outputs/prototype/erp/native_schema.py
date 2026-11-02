"""Exact native-schema adoption, metadata-driven DDL and additive drift planning."""
import hashlib,json,re
from .db import query,connect
from . import native

def extra(value):return ' '.join(value.lower().replace('default_generated','').split())

def inspect(name):
 native.ident(name)
 tables=query('SELECT ENGINE,TABLE_COLLATION,TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(name,))
 if not tables:return None
 if tables[0]['TABLE_TYPE']!='BASE TABLE':raise ValueError('Native storage must be a base table; refusing to replace a view.')
 columns=query('SELECT COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,EXTRA,CHARACTER_SET_NAME,COLLATION_NAME,ORDINAL_POSITION,GENERATION_EXPRESSION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY ORDINAL_POSITION',(name,))
 for c in columns:
  native.sql_type(c['COLUMN_TYPE'])
  if c['GENERATION_EXPRESSION']:raise ValueError('Generated columns require an explicit adapter before adoption.')
  default=c['COLUMN_DEFAULT']
  c['default']={'kind':'null' if c['IS_NULLABLE']=='YES' else 'none'} if default is None else {'kind':'expression','value':default} if 'DEFAULT_GENERATED' in c['EXTRA'] else {'kind':'literal','value':default}
 constraints=query('SELECT k.CONSTRAINT_NAME,k.COLUMN_NAME,k.ORDINAL_POSITION,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME,r.UPDATE_RULE,r.DELETE_RULE FROM information_schema.KEY_COLUMN_USAGE k LEFT JOIN information_schema.REFERENTIAL_CONSTRAINTS r ON r.CONSTRAINT_SCHEMA=k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME=k.CONSTRAINT_NAME AND r.TABLE_NAME=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() AND k.TABLE_NAME=%s ORDER BY k.CONSTRAINT_NAME,k.ORDINAL_POSITION',(name,))
 indexes=query('SELECT INDEX_NAME,NON_UNIQUE,COLUMN_NAME,SEQ_IN_INDEX,SUB_PART FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY INDEX_NAME,SEQ_IN_INDEX',(name,))
 checks=query('SELECT c.CONSTRAINT_NAME,c.CHECK_CLAUSE FROM information_schema.CHECK_CONSTRAINTS c JOIN information_schema.TABLE_CONSTRAINTS t ON c.CONSTRAINT_SCHEMA=t.CONSTRAINT_SCHEMA AND c.CONSTRAINT_NAME=t.CONSTRAINT_NAME WHERE t.TABLE_SCHEMA=DATABASE() AND t.TABLE_NAME=%s ORDER BY c.CONSTRAINT_NAME',(name,))
 triggers=query('SELECT TRIGGER_NAME,EVENT_MANIPULATION,ACTION_TIMING,ACTION_STATEMENT FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() AND EVENT_OBJECT_TABLE=%s',(name,))
 return {**tables[0],'columns':columns,'constraints':constraints,'indexes':indexes,'checks':checks,'triggers':triggers}

def target_storage(table,fields):
 from . import metadata as m
 spec=native.definition(table)
 if spec:
  cols=native.by_code(spec);return spec['sqlName'],[cols[f]['name'] for f in fields]
 source=m.source(table)
 if not source:raise ValueError('Foreign table has no declared storage: '+table)
 from .sql_storage import definition as stored_definition
 physical=stored_definition(source['id'])
 if physical:
  if any(f not in physical['fields'] for f in fields):raise ValueError('Foreign key fields have no SQL mapping: '+table)
  return physical['sqlName'],[physical['fields'][f]['column'] for f in fields]
 raise ValueError('Foreign table has no metadata-derived native SQL mapping: '+table)

def literal(value):
 if value is None:return 'NULL'
 if isinstance(value,bool):return '1' if value else '0'
 return "'"+str(value).replace('\\','\\\\').replace("'","''")+"'"

def check_sql(expression,columns):
 # Initial supported grammar: column checks with literals and boolean operators.
 words=re.findall(r"`[^`]+`|'(?:''|[^'])*'|[A-Za-z_][A-Za-z0-9_]*|[0-9]+|[()=<>!.,+-]",expression)
 if re.sub(r'\s+','',expression)!=''.join(words):raise ValueError('Unsupported CHECK expression')
 for token in words:
  if token.startswith('`'):
   if token[1:-1] not in columns:raise ValueError('Unknown CHECK column')
  elif re.fullmatch('[A-Za-z_][A-Za-z0-9_]*',token) and token.upper() not in {'IS','NULL','NOT','AND','OR','IN','TRUE','FALSE','BETWEEN'} and token not in columns:raise ValueError('Unsupported CHECK expression token')
 return expression

def column_sql(c):
 result=native.ident(c['name'])+' '+native.sql_type(c['sqlType']).upper()
 if c.get('charset'):result+=' CHARACTER SET '+native.ident(c['charset'])+' COLLATE '+native.ident(c['collation'])
 result+=' NULL' if c['nullable'] else ' NOT NULL';default=c.get('default',{'kind':'none'})
 if default['kind']=='null':result+=' DEFAULT NULL'
 elif default['kind']=='literal':result+=' DEFAULT '+literal(default['value'])
 elif default['kind']=='expression':
  if not re.fullmatch(r'current_timestamp(?:\([0-6]?\))?',default['value'],re.I):raise ValueError('Unsupported default expression')
  result+=' DEFAULT '+default['value'].upper()
 if 'auto_increment' in c.get('extra',''):result+=' AUTO_INCREMENT'
 update=re.search(r'on update (current_timestamp(?:\([0-6]?\))?)',c.get('extra',''),re.I)
 if update:result+=' ON UPDATE '+update[1].upper()
 return result

def foreign_sql(spec,fk):
 cols=native.by_code(spec);target,names=target_storage(fk['targetTable'],fk['targetFields'])
 if len(fk['fields'])!=len(names):raise ValueError('Foreign key component mismatch')
 result='CONSTRAINT '+native.ident(fk['name'])+' FOREIGN KEY ('+','.join(native.ident(cols[c]['name']) for c in fk['fields'])+') REFERENCES '+native.ident(target)+' ('+','.join(map(native.ident,names))+')'
 for label,key in [('DELETE','onDelete'),('UPDATE','onUpdate')]:
  action=fk.get(key,'RESTRICT').upper()
  if action not in ['RESTRICT','NO ACTION','CASCADE','SET NULL']:raise ValueError('Invalid foreign-key action')
  result+=' ON '+label+' '+action
 return result

def index_sql(spec,index):
 cols=native.by_code(spec);pieces=[]
 for part in index['fields']:
  field=part['field'] if isinstance(part,dict) else part;piece=native.ident(cols[field]['name'])
  if isinstance(part,dict) and part.get('prefix'):
   if not isinstance(part['prefix'],int) or part['prefix']<=0:raise ValueError('Invalid index prefix')
   piece+='('+str(part['prefix'])+')'
  pieces.append(piece)
 return ('UNIQUE KEY ' if index['unique'] else 'KEY ')+native.ident(index['name'])+' ('+','.join(pieces)+')'

def create_sql(spec,name=None):
 cols=native.by_code(spec);definitions=[column_sql(c) for c in spec['columns']]
 definitions+=['PRIMARY KEY ('+','.join(native.ident(cols[c]['name']) for c in spec['primaryKey'])+')']
 definitions +=[index_sql(spec,i) for i in spec.get('indexes',[])]
 for fk in spec.get('foreignKeys',[]):
  sql=foreign_sql(spec,fk)
  if name:sql=sql.replace('CONSTRAINT '+native.ident(fk['name']), 'CONSTRAINT '+native.ident('nf_'+hashlib.sha256((name+fk['name']).encode()).hexdigest()[:24]))
  if name and fk['targetTable']==spec['table']:sql=sql.replace('REFERENCES '+native.ident(spec['sqlName']), 'REFERENCES '+native.ident(name))
  definitions.append(sql)
 definitions +=['CONSTRAINT '+native.ident('nc_'+hashlib.sha256((name+c['name']).encode()).hexdigest()[:24] if name else c['name'])+' CHECK ('+check_sql(c['expression'],{c['name'] for c in spec['columns']})+')' for c in spec.get('checks',[])]
 return 'CREATE TABLE '+native.ident(name or spec['sqlName'])+' (\n  '+',\n  '.join(definitions)+'\n) ENGINE='+native.ident(spec.get('engine','InnoDB'))+' DEFAULT CHARACTER SET '+native.ident(spec['charset'])+' COLLATE '+native.ident(spec['collation'])

def plan(table):
 spec=native.definition(table)
 if spec and spec.get('version')==2:
  from .dictionary_schema import plan as common_plan
  return common_plan(table,spec)
 if not spec:
  from . import metadata as m,sql_storage
  source=m.source(table);physical=sql_storage.schema_plan(table,source['id']) if source else None
  if physical:return physical
  raise ValueError('This table has no native storage declaration')
 actual=inspect(spec['sqlName']);sql=create_sql(spec);steps=[];blocked=[];cols=native.by_code(spec)
 if not actual:steps=[sql]
 else:
  existing={c['COLUMN_NAME']:c for c in actual['columns']};wanted={c['name']:c for c in spec['columns']}
  for name,c in wanted.items():
   if name not in existing:
    if c['nullable'] or c['default']['kind'] not in ['none']:steps.append('ALTER TABLE '+native.ident(spec['sqlName'])+' ADD COLUMN '+column_sql(c))
    else:blocked.append('Required column '+name+' needs an explicit data migration.')
    continue
   a=existing[name]
   if (a['COLUMN_TYPE'].lower(),a['IS_NULLABLE']=='YES',a['default'],a['CHARACTER_SET_NAME'],a['COLLATION_NAME'],extra(a['EXTRA']))!=(c['sqlType'].lower(),c['nullable'],c['default'],c.get('charset'),c.get('collation'),extra(c.get('extra',''))):blocked.append('Column '+name+' changed; explicit migration required.')
  if set(existing)-set(wanted):blocked.append('Live columns are missing from the dictionary: '+', '.join(sorted(set(existing)-set(wanted))))
  pk=[r['COLUMN_NAME'] for r in actual['constraints'] if r['CONSTRAINT_NAME']=='PRIMARY']
  if pk!=[cols[c]['name'] for c in spec['primaryKey']]:blocked.append('Primary-key changes require an explicit migration.')
  groups={}
  for r in actual['indexes']:
   if r['INDEX_NAME']=='PRIMARY':continue
   groups.setdefault(r['INDEX_NAME'],{'name':r['INDEX_NAME'],'unique':not r['NON_UNIQUE'],'fields':[]})['fields'].append({'field':next((c['code'] for c in spec['columns'] if c['name']==r['COLUMN_NAME']),r['COLUMN_NAME']),'prefix':r['SUB_PART']})
  for index in spec.get('indexes',[]):
   if index['name'] not in groups:steps.append('ALTER TABLE '+native.ident(spec['sqlName'])+' ADD '+index_sql(spec,index))
   elif index_sql(spec,index)!=index_sql(spec,groups[index['name']]):blocked.append('Index '+index['name']+' changed; explicit migration required.')
  if set(groups)-{i['name'] for i in spec.get('indexes',[])}:blocked.append('Live indexes are missing from the dictionary.')
  fks={}
  for r in actual['constraints']:
   if not r['REFERENCED_TABLE_NAME']:continue
   fks.setdefault(r['CONSTRAINT_NAME'],[]).append(r)
  for fk in spec.get('foreignKeys',[]):
   if fk['name'] not in fks:steps.append('ALTER TABLE '+native.ident(spec['sqlName'])+' ADD '+foreign_sql(spec,fk));continue
   rs=fks[fk['name']];target,names=target_storage(fk['targetTable'],fk['targetFields'])
   if ([r['COLUMN_NAME'] for r in rs],rs[0]['REFERENCED_TABLE_NAME'],[r['REFERENCED_COLUMN_NAME'] for r in rs],rs[0]['DELETE_RULE'],rs[0]['UPDATE_RULE'])!=([cols[c]['name'] for c in fk['fields']],target,names,fk['onDelete'],fk['onUpdate']):blocked.append('Foreign key '+fk['name']+' changed; explicit migration required.')
  if set(fks)-{f['name'] for f in spec.get('foreignKeys',[])}:blocked.append('Live foreign keys are missing from the dictionary.')
  checks={c['CONSTRAINT_NAME']:c['CHECK_CLAUSE'] for c in actual['checks']}
  for check in spec.get('checks',[]):
   if check['name'] not in checks:steps.append('ALTER TABLE '+native.ident(spec['sqlName'])+' ADD CONSTRAINT '+native.ident(check['name'])+' CHECK ('+check_sql(check['expression'],set(wanted))+')')
   elif re.sub(r'\s+','',checks[check['name']]).lower()!=re.sub(r'\s+','',check['expression']).lower():blocked.append('Check '+check['name']+' changed; explicit migration required.')
  if set(checks)-{c['name'] for c in spec.get('checks',[])}:blocked.append('Live checks are missing from the dictionary.')
  if actual['ENGINE'].lower()!=spec['engine'].lower() or actual['TABLE_COLLATION']!=spec['collation']:blocked.append('Table engine/collation changes require an explicit migration.')
 if spec.get('hooks',{}).get('metadataEpoch'):
  hooked={t['EVENT_MANIPULATION'] for t in actual['triggers'] if t['ACTION_TIMING']=='AFTER' and 'metadata_epoch' in t['ACTION_STATEMENT']} if actual else set()
  if hooked!={'INSERT','UPDATE','DELETE'}:blocked.append('Metadata invalidation hooks require a privileged bootstrap migration before applying this plan.')
 token=hashlib.sha256(json.dumps([spec['token'],actual,steps,blocked],sort_keys=True,default=str).encode()).hexdigest()
 return {'table':table,'view':spec['sqlName'],'sql':sql,'storage':'native','sqlNameSource':'AZ1001 A003','schemaToken':spec['token'],'nativePlanToken':token,'columns':[{'name':c['name'],'legacyField':c['field'],'type':c['sqlType'],'nullable':c['nullable']} for c in spec['columns']],'steps':steps,'blocked':blocked,'matches':actual is not None and not steps and not blocked,'primaryKey':spec['primaryKey'],'foreignKeys':spec.get('foreignKeys',[]),'strategy':'Native base table generated from exact AZ1001/AZ1002 declarations; destructive changes require explicit migrations.'}

def apply(table,token):
 native.invalidate()
 spec=native.definition(table)
 if spec and spec.get('role')=='platform':raise PermissionError('Protected schema changes require a bootstrap migration.')
 result=plan(table)
 if token!=result['nativePlanToken']:raise native.Conflict('Schema or live storage changed. Review the new plan.')
 if result['blocked']:raise ValueError(' '.join(result['blocked']))
 completed=0
 with connect() as db,db.cursor() as q:
  try:
   for statement in result['steps']:q.execute(statement);completed+=1
  except Exception:raise ValueError('Schema migration stopped after '+str(completed)+' completed changes. Review live schema before retrying.') from None
 return {'applied':True,'table':result['view'],'changes':completed,'storage':'native'}
