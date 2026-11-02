import unittest
from erp import menu_designer as d

def row(id,kind,parent=None,active=True,**kw):
 return dict(node_id=id,node_kind=kind,parent_id=parent,title=id,active=active,sort_order=0,required_group='',feature_id=None,permission_flag=None,disabled_reason=None,target_menu_id=None,browser_module=None,browser_table=None,browser_id=None,parameters=None,**kw)
class MenuDesignerTests(unittest.TestCase):
 def test_studio_required(self):
  with self.assertRaises(PermissionError):d.require({'studio':False})
 def test_scope_stays_with_page_and_nested_groups(self):
  rows=[row('P','page'),row('G','group','P'),row('B','menu','G'),row('OTHER','page','P'),row('OTHERB','browser','OTHER')]
  self.assertEqual({r['node_id'] for r in d.scope(rows,'P')},{'P','G','B'})
 def test_document_preserves_hidden_rows_in_version_but_omits_inactive_group_children(self):
  rows=[row('P','page'),row('H','group','P',False),row('B','browser','H'),row('G','group','P'),row('OPEN','menu','G')]
  doc=d.document('P',rows);self.assertEqual([g['id'] for g in doc['groups']],['P','G']);before=doc['base'];rows[1]['title']='Hidden metadata edit';self.assertNotEqual(d.document('P',rows)['base'],before)
 def test_nested_groups_keep_parent_and_order(self):
  rows=[row('P','page'),row('G','group','P'),row('N','group','G'),row('B','menu','N')];doc=d.document('P',rows);self.assertEqual(doc['groups'][2]['parent'],'G');self.assertEqual(doc['groups'][2]['buttons'][0]['id'],'B')
 def test_captions_and_access_lengths(self):
  self.assertEqual(d.caption('A page'),'A page')
  for value in ['',None,'x'*256]:
   with self.assertRaises(ValueError):d.caption(value)
  with self.assertRaises(ValueError):d.access('x'*33,32,'Security group')
 def test_token_covers_launch_and_permissions_but_not_fetch_order(self):
  rows=[row('P','page'),row('B','menu','P')];before=d.token(rows);self.assertEqual(before,d.token(list(reversed(rows))));rows[1]['required_group']='Z';self.assertNotEqual(before,d.token(rows))
