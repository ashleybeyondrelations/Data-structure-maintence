import sys,subprocess,json
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests
SessionTests.setUpClass()
try:
 r=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_bdk_page_flow.cjs'],input=json.dumps({'username':SessionTests.users['admin'],'password':SessionTests.password}),text=True,capture_output=True);print(r.stdout);print(r.stderr);sys.exit(r.returncode)
finally:SessionTests.tearDownClass()
