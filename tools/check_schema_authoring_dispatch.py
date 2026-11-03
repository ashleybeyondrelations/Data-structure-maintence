"""Disposable declaration/generator dispatcher regression, independent of the UI demo."""
import sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
from erp import metadata as m,native,dictionary_schema as ds,sql_storage,backend_calls
from erp.db import connect,query
from erp.interpretation import field_record
from register_native import Registrar
TABLE='AZ1793';SQL='_schema_dispatch_1793';USER={'username':'SCHEMA_FIXTURE','studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
if m.records('AZ1001',keys=[TABLE]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise ValueError('Fixture already exists.')
def reset():ds.invalidate();native.invalidate();sql_storage.refresh();m.CACHE.clear()
try:
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1001','AZ1002']);header=reg.record('AZ1001',TABLE);header['strings'][0]=TABLE;header['strings'][1]='Disposable schema dispatcher';header['strings'][3]=SQL;reg.put('AZ1001',header)
  for code,name,kind,width,scale,default in [('C000','code','VARCHAR',12,0,''),('A001','name','VARCHAR',80,0,''),('N001','quantity','DECIMAL',9,2,'5'),('A002','notes','TEXT',0,0,'')]:
   f=field_record(TABLE,code,name,name,width,kind,key_width=width if code.startswith('C') else 0,flag=False);f['numbers'].extend(['0']*max(0,37-len(f['numbers'])));f['strings'][2]='CT' if kind=='TEXT' else 'N2' if kind=='DECIMAL' else 'C0';f['strings'][12]=default;f['numbers'][5]=str(scale);f['numbers'][14]='1';f['numbers'][35]='1' if code.startswith('C') else '0';f['numbers'][36]='1';reg.put('AZ1002',f)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 reset();route={'table':'AZ1001','browser':'AZ1001MASTER'}
 def call(cls):return backend_calls.toolbar_call(route,{'key':TABLE,'action':{'callExpression':'call("'+cls+'", azTable)'}},USER)
 result=call('DATA_MAINTENANCE:UPDATE_TABLE_SCHEMA');assert result['value']['updated'],result;assert result['value']['changes']==1;assert ds.plan(TABLE)['matches']
 assert int(query('SELECT keySegments FROM azTable WHERE tableKey=%s',[TABLE])[0]['keySegments'])==1
 result=call('DATA_MAINTENANCE:GENERATE_INTERFACE');assert result['value']['editor']==TABLE+'MASTER';assert len(m.records('AZ1318',prefix=TABLE+'MASTER'))==4
 from erp import toolbar
 actions=toolbar.frame_actions(TABLE+'MASTER',USER);assert all(next(a for a in actions if a['id']==TABLE+'MASTER'+n)['kind']=='frame' for n in ['01','99']);assert toolbar.default_action(actions)['reason'] is None
 assert call('DATA_MAINTENANCE:UPDATE_TABLE_SCHEMA')['value']['changes']==0
 print('PASS: registered toolbar dispatcher creates native declaration/table, verifies decimal default 5.00, saves inferred table key values, builds browser/editor, and repeats the schema check without stale-related-write errors.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[TABLE+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[TABLE+'%'])
  q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+TABLE])
  for name in ds.TABLES:
   cols={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
   if 'table_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[TABLE])
   elif 'field_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[TABLE+'%'])
  for table in ['AZ1339','AZ1333','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1002']:
   spec=ds.definition(table);q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[TABLE+'%'])
  q.execute('DELETE FROM '+native.ident(ds.definition('AZ1036')['sqlName'])+' WHERE __legacy_key LIKE %s',['EDIT'+TABLE+'%']);q.execute('DELETE FROM '+native.ident(ds.definition('AZ1001')['sqlName'])+' WHERE __legacy_key=%s',[TABLE]);q.execute('DROP TABLE IF EXISTS '+native.ident(SQL));q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 reset();print('Dispatcher fixture removed.')
