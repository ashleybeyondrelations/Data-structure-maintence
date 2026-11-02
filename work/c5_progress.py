import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
print(query('SELECT COUNT(*) sources,COALESCE(SUM(row_count),0) records,SUM(active) published FROM c5_migration_sources'))
print(query('SELECT COMMAND,TIME,STATE FROM information_schema.PROCESSLIST WHERE DB=DATABASE()'))
