from erp.relational_links import toolbar_links
import json,unittest
from unittest.mock import patch
from erp import frames,metadata as m,navigation as nav,menu_generator
from erp.db import query,ROOT
from import_workflow_menus import extract

class LegacyNavigationTests(unittest.TestCase):
 def test_confirmed_legacy_programs_have_enforced_container_links(self):
  report=json.loads((ROOT.parent/'bdk-launch-resolution.json').read_text());self.assertEqual(report['summary']['resolvedActions'],491)
  rows=query("SELECT * FROM "+toolbar_links()+" WHERE origin='bdk_program'")
  recorded={r['toolbar']:r for r in report['resolved']};remaining={r['toolbar_key'] for r in rows};self.assertFalse(remaining-set(recorded))
  # Ordinary Create now uses its Java class as the single target authority.
  # Every historical resolution must still be represented by one of those paths.
  class_targets=set();replaced_targets=set()
  for key in set(recorded)-remaining:
   tool=m.records('AZ1312',keys=[key])[0]
   if key in {'AZ1001MASTER02','AZ1001JAVAED02'}:
    from erp.backend_calls import resolve
    self.assertEqual(tool['strings'][9].strip(),'DATA_MAINTENANCE:UPDATE_TABLE_SCHEMA');self.assertEqual(resolve(tool['strings'][9].strip()).__name__,'updateTableSchema');self.assertEqual(tool['strings'][17].strip(),'call("DATA_MAINTENANCE:UPDATE_TABLE_SCHEMA", azTable)');self.assertTrue(m.records('AZ1039',keys=[recorded[key]['target']]));replaced_targets.add(recorded[key]['target']);continue
   self.assertTrue(float(tool['numbers'][8] or 0));cid=tool['strings'][9].strip();self.assertTrue(cid.startswith('EDIT'))
   cls=m.records('AZ1036',keys=[cid.ljust(60)])[0];target=''.join(v.strip() for v in cls['strings'][2:5]);self.assertEqual(cid,'EDIT'+target);self.assertTrue(m.records('AZ1039',keys=[target]));class_targets.add(target)
  self.assertTrue(all(r['container_key'] and r['legacy_program'] for r in rows))
  row=next(r for r in rows if r['toolbar_key']=='AA9050MASTER04');self.assertEqual(row['container_key'],'AA9050ALLEOP')
  frame=frames.definition(row['container_key']);self.assertEqual(frame['header'],'AA9050ALLEOP');self.assertEqual(frame['kind'],'java_container')
  for key in report['createdContainers']:self.assertTrue(key in class_targets or key in replaced_targets or any(r['container_key']==key for r in rows))
 def test_ambiguous_programs_are_not_assigned_arbitrarily(self):
  report=json.loads((ROOT.parent/'bdk-launch-resolution.json').read_text());self.assertEqual(len(report['unresolved']),26)
  assigned={r['toolbar_key'] for r in query('SELECT toolbar_key FROM toolbar_frame_targets')};self.assertFalse(assigned&{r['toolbar'] for r in report['unresolved']})
 def test_workflow_import_does_not_run_custom_java_actions(self):
  text='''b.setText("Open"); private void bActionPerformed(E e) { INTERPRET.menuBrowser("MF4050MASTER"); } c.setText("Create"); private void cActionPerformed(E e) { saveData(); INTERPRET.menuBrowser("MF4050MASTER"); }'''
  rows=extract(text,'Test');self.assertEqual(rows[0]['kind'],'browser');self.assertEqual(rows[1]['kind'],'unavailable')
 def test_workflow_visibility_requires_features_and_permissions(self):
  from test_unified_menus import fixture
  rows=fixture();rows[-1]['feature_id']='MENU SALES'
  user={'studio':False,'menuAccess':True,'menuFlags':{},'group':'Z'};browser={'strings':['']*30,'numbers':['0']*150}
  _,_,routes=menu_generator.render(rows,user,{'AA9001MASTER':browser},lambda _: {'kind':'browser','table':'AA9001'},{});self.assertFalse(routes)
  _,_,routes=menu_generator.render(rows,user,{'AA9001MASTER':browser},lambda _: {'kind':'browser','table':'AA9001'},{'MENU SALES':True});self.assertTrue(routes)
 def test_bdk_and_workflow_share_routes_without_synthetic_frames(self):
  from erp.auth import legacy_profile
  user={**legacy_profile('PET010'),'studio':True};g=nav.graph(user);self.assertIn('JAVA:Workflow3',g['pages']);self.assertIn('AZ05',g['pages'])
  java=[r for r in g['routes'].values() if r.get('source')=='java'];self.assertTrue(java)
  route=g['routes']['AZ4505'];self.assertEqual(route['browser'],'AZ1033MASTER');self.assertTrue(route['frameActions'])
  self.assertTrue(all(a.get('containerKey') for a in route['frameActions'] if not a.get('reason')))
if __name__=='__main__':unittest.main()
