"""Revision-scoped SQL compilation reuses both plans and unsupported diagnostics."""
import unittest
from unittest.mock import patch
from erp import query_adapters as q,production,selected_browsers as selected
from test_production import row

class QueryPlanCacheTests(unittest.TestCase):
 def setUp(self):q._compiled_plan.cache_clear()
 def tearDown(self):q._compiled_plan.cache_clear()
 def test_duplicate_items_share_a_plan_but_clauses_and_revision_do_not(self):
  with patch.object(q,'_build_plan',return_value={'where':'verified'}) as build:
   first=q._plan('v1','item1','AZ1018MASTER','','x=1','','MASTER')
   self.assertIs(q._plan('v1','item2','AZ1018MASTER','','x=1','','MASTER'),first)
   self.assertEqual(build.call_count,1)
   q._plan('v1','item2','AZ1018MASTER','','x=2','','MASTER')
   q._plan('v2','item2','AZ1018MASTER','','x=1','','MASTER')
   self.assertEqual(build.call_count,3)
 def test_unsupported_query_stays_blocked_and_retries_after_revision(self):
  with patch.object(q,'_build_plan',side_effect=q.Unsupported('Unsupported function')) as build:
   for version,key in [('v1','item1'),('v1','item2'),('v2','item2')]:
    with self.assertRaisesRegex(q.Unsupported,'Unsupported function'):q._plan(version,key,'AZ1018MASTER','','SLEEP(1)','','MASTER')
   self.assertEqual(build.call_count,2)
 def test_unexpected_failure_is_not_cached(self):
  with patch.object(q,'_build_plan',side_effect=RuntimeError('database unavailable')) as build:
   for _ in range(2):
    with self.assertRaises(RuntimeError):q._plan('v1','item','AZ1018MASTER','','','','MASTER')
   self.assertEqual(build.call_count,2)
 def test_alias_index_preserves_ambiguous_names_and_table_qualification(self):
  from test_query_adapters import context
  data=context();data['tables']['ambiguous']=['MF4050','MF4051']
  first=q.Query('MF4050',data);index=data['tableAliases'];second=q.Query('MF4051',data)
  self.assertIs(data['tableAliases'],index)
  self.assertEqual(first.aliases['apmfworkorder'],('MF4050','r'))
  self.assertEqual(first.aliases['apmfworkorder_0'],('MF4050','r'))
  self.assertNotIn('ambiguous',first.aliases);self.assertNotIn('apmfworkorder',second.aliases)
 def test_preloaded_production_definitions_keep_version_without_rereading(self):
  item=row('GROUP       0001');header=row('AZ1018MASTER');route={'productionKey':item['key_text'].strip(),'browser':header['key_text']}
  with patch('erp.metadata.records',side_effect=AssertionError('Redundant metadata read')),patch('erp.native.table_definition',return_value=None),patch.object(q,'plan',return_value={'where':'verified'}) as plan:
   self.assertEqual(production.query_plan(route,row=item,header=header,version='v1'),{'where':'verified'})
   plan.assert_called_once_with(item,header,version='v1')
 def test_preloaded_catalog_still_applies_filter_order_and_cap(self):
  item=row('GROUP       0001');header=row('AZ1018MASTER');other=row('AA1001MAIN  ')
  plan={'from':'verified r','where':'x=%s','args':[1],'order':'r.key_text + %s','orderArgs':[2],'cap':3}
  origin={'productionKey':item['key_text'].strip(),'browser':header['key_text']}
  with patch.object(production,'query_plan',return_value=plan) as compile,patch('erp.metadata.query',return_value=[{'key_text':other['key_text']}]) as query:
   self.assertEqual(selected.candidates(origin,{'a':header,'b':other},version='v1',production_rows=[item]),[other])
   compile.assert_called_once_with(origin,row=item,header=header,version='v1')
   self.assertIn('WHERE x=%s ORDER BY r.key_text + %s LIMIT 3',query.call_args.args[0]);self.assertEqual(query.call_args.args[1],[1,2])

if __name__=='__main__':unittest.main()
