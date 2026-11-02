"""Source-derived adapters, tab policy and real SQL transaction boundaries."""
import copy,json,unittest,uuid
from datetime import datetime
from zoneinfo import ZoneInfo
from unittest.mock import patch
from erp import beans,lifecycle,security,frames,metadata as m,native,frame_commands
from erp.db import connect,query
from test_frames import field,frame,USER

def plan(table,names):
 fields={}
 for i,(name,dtype) in enumerate(names):
  code='A'+str(i+1).zfill(3);s=['']*90;s[2]=dtype
  fields[code]={'key':table+code,'name':name,'label':name,'binding':{'kind':'strings','index':i+1},'dictionary':{'strings':s},'maxLength':90}
 return {'table':table,'fields':fields}
def context():
 ctx=lifecycle.SaveContext.__new__(lifecycle.SaveContext);ctx.events=[];ctx.hooks=[];ctx.user={'username':'DJG010'};ctx.clock={'now':datetime(2026,11,1,13,14,15,123456,tzinfo=ZoneInfo('America/Chicago'))};return ctx
def rule(keys,group='Z',exact=False):
 s=['']*30;n=['0']*30;s[10:12]=['AZ','1439'];s[3:3+len(keys)]=keys;s[9]=group;n[1]=str(int(exact));return {'key_text':'SEC','strings':s,'numbers':n}

class AdapterTests(unittest.TestCase):
 def test_phone_formatter_matches_java_including_extensions_and_short_values(self):
  self.assertEqual(lifecycle.phone_us('(312) 555-0123 ext 42'),'312-555-0123 42')
  self.assertEqual(lifecycle.phone_us('3125550123'),'312-555-0123')
  self.assertEqual(lifecycle.phone_us('1-312-555-0123'),'131-255-5012 3')
  self.assertEqual(lifecycle.phone_us('123-45'),'123-45')
 def test_only_named_single_bean_hooks_are_enabled(self):
  self.assertEqual(lifecycle.adapter('SCREEN_CODE ON_SAVE','AR2010','AR2010'),'compose-address')
  self.assertIsNone(lifecycle.adapter('SCREEN_CODE ON_SAVE','AR2010, arbitraryCode()','AR2010'))
  self.assertIsNone(lifecycle.adapter('PRICING SAVEORDERPRICER','MF4050','MF4050'))
 def test_combined_address_fills_blank_and_preserves_existing_text(self):
  p=plan('AR2010',[(n,'C0') for n in ['citystateandzip','city','countryStateId','postalCode']]);data={'A001':'','A002':'Chicago','A003':'IL','A004':'60601'};ctx=context();h={'adapter':'compose-address','phase':'before'}
  ctx.invoke(h,p,{},data,None);self.assertEqual(data['A001'],'Chicago, IL 60601')
  data['A001']='Hand-written address';ctx.invoke(h,p,{},data,None);self.assertEqual(data['A001'],'Hand-written address')
 def test_before_hook_preserves_body_from_locked_record(self):
  p=plan('AA9006',[('body','CT')]);data={'A001':'stale form text'}
  context().invoke({'adapter':'preserve-notes','phase':'before'},p,{'A001':'latest body'},data,None)
  self.assertEqual(data['A001'],'latest body')
 def test_revision_roles_are_server_owned_and_time_is_not_guessed(self):
  p=plan('AR2010',[('revisedBy','LA'),('revisedDate','JA'),('revisedTime','TA'),('companyPhone','P3')]);data={'A001':'FORGED','A003':'999','A004':'3125550123'}
  result,trusted=context().before(p,'',None,data,None)
  self.assertEqual(result['A001'],'DJG010');self.assertEqual(result['A002'],'2026-11-01');self.assertEqual(result['A003'],'');self.assertEqual(result['A004'],'312-555-0123');self.assertEqual(trusted,{'A001','A002'})
 def test_production_line_rule_returns_a_field_error(self):
  p=plan('M54003',[('routingNotes','CT'),('routingComments','CT'),('certComments','CT'),('techniqueTypeId','C0'),('productionLineId','C0')]);force={'binding':{'kind':'numbers','index':0},'name':'isForceManualProductionLine'}
  with patch.object(beans,'find_reference',return_value=({'fields':{'N000':force}},{'key_text':'TYPE'})),patch.object(beans,'read',return_value={'numbers':['1']}):
   with self.assertRaises(lifecycle.ValidationError) as e:context().invoke({'adapter':'preserve-notes-and-validate','phase':'before'},p,{}, {'A004':'TYPE','A005':''},None)
   self.assertIn('M54003A005',e.exception.fields)

class TabPolicyTests(unittest.TestCase):
 def test_exact_and_minimum_group_semantics(self):
  keys=['AA','9001','MASTER','000010','TabEdit'];r=rule([k.upper() for k in keys],group='M')
  self.assertTrue(security.check({'group':'Z'},'AZ1439',keys,records=[r]));r['numbers'][1]='1';self.assertFalse(security.check({'group':'Z'},'AZ1439',keys,records=[r]));self.assertTrue(security.check({'group':'M'},'AZ1439',keys,records=[r]))
 def test_group_membership_and_unenforced_frame(self):
  member={'key_text':'Z000001','strings':['','','PERSON']};keys=['AA','9001','MASTER','000010','TABEDIT'];r=rule(keys)
  self.assertTrue(security.check({'username':'PERSON','group':'A'},'AZ1439',keys,records=[r],members=[member],grouped=True))
  self.assertEqual(security.tabs({'panels':[{'id':'TAB'}]}, {'group':'A'}),{'TAB':{'view':True,'edit':True}})
 def test_hidden_tab_values_are_not_returned_and_readonly_fields_stay_disabled(self):
  from test_frames import FrameTests
  model=frame([field('AA9001','A001')]);sid='AA9001OTHER';model['screens'][sid]={'fields':[field('AA9001','N001')]};model['panels']=[{'id':'PANEL','screen':sid,'feature':''}]
  with patch('erp.security.tabs',return_value={'PANEL':{'view':False,'edit':False}}):
   result=FrameTests().run_frame(model,'MAIN');self.assertNotIn('AA9001N001',result['values']);self.assertFalse(result['controls']['AA9001SCREENN001']['visible'])
  with patch('erp.security.tabs',return_value={'PANEL':{'view':True,'edit':False}}):
   result=FrameTests().run_frame(model,'MAIN');self.assertIn('AA9001N001',result['values']);self.assertFalse(result['controls']['AA9001SCREENN001']['enabled'])

def remove_fixture(table,key):
 """Remove only a named disposable record and its own SQL backing row."""
 from erp import sql_storage
 p=beans.definition(table);rows=query('SELECT key_hash FROM '+m.record_sql(p['source']['id'])+' WHERE source_id=%s AND key_text=%s',(p['source']['id'],key))
 if not rows:return
 with connect() as db,db.cursor() as q:
  db.begin()
  if p['migration']:q.execute('DELETE FROM '+native.ident(p['migration']['backing_table'])+' WHERE __legacy_hash=%s',(rows[0]['key_hash'],))
  if sql_storage.definition(p['source']['id']):
   if not p['migration']:q.execute('DELETE FROM '+native.ident(p['sqlName'])+' WHERE __legacy_hash=%s',[rows[0]['key_hash']])
  db.commit()
def trace_rows_for(table,key):
 src=m.source('AA9088');p=beans.definition(table);row={'key_text':key,'strings':[],'numbers':[]};parts=[beans.value(row,p['fields'][c]) for c in p['keys']]
 clauses=["source_id=%s","JSON_UNQUOTE(JSON_EXTRACT(strings,'$[10]'))=%s","JSON_UNQUOTE(JSON_EXTRACT(strings,'$[11]'))=%s"]
 args=[src['id'],table[:2],table[2:]]
 for i,v in enumerate(parts):clauses.append("JSON_UNQUOTE(JSON_EXTRACT(strings,'$["+str(i+3)+"]'))=%s");args.append(v)
 return query('SELECT key_text FROM '+m.record_sql(src['id'])+' WHERE '+' AND '.join(clauses),args)

class BillToLifecycleTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  from erp import auth
  cls.user={**auth.legacy_profile('DJG010'),'studio':True};cls.model=frames.definition('AR2011ADMINS')
  cls.command=next(c['id'] for c in frame_commands.definition(cls.model['id'],cls.user,security_group=cls.model['securityGroup']) if c['operation']=='save' and not c['reason'])
 def setUp(self):
  native.begin_request();self.parent='WL'+uuid.uuid4().hex[:6].upper();self.key=beans.pack_key(beans.definition('AR2011'),{'C000':self.parent,'C001':'B01'})
  with connect() as db,db.cursor() as q:
   db.begin();beans.write(beans.definition('AR2010'),'',{'C000':self.parent,'A001':'Disposable lifecycle parent'},None,q);db.commit()
 def tearDown(self):
  for row in trace_rows_for('AR2011',self.key):remove_fixture('AA9088',row['key_text'])
  remove_fixture('AR2011',self.key)
  remove_fixture('AR2010',self.parent)
 def body(self):
  state=frames.run(self.model,self.user,event='new');values={**state['values'],'AR2011C000':self.parent,'AR2011C001':'B01','AR2011A001':'Disposable lifecycle BillTo','AR2011A007':'Chicago','AR2011A008':'US','AR2011A009':'IL','AR2011A011':'60601','AR2011A014':'(312)555-0123 x42'}
  return {'command':self.command,'key':'','values':values,'metadataToken':self.model['cacheToken'],'recordVersions':{},'recordKeys':state['recordKeys'],'selectedPanel':state['selectedPanel']}
 def test_billto_hook_format_revision_trace_and_reopen(self):
  saved=beans.save_frame(self.model,self.user,self.body());p=beans.definition('AR2011');r=beans.read(p,self.key);by={f['name'].casefold():beans.value(r,f) for f in p['fields'].values()}
  self.assertEqual(by['citystateandzip'],'Chicago, IL 60601');self.assertEqual(by['companyphone1'],'312-555-0123 42');self.assertEqual(by['revisedby'],'DJG010');self.assertNotIn(by['reviseddate'],['','0'])
  self.assertIsNotNone(saved['traceKeys']['AR2011']);trace=beans.read(beans.definition('AA9088'),saved['traceKeys']['AR2011']);self.assertIn('T',trace['numbers'][0])
  reopened=frames.run(self.model,self.user,self.key);self.assertEqual(reopened['values']['AR2011A014'],'312-555-0123 42')
 def test_validation_creates_neither_billto_nor_trace(self):
  body=self.body();body['values']['AR2011A001']='x'*91
  with self.assertRaises(lifecycle.ValidationError) as e:beans.save_frame(self.model,self.user,body)
  self.assertIn('AR2011A001',e.exception.fields);self.assertIsNone(beans.read(beans.definition('AR2011'),self.key));self.assertFalse(trace_rows_for('AR2011',self.key))
 def test_after_hook_failure_rolls_back_record_and_trace(self):
  with patch.object(lifecycle.SaveContext,'after',side_effect=lifecycle.ValidationError('Injected post-save failure')):
   with self.assertRaises(lifecycle.ValidationError):beans.save_frame(self.model,self.user,self.body())
  self.assertIsNone(beans.read(beans.definition('AR2011'),self.key));self.assertFalse(trace_rows_for('AR2011',self.key))
 def test_trace_failure_rolls_back_record(self):
  with patch.object(lifecycle.SaveContext,'trace',side_effect=ValueError('Injected audit failure')):
   with self.assertRaises(ValueError):beans.save_frame(self.model,self.user,self.body())
  self.assertIsNone(beans.read(beans.definition('AR2011'),self.key))
