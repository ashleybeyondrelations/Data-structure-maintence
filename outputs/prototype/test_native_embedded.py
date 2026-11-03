"""Live SQL checks for the shared tab lookup against disposable native records."""
import unittest,uuid
from erp import embedded,frames,native
from install_interface_children import OBJECT

USER={'username':'embedded-test','studio':True,'group':'Z'}

class NativeEmbeddedTests(unittest.TestCase):
 def setUp(self):
  self.created=[]
  self.addCleanup(self.cleanup)
  self.frame=frames.definition('AZ1791MASTER')
  self.parents=[self.create('AZ1791',name='Embedded parent') for _ in range(2)]
  self.children=[self.create('AZ1792',name='Embedded child',parent_id=p) for p in self.parents]
 def create(self,table,**values):
  spec=native.definition(table);fields={c['name']:c['field'] for c in spec['columns']}
  values['sample_code']='EMB-'+uuid.uuid4().hex[:18]
  result=native.save(table,'',{fields[k]:v for k,v in values.items()},None,spec['token'],USER)
  self.created.append((table,result['key']));return result['key']
 def cleanup(self):
  for table,key in reversed(self.created):
   row=native.get(table,key,USER)
   if row:native.save(table,key,{},row['version'],native.definition(table)['token'],USER,'delete')
 def body(self,**extra):return {'object':OBJECT,'key':self.parents[0],**extra}
 def test_browser_only_child_tab_gets_layout(self):
  content=self.frame['screens']['AZ1791CHILDS']
  self.assertEqual(content['fields'],[])
  self.assertEqual(content['embeddedBrowsers'][0]['id'],OBJECT)
  self.assertEqual(content['layout']['mode'],'java-desktop')
 def test_parent_scope_and_metadata_columns(self):
  result=embedded.rows(self.frame,USER,self.body())
  self.assertEqual([r['key'] for r in result['rows']],[self.children[0]])
  self.assertEqual(result['scope'],{'AZ1792N001':self.parents[0]})
  self.assertEqual(len(result['columns']),6)
  self.assertEqual(result['route']['frameActions'][0]['containerKey'],'AZ1792MASTER')
 def test_cross_parent_selection_is_rejected(self):
  plan=embedded.prepare(self.frame,USER,self.body())
  self.assertEqual(embedded.member(plan,self.children[0]),self.children[0])
  with self.assertRaises(PermissionError):embedded.member(plan,self.children[1])
 def test_search_and_pagination_keep_parent_scope(self):
  result=embedded.rows(self.frame,USER,self.body(query='Embedded child'))
  self.assertEqual(result['total'],1)
  self.assertEqual(embedded.rows(self.frame,USER,self.body(offset=25))['rows'],[])
  self.assertEqual(embedded.rows(self.frame,USER,self.body(query='no such child'))['total'],0)
 def test_unsaved_parent_and_forged_key_are_rejected(self):
  with self.assertRaises(embedded.Unavailable):embedded.prepare(self.frame,USER,self.body(key=''))
  with self.assertRaises(embedded.Unavailable):embedded.prepare(self.frame,USER,self.body(values={'AZ1791C000':self.parents[1]}))


 def test_native_child_create_prefills_parent(self):
  from erp import lookup_edit,backend_calls,call_context
  body=self.body();plan=embedded.prepare(self.frame,USER,body)
  action=next(a for a in plan['route']['frameActions'] if a.get('create'))
  self.assertIsNone(action['reason'])
  result=lookup_edit.create(USER,'AZ1792',plan['scope'],action['containerKey']);frame=frames.definition(action['containerKey'])
  try:
   data=backend_calls.evaluate_frame(frame,USER,{'key':'','values':{},'event':'new','callContext':result['action']['callContext']})
   self.assertEqual(str(data['values']['AZ1792N001']),self.parents[0])
  finally:call_context.discard(USER,result['action']['callContext'])

if __name__=='__main__':unittest.main()
