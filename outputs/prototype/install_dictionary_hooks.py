"""Privileged bootstrap for relational dictionary cache invalidation."""
import subprocess
from erp.dictionary_schema import TABLES
from erp.db import query

def install():
 existing={r['TRIGGER_NAME'] for r in query('SELECT TRIGGER_NAME FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE()')}
 statements=['DELIMITER $$']
 for index,table in enumerate(TABLES):
  for event in ['INSERT','UPDATE','DELETE']:
   name='sqldict_'+str(index)+'_'+event[0].lower()
   if name in existing:continue
   statements.extend(['CREATE TRIGGER '+name+' AFTER '+event+' ON '+table+' FOR EACH ROW BEGIN UPDATE metadata_epoch SET revision=revision+1 WHERE id=1; END$$'])
 statements.append('DELIMITER ;')
 subprocess.run(['docker','exec','-i','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot bdk'],input='\n'.join(statements),text=True,check=True)
if __name__=='__main__':install();print('Installed relational dictionary invalidation hooks.')
