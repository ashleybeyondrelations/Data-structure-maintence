"""Session and authorization integration tests, using disposable local test accounts."""
import hashlib,http.cookiejar,json,secrets,time,unittest,urllib.error,urllib.request,uuid
from erp.db import connect,query
from erp import auth
BASE='http://127.0.0.1:8766'
class Client:
 def __init__(self):self.jar=http.cookiejar.CookieJar();self.opener=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(self.jar));self.csrf=''
 def request(self,path,body=None,csrf=True):
  headers={'Content-Type':'application/json'}
  if csrf and self.csrf:headers['X-CSRF-Token']=self.csrf
  r=self.opener.open(urllib.request.Request(BASE+path,data=json.dumps(body).encode() if body is not None else None,headers=headers));return json.load(r),r.headers
 def login(self,user,password):
  result,h=self.request('/api/login',{'username':user,'password':password});self.csrf=result['user']['csrf'];return result,h
class SessionTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  cls.password=secrets.token_urlsafe(25);cls.users={};prefix='TEST_'+uuid.uuid4().hex[:10].upper()
  with connect() as c,c.cursor() as q:
   for role,group in [('low','A'),('operator','X'),('admin','Z'),('other','Z')]:
    name=prefix+'_'+role.upper();salt=secrets.token_bytes(16);profile={'username':name,'name':'Disposable '+role,'group':group,'company':'TEST','fileSystem':'CUBE','location':'MASTER','enabled':True};q.execute('INSERT INTO web_accounts(username,salt,password_hash,origin,profile) VALUES(%s,%s,%s,"local",%s)',(name,salt,auth.password_hash(cls.password,salt),json.dumps(profile)));cls.users[role]=name
 @classmethod
 def tearDownClass(cls):
  with connect() as c,c.cursor() as q:
   for username in cls.users.values():
    q.execute('DELETE FROM prototype_drafts WHERE owner_user=%s',(username,));q.execute('DELETE FROM web_sessions WHERE username=%s',(username,));q.execute('DELETE FROM web_accounts WHERE username=%s',(username,))
 def user(self,role):
  client=Client();client.login(self.users[role],self.password);return client
 def expect_status(self,client,path,code,body=None,csrf=True):
  with self.assertRaises(urllib.error.HTTPError) as error:client.request(path,body,csrf)
  self.assertEqual(error.exception.code,code);error.exception.close()
 def test_anonymous_and_bad_password(self):
  c=Client();self.assertFalse(c.request('/api/session')[0]['authenticated']);self.expect_status(c,'/api/screens',401);self.expect_status(c,'/api/lookup?table=HR7020',401)
  self.expect_status(c,'/api/login',400,{'username':self.users['low'],'password':'deliberately wrong'})
 def test_cookie_logout_and_expiry(self):
  c=Client();data,headers=c.login(self.users['admin'],self.password);cookie=headers['Set-Cookie'];self.assertIn('HttpOnly',cookie);self.assertIn('SameSite=Strict',cookie);self.assertTrue(data['user']['studio']);self.assertNotIn('password',json.dumps(data).lower())
  c.request('/api/logout',{});self.expect_status(c,'/api/screens',401)
  c.login(self.users['admin'],self.password)
  with connect() as con,con.cursor() as q:q.execute('UPDATE web_sessions SET expires_at=%s WHERE username=%s',(int(time.time())-1,self.users['admin']))
  self.assertFalse(c.request('/api/session')[0]['authenticated'])
 def test_group_restrictions_are_enforced_on_server(self):
  low=self.user('low');self.assertIsNone(low.request('/api/menu')[0]['root']);self.expect_status(low,'/api/screen?id=AA9001MASTER',403);self.expect_status(low,'/api/lookup?table=AA9001',403);self.expect_status(low,'/api/route?id=AZ4505',403)
  operator=self.user('operator');self.expect_status(operator,'/api/layout?screen=AA9001MASTER',403);self.expect_status(operator,'/api/schema?table=AA9001',403);self.expect_status(operator,'/api/schema/apply',403,{'table':'AA9001','digest':'invalid'})
  screens=operator.request('/api/screens')[0];self.assertNotIn('AZ1002MASTER',{s['id'] for s in screens});self.expect_status(operator,'/api/screen?id=AZ1002MASTER',403)
 def test_menu_route_and_csrf(self):
  admin=self.user('admin');menus=admin.request('/api/menu')[0];self.assertEqual(menus['root'],'APP:ROOT');self.assertEqual(menus['pages']['AZ05']['title'],'BDK Application Manager');route=admin.request('/api/route?id=AZ4505')[0];self.assertEqual(route['table'],'AZ1033');self.assertEqual(route['kind'],'browser')
  self.expect_status(admin,'/api/draft',403,{'screen':'AA9001MASTER','values':{}},csrf=False)
 def test_draft_ownership(self):
  one=self.user('admin');two=self.user('other');draft=one.request('/api/draft',{'screen':'AA9001MASTER','values':{'AA9001MASTER001100':'Owner value'}})[0]
  self.expect_status(two,'/api/draft',403,{'id':draft['id'],'screen':'AA9001MASTER','values':{'AA9001MASTER001100':'Other value'}})
  data=query('SELECT values_json FROM prototype_drafts WHERE id=%s',(draft['id'],))[0];self.assertIn('Owner value',data['values_json']);self.assertNotIn('Other value',data['values_json'])
if __name__=='__main__':unittest.main(verbosity=2)
