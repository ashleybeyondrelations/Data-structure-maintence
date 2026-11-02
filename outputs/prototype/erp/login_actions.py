"""Public HR7020 login adapter: SQL-named input objects, fixed registered handler.

These are transient authentication inputs, never arbitrary rows to write or
client-authored authority. No user data, defaults, lookups or Java code are
published before authentication.
"""
import json,hashlib
from . import metadata as m,dictionary_schema as dictionary,auth
from .layout import field,number

FRAME='HR7020LOGTMP';LEGACY_FRAME='HR7020LOGINS';TEMP_FRAME='HR7020LOGTMP';CLASS='USER_SEC LOGIN';MODULE='USER_SEC';METHOD='LOGIN'
FIELDS={
 'HR7020C000':('username','text',64,True),
 'AZ1030A002':('password','password',1024,True),
 'HR7020A118':('site','text',6,False),
 'HR7020A037':('location','text',6,False),
 'AZ1030N001':('remember','checkbox',1,False),
 'HR7020A003':('group','display',1,False),
}

def definition(mode='desktop',frame=None):
 from .frame_variants import select
 from .menu_permissions import state
 allowed={FRAME,LEGACY_FRAME,TEMP_FRAME,select(FRAME,'mobile')}
 selected=select(FRAME,mode) if frame is None else frame
 if selected not in allowed:raise PermissionError('This is not a registered login container.')
 frames=m.records('AZ1039',keys=[selected])
 if not frames:raise ValueError('The registered login container is missing.')
 header=frames[0];panel=selected[:6]+header['strings'][15].strip()
 from .temporary_objects import binding_catalog
 raw=m.records('AZ1333',prefix=panel.ljust(12));bindings=binding_catalog();slots=sorted({bindings[r['key_text']]['object'] for r in raw if r['key_text'] in bindings})
 schemas={t:dictionary.definition(t) for t in (['HR7020'] if slots else ['HR7020','AZ1030'])}
 object_names=[schemas[t]['sqlName'] for t in schemas]
 columns={c['field']:c['name'] for s in schemas.values() for c in s['columns']}
 features=state({'settingsId':'MASTER'})[0];fields=[]
 for r in raw:
  s=r['strings'];fid=''.join(v.strip() for v in s[2:5])
  binding=bindings.get(r['key_text'])
  if binding:
   if binding['object']!='login' or (binding['property'],binding['type'],binding['sensitive']) not in {('password','string',True),('rememberMe','boolean',False)}:raise ValueError('The login contains an unsupported temporary-property binding.')
   role,kind,maximum,required=FIELDS['AZ1030A002' if binding['property']=='password' else 'AZ1030N001']
  else:
   if fid not in FIELDS or fid[:6] not in schemas:raise ValueError('The login screen contains an unregistered public field.')
   role,kind,maximum,required=FIELDS[fid]
  feature=s[64].strip()
  placement=field(r);hidden=placement['data']['hidden'] or bool(number(r,44)) or bool(feature and not features.get(feature,False)) or role=='group'
  fields.append({'id':r['key_text'],'field':fid,'role':role,'kind':kind,'label':s[8].strip() or s[1].strip(),'object':binding['object'] if binding else schemas[fid[:6]]['sqlName'],'column':binding['property'] if binding else columns[fid],'temporaryBinding':{k:v for k,v in binding.items() if k!='default'} if binding else None,'placement':placement,'width':max(1,min(60,number(r,3) or 20)),'maxLength':maximum,'required':required,'readOnly':role in {'site','group'} or not bool(number(r,52)),'hidden':hidden,'feature':feature or None})
 if not {'username','password','site','location'}<={f['role'] for f in fields}:raise ValueError('The login panel requires its four main controls.')
 actions=[r for r in m.records('AZ1339',prefix=selected.ljust(12)) if r['strings'][14].strip()=='LOGIN' and not number(r,11) and not number(r,44)]
 if len(actions)!=1:raise ValueError('The login container requires one visible LOGIN button.')
 action=actions[0];s=action['strings'];classes={r['key_text'].strip():r for r in m.records('AZ1036',keys=[CLASS])};registered=classes.get(CLASS)
 if s[20].strip()!=CLASS or not registered or [v.strip() for v in registered['strings'][15:17]]!=[MODULE,METHOD]:raise ValueError('The login button has no supported registered class/method.')
 if number(action,10):raise ValueError('The login button is disabled.')
 try:arguments=json.loads(s[21].strip())
 except (ValueError,TypeError):raise ValueError('The login button requires SQL-named object arguments.')
 if arguments!=({'objects':object_names,'temporary':slots} if slots else {'objects':object_names}):raise ValueError('The login object arguments do not match the current SQL dictionary.')
 return {'frame':selected,'panel':panel,'title':header['strings'][1].strip(),'fields':fields,'objects':object_names,'temporaryObjects':slots,'submit':{'id':action['key_text'],'label':s[2].strip().replace('&','') or 'Log in','classId':CLASS,'classModule':MODULE,'classMethod':METHOD,'arguments':arguments,'position':{'x':number(action,0),'y':number(action,1),'width':number(action,2),'height':number(action,3)}},'metadataVersion':m.epoch()}

def user_sec_login(person,object_id,owner,spec):
 """Receiver signature: an hrPerson input object and a temporary-object ID."""
 from . import temporary_objects as temp
 obj=temp.read(owner,object_id,internal=True);props=obj['properties'];password=props.get('password')
 if not password or not password['available'] or not isinstance(password['data'],str) or not password['data']:raise ValueError('Enter the password again; temporary credentials are unavailable.')
 roles={f['role']:person.get(f['column'],'') for f in spec['fields'] if not f['temporaryBinding'] and f['role'] in {'username','site','location','group'}}
 return auth.login(roles['username'],password['data'],context={k:roles.get(k,'') for k in ['site','location','group']},remember=props.get('rememberMe',{}).get('data',False))

def execute(payload,session_user=None):
 from . import temporary_objects as temp
 if not isinstance(payload,dict):raise ValueError('Login requires an object.')
 legacy='objects' not in payload
 if legacy:
  if set(payload)-{'username','password'}:raise ValueError('Unexpected login arguments.')
  spec=definition();objects={name:{} for name in spec['objects']};temporary={slot:{'properties':{}} for slot in spec['temporaryObjects']}
  for f in spec['fields']:
   if f['role'] not in {'username','password'}:continue
   value=payload.get(f['role'],'')
   if f['temporaryBinding']:temporary[f['object']]['properties'][f['column']]={'type':f['temporaryBinding']['type'],'data':value,'sensitive':f['temporaryBinding']['sensitive']}
   else:objects[f['object']][f['column']]=value
 else:
  if set(payload)-{'frame','action','objects','temporaryObjects'} or not {'frame','action','objects'}<=set(payload):raise ValueError('Unexpected login arguments.')
  spec=definition(frame=payload['frame']);objects=payload['objects'];temporary=payload.get('temporaryObjects',{})
  if payload['action']!=spec['submit']['id']:raise PermissionError('This action is not the registered login button.')
 if not isinstance(objects,dict) or set(objects)!=set(spec['objects']):raise ValueError('Only the registered SQL-named login objects are accepted.')
 native_fields=[f for f in spec['fields'] if not f['temporaryBinding']];values={}
 for object_name,record in objects.items():
  allowed={f['column']:f for f in native_fields if f['object']==object_name}
  if not isinstance(record,dict) or set(record)-set(allowed):raise ValueError('Unexpected login object fields.')
  for column,value in record.items():
   f=allowed[column]
   if f['kind']=='checkbox':
    if type(value) is not bool:raise ValueError('Remember-login must be a boolean.')
    if value and f['hidden']:raise ValueError('Remember-login is not enabled for this login screen.')
   elif not isinstance(value,str) or len(value)>f['maxLength']:raise ValueError('Invalid '+f['label']+'.')
   values[f['role']]=value
 if not values.get('username'):raise ValueError('Enter the user ID and password.')
 if not isinstance(temporary,dict) or set(temporary)!=set(spec['temporaryObjects']):raise ValueError('Unexpected temporary-object slots.')
 request_owner=None;owner=None;oid=None;token=None
 try:
  if spec['temporaryObjects']:
   supplied=temporary['login']
   if isinstance(supplied,str):
    if not session_user:raise PermissionError('An authenticated session is required to pass an existing temporary-object ID.')
    owner=session_user;oid=supplied;obj=temp.read(owner,oid,internal=True);supplied_props=obj['properties']
    prepared={p:{k:v[k] for k in ['type','data','sensitive']} for p,v in supplied_props.items()}
   elif isinstance(supplied,dict) and set(supplied)=={'properties'}:
    prepared=temp.properties(supplied['properties'])
   else:raise ValueError('Pass a temporary-object ID or typed temporary properties.')
   expected={f['column']:f for f in spec['fields'] if f['temporaryBinding']}
   if set(prepared)-set(expected):raise ValueError('Unexpected temporary login properties.')
   clean={}
   for prop,value in prepared.items():
    f=expected[prop];b=f['temporaryBinding']
    if value['type']!=b['type']:raise ValueError('The temporary login property has the wrong type.')
    if f['role']=='password' and (not isinstance(value['data'],str) or not value['data'] or len(value['data'])>1024):raise ValueError('Enter a valid password.')
    if f['role']=='remember' and value['data'] and f['hidden']:raise ValueError('Remember-login is not enabled for this login screen.')
    clean[prop]={'type':b['type'],'data':value['data'],'sensitive':b['sensitive']}
   if 'password' not in clean:raise ValueError('Enter the password.')
   if not oid:request_owner=temp.request_context();owner=request_owner;oid=temp.create(owner,'login',clean)['id']
  else:
   if not values.get('password'):raise ValueError('Enter the user ID and password.')
   request_owner=temp.request_context();owner=request_owner
   oid=temp.create(owner,'login',{'password':{'type':'string','data':values['password'],'sensitive':True},'rememberMe':{'type':'boolean','data':values.get('remember',False)}})['id']
  person=objects[next(f['object'] for f in native_fields if f['role']=='username')]
  token,user=user_sec_login(person,oid,owner,spec)
  new_owner={**user,'_token_hash':hashlib.sha256(token.encode()).digest()}
  temp.clear_sensitive(owner,oid);temp.attach_session(owner,oid,new_owner)
  if session_user:auth.logout(session_user)
  return token,user,{'login':oid}
 except BaseException:
  if token:auth.logout({'_token_hash':hashlib.sha256(token.encode()).digest()})
  if oid:
   try:
    if request_owner:temp.delete(owner,oid)
    else:temp.clear_sensitive(owner,oid)
   except PermissionError:temp.purge()
  raise

def renderer_definition(spec):
 """Public projection for the shared renderer. Never run record/default evaluators."""
 from .layout import number
 import copy
 panel=spec['panel'];raw=m.records('AZ1039',keys=[spec['frame']])[0];public=[]
 for f in spec['fields']:
  if f['hidden'] or f['placement']['data']['hidden']:continue
  kind='boolean' if f['kind']=='checkbox' else 'text'
  key='@'+f['object']+':'+f['column'] if f['temporaryBinding'] else f['field']
  placement=copy.deepcopy(f['placement']);placement['description']['hidden']=True
  public.append({'id':f['id'],'key':key,'table':'HR7020','label':f['label'],'name':f['column'],'type':'BOOLEAN' if kind=='boolean' else 'VARCHAR','resolved':True,'ignored':False,'enabled':not f['readOnly'],'readOnly':f['readOnly'],'required':f['required'],'maxLength':f['maxLength'],'displayLength':f['width'],'sensitive':f['kind']=='password','temporaryBinding':f['temporaryBinding'],'placement':placement,'mobileMode':bool(number(raw,38)),'ui':{'kind':kind,'rows':1,'columns':f['width']},'lookup':None,'role':f['role']})
 # Only geometry is admitted from the normal compiled content. No hooks, Java
 # expressions, defaults, choices, related reads, browsers or SQL schema escape.
 from .layout import screen as compile_layout
 safe_layout=compile_layout(m.records('AZ1633',prefix=panel),public)
 screen={'id':panel,'title':spec['title'],'table':'HR7020','fields':public,'rows':[{'fields':public}],'columns':1,'layout':safe_layout,'embeddedBrowsers':[]}
 raw=m.records('AZ1039',keys=[spec['frame']])[0]
 return {'id':spec['frame'],'title':spec['title'],'table':'HR7020','context':'prelogin','header':panel,'panels':[],'screens':{panel:screen},'isMobile':bool(number(raw,38)),'desktopLayout':{'preferredWidth':number(raw,22),'preferredHeight':number(raw,23)},'metadataVersion':spec['metadataVersion'],'cacheToken':hashlib.sha256(json.dumps(spec,sort_keys=True).encode()).hexdigest(),'commands':[{'id':spec['submit']['id'],'label':spec['submit']['label'],'operation':'login','routine':CLASS,'reason':None,'position':spec['submit']['position']}],'capabilities':{'recordRead':False,'recordWrite':False,'lookups':False,'routines':False,'studio':False,'login':True}}
