import unittest
from unittest.mock import patch
from erp.toolbar import converted_target,frame_actions,primary_edit,default_action,resolve_launch

def row(key):return {'key_text':key,'strings':['']*75,'numbers':['0']*30}
class ToolbarTests(unittest.TestCase):
 def test_delete_toolbar_accepts_multiple_selected_rows_but_clone_requires_one(self):
  delete={'id':'DELETE','kind':'browser-tool','create':False,'requiresSelection':True,'selection':'multiple'}
  clone={**delete,'id':'CLONE','selection':'single'};route={'id':'ROUTE','table':'AZ1791','frameActions':[delete,clone]}
  with patch('erp.native.table_definition',return_value=True),patch('erp.native.get',return_value={'key':'1'}):
   self.assertEqual(resolve_launch(route,'DELETE',['1','2'],{})['selectedKeys'],['1','2'])
   with self.assertRaises(ValueError):resolve_launch(route,'DELETE',[],{})
   with self.assertRaises(ValueError):resolve_launch(route,'CLONE',['1','2'],{})
 def test_default_99_overrides_01_even_if_create(self):
  a=[{'id':'AA9001MASTER01','create':False},{'id':'AA9001MASTER99','create':True}]
  self.assertIs(default_action(a),a[1])
 def test_unmapped_actions_visible_and_features_checked(self):
  browser=row('AA9001MASTER');tool=row('AA9001MASTER02');tool['strings'][6]='FEATURE'
  self.assertEqual(frame_actions(browser['key_text'],{'group':'Z'},{},header=browser,tools=[tool],features={}),[])
  action=frame_actions(browser['key_text'],{'group':'Z'},{},header=browser,tools=[tool],features={'FEATURE':True})[0]
  self.assertEqual(action['kind'],'unavailable');self.assertTrue(action['requiresSelection']);self.assertEqual(action['shortcut'],'F2')
 def test_java_copy_lookup_flag_does_not_turn_create_into_clone(self):
  browser=row('AA9001MASTER');tool=row('AA9001MASTER02');tool['numbers'][8]='1';tool['strings'][9]='EDITAA9001MASTER'
  registry=({'EDITAA9001MASTER':{'target':'AA9001MASTER'}},{'AA9001MASTER':{'key':'AA9001MASTER','group':'','hidden':False}})
  with patch('erp.record_creation.registry',return_value=registry),patch('erp.record_creation.ds.definition',return_value={'role':'application','adapter':'record'}):
   for flag in ['0','1']:
    tool['numbers'][10]=flag;new=frame_actions(browser['key_text'],{'group':'Z'},{},header=browser,tools=[tool])[0]
    self.assertFalse(new['copyOnCreate']);self.assertFalse(new['requiresSelection']);self.assertIsNone(new['reason']);self.assertEqual(new['recordOperation'],'new');self.assertEqual(new['offerCopyLookupInJava'],flag=='0')
 def test_dispatch_rejects_forged_action_ambiguous_and_deleted_selection(self):
  action={'id':'EDIT','create':False,'requiresSelection':True,'containerKey':'AA9001MASTER'};route={'id':'ROUTE','table':'AA9001','frameActions':[action]}
  with self.assertRaises(PermissionError):resolve_launch(route,'FORGED',[],{})
  for keys in [[],['A','B']]:
   with self.assertRaises(ValueError):resolve_launch(route,'EDIT',keys,{})
  with patch('erp.native.table_definition',return_value=None),patch('erp.toolbar.m.records',return_value=[]):
   with self.assertRaises(ValueError):resolve_launch(route,'EDIT',['DELETED'],{})
  with patch('erp.native.table_definition',return_value=None),patch('erp.toolbar.m.records',return_value=[row('A')]):
   self.assertEqual(resolve_launch(route,'EDIT',['A'],{})['key'],'A')
 def test_import_frame_only_and_preserve_tab(self):
  tool=row('AA9001MASTER01');c=row('EDITAA9001MASTER');c['strings'][0]=c['key_text'];c['strings'][2:6]=['AA','9001','MASTER','001000']
  target=converted_target(tool,c);self.assertEqual(target['screen'],'AA9001MASTER');self.assertEqual(target['tab'],1000)
  c['strings'][4]='';self.assertIsNone(converted_target(tool,c))
 def test_runtime_direct_target_needs_no_class_record(self):
  browser=row('AA9001MASTER');browser['strings'][27]='MASTER';tool=row('AA9001MASTER01');tool['strings'][2]='Edit';tool['strings'][9]='CLASS_NO_LONGER_EXISTS'
  def records(table,**kw):
   self.assertNotEqual(table,'AZ1036');return [browser] if table=='AZ1018' else [tool]
  refs={tool['key_text']:{'frame_id':'AA9001MASTER','tab_id':''}}
  with patch('erp.toolbar.m.records',side_effect=records),patch('erp.toolbar.allowed',return_value=True):
   action=primary_edit(frame_actions(browser['key_text'],{'group':'Z'},refs));self.assertEqual(action['screen'],'AA9001MASTER');self.assertIsNone(action['reason'])
 def test_java_clone_class_uses_shared_studio_adapter(self):
  browser=row('AA9001MASTER');tool=row('AA9001MASTER02');tool['strings'][9]='JAVA_CLONE';tool['numbers'][8]='1'
  handler=row('JAVA_CLONE');handler['strings'][15]='rise.COPY_DATA';handler['strings'][16]='CLONE_GLOBAL'
  with patch('erp.browser_tools.class_registry',return_value={'JAVA_CLONE':handler}):
   action=frame_actions(browser['key_text'],{'group':'Z','studio':True},{},header=browser,tools=[tool])[0]
   self.assertEqual(action['kind'],'browser-tool');self.assertEqual(action['studioOperation'],'clone');self.assertFalse(action['create']);self.assertTrue(action['requiresSelection']);self.assertIsNone(action['reason'])
   denied=frame_actions(browser['key_text'],{'group':'X','studio':False},{},header=browser,tools=[tool])[0];self.assertTrue(denied['reason'])
 def test_primary_edit_does_not_choose_create_action(self):
  self.assertIsNone(primary_edit([{'id':'AA9001MASTER01','create':True}]))
 def test_custom_argument_and_related_key_actions_are_guarded(self):
  browser=row('AA9001MASTER');tool=row('AA9001MASTER01');tool['strings'][17]='this.customArgument()'
  with patch('erp.toolbar.m.records',side_effect=lambda table,**kw:[browser] if table=='AZ1018' else [tool]),patch('erp.toolbar.allowed',return_value=True):
   refs={tool['key_text']:{'frame_id':'MF4051MASTER','tab_id':''}}
   self.assertIsNotNone(frame_actions(browser['key_text'],{'group':'Z'},refs)[0]['reason'])
 def test_hidden_tools_not_exposed(self):
  browser=row('AA9001MASTER');tool=row('AA9001MASTER01');tool['numbers'][19]='1'
  with patch('erp.toolbar.m.records',side_effect=lambda table,**kw:[browser] if table=='AZ1018' else [tool]),patch('erp.toolbar.allowed',return_value=True):
   self.assertEqual(frame_actions(browser['key_text'],{'group':'Z'},{tool['key_text']:{'frame_id':'AA9001MASTER','tab_id':''}}),[])
if __name__=='__main__':unittest.main()
