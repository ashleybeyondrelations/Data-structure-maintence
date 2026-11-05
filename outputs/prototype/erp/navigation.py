from .relational_links import toolbar_links,menu_links
"""Legacy menu graph and runtime routes, interpreted from imported metadata."""
import re,threading
from .auth import allowed
from . import metadata as m
from .toolbar import frame_actions,default_action
from . import menu_permissions,menu_generator,native,production
LOCK=threading.RLock();CACHE={}
def _graph(user):
 version=m.epoch();features,workflow_token=menu_permissions.state(user);cachekey=(version,user['group'],user['studio'],workflow_token)
 definitions=m.records('AZ1033');screens={r['key_text']:{'id':r['key_text'],'title':r['strings'][1].strip()} for r in definitions}
 browsers={r['key_text']:r for r in m.records('AZ1018')}
 direct_targets={r['toolbar_key']:r for r in m.query('SELECT toolbar_key,frame_id,tab_id,container_key,legacy_program FROM '+toolbar_links())}
 tools_by_toolbar={}
 for tool in m.records('AZ1312'):tools_by_toolbar.setdefault(tool['key_text'][:12],[]).append(tool)
 from .migration_policy import archived_note_log_tables
 archived={t:'These legacy notes/logs have been archived. Use the current inline notes or application trace.' for t in archived_note_log_tables()}
 browser_routes={}
 def browser_route(browser,parameters=None):
  table=browser[:6];header=browsers[browser];toolbar=(parameters or {}).get('toolbar') or header['strings'][27].strip() or 'MASTER';prefix=table+toolbar.ljust(6)
  route_key=(browser,toolbar,(parameters or {}).get('editor'),('queryIndex' in (parameters or {}),str((parameters or {}).get('queryIndex'))))
  if route_key in browser_routes:return browser_routes[route_key]
  actions=frame_actions(browser,user,direct_targets,header=header,tools=tools_by_toolbar.get(prefix,[]),toolbar=toolbar,features=features,version=version);edit=default_action(actions)
  studio_actions=frame_actions(browser,user,direct_targets,header=header,tools=tools_by_toolbar.get(prefix,[]),toolbar=toolbar,features=features,version=version,tool_tab='STUDIO') if user.get('studio') else []
  if (parameters or {}).get('editor')=='screen-container':
   require_studio(user)
   actions=[a for a in actions if a.get('studioOperation') in {'screen-edit','screen-new','screen-panel'}]
   edit=next((a for a in actions if a.get('studioOperation')=='screen-edit'),None)
  try:native_spec=native.definition(table)
  except native.Conflict as error:return {'kind':'browser','table':table,'browser':browser.rstrip(),'reason':table+': run Update schema before opening this browser. '+str(error)}
  if native_spec:
   native.require_access(native_spec,user)
   if not edit:
    edit={'id':table+':edit','label':'Edit','screen':native_spec['editor'],'containerKey':native_spec['editor'],'tab':None,'create':False,'requiresSelection':True,'reason':None};actions.append(edit)
  value={'kind':'browser','table':table,'browser':browser.rstrip(),'toolbar':prefix,'defaultAction':edit['id'] if edit else None,'screen':edit['screen'] if edit else None,'frameAction':edit,'frameActions':actions,'studioActions':studio_actions,**({'native':native.capabilities(native_spec)} if native_spec else {})};
  if 'queryIndex' in (parameters or {}):
   value['queryIndex']=parameters['queryIndex']
   try:
    plan=production.query_plan(value,header=header,version=version)
    if not allowed(user['group'],plan['securityGroup']):value['reason']='This browser index is not authorized for your group.'
   except ValueError as error:value['reason']='This browser index needs an adapter: '+str(error)
  browser_routes[route_key]=value;return value
 nodes=m.query('SELECT * FROM '+menu_links()+' WHERE active=TRUE ORDER BY sort_order,node_id')
 production_rows=m.records('MF4317');production_groups={r['key_text'].strip().casefold():r for r in m.records('MF4017')}
 def menu_production_route(browser,parameters):
  try:
   ref=production.validate_reference(parameters['productionReference'])
   row=next((r for r in production_rows if production.matches(r,ref)),None)
   if not row:return {'reason':'The referenced production-browser item is missing.'}
   if ''.join(v.strip() for v in row['strings'][2:5])!=browser:return {'reason':'The production-browser item targets a different browser.'}
   target=production.description(row,user,features,browsers,production_groups,version=version)
   if target is None:return None
   return {**browser_route(browser,parameters),**{k:v for k,v in target.items() if k!='id'}}
  except (ValueError,KeyError,TypeError) as error:return {'reason':str(error)}
 def caller_route(key):
  from .menu_callers import resolve
  action=resolve(key,user)
  if action['studioOperation']=='screen-catalog':
   header=browsers.get('AZ1039VISUAL')
   if not header:raise ValueError('The screen catalog browser is missing.')
   if not allowed(user['group'],header['strings'][22].strip()) or float(header['numbers'][146] or 0):raise PermissionError('The screen catalog is not available to your group.')
   route=browser_route('AZ1039VISUAL',{'editor':'screen-container'})
   if route.get('reason'):raise ValueError(route['reason'])
   return {**route,**{k:v for k,v in action.items() if k!='kind'}}
  return action
 root,result,routes=menu_generator.render(nodes,user,browsers,browser_route,features,archived,menu_production_route,caller_route)
 # Resolve browser destinations reachable through authorized toolbar actions.
 # Canonical MF4317 identities prevent cycles and require no new metadata table.
 production_by_identity={}
 for row in production_rows:production_by_identity.setdefault(production.identity(row['key_text']),[]).append(row)
 queue=list(routes.values());visited=set();selected_visited=set();headers_by_id={k.rstrip():r for k,r in browsers.items()};selected_indexes=None
 for origin in queue:
  for action in origin.get('frameActions',[])+origin.get('studioActions',[]):
   if action.get('kind')!='browser':continue
   if action.get('selectedBrowser'):
    if origin['table']!='AZ1018' or origin.get('reason') or action.get('reason'):continue
    from . import selected_browsers,query_adapters
    if selected_indexes is None:selected_indexes={k.rstrip() for k in query_adapters.catalog(version)['indexes']}
    for row in selected_browsers.candidates(origin,browsers,version=version,production_rows=production_rows):
     key=row['key_text'];canonical=key.rstrip()
     if canonical in selected_visited or key[:6] in archived:continue
     selected_visited.add(canonical)
     try:target_header=headers_by_id.get(selected_browsers.target(key))
     except ValueError:continue
     if not target_header:continue
     target=selected_browsers.description(target_header,user,selected_indexes)
     if not target:continue
     try:resolved=browser_route(target_header['key_text'],target['parameters'])
     except (PermissionError,ValueError):continue
     if resolved.get('reason'):continue
     route={**resolved,**{k:v for k,v in target.items() if k!='parameters'},'kind':'browser'}
     routes[route['id']]=route;queue.append(route)
    continue
   ref=action['productionReference']
   if ref.get('selected'):candidates=production_rows if origin['table']=='MF4317' else []
   else:candidates=production_by_identity.get(production.reference_identity(ref),[])
   for row in candidates:
    target_id='PRODUCTION:'+row['key_text'].strip()
    if target_id in visited:continue
    visited.add(target_id)
    target=production.description(row,user,features,browsers,production_groups,version=version)
    if not target or target.get('reason') or target['browser'][:6] in archived:continue
    route={**browser_route(target['browser']),**target,'kind':'browser'};routes[target['id']]=route;queue.append(route)
 if not root:
  value={'root':None,'pages':{},'routes':{},'screens':set(),'tables':set(),'version':version}
 else:
  allowed_screens={i['screen'] for i in routes.values() if i.get('screen')};allowed_tables={i['table'] for i in routes.values() if i.get('table')}
  for route in routes.values():allowed_screens.update(a['containerKey'] for a in route.get('frameActions',[]) if a.get('containerKey') and not a.get('reason'))
  # Preserve explicitly connected tabs, not arbitrary same-table screens.
  frames={r['key_text']:r for r in m.records('AZ1039')}
  frames_by_table={}
  for row in frames.values():frames_by_table.setdefault(row['key_text'][:6],[]).append(row)
  tabs=m.records('AZ1439');scrolls=[r for r in m.records('AZ1633') if float((r.get('numbers') or [0]*6)[5] or 0) and not float(r['numbers'][20] or 0)];changed=True
  while changed:
   changed=False
   for key in list(allowed_screens):
    frame=frames.get(key)
    if frame and not float(frame['numbers'][38] or 0):
     from .frame_variants import mobile_target
     variant=mobile_target(frame,frames_by_table.get(key[:6],[]))
     if variant and allowed(user['group'],variant['strings'][39].strip()) and not float(variant['numbers'][92] or 0) and variant['key_text'] not in allowed_screens:allowed_screens.add(variant['key_text']);changed=True
    header=key[:6]+frame['strings'][15].strip() if frame and frame['strings'][15].strip() else None
    if header in screens and header not in allowed_screens:allowed_screens.add(header);changed=True
   for r in tabs:
    if r['key_text'][:12].strip() not in allowed_screens:continue
    target=''.join(v.strip() for v in r['strings'][11:14])
    if target[:6] not in archived and target in screens and target not in allowed_screens:allowed_screens.add(target);changed=True
   for scroll in scrolls:
    if scroll['key_text'][:12] not in allowed_screens:continue
    st=scroll['strings'];browser=st[10].strip()+st[11].strip()+(st[12].strip() or 'MASTER');header=browsers.get(browser) or browsers.get(browser[:6]+'MASTER')
    if browser[:6] in archived or not header or not allowed(user['group'],header['strings'][22].strip()) or float(header['numbers'][146] or 0):continue
    allowed_tables.add(browser[:6])
    for action in browser_route(header['key_text']).get('frameActions',[]):
     target=action.get('containerKey')
     if target and target in frames and allowed(user['group'],frames[target]['strings'][39].strip()) and not action.get('reason') and target not in allowed_screens:allowed_screens.add(target);changed=True
  if user['studio']:allowed_screens=set(screens)|set(frames)|allowed_screens
  else:
   field_source=m.source('AZ1333')
   if allowed_screens and field_source:
    keys=sorted(allowed_screens);slots=','.join(['%s']*len(keys))
    rows=m.query("SELECT TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[40]'))) mod_id,TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[41]'))) file_id,CONCAT(TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[2]'))),TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[3]'))),TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[4]')))) field_key FROM "+m.record_sql(field_source['id'])+" WHERE source_id=%s AND LEFT(key_text,12) IN ("+slots+")",[field_source['id']]+keys)
    fallback=[]
    for field in rows:
     if field['file_id'] not in ['','0000'] and re.fullmatch('[A-Z]{2}[0-9]{4}',field['mod_id']+field['file_id']):allowed_tables.add(field['mod_id']+field['file_id'])
     else:fallback.append(field['field_key'])
    for field in m.records('AZ1002',keys=list(set(fallback))):
     st=field['strings'];target=st[17].strip()+st[18].strip()
     if re.fullmatch('[A-Z]{2}[0-9]{4}',target) and st[18].strip()!='0000':allowed_tables.add(target)
  allowed_screens={screen for screen in allowed_screens if screen[:6] not in archived};allowed_tables-=set(archived)
  value={'root':root,'pages':result,'routes':routes,'screens':allowed_screens,'tables':allowed_tables,'version':version}
 with LOCK:
  if len(CACHE)>20:CACHE.clear()
  CACHE[cachekey]=value
 return value

def graph(user):
 from .db import read_session
 from . import definition_cache as dc
 # Identity includes all access/feature inputs; cache entries never grant access
 # based on another user's warm-up. Existing permission checks remain in _graph.
 identity=dc.digest({k:user.get(k) for k in ['group','studio','menuFlags','menuAccess','settingsId']})
 with read_session():
  value,_=dc.get('menu',identity,lambda:_locked_graph(user))
  return {**value,'version':dc.version()}

def _locked_graph(user):
 with LOCK:return _graph(user)

def public(user):
 g=graph(user);return {'root':g['root'],'pages':g['pages'],'metadataVersion':g['version'],'launchable':len(g['routes'])}
def require_screen(user,screen):
 if user.get('studio'):
  # Studio already has every declared non-archived content/container in graph().
  # Authorizing one frame need not rebuild every menu after a layout save.
  from .migration_policy import archived_note_log_tables
  if isinstance(screen,str) and screen[:6] not in archived_note_log_tables() and (m.records('AZ1033',keys=[screen]) or m.records('AZ1039',keys=[screen])):return
  raise PermissionError('This screen is not available to your user.')
 if screen not in graph(user)['screens']:raise PermissionError('This screen is not available to your user.')
def require_table(user,table):
 if not user['studio'] and table not in graph(user)['tables']:raise PermissionError('This table is not available to your user.')
def require_studio(user):
 if not user['studio']:raise PermissionError('Application studio access is required.')
