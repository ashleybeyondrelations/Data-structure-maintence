"""User-authorized retirement of four stale legacy tab-focus launch records."""
import json
from erp.db import query,connect,ROOT
KEYS=('EDITMF4002PLATER','EDITMF4002REVIEW','EDITMF4002HEATER','EDITM14005MASTER TAB 2')
def run():
 path=ROOT.parent/'stale-frame-tab-cleanup.json'
 if path.exists():print(path.read_text());return
 source=query('SELECT s.*,m.backing_table FROM sources s JOIN c5_migration_sources m ON m.source_id=s.id WHERE s.table_id=%s',('AZ1036',))[0];sid=source['id'];slots=','.join(['%s']*len(KEYS))
 rows=query('SELECT key_hash,key_text FROM legacy_records WHERE source_id=%s AND TRIM(key_text) IN ('+slots+')',[sid,*KEYS]);assert len(rows)==4
 targets=query('SELECT * FROM toolbar_frame_targets WHERE legacy_class IN ('+slots+") AND origin='legacy_import' AND tab_id<>''",KEYS)
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text());removed_issues=0
 with connect() as db,db.cursor() as q:
  q.execute('CREATE TABLE IF NOT EXISTS retired_toolbar_frame_targets LIKE toolbar_frame_targets');db.begin()
  try:
   for target in targets:
    q.execute('INSERT IGNORE INTO retired_toolbar_frame_targets SELECT * FROM toolbar_frame_targets WHERE toolbar_key=%s',(target['toolbar_key'],))
    q.execute("UPDATE toolbar_frame_targets SET tab_id='' WHERE toolbar_key=%s",(target['toolbar_key'],))
   for row in rows:
    args=(sid,row['key_hash']);q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',args)
    q.execute('DELETE FROM `'+source['backing_table']+'` WHERE __legacy_hash=%s',(row['key_hash'],))
    q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s',args);removed_issues+=q.rowcount
    q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_hash=%s',args)
   q.execute('UPDATE sources SET row_count=row_count-4,revision=revision+1 WHERE id=%s',(sid,))
   q.execute('UPDATE c5_migration_sources SET row_count=row_count-4,source_revision=%s WHERE source_id=%s',(source['revision']+1,sid))
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 change={'table':'AZ1036','sourceId':sid,'operation':'remove_stale_tab_focus_launchers','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']-4},'removedRecords':4,'removedIssueRows':removed_issues}
 manifest['tables'].append(change);manifest_path.write_text(json.dumps(manifest,indent=2))
 report={'authorization':'User confirmed stale tab-focus data and asked to clear the records','removedClasses':KEYS,'clearedToolbarTabFocus':targets,'framesAndTabsUnchanged':True,'originalFilesUnchanged':True,'sourceTransition':change}
 path.write_text(json.dumps(report,indent=2));print(json.dumps({'removedClasses':len(KEYS),'clearedToolbarTabFocus':len(targets),'removedIssueRows':removed_issues}))
 from retire_legacy_notes_trace import run as scope
 scope()
if __name__=='__main__':run()
