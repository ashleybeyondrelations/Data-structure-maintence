import copy,json,unittest
from unittest.mock import patch
from erp import app_surfaces as a,metadata as m

class AppSurfaceTests(unittest.TestCase):
 def test_all_adapters_have_real_containers_panels_and_controls(self):
  definitions=a.surfaces();self.assertEqual(set(definitions),set(a.BINDINGS))
  for spec in definitions.values():
   frame=m.records('AZ1039',keys=[spec['frame']])[0]
   self.assertEqual(spec['panel'],spec['frame'][:6]+frame['strings'][15].strip())
   self.assertTrue(m.records('AZ1033',keys=[spec['panel']]))
   self.assertEqual(len(spec['buttons']),len(next(v for v in a.BINDINGS.values() if v['frame']==spec['frame'])['buttons']))
   for domid,control in spec['buttons'].items():
    row=m.records('AZ1339',keys=[control['id']])[0]
    self.assertEqual(row['strings'][1].strip(),domid,'A DOM action borrowed a different SQL control identity.')
 def test_app_surface_panels_are_not_orphaned(self):
  refs={r['key_text'][:6]+r['strings'][15].strip() for r in m.records('AZ1039') if r['strings'][15].strip()}
  refs.update(''.join(x.strip() for x in r['strings'][11:14]) for r in m.records('AZ1439'))
  # Reusable content frames may intentionally outlive a container (or wait to
  # be attached). Application-owned surfaces must always have their owner.
  self.assertEqual({v['panel'] for v in a.surfaces().values()}-refs,set())
 def test_public_login_is_allowlisted_and_uses_current_metadata(self):
  original=m.records
  def modified(table,**kwargs):
   self.assertIn(table,['AZ1039','AZ1333','AZ1339','AZ1036','MF4500','AZ1633'])
   rows=copy.deepcopy(original(table,**kwargs))
   for r in rows:
    if table=='AZ1333':
     r['strings'][25]='PRIVATE DEFAULT';r['strings'][43]='PRIVATE HOOK'
     if r['strings'][4].strip()=='C000':r['strings'][8]='Employee code';r['numbers'][1]='25';r['numbers'][90]='200';r['numbers'][96]='1'
    if table=='AZ1339' and r['strings'][14].strip()=='LOGIN':r['strings'][2]='Enter workspace'
   return rows
  with patch.object(m,'records',side_effect=modified):definition=a.login()
  self.assertEqual(definition['frame'],'HR7020LOGTMP');self.assertEqual(definition['panel'],'HR7020TMPSEC')
  username=next(f for f in definition['fields'] if f['role']=='username')
  self.assertEqual(username['label'],'Employee code');self.assertEqual(username['placement']['data']['x'],200)
  self.assertEqual(definition['submit']['label'],'Enter workspace')
  self.assertEqual({f['role'] for f in definition['fields']},{'username','password','site','location','remember','group'})
  self.assertEqual(definition['objects'],['hrPerson'])
  self.assertEqual(definition['submit']['classId'],'USER_SEC LOGIN')
  self.assertNotIn('PRIVATE',json.dumps(definition));self.assertNotIn('default',json.dumps(definition))
if __name__=='__main__':unittest.main()
