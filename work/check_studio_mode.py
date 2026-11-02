"""Real-browser checks using disposable accounts; no business/design records saved."""
import json,subprocess,sys
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests

SessionTests.setUpClass()
try:
 result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_studio_mode.cjs'],input=json.dumps({'admin':SessionTests.users['admin'],'operator':SessionTests.users['operator'],'password':SessionTests.password}),text=True)
 raise SystemExit(result.returncode)
finally:SessionTests.tearDownClass()
