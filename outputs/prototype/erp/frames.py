"""JFRM containers and request-scoped record contexts; definitions contain no user state."""
import hashlib,json,re,copy
from decimal import Decimal,InvalidOperation
from threading import RLock
CACHE={};COMPILED={};LOCK=RLock()
from . import metadata as m
from . import native,controls,defaults
from .layout import number
from .keys import legacy_lookup_key
from .screen_links import content_target,implementation_target,from_id,container_actions
from .expressions import evaluate,default_value,truth,Unsupported

def cached(screen):
 from . import definition_cache as dc
 return dc.contains('screen',('container',screen))

def definition(screen):
 from . import definition_cache as dc
 value,_=dc.get('screen',('container',screen),lambda:_compiled(screen))
 return dc.rebase(value)

def _compiled(screen):
 # Look up the compiled container before reading/assembling its children.
 version=m.epoch();cachekey=(screen,version)
 result=_definition(screen)
 if result['metadataVersion']!=version or m.epoch()!=version:
  raise native.Conflict('Metadata changed while compiling this screen. Retry opening it.')
 with LOCK:
  if len(COMPILED)>128:COMPILED.clear()
  COMPILED[cachekey]=result
 return result

def _definition(screen):
 from .migration_policy import archived_note_log_tables
 archived=archived_note_log_tables()
 if screen[:6] in archived:raise ValueError('These legacy notes/logs have been archived. Use the current inline notes or application trace.')
 rows=m.records('AZ1039',keys=[screen])
 if not rows:raise KeyError('No container is defined for this screen. Define a container in the metadata before launching it.')
 frame=rows[0]
 # Java containers and BDK content frames have separate identities and lookups.
 panels=[];warnings=[];version=m.epoch()
 st=frame['strings'];header=screen[:6]+st[15].strip() if st[15].strip() else None
 title=st[1].strip();implementation=implementation_target(screen,st[6])
 for row in m.records('AZ1439',prefix=screen):
  if number(row,44):continue
  s=row['strings'];target=''.join(v.strip() for v in s[11:14]);part=row['key_text'][12:].strip()
  if target[:6] in archived:
   warnings.append({'code':'archived-note-log-tab','screen':target,'detail':'Legacy notes/logs are preserved in the offline archive.'});continue
  panels.append({'id':row['key_text'],'kind':'java_tab','skipParentRead':bool(number(row,4)),'order':number(row,0),'fontSize':number(row,7) or 13,'tabId':int(part) if part.isdigit() else None,'label':s[2].strip() or s[1].strip(),'screen':target,'contentTarget':content_target(target),'feature':s[20].strip()})
 panels.sort(key=lambda p:(p['order'],p['id']))
 members={}
 for target in dict.fromkeys(([header] if header else [])+[p['screen'] for p in panels]):
  try:members[target]=m.definition(target)[0]
  except KeyError:warnings.append({'code':'missing-screen','screen':target})
 panels=[p for p in panels if p['screen'] in members]
 if header not in members:header=None
 if not members:raise KeyError('Container has no available BDK content frames')
 result={'id':screen,'kind':'java_container','containerTarget':from_id(screen),'directScreenActions':container_actions(screen),'implementationTarget':implementation,'title':title,'table':screen[:6],'header':header,'headerContent':content_target(header) if header else None,'panels':panels,'screens':members,'warnings':warnings,'metadataVersion':version,**({'native':native.capabilities(native.definition(screen[:6]))} if native.table_definition(screen[:6]) else {})}
 from .frame_variants import alternate,is_mobile
 result['isMobile']=is_mobile(frame);result['alternateFrameId']=alternate(frame)
 if result['isMobile'] and result['alternateFrameId'] and result['alternateFrameId'][:6]==screen[:6]:result['securitySourceFrameId']=result['alternateFrameId']
 if result['isMobile']:
  result['screens']=copy.deepcopy(result['screens'])
  for screen_model in result['screens'].values():
   for f in screen_model['fields']:f['mobileMode']=True
   for browser in screen_model.get('embeddedBrowsers',[]):browser['geometry']['width']=min(browser['geometry']['width'],max(160,float(frame['numbers'][22])-browser['geometry']['x']-16))
 result['securityGroup']=st[39].strip()
 result['enforceSecurity']=bool(number(frame,28))
 numbers=frame.get('numbers') or []
 result['desktopLayout']={'preferredWidth':number(frame,22),'preferredHeight':number(frame,23),'tabControl':{'x':number(frame,40),'y':number(frame,41),'width':number(frame,42),'height':number(frame,43)},'provenance':'AZ1039'}
 result['commandPolicy']={'confirmSave':len(numbers)>13 and bool(float(numbers[13] or 0)),'closeOnSave':len(numbers)>3 and bool(float(numbers[3] or 0))}
 result['cacheToken']=hashlib.sha256(json.dumps(result,sort_keys=True).encode()).hexdigest()
 with LOCK:
  if len(CACHE)>128:CACHE.clear()
  return CACHE.setdefault(result['cacheToken'],result)

def field_value(record,binding):
 if not binding:return ''
 if binding['kind']=='native':return record['native'].get(binding['column'])
 if binding['kind']=='key':return record['key_text'][binding['start']:binding['start']+binding['length']].strip() if binding['length'] else record['key_text'].strip()
 arr=record[binding['kind']] or [];v=arr[binding['index']] if binding['index']<len(arr) else ''
 return v.strip() if isinstance(v,str) else v

def related_description(field,beans,user,definitions=None):
 """Read this field's related description; another field's loaded bean is not its key."""
 definitions=definitions if definitions is not None else {}
 source=field['table'];code=field['key'][6:];target=field['lookup']['table']
 if source not in definitions:definitions[source]=m.records('AZ1002',prefix=source)
 dictionary=next((d for d in definitions[source] if d['key_text']==source+code),None)
 if not dictionary:return ''
 parts=[v.strip() for v in dictionary['strings'][20:24] if v.strip()]+[code]
 values=[beans.get(source,{}).get(p) for p in parts]
 if any(v in [None,''] for v in values):return ''
 if target not in definitions:definitions[target]=m.records('AZ1002',prefix=target)
 keys=sorted((d for d in definitions[target] if re.fullmatch(target+r'C[0-9]{3}',d['key_text'])),key=lambda d:d['key_text'])
 if len(keys)!=len(values):return ''
 spec=native.definition(target)
 try:
  if spec:
   native.require_access(spec,user);columns=native.key_columns(spec)
   if len(columns)!=len(values):return ''
   key=native.record_key(spec,{c['name']:native.coerce(v,c) for c,v in zip(columns,values)})
   row=native.get(target,key,user)
   return str(row['native'][native.by_code(spec)[spec['descriptionField']]['name']] or '') if row else ''
  key=legacy_lookup_key(keys,values)
 except ValueError:return ''
 rows=m.records(target,keys=[key])
 return str(rows[0]['strings'][1] or '').strip() if rows and len(rows[0]['strings'])>1 else ''

def run(frame,user,key='',submitted=None,event='open',selected=None,touched=None,previous_keys=None,_depth=0,_selected_records=None,_default_context=None,_temporary_objects=None):
 if event not in ['open','new','change','repaint','saved']:raise ValueError('Invalid frame event')
 from .call_context import ACTIVE
 execution=ACTIVE.get()
 accepted_submissions=set()
 clock=_default_context or (execution.clock if execution else defaults.context(user))
 from .security import tabs as tab_policy
 panel_access=tab_policy(frame,user)
 viewable_screens={frame.get('header')}|{p['screen'] for p in frame['panels'] if panel_access[p['id']]['view']}
 hidden_screens=set(frame['screens'])-viewable_screens
 fields=[f for sid,screen in frame['screens'].items() if sid not in hidden_screens for f in screen['fields'] if not f.get('temporaryBinding')]
 editable_controls={f['id'] for sid,sm in frame['screens'].items() if sid==frame.get('header') or any(p['screen']==sid and panel_access[p['id']]['view'] and panel_access[p['id']]['edit'] for p in frame['panels']) for f in sm['fields']}
 variants={}
 for f in fields:variants.setdefault(f['key'],[]).append(f)
 readable={f['key']:f for f in fields if not f['sensitive'] and not f['ignored']}
 allowed={k:f for k,f in readable.items() if f.get('ui',{}).get('kind') not in ['static','action','unsupported']}
 if len(key)>1024 or not isinstance(previous_keys or {},dict) or not isinstance(submitted or {},dict) or not isinstance(touched or [],list):raise ValueError('Invalid frame state')
 submitted=submitted or {};touched=set(touched or []);changed_keys=set();beans={};record_keys={};warnings=list(frame['warnings']);loaded=set();definitions={};record_versions={}
 def warn(code,field,detail):
  item={'code':code,'field':field,'detail':detail}
  if item not in warnings:warnings.append(item)
 def callback_candidate(f,table):
  if not f['enabled'] or f.get('readOnly') or f.get('keyPolicy',{}).get('autoIncrement') or f.get('ui',{}).get('dataType') in ['LA','JA','TA'] or (f['key'][6:7]=='C' and record_keys.get(table)):return False
  return f['id'] in editable_controls
 def callback_editable(f,table):return not execution or any(callback_candidate(ff,table) for ff in variants.get(f['key'],[]) if not ff['ignored'] and not ff['sensitive'])
 def load(table,rkey):
  if (table,rkey) in loaded:return
  loaded.add((table,rkey));defs=definitions.setdefault(table,m.records('AZ1002',prefix=table));src=m.source(table);rows=[]
  if src and rkey:rows=m.query('SELECT key_hash,key_text,strings,numbers,native_values FROM '+m.record_sql(src['id'])+' WHERE source_id=%s AND key_text=%s LIMIT 1',(src['id'],rkey))
  spec=native.definition(table)
  if spec:native.require_access(spec,user)
  record=native.get(table,rkey,user) if spec and rkey else m.unpack(rows[0],source_id=src['id']) if rows else None;bean=native.initial_values(spec) if spec and not rkey else {}
  if spec and record:record_versions[table]=record['version']
  elif record:
   from .beans import version as record_version
   record_versions[table]=record_version(record)
  for d in defs:
   code=d['key_text'][6:]
   if m.sensitive({'name':d['strings'][3],'label':d['strings'][1]}):continue
   if not re.fullmatch('(?:[ANC][0-9]{3}|MD[0-9]{2})',code):continue
   binding={'kind':'native','column':native.by_code(spec)[code]['name']} if spec and code in native.by_code(spec) else m.slot(d['key_text'],d)
   bean[code]=field_value(record,binding) if record else bean.get(code,'')
   if record and d['strings'][16].strip()=='BOOLEAN':bean[code]=truth(bean[code])
  if execution and execution.state.get('seededCreate'):
   from .record_creation import validate_scope
   validate_scope(execution.state,submitted)
   bean.update({fk[6:]:v for fk,v in execution.state.get('createScope',{}).items() if fk[:6]==table})
  baseline=copy.deepcopy(bean);beans[table]=bean;record_keys[table]=record['key_text'] if record else None
  # Submitted state is restricted to declared, nonsensitive frame fields.
  for fk,f in allowed.items():
   if f['table']==table and fk in submitted and callback_editable(f,table) and (table==frame['table'] or (previous_keys or {}).get(table)==record_keys[table]) and (submitted[fk] is None or isinstance(submitted[fk],(str,bool,int,float))):
    if submitted[fk]!=bean.get(fk[6:]):changed_keys.add(fk)
    bean[fk[6:]]=controls.validate(f,submitted[fk]) if f.get('ui') and submitted[fk]!=bean.get(fk[6:]) else submitted[fk];accepted_submissions.add(fk)
  if execution:
   from .backend_calls import SkipCall
   for fk in list(accepted_submissions):
    if fk[:6]!=table:continue
    permitted=False
    for candidate in variants.get(fk,[]):
     if not callback_candidate(candidate,table):continue
     rule=candidate['visibility']
     try:permitted=permitted or (not rule['feature'] and (not rule['expression'] or truth(evaluate(rule['expression'],beans,user))))
     except (Unsupported,SkipCall):pass
    if not permitted:bean[fk[6:]]=baseline.get(fk[6:],'');accepted_submissions.discard(fk)
 load(frame['table'],key)
 for table,rkey in (_selected_records or {}).items():load(table,rkey)
 if any('Global.settings.' in f['default'].get('expression','') for f in fields):
  settings_key=str(user.get('settingsId') or 'MASTER')
  if 'MF4000' not in beans:load('MF4000',settings_key)
  clock['settingsLoaded']=bool(record_keys.get('MF4000') and str(record_keys['MF4000']).strip()==settings_key)
 missing=bool(key and not record_keys.get(frame['table']))
 # Only metadata-defined links may load another bean. Multi-part key layout comes from AZ1002.
 links=[]
 for f in fields:
  rr=f['relatedRead']
  if rr['field'] and f['table']!=rr['sourceTable']:links.append((rr['sourceTable'],rr['field'],f['table'],f['id']))
  if f['lookup']:links.append((f['table'],f['key'][6:],f['lookup']['table'],f['id']))
 for _ in range(len(links)+1):
  progress=False
  for source,code,target,fid in links:
   if source not in beans or source==target:continue
   defs=definitions[source];d=next((d for d in defs if d['key_text']==source+code),None)
   if not d:continue
   parts=[v.strip() for v in d['strings'][20:24] if v.strip()]+[code]
   vals=[beans[source].get(p) for p in parts]
   if any(v in [None,''] for v in vals):continue
   # Verify component widths using the target key dictionary; never guess concatenation.
   target_defs=definitions.setdefault(target,m.records('AZ1002',prefix=target));components=sorted((d for d in target_defs if re.fullmatch(target+r'C[0-9]{3}',d['key_text'])),key=lambda d:d['key_text'])
   if len(components)!=len(vals):warn('unresolved-relation',fid,'Key component count does not match');continue
   try:
    target_native=native.definition(target)
    if target_native:
     key_columns=native.key_columns(target_native)
     if len(key_columns)!=len(vals):raise ValueError('Native key component count does not match')
     rkey=native.record_key(target_native,{c['name']:native.coerce(v,c) for c,v in zip(key_columns,vals)})
    else:rkey=legacy_lookup_key(components,vals)
   except ValueError as e:warn('unresolved-relation',fid,str(e));continue
   if rkey:
    if (target,rkey) not in loaded:
     if target in record_keys and record_keys[target] not in [None,rkey]:warn('ambiguous-relation',fid,'More than one record for the same bean requires an alias');continue
     load(target,rkey);progress=True
  if not progress:break
 for f in fields:
  if f['table'] not in beans:
   # Retain explicitly edited panel fields without fabricating a related record.
   beans.setdefault(f['table'],{})
   if not (previous_keys or {}).get(f['table']) and f['key'] in submitted and f['key'] in allowed:beans[f['table']][f['key'][6:]]=controls.validate(f,submitted[f['key']]) if f.get('ui') else submitted[f['key']]
 from .call_context import ACTIVE
 from .backend_calls import SkipCall
 execution=ACTIVE.get()
 if execution:execution.bind(beans,record_keys,record_versions,accepted_submissions)
 # Default assignment updates beans, so references in later controls see the assigned value.
 defaults_changed=False
 state={};descriptions={};active={frame['header']}
 panel=next((p for p in frame['panels'] if p['id']==selected),None)
 if panel and (panel['feature'] or not panel_access[panel['id']]['view']):panel=None
 if not panel:panel=next((p for p in frame['panels'] if not p['feature'] and panel_access[p['id']]['view']),None)
 if panel:active.add(panel['screen'])
 if execution:execution.enter(event,panel,panel_access)
 for sid,screen in frame['screens'].items():
  for f in screen['fields']:
   if f.get('temporaryBinding'):continue
   if sid in hidden_screens:
    state[f['id']]={'visible':False,'enabled':False,'lookupEnabled':False};continue
   visible=not f['ignored'];rule=f['visibility']
   if rule['feature']:visible=False;warn('unsupported-feature',f['id'],'Feature evaluation needs a Java adapter')
   if rule['expression']:
    try:visible=visible and truth(evaluate(rule['expression'],beans,user))
    except SkipCall:visible=False;warn('unsupported-condition',f['id'],'Backend calls belong in defaults or event/action hooks.')
    except Unsupported as e:visible=False;warn('unsupported-condition',f['id'],str(e))
   enabled=f['enabled'] and not f['sensitive'] and not f['ignored']
   if sid!=frame.get('header'):
    rights=panel_access[panel['id']]['edit'] if panel and panel['screen']==sid else any(p['screen']==sid and panel_access[p['id']]['view'] and panel_access[p['id']]['edit'] for p in frame['panels'])
    if not rights:enabled=False
   if f.get('ui',{}).get('dataType') in ['LA','JA','TA']:enabled=False
   if f['table']!=frame['table'] and not record_keys.get(f['table']):enabled=False
   if execution and f['key'] in execution.state.get('createScope',{}):enabled=False
   generated_key=bool(f.get('keyPolicy',{}).get('autoIncrement'))
   if generated_key or f['key'][6:7]=='C' and key:enabled=False
   if f.get('nativeColumn') and (f.get('readOnly') or generated_key or f['key'][6:7]=='C' and key):enabled=False
   state[f['id']]={'visible':visible,'enabled':enabled,'lookupEnabled':enabled and not f['disableLookup']}
   if generated_key and not record_keys.get(f['table']):state[f['id']]['valueHint']='Assigned on save'
   plan=f['default'];control=f['control'];value=beans.get(f['table'],{}).get(f['key'][6:])
   explicit_default=bool(plan.get('expression') or plan.get('legacy'))
   permitted_default=explicit_default or bool(plan.get('dictionary') and not record_keys.get(f['table']))
   force_default=bool(plan['force'] and explicit_default)
   if permitted_default and not (execution and execution.suppress_defaults) and not generated_key and visible and sid in active and not f['sensitive'] and control in ['INPUTE','INPUTN','INPUTD','INPUTX','CHECKB','LISTBN','INPUTB','JTEXTA','RADIOB'] and any(plan.get(k) for k in ['expression','legacy','dictionary']) and (force_default or defaults.empty(f,value)):
    try:
     if execution:execution.current_field=('default',f['id'])
     val=defaults.value(f,beans,user,clock)
     if val!=value:
      if execution and any(re.search(r'\bcall\s*\(',str(v)) for v in plan.values()):execution.default_assignment(f,val)
      defaults_changed=True;clock['applied'].add(f['id'])
     beans.setdefault(f['table'],{})[f['key'][6:]]=val
     state[f['id']]['default']={'source':defaults.source(plan),'status':'applied','force':force_default}
    except SkipCall:pass
    except Unsupported as e:
     warn('unsupported-default',f['id'],str(e));state[f['id']]['default']={'source':defaults.source(plan),'status':'unsupported','force':force_default}
    finally:
     if execution:execution.current_field=None
   if f['lookup'] and f.get('nativeColumn'):
    descriptions[f['id']]=native.reference_description(f['table'],f['key'][6:],beans.get(f['table'],{}),user)
   elif f['lookup']:
    descriptions[f['id']]=related_description(f,beans,user,definitions)
 for f in fields:
  if f['table']!=frame['table'] and not record_keys.get(f['table']) and not f['sensitive'] and not f['ignored']:warn('unresolved-related-record',f['id'],'No verified key loads this field’s record')
 for p in frame['panels']:
  if p['feature']:warn('unsupported-panel-feature',p['id'],'Panel hidden until feature evaluation is available')
 result={}
 for fk,f in readable.items():
  value=beans.get(f['table'],{}).get(fk[6:],'')
  result[fk]=truth(value) if f['control'] in ['CHECKB','RADIOB'] or f.get('type')=='BOOLEAN' else value
 for f in fields:
  ui=f.get('ui') or {}
  if ui.get('kind') in ['date','datetime']:
   state[f['id']]['display']=controls.date_display(result.get(f['key']),ui)
   if state[f['id']]['display']['encoding']=='raw':warn('unrecognized-date',f['id'],state[f['id']]['display']['reason'])
  if ui.get('kind') in ['static','action','unsupported']:state[f['id']]['enabled']=False;state[f['id']]['lookupEnabled']=False
 groups={}
 for f in allowed.values():
  group=f.get('ui',{}).get('radioGroup')
  if group:groups.setdefault(group,[]).append(f)
 for group,items in groups.items():
  if event=='new' and not any(truth(result.get(f['key'])) for f in items):
   default=next((f for f in items if f['key']==f['ui'].get('radioDefault')),None)
   if default:result[default['key']]=True
  controls.validate_groups(items,result,changed_keys)
 if defaults_changed:
  signature=json.dumps(result,sort_keys=True,default=str)
  if signature in clock['seen']:warn('cyclic-defaults',frame['id'],'Default assignments repeat a prior state; review their metadata')
  elif _depth<11:
   clock['seen'].add(signature)
   return run(frame,user,key,{**(submitted or {}),**result},event,selected,list(touched),record_keys,_depth+1,_selected_records=_selected_records,_default_context=clock,_temporary_objects=_temporary_objects)
  warn('unstable-defaults',frame['id'],'Defaults did not settle after twelve passes')
 dirty=sorted(fk for fk in touched if fk in allowed)
 from .temporary_objects import evaluate_fields
 temp_values,temp_states,temp_refs=evaluate_fields(frame,user,submitted,_temporary_objects,hidden_screens,panel_access,result);result.update(temp_values);state.update(temp_states)
 return {'values':result,'controls':state,'temporaryObjects':temp_refs,'descriptions':descriptions,'recordKeys':record_keys,'recordKey':key,'missing':missing,'selectedPanel':panel['id'] if panel else None,'panelAccess':panel_access,'warnings':warnings,'dirtyFields':dirty,'metadataToken':frame['cacheToken'],'recordVersions':record_versions,'defaultsApplied':sorted(clock['applied']),'defaultTimezone':clock['timezone']}

def launch_problem(frame):
 """Browser launches need complete screen references; studio may inspect gaps."""
 from .migration_policy import TRANSIENT_OBJECTS
 if any(w.get('code')=='missing-screen' for w in frame.get('warnings',[])):
  return 'The edit screen is unavailable because its screen reference data is missing.'
 for screen in frame['screens'].values():
  table=screen['table']
  if table not in TRANSIENT_OBJECTS and not m.records('AZ1001',keys=[table]):
   return 'The edit screen is unavailable because its table reference data is missing.'
  for field in screen['fields']:
   if field.get('resolved') is False and not field.get('ignored') and field.get('control') in {'INPUTE','INPUTN','INPUTD','INPUTX','INPUTB','CHECKB','RADIOB','LISTBN'}:
    return 'The edit screen is unavailable because its field reference data is missing.'
 return None
