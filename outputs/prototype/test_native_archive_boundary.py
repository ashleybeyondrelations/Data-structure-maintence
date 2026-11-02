"""The application database and generators must not depend on migration history."""
import json,unittest
import pymysql
from erp import metadata as m,sql_storage,dictionary_schema,native
from erp.db import query,ROOT

class NativeArchiveBoundaryTests(unittest.TestCase):
 def test_live_database_has_only_base_tables_and_no_historical_stores(self):
  objects=query('SELECT TABLE_NAME,TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')
  self.assertTrue(all(r['TABLE_TYPE']=='BASE TABLE' for r in objects))
  self.assertFalse([r for r in objects if r['TABLE_NAME'].startswith(('c5_','_sql_prior_')) or r['TABLE_NAME'] in ['legacy_records','interpreted_record_arrays','sql_table_migrations','sql_dictionary_azfield_backup','sql_dictionary_aztable_backup']])
 def test_every_remaining_table_has_metadata_and_support_schemas_are_protected(self):
  state=dictionary_schema.data();names={state['headers'][table]['sqlName'].strip() for table in state['tableRows']};actual={r['TABLE_NAME'] for r in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')};self.assertEqual(names,actual)
  protected=[table for table,row in state['tableRows'].items() if row['role']=='platform'];self.assertEqual(len(protected),22)
  for table in protected:
   spec=native.definition(table);self.assertTrue(all(c['readOnly'] for c in spec['columns']))
   with self.assertRaises(PermissionError):native.get(table,'',{'username':'studio','studio':True})
 def test_app_credentials_cannot_read_the_archive(self):
  with self.assertRaises(pymysql.MySQLError):query('SELECT 1 FROM bdk_migration_archive_20261101.archive_manifest LIMIT 1')
 def test_no_lifecycle_trigger_updates_an_archived_store(self):
  for name in ['c5_migration_sources','legacy_records','bdk_migration_archive_20261101']:
   self.assertFalse(query('SELECT TRIGGER_NAME FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() AND ACTION_STATEMENT LIKE %s',['%'+name+'%']))
 def test_original_table_checksums_and_counts_match_after_relocation(self):
  report=json.loads((ROOT.parent/'migration-archive.json').read_text());self.assertEqual(report['status'],'verified');self.assertEqual(report['checksumsBefore'],report['checksumsAfter']);self.assertEqual(report['rowCountsBefore'],report['rowCountsAfter'])
 def test_unmapped_source_cannot_use_archival_storage(self):
  sid=query('SELECT s.id FROM sources s LEFT JOIN sql_dictionary_tables d ON d.source_id=s.id WHERE d.source_id IS NULL LIMIT 1')[0]['id']
  with self.assertRaises(ValueError):sql_storage.source_sql(sid)
 def test_retired_bootstrap_cannot_recreate_staging_tables(self):
  from migrate_sql_tables import journal
  with self.assertRaises(ValueError):journal()
  self.assertFalse(query("SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sql_table_migrations'"))
if __name__=='__main__':unittest.main()
