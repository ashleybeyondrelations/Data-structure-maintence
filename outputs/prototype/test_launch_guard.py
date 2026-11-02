import unittest
from unittest.mock import patch
from erp.frames import launch_problem
class LaunchGuardTests(unittest.TestCase):
 def frame(self,table='AA9001',**field):return {'warnings':[],'screens':{'one':{'table':table,'fields':[field] if field else []}}}
 def test_missing_panel_blocks_partial_frame(self):
  f=self.frame();f['warnings']=[{'code':'missing-screen'}]
  self.assertIn('screen reference',launch_problem(f))
 @patch('erp.frames.m.records',return_value=[])
 def test_missing_table_blocks_launch(self,_):self.assertIn('table reference',launch_problem(self.frame()))
 @patch('erp.frames.m.records',return_value=[{}])
 def test_missing_editable_field_blocks_launch(self,_):self.assertIn('field reference',launch_problem(self.frame(resolved=False,control='INPUTE')))
 @patch('erp.frames.m.records',return_value=[{}])
 def test_complete_frame_and_unbound_labels_allowed(self,_):
  self.assertIsNone(launch_problem(self.frame(resolved=True,control='INPUTE')))
  self.assertIsNone(launch_problem(self.frame(resolved=False,control='LABEL')))
 @patch('erp.frames.m.records',return_value=[])
 def test_transient_object_does_not_need_physical_table(self,_):self.assertIsNone(launch_problem(self.frame(table='MF4999')))
if __name__=='__main__':unittest.main()
