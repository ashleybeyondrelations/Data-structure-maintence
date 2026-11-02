import unittest
from migrate_c5 import owner,tuplekey,columns
from correct_child_keys import number

def field(table,code,kind='C5',target=None,start=1,width=4,name='id'):
 s=['']*25;n=['0']*5;s[2]=kind;s[3]=name
 if target:s[17],s[18]=target[:2],target[2:]
 n[3],n[4]=str(start),str(width)
 return {'key_text':table+code,'strings':s,'numbers':n}
class MigrationTests(unittest.TestCase):
 def test_foreign_c5_is_not_independently_allocated(self):
  parent=field('MF4051','C000',target='MF4050',name='workOrderId');child=field('MF4051','C001',target='MF4051',start=5,name='itemId')
  self.assertIs(owner('MF4051',[parent,child]),child)
 def test_parent_context_is_preserved_in_lookup(self):
  fields=[field('MF4051','C000'),field('MF4051','C001',start=5)]
  self.assertEqual(tuplekey('A   0001',fields),('A','0001'))
  self.assertNotEqual(tuplekey('A   0001',fields),tuplekey('B   0001',fields))
 def test_child_numbers_preserve_numeric_value(self):
  self.assertEqual(number('000012'),12);self.assertEqual(number('0'),0)
  for value in ['CHILD','1.5','']:
   with self.subTest(value=value),self.assertRaises(ValueError):number(value)
 def test_sql_columns_do_not_silently_drop_duplicates(self):
  fields=[field('MF4051','C000',name='id'),field('MF4051','A001',name='ID'),field('MF4051','A002',name=''),field('MF4051','A003',name='part#')]
  names,changes=columns(fields);self.assertEqual(len(set(n.casefold() for n in names.values())),4);self.assertEqual(names['A002'],'legacy_A002');self.assertEqual(len(changes),2)
if __name__=='__main__':unittest.main(verbosity=2)
