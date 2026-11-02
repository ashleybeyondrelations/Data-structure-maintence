import unittest
from unittest.mock import patch
from erp import studio_actions
from erp.toolbar import frame_actions,resolve_launch

def row(key):return {'key_text':key,'strings':['']*75,'numbers':['0']*35}
class StudioActionTests(unittest.TestCase):
 def fixtures(self,key='WEB:SCREEN:EDIT'):
  browser=row('AZ1039VISUAL');tool=row('AZ1039VISUAL80');tool['strings'][9]=key;class_row=row(key);class_row['strings'][15]=studio_actions.MODULE;class_row['strings'][16]=studio_actions.ACTIONS[key]['method'];return browser,tool,{key:class_row}
 def test_registered_class_maps_to_implemented_method(self):
  browser,tool,classes=self.fixtures();action=studio_actions.action(browser['key_text'],tool,{'studio':True},classes)
  self.assertEqual(action['classMethod'],'screenEdit');self.assertEqual(action['studioOperation'],'screen-edit');self.assertIsNone(action['reason'])
 def test_missing_or_modified_class_is_unavailable(self):
  browser,tool,classes=self.fixtures();self.assertIn('not registered',studio_actions.action(browser['key_text'],tool,{'studio':True},{})['reason'])
  classes['WEB:SCREEN:EDIT']['strings'][16]='arbitraryJavascript'
  self.assertIn('no supported',studio_actions.action(browser['key_text'],tool,{'studio':True},classes)['reason'])
 def test_studio_and_catalog_scope_are_required(self):
  browser,tool,classes=self.fixtures();self.assertIsNotNone(studio_actions.action(browser['key_text'],tool,{'studio':False},classes)['reason'])
  self.assertIsNotNone(studio_actions.action('AA9001MASTER',tool,{'studio':True},classes)['reason'])
 def test_direct_frame_classes_are_not_looked_up(self):
  browser,tool,_=self.fixtures();tool['strings'][9]='EDITAA9001MASTER'
  with patch('erp.studio_actions.registry',side_effect=AssertionError('No class lookup for direct frames')):self.assertIsNone(studio_actions.action(browser['key_text'],tool,{'studio':True}))
 def test_toolbar_dispatch_requires_selection_and_existing_record(self):
  browser,tool,classes=self.fixtures()
  with patch('erp.studio_actions.registry',return_value=classes),patch('erp.studio_actions.m.epoch',return_value='test'):
   action=frame_actions(browser['key_text'],{'group':'Z','studio':True},{},header=browser,tools=[tool])[0]
  route={'id':'CATALOG','table':'AZ1039','frameActions':[action]}
  with self.assertRaises(ValueError):resolve_launch(route,tool['key_text'],[],{'studio':True})
  with patch('erp.native.table_definition',return_value=None),patch('erp.toolbar.m.records',return_value=[row('AA9001MASTER')]):self.assertEqual(resolve_launch(route,tool['key_text'],['AA9001MASTER'],{'studio':True})['action']['classMethod'],'screenEdit')
 def test_new_container_is_blank_not_copy(self):
  browser,tool,classes=self.fixtures('WEB:SCREEN:NEW');tool['numbers'][8]='1';tool['numbers'][10]='1'
  with patch('erp.studio_actions.registry',return_value=classes),patch('erp.studio_actions.m.epoch',return_value='test'):
   action=frame_actions(browser['key_text'],{'group':'Z','studio':True},{},header=browser,tools=[tool])[0]
  self.assertFalse(action['copyOnCreate']);self.assertFalse(action['requiresSelection']);self.assertIsNone(action['reason'])
 def test_readonly_toolbar_cannot_open_an_editing_utility(self):
  browser,tool,classes=self.fixtures();tool['numbers'][3]='1'
  self.assertIn('view-only',studio_actions.action(browser['key_text'],tool,{'studio':True},classes)['reason'])
 def test_incompatible_creation_flags_are_rejected(self):
  browser,tool,classes=self.fixtures('WEB:SCREEN:NEW');tool['numbers'][8]='1'
  self.assertIn('copying',studio_actions.action(browser['key_text'],tool,{'studio':True},classes)['reason'])
  browser,tool,classes=self.fixtures();tool['numbers'][9]='1'
  self.assertIn('selected',studio_actions.action(browser['key_text'],tool,{'studio':True},classes)['reason'])
if __name__=='__main__':unittest.main()
