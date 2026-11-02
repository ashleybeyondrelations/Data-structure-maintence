"""Exercise the shared interface test workflow through authenticated HTTP APIs."""
import sys,uuid,json,urllib.error
sys.path.insert(0,'outputs/prototype')
from erp import native,metadata as m
from erp.db import query
from test_sessions import SessionTests,Client
USER={'username':'interface-verification','group':'Z','studio':True}
created=[];tag='CHECK-'+uuid.uuid4().hex[:10]
SessionTests.setUpClass()
try:
 c=Client();c.login(SessionTests.users['admin'],SessionTests.password)
 graph=c.request('/api/menu')[0]
 routes={t:c.request('/api/route?id='+node)[0] for t,node in [('AZ1791','APP:INTERFACE_TESTS_PARENT'),('AZ1792','APP:INTERFACE_TESTS_CHILD')]}
 def error(path,body,code):
  try:c.request(path,body);raise AssertionError('Unexpected success: '+path)
  except urllib.error.HTTPError as e:
   text=json.load(e);assert e.code==code,(e.code,text);return text
 def open_new(table):
  route=routes[table];new=next(a for a in route['frameActions'] if a.get('create'))
  before=query('SELECT COUNT(*) n FROM '+native.ident(native.definition(table)['sqlName']))[0]['n']
  launch=c.request('/api/toolbar/launch',{'route':route['id'],'action':new['id'],'keys':[]})[0]
  assert launch['key']=='' and launch['action']['persistence']=='on-save'
  frame=c.request('/api/frame?screen='+launch['action']['screen'])[0]
  state=c.request('/api/frame/evaluate',{'screen':frame['id'],'event':'new'})[0]
  assert not state['recordVersions']
  assert query('SELECT COUNT(*) n FROM '+native.ident(native.definition(table)['sqlName']))[0]['n']==before
  return frame,state
 def body(table,frame,state,values,key=''):
  fields={x['name']:x['field'] for x in native.definition(table)['columns']}
  return {'screen':frame['id'],'command':next(a['id'] for a in frame['commands'] if a['operation']=='save'),'key':key,'values':{**state['values'],**{fields[k]:v for k,v in values.items()}},'recordVersion':state['recordVersions'].get(table),'schemaToken':frame['native']['schemaToken']}
 for table in routes:
  page=c.request('/api/browser/query',{'route':routes[table]['id'],'q':'SAMPLE','query':{}})[0]
  assert page['total']>=3 and page['rows']
  for row in page['rows']:
   edit=next(a for a in routes[table]['frameActions'] if not a.get('create'))
   launch=c.request('/api/toolbar/launch',{'route':routes[table]['id'],'action':edit['id'],'keys':[row['key']]})[0]
   state=c.request('/api/frame/evaluate',{'screen':launch['action']['screen'],'key':launch['key'],'event':'open'})[0]
   assert state['recordVersions'][table]
 print('PASS both sample browsers, toolbar edit launches and saved record reads.')
 parent_frame,parent_state=open_new('AZ1791')
 saved=c.request('/api/native/save',body('AZ1791',parent_frame,parent_state,{'sample_code':tag,'name':'Disposable HTTP parent '+tag,'description':'Round trip verification','active':True}))[0]
 parent=saved['key'];created.append(('AZ1791',parent))
 child_frame,child_state=open_new('AZ1792')
 model=next(iter(child_frame['screens'].values()));quantity=next(f for f in model['fields'] if f['name']=='quantity')
 assert quantity['ui']['scale']==2
 lookup=next(f for f in model['fields'] if f['name']=='parent_id')['lookup'];assert lookup['table']=='AZ1791'
 found=c.request('/api/lookup?table=AZ1791&browser=AZ1791MASTER&context=lookup&q='+tag)[0]
 assert found['rows'][0]['key']==parent and str(found['rows'][0]['keyParts']['C000'])==parent
 invalid=body('AZ1792',child_frame,child_state,{'parent_id':9223372036854775807,'sample_code':tag,'name':'Invalid child','quantity':'2.50','active':True})
 error('/api/native/save',invalid,400)
 assert not query('SELECT child_id FROM interface_test_children WHERE sample_code=%s',[tag])
 valid=body('AZ1792',child_frame,child_state,{'parent_id':parent,'sample_code':tag,'name':'Disposable HTTP child','quantity':'2.50','notes':'Initial','active':True})
 saved=c.request('/api/native/save',valid)[0];child=saved['key'];created.append(('AZ1792',child))
 state=c.request('/api/frame/evaluate',{'screen':child_frame['id'],'key':child,'event':'open'})[0]
 assert 'Disposable HTTP parent '+tag in state['descriptions'].values()
 update=body('AZ1792',child_frame,state,{'quantity':'3.75','notes':'Saved update'},child)
 c.request('/api/native/save',update)
 error('/api/native/save',update,409)
 row=query('SELECT parent_id,quantity,notes FROM interface_test_children WHERE child_id=%s',[child])[0]
 assert str(row['parent_id'])==parent and str(row['quantity'])=='3.75' and row['notes']=='Saved update'
 state=c.request('/api/frame/evaluate',{'screen':parent_frame['id'],'key':parent,'event':'open'})[0]
 delete=body('AZ1791',parent_frame,state,{},parent);delete.update(operation='delete',values={},command=next(a['id'] for a in parent_frame['commands'] if a['operation']=='delete'))
 error('/api/native/save',delete,400)
 print('PASS create-on-Save, generated keys, Parent lookup, decimal quantity, SQL persistence, reopen/update, stale conflict, invalid FK rejection and referenced-parent delete protection.')
 low=Client();low.login(SessionTests.users['operator'],SessionTests.password)
 try:low.request('/api/frame?screen=AZ1791MASTER');raise AssertionError('Non-Studio access accepted')
 except urllib.error.HTTPError as e:assert e.code==403
 print('PASS Studio access enforced on server.')
finally:
 for table,key in reversed(created):
  row=native.get(table,key,USER)
  if row:native.save(table,key,{},row['version'],native.definition(table)['token'],USER,'delete')
 SessionTests.tearDownClass()
 print('Disposable verification rows and accounts removed; sample rows retained.')
