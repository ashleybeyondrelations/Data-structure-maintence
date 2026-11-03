import copy,unittest
from unittest.mock import patch
import test_call_notation as fixtures
from erp import backend_calls as calls,frames,native,call_context as contexts
class ScreenLifecycleTests(unittest.TestCase):
 setUp=fixtures.CallNotationTests.setUp
 tearDown=fixtures.CallNotationTests.tearDown
 frame=fixtures.CallNotationTests.frame
 body=fixtures.CallNotationTests.body
 def hooks(self,frame,**phases):
  frame['screens'][frame['header']]['callHooks']={name.replace('_','-'):{'classId':'','parameters':'call("'+cid+'", interface_test_parents)'} for name,cid in phases.items()}
 def test_initial_and_tab_leave_enter_hooks(self):
  frame=self.frame();self.hooks(frame,initial='I');first=frame['panels'][0];frame['screens'][first['screen']]['callHooks']={'initial':{'parameters':'call("T", interface_test_parents)'},'before-check':{'parameters':'call("L", interface_test_parents)'}};alt='ALT_CONTENT';frame['screens'][alt]={'id':alt,'table':'AZ1791','fields':[],'callHooks':{'initial':{'parameters':'call("A", interface_test_parents)'}}};frame['panels'].append({'id':'ALT_PANEL','screen':alt,'feature':''});body=self.body(frame,self.parent)
  def initial(obj):obj['description']='Initial'
  def tab(obj):obj['guide_note']='First tab'
  def leave(obj):obj['description']='Left tab'
  def alternate(obj):obj['guide_note']='Alternative tab'
  functions={'I':initial,'T':tab,'L':leave,'A':alternate};rights={p['id']:{'view':True,'edit':True} for p in frame['panels']}
  with patch('erp.security.tabs',return_value=rights),patch.object(calls,'resolve',side_effect=lambda cid:functions[cid]):
   opened=calls.evaluate_frame(frame,self.user,{**body,'event':'open'});self.assertEqual(opened['values']['AZ1791A003'],'Initial');body.update(callContext=opened['callContext'],values=opened['values'],selectedPanel='ALT_PANEL');changed=calls.evaluate_frame(frame,self.user,{**body,'event':'repaint'})
  self.assertEqual(changed['values']['AZ1791A003'],'Left tab');self.assertEqual(contexts.STATES[changed['callContext']]['patch']['AZ1791A099'],'Alternative tab');self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['description'],'Original related')
 def test_before_save_and_after_save_pending_change(self):
  frame=self.frame();self.hooks(frame,before_write='B',after_write='A');body=self.body(frame,self.parent);events=[]
  def before(obj):events.append('before');obj['description']='Before write'
  def after(obj):events.append('after');self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['description'],'Before write');obj['guide_note']='After write pending'
  functions={'B':before,'A':after}
  with patch.object(calls,'resolve',side_effect=lambda cid:functions[cid]),patch.object(frames,'definition',return_value=frame):
   saved=calls.save_frame(frame,self.user,body);self.assertTrue(saved['saved']);self.assertEqual(events,['before','after']);self.assertTrue(saved['afterCall']['backendDirty']);self.assertNotEqual(native.get('AZ1791',self.parent,self.user)['native']['guide_note'],'After write pending')
   body=self.body(frame,self.parent);body['callContext']=saved['afterCall']['callContext'];second=calls.save_frame(frame,self.user,body)
  self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['guide_note'],'After write pending');self.assertFalse(second['afterCall']['backendDirty'])
 def test_before_save_error_prevents_write_and_after_save_error_reports_commit(self):
  frame=self.frame();self.hooks(frame,before_write='BAD');body=self.body(frame,self.parent);body['values']['AZ1791A002']='Must not save'
  def fail(obj):raise ValueError('Routine failed')
  with patch.object(calls,'resolve',return_value=fail),self.assertRaises(ValueError):calls.save_frame(frame,self.user,body)
  self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['name'],'Original')
  self.hooks(frame,after_write='BAD');body['values']['AZ1791A002']='Saved before failure'
  with patch.object(calls,'resolve',return_value=fail),patch.object(frames,'definition',return_value=frame):result=calls.save_frame(frame,self.user,body)
  self.assertTrue(result['saved']);self.assertEqual(result['postSaveErrors'],['Routine failed']);self.assertEqual(native.get('AZ1791',self.parent,self.user)['native']['name'],'Saved before failure')
 def test_close_hook_changes_stay_pending_and_can_be_discarded(self):
  frame=self.frame();self.hooks(frame,close='X');body=self.body(frame,self.parent)
  def close(obj):obj['guide_note']='Close pending'
  with patch.object(calls,'resolve',return_value=close):result=calls.run_call(frame,self.user,body,phase='close')
  self.assertTrue(result['backendDirty']);self.assertNotEqual(native.get('AZ1791',self.parent,self.user)['native']['guide_note'],'Close pending');contexts.discard(self.user,result['callContext'])
 def test_missing_lifecycle_methods_are_noops(self):
  frame=self.frame();self.hooks(frame,initial='MISSING',before_write='MISSING',after_write='MISSING',close='MISSING');body=self.body(frame,self.parent)
  with patch.object(calls,'resolve',return_value=None),patch.object(frames,'definition',return_value=frame):
   opened=calls.evaluate_frame(frame,self.user,{**body,'event':'open'});body['callContext']=opened['callContext'];result=calls.save_frame(frame,self.user,body)
  self.assertTrue(result['saved']);self.assertFalse(result['afterCall']['backendDirty']);self.assertNotIn('postSaveErrors',result)
 def test_expression_columns_are_dictionary_backed_and_wide_enough(self):
  from widen_call_parameters import FIELDS
  from erp import dictionary_schema as dictionary
  from erp.db import query
  for table,codes in FIELDS.items():
   spec=dictionary.definition(table)
   for column in spec['columns']:
    if column['code'] not in codes:continue
    actual=query('SELECT CHARACTER_MAXIMUM_LENGTH n FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[spec['sqlName'],column['name']])[0]['n'];self.assertGreaterEqual(actual,1000);self.assertEqual(column['sqlType'],'varchar('+str(actual)+')')
   plan=dictionary.plan(table);self.assertFalse(plan['blocked']);self.assertFalse(plan['steps'])
