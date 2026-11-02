"""Visual menu authoring through registered AZ1790 and browser catalogs."""
import copy,hashlib,json,re,uuid
from . import metadata as m,native,production,menu_callers
from .db import connect,query
from .controls import text

def require(user):
 if not user.get('studio'):raise PermissionError('Application studio access is required to edit menu pages.')
def decode(value):return json.loads(value) if isinstance(value,str) else value or {}
def token(rows):return hashlib.sha256(json.dumps(sorted(rows,key=lambda r:r['node_id']),sort_keys=True,default=str).encode()).hexdigest()
def scope(rows,page):
 by={r['node_id']:r for r in rows};root=by.get(page)
 if not root or root['node_kind']!='page':raise ValueError('Choose an existing menu page.')
 result=[root];owners={page};todo=[page]
 while todo:
  parent=todo.pop()
  for r in rows:
   if r['parent_id']!=parent or r['node_id']==page or r['node_kind']=='page':continue
   result.append(r)
   if r['node_kind']=='group' and r['node_id'] not in owners:owners.add(r['node_id']);todo.append(r['node_id'])
 return result

def browser_target(row):
 if row.get('browser_module') and row.get('browser_table') is not None and row.get('browser_id'):return row['browser_module']+str(row['browser_table']).zfill(4)+row['browser_id']
 return row.get('requested_target') or ''

def document(page,rows=None):
 rows=query('SELECT * FROM app_menu_nodes ORDER BY sort_order,node_id') if rows is None else rows;owned=scope(rows,page);root=owned[0];active=[];parents={page};todo=[page]
 while todo:
  parent=todo.pop()
  for r in owned[1:]:
   if r['parent_id']==parent and r['active']:
    active.append(r)
    if r['node_kind']=='group' and r['node_id'] not in parents:parents.add(r['node_id']);todo.append(r['node_id'])
 def common(r):return {'id':r['node_id'],'title':r['title'],'requiredGroup':r['required_group'],'feature':r['feature_id'] or '', 'permission':r['permission_flag'] or '', 'disabledReason':r['disabled_reason'] or '', 'stored':{**copy.deepcopy(r),'parameters':decode(r['parameters'])}}
 groups=[{'id':page,'title':'Page buttons','parent':None,'direct':True,'buttons':[]}]+[{**common(r),'parent':r['parent_id'],'direct':False,'buttons':[]} for r in active if r['node_kind']=='group']
 groupmap={g['id']:g for g in groups}
 for r in active:
  if r['node_kind'] in ['page','group']:continue
  if r['parent_id'] in groupmap:groupmap[r['parent_id']]['buttons'].append({**common(r),'kind':r['node_kind'],'target':r['target_menu_id'] if r['node_kind']=='menu' else browser_target(r) if r['node_kind']=='browser' else (r.get('container_module') or '')+str(r.get('container_table') or '').zfill(4)+(r.get('container_id') or '') if r['node_kind']=='frame' else r.get('caller_class') or '' if r['node_kind']=='caller' else '', 'parameters':decode(r['parameters'])})
 return {'id':page,'title':root['title'],'requiredGroup':root['required_group'],'stored':{**copy.deepcopy(root),'parameters':decode(root['parameters'])},'groups':groups,'base':token(owned),'new':False}

def library():
 rules={}
 for r in m.records('AZ1504'):
  rules.setdefault(r['key_text'][:12].strip(),[]).append({'id':r['key_text'],'field':text(r,2),'operator':text(r,3),'value':text(r,4),'hidden':bool(float(r['numbers'][4] or 0))})
 return {'callers':menu_callers.library(),'productionItems':[{'group':r['key_text'][:12].strip(),'item':r['key_text'][12:].strip(),'browser':''.join(v.strip() for v in r['strings'][2:5]),'title':text(r,1),'index':text(r,7),'join':text(r,5),'where':text(r,6),'order':text(r,8),'hidden':bool(float(r['numbers'][28] or 0)),'feature':text(r,10)} for r in m.records('MF4317')],
 'pages':query("SELECT node_id id,title,active FROM app_menu_nodes WHERE node_kind='page' ORDER BY title,node_id"),
 'browsers':[{'id':r['key_text'],'title':text(r,1),'table':r['key_text'][:6],'defaultIndex':text(r,4),'toolbar':text(r,27),'where':text(r,48),'join':text(r,49),'order':text(r,47)} for r in m.records('AZ1018')],
 'indexes':[{'id':r['key_text'].strip(),'table':r['key_text'][:6],'code':r['key_text'][6:].strip(),'title':text(r,1),'rules':rules.get(r['key_text'].strip(),[])} for r in m.records('AZ1004')],
 'toolbars':[{'id':r['key_text'].strip(),'table':r['key_text'][:6],'code':r['key_text'][6:].strip(),'title':text(r,1)} for r in m.records('AZ1012')],
 'tables':[{'id':r['key_text'],'title':text(r,1)} for r in m.records('AZ1001')]}

def production_lookup_plan(user,browser):
 require(user)
 if not isinstance(browser,str) or not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',browser) or not m.records('AZ1018',keys=[browser]):raise ValueError('Choose a registered destination browser.')
 from . import query_adapters
 # Validated identifier segments become bound values in the shared query parser.
 return query_adapters._plan(m.epoch(),'MENU_LOOKUP:'+browser,'MF4317MASTER','',"moduleid='"+browser[:2]+"' AND tableid="+browser[2:6]+" AND browserid='"+browser[6:]+"'",'','MASTER')

def caption(value):
 if not isinstance(value,str) or not value.strip() or len(value)>255:raise ValueError('Enter a caption of 1–255 characters.')
 return value

def access(value,limit,label):
 if not isinstance(value,str) or len(value)>limit:raise ValueError(label+' is too long or invalid.')
 return value

def save(user,body):
 require(user);pages=body.get('pages');browsers=body.get('browsers',[])
 if not isinstance(pages,list) or not 1<=len(pages)<=40 or not isinstance(browsers,list) or len(browsers)>40:raise ValueError('Invalid menu design size.')
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   # The small menu catalog is locked as a unit so group moves and conflict checks are atomic.
   q.execute('SELECT * FROM app_menu_nodes ORDER BY sort_order,node_id FOR UPDATE');rows=q.fetchall();by={r['node_id']:r for r in rows};allowed={};ids={};seen=set();updates=[];insertions=[]
   def identity(value,prefix):
    if not isinstance(value,str):raise ValueError('Invalid menu identity.')
    if value.startswith('new:'):
     if len(value)>100:raise ValueError('Invalid new menu identity.')
     if value not in ids:ids[value]='APP:'+prefix+':'+uuid.uuid4().hex
     return ids[value]
    return value
   for page in pages:
    pid=identity(page.get('id'),'PAGE')
    if pid in seen:raise ValueError('Duplicate menu page.')
    seen.add(pid)
    if page.get('new'):
     if not str(page['id']).startswith('new:') or pid in by:raise native.Conflict('This menu page already exists.')
     allowed[pid]={}
    else:
     owned=scope(rows,pid)
     if page.get('base')!=token(owned):raise native.Conflict('This menu page changed in another session. Reload before saving.')
     allowed[pid]={r['node_id']:r for r in owned}
   # Allocate all page IDs before resolving buttons to other newly created pages.
   page_ids={r['node_id'] for r in rows if r['node_kind']=='page' and r['active']}|set(allowed)
   browser_keys={r['key_text'] for r in m.records('AZ1018')};new_browser_keys=set();plans=[]
   for b in browsers:
    key=b.get('id');template=b.get('template');title=caption(b.get('title'))
    if len(title)>90:raise ValueError('Browser titles must be at most 90 characters.')
    if not isinstance(key,str) or not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',key) or not isinstance(template,str) or template[:6]!=key[:6]:raise ValueError('A new browser needs a valid ID and a template from the same table.')
    if key in browser_keys or key in new_browser_keys:raise native.Conflict('Browser '+key+' already exists.')
    rs=m.records('AZ1018',keys=[template])
    if not rs:raise ValueError('The browser template is no longer defined.')
    new_browser_keys.add(key);plans.append((key,title,rs[0],m.records('AZ1318',prefix=template.ljust(12))))
   all_browser_keys=browser_keys|new_browser_keys;used_browsers=set()
   def edit(old,values):
    if old:
     changed={k:v for k,v in values.items() if (decode(old[k]) if k=='parameters' else old[k])!=v and not (k in ['feature_id','permission_flag','disabled_reason'] and not old[k] and not v)}
     if changed:updates.append((old['node_id'],{**changed,'local_override':True}))
    else:insertions.append(values)
   for page in pages:
    pid=identity(page['id'],'PAGE');owned=allowed[pid];old=owned.get(pid);params=copy.deepcopy(decode(old['parameters'])) if old else {};params['layout']='vertical-groups'
    values={'title':caption(page.get('title')),'required_group':access(page.get('requiredGroup',''),32,'Security group'),'parameters':params}
    if not old:values.update(node_id=pid,node_kind='page',parent_id=None,source_system='app',local_override=True,active=True)
    edit(old,values)
    original=document(pid,rows) if old else {'groups':[]}
    groups=page.get('groups',[])
    if not isinstance(groups,list) or not 1<=len(groups)<=100:raise ValueError('A page needs its Page buttons group and at most 99 named groups.')
    direct=[g for g in groups if g.get('direct')]
    if len(direct)!=1 or identity(direct[0].get('id'),'GROUP')!=pid:raise ValueError('Invalid page button group.')
    group_ids={identity(g.get('id'),'GROUP') for g in groups};visited=set();kept={pid}
    group_order_changed=[g['id'] for g in original['groups']]!=[identity(g['id'],'GROUP') for g in groups]
    for index,g in enumerate(groups):
     gid=identity(g['id'],'GROUP')
     if gid in visited:raise ValueError('Duplicate menu group.')
     visited.add(gid)
     if not g.get('direct'):
      oldgroup=owned.get(gid)
      if gid in by and (not oldgroup or oldgroup['node_kind']!='group'):raise ValueError('This group does not belong to the edited page.')
      parent=identity(g.get('parent') or page['id'],'GROUP')
      if parent not in group_ids or parent==gid:raise ValueError('Invalid group parent.')
      v={'title':access(g.get('title',''),255,'Group caption'),'parent_id':parent,'sort_order':index*100 if group_order_changed or not oldgroup else oldgroup['sort_order'],'required_group':access(g.get('requiredGroup',''),32,'Security group'),'feature_id':access(g.get('feature',''),128,'Feature ID') or None,'permission_flag':access(g.get('permission',''),32,'Permission flag') or None,'disabled_reason':access(g.get('disabledReason',''),4000,'Unavailable reason') or None,'active':True}
      if not oldgroup:v.update(node_id=gid,node_kind='group',source_system='app',local_override=True)
      edit(oldgroup,v);kept.add(gid)
     buttons=g.get('buttons',[])
     if not isinstance(buttons,list) or len(buttons)>300:raise ValueError('Too many buttons in one group.')
     original_group=next((g for g in original['groups'] if g['id']==gid),{})
     button_order_changed=[b['id'] for b in original_group.get('buttons',[])]!=[identity(b.get('id'),'BUTTON') for b in buttons]
     for order,b in enumerate(buttons):
      bid=identity(b.get('id'),'BUTTON');oldbutton=owned.get(bid)
      if bid in kept or bid in by and (not oldbutton or oldbutton['node_kind'] in ['group','page']):raise ValueError('Invalid or duplicate menu button.')
      if not oldbutton and not b['id'].startswith('new:'):raise ValueError('Unknown menu button.')
      kind=b.get('kind');target=b.get('target','');v={'title':caption(b.get('title')),'parent_id':gid,'sort_order':order*100 if button_order_changed or not oldbutton else oldbutton['sort_order'],'required_group':access(b.get('requiredGroup',''),32,'Security group'),'feature_id':access(b.get('feature',''),128,'Feature ID') or None,'permission_flag':access(b.get('permission',''),32,'Permission flag') or None,'disabled_reason':access(b.get('disabledReason',''),4000,'Unavailable reason') or None,'active':True}
      if kind not in ['menu','browser','caller']:
       if not oldbutton or oldbutton['node_kind']!=kind:raise ValueError('New buttons must launch a menu page, browser or class caller.')
      else:
       target=identity(target,'PAGE') if kind=='menu' else target
       if kind=='caller':menu_callers.resolve(target,user)
       if kind=='menu' and target not in page_ids:raise ValueError('Choose an active menu page.')
       if kind=='browser' and target not in all_browser_keys and not(oldbutton and oldbutton['node_kind']=='browser' and browser_target(oldbutton)==target):raise ValueError('Choose a registered browser.')
       if kind=='browser':used_browsers.add(target)
       previous=(oldbutton['target_menu_id'] if oldbutton and oldbutton['node_kind']=='menu' else oldbutton.get('caller_class') if oldbutton and oldbutton['node_kind']=='caller' else browser_target(oldbutton) if oldbutton else '')
       if not oldbutton or kind!=oldbutton['node_kind'] or target!=previous:
        v.update(caller_class=target if kind=='caller' else None,node_kind=kind,target_menu_id=target if kind=='menu' else None,browser_module=target[:2] if kind=='browser' else None,browser_table=int(target[2:6]) if kind=='browser' else None,browser_id=target[6:] if kind=='browser' else None,container_module=None,container_table=None,container_id=None,requested_target=target,parameters={})
      if kind=='browser':
       params=copy.deepcopy(decode(oldbutton['parameters'])) if oldbutton and target==previous else {}
       incoming=b.get('parameters',params)
       if not isinstance(incoming,dict):raise ValueError('Invalid browser launch options.')
       ref=incoming.get('productionReference')
       if 'productionReference' in incoming:
        ref=production.validate_reference(ref)
        row=next((r for r in m.records('MF4317') if production.matches(r,ref)),None)
        if (not row or ''.join(v.strip() for v in row['strings'][2:5])!=target) and (not oldbutton or target!=previous or ref!=decode(oldbutton['parameters']).get('productionReference')):raise ValueError('Choose a production item for this browser.')
        if v['disabled_reason']=='Choose an explicit production-browser item: multiple SYSTEM Menu override records match.':v['disabled_reason']=None
        params['productionReference']={'group':row['key_text'][:12].strip(),'item':row['key_text'][12:].strip()} if row else ref
       else:params.pop('productionReference',None)
       previous_params=decode(oldbutton['parameters']) if oldbutton else {}
       for option,table in [('queryIndex','AZ1004'),('toolbar','AZ1012')]:
        value=incoming.get(option)
        if value is None or value=='':params.pop(option,None);continue
        if not isinstance(value,str) or not re.fullmatch(r'[A-Z0-9_-]{1,6}',value):raise ValueError('Invalid '+option+' reference.')
        if (value!=previous_params.get(option) or target!=previous) and not m.records(table,keys=[target[:6]+value]):raise ValueError('Choose a registered '+option+' for this table.')
        params[option]=value
       if (params!=decode(oldbutton['parameters']) if oldbutton else bool(params)):v['parameters']=params
      if not oldbutton:v.update(node_id=bid,node_kind=kind,source_system='app',local_override=True)
      edit(oldbutton,v);kept.add(bid)
    # Group ancestry must reach the page (including empty groups).
    parents={identity(g['id'],'GROUP'):identity(g.get('parent') or page['id'],'GROUP') for g in groups if not g.get('direct')}
    for gid in parents:
     trail=set();at=gid
     while at!=pid:
      if at in trail or at not in parents:raise ValueError('Menu groups cannot form a cycle.')
      trail.add(at);at=parents[at]
    visible={g['id'] for g in original['groups']}|{b['id'] for g in original['groups'] for b in g['buttons']}
    for key,r in owned.items():
     if key not in kept and r['active'] and key in visible:edit(r,{'active':False})
   from register_native import Registrar
   registrar=Registrar(q,['AZ1018','AZ1318'])
   for key,title,header,columns in plans:
    if key not in used_browsers:raise ValueError('Attach each new browser to a menu button before saving.')
    q.execute('SELECT strings,numbers FROM '+m.record_sql(registrar.sources['AZ1018']['id'])+' WHERE source_id=%s AND key_text=%s FOR UPDATE',[registrar.sources['AZ1018']['id'],header['key_text']]);live=q.fetchone()
    if not live or m.unpack(live)!= {'strings':header['strings'],'numbers':header['numbers']}:raise native.Conflict('The browser template changed. Reopen New control.')
    cloned=copy.deepcopy(header);cloned['key_text']=key;cloned['strings'][0]=key;cloned['strings'][1]=title;registrar.put('AZ1018',cloned)
    for c in columns:
     c=copy.deepcopy(c);c['key_text']=key.ljust(12)+c['key_text'][12:];c['strings'][0]=c['key_text'];registrar.put('AZ1318',c)
   # Insert identities first so page/group references resolve within the transaction.
   for v in insertions:q.execute('INSERT INTO app_menu_nodes(node_id,node_kind,title,source_system,local_override,active) VALUES(%s,%s,%s,%s,TRUE,TRUE)',[v['node_id'],v['node_kind'],v['title'],'app'])
   for v in insertions:
    key=v['node_id'];updates.append((key,{k:x for k,x in v.items() if k!='node_id'}))
   for key,values in updates:
    q.execute('UPDATE app_menu_nodes SET '+','.join('`'+k+'`=%s' for k in values)+' WHERE node_id=%s',[json.dumps(v) if k=='parameters' else v for k,v in values.items()]+[key])
   transitions=registrar.finish();db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();native.invalidate()
 return {'saved':True,'ids':ids,'pages':[document(ids.get(p['id'],p['id'])) for p in pages],'sources':transitions,'schemaChanges':[]}
