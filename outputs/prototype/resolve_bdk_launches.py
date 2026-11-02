"""Materialize code-confirmed BDK toolbar targets as native container relations."""
import hashlib,json
from erp import metadata as m
from erp.db import ROOT,query,connect
from retire_screen_classes import encoded

def run():
 from erp.dictionary_schema import available
 if available():raise ValueError('This initial migration tool is retired. Edit native container/toolbar metadata instead.')
 report_path=ROOT.parent/'bdk-launch-resolution.json'
 if report_path.exists():print(json.dumps(json.loads(report_path.read_text())['summary'],indent=2));return
 plan=json.loads((ROOT.parents[1]/'work/legacy-launch-plan.json').read_text());source=m.source('AZ1039');sid=source['id'];frames={r['key_text']:r for r in m.records('AZ1039')};contents={r['key_text']:r for r in m.records('AZ1033')};tables={r['key_text'] for r in m.records('AZ1001')};template=next(iter(frames.values()));valid=[r for r in plan['resolved'] if r['target'][:6] in tables];excluded=[r for r in plan['resolved'] if r['target'][:6] not in tables];wrappers=sorted({r['target'] for r in valid}-frames.keys());transitions=[]
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text())
 with connect() as db,db.cursor() as q:
  q.execute('CREATE TABLE IF NOT EXISTS toolbar_target_provenance(toolbar_key VARCHAR(64) PRIMARY KEY,program_id VARCHAR(64) NOT NULL,content_key VARCHAR(128) NOT NULL,evidence TEXT NOT NULL,listing_sha CHAR(64),FOREIGN KEY(toolbar_key) REFERENCES toolbar_frame_targets(toolbar_key) ON DELETE CASCADE)')
  db.begin()
  try:
   for key in wrappers:
    strings=['']*len(template['strings']);numbers=['0']*len(template['numbers']);strings[0]=key;strings[1]=contents[key]['strings'][1];strings[15]=key[6:];kb=key.encode('latin1');digest=hashlib.sha256(kb).digest()
    q.execute('INSERT INTO legacy_records(source_id,key_hash,key_bytes,raw_record,key_text,strings,numbers,description) VALUES(%s,%s,%s,%s,%s,%s,%s,%s)',(sid,digest,kb,encoded(strings,numbers,0),key,json.dumps(strings),json.dumps(numbers),strings[1]))
    q.execute('INSERT INTO c5_numeric_41(__legacy_hash,__legacy_key,moduleId,tableId,javaFrameId) VALUES(%s,%s,%s,%s,%s)',(digest,key,key[:2],int(key[2:6]),key[6:]))
   for r in valid:
    key=r['target'];q.execute('INSERT INTO toolbar_frame_targets(toolbar_key,frame_id,tab_id,legacy_class,origin,container_module,container_table,container_id) VALUES(%s,%s,NULL,NULL,%s,%s,%s,%s)',(r['toolbar'],key,'bdk_program',key[:2],int(key[2:6]),key[6:]));listing=ROOT.parents[1]/'work/legacy-launch-listings'/r['program'];sha=hashlib.sha256(listing.read_bytes()).hexdigest() if listing.exists() else None
    q.execute('INSERT INTO toolbar_target_provenance VALUES(%s,%s,%s,%s,%s)',(r['toolbar'],r['program'],key,r['evidence'],sha))
   if wrappers:
    q.execute('UPDATE sources SET revision=revision+1,row_count=row_count+%s WHERE id=%s',(len(wrappers),sid));q.execute('UPDATE c5_migration_sources SET source_revision=source_revision+1,row_count=row_count+%s WHERE source_id=%s',(len(wrappers),sid));transitions.append({'table':'AZ1039','sourceId':sid,'operation':'confirmed_bdk_toolbar_containers','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']+len(wrappers)}})
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 manifest['tables'].extend(transitions);manifest_path.write_text(json.dumps(manifest,indent=2));report={'summary':{'resolvedActions':len(valid),'newContainers':len(wrappers),'reusedContainers':len({r['target'] for r in valid}&frames.keys()),'unresolvedProgramActions':len(plan['ambiguous']),'missingParentMetadata':len(excluded)},'createdContainers':wrappers,'resolved':valid,'unresolved':plan['ambiguous'],'excluded':excluded,'sourceTransitions':transitions,'behavior':'Containers render metadata and test drafts. Legacy business program logic is not executed.'};report_path.write_text(json.dumps(report,indent=2));print(json.dumps(report['summary'],indent=2))
if __name__=='__main__':run()
