"""One menu renderer for app_menu_nodes, independent of its source system."""
import json
from collections import defaultdict
from .auth import allowed

def render(nodes,user,browsers,browser_route,features,unavailable_tables=None,production_route=None,caller_route=None):
 by_id={r['node_id']:r for r in nodes};children=defaultdict(list)
 for r in nodes:children[r['parent_id']].append(r)
 def gate(r):
  if not allowed(user['group'],r['required_group']):return 'hidden'
  if r['source_system']=='java' and not(user.get('menuAccess') or user['studio']):return 'hidden'
  if r['permission_flag'] and not user.get('menuFlags',{}).get(r['permission_flag'],False):return 'This menu is disabled by the person menu settings.'
  if r['feature_id'] and not features.get(r['feature_id'],False):return 'This menu feature is not enabled for the current settings.'
  return r['disabled_reason']
 pages={}
 for r in nodes:
  if r['node_kind']!='page' or gate(r):continue
  pages[r['node_id']]={'id':r['node_id'],'title':r['title'],'parent':r['parent_id'],'source':r['source_system'],'layout':(json.loads(r['parameters']) if isinstance(r['parameters'],str) else r['parameters'] or {}).get('layout'),'description':(json.loads(r['parameters']) if isinstance(r['parameters'],str) else r['parameters'] or {}).get('description',''),'guidance':(json.loads(r['parameters']) if isinstance(r['parameters'],str) else r['parameters'] or {}).get('guidance',[]),'sections':(json.loads(r['parameters']) if isinstance(r['parameters'],str) else r['parameters'] or {}).get('sections',[]),'groups':[],'items':[]}
 root=next((r['node_id'] for r in nodes if r['node_kind']=='page' and r['node_id']==r['parent_id'] and r['node_id'] in pages),None)
 if not root:return None,{},{}
 def item(r):
  reason=gate(r)
  if reason=='hidden' or (reason and not user['studio']):return None
  p=r['parameters'];p=json.loads(p) if isinstance(p,str) else p or {}
  value={'id':r['node_id'],'title':r['title'],'source':r['source_system'],'order':r['sort_order'],'declaredKind':r['node_kind']};reason=reason or r['disabled_reason'];kind=r['node_kind']
  if not reason and kind in ['browser','frame']:
   target=r['browser_key'] if kind=='browser' else r['container_key']
   reason=(unavailable_tables or {}).get((target or '')[:6])
  if not reason and kind=='menu':
   target=r['target_menu_id'];target_gate=gate(by_id[target]) if target in by_id else None
   if target_gate=='hidden' or (target_gate and not user['studio']):return None
   if target in pages and not target_gate:value.update(kind='menu',page=target,destinationTitle=by_id[target]['title'])
   else:reason=target_gate or 'This menu page is missing.'
  elif not reason and kind=='browser':
   key=r['browser_key'];header=browsers.get(key)
   if not header:reason='This browser layout is missing.'
   elif not allowed(user['group'],header['strings'][22].strip()) or float(header['numbers'][146] or 0):return None
   elif p.get('filter'):reason='This menu filter is not supported yet.'
   elif 'productionReference' in p:
    if not production_route:reason='Production-browser launch support is unavailable.'
    else:
     target=production_route(key,p)
     if target is None:return None
     if target.get('reason'):reason=target['reason']
     else:value.update(target);value['title']=r['title'];value['launchParameters']=p;value['destinationTitle']=target.get('title') or header['strings'][1].strip()
   else:
    target=browser_route(key,p) if p else browser_route(key)
    if target.get('reason'):reason=target['reason']
    else:value.update(target);value['launchParameters']=p;value['destinationTitle']=header['strings'][1].strip()
  elif not reason and kind=='caller':
   try:
    if not caller_route:raise ValueError('Menu caller support is unavailable.')
    value.update(caller_route(r.get('caller_class')))
   except (ValueError,PermissionError) as error:reason=str(error)
  elif not reason and kind=='frame':
   key=r['container_key']
   if not key:reason='This container is missing.'
   else:value.update(kind='frame',destinationTitle=key,containerKey=key,screen=key,table=key[:6],mode=p.get('mode','open'),previewOnly=p.get('previewOnly',False))
  elif kind=='unavailable':reason=reason or 'This action is not available yet.'
  if not reason and 'kind' not in value:reason='This menu action is not supported yet.'
  if reason:value.update(kind='unavailable',reason=reason)
  return value
 def group(parent,depth=0,seen=None,titles=None):
  seen=set(seen or ())
  if parent in seen:return []
  seen.add(parent);r=by_id[parent]
  if gate(r):return []
  titles=list(titles or [])
  if r['node_kind']=='group' and r['title']:titles.append(r['title'])
  groups=[];own=[]
  for c in children[parent]:
   if c['node_kind']=='group':groups+=group(c['node_id'],depth+1,seen,titles)
   elif c['node_kind']!='page':
    value=item(c)
    if value:own.append(value)
  if own:groups.insert(0,{'id':parent,'title':' / '.join(titles),'caption':r['title'] if r['node_kind']=='group' else 'Page buttons', 'depth':depth,'items':own,'sourcePanel':r['source_panel']})
  return groups
 for key,page in pages.items():
  page['groups']=group(key);page['items']=[i for g in page['groups'] for i in g['items']]
 reachable=set();todo=[root]
 while todo:
  key=todo.pop()
  if key in reachable or key not in pages:continue
  reachable.add(key);todo.extend(i['page'] for i in pages[key]['items'] if i['kind']=='menu')
 pages={k:v for k,v in pages.items() if k in reachable}
 if not pages[root]['items']:return None,{},{}
 routes={i['id']:i for p in pages.values() for i in p['items'] if i['kind'] in ['browser','frame','caller']}
 return root,pages,routes
