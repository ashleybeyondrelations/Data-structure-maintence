"""Move superseded per-table notes/logs into the existing offline archive.

Selection follows dictionary flavor/policy, never table-name matching. Current
inline note columns and AA9088 application trace are outside this operation.
Descriptive AZ definitions remain available; live SQL bindings are unpublished.
"""
import argparse,datetime,gzip,hashlib,json,os,subprocess
from collections import Counter
from pathlib import Path
from erp.db import ROOT,query,connect
from erp import dictionary_schema as d,metadata as m,sql_storage
from erp.migration_policy import retired_kind
from archive_migration_tables import LIVE,ARCHIVE,PRIVATE,MARKER,I,root,counts,checksum

REPORT=ROOT.parent/'note-log-archive.json'
KINDS={'inline_notes','application_trace'}
def archived_name(name):
 result='retired_'+name
 return result if len(result)<=64 else result[:51]+'_'+hashlib.sha256(name.encode()).hexdigest()[:12]
def selected_tables(headers,mapped):
 return {t:retired_kind(h) for t,h in headers.items() if t in mapped and retired_kind(h) in KINDS}
def save(report):REPORT.write_text(json.dumps(report,indent=2,default=str)+'\n')
def inventory():
 state=d.data();headers={r['key_text']:r for r in m.records('AZ1001')};chosen=selected_tables(headers,state['tableRows']);objects={r['TABLE_NAME'] for r in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')}
 tables=[]
 for t,kind in sorted(chosen.items()):
  s=d.definition(t,_refresh=False);assert s['sqlName'] in objects
  tables.append({'metadataId':t,'kind':kind,'title':s['title'],'source':s['source'],'liveName':s['sqlName'],'archiveName':archived_name(s['sqlName'])})
 assert len({t['archiveName'] for t in tables})==len(tables)
 selected={t['liveName'] for t in tables};ids=set(chosen);sources={t['source'] for t in tables}
 fks=query('SELECT k.TABLE_NAME,k.CONSTRAINT_NAME,k.COLUMN_NAME,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME,r.UPDATE_RULE,r.DELETE_RULE FROM information_schema.KEY_COLUMN_USAGE k JOIN information_schema.REFERENTIAL_CONSTRAINTS r ON r.CONSTRAINT_SCHEMA=k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME=k.CONSTRAINT_NAME AND r.TABLE_NAME=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() ORDER BY k.TABLE_NAME,k.CONSTRAINT_NAME,k.ORDINAL_POSITION')
 inbound=[f for f in fks if f['REFERENCED_TABLE_NAME'] in selected and f['TABLE_NAME'] not in selected]
 if inbound:raise ValueError('Active SQL tables still reference legacy note/log tables: '+str(inbound))
 refs=[r for r in state['sql_dictionary_fields'] if r['reverse_source'] in sources and r['field_id'][:6] not in ids]
 if refs:raise ValueError('Active field adapters still reference selected tables.')
 logical=[r for r in state['sql_dictionary_keys'] if r['target_table'] in ids and r['table_id'] not in ids]
 if logical:raise ValueError('Active SQL key definitions still reference selected tables.')
 for ledger in ['direct_screen_links']:
  if query('SELECT 1 FROM '+I(ledger)+' WHERE source_id IN ('+','.join(['%s']*len(sources))+') LIMIT 1',list(sources)):raise ValueError('Active screen links still reference selected rows.')
 report={'status':'planned','archiveDatabase':ARCHIVE,'selectionPolicy':'Dictionary inline_notes and application_trace only; all rows, including complete keys. Active inline columns, AA9088 trace and obsolete relationship registry are retained.','tables':tables,'kinds':dict(Counter(chosen.values())),'foreignKeys':[f for f in fks if f['TABLE_NAME'] in selected],'triggers':[r for r in query('SELECT TRIGGER_NAME,EVENT_OBJECT_TABLE,ACTION_TIMING,EVENT_MANIPULATION,ACTION_STATEMENT FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE()') if r['EVENT_OBJECT_TABLE'] in selected],'originalDDL':{name:query('SHOW CREATE TABLE '+I(name))[0]['Create Table'] for name in sorted(selected)},'retainedTables':sorted(objects-selected),'startedAt':datetime.datetime.now(datetime.timezone.utc).isoformat()}
 return report

def dump(report):
 path=PRIVATE/'native-notes-logs-before-archive-20261101.sql.gz'
 if path.exists():
  if report.get('backup',{}).get('sha256')!=hashlib.file_digest(path.open('rb'),'sha256').hexdigest():raise ValueError('Backup already exists without a matching verified manifest.')
  return
 PRIVATE.mkdir(parents=True,exist_ok=True);PRIVATE.chmod(0o700)
 names=[t['liveName'] for t in report['tables']]+['azTable','azField','sources','metadata_epoch',*d.TABLES]
 partial=path.with_suffix('.partial');os.chmod(partial,0o600) if partial.exists() else None
 with partial.open('wb') as raw:
  os.chmod(partial,0o600)
  with gzip.GzipFile(fileobj=raw,mode='wb') as zipped:
   p=subprocess.Popen(['docker','exec','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysqldump -uroot --single-transaction --skip-lock-tables --no-tablespaces --hex-blob --set-gtid-purged=OFF bdk '+' '.join(names)],stdout=subprocess.PIPE,stderr=subprocess.PIPE)
   while chunk:=p.stdout.read(1024*1024):zipped.write(chunk)
   error=p.stderr.read();assert p.wait()==0,error.decode()
 with gzip.open(partial,'rb') as f:
  while f.read(1024*1024):pass
 digest=hashlib.file_digest(partial.open('rb'),'sha256').hexdigest();partial.rename(path)
 report['backup']={'path':str(path),'bytes':path.stat().st_size,'sha256':digest,'gzipVerified':True};save(report)

def snapshots(report):
 ids=','.join("'"+t['metadataId']+"'" for t in report['tables']);sids=','.join(str(t['source']) for t in report['tables'])
 filters={'azTable':'TRIM(tableKey) IN ('+ids+')','azField':'LEFT(fieldKey,6) IN ('+ids+')','sources':'id IN ('+sids+')'}
 for name in d.TABLES:filters[name]=('LEFT(field_id,6)' if name in ['sql_dictionary_fields','sql_dictionary_choices','sql_dictionary_reference_parts'] else 'table_id')+' IN ('+ids+')'
 result={}
 for name,where in filters.items():
  target='note_log_meta_'+name
  expected=query('SELECT COUNT(*) n FROM '+I(name)+' WHERE '+where)[0]['n']
  present=root("SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA='"+ARCHIVE+"' AND TABLE_NAME='"+target+"';").strip()=='1'
  if not present:root('CREATE TABLE '+I(ARCHIVE)+'.'+I(target)+' LIKE bdk.'+I(name)+';')
  # Kernel AZ tables contain generated compatibility columns. Let MySQL derive
  # those columns rather than trying to assign them during the snapshot.
  columns=query('SELECT COLUMN_NAME,GENERATION_EXPRESSION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY ORDINAL_POSITION',[name])
  stored=','.join(I(c['COLUMN_NAME']) for c in columns if not c['GENERATION_EXPRESSION'])
  if counts(ARCHIVE,[target])[target]==0 and expected:
   root('INSERT INTO '+I(ARCHIVE)+'.'+I(target)+' ('+stored+') SELECT '+stored+' FROM bdk.'+I(name)+' WHERE '+where+';')
  actual=counts(ARCHIVE,[target])[target]
  if actual!=expected:raise ValueError('Metadata snapshot mismatch: '+target)
  keys=[r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND CONSTRAINT_NAME=%s ORDER BY ORDINAL_POSITION',[name,'PRIMARY'])]
  assert keys
  join=' AND '.join('s.'+I(c)+' <=> t.'+I(c) for c in keys)
  equal=' AND '.join('s.'+I(c['COLUMN_NAME'])+' <=> t.'+I(c['COLUMN_NAME']) for c in columns)
  bad=int(root('SELECT COUNT(*) FROM (SELECT * FROM bdk.'+I(name)+' WHERE '+where+') s LEFT JOIN '+I(ARCHIVE)+'.'+I(target)+' t ON '+join+' WHERE t.'+I(keys[0])+' IS NULL OR NOT ('+equal+');').strip())
  if bad:raise ValueError('Metadata snapshot values differ: '+target)
  result[target]={'sourceTable':name,'rows':actual,'allColumnValuesVerified':True}
 report['metadataSnapshots']=result;save(report)

def apply():
 report=json.loads(REPORT.read_text()) if REPORT.exists() else inventory()
 if report['status']=='verified':print('Legacy note/log archive already verified.');return report
 if MARKER.exists() and not report.get('maintenanceStarted'):raise ValueError('Another SQL maintenance operation is active.')
 report['maintenanceStarted']=True;save(report);MARKER.write_text('Archiving retired note/log SQL tables.\n')
 names=[t['liveName'] for t in report['tables']];destinations=[t['archiveName'] for t in report['tables']]
 if report['status']=='planned':
  # Freeze and measure everything before removing any live structure.
  collisions=root("SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='"+ARCHIVE+"' AND TABLE_NAME IN ("+','.join("'"+n+"'" for n in destinations)+');')
  if collisions:raise ValueError('Archive destination names already exist: '+collisions)
  report['countsBefore']=counts(LIVE,names);report['checksumsBefore']=checksum(LIVE,names)
  protected=[n for n in report['retainedTables'] if n not in {*d.TABLES,'metadata_epoch'}]
  report['retainedChecksumsBefore']=checksum(LIVE,protected);save(report)
  print('Backing up',len(names),'tables,',sum(report['countsBefore'].values()),'rows.',flush=True);dump(report)
  report['status']='backed_up';save(report)
 if report['status']=='backed_up':
  snapshots(report);report['status']='prepared';save(report)
 if report['status']=='prepared':
  # Removing only archive-owned hooks/constraints makes the archive independent
  # of the live source counters, metadata epoch and business parents.
  existing={(r['TABLE_NAME'],r['CONSTRAINT_NAME']) for r in query('SELECT TABLE_NAME,CONSTRAINT_NAME FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE()')}
  drops=['ALTER TABLE bdk.'+I(table)+' DROP FOREIGN KEY '+I(name)+';' for table,name in sorted({(f['TABLE_NAME'],f['CONSTRAINT_NAME']) for f in report['foreignKeys']} & existing)]
  for start in range(0,len(drops),100):root('\n'.join(drops[start:start+100]))
  triggers={r['TRIGGER_NAME'] for r in query('SELECT TRIGGER_NAME FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE()')}
  drops=['DROP TRIGGER bdk.'+I(t['TRIGGER_NAME'])+';' for t in report['triggers'] if t['TRIGGER_NAME'] in triggers]
  for start in range(0,len(drops),100):
   root('\n'.join(drops[start:start+100]))
   if start%500==0:print('Detached archive lifecycle hooks',min(start+100,len(drops)),flush=True)
  report['status']='detached';save(report)
 if report['status']=='detached':
  live={r['TABLE_NAME'] for r in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')}
  pending=[t for t in report['tables'] if t['liveName'] in live]
  if pending:root('RENAME TABLE '+','.join('bdk.'+I(t['liveName'])+' TO '+I(ARCHIVE)+'.'+I(t['archiveName']) for t in pending)+';')
  report['status']='relocated';save(report)
 if report['status']=='relocated':
  actual_counts=counts(ARCHIVE,destinations);actual_sums=checksum(ARCHIVE,destinations)
  report['countsAfter']={t['liveName']:actual_counts[t['archiveName']] for t in report['tables']};report['checksumsAfter']={t['liveName']:actual_sums[t['archiveName']] for t in report['tables']}
  assert report['countsBefore']==report['countsAfter'];assert report['checksumsBefore']==report['checksumsAfter']
  ids=[t['metadataId'] for t in report['tables']];placeholders=','.join(['%s']*len(ids))
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    for name in d.TABLES:
     field='LEFT(field_id,6)' if name in ['sql_dictionary_fields','sql_dictionary_choices','sql_dictionary_reference_parts'] else 'table_id'
     q.execute('DELETE FROM '+I(name)+' WHERE '+field+' IN ('+placeholders+')',ids)
    q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
   except BaseException:db.rollback();raise
  report['status']='unpublished';save(report)
 if report['status']=='unpublished':
  report['retainedChecksumsAfter']=checksum(LIVE,list(report['retainedChecksumsBefore']))
  assert report['retainedChecksumsBefore']==report['retainedChecksumsAfter'],'A retained table changed during maintenance.'
  assert not root("SELECT TABLE_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA='"+ARCHIVE+"' AND TABLE_NAME IN ("+','.join("'"+n+"'" for n in destinations)+") AND REFERENCED_TABLE_SCHEMA='bdk';").strip()
  d.invalidate();sql_storage.invalidate()
  for t in report['tables']:assert not d.definition(t['metadataId']) and not m.source(t['metadataId'])
  # Preserve immutable appendix evidence alongside the earlier archive manifest.
  root('CREATE TABLE IF NOT EXISTS '+I(ARCHIVE)+'.note_log_archive_manifest(metadata_id VARCHAR(6) PRIMARY KEY,original_name VARCHAR(64),archive_name VARCHAR(64),row_count BIGINT,checksum_value BIGINT UNSIGNED,original_ddl LONGTEXT);')
  values=[]
  for t in report['tables']:
   name=t['liveName'];ddl=report['originalDDL'][name].encode().hex()
   values.append("('"+t['metadataId']+"','"+name+"','"+t['archiveName']+"',"+str(report['countsAfter'][name])+','+str(report['checksumsAfter'][name])+',CONVERT(0x'+ddl+' USING utf8mb4))')
  for start in range(0,len(values),100):root('INSERT IGNORE INTO '+I(ARCHIVE)+'.note_log_archive_manifest VALUES '+','.join(values[start:start+100])+';')
  report.update(status='verified',totalArchivedRows=sum(report['countsAfter'].values()),tablesArchived=len(names),liveTablesRemaining=len(report['retainedTables']),verifiedAt=datetime.datetime.now(datetime.timezone.utc).isoformat());save(report);MARKER.unlink()
 print(json.dumps({k:report[k] for k in ['status','tablesArchived','totalArchivedRows','liveTablesRemaining']}),flush=True);return report

if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--apply',action='store_true');args=p.parse_args()
 if args.apply:apply()
 else:
  report=json.loads(REPORT.read_text()) if REPORT.exists() else inventory();save(report)
  print(json.dumps({k:report[k] for k in ['status','kinds']}|{'tables':len(report['tables']),'triggers':len(report['triggers']),'foreignKeyParts':len(report['foreignKeys'])},indent=2))
