"""Run the menu production selector browser check using disposable metadata/accounts."""
import json,os,shutil,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'outputs/prototype'))
from test_menu_production import MenuProductionTests as Fixture
Fixture.setUpClass()
try:
 result=subprocess.run([os.environ.get('NODE') or shutil.which('node') or 'node',str(ROOT/'tools/check_menu_production.cjs')],input=json.dumps({'username':Fixture.user['username'],'password':__import__('test_sessions').SessionTests.password}),text=True,timeout=480)
 raise SystemExit(result.returncode)
finally:Fixture.tearDownClass()
