import sys
sys.path.insert(0,'outputs/prototype')
from erp.db import query
print(query('SELECT COUNT(*) constraints_built FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND LEFT(TABLE_NAME,11)=%s AND CONSTRAINT_TYPE=%s',('c5_numeric_','FOREIGN KEY')))
print(query('SELECT COMMAND,TIME,STATE FROM information_schema.PROCESSLIST WHERE DB=DATABASE()'))
