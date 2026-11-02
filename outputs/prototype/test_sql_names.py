import unittest
from unittest.mock import patch
from erp.metadata import sql_table_name

def record(table,name):return {'key_text':table,'strings':['','','',name]}
class SqlNameTests(unittest.TestCase):
 def test_preserves_metadata_name_and_case(self):
  with patch('erp.metadata.records',return_value=[record('AA9001','aaSite')]):self.assertEqual(sql_table_name('AA9001'),'aaSite')
 def test_missing_invalid_and_overlong_names_are_rejected(self):
  for name in ['', 'aaSite;DROP TABLE sources', 'a'*65]:
   with self.subTest(name=name),patch('erp.metadata.records',return_value=[record('AA9001',name)]),self.assertRaises(ValueError):sql_table_name('AA9001')
  with patch('erp.metadata.records',return_value=[]),self.assertRaises(ValueError):sql_table_name('AA9001')
 def test_case_insensitive_collisions_are_rejected(self):
  with patch('erp.metadata.records',return_value=[record('AA9001','aaSite'),record('AA9002','AASITE')]),self.assertRaises(ValueError):sql_table_name('AA9001')
 def test_runtime_table_collision_is_rejected(self):
  for name in ['legacy_records','c5_migration_sources','c5_data_123','c5_numeric_123','c5_numeric_issues']:
   with self.subTest(name=name),patch('erp.metadata.records',return_value=[record('AA9001',name)]),self.assertRaises(ValueError):sql_table_name('AA9001')
if __name__=='__main__':unittest.main(verbosity=2)
