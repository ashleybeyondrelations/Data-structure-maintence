"""Record commands from AZ1339/AZ1063. No record-navigation controls."""
from . import metadata as m,menu_permissions
from .auth import allowed
NAVIGATION={'FIRST_RECORD','PREVIOUS_RECORD','NEXT_RECORD','LAST_RECORD','RECORD_NAVIGATION_ROUTINES:'}
OPERATIONS={'SAVE_RECORD':'save','ADD_RECORD':'new','ABORT_EDIT':'cancel','DELETE_RECORD':'delete','LOOKUP':'lookup','BROWSER':'lookup','EXIT':'close','QUIT_PROGRAM':'close'}
LABELS={'save':'Save','new':'New','cancel':'Abandon changes','delete':'Delete','lookup':'Open record…','close':'Close'}

def definition(screen,user,native=None,rows=None,standards=None,features=None,security_group='',targets=None):
 rows=m.records('AZ1339',prefix=screen) if rows is None else rows
 standards={r['key_text'].strip():r for r in m.records('AZ1063')} if standards is None else standards
 features=menu_permissions.state(user)[0] if features is None else features
 result=[];seen=set();targets={r['ownerRecord']:r['target'] for r in targets or []}
 rows=sorted(rows,key=lambda r:(r['strings'][11].strip()!='TOOLBN',r['key_text']))
 for row in rows:
  s,n=row['strings'],row['numbers']
  if s[11].strip() not in ('TOOLBN','MENU_I','ACTION') or float(n[11] or 0) or float(n[44] or 0):continue
  standard=standards.get(s[13].strip());routine=s[14].strip() or (standard['strings'][13].strip() if standard else '')
  if routine in NAVIGATION or not routine and not s[20].strip() and not s[21].strip().startswith('call('):continue
  operation=OPERATIONS.get(routine,'custom');target=targets.get(row['key_text']);identity=operation if operation!='custom' and s[11].strip()!='ACTION' else row['key_text']
  login_action=False
  if routine=='LOGIN' and s[20].strip()=='USER_SEC LOGIN':
   from .login_actions import definition as login_definition,FRAME,LEGACY_FRAME,TEMP_FRAME
   from .frame_variants import select
   if screen in {FRAME,LEGACY_FRAME,TEMP_FRAME,select(FRAME,'mobile')}:
    login_action=login_definition(frame=screen)['submit']['id']==row['key_text']
    if login_action:operation='login'
  if operation=='custom' and target and not s[21].strip() and target['id'][:6]==screen[:6]:operation='open'
  from .backend_calls import hook_expression,registered
  call_expression=s[21].strip() if s[21].strip().startswith('call(') else routine if routine.startswith('call(') else None
  if not call_expression and s[20].strip() and registered(s[20].strip()):call_expression=hook_expression({'classId':s[20].strip(),'parameters':s[21].strip()})
  if call_expression and operation=='custom':operation='backend'
  if identity in seen:continue
  seen.add(identity);reason=None
  if not allowed(user['group'],security_group):reason='Your group cannot use this frame.'
  elif float(n[10] or 0):reason='Disabled by the frame button metadata.'
  elif s[26].strip() and not features.get(s[26].strip(),False):reason='This button feature is not enabled.'
  elif s[20].strip() and operation!='open' and not login_action and not call_expression:reason='This button also runs Java business logic that needs an action adapter.'
  elif operation=='custom':reason='This extra button routine needs an action adapter.'
  elif operation=='delete' and not native:reason='This container needs a configured delete lifecycle adapter.'
  elif operation=='delete' and not native.get('allowDelete'):reason='Deletion is not enabled for this metadata table.'
  elif operation=='new' and native and not native.get('allowCreate'):reason='Creation is not enabled for this metadata table.'
  label=(s[2].strip() or s[1].strip() or LABELS.get(operation,routine)).replace('&','')
  if operation=='save' and s[11].strip()!='ACTION':label='Save'
  result.append({'id':row['key_text'],'routine':routine,'operation':operation,'label':label,'reason':reason,'source':'AZ1339','standardControl':s[13].strip(),'feature':s[26].strip() or None,'extraRoutine':s[20].strip() or None,'callExpression':call_expression,'target':target,**({'position':{'x':float(n[0] or 0),'y':float(n[1] or 0),'width':float(n[2] or 100),'height':float(n[3] or 28)}} if s[11].strip()=='ACTION' else {})})
 if not result:
  for operation in ['new','save','cancel','delete','close']:
   if operation=='delete' and not(native and native.get('allowDelete')):continue
   if operation=='new' and native and not native.get('allowCreate'):continue
   result.append({'id':screen+':'+operation,'routine':next(k for k,v in OPERATIONS.items() if v==operation),'operation':operation,'label':LABELS[operation],'reason':None if allowed(user['group'],security_group) else 'Your group cannot use this frame.','source':'AZ1001 native capabilities' if native else 'preview utilities'})
 for operation in ['cancel','close']:
  if not any(a['operation']==operation for a in result):result.append({'id':screen+':'+operation,'routine':'ABORT_EDIT' if operation=='cancel' else 'EXIT','operation':operation,'label':LABELS[operation],'reason':None,'source':'frame session'})
 return result

def authorize(frame,user,action_id):
 if not allowed(user['group'],frame.get('securityGroup','')):raise PermissionError('Your group cannot use this frame.')
 action=next((a for a in definition(frame['id'],user,frame.get('native'),security_group=frame.get('securityGroup',''),targets=frame.get('directScreenActions',[])) if a['id']==action_id),None)
 if not action:raise PermissionError('This frame command is not available.')
 if action['reason']:raise ValueError(action['reason'])
 return action

def require_operation(frame,user,operation,action_id=None):
 actions=definition(frame['id'],user,frame.get('native'),security_group=frame.get('securityGroup',''),targets=frame.get('directScreenActions',[]))
 selected=next((a for a in actions if a['id']==action_id),None) if action_id else next((a for a in actions if a['operation']==operation),None)
 if not selected or selected['operation']!=operation:raise PermissionError('This frame does not permit that record command.')
 if not allowed(user['group'],frame.get('securityGroup','')):raise PermissionError('Your group cannot use this frame.')
 if selected['reason']:raise ValueError(selected['reason'])
 return selected
