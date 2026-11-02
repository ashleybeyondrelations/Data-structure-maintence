import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from test_sessions import SessionTests as S
from erp.db import query
S.setUpClass();before=query('SELECT COUNT(*) n FROM interface_test_parents')[0]['n']
try:
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_command_guard.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password}),text=True,timeout=300)
 if result.returncode:raise RuntimeError('Command guard browser regression failed.')
 assert query('SELECT COUNT(*) n FROM interface_test_parents')[0]['n']==before
finally:S.tearDownClass()
