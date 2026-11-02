"""Restore a bdk snapshot into an empty initialized local prototype database."""
import argparse,gzip,os,subprocess,sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
from erp.db import config,query
p=argparse.ArgumentParser();p.add_argument('snapshot',type=Path);a=p.parse_args()
if query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() LIMIT 1'):
 raise SystemExit('Refusing restore: bdk is not empty. Use a fresh Docker environment.')
env=os.environ.copy();env['MYSQL_PWD']=config()['root_password']
with gzip.open(a.snapshot,'rb') as src:
 proc=subprocess.Popen(['docker','exec','-i','-e','MYSQL_PWD','bdk-mysql-prototype','mysql','-uroot','--binary-mode=1'],stdin=subprocess.PIPE,stderr=subprocess.PIPE,env=env)
 try:
  while block:=src.read(1024*1024):proc.stdin.write(block)
  proc.stdin.close()
 except BrokenPipeError:pass
 error=proc.stderr.read();code=proc.wait()
 if code:raise SystemExit('Restore failed: '+error.decode())
print('Restored active bdk database. No migration archive imported.')
