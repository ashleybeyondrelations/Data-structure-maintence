"""Session-owned typed property bags. Properties may optionally retain AZ dictionary identities for Java emission.

Nonsecret values use the SQL pivot store; sensitive values exist only in process
memory and are never returned by the public API. A routine resolves an object ID
with the caller's server-established session context.
"""
import copy,hashlib,json,math,re,secrets,threading,time,uuid
from .db import query,connect
from .native import Conflict

TYPES={'string','integer','number','boolean','object','array','null'}
NAME=re.compile(r'[A-Za-z_][A-Za-z0-9_.-]{0,63}')
LOCK=threading.RLock();SECRETS={};BINDINGS={}
SECRET_NAME=re.compile(r'password|secret|token|credential|api.?key|private.?key',re.I)
def secret_data(value):
 if isinstance(value,dict):return any(SECRET_NAME.search(str(k)) or secret_data(v) for k,v in value.items())
 if isinstance(value,list):return any(secret_data(v) for v in value)
 return False
def name(value):
 if not isinstance(value,str) or not NAME.fullmatch(value) or value in {'__proto__','constructor','prototype'}:raise ValueError('Use a property/object name of up to 64 letters, digits or underscores.')
 return value
def validate(kind,value):
 if kind not in TYPES:raise ValueError('Unsupported temporary value type.')
 valid={'string':isinstance(value,str),'integer':isinstance(value,int) and not isinstance(value,bool),'number':isinstance(value,(int,float)) and not isinstance(value,bool),'boolean':isinstance(value,bool),'object':isinstance(value,dict),'array':isinstance(value,list),'null':value is None}[kind]
 if not valid:raise ValueError('Temporary value does not match its declared type.')
 try:encoded=json.dumps(value,allow_nan=False,separators=(',',':'))
 except (TypeError,ValueError):raise ValueError('Temporary values must be finite JSON data.')
 if len(encoded.encode())>65536:raise ValueError('Temporary property exceeds 64 KiB.')
 return encoded
def properties(values):
 if not isinstance(values,dict) or len(values)>128:raise ValueError('Use at most 128 temporary properties.')
 result={}
 for prop,item in values.items():
  name(prop)
  if not isinstance(item,dict) or set(item)-{'type','data','sensitive'} or type(item.get('sensitive',False)) is not bool:raise ValueError('A property needs type, data and optional sensitive flag.')
  result[prop]={**item,'encoded':validate(item.get('type'),item.get('data')),'sensitive':bool(item.get('sensitive',False) or SECRET_NAME.search(prop) or secret_data(item.get('data')))}
 return result
def request_context():return {'_request_scope':secrets.token_bytes(32),'expiresAt':int(time.time())+60}
def scope(owner):
 field='session_hash' if owner.get('_token_hash') else 'request_scope';value=owner.get('_token_hash') or owner.get('_request_scope')
 if not isinstance(value,bytes) or len(value)!=32:raise PermissionError('A server-established session is required for temporary objects.')
 return field,value
def _forget(ids):
 with LOCK:
  for oid in ids:SECRETS.pop(oid,None)
def purge():
 now=int(time.time())
 with connect() as db,db.cursor() as q:
  q.execute('SELECT object_id FROM temporary_objects WHERE expires_at<=%s',[now]);ids=[r['object_id'] for r in q.fetchall()]
  q.execute('DELETE FROM temporary_objects WHERE expires_at<=%s',[now])
 _forget(ids)
 with LOCK:
  for oid,props in list(SECRETS.items()):
   if all(v[1]<=now for v in props.values()):SECRETS.pop(oid,None)
  memory_ids=list(SECRETS)
 if memory_ids:
  existing={r['object_id'] for r in query('SELECT object_id FROM temporary_objects WHERE object_id IN ('+','.join(['%s']*len(memory_ids))+')',memory_ids)}
  _forget(set(memory_ids)-existing)
def create(owner,object_name,values=None):
 name(object_name);prepared=properties(values or {});field,token=scope(owner);purge();now=int(time.time());expires=int(owner['expiresAt'])
 if expires<=now:raise PermissionError('The temporary-object session expired.')
 count=query('SELECT COUNT(*) n FROM temporary_objects WHERE '+field+'=%s',[token])[0]['n']
 if count>=64:raise ValueError('This session already has 64 temporary objects.')
 oid=str(uuid.uuid4())
 with connect() as db,db.cursor() as q:q.execute('INSERT INTO temporary_objects(object_id,object_name,'+field+',created_at,updated_at,expires_at) VALUES(%s,%s,%s,%s,%s,%s)',[oid,object_name,token,now,now,expires])
 try:
  if prepared:write(owner,oid,values,0)
 except BaseException:delete(owner,oid);raise
 try:return read(owner,oid)
 except PermissionError:_forget([oid]);raise
def _row(q,owner,oid,lock=False):
 if not isinstance(oid,str):raise ValueError('A temporary-object ID is required.')
 try:uuid.UUID(oid)
 except (ValueError,AttributeError):raise ValueError('Use a valid temporary-object ID.')
 field,token=scope(owner)
 q.execute('SELECT * FROM temporary_objects WHERE object_id=%s AND '+field+'=%s AND expires_at>%s'+(' FOR UPDATE' if lock else ''),[oid,token,int(time.time())]);row=q.fetchone()
 if not row:raise PermissionError('This temporary object is not available in the current session.')
 return row
def read(owner,oid,*,internal=False):
 with connect() as db,db.cursor() as q:
  row=_row(q,owner,oid);q.execute('SELECT property_name,value_type,value_json,is_sensitive FROM temporary_object_values WHERE object_id=%s ORDER BY property_name',[oid]);rows=q.fetchall()
 result={}
 for r in rows:
  data=json.loads(r['value_json']) if isinstance(r['value_json'],str) else r['value_json'];available=True
  if r['is_sensitive']:
   with LOCK:secret=SECRETS.get(oid,{}).get(r['property_name'])
   available=bool(secret and secret[1]>time.time());data=copy.deepcopy(secret[0]) if internal and available else None
  result[r['property_name']]={'type':r['value_type'],'data':data,'sensitive':bool(r['is_sensitive']),'available':available}
 return {'id':oid,'name':row['object_name'],'version':row['revision'],'expiresAt':row['expires_at'],'properties':result}
def write(owner,oid,values,version):
 prepared=properties(values)
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   row=_row(q,owner,oid,True)
   if version!=row['revision']:raise Conflict('The temporary object changed. Read its current version before updating it.')
   q.execute('SELECT property_name,OCTET_LENGTH(value_json) size FROM temporary_object_values WHERE object_id=%s',[oid]);sizes={r['property_name']:r['size'] or 0 for r in q.fetchall()}
   with LOCK:
    for p,v in SECRETS.get(oid,{}).items():sizes[p]=len(json.dumps(v[0],allow_nan=False).encode())
   sizes.update({p:len(v['encoded'].encode()) for p,v in prepared.items()})
   if len(sizes)>128 or sum(sizes.values())>65536:raise ValueError('A temporary object allows 128 properties and 64 KiB of values.')
   for prop,item in prepared.items():
    q.execute('INSERT INTO temporary_object_values(object_id,property_name,value_type,value_json,is_sensitive) VALUES(%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE value_type=VALUES(value_type),value_json=VALUES(value_json),is_sensitive=VALUES(is_sensitive)',[oid,prop,item['type'],None if item['sensitive'] else item['encoded'],item['sensitive']])
   q.execute('UPDATE temporary_objects SET revision=revision+1,updated_at=%s WHERE object_id=%s',[int(time.time()),oid]);db.commit()
  except BaseException:db.rollback();raise
 with LOCK:
  for prop,item in prepared.items():
   if item['sensitive']:SECRETS.setdefault(oid,{})[prop]=(copy.deepcopy(item['data']),row['expires_at'])
   else:SECRETS.get(oid,{}).pop(prop,None)
 try:return read(owner,oid)
 except PermissionError:_forget([oid]);raise
def clear_sensitive(owner,oid):
 with connect() as db,db.cursor() as q:
  _row(q,owner,oid);q.execute('DELETE FROM temporary_object_values WHERE object_id=%s AND is_sensitive=TRUE',[oid])
 _forget([oid])
def attach_session(request_owner,oid,session_owner):
 field,token=scope(session_owner)
 if field!='session_hash':raise PermissionError('An authenticated session is required.')
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   _row(q,request_owner,oid,True);q.execute('UPDATE temporary_objects SET session_hash=%s,request_scope=NULL,expires_at=%s WHERE object_id=%s',[token,session_owner['expiresAt'],oid]);db.commit()
  except BaseException:db.rollback();raise
def delete(owner,oid):
 with connect() as db,db.cursor() as q:_row(q,owner,oid);q.execute('DELETE FROM temporary_objects WHERE object_id=%s',[oid])
 _forget([oid])
def end_session(owner):
 field,token=scope(owner);ids=[r['object_id'] for r in query('SELECT object_id FROM temporary_objects WHERE '+field+'=%s',[token])]
 with connect() as db,db.cursor() as q:q.execute('DELETE FROM temporary_objects WHERE '+field+'=%s',[token])
 _forget(ids)
def validate_binding(binding):
 if not isinstance(binding,dict) or set(binding)-{'object','property','type','sensitive','default'}:raise ValueError('Invalid temporary-object screen binding.')
 result={'object':name(binding.get('object')),'property':name(binding.get('property')),'type':binding.get('type'),'sensitive':binding.get('sensitive',False),'default':binding.get('default')}
 if SECRET_NAME.search(result['property']):result['sensitive']=True
 if result['type'] not in TYPES or type(result['sensitive']) is not bool:raise ValueError('Choose a temporary property type and sensitivity.')
 if result['sensitive'] and result['default'] is not None:raise ValueError('Sensitive temporary properties cannot have stored defaults.')
 if result['default'] is not None:validate(result['type'],result['default'])
 return result
def validate_dictionary(binding,dictionary):
 """Optional Java identity: shared scalar type; storage is still session-owned."""
 b=validate_binding(binding)
 if not dictionary:return b
 from .layout import number
 strings=dictionary['strings'];sql=strings[16].strip().upper();code=strings[2].strip()
 if sql in {'BOOLEAN','BOOL'} or code.startswith('B'):expected={'boolean'}
 elif sql in {'INT','INTEGER','BIGINT','SMALLINT','TINYINT'}:expected={'integer'}
 elif sql in {'DECIMAL','NUMERIC','NUMBER','DOUBLE','FLOAT'}:expected={'number','integer'}
 elif sql in {'VARCHAR','CHAR','TEXT','DATE','DATETIME','TIMESTAMP'}:expected={'string'}
 else:raise ValueError('No compatible temporary type is defined for this dictionary field.')
 if b['type'] not in expected:raise ValueError('Temporary value type conflicts with the dictionary field.')
 if code=='C9' or SECRET_NAME.search(strings[3].strip()):b['sensitive']=True
 if b['sensitive'] and b['default'] is not None:raise ValueError('Sensitive dictionary fields cannot have stored defaults.')
 return b

def binding_catalog():
 from . import metadata as m
 epoch=m.epoch()
 with LOCK:
  if epoch in BINDINGS:return BINDINGS[epoch]
 rows=query('SELECT * FROM temporary_control_bindings');result={r['control_id']:{'object':r['object_slot'],'property':r['property_name'],'type':r['value_type'],'sensitive':bool(r['is_sensitive']),'default':json.loads(r['default_json']) if isinstance(r['default_json'],str) else r['default_json']} for r in rows}
 with LOCK:BINDINGS.clear();BINDINGS[epoch]=result
 return result
def bind(q,control_id,binding):
 b=validate_binding(binding);digest=hashlib.sha256(control_id.encode('latin1')).digest()
 q.execute('INSERT INTO temporary_control_bindings VALUES(%s,%s,%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE object_slot=VALUES(object_slot),property_name=VALUES(property_name),value_type=VALUES(value_type),is_sensitive=VALUES(is_sensitive),default_json=VALUES(default_json)',[digest,control_id,b['object'],b['property'],b['type'],b['sensitive'],json.dumps(b['default']) if b['default'] is not None else None])

def coerce_screen(kind,value):
 if isinstance(value,str) and kind in {'integer','number','boolean','object','array','null'}:
  try:value=json.loads(value)
  except ValueError:raise ValueError('Enter a valid '+kind+' temporary value.')
 validate(kind,value);return value

def evaluate_fields(frame,owner,submitted,references,hidden_screens,panel_access,record_values=None):
 fields=[(sid,f) for sid,s in frame['screens'].items() for f in s['fields'] if f.get('temporaryBinding') and not f['ignored']]
 if not fields:return {},{},{}
 slots={f['temporaryBinding']['object'] for _,f in fields};references=references or {}
 if not isinstance(references,dict) or set(references)-slots:raise ValueError('Unknown temporary-object slot for this screen.')
 refs={};result={};states={}
 # A derived read-only preview is an ephemeral screen value, not a session
 # object mutation. It must not create SQL rows or participate in call patches.
 derived=[(sid,f) for sid,f in fields if f['temporaryBinding']['object']=='fieldSchemaPreview' and f['temporaryBinding']['property']=='sqlType' and str(frame.get('id','')).startswith('AZ1002')]
 fields=[(sid,f) for sid,f in fields if (sid,f) not in derived]
 slots={f['temporaryBinding']['object'] for _,f in fields}
 from .menu_permissions import state
 features=state(owner)[0]
 for sid,f in derived:
  from .schema_defaults import preview_type
  result[f['key']]=preview_type(record_values or {})
  states[f['id']]={'visible':sid not in hidden_screens and (not f['visibility']['feature'] or features.get(f['visibility']['feature'],False)),'enabled':False,'lookupEnabled':False}
 for slot in sorted(slots):
  obj=read(owner,references[slot],internal=True) if references.get(slot) else create(owner,slot)
  patch={}
  for sid,f in fields:
   b=f['temporaryBinding']
   if b['object']!=slot:continue
   visible=sid not in hidden_screens and (not f['visibility']['feature'] or features.get(f['visibility']['feature'],False))
   editable=visible and f['enabled'] and (sid==frame.get('header') or any(p['screen']==sid and panel_access[p['id']]['edit'] for p in frame['panels']))
   states[f['id']]={'visible':visible,'enabled':editable,'lookupEnabled':False}
   current=obj['properties'].get(b['property'])
   if current and current['type']!=b['type']:raise ValueError('The temporary property type differs from its screen binding.')
   if current and current['sensitive'] and not b['sensitive']:raise ValueError('This property requires a sensitive screen binding.')
   default=b['default'] if b['default'] is not None else {'string':'','integer':0,'number':0,'boolean':False,'object':{},'array':[],'null':None}[b['type']]
   value=current['data'] if current and current['available'] else default
   if f['key'] in (submitted or {}) and editable:value=coerce_screen(b['type'],submitted[f['key']])
   if (not current or value!=current['data'] or b['sensitive']!=current['sensitive']) and (not b['sensitive'] or f['key'] in (submitted or {}) or current and not current['sensitive']):
    patch[b['property']]={'type':b['type'],'data':value,'sensitive':b['sensitive']}
   if not b['sensitive']:result[f['key']]=value
  if patch:write(owner,obj['id'],patch,obj['version'])
  refs[slot]=obj['id']
 return result,states,refs
