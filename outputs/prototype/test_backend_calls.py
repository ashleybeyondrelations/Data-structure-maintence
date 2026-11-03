import unittest
from unittest.mock import patch
from backend_methods.field_metadata import validateFieldMeta
from erp import backend_calls as calls,frames,metadata as m
USER={'username':'BACKEND_TEST','studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
class BackendCallTests(unittest.TestCase):
 def test_invalid_action_input_does_not_allocate_a_context(self):
  from erp import call_context
  with patch.object(call_context,'acquire') as acquire:
   for value in [[],['bad'],'',0,False]:
    with self.assertRaisesRegex(ValueError,'must be an object'):calls.run_call({},USER,{'callInput':value})
   acquire.assert_not_called()
 def test_new_camel_case_and_existing_preserved(self):
  for desc,expected in [('Customer shipping address','customerShippingAddress'),('SQL Name','sqlName'),('AlreadyCamelCase','alreadyCamelCase'),('123 example','field123Example')]:
   obj=calls.RecordObject({'fieldDesc':desc,'sqlName':''},True);validateFieldMeta(obj);self.assertEqual(obj['sqlName'],expected)
  for new,name in [(False,''),(False,'existing'),(True,'manualName')]:
   obj=calls.RecordObject({'fieldDesc':'Some change','sqlName':name},new);validateFieldMeta(obj);self.assertEqual(obj['sqlName'],name)
 def test_missing_or_outside_code_is_ignored(self):
  for path,method in [('os','system'),('backend_methods.no_such_file','missing'),('backend_methods.field_metadata','missing'),('backend_methods.field_metadata','__dict__')]:
   s=['']*92;s[90:92]=[path,method]
   with patch.object(m,'records',return_value=[{'strings':s}]):self.assertIsNone(calls.resolve('TEST'))
 def test_real_metadata_dispatch_and_generic_return(self):
  frame=frames.definition('AZ1002MASTER');f=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1002A001' and f.get('afterCall'))
  body={'field':f['id'],'key':'','values':{'AZ1002A001':'Invoice billing address'},'recordKeys':{}}
  result=calls.focus(frame,USER,body);self.assertTrue(result['called']);self.assertEqual(result['changes']['AZ1002A003'],'invoiceBillingAddress')
  # Dispatcher returns every modified bound property, rather than hardcoding SQL name.
  def method(obj):obj['sqlName']='anotherName';obj['fieldDesc']='Changed description'
  with patch.object(calls,'resolve',return_value=method):
   result=calls.focus(frame,USER,body);self.assertEqual(result['changes'],{'AZ1002A001':'Changed description','AZ1002A003':'anotherName'})
  existing=next(iter(m.records('AZ1002',prefix='AZ1791')))
  body['key']=existing['key_text'];self.assertEqual(calls.focus(frame,USER,body)['changes'],{})
 def test_new_code_file_and_class_are_discovered_without_generation(self):
  import uuid,sys
  name='probe_'+uuid.uuid4().hex;path=calls.ROOT/(name+'.py');module='backend_methods.'+name
  try:
   path.write_text('class Probe:\n @staticmethod\n def apply(obj):\n  obj["sqlName"]="fromNewCode"\n')
   slots=['']*92;slots[90:92]=[module+'.Probe','apply']
   with patch.object(m,'records',return_value=[{'strings':slots}]):fn=calls.resolve('NEW_CLASS')
   self.assertIsNotNone(fn);obj={};fn(obj);self.assertEqual(obj,{'sqlName':'fromNewCode'})
  finally:
   path.unlink(missing_ok=True);sys.modules.pop(module,None)
 def test_missing_method_does_not_evaluate_or_change_state(self):
  frame=frames.definition('AZ1002MASTER');f=next(f for sm in frame['screens'].values() for f in sm['fields'] if f['key']=='AZ1002A001')
  with patch.object(calls,'resolve',return_value=None),patch.object(frames,'run',side_effect=AssertionError('Must not evaluate')):
   self.assertEqual(calls.focus(frame,USER,{'field':f['id']}),{'called':False,'changes':{}})
