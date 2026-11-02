"""Restore snapshot in an isolated temporary MySQL container and compare checksums."""
import argparse,gzip,hashlib,json,os,secrets,subprocess,sys,tempfile,time
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
import pymysql
from erp.db import query
p=argparse.ArgumentParser();p.add_argument('snapshot',type=Path);a=p.parse_args()
name='data-tool-restore-'+secrets.token_hex(4);password=secrets.token_urlsafe(30);env=os.environ.copy();env['MYSQL_PWD']=password
root=a.snapshot.parent
# The source must be quiescent; checksums include active SQL metadata and records.
names=[r['TABLE_NAME'] for r in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME')]
def checks(sql):
 result={}
 for n in names:
  quoted='`'+n.replace('`','``')+'`'
  row=sql('CHECKSUM TABLE '+quoted+' EXTENDED')[0];result[n]={'checksum':row['Checksum'],'rows':int(sql('SELECT COUNT(*) n FROM '+quoted)[0]['n'])}
 return result
before=checks(query)
try:
 with tempfile.NamedTemporaryFile(mode='w',prefix='restore-env-',delete=False) as f:
  f.write('MYSQL_ROOT_PASSWORD='+password+'\nMYSQL_ROOT_HOST=%\n');envfile=Path(f.name)
 envfile.chmod(0o600)
 subprocess.run(['docker','run','-d','--rm','--name',name,'--env-file',str(envfile),'-p','127.0.0.1::3306','mysql:8.4'],check=True,stdout=subprocess.DEVNULL)
 envfile.unlink()
 for i in range(90):
  r=subprocess.run(['docker','exec','-e','MYSQL_PWD',name,'mysqladmin','-h127.0.0.1','-uroot','ping','--silent'],env=env,capture_output=True)
  if r.returncode==0:break
  time.sleep(1)
 else:raise RuntimeError('Restore MySQL did not become ready')
 with gzip.open(a.snapshot,'rb') as f:
  proc=subprocess.Popen(['docker','exec','-i','-e','MYSQL_PWD',name,'mysql','-uroot','--binary-mode=1'],stdin=subprocess.PIPE,stderr=subprocess.PIPE,env=env)
  try:
   while block:=f.read(1024*1024):proc.stdin.write(block)
   proc.stdin.close()
  except BrokenPipeError:pass
  err=proc.stderr.read();rc=proc.wait()
  if rc:raise RuntimeError('Restore failed: '+err.decode())
 mapping=json.loads(subprocess.check_output(['docker','inspect',name]));port=int(mapping[0]['NetworkSettings']['Ports']['3306/tcp'][0]['HostPort'])
 def restored(sql):
  with pymysql.connect(host='127.0.0.1',port=port,user='root',password=password,database='bdk',cursorclass=pymysql.cursors.DictCursor) as db,db.cursor() as q:q.execute(sql);return q.fetchall()
 actual=[r['TABLE_NAME'] for r in restored("SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='bdk' ORDER BY TABLE_NAME")]
 after=checks(restored)
 mismatch={n:{'source':before[n],'restored':after[n]} for n in names if before[n]!=after[n]}
 dbs=[r['Database'] for r in restored('SHOW DATABASES')]
 views=restored("SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA='bdk' AND TABLE_TYPE='VIEW'")
 result={'passed':actual==names and not mismatch and not views and not any('archive' in n for n in dbs),'snapshot':a.snapshot.name,'sha256':hashlib.file_digest(a.snapshot.open('rb'),'sha256').hexdigest(),'tables':len(names),'totalRows':sum(v['rows'] for v in after.values()),'views':len(views),'databases':dbs,'mismatches':mismatch,'checksums':after,'method':'Independent mysql:8.4 container; restore SQL, compare every table row count and CHECKSUM TABLE EXTENDED to quiescent active source; container removed afterward.'}
 (root/'restore-validation.json').write_text(json.dumps(result,indent=2)+'\n');print(json.dumps({k:v for k,v in result.items() if k!='checksums'}))
 if not result['passed']:raise SystemExit(1)
finally:
 if 'envfile' in locals():envfile.unlink(missing_ok=True)
 subprocess.run(['docker','stop',name],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL)
