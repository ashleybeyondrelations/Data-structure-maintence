"""Tables menu resolves the production-item listing and its metadata index scope."""
import json,unittest,urllib.error
from unittest.mock import patch
from erp import production,metadata as m
from erp.db import connect,query
import test_sessions as sessions
NODE='JAVA:AdministrationMenu:btnAdsyTables'
class BrowserIndexTests(unittest.TestCase):
 def test_missing_index_never_falls_back_to_unfiltered(self):
  with patch.object(m,'records',return_value=[]),self.assertRaisesRegex(ValueError,'missing'):production.query_plan({'browser':'MF4317ATABLE','queryIndex':'NOPE'})
 def test_invalid_declared_index_is_rejected(self):
  for index in ['',None,0,{},'bad;sql']:
   with self.subTest(index=index),self.assertRaises(ValueError):production.query_plan({'browser':'MF4317ATABLE','queryIndex':index})
 def test_real_tables_index_uses_type_and_hidden_rules(self):
  plan=production.query_plan({'browser':'MF4317ATABLE','queryIndex':'ATABLE'})
  self.assertEqual(plan['args'],['ADMIN TABLES','0']);self.assertEqual(plan['securityGroup'],'A')
  rows=m.query('SELECT r.key_text FROM '+plan['from']+' WHERE '+plan['where'],plan['args']);self.assertGreater(len(rows),0)
  for row in m.records('MF4317',keys=[r['key_text'] for r in rows]):self.assertEqual(row['strings'][13].strip(),'ADMIN TABLES');self.assertEqual(float(row['numbers'][28] or 0),0)
class WorkflowTablesHTTPTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  sessions.SessionTests.setUpClass()
  with connect() as db,db.cursor() as q:
   name=sessions.SessionTests.users['admin'];q.execute('SELECT profile FROM web_accounts WHERE username=%s',[name]);profile=json.loads(q.fetchone()['profile']);profile.update(menuAccess=True,menuFlags={'N017':True});q.execute('UPDATE web_accounts SET profile=%s WHERE username=%s',[json.dumps(profile),name])
  cls.client=sessions.Client();cls.client.login(name,sessions.SessionTests.password)
 @classmethod
 def tearDownClass(cls):sessions.SessionTests.tearDownClass()
 def test_live_link_launches_only_index_members(self):
  route=self.client.request('/api/route?id='+NODE)[0];self.assertEqual(route['kind'],'browser');self.assertEqual(route['browser'],'MF4317ATABLE');self.assertEqual(route['queryIndex'],'ATABLE')
  data=self.client.request('/api/browser/query',{'route':NODE})[0];self.assertGreater(data['total'],0)
  for row in m.records('MF4317',keys=[r['key'] for r in data['rows']]):self.assertEqual(row['strings'][13].strip(),'ADMIN TABLES');self.assertEqual(float(row['numbers'][28] or 0),0)
 def test_preview_cannot_escape_index_scope(self):
  with self.assertRaises(urllib.error.HTTPError) as caught:self.client.request('/api/record-preview',{'origin':{'route':NODE,'key':'SYSTEM      0030'}})
  self.assertEqual(caught.exception.code,403);caught.exception.close()
 def test_selection_cannot_escape_index_scope(self):
  with self.assertRaises(urllib.error.HTTPError) as caught:self.client.request('/api/toolbar/launch',{'route':NODE,'action':'forged','keys':['SYSTEM      0030']})
  self.assertEqual(caught.exception.code,403);caught.exception.close()
if __name__=='__main__':unittest.main(verbosity=2)
