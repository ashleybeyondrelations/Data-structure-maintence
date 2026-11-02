"""Resolve lookup Edit to the table's authorized MASTER frame, as lookupAll does."""
import re
from . import metadata as m,native,navigation as nav,frames,frame_commands
from .auth import allowed
TABLE=re.compile(r'[A-Z][A-Z0-9][0-9]{4}')

def target(user,table):
 if not isinstance(table,str) or not TABLE.fullmatch(table):raise ValueError('Invalid lookup table.')
 nav.require_table(user,table);native.require_access(table,user)
 spec=native.table_definition(table)
 screen=(spec.get('editor') if spec else None) or table+'MASTER'
 try:
  nav.require_screen(user,screen)
  rows=m.records('AZ1039',keys=[screen])
  if not rows:raise ValueError('No record editor is defined for this lookup.')
  if float(rows[0]['numbers'][92] or 0) or not allowed(user['group'],rows[0]['strings'][39].strip()):raise PermissionError('Your group cannot edit records from this lookup.')
  frame=frames.definition(screen)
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
 action=target(user,table)
 if action['reason']:raise PermissionError(action['reason'])
 if not isinstance(key,str) or not key or len(key)>4096:raise ValueError('Select a record to edit.')
 if native.table_definition(table):record=native.get(table,key,user)
 else:record=m.records(table,keys=[key])
 if not record:raise ValueError('The selected record no longer exists.')
 return {'action':{**action,'kind':'frame','create':False,'isolated':True},'key':key}
