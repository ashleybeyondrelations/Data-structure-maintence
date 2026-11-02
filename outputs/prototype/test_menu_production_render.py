import unittest
from erp import menu_generator
from test_unified_menus import fixture

class MenuProductionRenderTests(unittest.TestCase):
 def render(self,parameters,resolver=None):
  rows=fixture();rows[-1]['parameters']=parameters;header={'strings':['']*30,'numbers':['0']*150}
  return menu_generator.render(rows,{'group':'Z','studio':True,'menuAccess':True,'menuFlags':{}},{'AA9001MASTER':header},lambda *args:self.fail('Production reference fell through to an ordinary browser.'),{},production_route=resolver)
 def test_missing_or_unsupported_resolver_never_launches_unfiltered(self):
  for resolver in [None,lambda *args:{'reason':'Unsupported query'}]:
   _,pages,routes=self.render({'productionReference':{}},resolver);self.assertFalse(routes);self.assertEqual(pages['ROOT']['items'][0]['kind'],'unavailable')
 def test_unavailable_legacy_filter_is_not_ignored_when_reference_is_added(self):
  _,_,routes=self.render({'filter':'legacy expression','productionReference':{'group':'SYSTEM','item':'0030'}},lambda *args:self.fail('Ignored the unsupported menu filter.'));self.assertFalse(routes)
 def test_menu_identity_and_caption_survive_production_resolution(self):
  _,pages,routes=self.render({'productionReference':{'group':'SYSTEM','item':'0030'}},lambda *args:{'kind':'browser','productionKey':'SYSTEM      0030','title':'Production caption'})
  self.assertEqual(list(routes),['B']);self.assertEqual(routes['B']['productionKey'],'SYSTEM      0030');self.assertEqual(routes['B']['title'],'Browse');self.assertEqual(routes['B']['destinationTitle'],'Production caption')
 def test_production_security_denial_hides_destination(self):
  _,pages,routes=self.render({'productionReference':{'group':'SYSTEM','item':'0030'}},lambda *args:None);self.assertFalse(routes);self.assertFalse(pages)
if __name__=='__main__':unittest.main(verbosity=2)
