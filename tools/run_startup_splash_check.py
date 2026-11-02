"""Exercise startup/login/menu loading with disposable accounts and delayed responses."""
import json,os,shutil,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'outputs/prototype'))
from test_sessions import SessionTests
SessionTests.setUpClass()
try:
 result=subprocess.run([os.environ.get('NODE') or shutil.which('node') or 'node',str(ROOT/'tools/check_startup_splash.cjs')],input=json.dumps({'username':SessionTests.users['admin'],'password':SessionTests.password}),text=True,timeout=300)
 raise SystemExit(result.returncode)
finally:SessionTests.tearDownClass()
