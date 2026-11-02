"""HTTP lifecycle check using disposable parent/BillTo records and trace cleanup."""
import sys,uuid,urllib.error,json
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests,Client
from test_save_lifecycle import remove_fixture,trace_rows_for
from erp import beans,native,metadata as m
from erp.db import connect,query

parent='WH'+uuid.uuid4().hex[:6].upper();key=beans.pack_key(beans.definition('AR2011'),{'C000':parent,'C001':'H01'})
with connect() as db,db.cursor() as q:
 db.begin();beans.write(beans.definition('AR2010'),'',{'C000':parent,'A001':'Disposable HTTP lifecycle parent'},None,q);db.commit()
SessionTests.setUpClass()
try:
 client=Client();client.login(SessionTests.users['admin'],SessionTests.password)
 frame,_=client.request('/api/frame?screen=AR2011ADMINS');state,_=client.request('/api/frame/evaluate',{'screen':frame['id'],'event':'new'})
 command=next(c['id'] for c in frame['commands'] if c['operation']=='save' and not c['reason'])
 values={**state['values'],'AR2011C000':parent,'AR2011C001':'H01','AR2011A001':'Disposable HTTP lifecycle BillTo','AR2011A007':'Chicago','AR2011A008':'US','AR2011A009':'IL','AR2011A011':'60601','AR2011A014':'(312)555-0123 x42'}
 body={'screen':frame['id'],'command':command,'key':'','values':values,'recordVersions':{},'recordKeys':state['recordKeys'],'metadataToken':frame['cacheToken']}
 try:client.request('/api/records/save',{**body,'values':{**values,'AR2011A001':'X'*91}});raise AssertionError('Invalid field accepted')
 except urllib.error.HTTPError as e:
  data=json.load(e);assert e.code==400 and 'AR2011A001' in data['fieldErrors'];e.close()
 assert not trace_rows_for('AR2011',key) and not beans.read(beans.definition('AR2011'),key)
 saved,_=client.request('/api/records/save',body);assert saved['traceKeys']['AR2011']
 p=beans.definition('AR2011');row=beans.read(p,saved['key']);by={f['name'].casefold():beans.value(row,f) for f in p['fields'].values()}
 assert by['citystateandzip']=='Chicago, IL 60601' and by['companyphone1']=='312-555-0123 42'
 assert by['revisedby']==SessionTests.users['admin'][:6] and by['reviseddate'] not in ['', '0']
 sql=query('SELECT cityStateAndZip,companyPhone1 FROM '+native.ident(p['sqlName'])+' WHERE customerId=%s AND customerBilltoId=%s',(parent,'H01'))[0]
 assert sql['cityStateAndZip']=='Chicago, IL 60601' and sql['companyPhone1']=='312-555-0123 42'
 reopened,_=client.request('/api/frame/evaluate',{'screen':frame['id'],'key':saved['key'],'event':'open'})
 update={**body,'key':saved['key'],'recordVersions':reopened['recordVersions'],'recordKeys':reopened['recordKeys'],'values':{**reopened['values'],'AR2011A007':'Evanston','AR2011A010':''}}
 client.request('/api/records/save',update);assert len(trace_rows_for('AR2011',key))==2
 try:client.request('/api/records/save',update);raise AssertionError('Stale update accepted')
 except urllib.error.HTTPError as e:assert e.code==409;e.close()
 print('PASS: HTTP field errors; address hook; phone formatting; server revision stamp; transactional trace; SQL view readback; reopen/update; stale version rejection.')
 # The Customer master also composes a separate child-creation routine. Verify
 # that a supported hook does not cause its unsupported companion to be skipped.
 main,_=client.request('/api/frame?screen=AR2010MASTER');existing,_=client.request('/api/frame/evaluate',{'screen':main['id'],'key':parent,'event':'open'})
 maincommand=next(c['id'] for c in main['commands'] if c['operation']=='save' and not c['reason'])
 try:
  client.request('/api/records/save',{'screen':main['id'],'command':maincommand,'key':parent,'values':{**existing['values'],'AR2010A001':'Must not commit'},'recordVersions':existing['recordVersions'],'recordKeys':existing['recordKeys'],'metadataToken':main['cacheToken']});raise AssertionError('Unsupported composite hook accepted')
 except urllib.error.HTTPError as e:assert e.code==400 and 'adapter' in json.load(e)['error'];e.close()
 assert beans.read(beans.definition('AR2010'),parent)['strings'][1]=='Disposable HTTP lifecycle parent'
 print('PASS: unsupported Customer child-creation hook blocks the whole save; parent remains unchanged.')
finally:
 for table,rkey in [('AR2011',key),('AR2010',parent)]:
  for row in trace_rows_for(table,rkey):remove_fixture('AA9088',row['key_text'])
  remove_fixture(table,rkey)
 SessionTests.tearDownClass()
 print('Disposable parent, BillTo, trace records and accounts removed.')
