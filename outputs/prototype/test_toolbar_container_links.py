from erp.relational_links import toolbar_links
import json,unittest
from unittest.mock import patch
import pymysql
from erp.db import query,connect,ROOT
from erp import frames,metadata as m
from erp.toolbar import frame_actions

class ToolbarContainerTests(unittest.TestCase):
 def test_toolbar_migration_preserves_recorded_wrapper(self):
  report=json.loads((ROOT.parent/'toolbar-container-links.json').read_text())
  self.assertEqual([r['container'] for r in report['createdWrappers']],['AR2040FORM01'])
  self.assertTrue(query('SELECT 1 FROM '+toolbar_links()+' WHERE container_key=%s',('AR2040FORM01',)))
  frame=frames.definition('AR2040FORM01');self.assertEqual(frame['kind'],'java_container');self.assertEqual(frame['header'],'AR2040FORM01')
  # Other migrations may add legitimate containers; this report owns only its wrapper.
  self.assertTrue({r['container'] for r in report['createdWrappers']} <= {r['key_text'] for r in m.records('AZ1039')})
 def test_direct_relation_uses_native_container_key(self):
  rows=query('SELECT * FROM '+toolbar_links());self.assertGreater(len(rows),2000)
  self.assertFalse(query('SELECT 1 FROM toolbar_frame_targets f JOIN azToolbarTool t ON t.__legacy_key=f.toolbar_key JOIN azJavaClass c ON TRIM(c.__legacy_key)=TRIM(t.javaClass) WHERE t.isCreate<>0 AND c.javaFrameId IS NOT NULL LIMIT 1'))
  self.assertTrue(all(r['frame_id']==r['container_key'] for r in rows if r['container_key']))
 def test_fk_rejects_nonexistent_container(self):
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    with self.assertRaises(pymysql.IntegrityError):q.execute("UPDATE toolbar_frame_targets SET container_module='ZZ',container_table=9999,container_id='NOPE' WHERE toolbar_key='AA9001MASTER01'")
   finally:db.rollback()
 def test_missing_container_warns_before_launch(self):
  browser={'strings':['']*30};tool={'key_text':'AA9001MASTER01','strings':['']*75,'numbers':['0']*30}
  refs={tool['key_text']:{'frame_id':'AA9001MISS01','tab_id':None,'container_key':None}}
  with patch('erp.toolbar.allowed',return_value=True):
   action=frame_actions('AA9001MASTER',{'group':'Z'},refs,browser,[tool])[0]
  self.assertNotIn('target',action);self.assertIsNone(action['containerKey']);self.assertIn('not been built',action['reason'])
if __name__=='__main__':unittest.main()
