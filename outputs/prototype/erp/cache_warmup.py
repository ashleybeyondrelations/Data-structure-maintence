"""Read-only startup warming of permission-specific menus and common editors."""
import os,threading,time,traceback
STOP=threading.Event();THREAD=None;LOCK=threading.RLock()
STATUS={'phase':'not-started','menus':0,'screens':0,'browsers':0,'lookups':0,'failures':0}

def update(**values):
 with LOCK:STATUS.update(values)
def status():
 with LOCK:return dict(STATUS)

def run():
 from . import auth,native,navigation,frames,column_appearance,metadata as m,definition_cache as dc
 from .db import query,read_session
 started=time.monotonic();update(phase='menus',startedAt=started)
 try:
  with read_session():
   native.begin_request()
   accounts=query('SELECT username,origin,profile,enabled FROM web_accounts WHERE enabled=TRUE')
   users=[];seen=set()
   for account in accounts:
    if STOP.is_set():update(phase='stopped');return
    user=auth.profile(account)
    if not user:continue
    identity=dc.digest({k:user.get(k) for k in ['group','studio','menuFlags','menuAccess','settingsId']})
    if identity not in seen:users.append(user);seen.add(identity)
   users.sort(key=lambda u:(bool(u.get('studio')),u.get('group','')),reverse=True)
  compiled=[]
  for user in users:
   if STOP.is_set():update(phase='stopped');return
   try:
    with read_session():
     native.begin_request();graph=navigation.graph(user)
    compiled.append((user,graph))
    update(menus=status()['menus']+1)
    print('Cache warm-up: '+str(status()['menus'])+'/'+str(len(users))+' access-profile menus ready.',flush=True)
   except Exception:
    update(failures=status()['failures']+1);traceback.print_exc();continue
  update(phase='definitions')
  for user,graph in compiled:
   # Bound the secondary warm-up. Cold rarely-used forms remain lazy rather than
   # evicting every useful definition or delaying startup for thousands of forms.
   limit=max(0,int(os.environ.get('ERP_WARMUP_DEFINITION_LIMIT','24')))
   screens=set();browsers=set()
   for route in graph['routes'].values():
    if route.get('kind')=='browser' and not route.get('reason'):browsers.add(route['browser'].rstrip())
    for action in route.get('frameActions',[]):
     if action.get('containerKey') and not action.get('reason'):screens.add(action['containerKey'])
   priority=lambda key:(not key.startswith(('AZ1001','AZ1002','AZ1018','AZ1039')),key)
   for screen in sorted(screens,key=priority)[:limit]:
    if STOP.is_set():update(phase='stopped');return
    try:
     with read_session():native.begin_request();frames.definition(screen)
     update(screens=status()['screens']+1)
    except (KeyError,ValueError):update(failures=status()['failures']+1)
   for browser in sorted(browsers,key=priority)[:limit]:
    if STOP.is_set():update(phase='stopped');return
    try:
     with read_session():native.begin_request();column_appearance.catalog(browser[:6],browser,'browser',user)
     update(browsers=status()['browsers']+1)
    except (KeyError,ValueError):update(failures=status()['failures']+1)
   with read_session():lookups=[r['key_text'].rstrip() for r in m.records('AZ1003') if r['key_text'][:6] in graph['tables']]
   for lookup in sorted(lookups,key=priority)[:limit]:
    if STOP.is_set():update(phase='stopped');return
    try:
     with read_session():native.begin_request();column_appearance.catalog(lookup[:6],lookup,'lookup',user)
     update(lookups=status()['lookups']+1)
    except (KeyError,ValueError):update(failures=status()['failures']+1)
  update(phase='ready',elapsedSeconds=round(time.monotonic()-started,3))
  print('Cache warm-up complete: '+str(status()),flush=True)
 except Exception:
  update(phase='failed',elapsedSeconds=round(time.monotonic()-started,3));traceback.print_exc()

def start():
 global THREAD
 if os.environ.get('ERP_CACHE_WARMUP','1')=='0':update(phase='disabled');return
 if THREAD and THREAD.is_alive():return
 STOP.clear();THREAD=threading.Thread(target=run,name='definition-cache-warmup',daemon=True);THREAD.start()

def stop():STOP.set()
