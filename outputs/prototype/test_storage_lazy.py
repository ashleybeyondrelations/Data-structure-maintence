import unittest
from unittest.mock import patch
from erp import sql_storage as s, dictionary_schema as ds,migration_policy as mp,metadata as m
class LazyStorageTests(unittest.TestCase):
 def setUp(self):s.invalidate()
 def tearDown(self):s.invalidate()
 def test_only_requested_adapter_is_compiled_and_cached(self):
  with patch.object(ds,'storage_definition',return_value={'table':'AA1001'}) as compile,patch.object(ds,'storage_catalog',side_effect=AssertionError('eager catalog')):
   self.assertEqual(s.definition(71),{'table':'AA1001'});s.definition(71);compile.assert_called_once_with(71)
   s.invalidate();s.definition(71);self.assertEqual(compile.call_count,2)
 def test_revision_change_discards_lazily_compiled_entries(self):
  with patch.object(ds,'storage_definition',side_effect=[{'revision':1},{'revision':2}]),patch.object(ds,'refresh'),patch.object(s,'query',side_effect=[[{'revision':1}],[{'revision':2}]]):
   s.refresh();self.assertEqual(s.definition(71)['revision'],1);s.refresh();self.assertEqual(s.definition(71)['revision'],2)
 def test_missing_adapter_is_cached(self):
  with patch.object(ds,'storage_definition',return_value=None) as compile:
   self.assertIsNone(s.definition(1));self.assertIsNone(s.definition(1));compile.assert_called_once()
 def test_archive_status_matches_existing_dictionary_classification(self):
  headers=m.records('AZ1001');published=ds.data()['tableRows']
  expected=frozenset(r['key_text'] for r in headers if r['key_text'] not in published and mp.retired_kind(r) in {'inline_notes','application_trace'})
  mp._archived_note_log_tables.cache_clear()
  with patch.object(m,'records',side_effect=AssertionError('wide compatibility reconstruction')):self.assertEqual(mp.archived_note_log_tables(),expected)

 def test_record_adapter_probe_does_not_compile_full_schema(self):
  from erp import native
  with patch.object(ds,'definition',side_effect=AssertionError('unused schema compilation')):
   self.assertIsNone(native._table_definition('AZ1001'))
 def test_query_projection_preserves_consumed_dictionary_slots(self):
  from erp.query_adapters import Query
  table='AR2011';original={r['key_text']:r for r in m.records('AZ1002',prefix=table)}
  context={'tables':{},'fields':{},'sources':{table:m.source(table)}}
  with patch.object(m,'records',side_effect=AssertionError('wide metadata reconstruction')):Query(table,context)
  for row in context['fields'][table]:
   old=original[row['key_text']]
   for i in [2,3,16]:self.assertEqual(str(row['strings'][i] or '').strip(),str(old['strings'][i] or '').strip())
   for i in [2,3,4,5]:self.assertEqual(float(row['numbers'][i] or 0),float(old['numbers'][i] or 0))
