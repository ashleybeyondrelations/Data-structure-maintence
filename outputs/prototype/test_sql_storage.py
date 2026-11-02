"""SQL columns, rather than retained record snapshots, own record values."""
import hashlib,json,unittest,uuid
from unittest.mock import patch
from erp import sql_storage as s
from erp.db import connect,query

class SQLStorageTests(unittest.TestCase):
 def setUp(self):
  self.name='_sql_test_'+uuid.uuid4().hex[:12];self.sid=65000
  self.spec={'source':self.sid,'table':'ZZ9902','sqlName':self.name,'converted':['C000'],'fields':{
   'C000':{'column':'id','binding':{'kind':'key','start':0,'length':6},'sqlType':'bigint unsigned'},
   'A001':{'column':'name','binding':{'kind':'strings','index':1},'sqlType':'varchar(90)'},
   'N001':{'column':'amount','binding':{'kind':'numbers','index':1},'sqlType':'decimal(65,30)'}}}
  with connect() as db,db.cursor() as q:
   q.execute('CREATE TABLE '+s.ident(self.name)+''' (__legacy_hash BINARY(32) PRIMARY KEY,__legacy_key TEXT NOT NULL,
    id BIGINT UNSIGNED UNIQUE,name VARCHAR(90),amount DECIMAL(65,30),
    _legacy_key TEXT,_legacy_key_hex TEXT,_bdk_strings JSON,_bdk_numbers JSON,_bdk_converted JSON,_bdk_description VARCHAR(512),_bdk_interpreted BOOLEAN DEFAULT FALSE)''')
  self.patch=patch.object(s,'_STATE',{self.sid:self.spec});self.patch.start()
  self.record={'key_text':'OLDKEY','strings':['OLDKEY','Original','undeclared slot'],'numbers':['0','2.50'],'description':'Original'}
  with connect() as db,db.cursor() as q:s.put(q,self.sid,self.record,{'id':42})
 def tearDown(self):
  self.patch.stop()
  with connect() as db,db.cursor() as q:q.execute('DROP TABLE '+s.ident(self.name))
 def read(self):return query('SELECT * FROM '+s.source_sql(self.sid)+' WHERE key_text=%s',['OLDKEY'])[0]
 def test_lossless_record_serialization_with_converted_identity(self):
  row=self.read();self.assertEqual(s.decode(row['strings']),self.record['strings']);self.assertEqual(s.decode(row['numbers']),self.record['numbers'])
  self.assertEqual(row['key_text'],'OLDKEY')
 def test_direct_sql_changes_drive_runtime_values_and_description(self):
  with connect() as db,db.cursor() as q:q.execute('UPDATE '+s.ident(self.name)+' SET name=%s,amount=%s',['SQL owns this','3.75'])
  row=self.read();self.assertEqual(s.decode(row['strings'])[1:],[ 'SQL owns this','undeclared slot'])
  self.assertEqual(float(s.decode(row['numbers'])[1]),3.75);self.assertEqual(row['description'],'SQL owns this')
 def test_writes_and_rollback_do_not_require_imported_records(self):
  changed={**self.record,'strings':['OLDKEY','Changed','undeclared slot']}
  with connect() as db,db.cursor() as q:
   db.begin();s.put(q,self.sid,changed);db.rollback()
  self.assertEqual(s.decode(self.read()['strings'])[1],'Original')
  with connect() as db,db.cursor() as q:s.put(q,self.sid,changed)
  self.assertEqual(query('SELECT name FROM '+s.ident(self.name))[0]['name'],'Changed')
 def test_sql_null_and_blank_number_are_distinct(self):
  with connect() as db,db.cursor() as q:q.execute('UPDATE '+s.ident(self.name)+' SET amount=NULL')
  self.assertIsNone(s.decode(self.read()['numbers'])[1])
 def test_converted_reference_tracks_direct_sql_foreign_key_changes(self):
  self.spec['converted'].append('A002')
  self.spec['fields']['A002']={'column':'parent_id','binding':{'kind':'strings','index':2},'sqlType':'bigint unsigned','reverse':{'source':self.sid,'columns':[('parent_id','id')],'binding':{'start':0,'length':6}}}
  with connect() as db,db.cursor() as q:
   q.execute('ALTER TABLE '+s.ident(self.name)+' ADD parent_id BIGINT UNSIGNED NULL')
   target={'key_text':'TARGET','strings':['TARGET','Target',''],'numbers':['0','1']}
   s.put(q,self.sid,target,{'id':43,'parent_id':None})
   original={**self.record,'strings':['OLDKEY','Original','OLDKEY']}
   s.put(q,self.sid,original,{'parent_id':42})
  self.assertEqual(s.decode(self.read()['strings'])[2],'OLDKEY')
  with connect() as db,db.cursor() as q:q.execute('UPDATE '+s.ident(self.name)+' SET parent_id=43 WHERE id=42')
  row=query('SELECT * FROM '+s.source_sql(self.sid)+' WHERE key_text=%s',['OLDKEY'])[0]
  self.assertEqual(s.decode(row['strings'])[2],'TARGET')
 def test_native_sql_insert_needs_only_business_columns(self):
  with connect() as db,db.cursor() as q:
   q.execute('ALTER TABLE '+s.ident(self.name)+" MODIFY __legacy_hash BINARY(32) NOT NULL DEFAULT (RANDOM_BYTES(32)),MODIFY __legacy_key TEXT NOT NULL DEFAULT (''),MODIFY _bdk_strings JSON DEFAULT (JSON_ARRAY()),MODIFY _bdk_numbers JSON DEFAULT (JSON_ARRAY()),MODIFY _bdk_converted JSON DEFAULT (JSON_OBJECT())")
   q.execute('INSERT INTO '+s.ident(self.name)+' (id,name,amount) VALUES (43,%s,%s)',['SQL inserted','7.125'])
  row=query('SELECT * FROM '+s.source_sql(self.sid)+' WHERE key_text=%s',['43'])[0]
  self.assertEqual(s.decode(row['strings'])[1],'SQL inserted');self.assertEqual(float(s.decode(row['numbers'])[1]),7.125)
  row['strings']=s.decode(row['strings']);row['numbers']=s.decode(row['numbers']);row['strings'][1]='Updated through writer'
  with connect() as db,db.cursor() as q:s.put(q,self.sid,row,changed={'A001'})
  self.assertEqual(query('SELECT name FROM '+s.ident(self.name)+' WHERE id=43')[0]['name'],'Updated through writer')
 def timestamp_column(self,precision):
  self.spec['fields']['N002']={'column':'event_time','binding':{'kind':'numbers','index':2},'sqlType':'datetime(6)' if precision else 'datetime','codec':{'kind':'datetime','precision':precision}}
  with connect() as db,db.cursor() as q:q.execute('ALTER TABLE '+s.ident(self.name)+' ADD event_time DATETIME('+str(precision)+') NULL')
 def test_native_timestamp_preserves_iso_microseconds_and_empty_sentinel(self):
  self.timestamp_column(6);self.record['numbers'].append('0')
  with connect() as db,db.cursor() as q:s.put(q,self.sid,self.record)
  self.assertEqual(s.decode(self.read()['numbers'])[2],'0')
  self.record['numbers'][2]='2026-11-01T12:34:56.123456'
  with connect() as db,db.cursor() as q:s.put(q,self.sid,self.record)
  self.assertEqual(s.decode(self.read()['numbers'])[2],self.record['numbers'][2]);self.assertEqual(query('SELECT event_time FROM '+s.ident(self.name))[0]['event_time'].microsecond,123456)
 def test_whole_second_timestamp_returns_the_persisted_record_version(self):
  from erp.beans import version
  self.timestamp_column(0);self.record['numbers'].append('2026-11-01T12:34:56.123456')
  with connect() as db,db.cursor() as q:s.put(q,self.sid,self.record)
  row=self.read();row['strings']=s.decode(row['strings']);row['numbers']=s.decode(row['numbers'])
  self.assertEqual(self.record['numbers'][2],'2026-11-01T12:34:56');self.assertEqual(version(row),version(self.record))

if __name__=='__main__':unittest.main()
