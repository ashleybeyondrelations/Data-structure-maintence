"""UI-only Setup keys exercise; independent SQL confirmation and owned fixture cleanup."""
import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,dictionary_schema as ds,native,schema_authoring
from erp.db import connect,query
from test_sessions import SessionTests as S
TABLES=[{'id':'AZ1797','sql':'setupKeysUiParent1797','title':'Setup keys parent test'},{'id':'AZ1798','sql':'setupKeysUiChild1798','title':'Setup keys child test'}]
for t in TABLES:
 if m.records('AZ1001',keys=[t['id']]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[t['sql']]):raise RuntimeError('UI fixture ID is occupied; refusing to overwrite.')
S.setUpClass()
try:
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_setup_keys.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'tables':TABLES}),text=True,timeout=1800)
 if result.returncode:raise RuntimeError('Setup keys UI validation failed.')
 for i,t in enumerate(TABLES):
  spec=ds.definition(t['id']);assert ds.plan(t['id'])['matches'];assert len(spec['columns'])==3+i;assert len(spec['primaryKey'])==1+i
  notes=next(c for c in spec['columns'] if c['code']=='MD01');assert notes['name']=='notes' and notes['sqlType']=='text'
  row=query('SELECT * FROM '+native.ident(t['sql']))[0];assert row['notes']=='Notes from Setup keys\nSecond line';assert row['setupKeysUiParent1797Id']=='P00001';assert len(row)==3+i
  if i:assert row['setupKeysUiChild1798Id']=='0001'
  print('PASS: SQL independently confirms generated primary key, description, MD01 TEXT and saved multiline data:',t['id'])
finally:
 with connect() as db,db.cursor() as q:
  for t in reversed(TABLES):
   table=t['id'];q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[table+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[table+'%']);q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+table])
   for name in ds.TABLES:
    columns={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
    if 'table_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[table])
    elif 'field_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[table+'%'])
   for catalog in ['AZ1339','AZ1333','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1002']:
    q.execute('DELETE FROM '+native.ident(ds.definition(catalog)['sqlName'])+' WHERE __legacy_key LIKE %s',[table+'%'])
   q.execute('DELETE FROM azJavaClass WHERE __legacy_key LIKE %s',['EDIT'+table+'%']);q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[table]);q.execute('DROP TABLE IF EXISTS '+native.ident(t['sql']))
  q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 S.tearDownClass();schema_authoring.invalidate();print('Owned UI fixtures and disposable account removed.')
