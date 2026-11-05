"""Visible MAIN lifecycle exercise; fixture and temporary accounts always removed."""
import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,dictionary_schema as ds,native,schema_authoring
from erp.db import connect,query
from test_sessions import SessionTests as S
TABLE='AA9873';SQL='mainLifecycleProbe9873'
if m.records('AZ1001',keys=[TABLE]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise RuntimeError('MAIN lifecycle fixture is occupied.')
(ROOT/'validation/main-workspace').mkdir(exist_ok=True)
S.setUpClass()
try:
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_main_workspace.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'table':TABLE,'sql':SQL}),text=True,timeout=1800)
 if result.returncode:raise RuntimeError('MAIN UI test failed.')
 columns=query('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]);assert next(c for c in columns if c['COLUMN_NAME']=='reference')['COLUMN_TYPE']=='varchar(45)',columns
 assert query('SELECT reference FROM '+native.ident(SQL))[0]['reference']=='Saved through generated screen'
 assert not query('SELECT 1 FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+TABLE]),'Build interface must not add menus'
 assert not [r for r in m.records('AZ1333',prefix=TABLE) if r['strings'][4].strip()=='MD01'],'Notes must not be added to generated screen'
 print('PASS: independent SQL confirms edited field width, persisted sample value, no generated menu or Notes control.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[TABLE+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[TABLE+'%'])
  for name in ds.TABLES:
   cols={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
   if 'table_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[TABLE])
   elif 'field_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[TABLE+'%'])
  for catalog in ['AZ1339','AZ1333','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1002']:q.execute('DELETE FROM '+native.ident(ds.definition(catalog)['sqlName'])+' WHERE __legacy_key LIKE %s',[TABLE+'%'])
  q.execute('DELETE FROM azJavaClass WHERE __legacy_key LIKE %s',['EDIT'+TABLE+'%']);q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[TABLE]);q.execute('DROP TABLE IF EXISTS '+native.ident(SQL));q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 S.tearDownClass();schema_authoring.invalidate();print('PASS: disposable MAIN fixture and temporary accounts removed.')
