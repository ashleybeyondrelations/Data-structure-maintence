"""Disposable native SQL integration: selected-table DbFixFields-style call."""
import sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
from erp import metadata as m,native,sql_storage,dictionary_schema as ds,schema_maintenance as sm,backend_calls as calls,call_context
from erp.db import connect,query
from erp.dictionary_registration import prepare,install
from register_native import Registrar,snapshot
from types import SimpleNamespace
from backend_methods.data_maintenance import dataMaintenance
TABLE='AZ1793';SQL='_schema_maintenance_1793'
if m.records('AZ1001',keys=[TABLE]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise ValueError('Fixture already exists; refusing to overwrite.')
def invalidate():ds.invalidate();sql_storage.invalidate();native.invalidate();m.CACHE.clear()
def edit_length(length):
 row=m.records('AZ1002',keys=[TABLE+'A001'])[0];row['numbers'][2]=str(length)
 with connect() as db,db.cursor() as q:
  reg=Registrar(q,['AZ1002']);reg.put('AZ1002',row,replace=True);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 invalidate()
try:
 with connect() as db,db.cursor() as q:q.execute('CREATE TABLE '+native.ident(SQL)+' (id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,name VARCHAR(20) NULL) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci');q.execute('INSERT INTO '+native.ident(SQL)+' (name) VALUES (%s)',['Preserved'])
 declaration=prepare(snapshot(TABLE,SQL,'Disposable schema maintenance'))
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1001','AZ1002']);reg.put('AZ1001',declaration['header'])
  for field in declaration['fields']:reg.put('AZ1002',field['record'])
  install(q,declaration);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 invalidate();assert sm.update(TABLE)['changes']==0
 edit_length(80);result=sm.update(TABLE);assert result['changes']==1,result
 assert query('SELECT name FROM '+native.ident(SQL))[0]['name']=='Preserved'
 edit_length(10);result=sm.update(TABLE);assert not result['updated'] and result['changes']==0,result
 edit_length(80)
 # Removing a fixture column simulates a newly declared optional column without touching application data.
 with connect() as db,db.cursor() as q:q.execute('ALTER TABLE '+native.ident(SQL)+' DROP COLUMN name')
 assert sm.update(TABLE)['changes']==1
 with connect() as db,db.cursor() as q:q.execute('DROP TABLE '+native.ident(SQL))
 assert sm.update(TABLE)['changes']==1
 assert sm.update(TABLE)['changes']==0
 obj=calls.RecordObject({'sqlName':SQL},False);obj.table='AZ1001';token=call_context.ACTIVE.set(SimpleNamespace(user={'studio':True},keys={'AZ1001':TABLE}))
 try:assert dataMaintenance.updateTableSchema(obj).value['updated']
 finally:call_context.ACTIVE.reset(token)
 print('PASS: no-op, widening preserves data, narrowing blocked, missing optional column added, plain declared table created, registered method report verified.')
finally:
 with connect() as db,db.cursor() as q:
  for name in ['sql_dictionary_reference_parts','sql_dictionary_choices','sql_dictionary_rules','sql_dictionary_key_parts','sql_dictionary_keys','sql_dictionary_fields','sql_dictionary_technical_columns','sql_dictionary_tables']:
   columns={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
   if 'table_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[TABLE])
   elif 'field_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[TABLE+'%'])
  for table in ['AZ1002','AZ1001']:
   spec=sql_storage.definition(m.source(table)['id']);q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[TABLE+'%'])
  q.execute('DROP TABLE IF EXISTS '+native.ident(SQL));q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 invalidate();print('Disposable schema fixture removed.')
