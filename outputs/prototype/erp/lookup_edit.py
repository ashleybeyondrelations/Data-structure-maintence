"""Resolve lookup Edit to the table's authorized MASTER frame, as lookupAll does."""
import re
from . import metadata as m,native,navigation as nav,frames,frame_commands
from .auth import allowed
TABLE=re.compile(r'[A-Z][A-Z0-9][0-9]{4}')

def declared_editor(user,table,browser=None):
 """A lookup's explicit ordinary Edit tool may select its own record editor."""
 if not browser:return None
 if not isinstance(browser,str) or not browser.startswith(table) or len(browser)>12:raise ValueError('Invalid lookup browser.')
 headers=m.records('AZ1018',keys=[browser])
 if not headers:return None
 if not allowed(user['group'],headers[0]['strings'][22].strip()) or float(headers[0]['numbers'][146] or 0):raise PermissionError('Your group cannot use this lookup browser.')
 from . import toolbar
 actions=toolbar.frame_actions(browser,user,header=headers[0])
 action=toolbar.default_action(actions)
 if action and action.get('source')=='AZ1312 / AZ1036' and action.get('kind')=='frame' and not action.get('create'):
  if action.get('reason'):raise PermissionError(action['reason'])
  target=action.get('containerKey')
  if target and target[:6]==table:return target
 return None


def target(user,table,screen=None,browser=None):
 if not isinstance(table,str) or not TABLE.fullmatch(table):raise ValueError('Invalid lookup table.')
 nav.require_table(user,table);native.require_access(table,user)
 spec=native.table_definition(table)
 try:
  screen=screen or declared_editor(user,table,browser) or (spec.get('editor') if spec else None) or table+'MASTER'
  nav.require_screen(user,screen)
  rows=m.records('AZ1039',keys=[screen])
  if not rows:raise ValueError('No record editor is defined for this lookup.')
  if float(rows[0]['numbers'][92] or 0) or not allowed(user['group'],rows[0]['strings'][39].strip()):raise PermissionError('Your group cannot edit records from this lookup.')
  frame=frames.definition(screen)
  if frame['table']!=table:raise ValueError('The lookup editor must edit the lookup table.')
  for member in frame['screens']:nav.require_screen(user,member)
  problem=frames.launch_problem(frame)
  if problem:raise ValueError(problem)
  native.require_access(table,user,'write')
  frame_commands.require_operation(frame,user,'save')
  return {'containerKey':screen,'reason':None}
 except (PermissionError,ValueError,KeyError) as error:return {'containerKey':None,'reason':str(error)}

def launch(user,body):
 table=body.get('table');browser=body.get('browser') or str(table)+'MASTER';key=body.get('key')
 if not isinstance(browser,str) or not browser.startswith(str(table)) or len(browser)>12:raise ValueError('Invalid lookup browser.')
 action=target(user,table,browser=browser)
 if action['reason']:raise PermissionError(action['reason'])
 if not isinstance(key,str) or not key or len(key)>4096:raise ValueError('Select a record to edit.')
 if native.table_definition(table):record=native.get(table,key,user)
 else:record=m.records(table,keys=[key])
 if not record:raise ValueError('The selected record no longer exists.')
 return {'action':{**action,'kind':'frame','create':False,'isolated':True},'key':key}


def create_target(user,table,screen=None,browser=None):
 action=target(user,table,screen,browser)
 if action['reason']:return action
 from . import dictionary_schema as ds
 row=ds.data()['tableRows'].get(table)
 if not row or not row.get('allow_create') or row.get('role')=='platform':return {'containerKey':None,'reason':'Creation is not enabled for this lookup table.'}
 try:native.require_access({'role':row['role'],'access':{'write':row['write_policy']}},user,'write')
 except PermissionError as error:return {'containerKey':None,'reason':str(error)}
 return action

def create(user,table,scope=None,screen=None,allocate_child=False,browser=None):
 """Open a blank editor; trusted preceding keys stay fixed until Save/Cancel."""
 from . import call_context
 action=create_target(user,table,screen,browser)
 if action['reason']:raise PermissionError(action['reason'])
 frame=frames.definition(action['containerKey']);scope=dict(scope or {})
 fields={f['key'] for sm in frame['screens'].values() for f in sm['fields'] if not f['ignored'] and not f['sensitive']}
 if set(scope)-fields:raise ValueError('The child editor does not expose all parent fields.')
 from . import child_keys
 allocation=child_keys.prepare(table,scope) if allocate_child else None
 pending=dict(scope)
 if allocation:pending[table+allocation['code']]=allocation['suggested']
 token,state=call_context.acquire(frame,user,{'key':''})
 state.update(createScope=scope,seededCreate=True,patch=pending,childKey=allocation)
 return {'action':{**record_creation_descriptor(action), 'callContext':token},'key':''}

def record_creation_descriptor(action):
 from .toolbar import new_record_action
 return new_record_action({**action,'isolated':True},action['containerKey'])
