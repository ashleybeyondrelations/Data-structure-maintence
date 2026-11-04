"""Named save adapters ported from Java; stored Java is never evaluated."""
import re,logging
from threading import RLock
from . import metadata as m,defaults

class ValidationError(ValueError):
 def __init__(self,message,fields=None):super().__init__(message);self.fields=fields or {}

PRESERVE={
 'AA9006':['body'], 'MF4010':['certNotes'], 'MF4070':['certNotes'],
 'M24020':['certNotes'], 'M24016':['certNotes'],
 'M54003':['routingNotes','routingComments','certComments'],
 'M54004':['certComments','routingNotes','routingComments']}
ADDRESS={'AR2010':'citystateandzip','AR2011':'cityStateAndZip','AR2012':'cityStateAndZip','AP3010':'citystatezip'}
CACHE={};LOCK=RLock()

def adapter(routine,arguments,table):
 routine=' '.join(routine.upper().split());arguments=arguments.strip()
 if arguments!=table:return None
 if routine=='SCREEN_CODE BEFORE_SAVE' and table in PRESERVE:return 'preserve-notes-and-validate' if table=='M54003' else 'preserve-notes'
 if routine=='SCREEN_CODE ON_SAVE' and table in ADDRESS:return 'compose-address'
 return None

def definition(frame):
 epoch=m.epoch();key=(frame['id'],epoch)
 with LOCK:
  if key in CACHE:return CACHE[key]
 hooks=[];backend=[];seen=set()
 for sid,screen in frame['screens'].items():
  rows=m.records('AZ1033',keys=[sid])
  if not rows:continue
  s=rows[0]['strings']
  for phase,slot,arg in [('before',79,27),('after',80,28)]:
   routine=s[slot].strip() if len(s)>slot else ''
   if not routine:continue
   arguments=s[arg].strip()
   from .backend_calls import registered,hook_expression
   table=screen['table'];identity=(phase,routine,arguments,table)
   if identity in seen:continue
   seen.add(identity)
   hook={'screen':sid,'table':table,'phase':phase,'routine':routine,'arguments':arguments}
   if routine.startswith('call(') or arguments.startswith('call(') or registered(routine,epoch):
    backend.append({**hook,'expression':hook_expression({'classId':routine,'parameters':arguments})});continue
   hooks.append({**hook,'adapter':adapter(routine,arguments,table)})
 result={'hooks':hooks,'unsupported':[h for h in hooks if not h['adapter']],'backend':backend}
 with LOCK:
  if len(CACHE)>128:CACHE.clear()
  CACHE[key]=result
 return result

def missing_warnings(frame,tables):
 """Missing implementations are diagnostics, not business validation failures."""
 declared=definition(frame);missing=list(declared['unsupported'])
 from .backend_calls import resolve
 from .expressions import parse
 for hook in declared.get('backend',[]):
  if hook['table'] not in tables:continue
  node=parse(hook['expression'])
  if node[0]!='backend-call' or not node[1] or node[1][0][0]!='literal' or not isinstance(node[1][0][1],str):continue
  if resolve(node[1][0][1]) is None:missing.append(hook)
 return [{**{k:h[k] for k in ['screen','table','phase','routine','arguments']},'code':'missing-save-hook','message':'Skipped missing save hook '+h['routine']+'('+h['arguments']+') on '+h['screen']+'.'} for h in missing if h['table'] in tables]

def note_warnings(warnings,table,key):
 for warning in warnings:logging.getLogger(__name__).warning('Saved %s %s: %s',table,key,warning['message'])

def phone_us(value):
 digits=re.sub('[^0-9]','',str(value))
 if len(digits)<10:return value
 return digits[:3]+'-'+digits[3:6]+'-'+digits[6:10]+(' '+digits[10:] if len(digits)>10 else '')

def managed(plan):
 return {code for code,f in plan['fields'].items() if (f['dictionary']['strings'][2].strip(),f['name'].casefold()) in [('LA','revisedby'),('JA','reviseddate'),('TA','revisedtime')]}

class SaveContext:
 def __init__(self,frame,user,plans):
  self.frame=frame;self.user=user;self.clock=defaults.context(user);self.plans=plans;self.hooks=[h for h in definition(frame)['hooks'] if h['adapter']];self.warnings=missing_warnings(frame,plans);self.events=[{**w,'status':'skipped'} for w in self.warnings];self.traceKeys={}
  if any(p.get('changeReviewRequired') for p in plans.values()):raise ValueError('This table requires a change-review confirmation adapter before saving.')
 def before(self,plan,key,record,values,q):
  from . import beans
  old={c:beans.value(record,f) if record else '' for c,f in plan['fields'].items()};data={**old,**values}
  for h in self.hooks:
   if h['table']==plan['table'] and h['phase']=='before':self.invoke(h,plan,old,data,q)
  for code,f in plan['fields'].items():
   if f['dictionary']['strings'][2].strip()=='P3':data[code]=phone_us(data.get(code,''))
  # Revision roles are explicit dictionary types/names. TA is labelled DONT USE
  # by AZ1028; retain it rather than inventing a legacy time-number convention.
  system=set();now=self.clock['now']
  for code in managed(plan):
   f=plan['fields'][code];dtype=f['dictionary']['strings'][2].strip()
   if dtype=='LA':data[code]=self.user['username'][:f['maxLength'] or 64];system.add(code)
   elif dtype=='JA':data[code]=now.date().isoformat();system.add(code)
   elif dtype=='TA':data[code]=old[code]
  outgoing={c:v for c,v in data.items() if c in values or v!=old.get(c)}
  self.events.append({'table':plan['table'],'phase':'before'})
  return outgoing,system
 def invoke(self,hook,plan,old,data,q):
  from . import beans
  byname={f['name'].casefold():c for c,f in plan['fields'].items()}
  def code(name):
   if name.casefold() not in byname:raise ValueError('Save adapter needs dictionary field '+plan['table']+'.'+name)
   return byname[name.casefold()]
  def get(name):return data.get(code(name),'')
  if hook['adapter'] in ['preserve-notes','preserve-notes-and-validate']:
   for name in PRESERVE[plan['table']]:data[code(name)]=old.get(code(name),'')
   if hook['adapter']=='preserve-notes-and-validate':
    technique=get('techniqueTypeId')
    if technique and not str(get('productionLineId')).strip():
     target,row=beans.find_reference('MF4070',[technique],q);record=beans.read(target,row['key_text'],q)
     force=next((f for f in target['fields'].values() if f['name']=='isForceManualProductionLine'),None)
     if force and beans.value(record,force) in [True,1,'1']:
      f=plan['table']+code('productionLineId');raise ValidationError('This technique type requires a production line.',{f:'Choose a production line before saving.'})
  elif hook['adapter']=='compose-address':
   dest=code(ADDRESS[plan['table']])
   if not str(data.get(dest,'')).strip():data[dest]=str(get('city'))+', '+str(get('countryStateId'))+' '+str(get('postalCode'))
  else:raise ValueError('Unsupported save adapter.')
  self.events.append({'table':plan['table'],'phase':hook['phase'],'adapter':hook['adapter']})
 def after(self,plan,key,result,q):
  from . import beans
  record=beans.read(plan,key,q);old={c:beans.value(record,f) for c,f in plan['fields'].items()};data=dict(old)
  for h in self.hooks:
   if h['table']==plan['table'] and h['phase']=='after':self.invoke(h,plan,old,data,q)
  delta={c:v for c,v in data.items() if v!=old[c]}
  if delta:
   updated=beans.write(plan,key,delta,result['version'],q)
   result={**updated,'created':result['created'],'changed':result['changed'] or updated['changed'],'metadataChanged':result['metadataChanged'] or updated['metadataChanged']}
  self.events.append({'table':plan['table'],'phase':'after'})
  return result
 def trace(self,plan,key,q):
  from . import beans
  if plan['table']=='AA9088' or plan.get('traceDisabled'):return None
  trace=beans.definition('AA9088');record=beans.read(plan,key,q);names={f['name'].casefold():c for c,f in trace['fields'].items()};values={}
  def assign(name,v):
   code=names.get(name.casefold())
   if code is None:raise ValueError('Application trace metadata is missing '+name)
   f=trace['fields'][code]
   values[code]=str(v)[:f['maxLength']] if f['binding']['kind']=='strings' and f['maxLength'] else v
   return code
  assign('moduleId',plan['table'][:2]);assign('tableId',plan['table'][2:]);assign('whatHappened','Saved')
  # Execution provenance replaces the retired generated-screen class symbol;
  # it is server-authored text, not a new AZ1036 registration or launch target.
  provenance=assign('generatingClass','web:'+self.frame['id'])
  actor={assign('reportedUser',self.user['username']),assign('revisedBy',self.user['username']),provenance}
  assign('eventDate',self.clock['now'].replace(tzinfo=None).isoformat(timespec='microseconds'));assign('applicationTraceDesc',('; '.join(w['message'] for w in getattr(self,'warnings',[]) if w['table']==plan['table'])+' Saved '+plan['table']+' '+key).strip())
  assign('revisedDate',self.clock['now'].date().isoformat())
  for i in range(5):assign('key'+str(i+1),beans.value(record,plan['fields'][plan['keys'][i]]) if i<len(plan['keys']) else '')
  assign('isHidden',False)
  for name in ['savedPartUnitPrice','savedPartPoMinimum']:assign(name,'0')
  if plan['table']=='MF4040':
   byname={f['name']:f for f in plan['fields'].values()}
   for dest,src in [('savedPartUnitPrice','unitPrice'),('savedPartPoMinimum','poMinimum')]:
    if src in byname:assign(dest,beans.value(record,byname[src]) or '0')
  result=beans.write(trace,'',values,None,q,system_fields=actor)
  self.events.append({'table':plan['table'],'phase':'trace','key':result['key']})
  return result['key']
