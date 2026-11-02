from pathlib import Path
base=Path('outputs/prototype')
for name in ['test_toolbar_container_links.py','test_legacy_navigation.py']:
 p=base/name;s=p.read_text();s='from erp.relational_links import toolbar_links\n'+s
 s=s.replace("'SELECT 1 FROM toolbar_container_links WHERE container_key=%s'", "'SELECT 1 FROM '+toolbar_links()+' WHERE container_key=%s'")
 s=s.replace("'SELECT * FROM toolbar_container_links'", "'SELECT * FROM '+toolbar_links()")
 s=s.replace('"SELECT * FROM toolbar_container_links WHERE origin=\'bdk_program\'"', '"SELECT * FROM "+toolbar_links()+" WHERE origin=\'bdk_program\'"')
 p.write_text(s)
p=base/'test_runtime.py';s=p.read_text();start=s.index("  alias=query('SELECT * FROM `erp_aa9001`");end=s.index("  screen='HR7020TABSEC'",start);s=s[:start]+"  self.assertFalse(query(\"SELECT 1 FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE()\"))\n"+s[end:];p.write_text(s)
p=base/'test_native_backend.py';s=p.read_text().replace("query('SELECT COUNT(*) n FROM legacy_records')[0]['n']", "query(\"SELECT COUNT(*) n FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='legacy_records'\")[0]['n']");p.write_text(s)
p=base/'test_screen_class_retirement_db.py';s=p.read_text();old="rows=query('SELECT l.field_id,r.key_text,r.strings,l.module_id,l.table_id,l.container_id FROM direct_screen_links l JOIN legacy_records r ON r.source_id=l.source_id AND r.key_hash=l.key_hash ORDER BY l.field_id,r.key_text');self.assertEqual(len(rows),382)";new="""rows=[]
  for source in query('SELECT DISTINCT source_id FROM direct_screen_links'):
   rows+=query('SELECT l.field_id,r.key_text,r.strings,l.module_id,l.table_id,l.container_id FROM direct_screen_links l JOIN '+m.record_sql(source['source_id'],'r')+' ON r.source_id=l.source_id AND r.key_hash=l.key_hash ORDER BY l.field_id,r.key_text')
  self.assertEqual(len(rows),382)""";s=s.replace(old,new)
s=s.replace("view=query('SELECT sql_name FROM c5_migration_sources WHERE source_id=%s',(source['id'],))[0]['sql_name']", "view=m.sql_table_name(source['table_id'])")
s=s.replace("'SELECT '+expression+' FROM legacy_records r WHERE r.source_id=%s AND r.key_text=%s'", "'SELECT '+expression+' FROM '+m.record_sql(source['id'],'r')+' WHERE r.source_id=%s AND r.key_text=%s'")
p.write_text(s)
p=base/'test_interpreted_metadata_db.py';s=p.read_text();start=s.index(' def test_original_business_records_preserved_and_overlays_readable');end=s.index(' def test_key_only',start);s=s[:start]+''' def test_native_interpreted_records_are_readable_without_archival_overlays(self):
  self.assertFalse(query("SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('legacy_records','interpreted_record_arrays')"))
  record=m.records('MF4007')[0];self.assertTrue(record['interpretedRecordLayout']);self.assertIsInstance(record['strings'],list)
'''+s[end:]
start=s.index(' def test_changed_raw_payload_does_not_reuse_cached_interpretation');end=s.index(' def test_provenance_separate',start);s=s[:start]+''' def test_runtime_cannot_read_archive_or_fall_back_to_unmapped_sources(self):
  import pymysql
  with self.assertRaises(pymysql.MySQLError):query('SELECT 1 FROM bdk_migration_archive_20261101.legacy_records LIMIT 0')
  unmapped=query('SELECT s.id FROM sources s LEFT JOIN sql_dictionary_tables d ON d.source_id=s.id WHERE d.source_id IS NULL LIMIT 1')[0]['id']
  with self.assertRaises(ValueError):sql_storage.source_sql(unmapped)
'''+s[end:];p.write_text(s)
# Existing parser/security fixtures remain pure unit tests; they never access
# archival SQL. Lifecycle cleanup now has only the real native storage branch.
p=base/'test_save_lifecycle.py';s=p.read_text();start=s.index('  else:q.execute(\'DELETE FROM legacy_records');end=s.index('  db.commit()',start);s=s[:start]+s[end:];p.write_text(s)
