"""SQL-named login inputs, metadata dispatch and server-owned authority."""
import copy,json,time,unittest,urllib.error
from unittest.mock import patch
from erp import auth,login_actions as login,metadata as m
from erp.db import query,connect
from test_sessions import SessionTests,Client

class LoginObjectTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):SessionTests.setUpClass();cls.users=SessionTests.users;cls.password=SessionTests.password
 @classmethod
 def tearDownClass(cls):SessionTests.tearDownClass()
 def payload(self,role='admin',**changes):
  spec=login.definition();values={'username':self.users[role],'password':self.password,'site':'','location':'MASTER','remember':False,'group':''};values.update(changes)
  objects={name:{} for name in spec['objects']};temporary={slot:{'properties':{}} for slot in spec['temporaryObjects']}
  for f in spec['fields']:
   if f['temporaryBinding']:temporary[f['object']]['properties'][f['column']]={'type':f['temporaryBinding']['type'],'data':values[f['role']],'sensitive':f['temporaryBinding']['sensitive']}
   else:objects[f['object']][f['column']]=values[f['role']]
  return {'frame':spec['frame'],'action':spec['submit']['id'],'objects':objects,'temporaryObjects':temporary}
 def sign_in(self,role='admin',**changes):
  client=Client();result,headers=client.request('/api/login',self.payload(role,**changes));client.csrf=result['user']['csrf'];return client,result,headers
 def reject(self,payload,status=400):
  client=Client()
  with self.assertRaises(urllib.error.HTTPError) as e:client.request('/api/login',payload)
  self.assertEqual(e.exception.code,status);e.exception.close();self.assertFalse(client.request('/api/session')[0]['authenticated'])
 def test_public_frame_and_button_use_sql_names_without_private_data(self):
  spec=Client().request('/api/login-screen')[0]
  self.assertEqual(spec['frame'],'HR7020LOGTMP');self.assertEqual(spec['panel'],'HR7020TMPSEC')
  self.assertEqual(spec['objects'],['hrPerson'])
  self.assertEqual({f['role'] for f in spec['fields']},{'username','password','site','location','remember','group'})
  self.assertEqual(spec['submit']['classId'],'USER_SEC LOGIN');self.assertEqual(spec['submit']['classMethod'],'LOGIN')
  self.assertEqual(next(f for f in spec['fields'] if f['role']=='password')['temporaryBinding']['object'],'login')
  for token in ['raw_record','defaultValue','defaultExpression','javaActionOnPress','loginPassword']:self.assertNotIn(token,json.dumps(spec))
 def test_sql_named_objects_authenticate_without_persisting_objects(self):
  before=query('SELECT COUNT(*) n FROM azObjects')[0]['n']
  client,result,headers=self.sign_in();self.assertTrue(result['authenticated']);self.assertTrue(result['user']['studio'])
  self.assertEqual(result['user']['location'],'MASTER');self.assertNotIn(self.password,json.dumps(result));self.assertIn('HttpOnly',headers['Set-Cookie'])
  self.assertEqual(query('SELECT COUNT(*) n FROM azObjects')[0]['n'],before)
  client.request('/api/logout',{});self.assertFalse(client.request('/api/session')[0]['authenticated'])
 def test_unknown_objects_columns_and_non_string_values_are_rejected(self):
  for mutate in [lambda p:p['objects'].update(web_accounts={}),lambda p:p['objects']['hrPerson'].update(loginPassword=self.password),lambda p:p['objects']['hrPerson'].update(personId={'sql':'SELECT 1'}),lambda p:p['objects'].update({'hrPerson; DROP TABLE hrPerson':{}})]:
   payload=self.payload();mutate(payload);self.reject(payload)
 def test_action_and_frame_are_server_resolved(self):
  payload=self.payload();payload['action']='USER_SEC ADD_TO_GROUPS';self.reject(payload,403)
  payload=self.payload();payload['frame']='HR7020MASTER';self.reject(payload,403)
  payload=self.payload();payload['classMethod']='SET_GROUPS';self.reject(payload)
 def test_client_cannot_change_security_group_site_or_location(self):
  for changes in [{'group':'Z'},{'site':'OTHER'},{'location':'OTHER'}]:
   before=query('SELECT COUNT(*) n FROM web_sessions WHERE username=%s',[self.users['operator']])[0]['n']
   self.reject(self.payload('operator',**changes))
   self.assertEqual(query('SELECT COUNT(*) n FROM web_sessions WHERE username=%s',[self.users['operator']])[0]['n'],before)
  client,result,_=self.sign_in('operator',group='X');self.assertEqual(result['user']['group'],'X');self.assertFalse(result['user']['studio']);client.request('/api/logout',{})
 def test_remember_me_uses_revocable_token_and_thirty_day_expiry(self):
  client,result,headers=self.sign_in(remember=True)
  self.assertGreater(result['user']['expiresAt']-int(time.time()),auth.REMEMBER_LIFETIME-10)
  self.assertIn('Max-Age=259',headers['Set-Cookie'])
  with connect() as db,db.cursor() as q:q.execute('UPDATE web_sessions SET last_seen=%s WHERE username=%s',[int(time.time())-auth.IDLE-60,self.users['admin']])
  self.assertTrue(client.request('/api/session')[0]['authenticated'])
  # A normal login's cleanup must not remove remembered sessions after 30 min.
  with connect() as db,db.cursor() as q:q.execute('UPDATE web_sessions SET last_seen=%s WHERE username=%s',[int(time.time())-auth.IDLE-60,self.users['admin']])
  other,_,_=self.sign_in('other');self.assertTrue(client.request('/api/session')[0]['authenticated']);other.request('/api/logout',{})
  client.request('/api/logout',{});self.assertFalse(client.request('/api/session')[0]['authenticated'])
 def test_normal_sessions_still_expire_after_idle_timeout(self):
  client,result,_=self.sign_in('other');self.assertLessEqual(result['user']['expiresAt']-int(time.time()),auth.LIFETIME)
  with connect() as db,db.cursor() as q:q.execute('UPDATE web_sessions SET last_seen=%s WHERE username=%s',[int(time.time())-auth.IDLE-60,self.users['other']])
  self.assertFalse(client.request('/api/session')[0]['authenticated'])
 def test_modified_class_and_feature_disabled_remember_are_rejected(self):
  original=m.records
  def changed(table,**kw):
   rows=copy.deepcopy(original(table,**kw))
   if table=='AZ1036':
    for row in rows:row['strings'][16]='arbitraryMethod'
   return rows
  with patch.object(m,'records',side_effect=changed):
   with self.assertRaisesRegex(ValueError,'registered class'):login.definition()
  with patch('erp.menu_permissions.state',return_value=({},'fixture')):
   with self.assertRaisesRegex(ValueError,'not enabled'):login.execute(self.payload(remember=True))
  payload=self.payload();payload['temporaryObjects']['login']['properties']['rememberMe']['data']='true';self.reject(payload)

if __name__=='__main__':unittest.main()
