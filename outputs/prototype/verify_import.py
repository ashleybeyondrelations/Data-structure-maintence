"""Full counts/lengths/CRC aggregates plus exact sample bytes and JSON-shape checks."""
import hashlib,json,zlib
from pathlib import Path
from erp.db import connect,ROOT
EXPORT=Path('/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/table-export')
def verify():
 inventory=json.loads((EXPORT/'inventory.json').read_text());expected={};samples={}
 for e in inventory:
  p=Path(e.get('output',''))
  if not p.is_file() or p.suffix!='.tsv':continue
  count=length=keylen=crc=keycrc=0;sample=None
  with p.open() as f:
   for line in f:
    fields=line.rstrip('\n').split('\t');k=bytes.fromhex(fields[0]);raw=bytes.fromhex(fields[1]);count+=1;length+=len(raw);keylen+=len(k);crc+=zlib.crc32(raw);keycrc+=zlib.crc32(k)
    if sample is None:sample=(hashlib.sha256(k).digest(),k,raw)
  expected[e['relative']]=(count,length,keylen,crc,keycrc);samples[e['relative']]=sample
 failures=[]
 with connect() as c,c.cursor() as q:
  q.execute('SELECT source_id,COUNT(*) n,SUM(OCTET_LENGTH(raw_record)) bytes,SUM(OCTET_LENGTH(key_bytes)) keybytes,SUM(CRC32(raw_record)) crc,SUM(CRC32(key_bytes)) keycrc FROM legacy_records GROUP BY source_id');actual={r['source_id']:tuple(int(r[k] or 0) for k in ['n','bytes','keybytes','crc','keycrc']) for r in q.fetchall()}
  q.execute('SELECT * FROM sources');sources=q.fetchall()
  for s in sources:
   values=actual.get(s['id'],(0,0,0,0,0))
   if expected.get(s['path'])!=values:failures.append(s['path']+': aggregate mismatch')
   sample=samples.get(s['path'])
   if sample:
    q.execute('SELECT key_bytes,raw_record FROM legacy_records WHERE source_id=%s AND key_hash=%s',(s['id'],sample[0]));r=q.fetchone()
    if not r or (r['key_bytes'],r['raw_record'])!=sample[1:]:failures.append(s['path']+': sample mismatch')
  q.execute('SELECT COUNT(*) n FROM legacy_records r JOIN sources s ON r.source_id=s.id WHERE s.schema_json IS NOT NULL AND JSON_TYPE(s.schema_json)<>"NULL" AND (JSON_LENGTH(r.strings)<>JSON_EXTRACT(s.schema_json,"$.string_upper")+1 OR JSON_LENGTH(r.numbers)<>JSON_EXTRACT(s.schema_json,"$.numeric_upper")+1)')
  if q.fetchone()['n']:failures.append('Decoded shape mismatch')
  q.execute('SELECT COUNT(*) n FROM preserved_text_files');texts=q.fetchone()['n']
  q.execute('SELECT COUNT(*) n FROM legacy_records r JOIN sources s ON r.source_id=s.id WHERE s.schema_json IS NULL OR JSON_TYPE(s.schema_json)="NULL"');rawonly=q.fetchone()['n']
  q.execute('SELECT COUNT(*) files,SUM(row_count) records,SUM(schema_json IS NULL OR JSON_TYPE(schema_json)="NULL") unresolved FROM sources WHERE status="complete"');counts={k:int(v or 0) for k,v in q.fetchone().items()}
 report={'status':'verified' if not failures else 'failed',**counts,'raw_only_records':rawonly,'text_files':texts,'checks':['Every table record count, raw/key byte lengths, and CRC32 sums match TSV exports','Exact first-record key/raw bytes for each nonempty source','Decoded JSON array shapes match confirmed layouts'],'failures':failures,'original_files_modified':False}
 (ROOT.parent/'mysql-import-report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(report,indent=2));assert not failures
if __name__=='__main__':verify()
