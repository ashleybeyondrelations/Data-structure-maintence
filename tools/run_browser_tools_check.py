"""Disposable browser-tool UI and SQL persistence regression."""
import json,os,subprocess,sys,uuid
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from test_sessions import SessionTests as S
from erp import native,navigation
from erp.db import query,connect
S.setUpClass();tag='Browser tools '+uuid.uuid4().hex[:12];user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
spec=native.definition('AZ1791');by={c['name']:c['code'] for c in spec['columns']};key=None
try:
 key=native.save('AZ1791','',{by['name']:tag,by['sample_code']:'BT-'+uuid.uuid4().hex[:16]},None,spec['token'],user)['key']
 route=next(r['id'] for r in navigation.graph(user)['routes'].values() if r.get('kind')=='browser' and r['table']=='AZ1791' and not r.get('productionKey') and not r.get('queryIndex'))
 payload={'username':S.users['admin'],'operator':S.users['operator'],'password':S.password,'route':route,'key':key,'name':tag,'cloneCode':'BT-CLONE-'+uuid.uuid4().hex[:12]}
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_browser_tools.cjs')],input=json.dumps(payload),text=True,timeout=900)
 if result.returncode:raise RuntimeError('Browser tools UI check failed.')
 assert not query('SELECT 1 FROM '+native.ident(spec['sqlName'])+' WHERE name=%s',[tag]);print('PASS: native SQL confirms source and clone deleted.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE name=%s',[tag])
  q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]])
 S.tearDownClass()
