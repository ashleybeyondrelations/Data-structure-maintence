import sys,json,subprocess
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
import test_runtime as runtime
from erp import metadata as m
from urllib.parse import quote
runtime.RuntimeTests.setUpClass()
try:
 menus,_=runtime.request('/api/menu');routes=[i for p in menus['pages'].values() for i in p['items'] if i['kind']=='browser' and i['table']=='AA9001'];assert routes
 route,_=runtime.request('/api/route?id='+quote(routes[0]['id']));assert route['frameAction']['containerKey']==route['screen'];assert 'target' not in route['frameAction'];assert route['frameAction']['tab'] is None
 frame,_=runtime.request('/api/frame?screen='+quote(route['screen'])+'&launch=browser');assert frame['kind']=='java_container';assert frame['headerContent']['kind']=='bdk_content_frame'
 cookies=[]
 for handler in runtime.OPENER.handlers:
  if hasattr(handler,'cookiejar'):
   for c in handler.cookiejar:cookies.append({'name':c.name,'value':c.value,'domain':'127.0.0.1','path':'/','httpOnly':True,'secure':False,'sameSite':'Lax'})
 path=Path('work/typed-container-session.json');path.write_text(json.dumps({'cookies':cookies,'route':routes[0]['id']}));path.chmod(0o600)
 result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_typed_container_ui.cjs'],capture_output=True,text=True);print(result.stdout);print(result.stderr);raise SystemExit(result.returncode)
finally:
 Path('work/typed-container-session.json').unlink(missing_ok=True);runtime.RuntimeTests.tearDownClass()
