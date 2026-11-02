import unittest
from unittest.mock import patch
from erp import metadata as m,dictionary_schema as ds,beans,browser_tools,frames
from erp.db import query,connect
from erp.toolbar_tabs import FIELD,SHARED_TOOLBAR,category
from erp.toolbar import frame_actions,resolve_launch
USER={'username':'TAB_TEST','studio':True,'group':'Z'}
class ToolbarTabTests(unittest.TestCase):
 def test_dictionary_native_storage_and_backfill(self):
  row=m.records('AZ1002',keys=[FIELD])[0];self.assertEqual(row['strings'][3],'toolTab');self.assertEqual(row['strings'][12],'TOOLBAR')
  self.assertTrue(ds.plan('AZ1312')['matches'])
  counts={r['toolTab']:r['n'] for r in query('SELECT toolTab,COUNT(*) n FROM azToolbarTool GROUP BY toolTab')}
  self.assertEqual(counts['STUDIO'],2);self.assertGreater(counts['TOOLBAR'],100);self.assertEqual(set(counts),{'TOOLBAR','STUDIO'})
  tools=m.records('AZ1312',prefix=SHARED_TOOLBAR);self.assertEqual(len(tools),2);self.assertTrue(all(category(r)=='STUDIO' for r in tools))
 def test_standard_editors_expose_tool_tab(self):
  for sid in ['AZ1312MASTER','AZ1312ADMINS']:
   definition=frames.definition(sid);controls=[f for screen in definition['screens'].values() for f in screen['fields'] if f['key']==FIELD and not f['ignored']]
   self.assertEqual(len(controls),1);self.assertTrue(controls[0]['enabled'])
 def test_category_filters_actions_and_unauthorized_launch(self):
  tools=m.records('AZ1312',prefix=SHARED_TOOLBAR);header={'strings':['']*40,'numbers':['0']*30}
  self.assertEqual(frame_actions('AZ1312MASTER',USER,{},header=header,tools=tools),[])
  actions=frame_actions('AZ1312MASTER',USER,{},header=header,tools=tools,tool_tab='STUDIO');self.assertEqual(len(actions),2)
  with self.assertRaises(PermissionError):resolve_launch({'table':'AZ1312','frameActions':[],'studioActions':actions},actions[0]['id'],['x'],{'group':'X','studio':False})
 def test_standard_writer_edits_category_only(self):
  key=SHARED_TOOLBAR+'01';plan=beans.definition('AZ1312');before=beans.read(plan,key)
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    beans.write(plan,key,{'A090':'TOOLBAR'},beans.version(before),q);after=beans.read(plan,key,q)
    self.assertEqual(after['strings'][90],'TOOLBAR');self.assertEqual(after['strings'][:90],before['strings'][:90]);self.assertEqual(after['numbers'],before['numbers'])
   finally:db.rollback()
 def test_shared_tools_use_tool_records_and_labels(self):
  with patch('erp.browser_tools.allowed'):
   result=browser_tools.capabilities('AZ1791',USER)
  self.assertEqual({a['toolKey'] for a in result},{SHARED_TOOLBAR+'01',SHARED_TOOLBAR+'02'});self.assertTrue(all(a['tab']=='STUDIO' for a in result))
  self.assertIsNone(browser_tools.capabilities('AZ1791',{'studio':False}))
