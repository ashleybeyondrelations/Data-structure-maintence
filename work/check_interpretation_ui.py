import sys,json,os,subprocess
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
import test_runtime as runtime
runtime.RuntimeTests.setUpClass()
try:
 data,_=runtime.request('/api/metadata/interpretations');assert len(data['records'])==123
 fields,_=runtime.request('/api/metadata/interpretations?table=MF4007');assert all(r.get('dictionaryFlag') for r in fields['records'] if r['record_kind']=='field')
 cookies=[]
 for handler in runtime.OPENER.handlers:
  if hasattr(handler,'cookiejar'):
   for cookie in handler.cookiejar:cookies.append({'name':cookie.name,'value':cookie.value,'domain':'127.0.0.1','path':'/','httpOnly':True,'secure':False,'sameSite':'Lax'})
 p=Path('work/interpretation-ui-session.json');p.write_text(json.dumps({'cookies':cookies}));p.chmod(0o600)
 result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_interpretation_ui.cjs'],capture_output=True,text=True)
 print(result.stdout);print(result.stderr);raise SystemExit(result.returncode)
finally:
 Path('work/interpretation-ui-session.json').unlink(missing_ok=True);runtime.RuntimeTests.tearDownClass()
