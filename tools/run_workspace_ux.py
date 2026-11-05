import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from test_sessions import SessionTests as S
S.setUpClass()
try:
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_workspace_ux.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password}),text=True,timeout=600)
 if result.returncode:raise RuntimeError('Workspace UI check failed.')
finally:S.tearDownClass()
