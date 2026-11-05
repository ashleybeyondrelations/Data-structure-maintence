"""Metadata-defined focus calls into a bounded directory of trusted Python modules."""
import copy,importlib,inspect,re,json
from dataclasses import dataclass,field as datafield
from functools import lru_cache
from pathlib import Path
from . import metadata as m,native,dictionary_schema as ds,frames,controls
ROOT=Path(__file__).resolve().parents[1]/'backend_methods'
class RecordObject(dict):
 def __init__(self,values,is_new):super().__init__(values);self.is_new=is_new

@lru_cache(maxsize=2)
def registrations(version):
 spec=ds.definition('AZ1036');cols={c['code']:c['name'] for c in spec['columns']}
 if not all(code in cols for code in ['A090','A091']):return set()
 return {r['__legacy_key'].strip() for r in m.query('SELECT __legacy_key FROM '+native.ident(spec['sqlName'])+' WHERE '+native.ident(cols['A090'])+"<>'' AND "+native.ident(cols['A091'])+"<>''")}
def registered(class_id,version=None):
 from .definition_cache import revision
 revision('AZ1036')
 return bool(class_id) and class_id in registrations(version or m.epoch())

def resolve(class_id):
 rows=m.records('AZ1036',keys=[class_id.ljust(60)])
 if not rows:return None
 s=rows[0]['strings'];path=s[90].strip() if len(s)>90 else '';method=s[91].strip() if len(s)>91 else ''
 if not re.fullmatch(r'backend_methods(?:\.[A-Za-z][A-Za-z0-9_]*)+',path) or not re.fullmatch(r'[A-Za-z][A-Za-z0-9_]*',method):return None
 module_path=path;class_name=None
 target=ROOT.joinpath(*module_path.split('.')[1:]).with_suffix('.py')
 if not target.is_file():
  module_path,class_name=path.rsplit('.',1);target=ROOT.joinpath(*module_path.split('.')[1:]).with_suffix('.py')
 if not target.is_file() or not target.resolve().is_relative_to(ROOT.resolve()):return None
 importlib.invalidate_caches()
 try:module=importlib.import_module(module_path)
 except ModuleNotFoundError as error:
  if error.name==module_path:return None
  raise
 owner=getattr(module,class_name,None) if class_name else module
 if class_name and (not inspect.isclass(owner) or owner.__module__!=module_path):return None
 fn=getattr(owner,method,None)
 return fn if callable(fn) and (inspect.isfunction(fn) or inspect.ismethod(fn)) and fn.__module__==module_path else None


class SkipCall(Exception):
 """No implementation/value: skip assignment, preserving the existing field."""
MISSING=object()
@dataclass
class CallResult:
 value:object=MISSING
 objects:dict=datafield(default_factory=dict)
 refresh:bool=False

class Execution:
 def __init__(self,frame,user,state,suppress_entry=False):
  from .defaults import context
  self.clock=context(user)
  self.frame=frame;self.user=user;self.state=state;self.beans={};self.keys={};self.versions={};self.related={};self.saved_related=[];self.changes={};self.current_field=None;self.memo={};self.called=False;self.refresh=False;self.suppress_entry=suppress_entry;self.suppress_defaults=suppress_entry;self.entered=False;self.next_panel=state.get('panel')
 def bind(self,beans,keys,versions,submitted=None):
  if self.state['key'] and not keys.get(self.frame['table']):raise native.Conflict('The record no longer exists.')
  self.beans=beans;self.keys=keys;self.versions=versions
  self.specs={ds.definition(t)['sqlName']:ds.definition(t) for t in beans if ds.definition(t)}
  for fk,value in self.state['patch'].items():
   if fk[:6]==self.frame['table'] and fk not in (submitted or {}):beans.setdefault(fk[:6],{})[fk[6:]]=value
  for table,version in versions.items():
   if self.state['recordKeys'].get(table)!=keys.get(table):self.state['versions'][table]=version
   self.state['recordKeys'][table]=keys.get(table);self.state['versions'].setdefault(table,version)
 def phase(self,name,selected=None,screens=None):
  if name=='close' and screens is None:
   panel=next((p for p in self.frame['panels'] if p['id']==selected),None)
   if panel:self.phase('before-check',screens=[panel['screen']])
  for sid,expression in lifecycle_expressions(self.frame,self.user,name,selected,screens):
   try:self.expression(expression,('lifecycle',name,sid))
   except SkipCall:pass
 def enter(self,event,panel,rights):
  if self.entered:return
  self.entered=True;new=panel['id'] if panel else None;old=self.state.get('panel');self.next_panel=new
  if self.suppress_entry or event=='saved':return
  if event in ['open','new']:self.phase('initial',screens=[self.frame.get('header')])
  if old and old!=new:
   p=next((p for p in self.frame['panels'] if p['id']==old),None)
   if p and not p.get('feature') and rights.get(old,{}).get('view'):self.phase('before-check',screens=[p['screen']])
  if panel and (event in ['open','new'] or old!=new):self.phase('initial',screens=[panel['screen']])
 def finish(self):self.state['panel']=self.next_panel
 def object(self,name):
  spec=self.specs.get(name) or next((s for s in self.specs.values() if s['table']==name),None)
  if not spec:raise ValueError('The passed SQL object is not loaded: '+name)
  values={c['name']:self.beans.get(spec['table'],{}).get(c['code'],'') for c in spec['columns'] if not c.get('sensitive') and not m.sensitive({'name':c['name'],'label':c.get('label','')})}
  obj=RecordObject(values,not bool(self.keys.get(spec['table'])));obj.table=spec['table'];obj.sql_name=spec['sqlName'];return obj
 def property(self,name,prop):
  obj=self.object(name)
  if prop not in obj:raise ValueError('Unknown SQL object property: '+name+'.'+prop)
  return obj[prop]
 def invoke(self,class_id,args):
  if not isinstance(class_id,str):raise ValueError('call requires a class record ID.')
  fn=resolve(class_id)
  if not fn:raise SkipCall()
  if len(args)>16:raise ValueError('Use at most sixteen call arguments.')
  marker=(self.current_field,class_id,json.dumps([{'record':a.table} if isinstance(a,RecordObject) else a for a in args],sort_keys=True,default=str))
  if marker in self.memo:
   if self.memo[marker] is MISSING:raise SkipCall()
   return self.memo[marker]
  objects={}
  args=[objects.setdefault(arg.sql_name,arg) if isinstance(arg,RecordObject) else arg for arg in args];before=copy.deepcopy(objects)
  if inspect.iscoroutinefunction(fn):raise ValueError('Backend calls must use synchronous methods.')
  result=fn(*args);self.called=True
  if isinstance(result,CallResult):
   self.refresh|=result.refresh
   for name,value in result.objects.items():
    if name not in objects:raise ValueError('A returned object must be one of the loaded passed objects: '+name)
    objects[name].update(value)
   value=result.value
  elif isinstance(result,dict) and len(objects)==1:
   next(iter(objects.values())).update(result);value=MISSING
  else:value=MISSING if result is None else result
  # Validate every modification before staging any of them.
  pending=[]
  for name,obj in objects.items():
   spec=self.specs[name];columns={c['name']:c for c in spec['columns']}
   for prop,v in obj.items():
    if prop not in columns:raise ValueError('Unknown returned property: '+name+'.'+prop)
    if prop not in before[name]:raise PermissionError('Backend cannot set an unavailable property: '+name+'.'+prop)
    if v==before[name][prop]:continue
    pending.append(self.validate_change(spec,columns[prop],v))
  self.stage(pending)
  self.memo[marker]=value
  if value is MISSING:raise SkipCall()
  return value
 def validate_change(self,spec,c,value):
  table=spec['table'];fk=table+c['code'];prop=c['name']
  if c['code']=='A000' or c.get('readOnly') or c.get('sensitive') or m.sensitive({'name':prop,'label':c.get('label','')}) or 'auto_increment' in c.get('extra','') or (c['code'].startswith('C') and self.keys.get(table)):raise PermissionError('Backend cannot change a protected property: '+fk)
  if spec['role']=='platform':raise PermissionError('Backend cannot write platform storage.')
  from . import navigation as nav
  nav.require_table(self.user,table)
  ns=native.definition(table)
  if ns:
   native.require_access(ns,self.user,'write');value=native.coerce(value,c)
  else:
   from . import beans as writer
   plan=writer.definition(table)
   if plan['source']['metadata_file'] and not self.user.get('studio'):raise PermissionError('Metadata writes require Studio access.')
   normalized=writer.normalize(plan['fields'][c['code']],value)
   native.coerce(normalized,c)
  if table!=self.frame['table'] and not self.keys.get(table):raise ValueError('A related write requires an existing verified record.')
  return table,fk,value
 def stage(self,pending):
  for table,fk,value in pending:
   self.beans.setdefault(table,{})[fk[6:]]=value;self.changes[fk]=value
   if table==self.frame['table']:self.state['patch'][fk]=value
   else:self.related.setdefault(table,{})[fk[6:]]=value
 def default_assignment(self,field,value):
  spec=next(s for s in self.specs.values() if s['table']==field['table']);column=next(c for c in spec['columns'] if c['code']==field['key'][6:])
  self.stage([self.validate_change(spec,column,value)])
 def expression(self,text,marker=None):
  from .expressions import evaluate
  self.current_field=marker
  try:return evaluate(text,self.beans,self.user,self.clock)
  finally:self.current_field=None
 def flush_related(self):
  if not self.related:return
  from . import beans as writer,lifecycle
  from .db import connect
  from .row_writer import save_columns
  plans={t:writer.definition(t) for t in self.related if not native.definition(t)};lctx=lifecycle.SaveContext(self.frame,self.user,plans);results={}
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
    if m.epoch()!=self.frame['metadataVersion']:raise native.Conflict('Metadata changed before the related write.')
    for table in sorted(self.related):
     ns=native.definition(table)
     if ns:results[table]=save_columns(table,self.keys[table],self.related[table],self.state['versions'].get(table),ns['token'],self.user,_transaction=(db,q))
     else:results[table]=writer.write(plans[table],self.keys[table],self.related[table],self.state['versions'].get(table),q,context=lctx)
    if any(r.get('metadataChanged') for r in results.values()):q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
    db.commit()
   except BaseException:db.rollback();raise
  for table in self.related:
   ns=native.definition(table)
   record=native.get(table,self.keys[table],self.user) if ns else m.records(table,keys=[self.keys[table]])[0]
   version=record['version'] if ns else writer.version(record);self.versions[table]=version;self.state['versions'][table]=version
  self.saved_related.extend(self.related);self.related={}

def hook_expression(hook):
 text=hook.get('parameters','').strip();cid=hook.get('classId','').strip()
 if text.startswith('call('):return text
 if cid.startswith('call('):return cid
 return 'call('+json.dumps(cid)+(','+text if text else '')+')' if cid else ''

def lifecycle_expressions(frame,user,phase,selected=None,screens=None):
 from .security import tabs
 rights=tabs(frame,user)
 if screens is None:
  screens=[frame.get('header')]
  panel=next((p for p in frame['panels'] if p['id']==selected and not p.get('feature') and rights[p['id']]['view']),None)
  if panel:screens.append(panel['screen'])
 allowed={frame.get('header')}|{p['screen'] for p in frame['panels'] if not p.get('feature') and rights[p['id']]['view']}
 for sid in dict.fromkeys(screens):
  if sid not in allowed or sid not in frame['screens']:continue
  hook=frame['screens'][sid].get('callHooks',{}).get(phase,{})
  if hook and (hook.get('parameters','').startswith('call(') or hook.get('classId','').startswith('call(') or registered(hook.get('classId',''),frame.get('metadataVersion'))):
   expression=hook_expression(hook)
   if expression:yield sid,expression

def needs_context(frame):
 for sm in frame['screens'].values():
  for hook in sm.get('callHooks',{}).values():
   if hook and (hook.get('parameters','').startswith('call(') or hook.get('classId','').startswith('call(') or registered(hook.get('classId',''),frame.get('metadataVersion'))):return True
  for f in sm['fields']:
   if any(re.search(r'\bcall\s*\(',str(v)) for v in f.get('default',{}).values()):return True
   for hook in [f.get('beforeCall'),f.get('afterCall')]:
    if hook and (hook.get('parameters','').startswith('call(') or hook.get('classId','').startswith('call(') or registered(hook.get('classId',''),frame.get('metadataVersion'))):return True
 for row in m.records('AZ1339',prefix=frame['id']):
  s=row['strings']
  if s[14].strip().startswith('call(') or s[21].strip().startswith('call(') or registered(s[20].strip(),frame.get('metadataVersion')):return True
 return False

def evaluate_frame(frame,user,body,selected_records=None):
 from . import call_context
 if not body.get('callContext') and not needs_context(frame):
  data=frames.run(frame,user,str(body.get('key','')),body.get('values'),body.get('event','open'),body.get('selectedPanel'),body.get('touched'),body.get('recordKeys'),_selected_records=selected_records,_temporary_objects=body.get('temporaryObjects'));data.update(callContext=None,backendDirty=False);return data
 token,state=call_context.acquire(frame,user,body,fresh=body.get('event') in ['open','new'])
 with state['lock']:
  execution=Execution(frame,user,state);snapshot=copy.deepcopy(state['patch'])
  try:
   with call_context.activate(execution):
    data=frames.run(frame,user,str(body.get('key','')),body.get('values'),body.get('event','open'),body.get('selectedPanel'),body.get('touched'),body.get('recordKeys'),_selected_records=selected_records,_temporary_objects=body.get('temporaryObjects'))
   execution.flush_related();execution.finish()
  except BaseException:
   state['patch']=snapshot
   if not body.get('callContext') or body.get('event') in ['open','new']:call_context.discard(user,token)
   raise
  data.update(callContext=token,backendDirty=bool(state['patch']),relatedSaved=execution.saved_related);return data

def focus(frame,user,body,selected_records=None):
 from . import call_context
 fid=body.get('field');field=next((f for sm in frame['screens'].values() for f in sm['fields'] if f['id']==fid),None)
 if not field:raise ValueError('Unknown focus field.')
 event=body.get('event','focus-lost')
 if event not in ['focus-gained','focus-lost']:raise ValueError('Unknown focus event.')
 expression=hook_expression(field.get('beforeCall' if event=='focus-gained' else 'afterCall') or {})
 if not expression:return {'called':False,'changes':{}}
 from .expressions import parse
 node=parse(expression)
 if node[0]!='backend-call' or not node[1] or node[1][0][0]!='literal' or not isinstance(node[1][0][1],str):raise ValueError('A focus hook must use call with a literal class ID.')
 if not resolve(node[1][0][1]):return {'called':False,'changes':{}}
 return run_call(frame,user,body,expression,selected_records,fid)

def run_call(frame,user,body,expression=None,selected_records=None,field_id=None,phase=None):
 from . import call_context
 call_input=body.get('callInput')
 if call_input is None:call_input={}
 if not isinstance(call_input,dict):raise ValueError('Backend action input must be an object.')
 token,state=call_context.acquire(frame,user,body)
 with state['lock']:
  snapshot=copy.deepcopy(state['patch']);execution=Execution(frame,user,state,suppress_entry=bool(phase))
  execution.input=call_input
  try:
   with call_context.activate(execution):
    evaluated=frames.run(frame,user,str(body.get('key','')),body.get('values'),event='change',selected=body.get('selectedPanel'),previous_keys=body.get('recordKeys'),_selected_records=selected_records,_temporary_objects=body.get('temporaryObjects'))
    if field_id:
     control=evaluated['controls'].get(field_id,{})
     if not control.get('visible') or not control.get('enabled'):raise PermissionError('This field cannot invoke its focus method.')
    if phase:execution.phase(phase,evaluated['selectedPanel']);value=MISSING
    else:
     try:value=execution.expression(expression,field_id or 'action')
     except SkipCall:value=MISSING
   execution.flush_related();execution.finish()
  except BaseException:
   state['patch']=snapshot
   if not body.get('callContext') or body.get('event') in ['open','new']:call_context.discard(user,token)
   raise
  visible={f['key'] for sm in frame['screens'].values() for f in sm['fields'] if not f['sensitive'] and not f['ignored'] and evaluated['controls'].get(f['id'],{}).get('visible')}
  return {'called':execution.called,'changes':{k:v for k,v in execution.changes.items() if k in visible},'callContext':token,'backendDirty':bool(state['patch']),'recordVersions':execution.versions,'refresh':execution.refresh,'relatedSaved':execution.saved_related,'metadataChanged':m.epoch()!=frame['metadataVersion'],**({'value':value} if value is not MISSING else {})}

def _save_current(frame,user,body,selected_records=None):
 from . import call_context,beans as writer
 if not body.get('callContext'):return writer.save_frame(frame,user,body,selected_records)
 token,state=call_context.acquire(frame,user,body)
 with state['lock']:
  if state['patch'] and state['key'] and state['versions'].get(frame['table'])!=(body.get('recordVersions') or {}).get(frame['table']):raise native.Conflict('The record changed since its backend call. Reopen it.')
  from .record_creation import validate_scope
  validate_scope(state,body.get('values'))
  result=writer.save_frame(frame,user,body,selected_records,_backend_changes={**state['patch'],**state.get('createScope',{})},_child_key=state.get('childKey'))
  call_context.discard(user,token);return result

def save_frame(frame,user,body,selected_records=None):
 from . import call_context,frame_commands
 frame_commands.require_operation(frame,user,'delete' if body.get('operation')=='delete' else 'save',body.get('command'))
 if body.get('metadataToken')!=frame['cacheToken']:raise native.Conflict('Screen metadata changed. Reopen before saving.')
 if body.get('operation','save')!='save':return _save_current(frame,user,body,selected_records)
 if not isinstance(body.get('values'),dict) or not isinstance(body.get('recordVersions') or {},dict):raise ValueError('Invalid record values or versions.')
 body={**body,'values':dict(body['values']),'recordVersions':dict(body.get('recordVersions') or {})}
 if list(lifecycle_expressions(frame,user,'before-write',body.get('selectedPanel'))):
  if body.get('key'):
   from . import beans as writer
   ns=native.definition(frame['table']);record=native.get(frame['table'],body['key'],user) if ns else next(iter(m.records(frame['table'],keys=[body['key']])),None)
   actual=record.get('version') if ns and record else writer.version(record) if record else None
   if not actual or actual!=body['recordVersions'].get(frame['table']):raise native.Conflict('This record changed before the before-save call. Reopen it.')
  before=run_call(frame,user,body,selected_records=selected_records,phase='before-write');body['callContext']=before['callContext']
  body['values'].update({k:v for k,v in before['changes'].items() if k[:6]==frame['table']})
  for table in before['relatedSaved']:body['recordVersions'][table]=before['recordVersions'][table]
 result=_save_current(frame,user,body,selected_records)
 if list(lifecycle_expressions(frame,user,'after-write',body.get('selectedPanel'))):
  token=None
  try:
   fresh=frames.definition(frame['id']);opened=frames.run(fresh,user,result['key'],event='open',selected=body.get('selectedPanel'),_selected_records=selected_records,_temporary_objects=body.get('temporaryObjects'))
   after_body={'key':result['key'],'values':opened['values'],'recordKeys':opened['recordKeys'],'recordVersions':opened['recordVersions'],'selectedPanel':opened['selectedPanel'],'temporaryObjects':body.get('temporaryObjects')}
   token,_=call_context.acquire(fresh,user,after_body);after_body['callContext']=token
   after=run_call(fresh,user,after_body,selected_records=selected_records,phase='after-write')
   if after['backendDirty'] and after.get('metadataChanged'):
    # Only the server can rebase its own post-save patch after its own related metadata write.
    current=frames.definition(frame['id']);call_context.STATES[token]['metadata']=current['cacheToken']
   if token and not after['backendDirty']:call_context.discard(user,token);after['callContext']=None
   result['afterCall']=after
   result['metadataChanged']=result.get('metadataChanged',False) or after.get('metadataChanged',False)
  except Exception as error:
   # The primary Save already committed. Report the post-save failure honestly.
   if token:call_context.discard(user,token)
   result['postSaveErrors']=[str(error)]
 return result


def toolbar_call(route,launch,user,call_input=None):
 if call_input is None:call_input={}
 if not isinstance(call_input,dict):raise ValueError('Backend action input must be an object.')
 from . import call_context
 table=route['table'];key=launch['key']
 frame={'id':'toolbar:'+route['browser'],'table':table,'screens':{},'header':None,'panels':[],'warnings':[],'cacheToken':str(m.epoch())+route['browser'],'metadataVersion':m.epoch()}
 token,state=call_context.acquire(frame,user,{'key':key})
 execution=Execution(frame,user,state);execution.input=call_input
 try:
  with call_context.activate(execution):
   frames.run(frame,user,key,event='open')
   try:value=execution.expression(launch['action']['callExpression'],'toolbar')
   except SkipCall:value=MISSING
  # A browser action has no unsaved editor: its explicit invocation persists the selected row.
  if state['patch']:
   if not key:raise ValueError('Select an existing record before applying this action.')
   execution.related[table]={fk[6:]:v for fk,v in state['patch'].items()}
  execution.flush_related();return {'called':execution.called,'saved':bool(execution.changes),'metadataChanged':m.epoch()!=frame['metadataVersion'],**({'value':value} if value is not MISSING else {})}
 finally:call_context.discard(user,token)
