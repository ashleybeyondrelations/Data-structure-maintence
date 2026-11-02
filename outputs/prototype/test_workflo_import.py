import datetime,unittest
from import_workflo_production import make_record,normal

def field(table,code,name):
 s=['']*64;s[3]=name;return {'key_text':table+code,'strings':s,'numbers':['0']*64}
class WorkfloImportTests(unittest.TestCase):
 def test_fields_follow_dictionary_names_and_dates_use_legacy_day_numbers(self):
  fields=[field('MF4317','A001','proBrowserItemsDesc'),field('MF4317','N028','isHidden'),field('MF4317','N032','revisedDate')]
  r=make_record('MF4317',{'productionBrowserId':'BROW BUTTONS','proBrowserItemsId':'0010','proBrowserItemsDesc':'Linked records','isHidden':b'\x01','revisedDate':datetime.date(2026,10,31),'notes':'Preserved source notes'},fields,(21,33))
  self.assertEqual(r['key_text'],'BROW BUTTONS0010');self.assertEqual(r['strings'][1],'Linked records');self.assertEqual(r['numbers'][28],'1');self.assertEqual(r['numbers'][32],str(datetime.date(2026,10,31).toordinal()+1721425));self.assertIn(b'Preserved source notes',r['raw_record'])
 def test_child_key_retains_legacy_non_numeric_identity_for_review(self):
  r=make_record('MF4317',{'productionBrowserId':'SCRIPTS','proBrowserItemsId':'D-07'},[],(21,33))
  self.assertEqual(r['key_text'],'SCRIPTS     D-07')
 def test_numeric_children_normalize_without_allocating_new_ids(self):
  r=make_record('MF4317',{'productionBrowserId':'SYSTEM','proBrowserItemsId':'100'},[],(21,33))
  self.assertEqual(r['key_text'],'SYSTEM      0100')
 def test_oversized_keys_rejected_instead_of_truncated(self):
  with self.assertRaises(ValueError):make_record('MF4017',{'productionBrowserId':'TOO LONG GROUP NAME'},[],(17,9))
  with self.assertRaises(ValueError):make_record('MF4317',{'productionBrowserId':'SYSTEM','proBrowserItemsId':'10000'},[],(21,33))
if __name__=='__main__':unittest.main()
