import unittest
from unittest.mock import patch
from erp import navigation as nav
class StudioScreenAccessTests(unittest.TestCase):
 def test_declared_studio_screen_does_not_require_menu_rebuild(self):
  with patch.object(nav,'graph',side_effect=AssertionError('Unnecessary menu rebuild')),patch.object(nav.m,'records',return_value=[{}]),patch('erp.migration_policy.archived_note_log_tables',return_value=set()):nav.require_screen({'studio':True},'AA9001MASTER')
 def test_unknown_or_archived_studio_screen_is_rejected(self):
  for screen,archive in [('AA9001NOPE',set()),('AA9012MASTER',{'AA9012'})]:
   with patch.object(nav.m,'records',return_value=[]),patch('erp.migration_policy.archived_note_log_tables',return_value=archive),self.assertRaises(PermissionError):nav.require_screen({'studio':True},screen)
 def test_nonstudio_screen_still_requires_authorized_menu(self):
  with patch.object(nav,'graph',return_value={'screens':{'AA9001MASTER'}}) as graph:
   nav.require_screen({'studio':False},'AA9001MASTER');graph.assert_called_once()
   with self.assertRaises(PermissionError):nav.require_screen({'studio':False},'AZ1002MASTER')
if __name__=='__main__':unittest.main(verbosity=2)
