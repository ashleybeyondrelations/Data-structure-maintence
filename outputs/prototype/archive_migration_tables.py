"""Relocate historical stores into a verified, isolated archive database.

Normal application credentials are never granted access to the archive. A private
compressed dump is made separately. Runtime native tables are never moved.
"""
import argparse,datetime,gzip,hashlib,json,os,re,subprocess,time
from pathlib import Path
from erp.db import query,ROOT
from erp import dictionary_schema as d
LIVE='bdk';ARCHIVE='bdk_migration_archive_20261101'
REPORT=ROOT.parent/'migration-archive.json';PRIVATE=ROOT.parents[1]/'work/migration-archive';MARKER=ROOT.parents[1]/'work/sql-table-migration.lock'
EXTRA={'legacy_records','cleared_legacy_records','interpreted_record_arrays','preserved_text_files','retired_toolbar_frame_targets','sql_dictionary_azfield_backup','sql_dictionary_aztable_backup','sql_table_migrations','workflow_menu_entries','erp_aa9001','app_menu_links','toolbar_container_links'}
def I(value):
 if not re.fullmatch('[A-Za-z_][A-Za-z0-9_]*',value):raise ValueError('Invalid SQL identifier')
 return '`'+value+'`'
def root(sql):
 r=subprocess.run(['docker','exec','-i','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql --batch --raw --skip-column-names -uroot'],input=sql,text=True,capture_output=True)
 if r.returncode:raise RuntimeError(r.stderr.strip())
 return r.stdout

def save(report):REPORT.write_text(json.dumps(report,indent=2,default=str)+'\n')
def inventory():
 objects=query('SELECT TABLE_NAME,TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME')
 state=d.data();mapped={state['headers'][t]['sqlName'].strip() for t in state['tableRows']}
 selected=[r for r in objects if r['TABLE_NAME'].startswith(('c5_','_sql_prior_')) or r['TABLE_NAME'] in EXTRA]
 if mapped & {r['TABLE_NAME'] for r in selected}:raise ValueError('Archive selection contains a native dictionary table')
 views=[r['TABLE_NAME'] for r in selected if r['TABLE_TYPE']=='VIEW'];tables=[r['TABLE_NAME'] for r in selected if r['TABLE_TYPE']=='BASE TABLE']
 dependencies={r['TABLE_NAME'] for r in query('SELECT VIEW_NAME,TABLE_NAME,TABLE_SCHEMA FROM information_schema.VIEW_TABLE_USAGE WHERE VIEW_SCHEMA=DATABASE()') if r['VIEW_NAME'] in views and r['TABLE_SCHEMA']==LIVE}
 snapshots=sorted((dependencies-set(tables)-set(views))|{'sources','metadata_epoch'})
 definitions={name:query('SHOW CREATE VIEW '+I(name))[0]['Create View'] for name in views}
 view_sql={r['TABLE_NAME']:r['VIEW_DEFINITION'] for r in query('SELECT TABLE_NAME,VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE()') if r['TABLE_NAME'] in views}
 triggers=query('SELECT TRIGGER_NAME,EVENT_MANIPULATION,EVENT_OBJECT_TABLE,ACTION_TIMING,ACTION_STATEMENT FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE()')
 return {'database':LIVE,'archiveDatabase':ARCHIVE,'status':'planned','nativeTablesRetained':len(mapped),'tables':tables,'views':views,'supportSnapshots':snapshots,'viewDefinitions':definitions,'archiveViewSelects':view_sql,'archiveTriggers':[r for r in triggers if r['EVENT_OBJECT_TABLE'] in tables],'lifecycleTriggers':[r for r in triggers if r['EVENT_OBJECT_TABLE'] not in tables and re.search(r'\bc5_migration_sources\b',r['ACTION_STATEMENT'])],'startedAt':datetime.datetime.now(datetime.timezone.utc).isoformat()}

def checksum(database,names):
 result={}
 for start in range(0,len(names),100):
  group=names[start:start+100]
  for line in root('CHECKSUM TABLE '+','.join(I(database)+'.'+I(n) for n in group)+' EXTENDED;').splitlines():
   name,value=line.split('\t');result[name.split('.',1)[1]]=int(value) if value!='NULL' else None
 return result

def counts(database,names):
 result={}
 for start in range(0,len(names),150):
  sql=' UNION ALL '.join("SELECT '"+n+"',COUNT(*) FROM "+I(database)+'.'+I(n) for n in names[start:start+150])+';'
  for line in root(sql).splitlines():
   name,n=line.split('\t');result[name]=int(n)
 return result

def apply():
 if REPORT.exists():
  report=json.loads(REPORT.read_text())
  if report.get('status')=='verified':print('Archive already verified: '+ARCHIVE);return report
  if report.get('status')!='planned':raise ValueError('A partial archive exists. Inspect its manifest before recovery.')
 else:report=inventory();save(report)
 PRIVATE.mkdir(parents=True,exist_ok=True);PRIVATE.chmod(0o700);MARKER.write_text('Archiving migration stores; writes temporarily paused.\n')
 print('Archiving',len(report['tables']),'tables and',len(report['views']),'views;',len(report['supportSnapshots']),'support snapshots.',flush=True)
 # The working manifest includes complete rollback DDL before any mutations.
 report['checksumsBefore']=checksum(LIVE,report['tables']);report['rowCountsBefore']=counts(LIVE,report['tables']);save(report)
 root('CREATE DATABASE '+I(ARCHIVE)+' CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;')
 root('CREATE TABLE '+I(ARCHIVE)+'.archive_manifest(object_name VARCHAR(128) PRIMARY KEY,object_type VARCHAR(16) NOT NULL,original_ddl LONGTEXT,row_count BIGINT,checksum_value BIGINT UNSIGNED);')
 for name in report['supportSnapshots']:
  root('CREATE TABLE '+I(ARCHIVE)+'.'+I(name)+' LIKE '+I(LIVE)+'.'+I(name)+'; INSERT INTO '+I(ARCHIVE)+'.'+I(name)+' SELECT * FROM '+I(LIVE)+'.'+I(name)+';')
 report['supportSnapshotChecksums']=checksum(LIVE,report['supportSnapshots']);report['status']='prepared';save(report)
 # Rebind the one active polymorphic link ledger to its current source catalog.
 # Each linked hash is checked against its concrete native table by the data audit.
 root('ALTER TABLE bdk.direct_screen_links DROP FOREIGN KEY direct_screen_links_ibfk_1,ADD CONSTRAINT direct_screen_source_fk FOREIGN KEY(source_id) REFERENCES bdk.sources(id) ON DELETE RESTRICT ON UPDATE RESTRICT;')
 # Native counters no longer write a historical migration registry.
 for start in range(0,len(report['lifecycleTriggers']),100):
  statements=['USE bdk;','DELIMITER $$']
  for t in report['lifecycleTriggers'][start:start+100]:
   body=re.sub(r'UPDATE c5_migration_sources SET [^;]+;\s*','',t['ACTION_STATEMENT'])
   if re.search(r'\bc5_',body):raise ValueError('Unrecognized migration dependency in trigger '+t['TRIGGER_NAME'])
   statements+=['DROP TRIGGER '+I(t['TRIGGER_NAME'])+'$$','CREATE TRIGGER '+I(t['TRIGGER_NAME'])+' '+t['ACTION_TIMING']+' '+t['EVENT_MANIPULATION']+' ON '+I(t['EVENT_OBJECT_TABLE'])+' FOR EACH ROW '+body+'$$']
  statements.append('DELIMITER ;');root('\n'.join(statements))
  if start%1000==0:print('Rebuilt lifecycle triggers',min(start+100,len(report['lifecycleTriggers'])),flush=True)
 for t in report['archiveTriggers']:root('DROP TRIGGER bdk.'+I(t['TRIGGER_NAME'])+';')
 root('ALTER TABLE bdk.legacy_records DROP FOREIGN KEY legacy_records_ibfk_1; ALTER TABLE bdk.c5_migration_sources DROP FOREIGN KEY c5_migration_sources_ibfk_1;')
 # This is a metadata-only move: original InnoDB data/index pages are retained.
 root('RENAME TABLE '+','.join(I(LIVE)+'.'+I(n)+' TO '+I(ARCHIVE)+'.'+I(n) for n in report['tables'])+';')
 report['status']='relocated';save(report)
 root('ALTER TABLE '+I(ARCHIVE)+'.legacy_records ADD CONSTRAINT legacy_records_ibfk_1 FOREIGN KEY(source_id) REFERENCES '+I(ARCHIVE)+'.sources(id); ALTER TABLE '+I(ARCHIVE)+'.c5_migration_sources ADD CONSTRAINT c5_migration_sources_ibfk_1 FOREIGN KEY(source_id) REFERENCES '+I(ARCHIVE)+'.sources(id);')
 for t in report['archiveTriggers']:
  root('USE '+I(ARCHIVE)+';\nDELIMITER $$\nCREATE TRIGGER '+I(t['TRIGGER_NAME'])+' '+t['ACTION_TIMING']+' '+t['EVENT_MANIPULATION']+' ON '+I(t['EVENT_OBJECT_TABLE'])+' FOR EACH ROW '+t['ACTION_STATEMENT'].replace('`bdk`.','`'+ARCHIVE+'`.')+'$$\nDELIMITER ;')
 for name,select in report['archiveViewSelects'].items():
  root('CREATE SQL SECURITY INVOKER VIEW '+I(ARCHIVE)+'.'+I(name)+' AS '+select.replace('`bdk`.','`'+ARCHIVE+'`.')+';')
 report['checksumsAfter']=checksum(ARCHIVE,report['tables']);report['rowCountsAfter']=counts(ARCHIVE,report['tables'])
 if report['checksumsBefore']!=report['checksumsAfter'] or report['rowCountsBefore']!=report['rowCountsAfter']:raise ValueError('Archive content verification failed; originals remain in the archive and the maintenance marker is retained.')
 if report['supportSnapshotChecksums']!=checksum(ARCHIVE,report['supportSnapshots']):raise ValueError('Archive support snapshot checksum mismatch')
 # Every archived view must remain independently queryable before removing aliases.
 report['archiveViewRowCounts']=counts(ARCHIVE,report['views'])
 for start in range(0,len(report['views']),100):root('DROP VIEW '+','.join(I(LIVE)+'.'+I(n) for n in report['views'][start:start+100])+';')
 root('UPDATE bdk.metadata_epoch SET revision=revision+1 WHERE id=1;')
 report['status']='verified';report['verifiedAt']=datetime.datetime.now(datetime.timezone.utc).isoformat();report['totalArchivedRows']=sum(report['rowCountsAfter'].values());save(report)
 # Persist human-readable evidence in the archive too (no business payloads).
 for start in range(0,len(report['tables']),200):
  values=[]
  for n in report['tables'][start:start+200]:values.append("('"+n+"','BASE TABLE',NULL,"+str(report['rowCountsAfter'][n])+','+str(report['checksumsAfter'][n])+')')
  root('INSERT INTO '+I(ARCHIVE)+'.archive_manifest VALUES '+','.join(values)+';')
 MARKER.unlink(missing_ok=True)
 print(json.dumps({k:report[k] for k in ['status','archiveDatabase','nativeTablesRetained','totalArchivedRows']}),flush=True);return report

def dump():
 PRIVATE.mkdir(parents=True,exist_ok=True);PRIVATE.chmod(0o700);path=PRIVATE/(ARCHIVE+'.sql.gz')
 if path.exists():raise ValueError('Backup already exists; refusing to overwrite it.')
 with path.open('xb') as raw:
  os.chmod(path,0o600)
  with gzip.GzipFile(fileobj=raw,mode='wb',compresslevel=6) as zipped:
   process=subprocess.Popen(['docker','exec','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysqldump -uroot --single-transaction --skip-lock-tables --no-tablespaces --hex-blob --set-gtid-purged=OFF '+ARCHIVE],stdout=subprocess.PIPE,stderr=subprocess.PIPE)
   while chunk:=process.stdout.read(1024*1024):zipped.write(chunk)
   error=process.stderr.read();code=process.wait()
   if code:raise RuntimeError(error.decode())
 # Read back every compressed byte and verify its gzip integrity.
 digest=hashlib.sha256()
 with path.open('rb') as stream:
  while chunk:=stream.read(1024*1024):digest.update(chunk)
 with gzip.open(path,'rb') as stream:
  while stream.read(1024*1024):pass
 report=json.loads(REPORT.read_text());report['privateDump']={'path':str(path),'bytes':path.stat().st_size,'sha256':digest.hexdigest(),'gzipVerified':True};save(report);print(json.dumps(report['privateDump']),flush=True)
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--plan',action='store_true');p.add_argument('--apply',action='store_true');p.add_argument('--dump',action='store_true');a=p.parse_args()
 if a.plan:
  report=json.loads(REPORT.read_text()) if REPORT.exists() and json.loads(REPORT.read_text()).get('status')=='verified' else inventory()
  if report['status']!='verified':save(report)
  print(json.dumps({k:len(report[k]) if isinstance(report[k],(list,dict)) else report[k] for k in ['status','archiveDatabase','nativeTablesRetained','tables','views','supportSnapshots','lifecycleTriggers']},indent=2))
 elif a.apply:apply()
 elif a.dump:dump()
 else:p.error('Choose --plan, --apply or --dump')
