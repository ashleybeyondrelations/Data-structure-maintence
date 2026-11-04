"""Unported save hooks warn and save; implemented validation still fails normally."""
import json,os,subprocess,unittest
from pathlib import Path
from unittest.mock import patch
from erp import lifecycle,beans,frames,metadata as m,native,frame_commands,backend_calls,schema_authoring,dictionary_schema as ds
from erp.db import connect
from register_native import Registrar
from test_save_lifecycle import plan,trace_rows_for,remove_fixture
USER={'username':'HOOK_TEST','studio':True,'group':'Z'};HEADER='AZ1791HOOKFX';KEY=HEADER+'01'
class MissingHookTests(unittest.TestCase):
 def test_before_and_after_missing_hooks_are_not_invoked(self):
  p=plan('AZ1312',[('description','C0')]);hooks=[{'screen':'AZ1312TABCTL','table':'AZ1312','phase':phase,'routine':'SCREEN_CODE '+name,'arguments':'AZ1312','adapter':None} for phase,name in [('before','BEFORE_SAVE'),('after','ON_SAVE')]]
  with patch.object(lifecycle,'definition',return_value={'hooks':hooks,'unsupported':hooks}):ctx=lifecycle.SaveContext({'id':'FRAME'},USER,{'AZ1312':p})
  self.assertEqual(len(ctx.warnings),2);self.assertEqual(ctx.hooks,[])
  with patch.object(ctx,'invoke',side_effect=AssertionError('Missing hook invoked')),patch.object(beans,'read',return_value={'strings':['','New value']}),patch.object(beans,'write') as write:
   values,_=ctx.before(p,'',None,{'A001':'New value'},None);self.assertEqual(values['A001'],'New value');result={'key':KEY,'created':True};self.assertIs(ctx.after(p,KEY,result,None),result);write.assert_not_called()
  self.assertTrue(all(e['status']=='skipped' for e in ctx.events[:2]))
 def test_missing_backend_hook_is_checked_again_without_metadata_change(self):
  hook={'screen':'HEADER','table':'AZ1312','phase':'before','routine':'MISSING','arguments':'','expression':'call("MISSING", azToolbarTool)'}
  with patch.object(lifecycle,'definition',return_value={'unsupported':[],'backend':[hook]}),patch.object(backend_calls,'resolve',side_effect=[None,lambda:None]):
   self.assertEqual(lifecycle.missing_warnings({},['AZ1312'])[0]['code'],'missing-save-hook');self.assertEqual(lifecycle.missing_warnings({},['AZ1312']),[])
 def test_change_review_policy_is_not_bypassed(self):
  with patch.object(lifecycle,'definition',return_value={'hooks':[],'unsupported':[]}):
   with self.assertRaisesRegex(ValueError,'change-review'):lifecycle.SaveContext({},USER,{'AZ1312':{'changeReviewRequired':True}})

class MissingHookLiveTests(unittest.TestCase):
 def setUp(self):
  if m.records('AZ1012',keys=[HEADER]) or m.records('AZ1312',keys=[KEY]):raise RuntimeError('Missing-hook fixture occupied.')
  self.addCleanup(self.cleanup)
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1012']);r=reg.record('AZ1012',HEADER);r['strings'][0]=HEADER;r['strings'][1]='Missing hook fixture';reg.put('AZ1012',r);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def cleanup(self):
  for r in trace_rows_for('AZ1312',KEY):remove_fixture('AA9088',r['key_text'])
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM '+native.ident(ds.definition('AZ1312')['sqlName'])+' WHERE __legacy_key=%s',[KEY]);q.execute('DELETE FROM '+native.ident(ds.definition('AZ1012')['sqlName'])+' WHERE __legacy_key=%s',[HEADER]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def test_actual_toolbar_tool_saves_and_surfaces_missing_java_hook(self):
  from erp import lookup_edit,call_context
  self.addCleanup(call_context.discard_session,USER)
  f=frames.definition('AZ1312MASTER');scope={'AZ1312C000':'AZ','AZ1312C001':'1791','AZ1312C002':'HOOKFX','AZ1312C003':'01'}
  launch=lookup_edit.create(USER,'AZ1312',scope,f['id']);token=launch['action']['callContext']
  state=backend_calls.evaluate_frame(f,USER,{'key':'','event':'new','callContext':token});command=next(c['id'] for c in frame_commands.definition(f['id'],USER,security_group=f['securityGroup']) if c['operation']=='save' and not c['reason'])
  values={**state['values'],'AZ1312C000':'AZ','AZ1312C001':'1791','AZ1312C002':'HOOKFX','AZ1312C003':'01','AZ1312A001':'Missing hook fixture','AZ1312A002':'Hook test'}
  body={'callContext':token,'command':command,'key':'','values':values,'metadataToken':f['cacheToken'],'recordVersions':{},'recordKeys':state['recordKeys'],'selectedPanel':state['selectedPanel']}
  with self.assertLogs('erp.lifecycle',level='WARNING') as log:result=backend_calls.save_frame(f,USER,body)
  self.assertTrue(result['saved']);self.assertEqual(result['key'],KEY);self.assertTrue(any(w['routine']=='SCREEN_CODE ON_SAVE' and w['screen']=='AZ1312TABCTL' for w in result['warnings']));self.assertIn('SCREEN_CODE ON_SAVE',' '.join(log.output));self.assertIsNotNone(beans.read(beans.definition('AZ1312'),KEY))
  trace=result['traceKeys'].get('AZ1312')
  if trace:
   p=beans.definition('AA9088');record=beans.read(p,trace);desc=next(beans.value(record,v) for v in p['fields'].values() if v['name'].lower()=='applicationtracedesc');self.assertIn('Skipped missing save hook',desc)
  import test_sessions as sessions
  sessions.SessionTests.setUpClass()
  try:
   node=os.environ.get('ERP_NODE_BIN') or str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
   run=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps({'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'key':KEY}),capture_output=True,text=True,timeout=240)
   self.assertEqual(run.returncode,0,run.stdout+'\n'+run.stderr)
  finally:sessions.SessionTests.tearDownClass()
  self.assertEqual(beans.read(beans.definition('AZ1312'),KEY)['strings'][2].strip(),'Hook UI saved')
if __name__=='__main__':unittest.main(verbosity=2)
