import sys,json,subprocess
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests
from erp.db import query
SessionTests.setUpClass()
try:
 parent=query('SELECT parent_id FROM interface_test_parents WHERE sample_code=%s',['SAMPLE-ALPHA'])[0]['parent_id']
 expected=[str(r['child_id']) for r in query('SELECT child_id FROM interface_test_children WHERE parent_id=%s ORDER BY child_id',[parent])]
 r=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_parent_touch.cjs'],input=json.dumps({'username':SessionTests.users['admin'],'password':SessionTests.password,'parent':str(parent),'children':expected}),text=True)
 raise SystemExit(r.returncode)
finally:SessionTests.tearDownClass()
