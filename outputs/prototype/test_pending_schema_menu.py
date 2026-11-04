"""A pending field removal must not prevent reaching Tables → Update schema."""
import unittest
from unittest.mock import patch
from erp import navigation as nav,native
from test_unified_menus import fixture
class PendingSchemaMenuTests(unittest.TestCase):
 def test_only_the_affected_browser_becomes_unavailable(self):
  rows=fixture();good={**rows[-1],'node_id':'GOOD','title':'Healthy browser','browser_key':'AA9002MASTER'};rows.append(good)
  def header(key):
   s=['']*50;n=['0']*147;s[1]='Browser';return {'key_text':key,'strings':s,'numbers':n}
  def definition(table):
   if table=='AA9001':raise native.Conflict('Dictionary fields changed. Review the SQL schema plan.')
   return None
  with patch.object(nav,'CACHE',{}),patch.object(nav.m,'epoch',return_value='pending-schema-test'),patch.object(nav.menu_permissions,'state',return_value=({},'test')),patch.object(nav.m,'records',side_effect=lambda table,**kwargs:[header('AA9001MASTER'),header('AA9002MASTER')] if table=='AZ1018' else []),patch.object(nav.m,'query',side_effect=lambda sql,*args:rows if 'SELECT * FROM fixture_menu' in sql else []),patch.object(nav,'menu_links',return_value='fixture_menu'),patch.object(nav,'toolbar_links',return_value='fixture_tools'),patch.object(nav,'frame_actions',return_value=[]),patch.object(nav.native,'definition',side_effect=definition),patch('erp.migration_policy.archived_note_log_tables',return_value=set()):
   graph=nav._graph({'studio':True,'group':'Z','menuFlags':{},'menuAccess':True})
  self.assertEqual(graph['root'],'ROOT');self.assertIn('GOOD',graph['routes']);self.assertNotIn('B',graph['routes']);self.assertIn('Update schema',next(i for i in graph['pages']['ROOT']['items'] if i['id']=='B')['reason'])
