import sys,subprocess,json
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests
SessionTests.setUpClass()
try:
 result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_app_surfaces.cjs'],input=json.dumps({'username':SessionTests.users['admin'],'password':SessionTests.password}),text=True,capture_output=True)
 print(result.stdout);print(result.stderr);sys.exit(result.returncode)
finally:SessionTests.tearDownClass()
