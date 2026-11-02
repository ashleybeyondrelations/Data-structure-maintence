"""API/metadata checks only: no browser use and no UI end-to-end claim."""
import sys,json,urllib.error
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests,Client
from erp import navigation as nav,metadata as m
from erp.studio_actions import ACTIONS,MODULE
from install_studio_actions import LINKS
SessionTests.setUpClass()
try:
 client=Client();signed,_=client.login(SessionTests.users['admin'],SessionTests.password);user=signed['user'];graph=nav.graph(user);results=[]
 for browser,key,position in LINKS:
  candidates=[r for r in graph['routes'].values() if r.get('browser')==browser]
  assert candidates,browser+' has no reachable route'
  route=next((r for r in candidates if any(a.get('classId')==key for a in r['frameActions'])),None);assert route,key+' not on reachable toolbar'
  canonical,_=client.request('/api/route?id='+__import__('urllib.parse').parse.quote(route['id']));action=next(a for a in canonical['frameActions'] if a.get('classId')==key);assert not action.get('reason'),action.get('reason')
  table=browser[:6];selection=[]
  if action['requiresSelection']:
   known='AA9001MASTER';rows=m.records(table,keys=[known]);selected=rows[0]['key_text'] if rows else m.records(table)[0]['key_text'];selection=[selected]
  result,_=client.request('/api/toolbar/launch',{'route':route['id'],'action':action['id'],'keys':selection});assert result['action']['classModule']==MODULE and result['action']['classMethod']==ACTIONS[key]['method'];assert result['key']==(selection[0] if selection else '')
  results.append({'browser':browser,'route':route['id'],'toolbarAction':action['id'],'class':key,'method':result['action']['classMethod'],'registeredAndLaunchable':True})
  if action['requiresSelection']:
   try:client.request('/api/toolbar/launch',{'route':route['id'],'action':action['id'],'keys':[]})
   except urllib.error.HTTPError as error:assert error.code==400;error.close()
   else:raise AssertionError('Selection requirement bypassed')
 low=Client();low.login(SessionTests.users['operator'],SessionTests.password)
 try:low.request('/api/toolbar/launch',{'route':results[0]['route'],'action':results[0]['toolbarAction'],'keys':['AA9001MASTER']})
 except urllib.error.HTTPError as error:assert error.code in (400,403);error.close()
 else:raise AssertionError('Studio access guard bypassed')
 result={'passed':True,'checks':results,'selectionAndStudioGuardsVerified':True,'UIEndToEndTestCompleted':False,'browserUse':'disabled by Work settings; user requested continued wiring checks','parentChildDemoCreated':False}
 Path('outputs/studio-wiring-api-check.json').write_text(json.dumps(result,indent=2)+'\n');print('PASS:',len(results),'registered toolbar launches; selection/studio guards verified. API checks only.')
finally:SessionTests.tearDownClass()
