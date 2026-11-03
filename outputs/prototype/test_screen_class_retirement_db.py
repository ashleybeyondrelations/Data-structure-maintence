import json,unittest
from unittest.mock import patch
from erp import metadata as m
from erp.db import query,ROOT
from erp.screen_links import resolve,compatibility_columns
class ScreenClassRetirementTests(unittest.TestCase):
 def test_custom_browser_and_registered_web_handlers_remain(self):
  from erp.studio_actions import ACTIONS,MODULE
  from erp.menu_callers import CALLERS
  from erp.browser_tools import ACTIONS as BROWSER_ACTIONS,MODULE as BROWSER_MODULE
  rows=m.records('AZ1036');legacy=[r for r in rows if not r['key_text'].strip().startswith('WEB:')];web={r['key_text'].strip():r for r in rows if r['key_text'].strip().startswith('WEB:')}
  self.assertEqual(len([r for r in legacy if not r['strings'][4].strip() and not (len(r['strings'])>90 and r['strings'][90].strip())]),1101);self.assertEqual(set(web),set(ACTIONS)|set(CALLERS)|set(BROWSER_ACTIONS));self.assertTrue(all(not r['strings'][4].strip() or r['key_text'].strip()=='EDIT'+''.join(s.strip() for s in r['strings'][2:5]) for r in rows))
  for key,row in web.items():self.assertEqual((row['strings'][15].strip(),row['strings'][16].strip()),(BROWSER_MODULE if key in BROWSER_ACTIONS else MODULE,{**ACTIONS,**CALLERS,**BROWSER_ACTIONS}[key]['method']))
 def test_native_toolbar_targets_do_not_depend_on_class_records(self):
  self.assertEqual(query('SELECT COUNT(*) n FROM toolbar_frame_targets WHERE legacy_class IS NOT NULL')[0]['n'],0)
  self.assertEqual(query('SELECT COUNT(*) n FROM toolbar_frame_targets WHERE tab_id IS NOT NULL')[0]['n'],0)
  target=resolve('AZ1312A009','AA9001MASTER01');self.assertEqual(target['kind'],'java_container');self.assertEqual(target['id'],'AA9001MASTER');self.assertIsNone(target['tabId'])
  self.assertEqual(m.records('AZ1312',keys=['AA9001MASTER01'])[0]['strings'][9],'')
 def test_other_consumers_keep_typed_targets_and_clear_old_class_pointers(self):
  rows=[]
  for source in query('SELECT DISTINCT source_id FROM direct_screen_links'):
   rows+=query('SELECT l.field_id,r.key_text,r.strings,l.module_id,l.table_id,l.container_id FROM direct_screen_links l JOIN '+m.record_sql(source['source_id'],'r')+' ON r.source_id=l.source_id AND r.key_hash=l.key_hash ORDER BY l.field_id,r.key_text')
  self.assertEqual(len(rows),382)
  for row in rows:
   s=json.loads(row['strings']) if isinstance(row['strings'],str) else row['strings'];self.assertFalse(s[int(row['field_id'][7:])].strip())
  row=rows[0];target=resolve(row['field_id'],row['key_text']);self.assertEqual(target['id'],row['module_id']+row['table_id']+row['container_id'])
 def test_impl_aliases_are_native_container_ids_and_legacy_column_is_derived(self):
  headers=m.records('AZ1039');aliases=[r for r in headers if r['strings'][6].strip()];self.assertEqual(len(aliases),136);self.assertTrue(all(len(r['strings'][6].strip())<=6 for r in aliases));self.assertEqual(m.records('AZ1002',keys=['AZ1039A006'])[0]['strings'][17:19],['',''])
  source=m.source('AZ1039');view=m.sql_table_name(source['table_id']);row=query('SELECT implementationContainerId,javaClassId FROM `'+view+'` WHERE _legacy_key=%s',('MF4050BAR030',))[0];self.assertEqual(row['implementationContainerId'],'PLANER');self.assertEqual(row['javaClassId'],'EDITMF4050PLANER')
 def test_rebuildable_compatibility_expression_matches_live_view(self):
  source=m.source('AZ1039');expression=compatibility_columns('AZ1039',{'implementationContainerId'})[0]
  self.assertEqual(query('SELECT '+expression+' FROM '+m.record_sql(source['id'],'r')+' WHERE r.source_id=%s AND r.key_text=%s',(source['id'],'MF4050BAR030'))[0]['javaClassId'],'EDITMF4050PLANER')
 def test_custom_toolbar_java_class_is_not_truncated_by_retired_tab_fk(self):
  source=m.source('AZ1312');view=m.sql_table_name(source['table_id']);row=query('SELECT javaClass FROM `'+view+'` WHERE _legacy_key=%s',('AP3089MASTER03',))[0];self.assertEqual(row['javaClass'].strip(),'COPY_DATA CLONE_GLOBAL')
if __name__=='__main__':unittest.main()
