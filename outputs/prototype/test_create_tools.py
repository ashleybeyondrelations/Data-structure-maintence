import unittest
from unittest.mock import patch
from erp import metadata as m,frames,record_creation,toolbar,navigation
from erp.db import query
from install_create_tools import plan
USER={'username':'CREATE_TEST','studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
class CreateToolsTests(unittest.TestCase):
 def test_all_active_bdk_toolbars_have_real_create_metadata(self):
  report=plan();self.assertGreater(report['toolbarCount'],1000);self.assertFalse(any(r['added'] for r in report['toolChanges']))
  tools={r['key_text']:r for r in m.records('AZ1312')};classes,_=record_creation.registry(m.epoch())
  for item in report['toolChanges']:
   row=tools[item['key']];self.assertEqual(row['strings'][0],row['key_text']);self.assertEqual(row['strings'][9].strip(),item['classId']);self.assertEqual(classes[item['classId']]['target'],item['target'])
   self.assertEqual(row['strings'][90],'TOOLBAR');self.assertTrue(all(float(row['numbers'][i] or 0) for i in [8,9,10]))
  self.assertEqual(report['missingEditors'],[{'toolbar':'AZ9999MASTER','editor':'AZ9999MASTER','reason':'No editor container exists; Create remains visibly unavailable.'}])
 def test_real_class_launch_is_blank_and_does_not_insert(self):
  graph=navigation.graph(USER)
  for table,sql in [('AZ1791','interface_test_parents'),('AZ1033','azScreenForm')]:
   route=next(r for r in graph['routes'].values() if r.get('kind')=='browser' and r['table']==table and any(a.get('recordOperation')=='new' and not a['reason'] for a in r['frameActions']))
   action=next(a for a in route['frameActions'] if a.get('recordOperation')=='new' and not a['reason']);self.assertFalse(action['id'].endswith(':create'));self.assertTrue(action['classId'].startswith('EDIT'))
   count=query('SELECT COUNT(*) n FROM '+sql)[0]['n'];launch=toolbar.resolve_launch(route,action['id'],['ignored-selection'],USER);self.assertEqual(launch['key'],'')
   state=frames.run(frames.definition(action['containerKey']),USER,'',event='new');self.assertFalse(state['recordKeys'].get(table));self.assertFalse(state['recordVersions'].get(table));self.assertEqual(query('SELECT COUNT(*) n FROM '+sql)[0]['n'],count)
 def test_missing_class_or_editor_is_disabled(self):
  row={'strings':['']*91,'numbers':['0']*30};row['numbers'][8]='1';row['strings'][9]='EDITZZ9999MASTER'
  with patch('erp.record_creation.registry',return_value=({},{})):
   self.assertIn('not registered',record_creation.action('ZZ9999MASTER',row,USER)['reason'])
  row['strings'][9]='EDITAZ9999MASTER';action=record_creation.action('AZ9999MASTER',row,USER);self.assertIn('not been built',action['reason'])
 def test_specialized_java_creation_commands_are_preserved(self):
  for item in plan()['specializedJavaActions']:
   row=m.records('AZ1312',keys=[item['tool']])[0];self.assertEqual(row['strings'][9].strip(),item['classId']);self.assertFalse(item['classId'].startswith('WEB:'))
