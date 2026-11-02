import copy,json,unittest,uuid
from unittest.mock import patch
from erp import metadata as m,native,native_schema,frames,navigation as nav
from erp.db import query,connect
from register_native import register,snapshot

USER={'username':'native-test','studio':True,'group':'Z'}
class NativeBackendTests(unittest.TestCase):
 def setUp(self):self.spec=native.definition('AZ1790');self.codes={c['name']:c['field'] for c in self.spec['columns']};self.key='TEST_NATIVE_'+uuid.uuid4().hex;self.created=[]
 def tearDown(self):
  for key in reversed(self.created):
   row=native.get('AZ1790',key,USER)
   if row:native.save('AZ1790',key,{},row['version'],native.definition('AZ1790')['token'],USER,'delete')
 def create(self,**extra):
  values={'node_id':self.key,'node_kind':'unavailable','title':'Native storage verification',**extra}
  r=native.save('AZ1790','',{self.codes[n]:v for n,v in values.items()},None,self.spec['token'],USER);self.created.append(self.key);return r
 def test_new_launch_and_defaults_do_not_insert_until_save(self):
  from erp.toolbar import resolve_launch
  before=query('SELECT COUNT(*) n FROM app_menu_nodes')[0]['n']
  route=next(r for r in nav.graph(USER)['routes'].values() if r.get('table')=='AZ1790' and any(a.get('recordOperation')=='new' for a in r.get('frameActions',[])))
  create=next(a for a in route['frameActions'] if a.get('recordOperation')=='new');self.assertEqual(create['classId'],'EDITAZ1790MASTER')
  launch=resolve_launch(route,create['id'],[],USER);action=launch['action']
  self.assertEqual(action['kind'],'frame');self.assertEqual(action['containerKey'],self.spec['editor']);self.assertEqual(action['persistence'],'on-save');self.assertNotIn('studioOperation',action)
  self.assertEqual(launch['key'],'')
  frame=frames.definition(action['containerKey']);state=frames.run(frame,USER,key=launch['key'],event='new')
  self.assertFalse(state['recordKeys'].get('AZ1790'));self.assertEqual(state['recordVersions'],{})
  self.assertEqual(query('SELECT COUNT(*) n FROM app_menu_nodes')[0]['n'],before)
  self.create()
  self.assertEqual(query('SELECT COUNT(*) n FROM app_menu_nodes')[0]['n'],before+1)
 def test_registered_in_existing_dictionary_with_explicit_fields(self):
  self.assertEqual(m.sql_table_name('AZ1790'),'app_menu_nodes');self.assertIsNone(m.source('AZ1790'));self.assertEqual(len(self.spec['columns']),25)
  self.assertTrue(all(not m.interpreted(r) for r in m.records('AZ1002',prefix='AZ1790')))
  self.assertEqual(len(self.spec['foreignKeys']),4);self.assertEqual(len(self.spec['checks']),3)
  model,_=m.definition('AZ1790MASTER');self.assertEqual(len(model['fields']),25);self.assertTrue(all(f['binding']['kind']=='native' for f in model['fields']));self.assertTrue(any(f['lookup'] and len(f['lookup'].get('components',[]))==3 for f in model['fields']))
 def test_schema_matches_exactly_and_never_plans_a_replacement_view(self):
  plan=m.schema_plan('AZ1790');self.assertTrue(plan['matches'],plan['blocked']);self.assertTrue(plan['sql'].startswith('CREATE TABLE'));self.assertEqual(plan['steps'],[])
  self.assertEqual(native_schema.apply('AZ1790',plan['nativePlanToken'])['changes'],0)
  with self.assertRaises(native.Conflict):native_schema.apply('AZ1790','stale-token')
 def test_dictionary_ddl_recreates_keys_checks_types_and_nullability(self):
  name='_native_verify_'+uuid.uuid4().hex[:12]
  with connect() as db,db.cursor() as q:
   try:
    q.execute(native_schema.create_sql(self.spec,name));actual=native_schema.inspect(name)
    self.assertEqual([(c['COLUMN_NAME'],c['COLUMN_TYPE'],c['IS_NULLABLE']) for c in actual['columns']],[(c['name'],c['sqlType'],'YES' if c['nullable'] else 'NO') for c in self.spec['columns']]);self.assertEqual(len(actual['checks']),3)
    fks={r['CONSTRAINT_NAME'] for r in actual['constraints'] if r['REFERENCED_TABLE_NAME']};self.assertEqual(len(fks),4)
   finally:q.execute('DROP TABLE IF EXISTS '+native.ident(name))
 def test_live_create_update_delete_and_no_legacy_record_copy(self):
  before=query("SELECT COUNT(*) n FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='legacy_records'")[0]['n'];r=self.create(parameters={'mode':'preview'});row=r['record'];self.assertEqual(row['native']['node_id'],self.key);self.assertEqual(row['native']['local_override'],1)
  lookup=m.lookup('AZ1790',self.key);self.assertEqual(lookup['rows'][0]['key'],self.key)
  saved=native.save('AZ1790',self.key,{self.codes['title']:'Updated native title'},row['version'],self.spec['token'],USER);self.assertEqual(saved['record']['native']['title'],'Updated native title');self.assertEqual(query("SELECT COUNT(*) n FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='legacy_records'")[0]['n'],before)
  self.assertTrue(native.save('AZ1790',self.key,{},saved['record']['version'],self.spec['token'],USER,'delete')['deleted']);self.created=[]
 def test_stale_update_foreign_key_and_readonly_fields_are_enforced(self):
  row=self.create()['record'];v=row['version'];saved=native.save('AZ1790',self.key,{self.codes['title']:'Changed',self.codes['source_system']:'spoofed'},v,self.spec['token'],USER);self.assertEqual(saved['record']['native']['source_system'],'app')
  with self.assertRaises(native.Conflict):native.save('AZ1790',self.key,{self.codes['title']:'Stale'},v,self.spec['token'],USER)
  with self.assertRaises(ValueError):native.save('AZ1790',self.key,{self.codes['parent_id']:'NO_SUCH_PARENT'},saved['record']['version'],self.spec['token'],USER)
  self.assertEqual(native.get('AZ1790',self.key)['native']['title'],'Changed')
 def test_validation_json_lengths_choices_and_key_immutability(self):
  row=self.create()['record']
  for values in [{self.codes['parameters']:'[]'},{self.codes['title']:'x'*256},{self.codes['node_kind']:'not-a-kind'},{self.codes['node_id']:'A_DIFFERENT_KEY'}]:
   with self.assertRaises(ValueError):native.save('AZ1790',self.key,values,row['version'],self.spec['token'],USER)
  with self.assertRaises(PermissionError):native.save('AZ1790',self.key,{},row['version'],self.spec['token'],{'username':'low','studio':False})
 def test_native_record_versions_and_primary_key_controls(self):
  row=self.create()['record'];frame=frames.definition('AZ1790MASTER');result=frames.run(frame,USER,self.key);self.assertEqual(result['recordVersions']['AZ1790'],row['version']);field=next(f for f in frame['screens'][frame['header']]['fields'] if f['key']==self.codes['node_id']);self.assertFalse(result['controls'][field['id']]['enabled'])
 def test_schema_drift_blocks_destructive_changes_and_reports_additive_changes(self):
  original=native.definition
  spec=copy.deepcopy(self.spec);spec['columns'][0]['sqlType']='varchar(120)'
  with patch('erp.native.definition',side_effect=lambda t:spec if t=='AZ1790' else original(t)):self.assertTrue(native_schema.plan('AZ1790')['blocked'])
  spec=copy.deepcopy(self.spec);spec['foreignKeys']=[]
  with patch('erp.native.definition',side_effect=lambda t:spec if t=='AZ1790' else original(t)):self.assertTrue(native_schema.plan('AZ1790')['blocked'])
  spec=copy.deepcopy(self.spec);extra=copy.deepcopy(spec['columns'][0]);extra.update(code='A099',field='AZ1790A099',name='optional_test_column',position=25,sqlType='varchar(160)',nullable=True,default={'kind':'null'});spec['columns'].append(extra)
  with patch('erp.native.definition',side_effect=lambda t:spec if t=='AZ1790' else original(t)):
   plan=native_schema.plan('AZ1790');self.assertFalse(plan['blocked']);self.assertEqual(len(plan['steps']),1);self.assertIn('ADD COLUMN',plan['steps'][0])
 def test_http_native_save_requires_permission_csrf_and_current_versions(self):
  from test_sessions import SessionTests,Client
  import urllib.error
  SessionTests.setUpClass();key=self.key;client=Client();client.login(SessionTests.users['admin'],SessionTests.password)
  try:
   data,_=client.request('/api/frame?screen=AZ1790MASTER');token=data['native']['schemaToken'];values={self.codes['node_id']:key,self.codes['node_kind']:'unavailable',self.codes['title']:'HTTP native test'}
   body={'screen':'AZ1790MASTER','key':'','values':values,'schemaToken':token};result,_=client.request('/api/native/save',body);self.created.append(key)
   with self.assertRaises(urllib.error.HTTPError) as error:client.request('/api/native/save',{**body,'key':key,'recordVersion':'stale'})
   self.assertEqual(error.exception.code,409)
   with self.assertRaises(urllib.error.HTTPError) as error:client.request('/api/native/save',body,csrf=False)
   self.assertEqual(error.exception.code,403)
   low=Client();low.login(SessionTests.users['operator'],SessionTests.password)
   with self.assertRaises(urllib.error.HTTPError) as error:low.request('/api/native/save',body)
   self.assertEqual(error.exception.code,403)
   current=native.get('AZ1790',key);client.request('/api/native/save',{'screen':'AZ1790MASTER','key':key,'values':{},'schemaToken':token,'recordVersion':current['version'],'operation':'delete'});self.created=[]
  finally:SessionTests.tearDownClass()
 def test_registration_is_repeatable_and_keeps_auth_tables_protected(self):
  plan=snapshot('AZ1790','app_menu_nodes');self.assertTrue(register(plan)['alreadyRegistered'])
  with self.assertRaises(ValueError):snapshot('AZ1791','web_accounts',role='application')
  with self.assertRaises(PermissionError):native.require_access({'role':'platform','access':{'read':'studio'}},USER)

class NativeRelationshipFrameTests(unittest.TestCase):
 def test_numeric_parent_reference_opens_without_legacy_padding(self):
  if not native.definition('AZ1791') or not native.definition('AZ1792'):self.skipTest('Install the interface test workflow first.')
  created=[];code='REGRESSION-'+uuid.uuid4().hex[:8]
  try:
   def save(table,values):
    spec=native.definition(table);fields={c['name']:c['field'] for c in spec['columns']}
    result=native.save(table,'',{fields[k]:v for k,v in values.items()},None,spec['token'],USER);created.append((table,result['key']));return result['key']
   parent=save('AZ1791',{'sample_code':code,'name':'Numeric reference parent'})
   child=save('AZ1792',{'parent_id':parent,'sample_code':code,'name':'Numeric reference child','quantity':'2.50'})
   frame=frames.definition('AZ1792MASTER');state=frames.run(frame,USER,key=child,event='open')
   self.assertEqual(state['recordKeys']['AZ1791'],parent)
   self.assertIn('Numeric reference parent',state['descriptions'].values())
   quantity=next(f for model in frame['screens'].values() for f in model['fields'] if f['name']=='quantity')
   from erp import controls
   self.assertEqual(controls.validate(quantity,state['values'][quantity['key']]),'2.50')
  finally:
   for table,key in reversed(created):
    current=native.get(table,key,USER)
    if current:native.save(table,key,{},current['version'],native.definition(table)['token'],USER,'delete')

if __name__=='__main__':unittest.main()
