import unittest
from unittest.mock import patch
from erp import menu_callers as c,menu_generator,menu_designer as d,metadata as m,native
from erp.db import query
from test_unified_menus import fixture
class MenuCallerTests(unittest.TestCase):
 def test_adapter_requires_registered_matching_class_and_studio(self):
  strings=['']*20;strings[15]=c.MODULE;strings[16]='menuEdit';row={'key_text':'WEB:MENU:EDIT'.ljust(60),'strings':strings}
  with patch.object(c.m,'records',return_value=[row]):
   self.assertEqual(c.resolve('WEB:MENU:EDIT',{'studio':True})['studioOperation'],'menu-edit')
   with self.assertRaises(PermissionError):c.resolve('WEB:MENU:EDIT',{'studio':False})
   with self.assertRaises(ValueError):c.resolve('java.lang.Runtime',{'studio':True})
   strings[16]='arbitraryCode'
   with self.assertRaises(ValueError):c.resolve('WEB:MENU:EDIT',{'studio':True})
  with patch.object(c.m,'records',return_value=[]):
   with self.assertRaises(ValueError):c.resolve('WEB:MENU:EDIT',{'studio':True})
 def test_caller_does_not_need_browser_definition(self):
  rows=fixture();rows[-1].update(node_kind='caller',caller_class='WEB:MENU:EDIT',browser_key=None)
  def launch(key):return {'kind':'caller','classId':key}
  _,pages,routes=menu_generator.render(rows,{'studio':True,'group':'Z'},{},lambda *args:self.fail('Browser resolver called'),{},caller_route=launch)
  self.assertEqual(routes['B']['classId'],'WEB:MENU:EDIT');self.assertEqual(pages['ROOT']['items'][0]['declaredKind'],'caller')
  _,pages,routes=menu_generator.render(rows,{'studio':True,'group':'Z'},{},None,{})
  self.assertFalse(routes);self.assertEqual(pages['ROOT']['items'][0]['kind'],'unavailable')
 def test_installed_editor_links_use_native_class_field(self):
  from install_menu_callers import LINKS
  for node,key in LINKS.items():
   row=query('SELECT * FROM app_menu_nodes WHERE node_id=%s',[node])[0]
   self.assertEqual(row['node_kind'],'caller');self.assertEqual(row['caller_class'],key)
   self.assertTrue(all(row[name] is None for name in ['browser_module','browser_table','browser_id','container_module','container_table','container_id']))
   doc=d.document(row['parent_id']);button=next(b for g in doc['groups'] for b in g['buttons'] if b['id']==node)
   self.assertEqual(button['target'],key);self.assertNotIn('editor',button['parameters'])
  self.assertEqual(next(c['name'] for c in native.definition('AZ1790')['columns'] if c['code']=='A019'),'caller_class')
  self.assertTrue(m.records('AZ1002',keys=['AZ1790A019']))

 def test_authoring_saves_and_changes_caller_without_browser_columns(self):
  user={'studio':True,'group':'Z'};key=None
  page={'id':'new:caller-test','title':'Caller regression','new':True,'requiredGroup':'Z','groups':[{'id':'new:caller-test','direct':True,'buttons':[{'id':'new:caller-button','title':'Caller','kind':'caller','target':'WEB:MENU:EDIT','requiredGroup':'Z','feature':'','permission':'','disabledReason':''}]}]}
  try:
   result=d.save(user,{'pages':[page]});key=result['ids'][page['id']]
   doc=d.document(key);button=doc['groups'][0]['buttons'][0];button['target']='WEB:LAYOUT:CATALOG';d.save(user,{'pages':[doc]})
   row=query('SELECT * FROM app_menu_nodes WHERE parent_id=%s',[key])[0]
   self.assertEqual(row['caller_class'],'WEB:LAYOUT:CATALOG');self.assertIsNone(row['browser_id'])
   doc=d.document(key);doc['groups'][0]['buttons'][0]['target']='arbitrary.Class'
   with self.assertRaises(ValueError):d.save(user,{'pages':[doc]})
  finally:
   if key:
    from erp.db import connect
    with connect() as db,db.cursor() as q:
     q.execute('DELETE FROM app_menu_nodes WHERE parent_id=%s',[key]);q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',[key])
