"""Contextual field lookups must retain their owning composite-key prefix."""
import copy,unittest
from unittest.mock import patch
from erp import frames,field_lookup as lookup,native
USER={'username':'LOOKUP_TEST','group':'Z','studio':True}
class FieldLookupTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  cls.frame=frames.definition('AZ1018MASTER');v=frames.run(cls.frame,USER,'AZ1018MASTER')
  cls.field=next(f for s in cls.frame['screens'].values() for f in s['fields'] if f['key']=='AZ1018A004')
  cls.body={'screen':cls.frame['id'],'field':cls.field['id'],'key':'AZ1018MASTER','metadataToken':cls.frame['cacheToken'],'values':v['values'],'recordKeys':v['recordKeys'],'selectedPanel':v['selectedPanel']}
 def test_search_pagination_and_protected_parent_values(self):
  for search,offset in [('',0),('MASTER',0),('',25)]:
   body=copy.deepcopy(self.body);body.update(search=search,offset=offset);body['values'].update(AZ1018C000='AR',AZ1018C001='2010')
   result=lookup.rows(USER,body)
   self.assertTrue(result['total']>0)
   self.assertTrue(all(r['keyParts']['C000']=='AZ' and r['keyParts']['C001']=='1018' for r in result['rows']))
   self.assertEqual([s['value'] for s in result['parentScope']],['AZ','1018'])
 def test_cross_parent_edit_rejected(self):
  with self.assertRaisesRegex(PermissionError,'outside'):lookup.edit(USER,{**self.body,'selectedKey':'AR2010MASTER'})
 def test_stale_metadata_and_unrelated_field_rejected(self):
  with self.assertRaises(native.Conflict):lookup.rows(USER,{**self.body,'metadataToken':'stale'})
  with self.assertRaises(PermissionError):lookup.rows(USER,{**self.body,'field':'arbitrary'})
 def test_incomplete_mapping_fails_closed(self):
  frame=copy.deepcopy(self.frame)
  f=next(f for s in frame['screens'].values() for f in s['fields'] if f['id']==self.field['id']);f['lookup']['components']=f['lookup']['components'][1:]
  with patch.object(frames,'definition',return_value=frame),self.assertRaisesRegex(ValueError,'complete parent-key'):lookup.rows(USER,self.body)
 def test_missing_parent_fails_closed(self):
  body=copy.deepcopy(self.body);body.update(key='',recordKeys={});body['values']['AZ1018C001']=''
  with self.assertRaisesRegex(ValueError,'parent field'):lookup.rows(USER,body)
 def test_foreign_settings_have_one_active_control(self):
  for name in ['MASTER','CREATE','ADMINS','W00001']:
   frame=frames.definition('AZ1002'+name)
   self.assertIn('AZ1002SFORGN',frame['screens'])
   for code in ['A017','A018','A015','A020','A021','A022','A023']:
    controls=[f for s in frame['screens'].values() for f in s['fields'] if f['key']=='AZ1002'+code and not f['ignored']]
    self.assertEqual(len(controls),1);self.assertTrue(controls[0]['id'].startswith('AZ1002SFORGN'))
 def test_popup_create_inherits_only_parent_keys_and_leaves_final_key_blank(self):
  from erp import backend_calls,call_context
  result=lookup.create(USER,self.body);frame=frames.definition(result['action']['containerKey'])
  try:
   state=backend_calls.evaluate_frame(frame,USER,{'key':'','event':'new','values':{},'callContext':result['action']['callContext']})
   self.assertEqual(state['values']['AZ1004C000'],'AZ');self.assertEqual(state['values']['AZ1004C001'],'1018');self.assertFalse(state['values']['AZ1004C002'])
  finally:call_context.discard(USER,result['action']['callContext'])
if __name__=='__main__':unittest.main()
