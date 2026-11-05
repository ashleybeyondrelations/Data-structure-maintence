"""Local metadata UI/API on the established preview port 8766."""
import hashlib,json,re,traceback,uuid,os,signal
from http.server import ThreadingHTTPServer,SimpleHTTPRequestHandler
from urllib.parse import urlsplit,parse_qs,unquote
from erp.db import ROOT,query,connect,read_session
from erp import metadata as m,bridge,browser_designer
from erp import app_surfaces,frame_variants,beans,lifecycle,login_actions,temporary_objects
from erp import auth,navigation as nav,frames,interpretation,screen_links,native,native_schema,production,browser_query,column_appearance,record_preview,screen_designer,menu_designer,toolbar,frame_commands,controls,embedded,lookup_edit,browser_tools
def allowed_origin(origin,host):
 if origin is None:return True
 try:
  parsed=urlsplit(origin)
  return bool(host and parsed.scheme in ['http','https'] and not parsed.username and not parsed.password and not parsed.path and not parsed.query and not parsed.fragment and parsed.netloc.casefold()==host.casefold())
 except ValueError:return False

class Handler(SimpleHTTPRequestHandler):
 def __init__(self,*a,**kw):super().__init__(*a,directory=str(ROOT/'web'),**kw)
 def end_headers(self):
  # Revalidate the shell and scripts on refresh as the generated app evolves.
  if not urlsplit(self.path).path.startswith('/api/'):
   self.send_header('Cache-Control','no-cache')
  super().end_headers()
 def log_message(self,*args):pass
 def reply(self,data,status=200,etag=None,cookie=None):
  raw=json.dumps(data,ensure_ascii=True,default=str).encode();self.send_response(status);self.send_header('Content-Type','application/json');self.send_header('Content-Length',str(len(raw)));self.send_header('Cache-Control','private, no-store');
  if cookie:self.send_header('Set-Cookie',cookie)
  if etag:self.send_header('ETag','"'+etag+'"')
  self.end_headers();self.wfile.write(raw)
 def do_GET(self):
  if not urlsplit(self.path).path.startswith('/api/'):return super().do_GET()
  with read_session():return self._get_api()
 def _get_api(self):
  native.begin_request()
  path=urlsplit(self.path);q=parse_qs(path.query);arg=lambda k,default='':q.get(k,[default])[0]
  if not path.path.startswith('/api/'):return super().do_GET()
  try:
   user=auth.session(self.headers.get('Cookie'))
   if path.path=='/api/login-screen':return self.reply(app_surfaces.login(arg('mode','desktop'),arg('frame') or None))
   if path.path=='/api/session':return self.reply({'authenticated':bool(user),'user':auth.public(user) if user else None})
   if not user:return self.reply({'error':'Sign in to continue.'},401)
   if path.path=='/api/bridge':return self.reply(bridge.read(user,int(arg('since','0'))))
   if path.path=='/api/temporary-objects':return self.reply(temporary_objects.read(user,arg('id')))
   if path.path=='/api/metadata-version':return self.reply({'metadataVersion':m.epoch(),'accessVersion':hashlib.sha256(json.dumps(auth.public(user),sort_keys=True).encode()).hexdigest()})
   if path.path=='/api/app-surfaces':return self.reply(app_surfaces.surfaces())
   if path.path.startswith('/api/menu-designer/'):
    menu_designer.require(user)
    if path.path=='/api/menu-designer/library':return self.reply(menu_designer.library())
    if path.path=='/api/menu-designer/document':return self.reply(menu_designer.document(arg('id')))
   if path.path.startswith('/api/designer/'):
    screen_designer.require(user)
    if path.path=='/api/designer/library':return self.reply(screen_designer.library())
    if path.path=='/api/designer/document':return self.reply(screen_designer.document(arg('id')))
    if path.path=='/api/designer/content':return self.reply(screen_designer.content(arg('id')))
    if path.path=='/api/designer/fields':return self.reply(screen_designer.dictionary(arg('table')))
   if path.path=='/api/menu':return self.reply(nav.public(user))
   if path.path=='/api/route':
    route=nav.graph(user)['routes'].get(arg('id'))
    if not route:raise PermissionError('This menu entry is not available to your user.')
    return self.reply({**route,**({'studioTools':browser_tools.capabilities(route['table'],user)} if route.get('kind')=='browser' and user.get('studio') else {})})
   if path.path=='/api/metadata/screen-link':
    nav.require_studio(user);return self.reply({'target':screen_links.resolve(arg('field'),arg('record'))})
   if path.path=='/api/metadata/interpretations':
    nav.require_studio(user);table=arg('table') or None;rows=interpretation.review(table)
    if table:
     definitions={r['key_text']:r for r in m.records('AZ1002',prefix=table)}
     for row in rows:
      d=definitions.get(row['record_id'])
      if d:row.update(label=d['strings'][1].strip(),sqlName=d['strings'][3].strip(),dataType=d['strings'][16].strip(),dictionaryFlag=interpretation.interpreted(d))
    else:
     headers={r['key_text']:r for r in m.records('AZ1001')}
     for row in rows:
      d=headers.get(row['record_id']);row['label']=d['strings'][1].strip() if d else row['record_id']
    return self.reply({'records':rows,'interpretedFromData':True,'explicitlyDefined':False})
   if path.path=='/api/status':
    counts=query('SELECT COUNT(*) files,COALESCE(SUM(row_count),0) records FROM sources WHERE status="complete"')[0];return self.reply({'database':'MySQL 8.4','metadataVersion':m.epoch(),'cacheEntries':len(m.CACHE),**counts})
   if path.path=='/api/screens':
    permitted=nav.graph(user)['screens'];return self.reply([s for s in m.catalog() if s['id'] in permitted])
   if path.path=='/api/screen':
    nav.require_screen(user,arg('id'))
    d,hit=m.definition(arg('id'));token=d['cacheToken']
    if self.headers.get('If-None-Match')=='"'+token+'"':self.send_response(304);self.end_headers();return
    return self.reply({**d,'cacheHit':hit},etag=token)
   if path.path=='/api/frame':
    requested=arg('screen');nav.require_screen(user,requested);selected=frame_variants.select(requested,arg('mode','desktop'),user);nav.require_screen(user,selected);hit=frames.cached(selected);frame=frames.definition(selected)
    for sid in frame['screens']:nav.require_screen(user,sid)
    if arg('launch')=='browser':
     problem=frames.launch_problem(frame)
     if problem:return self.reply({'error':problem,'code':'missing-frame-reference'},409)
    return self.reply({**frame,'cacheHit':hit,'requestedFrameId':requested,'requestedMode':arg('mode','desktop'),'canGenerateMobile':frame_variants.can_generate(selected,user),'commands':frame_commands.definition(frame['id'],user,frame.get('native'),security_group=frame.get('securityGroup',''),targets=frame.get('directScreenActions',[]))},etag=frame['cacheToken'])
   if path.path=='/api/browser-designer/toolbar':return self.reply(browser_designer.settings(user,arg('browser'),arg('toolbar') or None))
   if path.path=='/api/columns':
    nav.require_table(user,arg('table'));native.require_access(arg('table'),user)
    return self.reply(column_appearance.settings(arg('table'),arg('browser'),arg('context','browser'),user))
   if path.path=='/api/browser/fields':
    route=nav.graph(user)['routes'].get(arg('route'))
    if not route or route.get('kind')!='browser':raise PermissionError('This browser is not available to your user.')
    return self.reply(browser_query.fields(route,user,json.loads(arg('path','[]'))))
   if path.path=='/api/lookup':
    nav.require_table(user,arg('table'));native.require_access(arg('table'),user)
    route=nav.graph(user)['routes'].get(arg('route')) if arg('route') else None
    if arg('route') and (not route or route.get('kind')!='browser' or route['table']!=arg('table') or route['browser']!=arg('browser')):raise PermissionError('This browser route is not available to your user.')
    query_plan=production.query_plan(route) if route and (route.get('productionKey') or route.get('queryIndex')) else None
    if arg('destinationBrowser'):
     if arg('table')!='MF4317' or arg('context')!='lookup' or route:raise ValueError('Invalid production-item lookup context.')
     query_plan=menu_designer.production_lookup_plan(user,arg('destinationBrowser'))
    data=m.lookup(arg('table'),arg('q'),max(0,int(arg('offset','0'))),25,arg('browser') or None,query_plan=query_plan,context=arg('context','browser'),user=user)
    if arg('context')=='lookup':
     data['editAction']=lookup_edit.target(user,arg('table'),browser=arg('browser') or None);data['createAction']=lookup_edit.create_target(user,arg('table'),browser=arg('browser') or None)
    return self.reply(data)
   if path.path=='/api/record':
    nav.require_screen(user,arg('screen'));native.require_access(arg('screen')[:6],user);return self.reply(m.values(arg('screen'),arg('key')))
   if path.path=='/api/schema':
    nav.require_studio(user);return self.reply(m.schema_plan(arg('table')))
   if path.path=='/api/layout':
    nav.require_studio(user)
    rs=query('SELECT definition,revision FROM layout_overrides WHERE screen_id=%s',(arg('screen'),));return self.reply({'definition':json.loads(rs[0]['definition']) if rs else {},'revision':rs[0]['revision'] if rs else 0})
   return self.reply({'error':'Not found'},404)
  except lifecycle.ValidationError as e:return self.reply({'error':str(e),'fieldErrors':e.fields},400)
  except native.Conflict as e:return self.reply({'error':str(e)},409)
  except PermissionError as e:return self.reply({'error':str(e)},403)
  except KeyError as e:return self.reply({'error':str(e)},404)
  except ValueError as e:return self.reply({'error':str(e)},400)
  except Exception:traceback.print_exc();return self.reply({'error':'Database request failed; see local server log.'},500)
 def do_POST(self):
  with read_session():return self._post_api()
 def _post_api(self):
  native.begin_request()
  if (ROOT.parents[1]/'work/sql-table-migration.lock').exists():return self.reply({'error':'SQL table migration is in progress. Record writes are temporarily paused; your edits have not been submitted.'},503)
  # Browser writes must originate from the same address used to reach the app.
  if not allowed_origin(self.headers.get('Origin'),self.headers.get('Host')):return self.reply({'error':'Origin rejected'},403)
  if self.headers.get('Content-Type','').split(';')[0]!='application/json':return self.reply({'error':'JSON required'},415)
  try:
   length=int(self.headers.get('Content-Length','0'))
   if length>(32*1024*1024 if urlsplit(self.path).path=='/api/bridge' else 500000):raise ValueError('Request too large')
   d=json.loads(self.rfile.read(length));path=urlsplit(self.path).path
   if not isinstance(d,dict):raise ValueError('JSON object required')
   if path=='/api/login':
    token,user,objects=login_actions.execute(d,auth.session(self.headers.get('Cookie')));return self.reply({'authenticated':True,'user':user,'temporaryObjects':objects},cookie=auth.cookie(token,user['expiresAt']-__import__('time').time()))
   user=auth.session(self.headers.get('Cookie'))
   if not user:return self.reply({'error':'Sign in to continue.'},401)
   if not __import__('hmac').compare_digest(self.headers.get('X-CSRF-Token',''),user['csrf']):return self.reply({'error':'Session verification failed. Refresh and try again.'},403)
   if path=='/api/bridge':return self.reply(bridge.write(user,d))
   if path=='/api/temporary-objects':
    operation=d.get('operation')
    if operation=='create' and set(d)<={'operation','name','properties'}:return self.reply(temporary_objects.create(user,d.get('name'),d.get('properties')))
    if operation=='write' and set(d)<={'operation','id','properties','version'}:return self.reply(temporary_objects.write(user,d.get('id'),d.get('properties'),d.get('version')))
    if operation=='delete' and set(d)<={'operation','id'}:temporary_objects.delete(user,d.get('id'));return self.reply({'deleted':True})
    raise ValueError('Unsupported temporary-object operation or arguments.')
   if path=='/api/menu-designer/save':return self.reply(menu_designer.save(user,d))
   if path=='/api/designer/mobile':return self.reply(frame_variants.create(user,d))
   if path=='/api/designer/save':return self.reply(screen_designer.save(user,d))
   if path=='/api/browser-designer/preview':return self.reply(browser_designer.preview(user,d))
   if path=='/api/browser-designer/toolbar':return self.reply(browser_designer.save(user,d))
   if path=='/api/columns':
    nav.require_studio(user);nav.require_table(user,d.get('table'));native.require_access(d.get('table'),user)
    return self.reply(column_appearance.save(d['table'],d['browser'],d.get('context','browser'),d.get('changes',[]),user,order=d.get('order'),additions=d.get('additions'),revisions=d.get('revisions')))
   if path=='/api/lookup/create':return self.reply(lookup_edit.create(user,d.get('table'),browser=d.get('browser')))
   if path=='/api/lookup/edit':return self.reply(lookup_edit.launch(user,d))
   if path=='/api/record-preview':return self.reply(record_preview.preview(user,d))
   if path=='/api/browser/query':
    route=nav.graph(user)['routes'].get(d.get('route'))
    if not route or route.get('kind')!='browser':raise PermissionError('This browser is not available to your user.')
    native.require_access(route['table'],user)
    offset=d.get('offset',0);search=d.get('q','')
    if not isinstance(offset,int) or isinstance(offset,bool) or not 0<=offset<=1000000 or not isinstance(search,str) or len(search)>200:raise ValueError('Invalid browser page or search.')
    base=production.query_plan(route) if route.get('productionKey') or route.get('queryIndex') else None
    plan=browser_query.compose(route,user,d.get('query',{}),base)
    return self.reply(m.lookup(route['table'],search,offset,25,route['browser'],query_plan=plan,user=user))
   if path=='/api/browser-tools/preview':return self.reply(browser_tools.preview(user,d))
   if path=='/api/browser-tools/execute':return self.reply(browser_tools.execute(user,d))
   if path=='/api/toolbar/launch':
    route=nav.graph(user)['routes'].get(d.get('route'))
    if not route or route['kind']!='browser':raise PermissionError('This browser is not available to your user.')
    if route.get('productionKey') or route.get('queryIndex'):production.require_members(route,d.get('keys',[]))
    result=toolbar.resolve_launch(route,d.get('action'),d.get('keys',[]),user)
    if result['action'].get('kind')=='backend-call':
     from erp.backend_calls import toolbar_call
     return self.reply({**result,'backendResult':toolbar_call(route,result,user,d.get('callInput'))})
    if result['action'].get('kind')=='browser':
     target=nav.graph(user)['routes'].get(result['routeId'])
     if not target:raise PermissionError('This browser is unavailable or not authorized for your user.')
     if target.get('reason'):raise ValueError(target['reason'])
     return self.reply({**result,'route':target})
    if result['action'].get('kind') in ['designer','studio']:
     screen_designer.require(user);return self.reply(result)
    nav.require_screen(user,result['action']['containerKey']);return self.reply(result)
   if path in ['/api/embedded/rows','/api/embedded/launch']:
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    if path.endswith('/rows'):
     try:return self.reply(embedded.rows(frame,user,d))
     except embedded.Unavailable as e:return self.reply({'rows':[],'columns':[],'total':0,'reason':str(e),'unavailable':True})
    plan=embedded.prepare(frame,user,d)
    if d.get('contextToken')!=plan['token']:raise ValueError('The parent context changed. Refresh this child browser.')
    selected=d.get('keys',[])
    if not isinstance(selected,list) or len(selected)>250:raise ValueError('Invalid child selection.')
    for key in selected:embedded.member(plan,key)
    result=toolbar.resolve_launch(plan['route'],d.get('action'),selected,user)
    action=result['action'];nav.require_screen(user,action['containerKey'])
    target_frame=frames.definition(action['containerKey'])
    if not auth.allowed(user['group'],target_frame.get('securityGroup','')):raise PermissionError('Your group cannot use this child frame.')
    from erp.security import tabs as tab_rights
    if any(p['screen']==plan['item']['screen'] and not tab_rights(frame,user)[p['id']]['edit'] for p in frame['panels']):raise PermissionError('This tab does not permit editing child records.')
    if action.get('create'):
     if target_frame['table']!=plan['item']['table']:raise ValueError('The Create editor must edit this child table.')
     created=lookup_edit.create(user,plan['item']['table'],plan['scope'],action['containerKey'],allocate_child=True);result={**result,**created}
    return self.reply(result)
   if path=='/api/control/options':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    field=next((f for sm in frame['screens'].values() for f in sm['fields'] if f['id']==d.get('field')),None)
    if not field or field.get('ui',{}).get('kind')!='list':raise ValueError('Not a list control.')
    link=field.get('lookup')
    if not link:return self.reply({'options':[],'reason':'No list relation is defined.'})
    nav.require_table(user,link['table']);native.require_access(link['table'],user)
    if link['browser']!=link['table']+'MASTER':return self.reply({'options':[],'reason':'This list uses a custom lookup. Use … to search with its definition.'})
    key_fields=[r for r in m.records('AZ1002',prefix=link['table']) if re.fullmatch(r'C[0-9]{3}',r['key_text'][6:])]
    if len(key_fields)!=1:return self.reply({'options':[],'reason':'This list needs compound-key context. Use … to search.'})
    rows=m.lookup(link['table'],limit=201,browser=link['browser'])
    if rows.get('total',0)>200:return self.reply({'options':[],'reason':'This list has more than 200 records. Use … to search.'})
    return self.reply({'options':[{'value':row['key'],'label':row['description']} for row in rows['rows']]})
   if path=='/api/frame/lifecycle':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    for sid in frame['screens']:nav.require_screen(user,sid)
    if d.get('phase')!='close':raise PermissionError('This lifecycle phase is controlled by the server.')
    frame_commands.require_operation(frame,user,'close')
    from erp.backend_calls import run_call
    return self.reply(run_call(frame,user,d,selected_records=embedded.selections(frame,user,d),phase='close'))
   if path=='/api/frame/call-action':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    for sid in frame['screens']:nav.require_screen(user,sid)
    action=frame_commands.authorize(frame,user,d.get('action'))
    if not action.get('callExpression'):raise PermissionError('This action has no backend call.')
    from erp.backend_calls import run_call
    return self.reply(run_call(frame,user,d,action['callExpression'],embedded.selections(frame,user,d)))
   if path=='/api/frame/command':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    for sid in frame['screens']:nav.require_screen(user,sid)
    action=frame_commands.authorize(frame,user,d.get('action'))
    if action['operation']=='open':nav.require_screen(user,action['target']['id'])
    return self.reply({'action':action})
   if path=='/api/records/save':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    for sid in frame['screens']:nav.require_screen(user,sid)
    from erp.backend_calls import save_frame
    return self.reply(save_frame(frame,user,d,embedded.selections(frame,user,d)))
   if path=='/api/native/save':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen']);spec=native.definition(frame['table'])
    if not spec:raise ValueError('This screen is not bound to native storage.')
    frame_commands.require_operation(frame,user,'delete' if d.get('operation')=='delete' else 'save',d.get('command'))
    permitted={f['key'] for sm in frame['screens'].values() for f in sm['fields'] if f['table']==frame['table'] and not f['sensitive'] and not f['ignored']}
    if not isinstance(d.get('values',{}),dict) or set(d.get('values',{}))-permitted:raise ValueError('Unknown or unavailable screen field.')
    result=native.save(frame['table'],d.get('key',''),d.get('values',{}),d.get('recordVersion'),d.get('schemaToken'),user,d.get('operation','save'));return self.reply(result)
   if path=='/api/logout':
    auth.logout(user)
    from erp.call_context import discard_session
    discard_session(user);return self.reply({'authenticated':False},cookie=auth.cookie(''))
   if path=='/api/frame/calls/discard':
    from erp.call_context import discard
    discard(user,d.get('callContext'));return self.reply({'discarded':True})
   if path=='/api/frame/focus':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    for sid in frame['screens']:nav.require_screen(user,sid)
    from erp.backend_calls import focus
    return self.reply(focus(frame,user,d,embedded.selections(frame,user,d)))
   if path in ['/api/frame/lookup','/api/frame/lookup/edit','/api/frame/lookup/create']:
    from erp import field_lookup
    return self.reply(field_lookup.edit(user,d) if path.endswith('/edit') else field_lookup.create(user,d) if path.endswith('/create') else field_lookup.rows(user,d))
   if path=='/api/frame/evaluate':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    for sid in frame['screens']:nav.require_screen(user,sid)
    from erp.backend_calls import evaluate_frame
    return self.reply(evaluate_frame(frame,user,d,embedded.selections(frame,user,d)))
   if path=='/api/layout':
    nav.require_studio(user)
    screen=d['screen'];model,_=m.definition(screen);valid={f['id'] for f in model['fields']};definition=d['definition']
    if set(definition)-{'title','columns','compact','fields'}:raise ValueError('Unsupported layout option')
    if definition.get('columns',2) not in [1,2,3]:raise ValueError('Columns must be 1, 2, or 3')
    if len(str(definition.get('title','')))>200:raise ValueError('Title too long')
    for fid,changes in definition.get('fields',{}).items():
     if fid not in valid or set(changes)-{'label','row','column','span','group'}:raise ValueError('Unknown field or layout attribute')
     for key in ['row','column','span']:
      if key in changes and (not isinstance(changes[key],(int,float)) or not 0<=changes[key]<=1000):raise ValueError('Invalid layout coordinate')
     for key in ['label','group']:
      if key in changes and (not isinstance(changes[key],str) or len(changes[key])>200):raise ValueError('Invalid layout text')
    with connect() as c,c.cursor() as cur:
     c.begin();cur.execute('SELECT revision FROM layout_overrides WHERE screen_id=%s FOR UPDATE',(screen,));prev=cur.fetchone();rev=prev['revision'] if prev else 0
     if rev!=d.get('revision',0):c.rollback();return self.reply({'error':'Layout changed in another session. Reload before saving.'},409)
     cur.execute('INSERT INTO layout_overrides(screen_id,definition,revision) VALUES(%s,%s,1) ON DUPLICATE KEY UPDATE definition=VALUES(definition),revision=revision+1',(screen,json.dumps(definition)));cur.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');c.commit()
    return self.reply({'saved':True,'revision':rev+1,'definition':m.definition(screen)[0]})
   if path=='/api/schema/apply':
    nav.require_studio(user)
    plan=m.schema_plan(d['table'])
    if d.get('digest')!=hashlib.sha256(plan['sql'].encode()).hexdigest():return self.reply({'error':'Schema metadata changed. Review the new plan.'},409)
    if plan.get('storage')=='native':return self.reply(native_schema.apply(d['table'],d.get('nativePlanToken')))
    with connect() as c,c.cursor() as cur:
     cur.execute(plan['sql'])
     cur.execute('SELECT 1 FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(plan['legacyAlias'],))
     if cur.fetchone():cur.execute(f"CREATE OR REPLACE VIEW `{plan['legacyAlias']}` AS SELECT * FROM `{plan['view']}`")
    return self.reply({'applied':True,'view':plan['view'],'columns':len(plan['columns'])})
   if path=='/api/draft':
    nav.require_screen(user,d['screen'])
    if d.get('frame'):
     frame=frames.definition(d['screen'])
     for sid in frame['screens']:nav.require_screen(user,sid)
     model={'id':frame['id']}
     frame_commands.require_operation(frame,user,'save',d.get('command'))
     allowed={f['id']:f for sm in frame['screens'].values() for f in sm['fields']}
    else:
     model,_=m.definition(d['screen']);allowed={f['id']:f for f in model['fields']}
    values=d.get('values',{})
    if not isinstance(values,dict):raise ValueError('Values must be an object')
    clean={k:v for k,v in values.items() if k in allowed and not allowed[k]['sensitive'] and isinstance(v,(str,bool,int,float))}
    if d.get('frame'):
     initial=frames.run(frame,user,str(d.get('key','')),event='open',_selected_records=embedded.selections(frame,user,d))['values']
     changed_keys=set()
     for fid,value in list(clean.items()):
      field=allowed[fid]
      if field.get('ui',{}).get('kind') in ['static','action','unsupported']:del clean[fid];continue
      if field.get('ui') and value!=initial.get(field['key']):
       clean[fid]=controls.validate(field,value);changed_keys.add(field['key'])
     merged={**initial,**{allowed[fid]['key']:v for fid,v in clean.items()}}
     controls.validate_groups(list(allowed.values()),merged,changed_keys)
    draft=d.get('id') or uuid.uuid4().hex
    if not re.fullmatch('[a-f0-9]{32}',draft):raise ValueError('Invalid draft id')
    existing=query('SELECT owner_user,screen_id FROM prototype_drafts WHERE id=%s',(draft,))
    if existing and existing[0]['owner_user']!=user['username']:raise PermissionError('This draft belongs to another user.')
    if existing and existing[0]['screen_id']!=model['id']:raise ValueError('A draft cannot change its screen.')
    with connect() as c,c.cursor() as cur:cur.execute('INSERT INTO prototype_drafts(id,screen_id,record_key,values_json,owner_user) VALUES(%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE values_json=IF(owner_user=VALUES(owner_user),VALUES(values_json),values_json)',(draft,model['id'],str(d.get('key','')),json.dumps(clean),user['username']))
    if query('SELECT owner_user FROM prototype_drafts WHERE id=%s',(draft,))[0]['owner_user']!=user['username']:raise PermissionError('This draft belongs to another user.')
    return self.reply({'saved':True,'id':draft,'scope':'prototype_draft'})
   return self.reply({'error':'Not found'},404)
  except lifecycle.ValidationError as e:return self.reply({'error':str(e),'fieldErrors':e.fields},400)
  except native.Conflict as e:return self.reply({'error':str(e)},409)
  except PermissionError as e:return self.reply({'error':str(e)},403)
  except (ValueError,KeyError,TypeError) as e:return self.reply({'error':str(e)},400)
  except Exception:traceback.print_exc();return self.reply({'error':'Write failed; see local server log.'},500)
if __name__=='__main__':
 __import__('pathlib').Path(ROOT.parents[1]/'work/prototype-server.pid').write_text(str(__import__('os').getpid()))
 def graceful_stop(signum,frame):
  from erp import cache_warmup
  cache_warmup.stop();bridge.flush();raise SystemExit(0)
 signal.signal(signal.SIGTERM,graceful_stop)
 auth.initialize()
 from erp.dictionary_delete import recover
 recover()
 with connect() as c,c.cursor() as q:
  q.execute("SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='prototype_drafts' AND COLUMN_NAME='owner_user'")
  if not q.fetchone():q.execute('ALTER TABLE prototype_drafts ADD COLUMN owner_user VARCHAR(64) NULL')
 bind_host=os.environ.get('ERP_BIND_HOST','0.0.0.0')
 port=int(os.environ.get('ERP_PORT','8766'))
 print('BDK metadata runtime listening on '+bind_host+':'+str(port)+' (local: http://127.0.0.1:'+str(port)+'/)',flush=True)
 httpd=ThreadingHTTPServer((bind_host,port),Handler)
 from erp import cache_warmup
 cache_warmup.start()
 httpd.serve_forever()
