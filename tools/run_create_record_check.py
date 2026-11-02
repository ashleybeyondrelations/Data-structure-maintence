"""Create/cancel/save through native and BDK class-backed toolbar actions."""
import json,os,subprocess,sys,uuid
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import native,navigation,metadata as m
from erp.db import query,connect
from test_sessions import SessionTests as S
S.setUpClass();user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}};tag='CREATE-'+uuid.uuid4().hex[:12];suffix='CR'+uuid.uuid4().hex[:4].upper();spec=native.definition('AZ1791');by={c['name']:c['code'] for c in spec['columns']};source=None
try:
 assert not m.records('AZ1033',keys=['AZ1792'+suffix]);assert not m.records('AZ1039',keys=['AZ1792'+suffix]);source=native.save('AZ1791','',{by['sample_code']:'OLD-'+uuid.uuid4().hex[:12],by['name']:tag+' old'},None,spec['token'],user)['key']
 graph=navigation.graph(user)
 def route(table):return next(r['id'] for r in graph['routes'].values() if r.get('kind')=='browser' and r['table']==table and not r.get('queryIndex') and not r.get('productionKey') and any(a.get('recordOperation')=='new' and not a['reason'] for a in r['frameActions']))
 payload={'username':S.users['admin'],'password':S.password,'parentRoute':route('AZ1791'),'screenRoute':route('AZ1033'),'containerRoute':route('AZ1039'),'tag':tag,'sampleCode':'NEW-'+uuid.uuid4().hex[:12],'screenSuffix':suffix}
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_create_record.cjs')],input=json.dumps(payload),text=True,timeout=900)
 if result.returncode:raise RuntimeError('Create toolbar browser check failed.')
 assert query('SELECT COUNT(*) n FROM interface_test_parents WHERE name LIKE %s',[tag+'%'])[0]['n']==2
 assert native.get('AZ1791',source,user)['native']['name']==tag+' old';assert m.records('AZ1033',keys=['AZ1792'+suffix]);assert m.records('AZ1039',keys=['AZ1792'+suffix]);print('PASS: native SQL confirms both inserts and the selected original remains unchanged.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM interface_test_parents WHERE name LIKE %s',[tag+'%']);q.execute('DELETE FROM azJavaFrame WHERE __legacy_key=%s',['AZ1792'+suffix]);q.execute('DELETE FROM azScreenForm WHERE __legacy_key=%s',['AZ1792'+suffix]);q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 S.tearDownClass()
