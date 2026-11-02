import unittest
from collections import Counter
from erp import metadata as m,frames
from erp.controls import text
from erp.details_properties import FIELD_GROUPS,OBJECT_GROUPS,group,enabled,help_content,evidence
from install_screen_metadata_editor import editable
class DetailsGroupTests(unittest.TestCase):
 def test_every_property_has_one_active_group_control_and_help(self):
  refs=evidence()
  for table,groups in [('AZ1333',FIELD_GROUPS),('AZ1633',OBJECT_GROUPS)]:
   found=[]
   for suffix,title in groups:
    for row in m.records('AZ1333',prefix=('AZ1033'+suffix).ljust(12)):
     if float(row['numbers'][55] or 0):continue
     code=text(row,4);self.assertEqual(text(row,2)+text(row,3),table);self.assertEqual(group(table,code),suffix)
     self.assertTrue(text(row,90));self.assertEqual(int(row['numbers'][52]),int(enabled(table,code)));found.append(code)
   self.assertEqual(Counter(found),Counter(c['code'] for c in editable(table)))
  for sid in ['AZ1033WFLDS','AZ1033WOBJS']:
   self.assertFalse([r for r in m.records('AZ1333',prefix=sid.ljust(12)) if text(r,4).startswith(('A','N')) and not float(r['numbers'][55] or 0)])
 def test_selectors_and_standalone_editors_use_shared_property_tabs(self):
  definition=frames.definition('AZ1033WEBMET');self.assertEqual(definition['panels'][0]['screen'],'AZ1033WFLDS')
  for table,groups in [('AZ1333',FIELD_GROUPS),('AZ1633',OBJECT_GROUPS)]:
   child=frames.definition(table+'WEBMET');self.assertEqual([p['screen'] for p in child['panels']],['AZ1033'+suffix for suffix,title in groups])
   self.assertTrue(all('AZ1033'+suffix in definition['screens'] for suffix,title in groups))
 def test_generator_help_distinguishes_web_pixels_and_java_grid(self):
  columns={c['code']:c for c in editable('AZ1333')};refs=evidence()
  self.assertIn('column × 8',help_content('AZ1333',columns['N001'],refs));self.assertIn('row × 19',help_content('AZ1333',columns['N002'],refs));self.assertIn('Web-only',help_content('AZ1333',columns['N090'],refs));self.assertIn('Java pixel tweak',help_content('AZ1333',columns['N022'],refs))
