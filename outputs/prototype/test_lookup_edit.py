import unittest
from unittest.mock import patch
from erp import lookup_edit as e
USER={'username':'LOOKUP_TEST','studio':True,'group':'Z'}
class LookupEditTests(unittest.TestCase):
 def test_invalid_table_rejected_before_resolution(self):
  for value in ['bad',None,'AA9001;DROP']:
   with self.assertRaises(ValueError):e.target(USER,value)
 def test_launch_keeps_composite_key_and_uses_server_resolved_editor(self):
  key='AB          0012'
  with patch.object(e,'target',return_value={'containerKey':'AA9001MASTER','reason':None}),patch.object(e.native,'table_definition',return_value=None),patch.object(e.m,'records',return_value=[{'key_text':key}]) as read:
   result=e.launch(USER,{'table':'AA9001','browser':'AA9001MASTER','key':key,'screen':'HR7020MASTER'})
   self.assertEqual(result['key'],key);self.assertEqual(result['action']['containerKey'],'AA9001MASTER');self.assertTrue(result['action']['isolated']);self.assertFalse(result['action']['create']);read.assert_called_once_with('AA9001',keys=[key])
 def test_unauthorized_editor_cannot_be_forged(self):
  with patch.object(e,'target',return_value={'containerKey':None,'reason':'Not authorized'}),self.assertRaises(PermissionError):e.launch(USER,{'table':'AA9001','key':'one'})
 def test_missing_record_cannot_open_as_new(self):
  with patch.object(e,'target',return_value={'containerKey':'AA9001MASTER','reason':None}),patch.object(e.native,'table_definition',return_value=None),patch.object(e.m,'records',return_value=[]),self.assertRaisesRegex(ValueError,'no longer exists'):e.launch(USER,{'table':'AA9001','key':'gone'})
 def test_existing_permissions_and_save_capability_gate_target(self):
  row={'strings':['']*40,'numbers':['0']*93}
  with patch.object(e.nav,'require_table'),patch.object(e.nav,'require_screen'),patch.object(e.native,'require_access'),patch.object(e.native,'table_definition',return_value=None),patch.object(e.m,'records',return_value=[row]),patch.object(e.frames,'definition',return_value={'screens':{},'table':'AA9001'}),patch.object(e.frames,'launch_problem',return_value=None),patch.object(e.frame_commands,'require_operation',side_effect=ValueError('Save requires an adapter')):
   result=e.target(USER,'AA9001');self.assertIsNone(result['containerKey']);self.assertIn('adapter',result['reason'])
if __name__=='__main__':unittest.main(verbosity=2)
