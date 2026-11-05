import contextlib,unittest
from unittest.mock import patch
from erp import cache_warmup as warm

class CacheWarmupTests(unittest.TestCase):
 def tearDown(self):warm.STOP.clear();warm.update(phase='not-started',menus=0,screens=0,browsers=0,lookups=0,failures=0)
 def test_menus_precede_bounded_secondary_warming_and_access_profiles_are_distinct(self):
  order=[];accounts=[{'profile':{'group':'Z','studio':True}},{'profile':{'group':'Z','studio':True}},{'profile':{'group':'X','studio':False}}]
  graph={'routes':{'b':{'kind':'browser','browser':'AA1001MASTER','frameActions':[{'containerKey':'AA1001MASTER'}]}},'tables':{'AA1001'}}
  with patch('erp.db.read_session',side_effect=contextlib.nullcontext),patch('erp.db.query',return_value=accounts) as query,patch('erp.auth.profile',side_effect=lambda a:a['profile']),patch('erp.native.begin_request'),patch('erp.navigation.graph',side_effect=lambda u:order.append(('menu',u['group'])) or graph),patch('erp.frames.definition',side_effect=lambda s:order.append(('screen',s))),patch('erp.column_appearance.catalog',side_effect=lambda *args:order.append((args[2],args[1]))),patch('erp.metadata.records',return_value=[{'key_text':'AA1001MASTER'}]),patch.dict('os.environ',{'ERP_WARMUP_DEFINITION_LIMIT':'1'}):
   warm.run()
  self.assertEqual(order[:2],[('menu','Z'),('menu','X')]);self.assertEqual(warm.status()['menus'],2);self.assertEqual(warm.status()['screens'],2);self.assertEqual(warm.status()['phase'],'ready');self.assertEqual(query.call_count,1)
  self.assertTrue(query.call_args.args[0].startswith('SELECT username,origin,profile,enabled'))
 def test_disabled_warming_does_not_start_thread(self):
  with patch.dict('os.environ',{'ERP_CACHE_WARMUP':'0'}),patch.object(warm.threading,'Thread') as thread:
   warm.start();thread.assert_not_called();self.assertEqual(warm.status()['phase'],'disabled')
 def test_shutdown_cancels_warming(self):
  warm.stop()
  with patch('erp.db.read_session',side_effect=contextlib.nullcontext),patch('erp.db.query',return_value=[{}]),patch('erp.native.begin_request'),patch('erp.navigation.graph') as graph:
   warm.run();graph.assert_not_called();self.assertEqual(warm.status()['phase'],'stopped')

if __name__=='__main__':unittest.main()
