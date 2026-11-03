import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from test_sessions import SessionTests as S
from erp import navigation
S.setUpClass()
try:
 user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
 route=next(r['id'] for r in navigation.graph(user)['routes'].values() if r.get('kind')=='browser' and r['table']=='AZ1001' and not r.get('queryIndex') and not r.get('productionKey') and any(a['label']=='Update schema' for a in r['frameActions']))
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_schema_toolbar.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'route':route}),text=True,timeout=900)
 if result.returncode:raise RuntimeError('Schema toolbar browser check failed.')
finally:S.tearDownClass()
