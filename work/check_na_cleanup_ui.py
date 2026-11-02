import json,sys,subprocess
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests
SessionTests.setUpClass()
try:
 result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_na_cleanup_ui.cjs'],input=json.dumps({'username':SessionTests.users['admin'],'password':SessionTests.password}),text=True,capture_output=True)
 print(result.stdout);print(result.stderr);raise SystemExit(result.returncode)
finally:SessionTests.tearDownClass()
