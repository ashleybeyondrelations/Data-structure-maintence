import unittest
from erp.keys import policy,validate,legacy_lookup_key

def dictionary(code,maximum=8):
 s=['']*3;n=['0']*5;s[2]=code;n[2]=str(maximum);n[4]=str(maximum)
 return {'strings':s,'numbers':n}
class KeyTests(unittest.TestCase):
 def test_c5_is_database_allocated_integer(self):
  p=policy(dictionary('C5'));self.assertEqual(p['sqlType'],'BIGINT UNSIGNED');self.assertTrue(p['autoIncrement']);self.assertFalse(p['padding']);self.assertEqual(validate(42,p),42)
  for value in ['42',True,0,-1]:
   with self.subTest(value=value),self.assertRaises(ValueError):validate(value,p)
 def test_foreign_c5_reuses_target_identity(self):
  d=dictionary('C5');d['strings']+=['']*20;d['strings'][17:19]=['MF','4050'];d['key_text']='MF4051C000'
  self.assertFalse(policy(d)['autoIncrement'])
 def test_multipart_c5_is_numeric_without_allocation(self):
  d=dictionary('C5');d['key_text']='MF4051C001'
  p=policy(d,key_count=2);self.assertFalse(p['autoIncrement']);self.assertEqual(p['sqlType'],'BIGINT');self.assertEqual(validate(12,p),12);self.assertEqual(validate(0,p),0)
 def test_first_component_does_not_imply_single_key(self):
  d=dictionary('C5');d['key_text']='MF4050C000'
  self.assertFalse(policy(d,key_count=2)['autoIncrement']);self.assertTrue(policy(d,key_count=1)['autoIncrement'])
 def test_c0_is_variable_length_and_not_padded(self):
  d=dictionary('C0');p=policy(d);self.assertEqual(p['sqlType'],'VARCHAR(8)');self.assertEqual(validate('A',p),'A');self.assertEqual(legacy_lookup_key([d],['A']),'A')
  with self.assertRaises(ValueError):validate('123456789',p)
 def test_other_types_are_not_reclassified(self):self.assertEqual(policy(dictionary('C1'))['kind'],'legacy')
 def test_compound_packing_is_only_a_legacy_adapter(self):self.assertEqual(legacy_lookup_key([dictionary('C0',3),dictionary('C0',2)],['A','B']),'A  B ')
if __name__=='__main__':unittest.main(verbosity=2)
