"""Remove the user-confirmed bad zero-length Filter key, preserving a recovery row."""
import collections,json
from erp.db import query,connect,ROOT

def run():
 path=ROOT.parent/'empty-filter-cleanup.json'
 if path.exists():print(path.read_text());return
 source=query('SELECT s.*,m.backing_table FROM sources s JOIN c5_migration_sources m ON m.source_id=s.id WHERE s.path=%s',('dataJ/AZ1005J',))[0];sid=source['id'];backing=source['backing_table'];row=query('SELECT key_hash FROM legacy_records WHERE source_id=%s AND OCTET_LENGTH(key_bytes)=0',(sid,))[0]
 incoming=query('SELECT TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s ORDER BY TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION',(backing,));groups=collections.defaultdict(list)
 for part in incoming:groups[(part['TABLE_NAME'],part['CONSTRAINT_NAME'])].append(part)
 for (child,name),parts in groups.items():
  join=' AND '.join('c.`'+p['COLUMN_NAME']+'`=p.`'+p['REFERENCED_COLUMN_NAME']+'`' for p in parts)
  if query('SELECT COUNT(*) n FROM `'+child+'` c JOIN `'+backing+'` p ON '+join+' WHERE p.__legacy_hash=%s',(row['key_hash'],))[0]['n']:raise ValueError('Dependent records need review: '+name)
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text())
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   args=(sid,row['key_hash']);q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',args)
   q.execute('DELETE FROM `'+backing+'` WHERE __legacy_hash=%s',(row['key_hash'],));assert q.rowcount==1
   q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s',args);issues=q.rowcount
   q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_hash=%s',args);assert q.rowcount==1
   q.execute('UPDATE sources SET row_count=row_count-1,revision=revision+1 WHERE id=%s',(sid,))
   q.execute('UPDATE c5_migration_sources SET row_count=row_count-1,source_revision=%s WHERE source_id=%s',(source['revision']+1,sid))
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 change={'table':'AZ1005','sourceId':sid,'operation':'remove_bad_zero_length_filter_key','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']-1},'removedRecords':1}
 manifest['tables'].append(change);manifest_path.write_text(json.dumps(manifest,indent=2));report={'authorization':'User confirmed zero-length Filter record is bad data','source':source['path'],'removedKey':'','removedLedgerFlags':issues,'dependentRecords':0,'recoveryCopyRetained':True,'originalLegacyFilesUnchanged':True,'sourceTransition':change};path.write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
 from retire_legacy_notes_trace import run as scope
 scope()
if __name__=='__main__':run()
