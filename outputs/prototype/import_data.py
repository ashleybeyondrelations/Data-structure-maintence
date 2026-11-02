"""Lossless, namespace-preserving import of verified legacy exports. Re-runnable per source."""
import argparse,hashlib,json,time,subprocess
from pathlib import Path
from erp.db import connect,ROOT
EXPORT=Path('/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/table-export')
META={'AZ1001','AZ1002','AZ1004','AZ1033','AZ1333','AZ1633','AZ1039','AZ1439','AZ1018','AZ1318','AZ1007','AZ1307','AZ1053','AZ1028'}
DDL=[
'''CREATE TABLE IF NOT EXISTS sources(id SMALLINT UNSIGNED PRIMARY KEY, path VARCHAR(255) UNIQUE, table_id VARCHAR(80), schema_json JSON, source_sha CHAR(64), export_sha CHAR(64), row_count BIGINT DEFAULT 0, revision BIGINT DEFAULT 0, metadata_file BOOLEAN DEFAULT FALSE, status VARCHAR(20) DEFAULT 'pending')''',
'''CREATE TABLE IF NOT EXISTS legacy_records(source_id SMALLINT UNSIGNED NOT NULL,key_hash BINARY(32) NOT NULL,key_bytes LONGBLOB NOT NULL,raw_record LONGBLOB NOT NULL,key_text TEXT COLLATE utf8mb4_bin NOT NULL,strings JSON,numbers JSON,description VARCHAR(512) DEFAULT '',PRIMARY KEY(source_id,key_hash),INDEX lookup_key(source_id,key_text(100)),INDEX lookup_description(source_id,description(80)),FOREIGN KEY(source_id) REFERENCES sources(id))''',
'''CREATE TABLE IF NOT EXISTS preserved_text_files(path VARCHAR(255) PRIMARY KEY,content LONGBLOB NOT NULL,sha256 CHAR(64) NOT NULL)''',
'''CREATE TABLE IF NOT EXISTS metadata_epoch(id INT PRIMARY KEY,revision BIGINT NOT NULL)''',
'''INSERT IGNORE INTO metadata_epoch VALUES(1,1)''',
'''CREATE TABLE IF NOT EXISTS layout_overrides(screen_id VARCHAR(128) PRIMARY KEY,definition JSON NOT NULL,revision BIGINT NOT NULL DEFAULT 1,updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)''',
'''CREATE TABLE IF NOT EXISTS prototype_drafts(id VARCHAR(64) PRIMARY KEY,screen_id VARCHAR(128) NOT NULL,record_key TEXT,values_json JSON NOT NULL,owner_user VARCHAR(64) NULL,updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)'''
]
def digest(p):
 h=hashlib.sha256()
 with p.open('rb') as f:
  for b in iter(lambda:f.read(1024*1024),b''):h.update(b)
 return h.hexdigest()
def escape(s):return s.replace('\\','\\\\').replace('\t','\\t').replace('\n','\\n').replace('\r','\\r').replace('\0','\\0')
def run():
 from erp.sql_storage import catalog
 if catalog():raise ValueError('SQL tables are authoritative. This initial-import tool cannot replace a migrated database.')
 a=argparse.ArgumentParser();a.add_argument('--all',action='store_true');args=a.parse_args()
 inv=json.loads((EXPORT/'inventory.json').read_text());inv=[e for e in inv if e.get('output') and Path(e['output']).suffix=='.tsv']
 with connect(True) as c,c.cursor() as q:
  for ddl in DDL:q.execute(ddl)
  # Stable priority: metadata and the initial business tables are usable before the full import ends.
  order=sorted(enumerate(inv,1),key=lambda x:(0 if x[1]['table_id'] in META and x[1]['relative'].startswith('data/') else 1 if x[1]['table_id'] in {'AA9001','MF4000','AA9069','AR2010','HR7020'} else 2,x[0]))
  total=0
  for sid,e in order:
   if e['type'] not in ['BBx mkeyed file','BBx direct file','BBx string file'] and not Path(e['output']).exists():
    content=Path(e['copy']).read_bytes();q.execute('INSERT INTO preserved_text_files(path,content,sha256) VALUES(%s,%s,%s) ON DUPLICATE KEY UPDATE content=VALUES(content),sha256=VALUES(sha256)',(e['relative'],content,hashlib.sha256(content).hexdigest()));continue
   if not args.all and not (e['table_id'] in META or e['table_id'] in {'AA9001','MF4000','AA9069','AR2010','HR7020'}):continue
   p=Path(e['output']);sha=digest(p);sc=e.get('schema');meta=e['table_id'] in META
   q.execute('SELECT export_sha,row_count,status FROM sources WHERE id=%s',(sid,));prev=q.fetchone()
   if prev and prev['export_sha']==sha and prev['status']=='complete':total+=prev['row_count'];continue
   q.execute('INSERT INTO sources(id,path,table_id,schema_json,source_sha,metadata_file) VALUES(%s,%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE schema_json=VALUES(schema_json),source_sha=VALUES(source_sha),metadata_file=VALUES(metadata_file),status="pending"',(sid,e['relative'],e['table_id'],json.dumps(sc),e['sha256'],meta))
   q.execute('DELETE FROM legacy_records WHERE source_id=%s',(sid,))
   tmp=ROOT.parents[1]/'work/load-current.tsv';count=0
   with p.open() as source,tmp.open('w') as target:
    for line in source:
     parts=line.rstrip('\n').split('\t');key=bytes.fromhex(parts[0]);strings=numbers=None
     if sc:
      n=sc['string_upper']+1;strings=[bytes.fromhex(v).decode('latin1') for v in parts[2:2+n]];numbers=parts[2+n:]
      if len(numbers)!=sc['numeric_upper']+1:raise ValueError(f'Invalid exported shape: {e["relative"]}')
     desc=(strings[1].strip() if strings and len(strings)>1 else '')[:512]
     values=[str(sid),hashlib.sha256(key).hexdigest(),parts[0],parts[1],key.decode('latin1'),json.dumps(strings,ensure_ascii=True,separators=(',',':')),json.dumps(numbers,separators=(',',':')),desc]
     target.write('\t'.join(escape(x) for x in values)+'\n');count+=1
   c.begin()
   try:
    q.execute('''LOAD DATA LOCAL INFILE %s INTO TABLE legacy_records CHARACTER SET utf8mb4 FIELDS TERMINATED BY '\\t' ESCAPED BY '\\\\' LINES TERMINATED BY '\\n' (@source,@hash,@key,@raw,@text,@s,@n,@desc) SET source_id=@source,key_hash=UNHEX(@hash),key_bytes=UNHEX(@key),raw_record=UNHEX(@raw),key_text=@text,strings=CAST(@s AS JSON),numbers=CAST(@n AS JSON),description=@desc''',(str(tmp),))
    q.execute('SELECT COUNT(*) n FROM legacy_records WHERE source_id=%s',(sid,));actual=q.fetchone()['n']
    if actual!=count:raise ValueError(f'Count mismatch {e["relative"]}: {actual}/{count}')
    q.execute('UPDATE sources SET export_sha=%s,row_count=%s,revision=revision+1,status="complete" WHERE id=%s',(sha,count,sid));c.commit()
   except: c.rollback();raise
   total+=count
   print(json.dumps({'source':e['relative'],'rows':count,'total_completed_rows':total}),flush=True)
  # Direct SQL metadata mutations invalidate runtime definitions, too.
  for action in ['INSERT','UPDATE','DELETE']:
   name='metadata_'+action.lower();q.execute('SELECT 1 FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() AND TRIGGER_NAME=%s',(name,))
   if not q.fetchone():
    prefix='OLD' if action=='DELETE' else 'NEW'
    trigger=f'CREATE TRIGGER {name} AFTER {action} ON legacy_records FOR EACH ROW BEGIN IF (SELECT metadata_file FROM sources WHERE id={prefix}.source_id) THEN UPDATE metadata_epoch SET revision=revision+1 WHERE id=1; END IF; END'
    subprocess.run(['docker','exec','-i','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot bdk'],input='DELIMITER $$\n'+trigger+'$$\n',text=True,check=True)
  q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  q.execute('SELECT COUNT(*) files,SUM(row_count) records,SUM(schema_json IS NULL OR JSON_TYPE(schema_json)="NULL") unresolved FROM sources WHERE status="complete"');report={k:int(v or 0) for k,v in q.fetchone().items()}
  report.update(status='complete',full_import=args.all,raw_bytes_preserved=True,source_checksums_from_verified_inventory=True)
  (ROOT.parent/'mysql-import-report.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(report),flush=True)
if __name__=='__main__':run()
