import unittest
from unittest.mock import patch
from erp import frames
from erp.screen_links import container_target,content_target,implementation_target,tab_number
class TypedScreenLinkTests(unittest.TestCase):
 def test_java_container_and_bdk_content_are_different_types(self):
  self.assertEqual(container_target('AA','9001','MASTER')['kind'],'java_container')
  self.assertEqual(content_target('AA9001TABCTL')['kind'],'bdk_content_frame')
 def test_zero_and_blank_tab_mean_default(self):
  for value in [None,'',0,'000000']:self.assertIsNone(tab_number(value))
  self.assertEqual(tab_number('001000'),1000)
 def test_implementation_alias_does_not_change_container_identity(self):
  target=implementation_target('MF4050BAR030','PLANER');self.assertEqual(target['id'],'MF4050PLANER');self.assertEqual(target['kind'],'java_container_implementation')
  self.assertEqual(implementation_target('MF4050BAR030','')['id'],'MF4050BAR030')
 def test_legacy_symbol_uses_container_owner_like_java_loader(self):self.assertEqual(implementation_target('MF4050BAR030','EDITAA9001PLANER')['id'],'MF4050PLANER')
 @patch('erp.frames.container_actions',return_value=[])
 def test_container_does_not_require_a_same_named_bdk_frame(self,_):
  frame={'key_text':'AA9001MASTER','strings':['']*40};frame['strings'][1]='Container';frame['strings'][6]='ALT001';frame['strings'][15]='TABCTL';tab={'key_text':'AA9001MASTER001000','strings':['']*30};tab['strings'][11:14]=['AA','9001','TAB010'];tab['strings'][1]='Details'
  members={'AA9001TABCTL':{'id':'AA9001TABCTL','fields':[]},'AA9001TAB010':{'id':'AA9001TAB010','fields':[]}}
  def definition(key):
   if key not in members:raise KeyError(key)
   return members[key],False
  with patch('erp.frames.m.records',side_effect=lambda table,**kw:[frame] if table=='AZ1039' else [tab]),patch('erp.frames.m.definition',side_effect=definition),patch('erp.frames.m.epoch',return_value='typed-test'):
   result=frames.definition('AA9001MASTER')
  self.assertEqual(result['kind'],'java_container');self.assertEqual(result['header'],'AA9001TABCTL');self.assertEqual(result['panels'][0]['contentTarget']['kind'],'bdk_content_frame');self.assertEqual(result['panels'][0]['tabId'],1000);self.assertEqual(result['implementationTarget']['containerId'],'ALT001');self.assertNotIn('AA9001MASTER',result['screens'])
 def test_bdk_content_requires_explicit_container_to_launch(self):
  with patch('erp.frames.m.records',return_value=[]),patch('erp.frames.m.definition') as content:
   with self.assertRaisesRegex(KeyError,'No container is defined'):frames.definition('AA9001TABSEC')
   content.assert_not_called()
if __name__=='__main__':unittest.main()
