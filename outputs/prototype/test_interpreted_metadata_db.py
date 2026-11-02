import json,unittest
from erp import metadata as m,sql_storage
from erp.db import query,ROOT,connect
from erp.interpretation import interpreted,review
class InterpretedMetadataTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):cls.report=json.loads((ROOT.parent/'interpreted-metadata-generation.json').read_text())
 def test_real_dictionary_rows_and_sql_flags(self):
  self.assertEqual(query('SELECT COUNT(*) n FROM azField WHERE isInterpretedMetadata=1')[0]['n'],3631)
  self.assertEqual(query('SELECT COUNT(*) n FROM azTable WHERE isInterpretedMetadata=1')[0]['n'],123)
  fields=m.records('AZ1002',prefix='MF4007');self.assertTrue(fields);self.assertTrue(all(interpreted(d) for d in fields));self.assertFalse(interpreted(m.records('AZ1002',keys=['AZ1002N033'])[0]))
 def test_native_interpreted_records_are_readable_without_archival_overlays(self):
  self.assertFalse(query("SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('legacy_records','interpreted_record_arrays')"))
  record=m.records('MF4007')[0];self.assertTrue(record['interpretedRecordLayout']);self.assertIsInstance(record['strings'],list)
 def test_key_only_table_and_abandoned_tables_not_fabricated(self):
  fields=m.records('AZ1002',prefix='AA9010');self.assertEqual([d['key_text'] for d in fields],['AA9010C000'])
  self.assertEqual(m.records('AZ1002',prefix='M34418'),[]);self.assertEqual(m.records('AZ1002',prefix='AZ1225'),[])
 def test_schema_projection_exposes_interpretation_and_overlaid_values(self):
  source=m.source('MF4007')
  if sql_storage.definition(source['id']):
   plan=m.schema_plan('MF4007');self.assertEqual(plan['storage'],'native');self.assertTrue(plan['matches']);self.assertTrue(plan['sql'].startswith('CREATE TABLE'))
   row=query('SELECT * FROM '+sql_storage.ident(plan['view'])+' LIMIT 1')[0];self.assertIsNotNone(row['text001']);return
  plan=m.schema_plan('MF4007');self.assertTrue(plan['interpretedFromData']);self.assertTrue(all(c['interpretedFromData'] for c in plan['columns']));self.assertFalse(plan['modernKeys'][0]['autoIncrement'])
  rows=query(plan['sql'].split(' AS ',1)[1]+' LIMIT 1');self.assertTrue(rows);self.assertIsNotNone(rows[0]['text001'])
 def test_runtime_cannot_read_archive_or_fall_back_to_unmapped_sources(self):
  import pymysql
  with self.assertRaises(pymysql.MySQLError):query('SELECT 1 FROM bdk_migration_archive_20261101.legacy_records LIMIT 0')
  unmapped=query('SELECT s.id FROM sources s LEFT JOIN sql_dictionary_tables d ON d.source_id=s.id WHERE d.source_id IS NULL LIMIT 1')[0]['id']
  with self.assertRaises(ValueError):sql_storage.source_sql(unmapped)
 def test_provenance_separate_from_explicit_definitions(self):
  records=review('MF4007');self.assertTrue(records);self.assertTrue(all(r['is_interpreted'] and not r['evidence']['explicitlyDefined'] for r in records));self.assertTrue(all(r['status']=='needs_review' for r in records))
if __name__=='__main__':unittest.main()
