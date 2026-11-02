"""HTTP + canonical SQL verification with one disposable Site record."""
import sys,uuid,urllib.error,json
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests,Client
from erp import metadata as m
from erp.db import query,connect

key='W'+uuid.uuid4().hex[:5].upper();source=m.source('AA9001');created=False
SessionTests.setUpClass()
try:
 client=Client();client.login(SessionTests.users['admin'],SessionTests.password)
 frame,_=client.request('/api/frame?screen=AA9001MASTER')
 state,_=client.request('/api/frame/evaluate',{'screen':frame['id'],'event':'new'})
 values=state['values'];values['AA9001C000']=key;values['AA9001A001']='Disposable SQL writer check'
 command=next(c['id'] for c in frame['commands'] if c['operation']=='save' and not c['reason'])
 body={'screen':frame['id'],'command':command,'key':'','values':values,'metadataToken':frame['cacheToken'],'recordVersions':{},'recordKeys':state['recordKeys'],'selectedPanel':state['selectedPanel']}
 assert not query('SELECT key_text FROM legacy_records WHERE source_id=%s AND key_text=%s',(source['id'],key))
 try:client.request('/api/records/save',body,csrf=False);raise AssertionError('Missing CSRF accepted')
 except urllib.error.HTTPError as e:assert e.code==403;e.close()
 saved,_=client.request('/api/records/save',body);created=True;assert saved['key']==key and saved['storage']=='sql'
 assert query('SELECT siteDesc FROM aaSite WHERE siteId=%s',(key,))[0]['siteDesc']=='Disposable SQL writer check'
 reopened,_=client.request('/api/frame/evaluate',{'screen':frame['id'],'key':key,'event':'open'})
 assert reopened['values']['AA9001A001']=='Disposable SQL writer check'
 update={**body,'key':key,'values':{**reopened['values'],'AA9001A001':'Updated through SQL writer'},'recordVersions':reopened['recordVersions'],'recordKeys':reopened['recordKeys']}
 client.request('/api/records/save',update)
 assert query('SELECT siteDesc FROM aaSite WHERE siteId=%s',(key,))[0]['siteDesc']=='Updated through SQL writer'
 try:client.request('/api/records/save',update);raise AssertionError('Stale record accepted')
 except urllib.error.HTTPError as e:assert e.code==409;e.close()
 try:client.request('/api/records/save',{**update,'metadataToken':'stale'});raise AssertionError('Stale metadata accepted')
 except urllib.error.HTTPError as e:assert e.code==409;e.close()
 print('PASS: New does not insert; HTTP Save inserts; canonical SQL view/reopen agree; update persists; stale record/metadata and missing CSRF rejected.')
finally:
 from test_save_lifecycle import trace_rows_for,remove_fixture
 for row in trace_rows_for('AA9001',key):remove_fixture('AA9088',row['key_text'])
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_text=%s',(source['id'],key))
  if q.rowcount:q.execute('UPDATE sources SET row_count=row_count-1,revision=revision+1 WHERE id=%s',(source['id'],))
 SessionTests.tearDownClass()
 assert not query('SELECT key_text FROM legacy_records WHERE source_id=%s AND key_text=%s',(source['id'],key))
 print('Disposable record and test accounts removed.')
