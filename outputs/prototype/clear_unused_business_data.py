"""User-authorized clearing of unused imported ERP data; original files unchanged."""
import json
from erp.db import connect,query,ROOT
TABLES=('M24005','M24022','MF4470','M24016','MF4609')
def run():
 rows=query('SELECT s.*,m.backing_table FROM sources s LEFT JOIN c5_migration_sources m ON m.source_id=s.id WHERE s.table_id IN ('+','.join(['%s']*len(TABLES))+')',TABLES)
 path=ROOT.parent/'unused-business-data-clearing.json'
 report=json.loads(path.read_text()) if path.exists() else {'authorization':'User confirmed selected tables are unused in current BDK and authorized clearing records','originalFilesUnchanged':True,'tables':[]}
 completed={r['sourceId'] for r in report['tables']}
 rows=[r for r in rows if r['id'] not in completed]
 with connect() as db,db.cursor() as q:
  q.execute('CREATE TABLE IF NOT EXISTS cleared_legacy_records LIKE legacy_records')
  db.begin()
  try:
   for r in rows:
    sid=r['id'];before={'revision':r['revision'],'sha':r['export_sha'],'rows':r['row_count']}
    q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s',(sid,))
    if r['backing_table']:q.execute('DELETE FROM `'+r['backing_table']+'`')
    q.execute('DELETE FROM legacy_records WHERE source_id=%s',(sid,))
    q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s',(sid,));issues=q.rowcount
    q.execute('UPDATE sources SET row_count=0,revision=revision+1 WHERE id=%s',(sid,))
    q.execute('UPDATE c5_migration_sources SET row_count=0,source_revision=%s WHERE source_id=%s',(r['revision']+1,sid))
    report['tables'].append({'table':r['table_id'],'sourceId':sid,'before':before,'after':{'revision':r['revision']+1,'sha':r['export_sha'],'rows':0},'removedRecords':r['row_count'],'removedIssueRows':issues})
   db.commit()
  except BaseException:db.rollback();raise
 path.write_text(json.dumps(report,indent=2));print(path.read_text())
 from retire_legacy_notes_trace import run as scope
 scope()
if __name__=='__main__':run()
