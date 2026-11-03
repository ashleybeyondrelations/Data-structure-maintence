import unittest,uuid
from erp import metadata as m,native
from erp.db import query,connect
from erp.search import contains,pattern
class LookupSearchCaseTests(unittest.TestCase):
 def test_binary_unicode_case_and_literal_wildcards(self):
  for value,term,expected in [('MiXeD','mixed',1),('Äpfel','äPFEL',1),('a%b','%',1),('axb','%',0),('a_b','_',1),('axb','_',0),('a\\b','\\',1)]:
   self.assertEqual(query('SELECT '+contains('CAST(%s AS BINARY)')+' matched',[value,pattern(term)])[0]['matched'],expected)
 def test_record_lookup_search_matches_key_without_case(self):
  upper=m.lookup('AZ1028','C0',limit=500);lower=m.lookup('AZ1028','c0',limit=500)
  self.assertEqual(upper['total'],lower['total']);self.assertEqual([r['key'] for r in upper['rows']],[r['key'] for r in lower['rows']]);self.assertTrue(any(r['key'].strip()=='C0' for r in lower['rows']))
 def test_native_lookup_case_and_query_scope(self):
  user={'username':'SEARCH_TEST','studio':True,'group':'Z'};spec=native.definition('AZ1791');tag='Cs-'+uuid.uuid4().hex[:12];key=None
  try:
   key=native.save('AZ1791','',{'AZ1791A001':tag,'AZ1791A002':'MiXeD %_ '+tag},None,spec['token'],user)['key']
   upper=native.lookup('AZ1791',tag.upper());lower=native.lookup('AZ1791',tag.lower())
   self.assertEqual(upper['total'],1);self.assertEqual([r['key'] for r in upper['rows']],[r['key'] for r in lower['rows']]);self.assertEqual(lower['rows'][0]['key'],key)
   blocked=native.lookup('AZ1791',tag,query_plan={'from':'interface_test_parents r','where':'1=0','args':[],'order':'r.parent_id'})
   self.assertEqual(blocked['total'],0)
  finally:
   if key:
    with connect() as db,db.cursor() as q:q.execute('DELETE FROM interface_test_parents WHERE parent_id=%s',[key])
