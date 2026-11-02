"""Local web accounts seeded from imported login users; expiring server-side sessions."""
import hashlib,hmac,json,secrets,time
from http.cookies import SimpleCookie
from .db import connect,query
from . import metadata as m
COOKIE='bdk_session';LIFETIME=8*3600;IDLE=30*60
REMEMBER_LIFETIME=30*24*3600
DUMMY_SALT=b'bdk-dummy-salt!!'
def password_hash(password,salt):return hashlib.scrypt(password.encode('utf-8'),salt=salt,n=16384,r=8,p=1,dklen=32)
def legacy_profile(username):
 rows=m.records('HR7020',keys=[username])
 if not rows:return None
 s,n=rows[0]['strings'],rows[0]['numbers']
 return {'username':s[0].strip(),'name':s[1].strip(),'group':s[3].strip(),'site':s[118].strip() if len(s)>118 else '', 'company':s[46].strip(),'fileSystem':s[47].strip(),'location':s[37].strip(),'enabled':len(n)>24 and n[24]=='1','menuFlags':{'N'+str(i).zfill(3):bool(float(n[i] or 0)) for i in [5,17,30,33,38,39,43] if i<len(n)},'menuAccess':not (len(n)>46 and float(n[46] or 0)) or not (s[15].strip() or s[16].strip())}
def initialize():
 with connect() as c,c.cursor() as q:
  q.execute('''CREATE TABLE IF NOT EXISTS web_accounts(username VARCHAR(64) PRIMARY KEY,salt VARBINARY(32) NOT NULL,password_hash VARBINARY(64) NOT NULL,origin VARCHAR(20) NOT NULL,profile JSON NOT NULL,enabled BOOLEAN NOT NULL DEFAULT TRUE,failures INT NOT NULL DEFAULT 0,locked_until BIGINT NOT NULL DEFAULT 0)''')
  q.execute('''CREATE TABLE IF NOT EXISTS web_sessions(token_hash BINARY(32) PRIMARY KEY,username VARCHAR(64) NOT NULL,csrf_token VARCHAR(64) NOT NULL,created_at BIGINT NOT NULL,expires_at BIGINT NOT NULL,last_seen BIGINT NOT NULL,FOREIGN KEY(username) REFERENCES web_accounts(username))''')
  for r in m.records('HR7020'):
   s,n=r['strings'],r['numbers'];username=s[0].strip()
   if not username or len(n)<=24 or n[24]!='1' or not s[2].strip():continue
   q.execute('SELECT username FROM web_accounts WHERE username=%s',(username,))
   if q.fetchone():continue
   salt=secrets.token_bytes(16);profile=legacy_profile(username)
   q.execute('INSERT INTO web_accounts(username,salt,password_hash,origin,profile) VALUES(%s,%s,%s,"legacy",%s)',(username,salt,password_hash(s[2].strip(),salt),json.dumps(profile)))
def allowed(group,required):
 # AZRTN009.PUB line 1200: USER_GROUP$ >= GROUP_CHECK$.
 return bool(group) and group>=required

def profile(account):
 value=legacy_profile(account['username']) if account['origin']=='legacy' else json.loads(account['profile'])
 if not value or not value.get('enabled',True) or not account['enabled']:return None
 pages=m.records('AZ1007',keys=['AZ05']);required=pages[0]['strings'][7].strip() if pages else 'Z'
 return {**value,'studio':allowed(value['group'],required)}
def login(username,password,*,context=None,remember=False):
 username=str(username).strip().upper()
 if not isinstance(password,str) or len(password)>1024 or len(username)>64:raise ValueError('Invalid user ID or password.')
 now=int(time.time());rows=query('SELECT * FROM web_accounts WHERE username=%s',(username,));account=rows[0] if rows else None
 candidate=password_hash(password,account['salt'] if account else DUMMY_SALT)
 valid=account and hmac.compare_digest(candidate,account['password_hash']);user=profile(account) if valid else None
 if account and account['locked_until']>now:raise PermissionError('Too many attempts. Try again in a few minutes.')
 if not valid or not user:
  if account:
   failures=account['failures']+1
   with connect() as c,c.cursor() as q:q.execute('UPDATE web_accounts SET failures=%s,locked_until=%s WHERE username=%s',(failures,now+300 if failures>=5 else 0,username))
  raise ValueError('Invalid user ID or password.')
 # Screen objects contain requests, never security authority. Java USER_SEC also
 # reloads the person after validating credentials. Do not persist submitted rows.
 for field in ['site','location','group']:
  requested=(context or {}).get(field,'')
  if requested and requested.strip().casefold()!=str(user.get(field,'')).strip().casefold():raise ValueError('The supplied sign-in context is not available for this account.')
 lifetime=REMEMBER_LIFETIME if remember else LIFETIME
 token=secrets.token_urlsafe(32);csrf=secrets.token_urlsafe(32)
 with connect() as c,c.cursor() as q:
  q.execute('UPDATE web_accounts SET failures=0,locked_until=0 WHERE username=%s',(username,));q.execute('DELETE FROM web_sessions WHERE expires_at<%s OR last_seen<%s-IF(expires_at-created_at>%s,%s,%s)',(now,now,LIFETIME,REMEMBER_LIFETIME,IDLE))
  q.execute('INSERT INTO web_sessions VALUES(%s,%s,%s,%s,%s,%s)',(hashlib.sha256(token.encode()).digest(),username,csrf,now,now+lifetime,now))
 return token,{**user,'csrf':csrf,'expiresAt':now+lifetime}
def session(cookie_header):
 cookie=SimpleCookie()
 try:cookie.load(cookie_header or '');token=cookie[COOKIE].value
 except (KeyError,ValueError):return None
 token_hash=hashlib.sha256(token.encode()).digest();now=int(time.time())
 rows=query('SELECT a.*,s.csrf_token,s.expires_at,s.last_seen FROM web_sessions s JOIN web_accounts a ON s.username=a.username WHERE token_hash=%s AND expires_at>%s AND last_seen>%s-IF(s.expires_at-s.created_at>%s,%s,%s)',(token_hash,now,now,LIFETIME,REMEMBER_LIFETIME,IDLE))
 if not rows:
  logout({'_token_hash':token_hash});return None
 account=rows[0];user=profile(account)
 if not user:
  logout({'_token_hash':token_hash});return None
 if account['last_seen']<now-60:
  with connect() as c,c.cursor() as q:q.execute('UPDATE web_sessions SET last_seen=%s WHERE token_hash=%s',(now,token_hash))
 return {**user,'csrf':account['csrf_token'],'expiresAt':account['expires_at'],'_token_hash':token_hash}
def public(user):return {k:v for k,v in user.items() if not k.startswith('_')}
def logout(user):
 from .temporary_objects import end_session,purge
 end_session(user)
 with connect() as c,c.cursor() as q:q.execute('DELETE FROM web_sessions WHERE token_hash=%s',(user['_token_hash'],))
 purge()
def cookie(token,lifetime=LIFETIME):return f'{COOKIE}={token}; Path=/; HttpOnly; SameSite=Strict; Max-Age={min(REMEMBER_LIFETIME,max(0,int(lifetime))) if token else 0}'
