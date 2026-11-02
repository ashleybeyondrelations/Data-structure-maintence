"""The text layout editor uses ordinary frames, scoped child lookups and beans."""
import unittest
from erp import metadata as m,frames,embedded,beans,native
from erp.db import connect
from install_screen_metadata_editor import CONTAINER,FIELDS,OBJECTS,HEADER,editable
from erp.details_properties import FIELD_GROUPS,OBJECT_GROUPS
USER={'username':'METADATA_EDITOR_TEST','studio':True,'group':'Z','company':'TEST','location':'MASTER','fileSystem':'CUBE','menuFlags':{},'menuAccess':True}
class ScreenMetadataEditorTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  if not m.records('AZ1039',keys=[CONTAINER]):raise unittest.SkipTest('Install the metadata editor before this integration suite.')
  native.begin_request();cls.frame=frames.definition(CONTAINER)
 def test_standard_frame_exposes_both_child_tables_and_java_properties(self):
  f=self.frame;self.assertEqual(f['securityGroup'],'Z')
  self.assertEqual([p['label'] for p in f['panels']],['Fields']+[title for suffix,title in FIELD_GROUPS]+['Objects']+[title for suffix,title in OBJECT_GROUPS]+['Screen properties'])
  exposed={x['key'] for screen in f['screens'].values() for x in screen['fields'] if not x['ignored']}
  self.assertTrue({'AZ1333N061','AZ1333A050','AZ1333A055','AZ1333N027','AZ1333A043','AZ1333A044'}.issubset(exposed))
  for sid,table in [(FIELDS,'AZ1333'),(OBJECTS,'AZ1633')]:
   self.assertEqual({x['key'] for screen in f['screens'].values() for x in screen['fields'] if x['table']==table and x['key'][6:7] in ['A','N'] and not x['ignored']},{table+c['code'] for c in editable(table)})
 def test_boolean_properties_use_boolean_controls(self):
  boolean_fields={r['key_text'] for table in ['AZ1033','AZ1333','AZ1633'] for r in m.records('AZ1002',prefix=table) if r['strings'][16].strip()=='BOOLEAN'}
  for screen in self.frame['screens'].values():
   for field in screen['fields']:
    if field['key'] in boolean_fields:self.assertIn(field['ui']['kind'],['boolean','radio'])
 def test_absolute_positions_are_display_only_and_grid_is_editable(self):
  for table in ['AZ1333','AZ1633']:
   controls={f['key'][6:]:f for screen in self.frame['screens'].values() for f in screen['fields'] if f['table']==table and not f['ignored']}
   self.assertFalse(controls['N090']['enabled']);self.assertFalse(controls['N091']['enabled']);self.assertFalse(controls['N096']['enabled'])
   self.assertTrue(controls['N002']['enabled']);self.assertEqual(controls['N002']['ui']['kind'],'integer')
 def test_child_lists_scope_and_selection_use_shared_runtime(self):
  f=self.frame;r=frames.run(f,USER,HEADER)
  for sid,table in [(FIELDS,'AZ1333'),(OBJECTS,'AZ1633')]:
   with self.subTest(table=table):
    obj=f['screens'][sid]['embeddedBrowsers'][0];panel=next(p['id'] for p in f['panels'] if p['screen']==sid)
    # WFLDS has its own browser object, while WHEAD has its own controls.
    parent=HEADER if table=='AZ1333' else FIELDS
    body={'object':obj['id'],'key':parent,'selectedPanel':panel}
    result=embedded.rows(f,USER,body)
    self.assertTrue(result['rows']);self.assertTrue(all(x['key'].startswith(parent.ljust(12)) for x in result['rows']))
    child=result['rows'][0]['key'];state=frames.run(f,USER,parent,selected=panel,_selected_records={table:child})
    self.assertEqual(state['recordKeys'][table],child)
    self.assertEqual(str(state['values'][table+'A001']).strip(),m.records(table,keys=[child])[0]['strings'][1].strip())
    with self.assertRaises(PermissionError):embedded.member(embedded.prepare(f,USER,body),'AA9001MASTER001000')
 def test_standard_writer_only_changes_requested_property_and_rejects_stale_version(self):
  for table,key,code,new in [('AZ1333',HEADER.ljust(12)+'000100','N027','15'),('AZ1633',FIELDS.ljust(12)+'001000','N001','134')]:
   with self.subTest(table=table):
    plan=beans.definition(table);original=beans.read(plan,key);expected=beans.version(original)
    with connect() as db,db.cursor() as q:
     db.begin()
     try:
      beans.write(plan,key,{code:new},expected,q)
      after=beans.read(plan,key,q)
      self.assertEqual(str(after['numbers'][int(code[1:])]),new)
      self.assertEqual(after['strings'],original['strings'])
      for i,v in enumerate(original['numbers']):
       if i!=int(code[1:]):self.assertEqual(after['numbers'][i],v)
      with self.assertRaises(native.Conflict):beans.write(plan,key,{code:new},expected,q)
     finally:db.rollback()
    self.assertEqual(beans.version(beans.read(plan,key)),expected)
