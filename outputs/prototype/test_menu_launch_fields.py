import copy,json,unittest
from erp import menu_designer as d,metadata as m
import test_menu_production as fixture
PAGE=fixture.PAGE
class MenuLaunchFieldTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):fixture.MenuProductionTests.setUpClass();cls.user=fixture.MenuProductionTests.user;cls.client=fixture.MenuProductionTests.client
 @classmethod
 def tearDownClass(cls):fixture.MenuProductionTests.tearDownClass()
 def test_stored_metadata_and_launch_fields_are_returned(self):
  doc=d.document(PAGE);button=doc['groups'][0]['buttons'][0];self.assertEqual(button['stored']['node_id'],button['id']);self.assertEqual(button['stored']['parameters'],button['parameters']);self.assertEqual(doc['stored']['node_id'],PAGE)
 def test_index_and_toolbar_save_and_clear_preserve_other_parameters(self):
  before=d.document(PAGE);doc=copy.deepcopy(before);button=doc['groups'][0]['buttons'][0];button['parameters']['queryIndex']='MASTER'
  try:
   saved=d.save(self.user,{'pages':[doc]})['pages'][0];actual=next(b for b in saved['groups'][0]['buttons'] if b['id']==button['id']);self.assertEqual(actual['parameters']['queryIndex'],'MASTER');self.assertEqual(actual['parameters']['toolbar'],'MASTER');self.assertEqual(actual['parameters']['productionReference'],button['parameters']['productionReference'])
   actual['parameters'].pop('queryIndex');result=d.save(self.user,{'pages':[saved]})['pages'][0];actual=next(b for b in result['groups'][0]['buttons'] if b['id']==button['id']);self.assertNotIn('queryIndex',actual['parameters']);self.assertEqual(actual['parameters']['toolbar'],'MASTER')
  finally:
   doc=d.document(PAGE)
   for b in doc['groups'][0]['buttons']:b['parameters']=next(o for o in before['groups'][0]['buttons'] if o['id']==b['id'])['parameters']
   d.save(self.user,{'pages':[doc]})
 def test_clearing_production_reference_keeps_explicit_index(self):
  before=d.document(PAGE);doc=copy.deepcopy(before);button=doc['groups'][0]['buttons'][0];button['parameters'].pop('productionReference');button['parameters']['queryIndex']='MASTER'
  try:
   saved=d.save(self.user,{'pages':[doc]})['pages'][0];actual=next(b for b in saved['groups'][0]['buttons'] if b['id']==button['id']);self.assertNotIn('productionReference',actual['parameters']);self.assertEqual(actual['stored']['parameters']['queryIndex'],'MASTER');self.assertEqual(actual['parameters']['toolbar'],'MASTER')
  finally:
   doc=d.document(PAGE)
   for b in doc['groups'][0]['buttons']:b['parameters']=next(o for o in before['groups'][0]['buttons'] if o['id']==b['id'])['parameters']
   d.save(self.user,{'pages':[doc]})
 def test_invalid_index_or_toolbar_rejected(self):
  for key in ['queryIndex','toolbar']:
   doc=d.document(PAGE);doc['groups'][0]['buttons'][0]['parameters'][key]='NOPE'
   with self.subTest(key=key),self.assertRaises(ValueError):d.save(self.user,{'pages':[doc]})
 def test_standard_lookup_is_scoped_to_matching_browser_and_supports_edit(self):
  data=self.client.request('/api/lookup?table=MF4317&browser=MF4317MASTER&context=lookup&destinationBrowser=MF4317MASTER&q=TST')[0]
  self.assertGreaterEqual(data['total'],2);self.assertEqual(data['editAction']['containerKey'],'MF4317MASTER')
  for row in m.records('MF4317',keys=[r['key'] for r in data['rows']]):self.assertEqual(''.join(v.strip() for v in row['strings'][2:5]),'MF4317MASTER')
 def test_unregistered_lookup_destination_rejected(self):
  with self.assertRaises(ValueError):d.production_lookup_plan(self.user,'MF4317NOPE')
if __name__=='__main__':unittest.main(verbosity=2)
