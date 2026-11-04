"""Pure validation checks; integration/SQL round trips live in work/check_screen_designer_backend.py."""
import unittest
from unittest.mock import patch
from erp import screen_designer as d
from erp import frame_commands
class ScreenDesignerTests(unittest.TestCase):
 def test_version_normalizes_unused_native_numeric_slots(self):
  a={'strings':['Name',None],'numbers':['1',None,'0']};b={'strings':['Name',''],'numbers':['1','0','0']}
  self.assertEqual(d.version(a),d.version(b));b['numbers'][0]='2';self.assertNotEqual(d.version(a),d.version(b))
 def test_editor_requires_studio(self):
  with self.assertRaises(PermissionError):d.require({'studio':False})
 def test_valid_metadata_id_only(self):
  self.assertEqual(d.identity('AA9001MASTER'),'AA9001MASTER')
  self.assertEqual(d.identity('AA1001MAIN  '),'AA1001MAIN')
  for value in ['AA9001TOOLONG','../example','AA9001',None]:
   with self.assertRaises(ValueError):d.identity(value)
 def test_positions_are_bounded_and_finite(self):
  self.assertEqual(d.num(31.5),31.5)
  for value in [-1,5001,float('nan'),float('inf'),True,'8']:
   with self.assertRaises(ValueError):d.num(value)
 def test_existing_disabled_and_hidden_parts_are_preserved_in_document(self):
  header={'key_text':'AA9001MASTER','strings':['','Frame'],'numbers':[]};strings=['']*80;numbers=['0']*90
  strings[2:5]=['AA','9001','A001'];strings[8]='Name';numbers[15]='1';numbers[52]='0';numbers[1]='10';numbers[22]='3'
  field={'key_text':'AA9001MASTER000100','strings':strings,'numbers':numbers}
  def records(table,**kw):return [header] if table=='AZ1033' else [field] if table=='AZ1333' else []
  with patch.object(d.m,'records',side_effect=records),patch.object(d.m,'definition',return_value=({'fields':[]},False)):
   result=d.content('AA9001MASTER')['fields'][0];self.assertFalse(result['enabled']);self.assertTrue(result['labelHidden']);self.assertEqual(result['x'],83)
 def test_positioned_buttons_keep_existing_authorization(self):
  strings=['']*80;numbers=['0']*90;strings[11]='ACTION';strings[14]='SAVE_RECORD';strings[20]='CUSTOM_LOGIC';numbers[0]='48';numbers[1]='76';numbers[2]='120';numbers[3]='28'
  row={'key_text':'AA9001MASTER000100','strings':strings,'numbers':numbers}
  result=frame_commands.definition('AA9001MASTER',{'group':'Z'},rows=[row],standards={},features={})[0];self.assertEqual(result['position']['x'],48);self.assertIsNotNone(result['reason'])
