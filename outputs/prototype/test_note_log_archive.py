"""Archive scope and live-runtime separation for retired per-table notes/logs."""
import json,unittest
from archive_legacy_notes_logs import selected_tables,archived_name,REPORT
from erp import dictionary_schema as d,metadata as m,sql_storage
from erp.db import query

def header(kind='',comment='',title=''):
 strings=['']*41;strings[1]=title;strings[18]=kind;strings[23]=comment
 return {'strings':strings}

class NoteLogArchiveTests(unittest.TestCase):
 def test_selection_uses_metadata_and_keeps_current_trace(self):
  headers={'AZ1101':header('Note'),'AZ1201':header('Log','Not an SQL table'),'AA9088':header('Log'),'AA9999':header(title='Note and log data'),'ZZ9999':header('Note'),'AZ1301':header()}
  self.assertEqual(selected_tables(headers,{'AZ1101','AZ1201','AA9088','AA9999','AZ1301'}),{'AZ1101':'inline_notes','AZ1201':'application_trace'})

 def test_archive_names_preserve_existing_original_views(self):
  self.assertEqual(archived_name('azTableNote'),'retired_azTableNote')
  first=archived_name('x'*64);second=archived_name('x'*63+'y')
  self.assertEqual(len(first),64);self.assertNotEqual(first,second)

 def verified(self):
  report=json.loads(REPORT.read_text());self.assertEqual(report['status'],'verified');return report

 def test_all_archived_rows_and_retained_tables_were_verified(self):
  r=self.verified();self.assertEqual(r['countsBefore'],r['countsAfter']);self.assertEqual(r['checksumsBefore'],r['checksumsAfter'])
  self.assertEqual(r['retainedChecksumsBefore'],r['retainedChecksumsAfter'])
  self.assertEqual(sum(r['countsAfter'].values()),r['totalArchivedRows'])
  self.assertTrue(r['backup']['gzipVerified']);self.assertTrue(r['metadataSnapshots'])

 def test_archived_tables_are_unpublished_and_absent_from_live_sql(self):
  r=self.verified();state=d.data();live={x['TABLE_NAME'] for x in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')}
  codecs=sql_storage.catalog()
  for t in r['tables']:
   self.assertNotIn(t['liveName'],live);self.assertNotIn(t['metadataId'],state['tableRows']);self.assertNotIn(t['source'],codecs)
  for t in r['tables'][:3]:
   self.assertIsNone(m.source(t['metadataId']))
   with self.assertRaises(ValueError):sql_storage.source_sql(t['source'])

 def test_active_trace_and_inline_notes_remain_available(self):
  self.verified();self.assertIsNotNone(d.definition('AA9088'));self.assertIsNotNone(m.source('AA9088'))
  # Table descriptions are retained for historical dictionary references; their
  # obsolete note sources must never be recreated or read through an archive.
  self.assertTrue(m.records('AZ1001',keys=['AZ1101']))
  self.assertIsNone(m.source('AZ1101'));self.assertIsNone(d.definition('AZ1101'))
  self.assertTrue(any('note' in c['name'].lower() for t in d.data()['tableRows'] for c in d.definition(t,_refresh=False)['columns'] if t not in {'AZ1001','AZ1002'}))
  self.assertIsNotNone(d.definition('AZ1301'))

 def test_customer_frame_omits_archived_notes_but_still_compiles(self):
  from erp import frames
  from erp.migration_policy import archived_note_log_tables
  archived=archived_note_log_tables();frame=frames.definition('AR2010MASTER')
  self.assertTrue(frame['header']);self.assertTrue(frame['screens'])
  self.assertTrue(any(w['code']=='archived-note-log-tab' for w in frame['warnings']))
  self.assertFalse([p for p in frame['panels'] if p['screen'][:6] in archived])
  with self.assertRaisesRegex(ValueError,'archived'):frames.definition('AR2810MASTER')

 def test_archived_work_order_notes_menu_is_disabled(self):
  from erp import navigation
  from erp.migration_policy import archived_note_log_tables
  from erp.auth import legacy_profile
  graph=navigation.graph({**legacy_profile('PET010'),'studio':True})
  key='JAVA:WoMenu:btnReturnedOrders1'
  # Existing feature/access gates may hide the whole Work Order menu. When
  # visible, the preserved link must explain the archive and expose no route.
  for item in [i for page in graph['pages'].values() for i in page['items'] if i['id']==key]:
   self.assertEqual(item['kind'],'unavailable');self.assertEqual(item['declaredKind'],'browser');self.assertIn('archived',item['reason'])
  self.assertNotIn(key,graph['routes'])
  archived=archived_note_log_tables()
  self.assertFalse([s for s in graph['screens'] if s[:6] in archived])
  self.assertFalse([r for r in graph['routes'].values() if r.get('table') in archived])

if __name__=='__main__':unittest.main()
