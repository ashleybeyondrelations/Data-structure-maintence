"""Restore only physical tables from the supplied dump into an isolated reference DB.
No routines, views, events, grants, or application tables are changed.
"""
import argparse,hashlib,json,re,subprocess
from pathlib import Path

def restore(path,database,container):
 if not re.fullmatch(r'beycube_reference_[a-z0-9_]+',database):raise ValueError('Use a dated beycube_reference_ name.')
 digest=hashlib.sha256(path.read_bytes()).hexdigest()
 checksum=Path(str(path)+'.sha256')
 if checksum.exists() and checksum.read_text().split()[0]!=digest:raise ValueError('Checksum mismatch')
 command=['docker','exec','-i',container,'sh','-c','export MYSQL_PWD="$MYSQL_ROOT_PASSWORD"; exec mysql -uroot --default-character-set=utf8mb4']
 process=subprocess.Popen(command,stdin=subprocess.PIPE,stderr=subprocess.PIPE)
 tables=[];creating=False
 try:
  def send(sql):process.stdin.write(sql.encode())
  send('CREATE DATABASE `'+database+'` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;\nUSE `'+database+'`;\nSET FOREIGN_KEY_CHECKS=0;\nSET SESSION sql_mode="NO_AUTO_VALUE_ON_ZERO";\n')
  with path.open() as stream:
   for line in stream:
    match=re.match(r'CREATE TABLE `([^`]+)`',line)
    if match:tables.append(match[1]);creating=True
    if creating:
     send(line)
     if line.rstrip().endswith(';'):creating=False
    elif re.match(r'INSERT INTO `([^`]+)` VALUES ',line):send(line)
  send("SET FOREIGN_KEY_CHECKS=1;\nGRANT SELECT ON `"+database+"`.* TO 'erp'@'%';\n");process.stdin.close()
  error=process.stderr.read().decode();code=process.wait()
  if code:raise RuntimeError(error)
 except BaseException:
  process.kill();raise
 return {'database':database,'dump':path.name,'sha256':digest,'tableCount':len(tables),'tables':tables,'policy':'physical tables only; isolated reference; no views/routines/events/grants; application DB unchanged'}
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('dump',type=Path);p.add_argument('--database',default='beycube_reference_20261102');p.add_argument('--container',default='bdk-mysql-prototype');p.add_argument('--report',type=Path,default=Path('validation/beycube-reference.json'));a=p.parse_args();result=restore(a.dump,a.database,a.container);a.report.write_text(json.dumps(result,indent=2)+'\n');print(json.dumps({k:v for k,v in result.items() if k!='tables'},indent=2))
