"""Real SQL tests for trusted off-screen patches, notation and related writes."""
import copy,secrets,time,unittest,uuid
from unittest.mock import patch
from erp import backend_calls as calls,call_context as contexts,frames,native,metadata as m,dictionary_schema as ds
from erp.db import connect,query
class CallNotationTests(unittest.TestCase):
 def setUp(self):
  self.user={'username':'CALL_TEST','studio':True,'group':'Z','menuAccess':True,'menuFlags':{},'_token_hash':secrets.token_bytes(32),'expiresAt':int(time.time())+3600};self.tag='CALL-'+uuid.uuid4().hex[:10]
  self.ps=native.definition('AZ1791');self.parent=native.save('AZ1791','',{'AZ1791A001':self.tag,'AZ1791A002':'Original','AZ1791A003':'Original related'},None,self.ps['token'],self.user)['key'];self.cs=native.definition('AZ1792');self.child=None
 def tearDown(self):
  contexts.discard_session(self.user)
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM interface_test_children WHERE sample_code LIKE %s',[self.tag+'%']);q.execute('DELETE FROM interface_test_parents WHERE sample_code LIKE %s',[self.tag+'%']);q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',['CALL_TEST'])
 def frame(self,table='AZ1791',omit='AZ1791A099'):
  frame=copy.deepcopy(frames.definition(table+'MASTER'))
  for screen in frame['screens'].values():screen['fields']=[f for f in screen['fields'] if f['key']!=omit]
  return frame
 def body(self,frame,key):
  data=frames.run(frame,self.user,key,event='open');return {'key':key,'screen':frame['id'],'values':data['values'],'recordKeys':data['recordKeys'],'recordVersions':data['recordVersions'],'metadataToken':frame['cacheToken'],'selectedPanel':data['selectedPanel']}
 def test_hidden_current_field_is_deferred_and_saved(self):
  frame=self.frame();body=self.body(frame,self.parent)
  def method(obj):obj['guide_note']='Server-only note'
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", interface_test_parents)')
  self.assertNotIn('AZ1791A099',result['changes']);self.assertTrue(result['backendDirty']);self.assertNotEqual(native.get('AZ1791',self.parent,self.user)['native']['guide_note'],'Server-only note')
  body['callContext']=result['callContext'];saved=calls.save_frame(frame,self.user,body);self.assertTrue(saved['saved']);self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['guide_note'],'Server-only note')
 def test_hidden_patch_discard_and_context_identity(self):
  frame=self.frame();body=self.body(frame,self.parent)
  def method(obj):obj['guide_note']='Do not save'
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", interface_test_parents)')
  body['callContext']=result['callContext']
  with self.assertRaises(PermissionError):calls.save_frame(frame,{**self.user,'_token_hash':secrets.token_bytes(32)},body)
  contexts.discard(self.user,result['callContext'])
  with self.assertRaises(PermissionError):calls.save_frame(frame,self.user,body)
  body.pop('callContext');calls.save_frame(frame,self.user,body);self.assertNotEqual(native.get('AZ1791',self.parent,self.user)['native']['guide_note'],'Do not save')
 def test_forged_hidden_value_and_stale_record_are_rejected(self):
  frame=self.frame();body=self.body(frame,self.parent);body['values']['AZ1791A099']='forged'
  with self.assertRaises(ValueError):calls.save_frame(frame,self.user,body)
  body['values'].pop('AZ1791A099')
  def method(obj):obj['guide_note']='stale'
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", interface_test_parents)')
  body['callContext']=result['callContext'];native.save('AZ1791',self.parent,{'AZ1791A002':'Concurrent'},body['recordVersions']['AZ1791'],self.ps['token'],self.user)
  with self.assertRaises(native.Conflict):calls.save_frame(frame,self.user,body)
 def test_scalar_arguments_returned_objects_and_protected_fields(self):
  frame=self.frame();body=self.body(frame,self.parent)
  def method(obj,name,count,flag):
   self.assertEqual(name,'Original');self.assertEqual(count,3);self.assertTrue(flag)
   return calls.CallResult(value=7,objects={'interface_test_parents':{'guide_note':'Returned object'}})
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", interface_test_parents, interface_test_parents.name, 3, true)')
  self.assertEqual(result['value'],7);self.assertTrue(result['backendDirty'])
  def forbidden(obj):obj['parent_id']=123456
  with patch.object(calls,'resolve',return_value=forbidden),self.assertRaises(PermissionError):calls.run_call(frame,self.user,body,'call("TEST", interface_test_parents)')
 def test_default_calls_and_missing_calls(self):
  frame=self.frame();body=self.body(frame,self.parent);field=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1791A002');field['default']={'expression':'call("TEST", interface_test_parents, 4)','force':True}
  def method(obj,count):obj['guide_note']='Default hidden';return 'Default '+str(count)
  with patch.object(calls,'resolve',return_value=method):result=calls.evaluate_frame(frame,self.user,{**body,'event':'change'})
  self.assertEqual(result['values']['AZ1791A002'],'Default 4');self.assertTrue(result['backendDirty'])
  with patch.object(calls,'resolve',return_value=None):result=calls.evaluate_frame(frame,self.user,{**body,'event':'change'})
  self.assertEqual(result['values']['AZ1791A002'],'Original')
 def test_related_record_is_written_before_return_current_waits(self):
  self.child=native.save('AZ1792','',{'AZ1792A001':self.tag,'AZ1792A002':'Child','AZ1792N001':int(self.parent)},None,self.cs['token'],self.user)['key'];frame=self.frame('AZ1792','AZ1792A003');body=self.body(frame,self.child)
  self.assertEqual(str(body['recordKeys']['AZ1791']),str(self.parent))
  def method(child,parent):child['notes']='Deferred child';parent['description']='Committed parent'
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", interface_test_children, interface_test_parents)')
  self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['description'],'Committed parent');self.assertNotEqual(native.get('AZ1792',self.child,self.user)['native']['notes'],'Deferred child')
  body['callContext']=result['callContext'];body['recordVersions'].update(result['recordVersions']);calls.save_frame(frame,self.user,body);self.assertEqual(native.get('AZ1792',self.child,self.user)['native']['notes'],'Deferred child')

 def test_before_focus_actions_toolbar_and_missing_calls(self):
  frame=self.frame();body=self.body(frame,self.parent);field=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1791A002');field['beforeCall']={'classId':'','parameters':'call("TEST", interface_test_parents)'};body.update(field=field['id'],event='focus-gained')
  def method(obj):obj['guide_note']='Before focus'
  with patch.object(calls,'resolve',return_value=method):result=calls.focus(frame,self.user,body)
  self.assertTrue(result['backendDirty']);contexts.discard(self.user,result['callContext'])
  with patch.object(calls,'resolve',return_value=None):result=calls.run_call(frame,self.user,body,'call("MISSING", unknown_sql_object)')
  self.assertFalse(result['called']);self.assertEqual(result['changes'],{})
  from erp import frame_commands,toolbar
  row={'key_text':'AZ1791MASTER980000','strings':['']*92,'numbers':['0']*100};row['strings'][11]='ACTION';row['strings'][14]='BACKEND_CALL';row['strings'][21]='call("TEST", interface_test_parents)'
  actions=frame_commands.definition('AZ1791MASTER',self.user,rows=[row],standards={},features={});action=next(a for a in actions if a['id']==row['key_text']);self.assertEqual(action['operation'],'backend');self.assertIsNone(action['reason'])
  tool={'key_text':'AZ1791MASTER90','strings':['']*92,'numbers':['0']*100};tool['strings'][17]=row['strings'][21]
  action=toolbar.frame_actions('AZ1791MASTER',self.user,{}, {'strings':['']*30},[tool],features={})[0];self.assertEqual(action['kind'],'backend-call')
  with patch.object(calls,'resolve',return_value=method):calls.toolbar_call({'table':'AZ1791','browser':'AZ1791MASTER'},{'key':self.parent,'action':action},self.user)
  self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['guide_note'],'Before focus')
 def test_same_class_nested_calls_keep_distinct_arguments(self):
  frame=self.frame();body=self.body(frame,self.parent)
  def method(value):return int(value)*2
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", 2)+call("TEST", 3)')
  self.assertEqual(result['value'],'10')
 def test_imported_hidden_property_uses_standard_writer(self):
  from register_native import Registrar
  from erp import sql_storage
  key=('CALL_HIDDEN_'+uuid.uuid4().hex[:12]).ljust(60)
  try:
   with connect() as db,db.cursor() as q:
    reg=Registrar(q,['AZ1036']);row=reg.record('AZ1036',key);row['strings'][0]=key;row['strings'][1]='Original class';reg.put('AZ1036',row);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
   m.CACHE.clear();ds.invalidate();native.invalidate();sql_storage.refresh()
   frame=copy.deepcopy(frames.definition('AZ1036MASTER'))
   for sm in frame['screens'].values():sm['fields']=[f for f in sm['fields'] if f['key']!='AZ1036A001']
   body=self.body(frame,key)
   def method(obj):obj['javaClassDesc']='Hidden class saved'
   with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", azJavaClass)')
   self.assertEqual(m.records('AZ1036',keys=[key])[0]['strings'][1],'Original class');body['callContext']=result['callContext'];calls.save_frame(frame,self.user,body);self.assertEqual(m.records('AZ1036',keys=[key])[0]['strings'][1],'Hidden class saved')
  finally:
   with connect() as db,db.cursor() as q:q.execute('DELETE FROM azJavaClass WHERE __legacy_key=%s',[key]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
   m.CACHE.clear();ds.invalidate();native.invalidate();sql_storage.refresh()
 def test_related_concurrency_rolls_back_pending_current_changes(self):
  self.child=native.save('AZ1792','',{'AZ1792A001':self.tag,'AZ1792A002':'Child','AZ1792N001':int(self.parent)},None,self.cs['token'],self.user)['key'];frame=self.frame('AZ1792','AZ1792A003');field=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1792A002');field['afterCall']={'classId':'','parameters':'call("MISSING", interface_test_children)'};body=self.body(frame,self.child);opened=calls.evaluate_frame(frame,self.user,{**body,'event':'open'});body['callContext']=opened['callContext']
  native.save('AZ1791',self.parent,{'AZ1791A003':'Concurrent parent'},body['recordVersions']['AZ1791'],self.ps['token'],self.user)
  def method(child,parent):child['notes']='Must roll back';parent['description']='Must not overwrite'
  with patch.object(calls,'resolve',return_value=method),self.assertRaises(native.Conflict):calls.run_call(frame,self.user,body,'call("TEST", interface_test_children, interface_test_parents)')
  self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['description'],'Concurrent parent');self.assertNotEqual(native.get('AZ1792',self.child,self.user)['native']['notes'],'Must roll back');self.assertEqual(contexts.STATES[body['callContext']]['patch'],{})
 def test_array_arguments(self):
  frame=self.frame();body=self.body(frame,self.parent)
  def method(values,multiplier):return len(values)*int(multiplier)
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", ["A", "B"], 3)')
  self.assertEqual(result['value'],6)
 def test_call_default_can_populate_a_noneditable_screen_control(self):
  frame=self.frame();body=self.body(frame,self.parent);field=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1791A002');field['enabled']=False;field['default']={'expression':'"Title " + call("TEST", interface_test_parents)','force':True}
  with patch.object(calls,'resolve',return_value=lambda obj:'Assigned'):result=calls.evaluate_frame(frame,self.user,{**body,'event':'change'})
  self.assertEqual(result['values']['AZ1791A002'],'Title Assigned');body['values'].update(result['values']);body['callContext']=result['callContext'];calls.save_frame(frame,self.user,body);self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['name'],'Title Assigned')

 def test_new_record_dictionary_call_default_and_hidden_save(self):
  frame=self.frame();field=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1791A002');field['default']={'expression':'','legacy':'','dictionary':'call("TEST", interface_test_parents)','force':False};body=self.body(frame,'');body['values']['AZ1791A001']=self.tag+'-new'
  def method(parent):parent['guide_note']='Dictionary hidden';return 'Dictionary name'
  with patch.object(calls,'resolve',return_value=method):result=calls.evaluate_frame(frame,self.user,{**body,'event':'new'})
  self.assertEqual(result['values']['AZ1791A002'],'Dictionary name');body['values'].update(result['values']);body['callContext']=result['callContext'];saved=calls.save_frame(frame,self.user,body);record=native.get('AZ1791',saved['key'],self.user)['native'];self.assertEqual(record['name'],'Dictionary name');self.assertEqual(record['guide_note'],'Dictionary hidden')
 def test_callback_ignores_forged_noneditable_input(self):
  frame=self.frame();body=self.body(frame,self.parent);description=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1791A003');description['enabled']=False;body['values']['AZ1791A003']='FORGED'
  def method(parent):parent['guide_note']=parent['description']
  with patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", interface_test_parents)')
  self.assertEqual(contexts.STATES[result['callContext']]['patch']['AZ1791A099'],'Original related')
 def test_backend_changes_do_not_expose_a_denied_tab(self):
  from erp.security import tabs
  frame=self.frame();body=self.body(frame,self.parent);source=frames.definition('AZ1791MASTER');field=copy.deepcopy(next(f for sm in source['screens'].values() for f in sm['fields'] if f['key']=='AZ1791A099'));field['id']='DENIED_FIELD';sid='AZ1791DENIED';frame['screens'][sid]={'id':sid,'table':'AZ1791','fields':[field]};frame['panels'].append({'id':'DENIED_PANEL','screen':sid,'feature':''});rights=tabs(source,self.user);rights['DENIED_PANEL']={'view':False,'edit':False}
  def method(parent):parent['guide_note']='Private pending value'
  with patch('erp.security.tabs',return_value=rights),patch.object(calls,'resolve',return_value=method):result=calls.run_call(frame,self.user,body,'call("TEST", interface_test_parents)')
  self.assertNotIn('AZ1791A099',result['changes']);self.assertEqual(contexts.STATES[result['callContext']]['patch']['AZ1791A099'],'Private pending value')
