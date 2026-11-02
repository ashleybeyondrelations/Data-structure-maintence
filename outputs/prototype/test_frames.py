"""Frame lifecycle, default policy and relation regressions. No production writes."""
import copy,unittest
from unittest.mock import patch
from erp import frames
from erp.expressions import evaluate,Unsupported
USER={'username':'TEST','company':'JDX','location':'MASTER','group':'Z'}
def dictionary(table,code,start=1,width=4):
 s=['']*75;n=['0']*75;s[16]='CHAR';n[3]=str(start);n[4]=str(width)
 return {'key_text':table+code,'strings':s,'numbers':n}
def field(table,code,**options):
 f={'id':table+'SCREEN'+code,'key':table+code,'table':table,'sensitive':False,'ignored':False,'enabled':True,'disableLookup':False,'control':'INPUTE','relatedRead':{'field':'','sourceTable':table},'visibility':{'expression':'','feature':''},'default':{'expression':'','legacy':'','force':False},'lookup':None}
 f.update(options);return f
def frame(fields):return {'id':'AA9001SCREEN','table':'AA9001','header':'AA9001SCREEN','panels':[],'screens':{'AA9001SCREEN':{'fields':fields}},'warnings':[],'cacheToken':'test'}
class FrameTests(unittest.TestCase):
 def run_frame(self,model,key='',values=None,keys=None):
  defs={'AA9001':[dictionary('AA9001','C000'),dictionary('AA9001','A001'),dictionary('AA9001','N001')],'MF4000':[dictionary('MF4000','C000'),dictionary('MF4000','A001')]}
  rows={('AA9001','MAIN'):{'key_text':'MAIN','strings':['','OLD'],'numbers':['0','0']},('MF4000','OLD '):{'key_text':'OLD ','strings':['','Old description'],'numbers':[]},('MF4000','NEW '):{'key_text':'NEW ','strings':['','New description'],'numbers':[]}}
  def query(sql,args):
   row=rows.get(tuple(args[:2]))
   return [{**copy.deepcopy(row),'description':row['strings'][1]}] if row else []
  with patch.object(frames.m,'records',side_effect=lambda table,prefix=None,keys=None:defs.get(prefix,[])),patch.object(frames.m,'source',side_effect=lambda table:{'id':table}),patch.object(frames.m,'record_sql',side_effect=lambda source,alias='':'legacy_records'+(' '+alias if alias else '')),patch.object(frames.m,'query',side_effect=query):return frames.run(model,USER,key,values,previous_keys=keys)
 def test_metadata_disabled_field_remains_visible_without_lookup(self):
  f=field('AA9001','A001',enabled=False)
  result=self.run_frame(frame([f]),'MAIN');state=result['controls'][f['id']]
  self.assertTrue(state['visible']);self.assertFalse(state['enabled']);self.assertFalse(state['lookupEnabled'])
  self.assertEqual(result['values'][f['key']],'OLD')
 def test_defaults_session_reference_and_force(self):
  f=field('AA9001','A001',default={'expression':'Global.username','legacy':'','force':False});model=frame([f])
  self.assertEqual(self.run_frame(model)['values']['AA9001A001'],'TEST')
  self.assertEqual(self.run_frame(model,'MAIN')['values']['AA9001A001'],'OLD')
  f['default']['force']=True
  self.assertEqual(self.run_frame(model,'MAIN')['values']['AA9001A001'],'TEST')
 def test_default_visibility_numeric_zero_and_sensitive(self):
  f=field('AA9001','N001',control='INPUTN',default={'expression':'7','legacy':'','force':False});model=frame([f])
  self.assertEqual(self.run_frame(model,'MAIN')['values']['AA9001N001'],'7')
  f['visibility']['expression']='false'
  self.assertEqual(self.run_frame(model,'MAIN')['values']['AA9001N001'],'0')
  f['sensitive']=True
  self.assertNotIn('AA9001N001',self.run_frame(model)['values'])
 def test_unsupported_java_is_diagnostic_and_not_executed(self):
  f=field('AA9001','A001',default={'expression':'new SCREEN_CODE().run()','legacy':'fallback','force':False});r=self.run_frame(frame([f]))
  self.assertEqual(r['values']['AA9001A001'],'');self.assertEqual(r['warnings'][0]['code'],'unsupported-default')
  with self.assertRaises(Unsupported):evaluate('MF4002.N193=true',{},USER)
 def test_related_key_change_drops_stale_record_values(self):
  link=field('AA9001','A001',lookup={'table':'MF4000'});related=field('MF4000','A001');model=frame([link,related])
  first=self.run_frame(model,'MAIN');self.assertEqual(first['values']['MF4000A001'],'Old description')
  changed=self.run_frame(model,'MAIN',{'AA9001A001':'NEW','MF4000A001':'stale edit'},first['recordKeys'])
  self.assertEqual(changed['values']['MF4000A001'],'New description')
  stable=self.run_frame(model,'MAIN',{'AA9001A001':'OLD','MF4000A001':'edited'},first['recordKeys'])
  self.assertEqual(stable['values']['MF4000A001'],'edited')
 def test_clearing_relation_removes_old_related_values(self):
  model=frame([field('AA9001','A001',lookup={'table':'MF4000'}),field('MF4000','A001')]);first=self.run_frame(model,'MAIN')
  cleared=self.run_frame(model,'MAIN',{'AA9001A001':'','MF4000A001':'stale edit'},first['recordKeys'])
  self.assertEqual(cleared['values']['MF4000A001'],'')
 def test_defaulted_key_loads_related_record_in_same_event(self):
  link=field('AA9001','A001',lookup={'table':'MF4000'},default={'expression':'"NEW"','legacy':'','force':False})
  result=self.run_frame(frame([link,field('MF4000','A001')]))
  self.assertEqual(result['values']['MF4000A001'],'New description')
 def test_instances_and_definitions_do_not_share_values(self):
  model=frame([field('AA9001','A001')]);original=copy.deepcopy(model)
  self.assertEqual(self.run_frame(model,values={'AA9001A001':'first'})['values']['AA9001A001'],'first')
  self.assertEqual(self.run_frame(model)['values']['AA9001A001'],'');self.assertEqual(model,original)
 def test_expression_subset(self):
  self.assertTrue(evaluate('AA9001.A001.trim().equals("yes") && !false',{'AA9001':{'A001':' yes '}},USER))
  self.assertTrue(evaluate('AA9001.N001 > 2',{'AA9001':{'N001':'3'}},USER))
if __name__=='__main__':unittest.main(verbosity=2)
