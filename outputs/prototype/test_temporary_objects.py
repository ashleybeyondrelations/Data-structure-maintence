"""Session isolation, typed property bags and the temporary-object login copy."""
import copy,hashlib,json,time,unittest,urllib.error
from pathlib import Path
from erp import temporary_objects as temp,metadata as m,screen_designer as sd,login_actions
from erp.db import query,connect
import test_sessions as sessions

class TemporaryObjectTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  sessions.SessionTests.setUpClass();cls.users=sessions.SessionTests.users;cls.password=sessions.SessionTests.password
 @classmethod
 def tearDownClass(cls):sessions.SessionTests.tearDownClass();temp.purge()
 def client(self,role='admin'):
  c=sessions.Client();r,_=c.login(self.users[role],self.password);return c,r
 def create(self,c,props=None):return c.request('/api/temporary-objects',{'operation':'create','name':'context','properties':props or {}})[0]
 def expect(self,c,path,code,body=None):
  with self.assertRaises(urllib.error.HTTPError) as e:c.request(path,body)
  self.assertEqual(e.exception.code,code);e.exception.close()
 def test_dynamic_properties_need_no_dictionary_entries(self):
  c,_=self.client();before=query('SELECT COUNT(*) n FROM azField')[0]['n'];epoch=m.epoch()
  values={'text':{'type':'string','data':'value'},'count':{'type':'integer','data':7},'amount':{'type':'number','data':1.25},'checked':{'type':'boolean','data':False},'record':{'type':'object','data':{'x':1}},'list':{'type':'array','data':[1,'a']},'nothing':{'type':'null','data':None}}
  obj=self.create(c,values);fresh=c.request('/api/temporary-objects?id='+obj['id'])[0]
  for k,v in values.items():self.assertEqual(fresh['properties'][k]['type'],v['type']);self.assertEqual(fresh['properties'][k]['data'],v['data'])
  self.assertEqual(query('SELECT COUNT(*) n FROM azField')[0]['n'],before)
  changed=c.request('/api/temporary-objects',{'operation':'write','id':obj['id'],'version':obj['version'],'properties':{'newProperty':{'type':'boolean','data':True}}})[0]
  self.assertEqual(changed['id'],obj['id']);self.assertTrue(changed['properties']['newProperty']['data']);c.request('/api/logout',{})
  self.assertEqual(m.epoch(),epoch,'Temporary values invalidated compiled screen metadata.')
 def test_object_id_is_shared_across_calls_but_not_across_sessions(self):
  one,_=self.client();two,_=self.client();obj=self.create(one,{'value':{'type':'integer','data':9}})
  self.expect(two,'/api/temporary-objects?id='+obj['id'],403)
  self.expect(two,'/api/temporary-objects',403,{'operation':'write','id':obj['id'],'version':obj['version'],'properties':{}})
  self.expect(two,'/api/temporary-objects',403,{'operation':'delete','id':obj['id']})
  self.assertEqual(one.request('/api/temporary-objects?id='+obj['id'])[0]['properties']['value']['data'],9)
  one.request('/api/logout',{});two.request('/api/logout',{})
 def test_types_versions_and_owner_injection_fail_closed(self):
  c,_=self.client();obj=self.create(c)
  self.expect(c,'/api/temporary-objects',400,{'operation':'write','id':obj['id'],'version':0,'properties':{'x':{'type':'integer','data':True}}})
  c.request('/api/temporary-objects',{'operation':'write','id':obj['id'],'version':0,'properties':{'x':{'type':'integer','data':1}}})
  self.expect(c,'/api/temporary-objects',409,{'operation':'write','id':obj['id'],'version':0,'properties':{'x':{'type':'integer','data':2}}})
  self.expect(c,'/api/temporary-objects',400,{'operation':'create','name':'x','session_hash':'forged','properties':{}})
  self.expect(c,'/api/temporary-objects',400,{'operation':'create','name':'context','properties':{'__proto__':{'type':'object','data':{}}}})
  c.request('/api/logout',{})
 def test_credentials_never_enter_sql_or_public_object_responses(self):
  c,_=self.client();obj=self.create(c,{'password':{'type':'string','data':self.password,'sensitive':False},'nested':{'type':'object','data':{'token':'private'},'sensitive':False}})
  rows=query('SELECT property_name,value_json,is_sensitive FROM temporary_object_values WHERE object_id=%s',[obj['id']])
  self.assertTrue(all(r['is_sensitive'] and r['value_json'] is None for r in rows))
  self.assertNotIn(self.password,json.dumps(obj));self.assertTrue(all(v['data'] is None for v in obj['properties'].values()))
  c.request('/api/logout',{});self.assertFalse(query('SELECT 1 FROM temporary_objects WHERE object_id=%s',[obj['id']]))
 def test_dictionary_sensitivity_promotes_existing_values_to_memory(self):
  from erp import auth
  c,_=self.client();obj=self.create(c,{'value':{'type':'string','data':'sample-private-value'}})
  owner=auth.session('; '.join(k.name+'='+k.value for k in c.jar))
  binding=temp.validate_dictionary({'object':'context','property':'value','type':'string','sensitive':False},m.records('AZ1002',keys=['AZ1030A002'])[0])
  self.assertTrue(binding['sensitive'])
  field={'id':'test','key':'@context:value','ignored':False,'enabled':True,'visibility':{'feature':''},'temporaryBinding':binding}
  values,_,_=temp.evaluate_fields({'header':'test','screens':{'test':{'fields':[field]}}},owner,{}, {'context':obj['id']},set(),{})
  self.assertNotIn('@context:value',values)
  row=query('SELECT value_json,is_sensitive FROM temporary_object_values WHERE object_id=%s',[obj['id']])[0]
  self.assertIsNone(row['value_json']);self.assertTrue(row['is_sensitive'])
  self.assertFalse(temp.coerce_screen('boolean','false'));self.assertTrue(temp.coerce_screen('boolean','true'))
  c.request('/api/logout',{})
 def test_idle_expiry_and_logout_end_temporary_lifetimes(self):
  c,_=self.client('other');obj=self.create(c)
  with connect() as db,db.cursor() as q:q.execute('UPDATE web_sessions SET last_seen=%s WHERE username=%s',[int(time.time())-1900,self.users['other']])
  self.assertFalse(c.request('/api/session')[0]['authenticated']);self.assertFalse(query('SELECT 1 FROM temporary_objects WHERE object_id=%s',[obj['id']]))
 def test_copy_retains_java_dictionary_and_temporary_storage(self):
  report=json.loads(Path('outputs/temporary-login-copy.json').read_text());self.assertTrue(report['sourceUnchanged'])
  controls=m.records('AZ1333',prefix='HR7020TMPSEC')
  self.assertEqual(sum(r['strings'][2].strip()+r['strings'][3].strip()=='AZ1030' for r in controls),2)
  doc=sd.document('HR7020LOGTMP');fields=doc['screens'][doc['header']]['fields'];bags=[f for f in fields if f.get('temporaryBinding')]
  self.assertEqual(len(bags),2);self.assertEqual({f['field'] for f in bags},{'AZ1030A002','AZ1030N001'})
  runtime=m.definition('HR7020TMPSEC')[0]
  self.assertEqual({f['dictionaryField'] for f in runtime['fields'] if f.get('temporaryBinding')},{'AZ1030A002','AZ1030N001'})
  self.assertTrue(all(f['key'].startswith('@') and f['binding']['kind']=='temporary' for f in runtime['fields'] if f.get('temporaryBinding')))
  result=sd.save({'username':'TEMP_TEST','group':'Z','studio':True},{'document':copy.deepcopy(doc),'base':doc['base']})
  self.assertTrue(result['saved']);self.assertFalse(result['sources'])
  bad=copy.deepcopy(doc);next(f for f in bad['screens'][bad['header']]['fields'] if f.get('temporaryBinding') and f['temporaryBinding']['property']=='rememberMe')['temporaryBinding']['type']='string'
  with self.assertRaisesRegex(ValueError,'conflicts'):sd.save({'username':'TEMP_TEST','group':'Z','studio':True},{'document':bad,'base':bad['base']})
 def test_failed_receiver_clears_password_but_keeps_current_session(self):
  c,_=self.client();spec=c.request('/api/login-screen')[0]
  obj=self.create(c,{'password':{'type':'string','data':'deliberately-wrong'},'rememberMe':{'type':'boolean','data':False}})
  person={f['column']:self.users['admin'] if f['role']=='username' else '' for f in spec['fields'] if not f['temporaryBinding']}
  self.expect(c,'/api/login',400,{'frame':spec['frame'],'action':spec['submit']['id'],'objects':{'hrPerson':person},'temporaryObjects':{'login':obj['id']}})
  self.assertTrue(c.request('/api/session')[0]['authenticated'])
  self.assertNotIn('password',c.request('/api/temporary-objects?id='+obj['id'])[0]['properties'])
  c.request('/api/logout',{})
 def test_frame_keeps_object_id_and_receiver_logs_in_by_id(self):
  c,_=self.client();spec=c.request('/api/login-screen?frame=HR7020LOGTMP')[0]
  self.assertEqual(spec['objects'],['hrPerson']);self.assertEqual(spec['temporaryObjects'],['login'])
  first=c.request('/api/frame/evaluate',{'screen':'HR7020LOGTMP','event':'new'})[0];oid=first['temporaryObjects']['login']
  changed=c.request('/api/frame/evaluate',{'screen':'HR7020LOGTMP','event':'change','temporaryObjects':{'login':oid},'values':{'@login:password':self.password,'@login:rememberMe':True}})[0]
  self.assertEqual(changed['temporaryObjects']['login'],oid);self.assertNotIn(self.password,json.dumps(changed))
  next_call=c.request('/api/frame/evaluate',{'screen':'HR7020LOGTMP','event':'repaint','temporaryObjects':{'login':oid}})[0]
  self.assertTrue(next_call['values']['@login:rememberMe'])
  person={f['column']:self.users['admin'] if f['role']=='username' else '' for f in spec['fields'] if not f['temporaryBinding']}
  result,_=c.request('/api/login',{'frame':spec['frame'],'action':spec['submit']['id'],'objects':{'hrPerson':person},'temporaryObjects':{'login':oid}})
  c.csrf=result['user']['csrf'];self.assertTrue(result['authenticated']);self.assertEqual(result['temporaryObjects']['login'],oid)
  self.assertFalse(query('SELECT 1 FROM temporary_object_values WHERE object_id=%s AND property_name=%s',[oid,'password']))
  self.assertTrue(c.request('/api/temporary-objects?id='+oid)[0]['properties']['rememberMe']['data']);c.request('/api/logout',{})

if __name__=='__main__':unittest.main()
