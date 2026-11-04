"""Browser/lookup chooser, Studio entry points and scoped toolbar write regression."""
import copy,json,subprocess,unittest,urllib.error
from pathlib import Path
from erp import metadata as m,native,browser_designer as designer
from erp.db import connect,query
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
  preview_body={'browser':'AZ1018MASTER','context':'browser','fields':['AZ1018A001','AZ1018A027'],'sort':['AZ1018A001','AZ1018A027']}
  page=admin.request('/api/browser-designer/preview',preview_body)[0]
  self.assertGreater(page['total'],25);self.assertEqual(len(page['rows']),25)
  ranks=[tuple(len(str(r['values'][k] or '').strip()) for k in preview_body['sort']) for r in page['rows']];self.assertEqual(ranks,sorted(ranks,reverse=True))
  column=m.records('AZ1002',keys=['AZ1018A001'])[0]['strings'][3].strip()
  maximum=query('SELECT MAX(CHAR_LENGTH(TRIM('+native.ident(column)+'))) n FROM azBrowser')[0]['n'];self.assertEqual(ranks[0][0],maximum)
  preview_body['sort'].reverse();page=admin.request('/api/browser-designer/preview',preview_body)[0];self.assertEqual(page['sort'],preview_body['sort'])
  ranks=[tuple(len(str(r['values'][k] or '').strip()) for k in preview_body['sort']) for r in page['rows']];self.assertEqual(ranks,sorted(ranks,reverse=True))
  tester.expect_status(low,'/api/browser-designer/preview',403,preview_body)
  tester.expect_status(admin,'/api/browser-designer/preview',403,{**preview_body,'fields':['HR7020A001'],'sort':[]})
  native_page=admin.request('/api/browser-designer/preview',{'browser':'AZ1791MASTER','context':'lookup','fields':['AZ1791C000','AZ1791A001'],'sort':['AZ1791A001']})[0];self.assertIn('rows',native_page)
  node=str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
  result=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps({'base':harness.BridgeLiveTests.base,'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'browser':BROWSER}),text=True,capture_output=True,timeout=180)
  self.assertEqual(result.returncode,0,result.stdout+'\n'+result.stderr);print(result.stdout)

class PreviewReadTests(unittest.TestCase):
 def test_preview_pages_are_stable_and_sort_across_page_boundary(self):
  user={'username':'PREVIEW_TEST','studio':True,'group':'Z'}
  body={'browser':'AZ1018MASTER','context':'browser','fields':['AZ1018A001','AZ1018A027'],'sort':['AZ1018A001','AZ1018A027']}
  first=designer.preview(user,body);second=designer.preview(user,{**body,'offset':25})
  self.assertEqual(first['total'],second['total']);self.assertEqual(second['offset'],25)
  self.assertFalse({r['key'] for r in first['rows']}&{r['key'] for r in second['rows']})
  rows=first['rows']+second['rows'];rank=[tuple(len(str(r['values'][k] or '').strip()) for k in body['sort']) for r in rows]
  self.assertEqual(rank,sorted(rank,reverse=True));self.assertEqual(first['rows'],designer.preview(user,body)['rows'])
