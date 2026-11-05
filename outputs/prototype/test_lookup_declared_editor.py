"""Lookup navigation respects ordinary declared editors without adopting custom actions."""
import unittest
from unittest.mock import patch
from erp import lookup_edit,toolbar
USER={'username':'TEST','studio':True,'group':'Z'}
class DeclaredLookupEditorTests(unittest.TestCase):
 def header(self):return {'strings':['']*160,'numbers':['0']*160}
 def resolve(self,action):
  with patch.object(lookup_edit.m,'records',return_value=[self.header()]),patch.object(toolbar,'frame_actions',return_value=[action]):
   return lookup_edit.declared_editor(USER,'AZ1002','AZ1002MAIN')
 def test_explicit_edit_class_used(self):
  self.assertEqual(self.resolve({'id':'AZ1002MAIN  01','kind':'frame','source':'AZ1312 / AZ1036','containerKey':'AZ1002MAIN','create':False}),'AZ1002MAIN')
 def test_custom_designer_is_not_a_record_editor(self):
  self.assertIsNone(self.resolve({'id':'AZ1002MAIN  01','kind':'studio','source':'AZ1036 / AZ1312','containerKey':None}))
 def test_legacy_direct_adapter_keeps_global_editor(self):
  self.assertIsNone(self.resolve({'id':'AZ1002MAIN  01','kind':'frame','containerKey':'AZ1002MASTER','reason':'needs adapter'}))
 def test_foreign_editor_cannot_redirect(self):
  self.assertIsNone(self.resolve({'id':'AZ1002MAIN  01','kind':'frame','source':'AZ1312 / AZ1036','containerKey':'HR7020MASTER'}))
 def test_unavailable_declared_editor_is_rejected(self):
  with self.assertRaisesRegex(PermissionError,'not authorized'):
   self.resolve({'id':'AZ1002MAIN  01','kind':'frame','source':'AZ1312 / AZ1036','reason':'not authorized'})
 def test_invalid_browser_rejected(self):
  with self.assertRaises(ValueError):lookup_edit.declared_editor(USER,'AZ1002','HR7020MAIN')
if __name__=='__main__':unittest.main()
