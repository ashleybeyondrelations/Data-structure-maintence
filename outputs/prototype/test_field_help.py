import unittest
from erp import metadata as m,beans,native,dictionary_schema as ds
from erp.controls import text
from erp.db import connect
class FieldHelpTests(unittest.TestCase):
 def test_help_is_native_text_and_editable_metadata(self):
  spec=ds.definition('AZ1333');column=next(c for c in spec['columns'] if c['code']=='A090')
  self.assertEqual(column['sqlType'],'text');self.assertEqual(column['name'],'webHelpContent')
  for screen in ['AZ1033WBEHAV']:
   fields=[r for r in m.records('AZ1333',prefix=screen.ljust(12)) if text(r,2)+text(r,3)+text(r,4)=='AZ1333A090']
   self.assertEqual(len(fields),1);self.assertEqual(text(fields[0],30),'INPUTB');self.assertEqual(int(fields[0]['numbers'][52]),1)
 def test_help_writer_preserves_other_field_properties(self):
  native.begin_request();plan=beans.definition('AZ1333');key='AZ1033WHEAD 000100'
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    before=beans.read(plan,key,q);beans.write(plan,key,{'A090':'Plain text <b>help</b>\nSecond line'},beans.version(before),q);after=beans.read(plan,key,q)
    self.assertEqual(text(after,90),'Plain text <b>help</b>\nSecond line');self.assertEqual(after['numbers'],before['numbers']);self.assertEqual(after['strings'][:90],before['strings'][:90])
   finally:db.rollback()
