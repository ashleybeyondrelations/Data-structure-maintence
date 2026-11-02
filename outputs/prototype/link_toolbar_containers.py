"""Materialize toolbar-only wrappers and constrain resolved launches to AZ1039."""
import hashlib,json
from erp import metadata as m
from erp.db import ROOT,query,connect
from retire_screen_classes import encoded

def run():
 from erp.dictionary_schema import available
 if available():raise ValueError('This initial migration tool is retired. Edit native container/toolbar metadata instead.')
 report_path=ROOT.parent/'toolbar-container-links.json'
 if report_path.exists():
  print(report_path.read_text());return
 source=m.source('AZ1039');sid=source['id'];frames={r['key_text']:r for r in m.records('AZ1039')};contents={r['key_text']:r for r in m.records('AZ1033')};tables={r['key_text'] for r in m.records('AZ1001')};targets=query('SELECT * FROM toolbar_frame_targets');requested={r['frame_id'] for r in targets};wrappers=sorted(k for k in requested if k not in frames and k in contents and k[:6] in tables)
 template=next(iter(frames.values()));manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text());transitions=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   for key in wrappers:
    strings=['']*len(template['strings']);numbers=['0']*len(template['numbers']);strings[0]=key;strings[1]=contents[key]['strings'][1];strings[15]=key[6:];raw=encoded(strings,numbers,0);kb=key.encode('latin1');digest=hashlib.sha256(kb).digest()
    q.execute('INSERT INTO legacy_records(source_id,key_hash,key_bytes,raw_record,key_text,strings,numbers,description) VALUES(%s,%s,%s,%s,%s,%s,%s,%s)',(sid,digest,kb,raw,key,json.dumps(strings),json.dumps(numbers),strings[1]))
    q.execute('INSERT INTO c5_numeric_41(__legacy_hash,__legacy_key,moduleId,tableId,javaFrameId) VALUES(%s,%s,%s,%s,%s)',(digest,key,key[:2],int(key[2:6]),key[6:]))
   if wrappers:
    q.execute('UPDATE sources SET revision=revision+1,row_count=row_count+%s WHERE id=%s',(len(wrappers),sid));q.execute('UPDATE c5_migration_sources SET source_revision=source_revision+1,row_count=row_count+%s WHERE source_id=%s',(len(wrappers),sid));transitions.append({'table':'AZ1039','sourceId':sid,'operation':'toolbar_only_container_wrappers','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']+len(wrappers)}})
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
  # Match the native business key's types/collation exactly. All three columns
  # are populated together; unresolved requests retain their original frame_id.
  columns={r['COLUMN_NAME'] for r in query("SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='toolbar_frame_targets'")}
  if 'container_module' not in columns:q.execute('ALTER TABLE toolbar_frame_targets ADD container_module VARCHAR(2) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL, ADD container_table BIGINT NULL, ADD container_id VARCHAR(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NULL, ADD CONSTRAINT toolbar_container_complete CHECK ((container_module IS NULL AND container_table IS NULL AND container_id IS NULL) OR (container_module IS NOT NULL AND container_table IS NOT NULL AND container_id IS NOT NULL)), ADD CONSTRAINT toolbar_container_fk FOREIGN KEY(container_module,container_table,container_id) REFERENCES c5_numeric_41(moduleId,tableId,javaFrameId)')
  q.execute('UPDATE toolbar_frame_targets t LEFT JOIN c5_numeric_41 c ON c.__legacy_key=t.frame_id COLLATE utf8mb4_bin SET t.container_module=c.moduleId,t.container_table=c.tableId,t.container_id=c.javaFrameId')
 manifest['tables'].extend(transitions);manifest_path.write_text(json.dumps(manifest,indent=2))
 counts=query('SELECT COUNT(*) total,SUM(container_key IS NOT NULL) resolved,SUM(container_key IS NULL) unresolved FROM '+__import__('erp.relational_links',fromlist=['toolbar_links']).toolbar_links())[0];counts={k:int(v) for k,v in counts.items()}
 report={'summary':counts,'createdWrappers':[{'container':k,'content':k,'title':contents[k]['strings'][1].strip()} for k in wrappers],'scope':'Only BDK content explicitly requested by toolbar actions; existing containers reused. Other launch paths and tab-only content unchanged.','relation':'toolbar_frame_targets(container_module,container_table,container_id) -> AZ1039 native business key; unresolved requests remain nullable and unavailable.','unbuiltTargets':sorted(requested-set(frames)-set(wrappers)),'sourceTransitions':transitions}
 report_path.write_text(json.dumps(report,indent=2));print(json.dumps(report['summary'],indent=2))
if __name__=='__main__':run()
