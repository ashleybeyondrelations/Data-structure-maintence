"""Bridge state uses private snapshots, per-path conflict checks and login isolation."""
import concurrent.futures,json,os,tempfile,unittest
from pathlib import Path
from unittest.mock import patch
from erp import bridge,native
class BridgeStoreTests(unittest.TestCase):
 def setUp(self):
  self.directory=tempfile.TemporaryDirectory();self.addCleanup(self.directory.cleanup);self.store=bridge.Store(self.directory.name)
 def update(self,store,who,path,value,base=None,exists=False,content=1):return store.patch(who,content,[{'path':path,'value':value,'base':base,'exists':exists}])
 def test_snapshot_restore_and_private_permissions(self):
  first=self.store.read('ALICE');self.update(self.store,'ALICE',['placements','a'],'data')
  restarted=bridge.Store(self.directory.name);self.assertEqual(restarted.read('ALICE')['state']['placements']['a'],'data');self.assertEqual(restarted.read('ALICE',2)['unchanged'],True)
  file,_=self.store.paths('ALICE');self.assertEqual(file.stat().st_mode&0o777,0o600);self.assertEqual(Path(self.directory.name).stat().st_mode&0o777,0o700);self.assertEqual(restarted.read('BOB')['state']['placements'],{})
 def test_separate_paths_merge_and_same_path_conflicts(self):
  self.store.read('ALICE');self.update(self.store,'ALICE',['placements','a'],'data');self.update(self.store,'ALICE',['placements','b'],'layout')
  with self.assertRaises(native.Conflict):self.update(self.store,'ALICE',['placements','a'],'java')
  self.assertEqual(self.store.read('ALICE')['state']['placements'],{'a':'data','b':'layout'})
 def test_independent_process_stores_merge_without_lost_updates(self):
  self.store.read('ALICE')
  def apply(i):return self.update(bridge.Store(self.directory.name),'ALICE',['placements',str(i)],i)['version']
  with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:list(pool.map(apply,range(12)))
  state=self.store.read('ALICE');self.assertEqual(len(state['state']['placements']),12);self.assertEqual(state['version'],13)
 def test_publish_is_hot_reloaded_and_preserves_state(self):
  self.update(self.store,'ALICE',['placements','a'],'data');other=bridge.Store(self.directory.name);value=other.publish('ALICE','Custom','<h1>New canvas</h1>',1)
  loaded=self.store.read('ALICE');self.assertEqual(loaded['html'],value['html']);self.assertEqual(loaded['state']['placements']['a'],'data')
  with self.assertRaises(native.Conflict):self.store.patch('ALICE',1,[{'path':['notes'],'exists':True,'base':'','value':'old canvas'}])
  with self.assertRaises(native.Conflict):self.store.publish('ALICE','Overwrite','<p>Old</p>',1)
  with self.assertRaises(native.Conflict):self.store.publish('ALICE','Reset','<p>Reset</p>',2,{},True,1)
 def test_atomic_batch_and_invalid_state_cannot_partially_write(self):
  before=self.store.read('ALICE')
  with self.assertRaises(ValueError):self.store.patch('ALICE',1,[{'path':['notes'],'exists':True,'base':'','value':'new'},{'path':['__proto__'],'exists':False,'value':{}}])
  self.assertEqual(self.store.read('ALICE'),before)
  for state in [{'bad':float('nan')},{'constructor':{}},[]]:
   with self.assertRaises(ValueError):self.store.publish('ALICE','Bad','<p>bad</p>',1,state,True,1)
 def test_numeric_json_values_and_explicit_null_are_not_boolean(self):
  self.store.publish('ALICE','Numbers','<p>numbers</p>',1,{'n':1.0,'x':None},True,1)
  self.store.patch('ALICE',2,[{'path':['n'],'exists':True,'base':1,'value':2}])
  with self.assertRaises(native.Conflict):self.store.patch('ALICE',2,[{'path':['n'],'exists':True,'base':True,'value':3}])
  self.store.patch('ALICE',2,[{'path':['x'],'exists':True,'base':None,'op':'delete'}]);self.assertNotIn('x',self.store.read('ALICE')['state'])
 def test_authenticated_username_is_the_only_workspace_selector(self):
  with patch.object(bridge,'STORE',self.store):
   for user in [None,{'username':'ALICE','studio':False}]:
    with self.assertRaises(PermissionError):bridge.read(user)
   with self.assertRaises(ValueError):bridge.write({'username':'ALICE','studio':True},{'operation':'patch','owner':'BOB','contentVersion':1,'changes':[]})
   a=bridge.read({'username':'ALICE','studio':True});b=bridge.read({'username':'BOB','studio':True});self.assertNotEqual(a['owner'],b['owner'])
 def test_flush_does_not_resurrect_removed_snapshots(self):
  self.store.read('ALICE');self.store.paths('ALICE')[0].unlink();self.store.flush();self.assertFalse(self.store.paths('ALICE')[0].exists())
if __name__=='__main__':unittest.main(verbosity=2)
