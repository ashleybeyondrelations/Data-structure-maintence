import unittest
from unittest.mock import patch
from erp import production,toolbar

def row(key):return {'key_text':key,'strings':['']*75,'numbers':['0']*151}
class ProductionBrowserTests(unittest.TestCase):
 def test_selected_record_and_literal_arguments_are_data_not_code(self):
  tool=row('MF4317MASTER01');tool['strings'][9]='SCREEN_CODE LAUNCH_PROBR';tool['strings'][17]='MF4317'
  self.assertEqual(production.reference(tool),{'selected':True})
  tool['strings'][9]='SCREEN_CODE LAUNCHBROWSER';tool['strings'][17]='"BROW BUTTONS", "0100"'
  self.assertEqual(production.reference(tool),{'group':'BROW BUTTONS','item':'0100'})
  tool['strings'][17]='"BROW BUTTONS", arbitraryJava()';self.assertIsNone(production.reference(tool))
 def test_existing_direct_fields_take_precedence(self):
  tool=row('AA9001MASTER03');tool['strings'][19:21]=['SYSTEM','100']
  self.assertEqual(production.reference(tool),{'group':'SYSTEM','item':'100'})
 def test_numeric_child_identity_and_case_match_legacy_references(self):
  definition=row('SYSTEM      0100');self.assertTrue(production.matches(definition,{'group':'System','item':'100'}))
  self.assertEqual(production.destination({'productionReference':{'selected':True}},definition['key_text'].strip(),[definition]),'PRODUCTION:SYSTEM      0100')
 def test_missing_or_filtered_definition_does_not_open_unrestricted(self):
  action={'productionReference':{'group':'BROW BUTTONS','item':'9999'}}
  with self.assertRaises(ValueError):production.destination(action,'',[])
  definition=row('BROW BUTTONS9999');definition['strings'][6]='x = 1'
  with patch.object(production,'query_plan',side_effect=ValueError('Unsupported query')),self.assertRaises(ValueError):production.destination(action,'',[definition])
 def test_destination_honors_features_and_browser_security(self):
  definition=row('SYSTEM      0100');definition['strings'][2:5]=['MF','4035','ORDERP'];header=row('MF4035ORDERP');user={'group':'A'}
  header['strings'][22]='Z';self.assertIsNone(production.description(definition,user,{}, {'MF4035ORDERP':header},{}))
  header['strings'][22]='A';definition['strings'][10]='FEATURE';self.assertIsNone(production.description(definition,user,{}, {'MF4035ORDERP':header},{}))
  self.assertEqual(production.description(definition,user,{'FEATURE':True},{'MF4035ORDERP':header},{})['browser'],'MF4035ORDERP')
 def test_toolbar_exposes_launch_without_a_container_or_class_lookup(self):
  browser=row('MF4317MASTER');tool=row('MF4317MASTER01');tool['strings'][9]='SCREEN_CODE LAUNCH_PROBR';tool['strings'][17]='MF4317'
  action=toolbar.frame_actions(browser['key_text'],{'group':'Z'},{},header=browser,tools=[tool])[0]
  self.assertEqual(action['kind'],'browser');self.assertIsNone(action['reason']);self.assertTrue(action['requiresSelection'])
if __name__=='__main__':unittest.main()
