"""Browser lookup editing against disposable Parent/Child records and accounts."""
import json,os,shutil,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
import test_sessions as sessions
from test_native_embedded import NativeEmbeddedTests
from erp import native
fixture=NativeEmbeddedTests();fixture.setUp();sessions.SessionTests.setUpClass()
try:
 result=subprocess.run([os.environ.get('NODE') or shutil.which('node') or 'node',str(ROOT/'tools/check_lookup_edit.cjs')],input=json.dumps({'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'parent':fixture.parents[0],'child':fixture.children[0],'search':fixture.parents[0]}),text=True,timeout=480)
 if result.returncode:raise RuntimeError('Lookup browser check failed.')
 user={'username':'LOOKUP_TEST','studio':True,'group':'Z'}
 assert native.get('AZ1791',fixture.parents[0],user)['native']['name']=='Lookup edited parent'
 assert native.get('AZ1792',fixture.children[0],user)['native']['name']=='Embedded child'
 print('PASS: native SQL contains only the explicitly saved related edit; cancelled and unsaved form edits were not written.')
finally:fixture.cleanup();sessions.SessionTests.tearDownClass()
