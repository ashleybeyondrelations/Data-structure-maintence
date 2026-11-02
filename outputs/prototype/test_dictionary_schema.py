"""Shared dictionary types, drift detection and writer guards for both codecs."""
import copy,unittest
from unittest.mock import patch
from erp import dictionary_schema as d,native,sql_storage,beans,metadata as m
from erp.db import query
USER={'username':'schema-test','studio':True,'group':'Z'}
class DictionarySchemaTests(unittest.TestCase):
 def test_standard_width_and_precision_compile_sql_type(self):
  f={'fieldKey':'ZZ9901N001','sQLDataType':'NUMBER','maximumLength':11,'dataPrecision':2}
  self.assertEqual(d.sql_type(f,{}),'decimal(12,2)')
  f.update(sQLDataType='VARCHAR',maximumLength=90);self.assertEqual(d.sql_type(f,{}),'varchar(90)')
  f['maximumLength']=0
  with self.assertRaises(ValueError):d.sql_type(f,{})
 def test_both_codecs_use_one_relational_compiler_without_json(self):
  for table in ['AA9001','AZ1791','AZ1792']:
   spec=d.definition(table);self.assertEqual(spec['version'],2);self.assertTrue(d.plan(table)['matches'],d.plan(table)['blocked'])
  self.assertEqual(query("SELECT nativeTableDefinition v FROM azTable WHERE tableKey='AZ1792'")[0]['v'],'')
  self.assertEqual(query("SELECT nativeColumnDefinition v FROM azField WHERE fieldKey='AZ1792N002'")[0]['v'],'')
  quantity=next(c for c in d.definition('AZ1792')['columns'] if c['name']=='quantity');self.assertEqual(quantity['sqlType'],'decimal(12,2)')
  self.assertEqual(int(query("SELECT dataPrecision FROM azField WHERE fieldKey='AZ1792N002'")[0]['dataPrecision']),2)
 def test_rename_resize_type_and_precision_changes_detected_for_both_codecs(self):
  for table in ['AA9001','AZ1792']:
   original=d.definition(table)
   for change in [{'name':'schema_test_renamed'},{'sqlType':'varchar(123)'},{'sqlType':'decimal(12,3)'}]:
    spec=copy.deepcopy(original);column=next(c for c in spec['columns'] if c['code']=='A003') if table=='AA9001' else next(c for c in spec['columns'] if c['name']=='quantity')
    column.update(change);result=d.plan(table,spec);self.assertFalse(result['matches']);self.assertTrue(result['blocked'])
 def test_nullability_default_and_key_drift_detected(self):
  for table in ['AA9001','AZ1792']:
   spec=copy.deepcopy(d.definition(table));spec['columns'][0]['nullable']=not spec['columns'][0]['nullable'];self.assertTrue(d.plan(table,spec)['blocked'])
   spec=copy.deepcopy(d.definition(table));spec['columns'][0]['default']={'kind':'literal','value':'schema-test'};self.assertTrue(d.plan(table,spec)['blocked'])
   spec=copy.deepcopy(d.definition(table));spec['physicalKeys']=[]
   if spec['adapter']=='columns':spec['primaryKey']=[]
   self.assertTrue(d.plan(table,spec)['blocked'])
 def test_migration_journal_is_not_an_operational_schema_source(self):
  original=sql_storage.query
  def guarded(sql,args=()):
   if 'sql_table_migrations' in sql:raise AssertionError('Operational read used the migration journal')
   return original(sql,args)
  sql_storage.invalidate();d.invalidate()
  with patch.object(sql_storage,'query',side_effect=guarded):
   catalog=sql_storage.catalog();expected={r['source_id'] for r in query('SELECT source_id FROM sql_dictionary_tables WHERE source_id IS NOT NULL')};self.assertTrue(expected);self.assertEqual(set(catalog),expected)
   spec=next(v for v in catalog.values() if v['table']=='AA9001');self.assertEqual(spec['fields']['A003']['column'],'addressLine1')
 def test_both_writers_fail_closed_on_dictionary_drift(self):
  for table in ['AA9001','AZ1792']:
   spec=copy.deepcopy(d.definition(table));spec['columns'][0]['sqlType']='varchar(123)';drift=d.plan(table,spec)
   with patch.object(d,'plan',return_value=drift):
    with self.assertRaises(native.Conflict):d.require_current(table)
    if table=='AA9001':
     plan=beans.definition(table)
     with self.assertRaises(native.Conflict):
      from erp.db import connect
      with connect() as db,db.cursor() as q:beans.write(plan,'MASTER',{},'stale',q)
    else:
     current=native.definition(table)
     with self.assertRaises(native.Conflict):native.save(table,'',{},None,current['token'],USER)
 def test_live_standard_metadata_rename_invalidates_and_blocks_then_recovers(self):
  from erp.db import connect
  fid='AA9001A003';original=query('SELECT sqlName FROM azField WHERE __legacy_key=%s',[fid])[0]['sqlName']
  before=d.definition('AA9001')['token']
  try:
   with connect() as db,db.cursor() as q:q.execute('UPDATE azField SET sqlName=%s WHERE __legacy_key=%s',['dictionary_rename_probe',fid])
   changed=d.definition('AA9001');self.assertNotEqual(changed['token'],before);self.assertFalse(d.plan('AA9001')['matches'])
   with self.assertRaises(native.Conflict):d.require_current('AA9001')
  finally:
   with connect() as db,db.cursor() as q:q.execute('UPDATE azField SET sqlName=%s WHERE __legacy_key=%s',[original,fid])
   d.refresh();sql_storage.invalidate();native.invalidate()
  self.assertTrue(d.plan('AA9001')['matches'])
 def test_standard_dictionary_additions_plan_safe_columns_for_both_codecs(self):
  for table in ['AA9001','AZ1792']:
   state=d.data();mocked={**state,'fieldsByTable':dict(state['fieldsByTable'])};mocked['fieldsByTable'][table]=dict(state['fieldsByTable'][table]);field=copy.deepcopy(next(iter(mocked['fieldsByTable'][table].values())));field.update(fieldKey=table+'A099',sqlName='optional_dictionary_probe',fieldDesc='Optional dictionary probe',sQLDataType='VARCHAR',maximumLength=20,dataPrecision=0);mocked['fieldsByTable'][table][table+'A099']=field
   with patch.object(d,'data',return_value=mocked),patch.object(d,'CACHE',{}):
    result=d.plan(table);self.assertFalse(result['matches']);self.assertFalse(result['blocked'],result['blocked']);self.assertEqual(len(result['steps']),1);self.assertIn('ADD COLUMN',result['steps'][0])
 def test_parent_create_update_uses_shared_frame_save_endpoint(self):
  import uuid
  from test_sessions import SessionTests,Client
  SessionTests.setUpClass();client=Client();key=None
  try:
   client.login(SessionTests.users['admin'],SessionTests.password)
   frame,_=client.request('/api/frame?screen=AZ1791MASTER');spec=native.definition('AZ1791');codes={c['name']:c['field'] for c in spec['columns']}
   body={'screen':'AZ1791MASTER','key':'','metadataToken':frame['cacheToken'],'recordVersions':{},'values':{codes['sample_code']:'UNIFIED-'+uuid.uuid4().hex[:12],codes['name']:'Shared writer parent',codes['active']:True}}
   result,_=client.request('/api/records/save',body);key=result['key'];self.assertEqual(result['storage'],'sql')
   row=native.get('AZ1791',key,USER);self.assertEqual(row['native']['name'],'Shared writer parent')
   result,_=client.request('/api/records/save',{**body,'key':key,'recordVersions':{'AZ1791':row['version']},'values':{codes['name']:'Shared writer updated'}})
   self.assertEqual(native.get('AZ1791',key,USER)['native']['name'],'Shared writer updated')
  finally:
   if key:
    row=native.get('AZ1791',key,USER)
    if row:native.save('AZ1791',key,{},row['version'],native.definition('AZ1791')['token'],USER,'delete')
   SessionTests.tearDownClass()
if __name__=='__main__':unittest.main()
