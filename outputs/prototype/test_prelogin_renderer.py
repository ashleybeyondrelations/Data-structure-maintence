"""The renderer receives a public projection; record APIs stay authenticated."""
import copy,json,unittest,urllib.error
from unittest.mock import patch
from erp import app_surfaces,frames,metadata as m
from test_sessions import Client
class PreloginRendererTests(unittest.TestCase):
 def test_definition_is_shared_shape_with_server_side_skips(self):
  with patch.object(frames,'run',side_effect=AssertionError('Record evaluator must not run')):
   spec=app_surfaces.login();d=spec['rendererDefinition']
  self.assertEqual(d['context'],'prelogin');self.assertEqual(d['panels'],[])
  self.assertEqual([a['operation'] for a in d['commands']],['login'])
  self.assertFalse(d['capabilities']['recordRead']);self.assertFalse(d['capabilities']['recordWrite'])
  fields=d['screens'][d['header']]['fields'];self.assertEqual(len(fields),5)
  self.assertNotIn('group',{f['role'] for f in fields})
  for screen in d['screens'].values():
   self.assertEqual(screen['embeddedBrowsers'],[])
   for f in screen['fields']:
    self.assertIsNone(f['lookup']);self.assertNotIn('default',f);self.assertNotIn('relatedRead',f);self.assertNotIn('hooksPresent',f)
  self.assertNotIn('native',d)
 def test_feature_hidden_fields_are_omitted_from_renderer(self):
  from erp.login_actions import definition,renderer_definition
  spec=copy.deepcopy(definition());next(f for f in spec['fields'] if f['role']=='remember')['hidden']=True
  d=renderer_definition(spec)
  self.assertNotIn('remember',{f['role'] for f in d['screens'][d['header']]['fields']})
 def test_anonymous_context_cannot_enable_runtime_services(self):
  c=Client();d,_=c.request('/api/login-screen');self.assertEqual(d['rendererDefinition']['context'],'prelogin')
  for path,body in [('/api/frame?screen=HR7020LOGTMP',None),('/api/lookup?table=HR7020',None),('/api/screen?id=HR7020TMPSEC',None),('/api/designer/document?id=HR7020LOGTMP',None),('/api/temporary-objects?id=forged',None),('/api/frame/evaluate',{'screen':'HR7020LOGTMP','context':'prelogin','event':'open'}),('/api/frame/command',{'screen':'HR7020LOGTMP','action':'forged','context':'prelogin'}),('/api/draft',{'screen':'HR7020LOGTMP','context':'prelogin','values':{}})]:
   with self.subTest(path=path):
    with self.assertRaises(urllib.error.HTTPError) as e:c.request(path,body)
    self.assertEqual(e.exception.code,401);e.exception.close()
  with self.assertRaises(urllib.error.HTTPError) as e:c.request('/api/login-screen?frame=AR2011MASTER')
  self.assertEqual(e.exception.code,403);e.exception.close()
if __name__=='__main__':unittest.main()
