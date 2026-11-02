import unittest
from erp.browser_columns import problems,references

def column(module='AA',table='9001',field='A001',join_module='',join_table='',join_field='',computed=''):
 s=['']*50;s[2:6]=[module,table,field,join_field];s[13:15]=[join_module,join_table];s[45]=computed
 return {'key_text':'AA9001MASTER001000','strings':s}
def dictionary():return {'strings':['']*24}
class BrowserColumnValidationTests(unittest.TestCase):
 def setUp(self):self.tables={'AA9001'};self.fields={'AA9001A001':dictionary()}
 def test_existing_columns_including_interpreted_definitions_are_valid(self):self.assertEqual(problems(column(),self.tables,self.fields),[])
 def test_missing_display_table_is_rejected(self):self.assertEqual(problems(column(table='9999'),self.tables,self.fields)[0]['reason'],'missing table')
 def test_missing_display_field_is_rejected(self):self.assertEqual(problems(column(field='A999'),self.tables,self.fields)[0]['reason'],'missing field')
 def test_blank_module_table_inherit_from_browser_key(self):self.assertEqual(problems(column(module='',table=''),self.tables,self.fields),[])
 def test_computed_no_table_placeholder_is_not_a_missing_reference(self):
  record=column(module='',table='0000',field='',join_table='0000',computed='order.quantity')
  self.assertEqual(problems(record,self.tables,self.fields),[]);self.assertEqual(len(references(record)),1)
 def test_virtual_x_columns_are_preserved(self):self.assertEqual(problems(column(module='XX',table='9999'),set(),{}),[])
 def test_missing_stored_join_table_is_rejected_even_when_join_inactive(self):
  bad=problems(column(join_module='AA',join_table='9999'),self.tables,self.fields);self.assertEqual(bad[0]['role'],'stored join source')
 def test_active_join_requires_existing_source_field(self):
  bad=problems(column(join_field='A999'),self.tables,self.fields);self.assertEqual(bad[0]['role'],'join source');self.assertEqual(bad[0]['reason'],'missing field')
 def test_active_join_checks_parent_components(self):
  self.fields['AA9001A001']['strings'][20]='C000'
  bad=problems(column(join_field='A001'),self.tables,self.fields);self.assertEqual(bad[0]['reason'],'missing join key component')
if __name__=='__main__':unittest.main()
