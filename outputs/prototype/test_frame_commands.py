import unittest
from unittest.mock import patch
from erp import frame_commands as c
def row(id,routine,kind='TOOLBN'):
 s=['']*75;n=['0']*85;s[1]=routine;s[11]=kind;s[14]=routine;return {'key_text':id,'strings':s,'numbers':n}
class FrameCommandTests(unittest.TestCase):
 def commands(self,rows,native=None,**kw):return c.definition('AA9001MASTER',{'group':'Z'},native,rows=rows,standards={},features={},**kw)
 def test_navigation_omitted_and_save_menu_duplicate_deduplicated(self):
  rows=[row('FIRST','FIRST_RECORD'),row('NEXT','NEXT_RECORD'),row('SAVE1','SAVE_RECORD'),row('SAVE2','SAVE_RECORD','MENU_I')]
  actions=self.commands(rows);self.assertEqual(sum(a['operation']=='save' for a in actions),1);self.assertFalse(any(a['routine'] in c.NAVIGATION for a in actions));self.assertEqual(next(a for a in actions if a['operation']=='save')['label'],'Save')
 def test_extra_business_logic_never_silently_runs_only_save(self):
  r=row('SAVE','SAVE_RECORD');r['strings'][20]='SPECIAL SAVE';a=self.commands([r])[0];self.assertIsNotNone(a['reason'])
 def test_feature_and_disabled_buttons_are_guarded(self):
  r=row('SAVE','SAVE_RECORD');r['strings'][26]='FEATURE';self.assertIsNotNone(self.commands([r])[0]['reason']);r['strings'][26]='';r['numbers'][10]='1';self.assertIsNotNone(self.commands([r])[0]['reason'])
 def test_delete_legacy_blocked_but_native_capability_used(self):
  r=row('DELETE','DELETE_RECORD');self.assertIsNotNone(self.commands([r])[0]['reason']);self.assertIsNone(self.commands([r],{'allowDelete':True})[0]['reason'])
 def test_native_fallback_no_navigation_and_capabilities(self):
  actions=self.commands([],{'allowCreate':False,'allowDelete':False});self.assertEqual({a['operation'] for a in actions},{'save','cancel','close'})
 def test_direct_container_reference_can_open_without_java_arguments(self):
  r=row('OPEN','EXTRA');r['strings'][20]='';a=self.commands([r],targets=[{'ownerRecord':'OPEN','target':{'id':'AA9001TESTER','tabId':None}}])[0];self.assertEqual(a['operation'],'open');self.assertIsNone(a['reason'])
 def test_unknown_action_and_frame_security_rejected_server_side(self):
  frame={'id':'AA9001MASTER','securityGroup':'Z'}
  with self.assertRaises(PermissionError):c.authorize(frame,{'group':'A'},'FORGED')
  with patch.object(c,'definition',return_value=[]):
   with self.assertRaises(PermissionError):c.authorize(frame,{'group':'Z'},'FORGED')
 def test_save_endpoint_checks_operation_and_disabled_metadata(self):
  frame={'id':'AA9001MASTER'};action={'id':'SAVE','operation':'save','reason':None}
  with patch.object(c,'definition',return_value=[action]):
   self.assertEqual(c.require_operation(frame,{'group':'Z'},'save','SAVE'),action)
   with self.assertRaises(PermissionError):c.require_operation(frame,{'group':'Z'},'delete','SAVE')
   action['reason']='Disabled by metadata'
   with self.assertRaises(ValueError):c.require_operation(frame,{'group':'Z'},'save','SAVE')
if __name__=='__main__':unittest.main()
