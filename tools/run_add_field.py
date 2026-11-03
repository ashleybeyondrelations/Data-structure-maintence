"""Disposable UI exercise for Table Add Field; all field creation uses the dialog."""
import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,dictionary_schema as ds,native,schema_authoring
from erp.db import connect,query
from test_sessions import SessionTests as S
TABLE='AZ1797';SQL='addFieldUi1797'
if m.records('AZ1001',keys=[TABLE]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise RuntimeError('Add Field fixture is occupied.')
S.setUpClass()
try:
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_add_field.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'table':TABLE,'sql':SQL}),text=True,timeout=1800)
 if result.returncode:raise RuntimeError('Add Field UI test failed.')
 fields={r['key_text'][6:]:r for r in m.records('AZ1002',prefix=TABLE)};assert set(fields)=={'C000','A001','MD01','A002','A003','A004','N001','N002'}
 for code in ['A002','A003','A004','N001','N002']:assert int(fields[code]['numbers'][14])==1
 row=query('SELECT * FROM '+native.ident(SQL))[0];assert row['referenceCode']=='000123';assert str(row['plannedQuantity'])=='12.3456';assert row['enabledFlag']==1;assert len(row['extraInstructions'])>500;assert ds.plan(TABLE)['matches']
 print('PASS: SQL verifies exactly allocated IDs, Java flags, defaults, schema and persisted typed data.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[TABLE+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[TABLE+'%']);q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+TABLE])
  for name in ds.TABLES:
   cols={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
   if 'table_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[TABLE])
   elif 'field_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[TABLE+'%'])
  for catalog in ['AZ1339','AZ1333','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1002']:q.execute('DELETE FROM '+native.ident(ds.definition(catalog)['sqlName'])+' WHERE __legacy_key LIKE %s',[TABLE+'%'])
  q.execute('DELETE FROM azJavaClass WHERE __legacy_key LIKE %s',['EDIT'+TABLE+'%']);q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[TABLE]);q.execute('DROP TABLE IF EXISTS '+native.ident(SQL));q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 S.tearDownClass();schema_authoring.invalidate();print('Owned Add Field fixture and temporary account removed.')
