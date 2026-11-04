from .relational_links import toolbar_links,menu_links
"""Java frame-class Create and direct references for ordinary screen actions."""
from . import metadata as m
from .auth import allowed
from .db import query
from .screen_links import tab_number

def converted_target(tool,java_class):
 """Import adapter for old direct links; Create uses AZ1036 at runtime."""
 s=java_class['strings']
 if not s[4].strip():return None
 return {'toolbarKey':tool['key_text'].strip(),'screen':''.join(v.strip() for v in s[2:5]),'tab':tab_number(s[5]),'legacyClass':s[0].strip()}

def new_record_action(action,screen,tab=None):
 """One blank-record launcher for every table. Only Save may persist it.

 Screen and tab come from authorized SQL metadata, never client input. Do not
 derive this descriptor from an Edit action: that action may run a designer or
 another utility instead of opening the table's record editor.
 """
 return {**action,'kind':'frame','screen':screen,'containerKey':screen,'tab':tab,
         'create':True,'copyOnCreate':False,'requiresSelection':False,
         'selection':'none','recordOperation':'new','persistence':'on-save'}

def frame_actions(browser,user,targets=None,header=None,tools=None,toolbar=None,features=None,version=None,tool_tab='TOOLBAR'):
 rows=[header] if header is not None else m.records('AZ1018',keys=[browser])
 if not rows:return []
 header=rows[0]['strings'];prefix=browser[:6]+(toolbar or header[27].strip() or 'MASTER').ljust(6)
 features=features or {}
 if targets is None:targets={r['toolbar_key']:r for r in query('SELECT toolbar_key,frame_id,tab_id,container_key,legacy_program FROM '+toolbar_links()+' WHERE toolbar_key LIKE %s',(prefix+'%',))}
 result=[];version=version or m.epoch()
 for r in (tools if tools is not None else m.records('AZ1312',prefix=prefix)):
  from .toolbar_tabs import category
  if category(r)!=tool_tab:continue
  s,n=r['strings'],r['numbers'];key=r['key_text'].strip();ref=targets.get(key)
  if not allowed(user['group'],s[4].strip()) or (s[6].strip() and not features.get(s[6].strip(),False)) or float(n[19] or 0):continue
  create=bool(float(n[8] or 0));independent=bool(float(n[9] or 0));copy=False
  number=int(key[12:]) if key[12:].isdigit() else 0
  base={'id':key,'label':s[2].strip() or s[1].strip() or 'Open','create':create,'copyOnCreate':copy,'requiresSelection':not(create or independent),'selection':'none' if create or independent else 'single','defaultOnly':number==99,'shortcut':('F'+str(number)) if 1<=number<=12 else ('Alt+'+'1234567890-='[number-13]) if 13<=number<=24 else None,'position':float(n[0] or 0),'viewOnly':bool(float(n[3] or 0))}
  from .backend_calls import hook_expression,registered as resolve_backend
  call_expression=next((v.strip() for v in [s[17],s[9],s[3]] if v.strip().startswith('call(')),None)
  if not create and not call_expression and s[9].strip() and resolve_backend(s[9].strip(),version=version):call_expression=hook_expression({'classId':s[9].strip(),'parameters':s[17].strip()})
  if call_expression:
   result.append({**base,'kind':'backend-call','callExpression':call_expression,'reason':None});continue
  from .selected_browsers import action as browser_action
  selected_browser=browser_action(browser,r)
  if selected_browser:
   result.append({**base,**selected_browser});continue
  from .record_creation import action as create_action
  registered_create=create_action(browser,r,user,version=version)
  if registered_create:
   if not create and ref and ref.get('legacy_program'):
    registered_create={**registered_create,'legacyProgram':ref['legacy_program'],'behaviorNotice':'This action currently opens a preview. Its processing steps are not available yet.'}
   result.append({**base,**registered_create});continue
  from .studio_actions import action as studio_action
  registered=studio_action(browser,r,user)
  if registered:
   result.append({**base,**registered});continue
  from .browser_tools import toolbar_action
  shared=toolbar_action(browser,r,user,version=version) if not ref or s[9].strip().startswith('WEB:BROWSER:') else None
  if shared:
   result.append({**base,**shared});continue
  from .production import reference
  production_ref=reference(r)
  if production_ref:
   result.append({**base,'kind':'browser','productionReference':production_ref,'containerKey':None,'screen':None,'tab':None,'reason':None});continue
  if not ref:
   result.append({**base,'kind':'unavailable','containerKey':None,'screen':None,'tab':None,'legacyProgram':s[3].strip() or None,'reason':'This toolbar action needs an implementation adapter.'});continue
  # Arbitrary Java arguments and foreign-record key mapping need a Java adapter.
  reason='This action requires Java argument handling that is not available yet.' if s[17].strip() else 'This action requires a related-record key mapping that is not available yet.' if ref['frame_id'][:6]!=browser[:6] else None
  container=ref.get('container_key',ref['frame_id'])
  if not container:reason='The requested edit screen has not been built. Return to the browser and choose another action.'
  if base['viewOnly']:reason=reason or 'This action needs a view-only screen adapter.'
  action={**base,'kind':'frame','legacyProgram':ref.get('legacy_program'),'behaviorNotice':'This action currently opens a preview. Its processing steps are not available yet.' if ref.get('legacy_program') else None,'containerKey':container,'screen':container or ref['frame_id'],'tab':tab_number(ref['tab_id']),'reason':reason}
  if create and not reason and not ref.get('legacy_program'):
   action=new_record_action(action,container,action['tab'])
  result.append(action)
 return sorted(result,key=lambda a:(a['position'],a['id']))

def default_action(actions):
 return next((a for a in actions if a['id'].endswith('99')),None) or next((a for a in actions if a['id'].endswith('01')),None)

def resolve_launch(route,action_id,keys,user):
 """Re-resolve an authorized action and record identity; never trust client targets."""
 actions=route.get('frameActions',[])+(route.get('studioActions',[]) if user.get('studio') else [])
 action=next((a for a in actions if a['id']==action_id),None)
 if not action:raise PermissionError('This toolbar action is not available to your user.')
 if action.get('reason'):raise ValueError(action['reason'])
 if not isinstance(keys,list) or len(keys)>250 or any(not isinstance(k,str) or len(k)>4096 for k in keys):raise ValueError('Invalid record selection.')
 keys=list(dict.fromkeys(keys))
 if action.get('selection')=='multiple':
  if not keys:raise ValueError('Select at least one record for this action.')
 else:
  if action.get('requiresSelection',not action['create']) and len(keys)!=1:raise ValueError('Select exactly one record for this action.')
  if not action['create'] and len(keys)>1:raise ValueError('This action accepts one record at a time.')
 key='' if action['create'] else next(iter(keys),'')
 if key:
  from . import native
  exists=native.get(route['table'],key) if native.table_definition(route['table']) else m.records(route['table'],keys=[key])
  if not exists:raise ValueError('The selected record no longer exists. Refresh the browser.')
 result={'action':action,'key':key,'selectedKeys':keys,'origin':route['id']}
 if action.get('kind')=='browser':
  if action.get('selectedBrowser'):
   from .selected_browsers import destination
   result['routeId']=destination(key)
  else:
   from .production import destination
   result['routeId']=destination(action,key)
 return result

def primary_edit(actions):
 edits=[a for a in actions if not a['create']]
 return next((a for a in edits if a['id'].endswith('01')),None) or next((a for a in edits if a['id'].endswith('99')),None)
