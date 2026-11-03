import unittest
from erp import frames,metadata as m
class TableHeaderTests(unittest.TestCase):
 def test_definition_fields_are_in_header_and_columns_is_default(self):
  expected={'A001','A003','N027','N052','N002','A019','A090','A091'}
  user={'username':'HEADER_TEST','group':'Z','studio':True}
  for suffix in ['MASTER','JAVAED','CREATE','ADMINS','W00001']:
   frame=frames.definition('AZ1001'+suffix);self.assertFalse(frame['commandPolicy']['closeOnSave']);header=frame['screens'][frame['header']]
   self.assertTrue(expected<={f['key'][6:] for f in header['fields'] if not f['ignored']})
   self.assertEqual(frame['panels'][0]['screen'],'AZ1002TABMEN');self.assertFalse(any(p['screen']=='AZ1001SDEFIN' for p in frame['panels']))
   result=frames.run(frame,user,'AZ1791',event='open');self.assertEqual(result['selectedPanel'],frame['panels'][0]['id']);self.assertEqual(result['values']['AZ1001A003'],'interface_test_parents')
 def test_retired_definition_controls_are_preserved_inactive(self):
  self.assertTrue(all(float(r['numbers'][55]) for r in m.records('AZ1333',prefix='AZ1001SDEFIN')))
