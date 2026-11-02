import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
r=query('SELECT s.id,s.path,s.row_count,s.revision,m.backing_table FROM sources s LEFT JOIN c5_migration_sources m ON m.source_id=s.id WHERE s.table_id IN (%s,%s)',('M24005','M24022'));print(json.dumps(r,default=str))
for x in r:
 if x['backing_table']:
  print(query('SELECT TABLE_NAME,COLUMN_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s',(x['backing_table'],)))
