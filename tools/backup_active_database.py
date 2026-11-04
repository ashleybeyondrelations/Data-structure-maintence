"""Consistent bdk-only dump. No archive databases or connection credentials exported."""
import argparse,datetime,gzip,hashlib,json,os,subprocess,sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
from erp.db import config,query,connect
from erp.dictionary_delete import LOCK,directory as schema_journal_directory
p=argparse.ArgumentParser();p.add_argument('destination',type=Path);a=p.parse_args()
a.destination.mkdir(parents=True,exist_ok=True)
stamp=datetime.datetime.now(datetime.timezone.utc).strftime('%Y%m%dT%H%M%SZ');out=a.destination/('bdk-'+stamp+'.sql.gz')
with connect() as checkpoint_db,checkpoint_db.cursor() as checkpoint_q:
 checkpoint_q.execute('SELECT GET_LOCK(%s,30) acquired',[LOCK])
 if checkpoint_q.fetchone()['acquired']!=1:raise SystemExit('A schema operation is still running. Retry the checkpoint after it finishes.')
 try:
  c=config();env=os.environ.copy();env['MYSQL_PWD']=c['root_password']
  # docker CLI receives password through environment, never command arguments.
  cmd=['docker','exec','-e','MYSQL_PWD','bdk-mysql-prototype','mysqldump','-uroot','--single-transaction','--quick','--routines','--events','--triggers','--hex-blob','--no-tablespaces','--set-gtid-purged=OFF','--column-statistics=0','--databases','bdk']
  with os.fdopen(os.open(out,os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600),'wb') as raw,gzip.GzipFile(filename='',mode='wb',fileobj=raw,mtime=0) as dest:
   proc=subprocess.Popen(cmd,stdout=subprocess.PIPE,stderr=subprocess.PIPE,env=env)
   while block:=proc.stdout.read(1024*1024):dest.write(block)
   error=proc.stderr.read();code=proc.wait()
   if code:raise SystemExit('mysqldump failed: '+error.decode())
  out.chmod(0o600)
  tables=query('SELECT TABLE_NAME name,TABLE_TYPE type,ENGINE engine FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME')
  with out.open('rb') as checksum_file:checksum=hashlib.file_digest(checksum_file,'sha256').hexdigest()
  manifest={'createdUTC':stamp,'database':'bdk','archiveIncluded':False,'file':out.name,'bytes':out.stat().st_size,'sha256':checksum,'options':cmd[7:],'objects':tables,'triggers':query('SELECT TRIGGER_NAME name,EVENT_OBJECT_TABLE tableName FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() ORDER BY TRIGGER_NAME'),'routines':query('SELECT ROUTINE_NAME name,ROUTINE_TYPE type FROM information_schema.ROUTINES WHERE ROUTINE_SCHEMA=DATABASE()'),'events':query('SELECT EVENT_NAME name FROM information_schema.EVENTS WHERE EVENT_SCHEMA=DATABASE()')}
  journal_files=[]
  journal_folder=a.destination/('schema-deletions-'+stamp)
  for source in schema_journal_directory().glob('*.json'):
   journal_folder.mkdir(mode=0o700,exist_ok=True);target=journal_folder/source.name;target.write_bytes(source.read_bytes());target.chmod(0o600)
   journal_files.append({'file':str(target.relative_to(a.destination)),'bytes':target.stat().st_size,'sha256':hashlib.sha256(target.read_bytes()).hexdigest()})
  manifest['schemaJournals']=journal_files
  (out.parent/'SHA256SUMS').write_text(manifest['sha256']+'  '+out.name+'\n')
  (out.parent/'manifest.json').write_text(json.dumps(manifest,indent=2,default=str)+'\n')
 finally:checkpoint_q.execute('SELECT RELEASE_LOCK(%s) released',[LOCK])
print(json.dumps({k:v for k,v in manifest.items() if k not in ['objects','triggers','routines','events','options']}))
