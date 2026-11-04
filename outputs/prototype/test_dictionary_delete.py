"""Real SQL and metadata deletion, deferred column removal and DDL recovery."""
import os,tempfile,unittest
from unittest.mock import patch
from erp import metadata as m,native,dictionary_schema as ds,browser_tools as tools,dictionary_delete as delete,schema_authoring,add_field,table_interface
from erp.db import connect,query
from erp.schema_maintenance import update
from register_native import Registrar
import test_table_interface as fixtures
USER={'username':'DICT_DELETE_TEST','studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
PARENT=fixtures.PARENT;CHILD=fixtures.CHILD
class DictionaryDeleteTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  cls.extra_sources=[];cls.temp=tempfile.TemporaryDirectory(prefix='dictionary-delete-');cls.env=patch.dict(os.environ,{'ERP_SCHEMA_JOURNAL_DIR':cls.temp.name});cls.env.start();fixtures.TableInterfaceTests.setUpClass()
 @classmethod
 def tearDownClass(cls):
  fixtures.TableInterfaceTests.tearDownClass()
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[USER['username']])
   for source in cls.extra_sources:q.execute('DELETE FROM direct_screen_links WHERE source_id=%s',[source]);q.execute('DELETE FROM sources WHERE id=%s',[source])
  cls.env.stop();cls.temp.cleanup()
 def scope(self,table):return patch('erp.navigation.graph',return_value={'routes':{'TEST':{'id':'TEST','kind':'browser','table':table,'browser':table+'MASTER'}}})
 def body(self,keys):return {'route':'TEST','operation':'delete','keys':keys}
 def execute(self,body):
  p=tools.preview(USER,body);self.assertTrue(p['canExecute'],p['blocked']);return tools.execute(USER,{**body,'token':p['token'],'reviewedDetachments':p['detachedLinks']})
 def test_dictionary_deletion_and_recovery(self):
  # A normal field remains physically present until the explicit Update schema action.
  field=add_field.create(PARENT,'Disposable value',24,'C0')['field'];fid=field['key'] if 'key' in field else PARENT+field['id'];code=fid[6:]
  schema_authoring.synchronize(PARENT);update(PARENT);spec=native.definition(PARENT);name=next(c['name'] for c in spec['columns'] if c['code']==code)
  saved=native.save(PARENT,'',{'C000':'ONE','A001':'Keep me',code:'Deferred data'},None,spec['token'],USER)
  with self.scope('AZ1002'):
   p=tools.preview(USER,self.body([PARENT+'C000']));self.assertFalse(p['canExecute']);self.assertTrue(any('key fields' in x for x in p['blocked']))
   result=self.execute(self.body([fid]));self.assertIn('Update schema',result['message'])
  self.assertFalse(m.records('AZ1002',keys=[fid]));self.assertEqual(query('SELECT '+native.ident(name)+' value FROM '+native.ident(spec['sqlName']))[0]['value'],'Deferred data')
  schema_authoring.synchronize(PARENT);out=update(PARENT);self.assertTrue(out['updated'],out)
  self.assertFalse(query('SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[spec['sqlName'],name]));self.assertFalse(delete.pending(PARENT));self.assertEqual(len(query('SELECT * FROM '+native.ident(spec['sqlName']))),1)
  # Build ordinary screens/browsers so deletion also exercises their owned children.
  table_interface.generate(PARENT);table_interface.generate(CHILD)
  # An actual SQL FK between the selected tables must be dropped child-first.
  child_spec=ds.definition(CHILD);parent_column=next(c for c in spec['columns'] if c['code']=='C000');child_column=next(c for c in child_spec['columns'] if c['code']=='C000')
  with connect() as db,db.cursor() as q:q.execute('ALTER TABLE '+native.ident(child_spec['sqlName'])+' ADD CONSTRAINT dictionary_delete_fixture_fk FOREIGN KEY ('+native.ident(child_column['name'])+') REFERENCES '+native.ident(spec['sqlName'])+' ('+native.ident(parent_column['name'])+')')
  # Sourced storage follows the same delete path and removes its registration.
  with connect() as db,db.cursor() as q:
   q.execute('SELECT MAX(id)+1 id FROM sources');sid=q.fetchone()['id'];self.extra_sources.append(sid)
   q.execute('INSERT INTO sources(id,path,table_id,schema_json,revision,row_count,metadata_file,status) VALUES (%s,%s,%s,%s,0,0,0,%s)',[sid,'test/dictionary-delete-source',CHILD,'{}','complete'])
   q.execute('UPDATE sql_dictionary_tables SET source_id=%s WHERE table_id=%s',[sid,CHILD]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
  body=self.body([PARENT,CHILD])
  with self.scope('AZ1001'):
   p=tools.preview(USER,body);self.assertTrue(p['canExecute'],p['blocked']);self.assertEqual(sum(t['records'] for t in p['sqlTables']),1)
   with self.assertRaisesRegex(RuntimeError,'Injected metadata failure'):
    delete.execute(USER,{**body,'token':p['token']},lambda *args:(_ for _ in ()).throw(RuntimeError('Injected metadata failure')))
   self.assertTrue(query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[spec['sqlName']]));self.assertTrue(m.records('AZ1001',keys=[PARENT]))
   result=self.execute(body);self.assertEqual(len(result['sqlTablesDeleted']),2)
  for t in [PARENT,CHILD]:
   self.assertFalse(m.records('AZ1001',keys=[t]));self.assertFalse(m.records('AZ1002',prefix=t));self.assertIsNone(ds.definition(t));self.assertFalse(query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',['_buildFixture'+t]))
  self.assertFalse(list(delete.directory().glob('table-*.json')));self.assertFalse(query('SELECT 1 FROM sources WHERE id=%s',[sid]))

class DictionaryJournalTests(unittest.TestCase):
 def test_restart_restores_staging_or_finishes_committed_deletion_and_metadata_only(self):
  from pathlib import Path
  with tempfile.TemporaryDirectory(prefix='schema-recovery-') as folder,patch.dict(os.environ,{'ERP_SCHEMA_JOURNAL_DIR':folder}):
   used={r['key_text'] for r in m.records('AZ1001')};table=next('AZ'+str(i) for i in range(9800,9900) if 'AZ'+str(i) not in used and not m.source('AZ'+str(i)))
   original='_dictionaryRecoveryFixture';staged='_dictionaryRecoveryStage'
   self.assertFalse(query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN (%s,%s)',[original,staged]))
   try:
    with connect() as db,db.cursor() as q:
     reg=Registrar(q,['AZ1001']);row=reg.record('AZ1001',table);row['strings'][0]=table;row['strings'][1]='Disposable recovery test';row['strings'][3]=original;reg.put('AZ1001',row);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
     q.execute('CREATE TABLE '+native.ident(original)+' (id INT PRIMARY KEY)');q.execute('INSERT INTO '+native.ident(original)+' VALUES (1)');q.execute('RENAME TABLE '+native.ident(original)+' TO '+native.ident(staged))
    schema_authoring.invalidate();entry={'tables':[{'table':table,'original':original,'staged':staged}]};delete.store('table-test.json',entry);delete.recover()
    self.assertEqual(query('SELECT id FROM '+native.ident(original)),[{'id':1}]);self.assertFalse((Path(folder)/'table-test.json').exists())
    with connect() as db,db.cursor() as q:q.execute('RENAME TABLE '+native.ident(original)+' TO '+native.ident(staged));q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[table]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
    schema_authoring.invalidate();delete.store('table-test.json',entry);delete.recover();self.assertFalse(query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[staged]))
    # An unregistered definition can be deleted even before SQL storage is created.
    with connect() as db,db.cursor() as q:
     reg=Registrar(q,['AZ1001']);reg.put('AZ1001',row);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
    schema_authoring.invalidate()
    with patch('erp.navigation.graph',return_value={'routes':{'TEST':{'id':'TEST','kind':'browser','table':'AZ1001','browser':'AZ1001MASTER'}}}):
     body={'route':'TEST','operation':'delete','keys':[table]};review=tools.preview(USER,body);self.assertTrue(review['canExecute'],review['blocked']);self.assertFalse(review['sqlTables'][0]['exists']);tools.execute(USER,{**body,'token':review['token']})
    self.assertFalse(m.records('AZ1001',keys=[table]))
   finally:
    with connect() as db,db.cursor() as q:
     for name in [staged,original]:q.execute('DROP TABLE IF EXISTS '+native.ident(name))
     q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[table]);q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[USER['username']]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
    schema_authoring.invalidate()

class MetadataOnlyFieldTests(unittest.TestCase):
 def test_undeclared_field_still_gets_schema_reminder_without_a_pending_drop(self):
  from types import SimpleNamespace
  node={'key':'AA9999A001','spec':{'table':'AZ1002','columns':[{'code':'A003','name':'sqlName'}]},'row':{'sqlName':'unusedColumn'}}
  impact=SimpleNamespace(nodes={'field':node})
  with patch.object(delete.ds,'data',return_value={'headers':{'AA9999':{'sqlName':'notCreated'}}}),patch.object(delete.ds,'definition',return_value=None),patch.object(delete,'store') as store:
   plan=delete.review(impact);delete.prepare_fields(plan)
  self.assertEqual(plan['fields'][0]['table'],'AA9999');self.assertFalse(plan['fields'][0]['pending']);store.assert_not_called()
