"""Apply the user's workflo keep-list to the missing-table review only."""
import json
from erp.db import query,connect,ROOT

def run():
 plan=json.loads((ROOT.parent/'java-class-workflo-cleanup-plan.json').read_text())
 report_path=ROOT.parent/'java-class-workflo-cleanup.json'
 if report_path.exists():print(report_path.read_text());return
 keys=[e['javaClass'] for t in plan['remove'] for e in t['entries']]
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text())
 source=query('SELECT s.*,m.backing_table FROM sources s JOIN c5_migration_sources m ON m.source_id=s.id WHERE s.table_id=%s',('AZ1036',))
 assert len(source)==1
 s=source[0];sid=s['id'];placeholders=','.join(['%s']*len(keys))
 records=query('SELECT key_hash,key_text,strings FROM legacy_records WHERE source_id=%s AND TRIM(key_text) IN ('+placeholders+')',[sid,*keys])
 assert len(records)==len(keys),'Review source changed; rebuild the plan before applying'
 removed_ids={t['table'] for t in plan['remove']}
 for r in records:
  values=json.loads(r['strings']) if isinstance(r['strings'],str) else r['strings']
  assert ''.join(v.strip() for v in values[2:4]) in removed_ids
 report={'authorization':'User-provided 129 workflo IDs to keep; other entries from missing-table review confirmed obsolete','scope':plan['scope'],'preservedTransientObjects':['MF4999'],'removedTableIds':sorted(removed_ids),'removedRecords':len(records),'removedJavaClasses':sorted(keys),'sourceId':sid,'originalFilesUnchanged':True}
 with connect() as db,db.cursor() as q:
  q.execute('CREATE TABLE IF NOT EXISTS cleared_legacy_records LIKE legacy_records');db.begin()
  try:
   issues=0
   for r in records:
    args=(sid,r['key_hash'])
    q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',args)
    q.execute('DELETE FROM `'+s['backing_table']+'` WHERE __legacy_hash=%s',(r['key_hash'],))
    q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s',args);issues+=q.rowcount
    q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_hash=%s',args)
   after=s['row_count']-len(records)
   q.execute('UPDATE sources SET row_count=%s,revision=revision+1 WHERE id=%s',(after,sid))
   q.execute('UPDATE c5_migration_sources SET row_count=%s,source_revision=%s WHERE source_id=%s',(after,s['revision']+1,sid))
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 report['removedIssueRows']=issues
 manifest['tables'].append({'table':'AZ1036','sourceId':sid,'operation':'partial_registry_cleanup','before':{'revision':s['revision'],'sha':s['export_sha'],'rows':s['row_count']},'after':{'revision':s['revision']+1,'sha':s['export_sha'],'rows':after},'removedRecords':len(records),'removedIssueRows':issues})
 manifest_path.write_text(json.dumps(manifest,indent=2));report_path.write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
 from retire_legacy_notes_trace import run as scope
 scope()
if __name__=='__main__':run()
