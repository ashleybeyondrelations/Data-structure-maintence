import sys,urllib.error
sys.path.insert(0,'outputs/prototype')
from test_runtime import RuntimeTests,request
RuntimeTests.setUpClass()
try:
 body={'screen':'AZ1039MASTER','object':'AZ1439TABMEN001100','key':'AA9001MASTER'}
 data,_=request('/api/embedded/rows',{**body,'key':''});assert data['unavailable'] and not data['rows']
 data,_=request('/api/embedded/rows',{**body,'values':{'AZ1039C000':'MF'}});assert data['unavailable'] and not data['rows']
 for path,payload,status in [('/api/embedded/rows',{**body,'object':'FORGED'},403),('/api/frame/evaluate',{'screen':body['screen'],'key':body['key'],'event':'repaint','embeddedSelections':{body['object']:'AA9002MASTER001000'}},403),('/api/embedded/launch',{**body,'contextToken':'STALE','action':'AZ1439MASTER01','keys':['AA9001MASTER001000']},400)]:
  try:request(path,payload)
  except urllib.error.HTTPError as ex:assert ex.code==status,(path,ex.code)
  else:raise AssertionError('Guard failed: '+path)
 print('PASS: no rows without a parent or after parent-key edits; forged objects, cross-parent hydration and stale toolbar context rejected.')
finally:RuntimeTests.tearDownClass()
