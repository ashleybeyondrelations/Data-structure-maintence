"""Per-login collaborative canvas. Memory cache + atomic private file snapshots, no SQL."""
import atexit,copy,fcntl,hashlib,json,os,tempfile,threading
from contextlib import contextmanager
from datetime import datetime,timezone
from pathlib import Path
from .db import CONFIG,ROOT
from .native import Conflict
MAX_HTML=8*1024*1024;MAX_STATE=8*1024*1024
FORBIDDEN={'__proto__','prototype','constructor'}
def now():return datetime.now(timezone.utc).isoformat()
def owner_name(value):
 if not isinstance(value,str) or not value.strip() or len(value)>64 or any(ord(c)<32 for c in value):raise ValueError('A valid login is required.')
 return value.strip().upper()
def require(user):
 if not user or not user.get('studio'):raise PermissionError('Application Studio access is required for Bridge.')
 return owner_name(user.get('username'))
def encoded(value):
 try:return json.dumps(value,ensure_ascii=False,allow_nan=False,separators=(',',':')).encode('utf8')
 except (ValueError,TypeError,RecursionError) as error:raise ValueError('Bridge state must be finite JSON data.') from error

def validate_state(state):
 if not isinstance(state,dict):raise ValueError('Shared state must be a JSON object.')
 def walk(v,depth=0):
  if depth>32:raise ValueError('Shared state nesting is too deep.')
  if isinstance(v,dict):
   for k,value in v.items():
    if not isinstance(k,str) or k in FORBIDDEN:raise ValueError('Unsupported shared-state key.')
    walk(value,depth+1)
  elif isinstance(v,list):
   for value in v:walk(value,depth+1)
  elif not (v is None or isinstance(v,(str,bool,int,float))):raise ValueError('Shared state must be JSON data.')
 walk(state)
 if len(encoded(state))>MAX_STATE:raise ValueError('Shared state exceeds the snapshot size limit.')
 return copy.deepcopy(state)

def equal(a,b):
 if isinstance(a,bool) or isinstance(b,bool):return type(a) is type(b) and a==b
 if isinstance(a,(int,float)) and isinstance(b,(int,float)):return a==b
 if type(a) is not type(b):return False
 if isinstance(a,dict):return a.keys()==b.keys() and all(equal(a[k],b[k]) for k in a)
 if isinstance(a,list):return len(a)==len(b) and all(equal(x,y) for x,y in zip(a,b))
 return a==b

def read_path(state,path):
 value=state
 for key in path:
  if not isinstance(value,dict):return False,None
  if key not in value:return False,None
  value=value[key]
 return True,value

def seed(owner):
 return {'format':1,'owner':owner,'version':1,'contentVersion':1,'title':'Bridge · shared sorting trial','html':(ROOT/'web/bridge_demo.html').read_text(),'state':{'placements':{},'notes':'','ready':{}},'updatedAt':now(),'updatedBy':'Bridge starter'}

class Store:
 def __init__(self,directory):self.directory=Path(directory);self.cache={};self.lock=threading.RLock()
 def stamp(self,path):
  stat=path.stat();return (stat.st_ino,stat.st_mtime_ns,stat.st_ctime_ns,stat.st_size)
 def paths(self,owner):
  digest=hashlib.sha256(owner.encode()).hexdigest();return self.directory/(digest+'.json'),self.directory/(digest+'.lock')
 @contextmanager
 def locked(self,owner):
  owner=owner_name(owner)
  with self.lock:
   self.directory.mkdir(mode=0o700,parents=True,exist_ok=True);os.chmod(self.directory,0o700)
   path,lock=self.paths(owner)
   with lock.open('a+') as handle:
    os.chmod(lock,0o600);fcntl.flock(handle,fcntl.LOCK_EX)
    try:
     stamp=self.stamp(path) if path.exists() else None
     cached=self.cache.get(owner)
     if not cached or cached[0]!=stamp:
      value=json.loads(path.read_text()) if stamp else seed(owner)
      if value.get('owner')!=owner or value.get('format')!=1:raise ValueError('Invalid Bridge snapshot identity or format.')
      self.cache[owner]=(stamp,value)
     yield owner,path,copy.deepcopy(self.cache[owner][1])
    finally:fcntl.flock(handle,fcntl.LOCK_UN)
 def write(self,owner,path,value):
  raw=encoded(value);fd,name=tempfile.mkstemp(prefix='.bridge-',dir=self.directory)
  try:
   with os.fdopen(fd,'wb') as handle:handle.write(raw);handle.flush();os.fsync(handle.fileno())
   os.replace(name,path)
   directory_fd=os.open(self.directory,os.O_RDONLY|os.O_DIRECTORY)
   try:os.fsync(directory_fd)
   finally:os.close(directory_fd)
  finally:
   if os.path.exists(name):os.unlink(name)
  self.cache[owner]=(self.stamp(path),copy.deepcopy(value))
 def read(self,owner,since=None):
  with self.locked(owner) as (owner,path,value):
   if not path.exists():self.write(owner,path,value)
   return {'unchanged':True,'version':value['version'],'owner':owner} if since==value['version'] else value
 def commit(self,owner,path,value,client):
  value['version']+=1;value['updatedAt']=now();value['updatedBy']=str(client or owner)[:80];self.write(owner,path,value);return value
 def patch(self,owner,content_version,changes,client=''):
  if type(content_version) is not int or not isinstance(changes,list) or not 1<=len(changes)<=256:raise ValueError('Invalid shared-state update.')
  with self.locked(owner) as (owner,path,value):
   if content_version!=value['contentVersion']:raise Conflict('The canvas changed. Reopen it before sending updates.')
   paths=[]
   for change in changes:
    if not isinstance(change,dict) or set(change)-{'path','base','exists','value','op'}:raise ValueError('Invalid shared-state change.')
    parts=change.get('path');op=change.get('op','set')
    if not isinstance(parts,list) or len(parts)>16 or any(not isinstance(k,str) or not k or len(k)>128 or k in FORBIDDEN for k in parts):raise ValueError('Use a valid object-key path.')
    if op not in ['set','delete'] or op=='set' and 'value' not in change or not parts and op=='delete' or type(change.get('exists')) is not bool:raise ValueError('Invalid shared-state operation.')
    if any(p[:len(parts)]==parts or parts[:len(p)]==p for p in paths):raise ValueError('Shared-state updates must use separate paths.')
    paths.append(parts);exists,current=read_path(value['state'],parts)
    if exists!=change['exists'] or exists and not equal(current,change.get('base')):raise Conflict('Another browser changed '+('.'.join(parts) or 'the shared state')+'. Review the latest value before retrying.')
   result=copy.deepcopy(value['state'])
   for change in changes:
    parts=change['path'];op=change.get('op','set')
    if not parts:result=change.get('value');continue
    parent=result
    for key in parts[:-1]:
     if not isinstance(parent,dict):raise Conflict('The shared-state structure changed. Refresh and review it.')
     parent=parent.setdefault(key,{})
    if not isinstance(parent,dict):raise Conflict('The shared-state structure changed. Refresh and review it.')
    if op=='delete':parent.pop(parts[-1],None)
    else:parent[parts[-1]]=change.get('value')
   value['state']=validate_state(result);return self.commit(owner,path,value,client)
 def publish(self,owner,title,html,content_version,state=None,replace_state=False,version=None,client='Publisher'):
  if not isinstance(title,str) or not title.strip() or len(title)>160 or not isinstance(html,str) or not html.strip() or len(html.encode())>MAX_HTML:raise ValueError('Provide a title and HTML canvas within the file size limit.')
  with self.locked(owner) as (owner,path,value):
   if type(content_version) is not int or content_version!=value['contentVersion']:raise Conflict('Someone published another canvas. Read the latest one before publishing.')
   if replace_state:
    if type(version) is not int or version!=value['version']:raise Conflict('Shared data changed. Review it before replacing the state.')
    value['state']=validate_state(state)
   value.update(title=title.strip(),html=html,contentVersion=value['contentVersion']+1)
   return self.commit(owner,path,value,client)
 def flush(self):
  with self.lock:owners=list(self.cache)
  for owner in owners:
   with self.lock:
    if not self.paths(owner)[0].exists():self.cache.pop(owner,None);continue
   with self.locked(owner) as (owner,path,value):
    if path.exists():self.write(owner,path,value)

STORE=Store(os.environ.get('ERP_BRIDGE_DIR',CONFIG.parent/'bridge'))
def read(user,since=None):return STORE.read(require(user),since)
def write(user,body):
 owner=require(user);operation=body.get('operation');client=body.get('client') or user.get('name') or owner
 if not isinstance(client,str) or len(client)>80:raise ValueError('Use a short collaborator label.')
 if operation=='patch' and not set(body)-{'operation','contentVersion','changes','client'}:return STORE.patch(owner,body.get('contentVersion'),body.get('changes'),client)
 if operation=='publish' and not set(body)-{'operation','title','html','contentVersion','state','version','client'}:return STORE.publish(owner,body.get('title'),body.get('html'),body.get('contentVersion'),body.get('state'),'state' in body,body.get('version'),client)
 raise ValueError('Unsupported Bridge operation or arguments.')
def flush():STORE.flush()
atexit.register(flush)
