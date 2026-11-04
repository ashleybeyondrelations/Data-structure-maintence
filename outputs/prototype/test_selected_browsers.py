"""Java selected-AZ1018 Launch opens that browser, preserving access and query scope."""
import json,os,subprocess,unittest
from urllib.parse import quote
from pathlib import Path
from unittest.mock import patch
from erp import selected_browsers as selected,toolbar,metadata as m
from test_production import row
class SelectedBrowserTests(unittest.TestCase):
 def tool(self):
  r=row('AZ1018JAVA0101');r['strings'][9]='INTERPRET MENUBROWSER';r['strings'][17]='AZ1018.C000 + AZ1018.C001 + (( ! AZ1018.C002.trim().isEmpty() ) ? AZ1018.C002 : "MASTER")';return r
 def test_exact_java_expression_has_a_bounded_adapter(self):
  t=self.tool();a=selected.action('AZ1018JAVA01',t);self.assertTrue(a['selectedBrowser']);self.assertEqual(a['kind'],'browser')
  t['strings'][19:21]=['SYSTEM','0100'];self.assertIsNone(selected.action('AZ1018JAVA01',t));t['strings'][19:21]=['','']
  self.assertIsNone(selected.action('MF4317MASTER',t));t['strings'][17]+='; arbitraryJava()';self.assertIsNone(selected.action('AZ1018JAVA01',t))
 def test_selected_browser_adapter_precedes_generic_class_target(self):
  with patch('erp.record_creation.action',side_effect=AssertionError('Launch was interpreted as Edit')):
   a=toolbar.frame_actions('AZ1018JAVA01',{'group':'Z'},{},header=row('AZ1018JAVA01'),tools=[self.tool()])[0]
  self.assertTrue(a['selectedBrowser']);self.assertTrue(a['requiresSelection']);self.assertIsNone(a['reason'])
 def test_short_ids_and_master_default(self):
  self.assertEqual(selected.target('AA1001MAIN  '),'AA1001MAIN');self.assertEqual(selected.target('AA1001      '),'AA1001MASTER')
  for value in ['../bad','AA1001TOOLONG',None]:
   with self.assertRaises(ValueError):selected.target(value)
 def test_target_security_hidden_and_query_index(self):
  h=row('AA1001MAIN  ');h['strings'][22]='Z';self.assertIsNone(selected.description(h,{'group':'A'}));h['strings'][22]='A';h['numbers'][146]='1';self.assertIsNone(selected.description(h,{'group':'A'}));h['numbers'][146]='0'
  h['strings'][4]='ACTIVE';self.assertEqual(selected.description(h,{'group':'A'})['parameters'],{'queryIndex':'ACTIVE'})
  h['strings'][4]='MASTER';self.assertEqual(selected.description(h,{'group':'A'})['parameters'],{});self.assertEqual(selected.description(h,{'group':'A'},{'AA1001MASTER'})['parameters'],{'queryIndex':'MASTER'})
  h['strings'][47]='custom SQL';self.assertEqual(selected.description(h,{'group':'A'})['parameters'],{'queryIndex':'MASTER'})
 def test_catalog_production_scope_and_cap_are_retained(self):
  h=row('AA1001MAIN  ');other=row('AA9001MASTER');plan={'from':'verified_source r','where':'a=%s','args':[1],'order':'key_text + %s','orderArgs':[2],'cap':3}
  with patch('erp.production.query_plan',return_value=plan),patch.object(m,'query',return_value=[{'key_text':h['key_text']}]) as query:
   self.assertEqual(selected.candidates({'productionKey':'GROUP0001'},{'one':h,'two':other}),[h]);sql,args=query.call_args.args;self.assertIn('LIMIT 3',sql);self.assertEqual(args,[1,2])
 def test_dispatch_uses_selected_record_not_a_fixed_editor(self):
  action={'id':'LAUNCH','kind':'browser','selectedBrowser':True,'create':False,'requiresSelection':True};route={'id':'SOURCE','table':'AZ1018','frameActions':[action]}
  with patch('erp.native.table_definition',return_value=False),patch.object(m,'records',return_value=[row('AA1001MAIN  ')]):
   self.assertEqual(toolbar.resolve_launch(route,'LAUNCH',['AA1001MAIN  '],{})['routeId'],'BROWSER:AA1001MAIN')
   for keys in [[],['AA1001MAIN','AA9001MASTER']]:
    with self.assertRaises(ValueError):toolbar.resolve_launch(route,'LAUNCH',keys,{})

class SelectedBrowserLiveTests(unittest.TestCase):
 def test_workflo_launches_the_selected_browser_via_http_and_ui(self):
  import test_sessions as sessions
  sessions.SessionTests.setUpClass()
  try:
   client=sessions.Client();client.login(sessions.SessionTests.users['admin'],sessions.SessionTests.password)
   origin='PRODUCTION:ADMIN BROWSE0500';source=client.request('/api/route?id='+quote(origin))[0];action=next(a for a in source['frameActions'] if a.get('selectedBrowser'))
   keys=[]
   for target in ['AA1001MAIN','AA9001MASTER']:
    key=m.records('AZ1018',keys=[target])[0]['key_text'].rstrip();keys.append(key)
    result=client.request('/api/toolbar/launch',{'route':origin,'action':action['id'],'keys':[key]})[0]
    self.assertEqual(result['route']['browser'].rstrip(),target);self.assertEqual(result['route']['id'],'BROWSER:'+target)
    self.assertEqual(client.request('/api/route?id=BROWSER:'+target)[0]['browser'].rstrip(),target)
   node=os.environ.get('ERP_NODE_BIN') or str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
   data={'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'origin':origin,'action':action['id'],'keys':keys}
   run=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps(data),capture_output=True,text=True,timeout=240)
   self.assertEqual(run.returncode,0,run.stdout+'\n'+run.stderr)
  finally:sessions.SessionTests.tearDownClass()
if __name__=='__main__':unittest.main(verbosity=2)
