"""Frame-field lookups scoped by their metadata-defined preceding key segments."""
import copy
from . import metadata as m,frames,native,navigation as nav,browser_query,embedded,lookup_edit
from . import call_context
from .backend_calls import Execution
from .db import query

def prepare(user,body):
 screen=body.get('screen')
 if not isinstance(screen,str) or not screen:raise ValueError('Choose a screen before opening a field lookup.')
 nav.require_screen(user,screen);frame=frames.definition(screen)
 if body.get('metadataToken')!=frame['cacheToken']:raise native.Conflict('Screen metadata changed. Reopen the record before using this lookup.')
 for sid in frame['screens']:nav.require_screen(user,sid)
 field=next((f for s in frame['screens'].values() for f in s['fields'] if f['id']==body.get('field')),None)
 if not field or not field.get('lookup') or field.get('sensitive') or field.get('ignored'):raise PermissionError('This field has no available lookup.')
 # Reuse the standard record binder with entry/default calls suppressed. This
 # reloads protected keys, includes trusted off-screen patches, and makes no
 # business writes or lifecycle calls merely to open a lookup.
 state={'key':str(body.get('key','')),'patch':{},'versions':{},'recordKeys':{}}
 if body.get('callContext'):
  _,saved=call_context.acquire(frame,user,body)
  with saved['lock']:state={**saved,'patch':copy.deepcopy(saved['patch']),'versions':dict(saved['versions']),'recordKeys':dict(saved['recordKeys'])}
 execution=Execution(frame,user,state,suppress_entry=True)
 with call_context.activate(execution):
  evaluated=frames.run(frame,user,str(body.get('key','')),body.get('values'),event='change',selected=body.get('selectedPanel'),previous_keys=body.get('recordKeys'),_selected_records=embedded.selections(frame,user,body),_temporary_objects=body.get('temporaryObjects'))
 if not evaluated['controls'].get(field['id'],{}).get('lookupEnabled'):raise PermissionError('This lookup is not enabled for the current record.')
 link=field['lookup'];table=link['table'];nav.require_table(user,table);native.require_access(table,user)
 schema=browser_query.Schema(user);target=schema.table(table)
 keys=target['spec']['primaryKey'] if target['spec'] else sorted(k[6:] for k in target['definitions'] if k[6]=='C')
 parts=link.get('components') or ([{'sourceKey':field['key'],'targetField':keys[0]}] if len(keys)==1 else [])
 if not parts or [p['targetField'] for p in parts]!=keys or parts[-1]['sourceKey']!=field['key']:raise ValueError('This field needs a complete parent-key mapping before its lookup can open.')
 rules=[];scope=[]
 for part in parts[:-1]:
  source=part['sourceKey'];value=execution.beans.get(source[:6],{}).get(source[6:])
  if value is None or isinstance(value,str) and not value.strip():raise ValueError('Set parent field '+source+' before opening this lookup.')
  rules.append({'field':table+part['targetField'],'op':'eq','value':value});scope.append({**part,'value':native.normal(value),'type':next((f.get('type','') for sc in frame['screens'].values() for f in sc['fields'] if f['key']==source),'')})
 route={'table':table,'browser':link['browser']};plan=browser_query.compose(route,user,{'rules':rules})
 return field,route,plan,scope

def rows(user,body):
 field,route,plan,scope=prepare(user,body)
 result=m.lookup(route['table'],str(body.get('search') or ''),max(0,int(body.get('offset') or 0)),25,route['browser'],query_plan=plan,context='lookup',user=user)
 result['parentScope']=scope;result['editAction']=lookup_edit.target(user,route['table'],browser=route['browser']);result['createAction']=lookup_edit.create_target(user,route['table'],browser=route['browser']);return result

def edit(user,body):
 field,route,plan,scope=prepare(user,body);key=body.get('selectedKey')
 if not isinstance(key,str) or not key:raise ValueError('Choose a record to edit.')
 if native.table_definition(route['table']):condition,args=native.where_key(native.definition(route['table']),key)
 else:condition,args='r.key_text=%s',[key]
 if not query('SELECT 1 FROM '+plan['from']+' WHERE ('+plan['where']+') AND ('+condition+') LIMIT 1',[*plan['args'],*args]):raise PermissionError('The selected record is outside the lookup’s parent keys.')
 return lookup_edit.launch(user,{'table':route['table'],'browser':route['browser'],'key':key})


def create(user,body):
 field,route,plan,scope=prepare(user,body)
 return lookup_edit.create(user,route['table'],{route['table']+p['targetField']:p['value'] for p in scope},browser=route['browser'])
