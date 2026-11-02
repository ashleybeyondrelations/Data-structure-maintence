import sys,json,urllib.error
sys.path.insert(0,'outputs/prototype')
from test_runtime import RuntimeTests,request
from erp.db import query,connect
from erp import frames
ids=[]
RuntimeTests.setUpClass()
try:
 for screen,values in [
  ('AA9002MASTER',{'AA9002TAB010001100':'First paragraph\n'+'Text beyond display width. '*8,'AA9002TAB010001400':'2026-02-28','AA9002TABCTL001200':'Do not persist static text'}),
  ('AA9011MASTER',{'AA9011TABCTL001800':'2026-10-31T12:34:56.123456'})]:
  saved,_=request('/api/draft',{'screen':screen,'frame':True,'key':'','values':values});ids.append(saved['id'])
  actual=json.loads(query('SELECT values_json FROM prototype_drafts WHERE id=%s',(saved['id'],))[0]['values_json'])
  for fid,value in values.items():
   if fid=='AA9002TABCTL001200':assert fid not in actual
   else:assert actual[fid]==value,(fid,actual[fid])
 try:request('/api/draft',{'screen':'AA9001MASTER','frame':True,'values':{'AA9001TAB010002000':'1.5'}})
 except urllib.error.HTTPError as e:assert e.code==400
 else:raise AssertionError('Fractional integer draft accepted')
 frame=frames.definition('AA9006MASTER');radios={f['key']:f for sm in frame['screens'].values() for f in sm['fields'] if f.get('ui',{}).get('kind')=='radio'};keys=list(radios)
 assert len(keys)>=2
 try:request('/api/frame/evaluate',{'screen':'AA9006MASTER','event':'change','values':{keys[0]:True,keys[1]:True}})
 except urllib.error.HTTPError as e:assert e.code==400
 else:raise AssertionError('Multiple radio selections accepted')
 print('PASS: date/timestamp/multiline drafts round-trip exactly; static controls excluded; invalid integer drafts and forged radio groups rejected.')
finally:
 with connect() as db,db.cursor() as q:
  for draft in ids:q.execute('DELETE FROM prototype_drafts WHERE id=%s',(draft,))
 RuntimeTests.tearDownClass()
