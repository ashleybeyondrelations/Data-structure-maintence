import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
rows=query('SELECT source_id,backing_table FROM c5_migration_sources WHERE table_id=%s',('AZ1318',))
print(rows)
for r in rows:print(query('SELECT TABLE_NAME,COLUMN_NAME,CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s',(r['backing_table'],)))
