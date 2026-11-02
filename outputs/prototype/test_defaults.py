import unittest
from datetime import datetime
from zoneinfo import ZoneInfo
from erp import defaults as d
from erp.expressions import evaluate,default_value,Unsupported
import test_frames as fixtures
field,frame=fixtures.field,fixtures.frame
CLOCK={'now':datetime(2026,10,31,23,59,58,123000,tzinfo=ZoneInfo('America/Chicago'))}
class DefaultExpressionTests(unittest.TestCase):
 def test_lazy_conditionals_and_boolean_short_circuit(self):
  self.assertEqual(evaluate('true ? "yes" : M14005.A001',{},{}),'yes')
  self.assertFalse(evaluate('false && M14005.N001 > 0',{},{}))
  self.assertTrue(evaluate('true || M14005.N001 > 0',{},{}))
 def test_module_names_and_numeric_field_arithmetic(self):
  beans={'M14005':{'N001':'12.50','N002':'2','A001':' BARREL '}}
  self.assertEqual(evaluate('M14005.N001 * M14005.N002 + 1',beans,{}),'26')
  self.assertEqual(evaluate('M14005.A001.trim().equals("BARREL") ? "LBS" : "EA"',beans,{}),'LBS')
  self.assertEqual(evaluate('String.valueOf(M14005.N001)',beans,{}),'12.5')
 def test_exact_arithmetic_and_string_zero(self):
  self.assertEqual(evaluate('9007199254740993 + 2',{},{}),'9007199254740995')
  self.assertEqual(evaluate('"quantity=" + 0',{},{}),'quantity=0')
  with self.assertRaises(Unsupported):evaluate('1 / 0',{},{} )
 def test_date_helpers_follow_source_not_argument_name(self):
  self.assertEqual(evaluate('Global.getDate(null)',{},{},CLOCK),'2026-10-31T23:59:58.123')
  self.assertEqual(evaluate('Global.getNow()',{},{},CLOCK),'2026-10-31T23:59:58.123')
  self.assertEqual(evaluate('Global.getDay()',{},{},CLOCK),'2026-10-31')
 def test_basic_references_and_julian(self):
  beans={'M14005':{'A001':'Text','N002':'3','N003':'4'}}
  self.assertEqual(default_value({'legacy':'{M14005$[1]}'},beans,{}),'Text')
  self.assertEqual(default_value({'legacy':'{M14005[2]*M14005[3]}'},beans,{}),'12')
  self.assertEqual(default_value({'legacy':'{JUL(0,0,0)}'},beans,{},CLOCK),str(CLOCK['now'].date().toordinal()+1721425))
  self.assertEqual(default_value({'legacy':'{BDK_COMPANY$}'},beans,{'company':'TEST'}),'TEST')
 def test_precedence_and_no_unsafe_fallback(self):
  self.assertEqual(default_value({'expression':'"screen"','legacy':'old','dictionary':'dictionary'}, {},{}),'screen')
  self.assertEqual(default_value({'dictionary':'literal'}, {},{}),'literal')
  with self.assertRaises(Unsupported):default_value({'expression':'new SCREEN_CODE().run()','legacy':'fallback'}, {},{})
 def test_settings_require_the_verified_session_record(self):
  with self.assertRaises(Unsupported):evaluate('Global.settings.A001',{'MF4000':{'A001':'wrong'}},{},CLOCK)
  self.assertEqual(evaluate('Global.settings.A001',{'MF4000':{'A001':'known'}},{},{**CLOCK,'settingsLoaded':True}),'known')
 def test_date_target_normalization_and_empty_sentinels(self):
  f=field('AA9001','N001',control='INPUTD',ui={'kind':'date'},default={'expression':'Global.getNow()','legacy':'','force':False})
  self.assertEqual(d.value(f,{},{},CLOCK),'2026-10-31')
  self.assertTrue(d.empty(f,'0'));self.assertTrue(d.empty(f,'-1'));self.assertFalse(d.empty(f,'2026-10-31'))
 def test_malformed_and_arbitrary_java_stay_diagnostic(self):
  for text in ['Runtime.exec("touch file")','MF4050.N001 = 1','new java.io.File("x")','Global.username.substring(0,1)']:
   with self.assertRaises(Unsupported,msg=text):evaluate(text,{},{})
class DefaultLifecycleTests(unittest.TestCase):
 run_frame=fixtures.FrameTests.run_frame
 def test_forced_clock_settles_with_one_request_clock(self):
  f=field('AA9001','A001',default={'expression':'Global.getNow()','legacy':'','force':True});result=self.run_frame(frame([f]))
  self.assertRegex(result['values']['AA9001A001'],r'^\d{4}-\d{2}-\d{2}T');self.assertNotIn('unstable-defaults',[w['code'] for w in result['warnings']])
 def test_cycle_is_bounded_and_reported(self):
  f=field('AA9001','A001',default={'expression':'AA9001.A001.equals("A") ? "B" : "A"','legacy':'','force':True})
  result=self.run_frame(frame([f]));self.assertIn('cyclic-defaults',[w['code'] for w in result['warnings']])
 def test_long_reverse_dependency_chain_settles(self):
  fields=[field('AA9001','A'+str(i).zfill(3),default={'expression':'"DONE"' if i==8 else 'AA9001.A'+str(i+1).zfill(3),'legacy':'','force':False}) for i in range(1,9)]
  result=self.run_frame(frame(fields));self.assertEqual(result['values']['AA9001A001'],'DONE')
  self.assertFalse(any(w['code']=='unstable-defaults' for w in result['warnings']))

 def test_dictionary_fallback_never_overwrites_an_existing_record(self):
  f=field('AA9001','A001',default={'expression':'','legacy':'','dictionary':'FALLBACK','force':True})
  self.assertEqual(self.run_frame(frame([f]),'MAIN')['values']['AA9001A001'],'OLD')
  self.assertEqual(self.run_frame(frame([f]))['values']['AA9001A001'],'FALLBACK')
