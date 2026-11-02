"""Describe retained infrastructure in the same protected SQL dictionary."""
import json
from erp import dictionary_schema as d,native,sql_storage
from erp.db import query,connect,ROOT
from register_native import snapshot,register

def run():
 # The shared identifier validator permits MySQL's 64-character identifiers.
 # Older dictionary kernels had narrower physical name fields.
 import copy
 from erp import native_schema
 for table in ['AZ1001','AZ1002']:
  spec=d.definition(table);column=copy.deepcopy(next(c for c in spec['columns'] if c['code']=='A003'))
  if int(column['sqlType'].split('(')[1].split(')')[0])<64:
   column['sqlType']='varchar(64)'
   with connect() as db,db.cursor() as q:
    q.execute('ALTER TABLE `'+spec['sqlName']+'` MODIFY COLUMN '+native_schema.column_sql(column))
    q.execute('UPDATE azField SET maximumLength=64 WHERE __legacy_key=%s',[table+'A003'])
   d.invalidate();sql_storage.invalidate();native.invalidate()
 state=d.data();mapped={state['headers'][t]['sqlName'].strip() for t in state['tableRows']};support=[r['TABLE_NAME'] for r in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE="BASE TABLE" ORDER BY TABLE_NAME') if r['TABLE_NAME'] not in mapped]
 if any(n.startswith(('test_','_sql_test_','_native_verify_')) for n in support):raise ValueError('Wait for disposable SQL tests to finish before adopting support schemas.')
 reserved=set(state['headers'])|{r['table_id'] for r in query('SELECT table_id FROM sources')};ids=iter('AZ'+str(i) for i in range(9000,10000) if 'AZ'+str(i) not in reserved);assigned={n:next(ids) for n in support};reports=[]
 while support:
  progressed=False
  for name in list(support):
   dependencies={r['REFERENCED_TABLE_NAME'] for r in query('SELECT REFERENCED_TABLE_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND REFERENCED_TABLE_NAME IS NOT NULL',[name])}-{name}
   if dependencies & set(support):continue
   plan=snapshot(assigned[name],name,'System: '+name.replace('_',' '),role='platform');report=register(plan);reports.append({'table':assigned[name],'sqlName':name,'role':'platform','columns':len(plan['fields'])});support.remove(name);progressed=True;d.invalidate();sql_storage.invalidate();native.invalidate();print('Registered protected support schema:',name,flush=True)
  if not progressed:raise ValueError('Support metadata has a foreign-key cycle requiring explicit adoption.')
 path=ROOT.parent/'runtime-support-schemas.json'
 previous=json.loads(path.read_text()).get('registered',[]) if path.exists() else []
 current=d.data();all_platform=[{'table':t,'sqlName':current['headers'][t]['sqlName'].strip(),'role':'platform','columns':len(d.definition(t,_refresh=False)['columns'])} for t,r in current['tableRows'].items() if r['role']=='platform']
 result={'registered':all_platform,'policy':'Protected schemas, read-only fields, no application screens or CRUD permissions added.'};path.write_text(json.dumps(result,indent=2));return result
if __name__=='__main__':run()
