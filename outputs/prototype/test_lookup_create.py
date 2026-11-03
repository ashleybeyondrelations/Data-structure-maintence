"""Lookup Create supports the first child, preserves parents, and writes on Save."""
import copy,unittest
from erp import frames,embedded,lookup_edit,backend_calls,call_context,metadata as m,dictionary_schema as ds,native,schema_authoring,field_lookup
from erp.db import connect
from register_native import Registrar
USER={'username':'LOOKUP_CREATE_TEST','group':'Z','studio':True}
PARENT='AZ1018CRTEST'
class LookupCreateTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  if m.records('AZ1018',keys=[PARENT]) or m.records('AZ1318',prefix=PARENT):raise RuntimeError('Lookup Create fixture occupied.')
  row=copy.deepcopy(m.records('AZ1018',keys=['AZ1018MASTER'])[0]);row['key_text']=PARENT;row['strings'][0]=PARENT;row['strings'][1]='Disposable empty browser'
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1018']);reg.put('AZ1018',row);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 @classmethod
 def tearDownClass(cls):
  with connect() as db,db.cursor() as q:
   for table in ['AZ1318','AZ1018']:
    q.execute('DELETE FROM '+native.ident(ds.definition(table)['sqlName'])+' WHERE __legacy_key LIKE %s',[PARENT+'%'])
   q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[USER['username'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  call_context.discard_session(USER);schema_authoring.invalidate()
 def test_empty_browser_first_column_create_save_and_refresh(self):
  frame=frames.definition('AZ1018MASTER');obj=next(o for s in frame['screens'].values() for o in s['embeddedBrowsers'] if o['table']=='AZ1318')
  body={'key':PARENT,'object':obj['id']};rows=embedded.rows(frame,USER,body);self.assertEqual(rows['total'],0)
  action=next(a for a in rows['route']['frameActions'] if a.get('create') and not a.get('reason'));self.assertFalse(action['requiresSelection'])
  plan=embedded.prepare(frame,USER,body);opened=lookup_edit.create(USER,'AZ1318',plan['scope'],action['containerKey'],allocate_child=True);target=frames.definition(opened['action']['containerKey'])
  data=backend_calls.evaluate_frame(target,USER,{'key':'','values':{},'event':'new','callContext':opened['action']['callContext']})
  self.assertEqual({k:data['values'][k] for k in plan['scope']},plan['scope']);self.assertEqual(data['recordKeys']['AZ1018'],PARENT);self.assertEqual(data['values']['AZ1318C003'],'100')
  for s in target['screens'].values():
   for f in s['fields']:
    if f['key'] in plan['scope']:self.assertFalse(data['controls'][f['id']]['enabled'])
  self.assertFalse(m.records('AZ1318',prefix=PARENT))
  bad={**data['values'],'AZ1318C002':'MASTER'}
  with self.assertRaises(PermissionError):backend_calls.evaluate_frame(target,USER,{'key':'','values':bad,'event':'repaint','callContext':data['callContext']})
  with self.assertRaises(PermissionError):backend_calls.save_frame(target,USER,{'key':'','values':bad,'metadataToken':target['cacheToken'],'callContext':data['callContext'],'recordVersions':data['recordVersions']})
  values={**data['values'],'AZ1318A001':'First test column','AZ1318A002':'AZ','AZ1318A003':'1018','AZ1318A004':'A001'}
  saved=backend_calls.save_frame(target,USER,{'key':'','values':values,'metadataToken':target['cacheToken'],'callContext':data['callContext'],'recordVersions':data['recordVersions'],'recordKeys':data['recordKeys'],'selectedPanel':data['selectedPanel']})
  refreshed=embedded.rows(frames.definition('AZ1018MASTER'),USER,body)
  self.assertEqual(refreshed['total'],1);self.assertEqual(refreshed['rows'][0]['key'],saved['key']);self.assertTrue(saved['key'].startswith(PARENT))
 def test_cancel_only_discards_context_without_inserting(self):
  result=lookup_edit.create(USER,'AZ1318',{'AZ1318C000':'AZ','AZ1318C001':'1018','AZ1318C002':'CRTEST'},allocate_child=True)
  with self.assertRaises(PermissionError):call_context.acquire(frames.definition('AZ1318MASTER'),{**USER,'username':'OTHER_USER'},{'key':'','callContext':result['action']['callContext']})
  before=len(m.records('AZ1318',prefix=PARENT));call_context.discard(USER,result['action']['callContext']);self.assertEqual(len(m.records('AZ1318',prefix=PARENT)),before)
 def test_browser_tool_buttons_and_actions_use_shared_creation(self):
  frame=frames.definition('AZ1018MASTER')
  for table,expected_parent in [('AZ1312','MASTER'),('AZ1918','CRTEST')]:
   obj=next(o for s in frame['screens'].values() for o in s['embeddedBrowsers'] if o['table']==table)
   panel=next(p['id'] for p in frame['panels'] if p['screen']==obj['screen'])
   plan=embedded.prepare(frame,USER,{'key':PARENT,'object':obj['id'],'selectedPanel':panel})
   action=next(a for a in plan['route']['frameActions'] if a.get('create') and not a.get('reason'))
   self.assertEqual(plan['scope'][table+'C002'],expected_parent)
   result=lookup_edit.create(USER,table,plan['scope'],action['containerKey'],allocate_child=True);target=frames.definition(action['containerKey'])
   try:
    state=backend_calls.evaluate_frame(target,USER,{'key':'','event':'new','values':{},'callContext':result['action']['callContext']})
    self.assertEqual({k:str(state['values'][k]) for k in plan['scope']},plan['scope'])
   finally:call_context.discard(USER,result['action']['callContext'])
 def test_create_capability_is_required(self):
  from unittest.mock import patch
  with patch.object(lookup_edit,'target',return_value={'containerKey':'AZ1318MASTER','reason':None}),patch.object(ds,'data',return_value={'tableRows':{'AZ1318':{'allow_create':False}}}):self.assertIsNone(lookup_edit.create_target(USER,'AZ1318')['containerKey'])
if __name__=='__main__':unittest.main()
