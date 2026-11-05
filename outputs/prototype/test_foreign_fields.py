"""Foreign Add Field: real AZ1002, native schema and generated lookup bindings."""
import unittest
from erp import metadata as m,dictionary_schema as ds,native,schema_authoring,table_keys,add_field as add,foreign_fields as foreign
from erp.db import connect,query
from register_native import Registrar
ROOT='AZ1797';SQL='_foreignFieldFixture1797';USER={'username':'FOREIGN_TEST','studio':True,'group':'Z'}
class ForeignFieldTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  if m.records('AZ1001',keys=[ROOT]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise RuntimeError('Foreign fixture occupied; refusing to overwrite.')
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1001']);r=reg.record('AZ1001',ROOT);r['strings'][0]=ROOT;r['strings'][1]='Foreign field fixture';r['strings'][3]=SQL;reg.put('AZ1001',r);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();p=table_keys.plan(ROOT,12);table_keys.create(ROOT,12,None,p['token'])
 @classmethod
 def tearDownClass(cls):
  catalogs=['AZ1339','AZ1333','AZ1633','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1002'];names={t:ds.definition(t)['sqlName'] for t in catalogs}
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[ROOT+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[ROOT+'%']);q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+ROOT])
   for name in ds.TABLES:
    columns={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
    if 'table_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[ROOT])
    elif 'field_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[ROOT+'%'])
   for t in catalogs:q.execute('DELETE FROM '+native.ident(names[t])+' WHERE __legacy_key LIKE %s',[ROOT+'%'])
   q.execute('DELETE FROM azJavaClass WHERE __legacy_key=%s',[('EDIT'+ROOT+'MASTER').ljust(60)]);q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[ROOT]);q.execute('DROP TABLE IF EXISTS '+native.ident(SQL));q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',['FOREIGN_TEST']);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def create(self,description,target,segments):
  d=foreign.describe(ROOT,target)
  return add.create(ROOT,description,None,None,None,target,segments,d['token'])['field']
 def test_00_work_order_parent_is_available_before_sql_table_exists(self):
  self.assertIsNone(ds.definition(ROOT))
  parent=self.create('Work Order','MF4050',[])
  row=m.records('AZ1002',keys=[ROOT+parent['id']])[0]
  self.assertEqual(foreign.sql_type(row),'bigint unsigned')
  child=foreign.describe(ROOT,'MF4051')
  self.assertIn(parent['id'],[o['id'] for o in child['prefixes'][0]['options']])
  with self.assertRaises(ValueError):self.create('Incomplete Work Order Stop','MF4051',[])
  stop=self.create('Work Order Stop','MF4051',[parent['id']])
  saved=m.records('AZ1002',keys=[ROOT+stop['id']])[0]
  self.assertEqual([v.strip() for v in saved['strings'][17:19]],['MF','4051'])
  self.assertEqual(saved['strings'][20].strip(),parent['id']);self.assertEqual(stop['sqlType'],'bigint')
 def test_complete_reference_authoring_and_generated_runtime(self):
  child=foreign.describe(ROOT,'AR2011');self.assertEqual(child['key'],'C001');self.assertEqual(len(child['prefixes']),1);self.assertEqual(child['prefixes'][0]['options'],[])
  count=len(m.records('AZ1002',prefix=ROOT))
  for segments in [None,[],['A001'],['XX00']]:
   with self.assertRaises(ValueError):add.create(ROOT,'Missing parent',None,None,None,'AR2011',segments,child['token'])
  self.assertEqual(len(m.records('AZ1002',prefix=ROOT)),count)
  parent=self.create('Customer ID','AR2010',[]);self.assertEqual(parent['sqlType'],'varchar(8)');self.assertEqual(parent['length'],8)
  child=foreign.describe(ROOT,'AR2011');self.assertIn(parent['id'],[o['id'] for o in child['prefixes'][0]['options']])
  billto=self.create('Bill to ID','AR2011',[parent['id']]);self.assertEqual((billto['length'],billto['precision'],billto['relatedKey']),(6,0,'C001'))
  row=m.records('AZ1002',keys=[ROOT+billto['id']])[0]
  self.assertEqual([v.strip() for v in row['strings'][15:19]],['MASTER','VARCHAR','AR','2011']);self.assertEqual(row['strings'][4].strip(),'COMPLT');self.assertEqual([v.strip() for v in row['strings'][20:24]],[parent['id'],'','','']);self.assertEqual(int(row['numbers'][14]),1)
  numeric=self.create('Native parent ID','AZ1791',[]);self.assertEqual(numeric['fieldType'],'C5');self.assertEqual(numeric['sqlType'],'bigint');self.assertTrue(numeric['id'].startswith('A'))
  # Three-part key: module, table, field. The existing table-reference field must
  # itself use the selected module field, not a different equal-width field.
  module=self.create('Module ID','AZ1000',[]);other_module=add.create(ROOT,'Other module',2,'C1')['field'];table=self.create('Table ID','AZ1001',[module['id']])
  d=foreign.describe(ROOT,'AZ1002');self.assertEqual(len(d['prefixes']),2)
  with self.assertRaisesRegex(ValueError,'parent key mapping'):add.create(ROOT,'Wrong chain',None,None,None,'AZ1002',[other_module['id'],table['id']],d['token'])
  field=add.create(ROOT,'Field ID',None,None,None,'AZ1002',None,d['token'],table['id'])['field'];self.assertEqual(field['keySegments'],[module['id'],table['id']]);saved_field=m.records('AZ1002',keys=[ROOT+field['id']])[0];self.assertEqual([v.strip() for v in saved_field['strings'][20:22]],[module['id'],table['id']])
  d=foreign.describe(ROOT,'AR2010');add.create(ROOT,'Other value',20,'C0')
  with self.assertRaises(native.Conflict):add.create(ROOT,'Stale reference',None,None,None,'AR2010',[],d['token'])
  from erp import schema_maintenance,table_interface,frames,browser_query
  schema_authoring.synchronize(ROOT);schema_maintenance.update(ROOT);self.assertTrue(ds.plan(ROOT)['matches']);table_interface.generate(ROOT)
  frame=frames.definition(ROOT+'MASTER');controls={f['key']:f for s in frame['screens'].values() for f in s['fields']}
  lookup=controls[ROOT+billto['id']]['lookup'];self.assertEqual(lookup['table'],'AR2011');self.assertEqual([(p['sourceKey'],p['targetField']) for p in lookup['components']],[(ROOT+parent['id'],'C000'),(ROOT+billto['id'],'C001')])
  self.assertEqual(controls[ROOT+numeric['id']]['type'],'BIGINT')
  relations=browser_query.Schema(USER).relations(ROOT);self.assertTrue(any(r['id']==ROOT+billto['id'] and r['local']==[ROOT+parent['id'],ROOT+billto['id']] for r in relations))
  # Ordinary native SQL persists the inherited widths/type; optional links use NULL.
  spec=native.definition(ROOT);saved=native.save(ROOT,'',{ROOT+'C000':'ROW1',ROOT+'A001':'Foreign fixture'},None,spec['token'],USER)
  record=native.get(ROOT,saved['key'],USER);self.assertIsNone(record['native'][numeric['sqlName']]);self.assertTrue(ds.plan(ROOT)['matches'])

class ForeignCompatibilityTests(unittest.TestCase):
 def test_dialog_offers_matching_table_even_with_different_sql_type(self):
  from erp.interpretation import field_record
  from unittest.mock import patch
  def row(table,code,target,kind):
   r=field_record(table,code,code,code,8,kind,flag=False);r['strings'][17:19]=[target[:2],target[2:]];return r
  keys=[row('MF4051','C000','MF4050','BIGINT'),row('MF4051','C001','MF4051','BIGINT')]
  local=[row(ROOT,'A010','MF4050','VARCHAR'),row(ROOT,'A011','MF4090','BIGINT'),row(ROOT,'A012','','BIGINT')]
  spec={'role':'application','primaryKey':['C000','C001'],'columns':[{'code':'C000','sqlType':'bigint unsigned'},{'code':'C001','sqlType':'bigint'}]}
  with patch.object(foreign,'header',return_value={'strings':['','Stops']}),patch.object(ds,'definition',return_value=spec),patch.object(m,'records',side_effect=lambda table,**kw:keys if kw.get('prefix')=='MF4051' else local),patch.object(m,'epoch',return_value='test'),patch('erp.add_field.field_type',return_value={'id':'C5'}),patch('erp.migration_policy.archived_note_log_tables',return_value=set()):
   description=foreign.describe(ROOT,'MF4051')
  self.assertEqual([o['id'] for o in description['immediateParent']['options']],['A010'])
  self.assertEqual(foreign.validate_mapping(description,parent_field='A010'),['A010'])
  with self.assertRaises(ValueError):foreign.validate_mapping(description,parent_field='A011')
 def test_parent_identity_ignores_sql_shape_and_requires_matching_relation(self):
  from erp.interpretation import field_record
  local=field_record(ROOT,'A010','workOrder','Work Order',8,'VARCHAR',flag=False)
  remote=field_record('MF4051','C000','workOrderId','Work Order',8,'BIGINT',flag=False)
  remote['strings'][17:19]=['MF','4050'];local['strings'][17:19]=['MF','4050']
  self.assertTrue(foreign.compatible(local,remote))
  local['strings'][17:19]=['MF','4051'];self.assertFalse(foreign.compatible(local,remote))
  local['strings'][17:19]=['',''];self.assertFalse(foreign.compatible(local,remote))
 def test_inferred_chain_rejects_missing_wrong_and_cyclic_ancestors(self):
  from erp.interpretation import field_record
  def row(code,target,parts):
   r=field_record(ROOT,code,code,code,8,'VARCHAR',flag=False);r['strings'][17:19]=[target[:2],target[2:]];r['strings'][20:24]=parts+['']*(4-len(parts));return r
  local={'A001':row('A001','AZ1000',[]),'A002':row('A002','AZ1001',['A001']),'A003':row('A003','AZ1002',['A002'])}
  expected=['AZ1000','AZ1001','AZ1002']
  self.assertEqual(foreign.resolve_parent('A003',expected,local),['A001','A002','A003'])
  local['A003']['strings'][20:24]=['A001','A002','',''];self.assertEqual(foreign.resolve_parent('A003',expected,local),['A001','A002','A003'])
  local['A002']['strings'][20]='A999'
  with self.assertRaisesRegex(ValueError,'missing'):foreign.resolve_parent('A003',expected,local)
  local['A002']['strings'][20]='A002'
  with self.assertRaisesRegex(ValueError,'cycle'):foreign.resolve_parent('A003',expected,local)
 def test_archived_targets_are_not_authorable(self):
  from unittest.mock import patch
  with patch('erp.migration_policy.archived_note_log_tables',return_value={'AR2011'}),self.assertRaisesRegex(ValueError,'archived'):foreign.describe(ROOT,'AR2011')
