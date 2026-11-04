"""Selected-table DbFixFields-style reconciliation through the shared SQL dictionary."""
import copy,re
from . import dictionary_schema as ds,native,native_schema as ddl,metadata as m,sql_storage
from .db import query,connect

def widening(actual,wanted):
 actual=actual.lower();wanted=wanted.lower()
 a=re.fullmatch(r'(varchar|char|varbinary|binary)\((\d+)\)',actual);b=re.fullmatch(r'(varchar|char|varbinary|binary)\((\d+)\)',wanted)
 if a and b:return a[1]==b[1] and int(b[2])>=int(a[2])
 a=re.fullmatch(r'decimal\((\d+),(\d+)\)( unsigned)?',actual);b=re.fullmatch(r'decimal\((\d+),(\d+)\)( unsigned)?',wanted)
 if a and b:return a[3]==b[3] and int(b[2])>=int(a[2]) and int(b[1])-int(b[2])>=int(a[1])-int(a[2])
 ranks={'tinytext':255,'text':65535,'mediumtext':16777215,'longtext':4294967295}
 if actual in ranks and wanted in ranks:return ranks[wanted]>=ranks[actual]
 if wanted in ranks and re.fullmatch(r'varchar\((\d+)\)',actual):return ranks[wanted]>=int(re.fullmatch(r'varchar\((\d+)\)',actual)[1])*4
 return False

def plan(table):
 spec=ds.definition(table)
 if not spec:raise ValueError('Define the native SQL storage/key attributes for '+table+' first.')
 if spec['role']=='platform':raise PermissionError('Platform schema changes require a bootstrap migration.')
 result=ds.plan(table);result['steps']=list(result['steps']);result['blocked']=list(result['blocked'])
 # DbFixFields explicitly treats CT as TEXT. Do not silently contradict saved SQL metadata.
 for fid,field in ds.data()['fieldsByTable'][table].items():
  if str(field.get('fieldTypeId') or '').strip()=='CT':
   c=next((c for c in spec['columns'] if c['field']==fid),None)
   if c and not re.fullmatch(r'(?:tiny|medium|long)?text',c['sqlType'],re.I):result['blocked'].append(fid+' is CT: DbFixFields requires TEXT; correct its SQL type metadata before updating.')
 actual=ddl.inspect(spec['sqlName'])
 if actual is None:
  if spec['adapter']=='columns' and not spec['technicalColumns'] and not any(c.get('generation') for c in spec['columns']) and spec.get('primaryKey') and not spec['hooks'].get('metadataEpoch'):
   # CREATE includes these declarations; only their absence is expected here.
   absent=('The declared SQL base table is missing:', 'Required column ', 'SQL key/index changed:', 'SQL index set differs', 'SQL foreign key changed:', 'SQL foreign-key set differs', 'SQL CHECK changed:', 'SQL CHECK set differs')
   result['blocked']=[v for v in result['blocked'] if not v.startswith(absent)];result['steps']=[ddl.create_sql(spec)]
  else:result['blocked'].append('Missing imported/generated storage needs an explicit bootstrap or restore; it will not be replaced with an empty table.')
 else:
  columns={c['COLUMN_NAME']:c for c in actual['columns']};indexed={i['COLUMN_NAME'] for i in actual['indexes']};related={f['COLUMN_NAME'] for f in actual['constraints'] if f.get('REFERENCED_TABLE_NAME')}
  incoming={r['REFERENCED_COLUMN_NAME'] for r in query('SELECT REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE REFERENCED_TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s',[spec['sqlName']])}
  for c in spec['columns']:
   old=columns.get(c['name']);message='SQL column definition changed: '+c['name']+'. Review a data-preserving migration.'
   if not old or message not in result['blocked'] or c['name'] in indexed|related|incoming or not (old['COLUMN_TYPE'].lower()==c['sqlType'].lower() or widening(old['COLUMN_TYPE'],c['sqlType'])):continue
   # Reconcile a type-only widening; all null/default/collation/key semantics must match.
   unchanged=copy.deepcopy(spec);next(x for x in unchanged['columns'] if x['name']==c['name'])['sqlType']=old['COLUMN_TYPE'].lower()
   copy_column=next(x for x in unchanged['columns'] if x['name']==c['name']);copy_column['default']=old['default']
   if message in ds.plan(table,unchanged)['blocked']:continue
   if c['sqlType'].lower().endswith('text') and c.get('default',{}).get('kind')=='literal':continue
   result['blocked'].remove(message);result['steps'].append('ALTER TABLE '+native.ident(spec['sqlName'])+' MODIFY COLUMN '+ddl.column_sql(c))
 from .dictionary_delete import reconcile_fields
 reconcile_fields(result,spec,actual)
 result['blocked']=list(dict.fromkeys(result['blocked']));result['matches']=not result['steps'] and not result['blocked'];return result

def update(table):
 result=plan(table)
 if result['blocked']:return {'updated':False,'table':table,'sqlName':result['view'],'changes':0,'blocked':result['blocked'],'message':table+': schema was not changed. '+' '.join(result['blocked'])}
 completed=0
 with connect() as db,db.cursor() as q:
  q.execute('SELECT GET_LOCK(%s,10) acquired',['dataMaintenance.updateTableSchema'])
  if q.fetchone()['acquired']!=1:raise native.Conflict('Another schema update is in progress. Try again.')
  try:
   # Replan under the schema-maintenance lock; do not run stale captured DDL.
   current=plan(table)
   if current['schemaToken']!=result['schemaToken'] or current['nativePlanToken']!=result['nativePlanToken']:raise native.Conflict('Schema metadata changed before the update. Retry with the current metadata.')
   for statement in current['steps']:
    if ds.definition(table)['token']!=current['schemaToken']:raise native.Conflict('Metadata changed during the schema update.')
    q.execute(statement);completed+=1
   from .dictionary_delete import finish_fields
   if current.get('pendingDrops'):
    finish_fields(q,current['pendingDrops']);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');ds.invalidate()
  except Exception as error:
   raise ValueError('Schema update stopped after '+str(completed)+' completed change(s); completed DDL remains applied. '+str(error)) from error
  finally:
   if completed:
    q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
    ds.invalidate();native.invalidate();sql_storage.refresh();m.CACHE.clear()
   q.execute('SELECT RELEASE_LOCK(%s) released',['dataMaintenance.updateTableSchema'])
 ds.invalidate();native.invalidate();sql_storage.refresh();m.CACHE.clear();verified=ds.plan(table)
 if not verified['matches']:raise ValueError('Schema update completed '+str(completed)+' change(s), but verification requires review: '+' '.join(verified['blocked']))
 from .dictionary_delete import complete_fields
 complete_fields(current.get('pendingDrops',[]))
 return {'updated':True,'table':table,'sqlName':result['view'],'changes':completed,'blocked':[],'message':table+' → '+result['view']+(': '+str(completed)+' schema change(s) applied and verified.' if completed else ': schema is already up to date.')}
