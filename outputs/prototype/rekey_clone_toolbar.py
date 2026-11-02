"""Set the confirmed blank Clone Tool ID to unused numeric ID 3."""
import hashlib,json
from erp.db import query,connect,ROOT

def run():
 path=ROOT.parent/'clone-toolbar-rekey.json'
 if path.exists():print(path.read_text());return
 old='AP3089MASTER  ';new='AP3089MASTER03';sid=206
 source=query('SELECT * FROM sources WHERE id=%s',(sid,))[0]
 row=query('SELECT * FROM legacy_records WHERE source_id=%s AND key_text=%s',(sid,old))[0]
 assert not query('SELECT 1 FROM legacy_records WHERE source_id=%s AND key_text=%s',(sid,new))
 # Both packed and converted business-key uniqueness must be free.
 assert not query('SELECT 1 FROM c5_numeric_206 WHERE moduleId=%s AND tableId=%s AND toolbarId=%s AND toolbarToolId=%s',('AP',3089,'MASTER',3))
 new_hash=hashlib.sha256(new.encode('latin1')).digest()
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text())
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',(sid,row['key_hash']))
   q.execute('UPDATE c5_numeric_206 SET __legacy_hash=%s,__legacy_key=%s,toolbarToolId=3 WHERE __legacy_hash=%s',(new_hash,new,row['key_hash']));assert q.rowcount==1
   q.execute("UPDATE legacy_records SET key_hash=%s,key_bytes=%s,key_text=%s,strings=JSON_SET(strings,'$[0]',%s) WHERE source_id=%s AND key_hash=%s",(new_hash,new.encode('latin1'),new,new,sid,row['key_hash']));assert q.rowcount==1
   q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s AND field_id=%s',(sid,row['key_hash'],'AZ1312C003'));assert q.rowcount==1
   q.execute('UPDATE sources SET revision=revision+1 WHERE id=%s',(sid,))
   q.execute('UPDATE c5_migration_sources SET source_revision=%s WHERE source_id=%s',(source['revision']+1,sid))
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 transition={'table':'AZ1312','sourceId':sid,'operation':'rekey_blank_clone_toolbar_tool_to_3','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']},'oldKey':old,'newKey':new,'changedRecords':1}
 manifest['tables'].append(transition);manifest_path.write_text(json.dumps(manifest,indent=2))
 report={'authorization':'User selected a different unused ID because ID 1 belongs to Edit; use first unused ID 3','oldKey':old,'newKey':new,'childValue':3,'existingEdit1AndClone10Preserved':True,'originalLegacyFilesUnchanged':True,'originalRawPayloadRetained':True,'sourceTransition':transition};path.write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
 from retire_legacy_notes_trace import run as scope
 scope()
if __name__=='__main__':run()
