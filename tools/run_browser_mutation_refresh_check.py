"""Disposable paginated browser refresh check, preserving active query state."""
import json,os,subprocess,sys,uuid
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import native,navigation
from erp.db import query,connect
from test_sessions import SessionTests as S
S.setUpClass();user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}};tag='REFRESH-'+uuid.uuid4().hex[:12];spec=native.definition('AZ1791');by={c['name']:c['code'] for c in spec['columns']}
try:
 for i in range(26):native.save('AZ1791','',{by['name']:tag,by['sample_code']:tag[:18]+str(i).zfill(2)},None,spec['token'],user)
 route=next(r['id'] for r in navigation.graph(user)['routes'].values() if r.get('kind')=='browser' and r['table']=='AZ1791' and not r.get('productionKey') and not r.get('queryIndex'))
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_browser_mutation_refresh.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'route':route,'tag':tag,'codes':['R1-'+uuid.uuid4().hex[:15],'R2-'+uuid.uuid4().hex[:15],'R3-'+uuid.uuid4().hex[:15]]}),text=True,timeout=900)
 if result.returncode:raise RuntimeError('Browser mutation refresh regression failed.')
 assert query('SELECT COUNT(*) n FROM '+native.ident(spec['sqlName'])+' WHERE name=%s',[tag])[0]['n']==28;print('PASS: native SQL confirms all three clones and the one deletion.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE name=%s',[tag]);q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]])
 S.tearDownClass()
