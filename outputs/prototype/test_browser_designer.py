"""Browser/lookup chooser, Studio entry points and scoped toolbar write regression."""
import copy,json,subprocess,unittest,urllib.error
from pathlib import Path
from erp import metadata as m,native,browser_designer as designer
from erp.db import connect
from register_native import Registrar
import test_bridge_live as harness
import test_sessions as sessions
BROWSER='AZ1018ZZBFX1';TOOLBAR='AZ1018ZZTFX1';TOOL=TOOLBAR+'01'
class BrowserDesignerTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  harness.BridgeLiveTests.setUpClass()
  with connect() as db,db.cursor() as q:
   db.begin();reg=Registrar(q,['AZ1018','AZ1312'])
   for table,source,key in [('AZ1018','AZ1018MASTER',BROWSER),('AZ1312','AZ1018MASTER01',TOOL)]:
    if m.records(table,keys=[key]):raise RuntimeError('Fixture key already exists.')
    row=copy.deepcopy(m.records(table,keys=[source])[0]);row['key_text']=key;row['strings'][0]=key;row['strings'][1]='Disposable browser designer test'
    if table=='AZ1018':row['strings'][27]='ZZTFX1'
    reg.put(table,row)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  native.invalidate();m.CACHE.clear()
 @classmethod
 def tearDownClass(cls):
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM azToolbarTool WHERE toolbarToolKey=%s',[TOOL]);q.execute('DELETE FROM azBrowser WHERE browserKey=%s',[BROWSER]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  native.invalidate();m.CACHE.clear();harness.BridgeLiveTests.tearDownClass()
 def test_studio_scope_roundtrip_and_browser_ui(self):
  admin=sessions.SessionTests().user('admin');low=sessions.SessionTests().user('low');tester=sessions.SessionTests()
  path='/api/browser-designer/toolbar?browser='+BROWSER
  tester.expect_status(low,path,403)
  before=admin.request(path)[0];self.assertEqual(before['toolbar'],TOOLBAR);self.assertEqual(len(before['tools']),1)
  tool=before['tools'][0];body={'browser':BROWSER,'toolbar':TOOLBAR,'id':TOOL,'version':tool['version'],'schemaToken':before['schemaToken'],'values':{'AZ1312A002':'Changed label'}}
  try:after=admin.request('/api/browser-designer/toolbar',body)[0]
  except urllib.error.HTTPError as error:self.fail(error.read().decode())
  self.assertEqual(after['tools'][0]['values']['AZ1312A002'],'Changed label')
  tester.expect_status(admin,'/api/browser-designer/toolbar',409,body)
  tester.expect_status(admin,'/api/browser-designer/toolbar',400,{**body,'id':'AZ1018MASTER01'})
  tester.expect_status(admin,'/api/browser-designer/toolbar',400,{**body,'values':{'AZ1312C000':'XX'}})
  self.assertEqual(after['tools'][0]['values']['AZ1312A003'],tool['values']['AZ1312A003'])
  node=str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
  result=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps({'base':harness.BridgeLiveTests.base,'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'browser':BROWSER}),text=True,capture_output=True,timeout=180)
  self.assertEqual(result.returncode,0,result.stdout+'\n'+result.stderr);print(result.stdout)
