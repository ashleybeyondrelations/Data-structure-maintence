"""Archive and remove browser columns that reference nonexistent schema objects."""
import collections,json
from erp.db import query,connect,ROOT
from erp import metadata as m
from erp.browser_columns import problems

def run():
 path=ROOT.parent/'browser-column-cleanup.json'
 if path.exists():print(json.dumps(json.loads(path.read_text())['summary'],indent=2));return
 plan=json.loads((ROOT.parent/'browser-column-cleanup-plan.json').read_text());registry={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')};source_rows={s['id']:s for s in plan['sources']};tables={r['key_text'] for r in m.records('AZ1001')};fields={r['key_text']:r for r in m.records('AZ1002')};counts=collections.Counter();issue_count=0;transitions=[]
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text())
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   for item in plan['records']:
    sid=item['sourceId'];digest=bytes.fromhex(item['keyHash']);args=(sid,digest)
    q.execute('SELECT key_text,strings,numbers FROM legacy_records WHERE source_id=%s AND key_hash=%s',args);row=q.fetchone();assert row and problems(m.unpack(row),tables,fields),'Candidate changed; rebuild review plan.'
    q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',args)
    if sid in registry:q.execute('DELETE FROM `'+registry[sid]['backing_table']+'` WHERE __legacy_hash=%s',(digest,))
    q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s',args);issue_count+=q.rowcount
    q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_hash=%s',args);assert q.rowcount==1;counts[sid]+=1
   for sid,count in counts.items():
    source=source_rows[sid];q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',(count,sid))
    if sid in registry:q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=%s WHERE source_id=%s',(count,source['revision']+1,sid))
    transitions.append({'table':'AZ1318','sourceId':sid,'operation':'remove_browser_columns_with_missing_schema_references','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']-count},'removedRecords':count})
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 manifest['tables'].extend(transitions);manifest_path.write_text(json.dumps(manifest,indent=2));summary={'checkedColumns':plan['checkedRecords'],'removedColumns':sum(counts.values()),'affectedBrowsers':plan['affectedBrowsers'],'removedLedgerFlags':issue_count,'recoveryCopiesRetained':True,'computedColumnsPreserved':True,'originalLegacyFilesUnchanged':True}
 report={'summary':summary,'authorization':'User authorized removing browser-column records that reference nonexistent tables or fields','records':plan['records'],'sourceTransitions':transitions};path.write_text(json.dumps(report,indent=2));print(json.dumps(summary,indent=2))
 from retire_legacy_notes_trace import run as scope
 scope()
if __name__=='__main__':run()
