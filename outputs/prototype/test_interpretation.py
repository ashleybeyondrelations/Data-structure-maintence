import json,unittest
from erp.interpretation import raw_parts,field_record,interpreted,field_profile,bean_fields
class InterpretationTests(unittest.TestCase):
 def test_raw_layout_requires_exact_key_and_complete_record(self):
  self.assertEqual(raw_parts(b'KEY\n00123\n0\n\0\0','KEY'),['KEY','00123','0'])
  self.assertIsNone(raw_parts(b'OTHER\nVALUE\n','KEY'))
  self.assertIsNone(raw_parts(b'KEY\nVALUE','KEY'))
  self.assertIsNone(raw_parts(b'KEY\nA\0B\n','KEY'))
 def test_data_derived_flag_is_stored_in_dictionary_record(self):
  record=field_record('AA9004','A001','text001','Text 001',10)
  self.assertTrue(interpreted(record));self.assertEqual(record['numbers'][33],'1')
  self.assertFalse(interpreted({'numbers':['0']*32}))
  self.assertFalse(interpreted(field_record('AZ1002','N033','isInterpretedMetadata','Interpreted',1,'BOOLEAN',flag=False)))
 def test_unknown_numeric_looking_key_remains_text_without_auto_increment(self):
  record=field_record('AA9004','C000','recordId','Record ID',6,key_width=6)
  self.assertEqual(record['strings'][2],'C0');self.assertEqual(record['numbers'][3:5],['1','6']);self.assertEqual(record['strings'][17:19],['',''])
 def test_profiles_record_evidence_without_examples(self):
  profile=field_profile(['00123','00124',''])
  self.assertEqual(profile['numericValues'],2);self.assertEqual(profile['maxLength'],5);self.assertNotIn('values',profile)
 def test_java_names_require_declared_slot_binding(self):
  data=bean_fields('/** siteId; len 6 */ // generated\n public String C000 = "";')
  self.assertEqual(data['C000']['name'],'siteId')
if __name__=='__main__':unittest.main()
