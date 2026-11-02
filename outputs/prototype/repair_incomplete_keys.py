"""Repair the 75 diagnosed active keys without renumbering legacy identities.

Inspection is the default. --apply makes a private SQL backup before any change.
The historical archive is neither queried nor modified.
"""
import argparse,copy,gzip,json,subprocess
from pathlib import Path
from erp.db import query,connect,ROOT
from erp import dictionary_schema as d,sql_storage as storage,native_schema
from archive_migration_tables import root,I,MARKER

FIELDS=['MF4317C001','AZ1312A020','M24009A017','M24009A018','M24009A019','M24009A020','HR7020A017']
REPORT=ROOT.parent/'incomplete-key-repair.json'
def run(apply=False,resume=False):
 specs={t:d.definition(t) for t in ['AZ1033','AZ1333','MF4317','AZ1312','M24009','HR7020']}
 selected={fid:next(c for c in specs[fid[:6]]['columns'] if c['field']==fid) for fid in FIELDS}
 rows={t:query('SELECT HEX(__legacy_hash) digest,__legacy_key FROM '+I(specs[t]['sqlName'])+' WHERE '+I('proBrowserItemsId' if t=='MF4317' else 'screenFormId')+' IS NULL') for t in ['AZ1033','AZ1333','MF4317']}
 report={'status':'planned','rows':rows,'textIdentifierFields':FIELDS,'reason':'Optional references erased shared screen keys; D-07 is an opaque Java/browser item identifier.'}
 if not apply:print(json.dumps(report,indent=2));return report
 if REPORT.exists() and json.loads(REPORT.read_text()).get('status')=='verified':
  assert all(not r for r in rows.values());print('Key repair already verified.');return
 assert len(rows['AZ1033'])==27 and len(rows['AZ1333'])==47
 assert [r['__legacy_key'] for r in rows['MF4317']]==['SCRIPTS     D-07']
 # Each recovered identity must be nonblank and unique, including existing rows.
 for t in ['AZ1033','AZ1333']:
  s=specs[t];keys=[next(c['name'] for c in s['columns'] if c['code']==code) for code in s['primaryKey']]
  expr=["COALESCE(screenFormId,TRIM(SUBSTRING(__legacy_key,7,6)))" if k=='screenFormId' else I(k) for k in keys]
  assert not query('SELECT 1 FROM '+I(s['sqlName'])+' GROUP BY '+','.join(expr)+' HAVING COUNT(*)>1 LIMIT 1')
  assert not query('SELECT 1 FROM '+I(s['sqlName'])+" WHERE screenFormId IS NULL AND TRIM(SUBSTRING(__legacy_key,7,6))='' LIMIT 1")
 for fid,c in selected.items():
  assert (query('SELECT MAX(CHAR_LENGTH('+I(c['name'])+')) n FROM '+I(specs[fid[:6]]['sqlName']))[0]['n'] or 0)<=4
 fks=query("SELECT TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE REFERENCED_TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME='mfProBrowserItems' ORDER BY TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION")
 from collections import defaultdict
 groups=defaultdict(list)
 for f in fks:groups[(f['TABLE_NAME'],f['CONSTRAINT_NAME'])].append(f)
 assert len(groups)==6
 trigger=query("SELECT * FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() AND EVENT_OBJECT_TABLE='mfProBrowserItems' AND ACTION_TIMING='BEFORE' AND EVENT_MANIPULATION='INSERT'")[0]
 backup=ROOT.parents[1]/'work/incomplete-key-backup.sql.gz'
 tables=sorted({s['sqlName'] for s in specs.values()}|{'azField','sql_dictionary_fields','sources','metadata_epoch'})
 if MARKER.exists() and not (resume and REPORT.exists() and json.loads(REPORT.read_text()).get('status')=='backed_up'):raise ValueError('Another SQL maintenance operation is active.')
 MARKER.write_text('Repairing incomplete native keys.\n')
 # Dump privileges remain separate from the application account.
 if not resume:
  with gzip.open(backup,'wb') as out:
   p=subprocess.Popen(['docker','exec','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysqldump -uroot --single-transaction --set-gtid-purged=OFF --no-tablespaces --triggers bdk '+' '.join(tables)],stdout=subprocess.PIPE,stderr=subprocess.PIPE)
   while chunk:=p.stdout.read(1024*1024):out.write(chunk)
   error=p.stderr.read();assert p.wait()==0,error.decode()
 elif not backup.exists():raise ValueError('The original SQL backup is required to resume.')
 backup.chmod(0o600);report.update(status='backed_up',backup=str(backup),foreignKeys=fks,originalTrigger=trigger['ACTION_STATEMENT'],originalColumns=selected)
 if not resume:REPORT.write_text(json.dumps(report,indent=2,default=str))
 for (table,name),parts in groups.items():root('USE bdk; ALTER TABLE '+I(table)+' DROP FOREIGN KEY '+I(name)+';')
 for fid,c in selected.items():
  new=copy.deepcopy(c);new.update(sqlType='varchar(4)',charset='utf8mb4',collation='utf8mb4_bin')
  root('USE bdk; ALTER TABLE '+I(specs[fid[:6]]['sqlName'])+' MODIFY '+native_schema.column_sql(new)+';')
 for (table,name),parts in groups.items():
  root('USE bdk; ALTER TABLE '+I(table)+' ADD CONSTRAINT '+I(name)+' FOREIGN KEY ('+','.join(I(p['COLUMN_NAME']) for p in parts)+') REFERENCES mfProBrowserItems ('+','.join(I(p['REFERENCED_COLUMN_NAME']) for p in parts)+') ON UPDATE NO ACTION ON DELETE NO ACTION;')
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   for t in ['AZ1033','AZ1333']:
    q.execute('UPDATE '+I(specs[t]['sqlName'])+" SET screenFormId=TRIM(SUBSTRING(__legacy_key,7,6)),_bdk_converted=JSON_SET(_bdk_converted,'$.C002',TRIM(SUBSTRING(__legacy_key,7,6))) WHERE screenFormId IS NULL")
    report[t+'Restored']=q.rowcount
   q.execute("UPDATE mfProBrowserItems SET proBrowserItemsId='D-07',_bdk_converted=JSON_SET(_bdk_converted,'$.C001','D-07') WHERE __legacy_key='SCRIPTS     D-07' AND proBrowserItemsId IS NULL")
   report['MF4317Restored']=q.rowcount
   for fid in FIELDS:
    q.execute("UPDATE azField SET fieldTypeId='C0',sQLDataType='VARCHAR',maximumLength=4,dataPrecision=0 WHERE fieldKey=%s",[fid])
    q.execute("UPDATE sql_dictionary_fields SET charset='utf8mb4',collation='utf8mb4_bin',`unsigned`=0 WHERE field_id=%s",[fid])
   db.commit()
  except BaseException:db.rollback();raise
 d.invalidate();storage.invalidate()
 # Recompile the INSERT key expression from the corrected live dictionary.
 spec=storage.definition(specs['MF4317']['source']);key=storage.key_expression(spec,'NEW',derive=True)
 old=trigger['ACTION_STATEMENT'];start=old.index('SET NEW.__legacy_key=')+len('SET NEW.__legacy_key=');end=old.index(';',start);body=old[:start]+key+old[end:]
 root('USE bdk;\nDELIMITER $$\nDROP TRIGGER '+I(trigger['TRIGGER_NAME'])+'$$\nCREATE TRIGGER '+I(trigger['TRIGGER_NAME'])+' BEFORE INSERT ON mfProBrowserItems FOR EACH ROW '+body+'$$\nDELIMITER ;')
 for t in specs:
  plan=d.plan(t);assert plan['matches'],(t,plan)
 assert all(query('SELECT COUNT(*) n FROM '+I(specs[t]['sqlName'])+' WHERE '+I('proBrowserItemsId' if t=='MF4317' else 'screenFormId')+' IS NULL')[0]['n']==0 for t in rows)
 report.update(status='verified',repairedRows=sum(report[t+'Restored'] for t in rows),schemaTablesVerified=list(specs))
 REPORT.write_text(json.dumps(report,indent=2,default=str));MARKER.unlink();print(json.dumps({k:v for k,v in report.items() if k in ['status','repairedRows','backup','schemaTablesVerified']},indent=2))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--apply',action='store_true');p.add_argument('--resume',action='store_true');args=p.parse_args();run(args.apply,args.resume)
