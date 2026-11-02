import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
r=query('SELECT s.*,m.backing_table FROM sources s LEFT JOIN c5_migration_sources m ON m.source_id=s.id WHERE s.table_id=%s',('AZ1633',))
print(json.dumps([{k:x[k] for k in ['id','path','row_count','revision','backing_table']} for x in r]))
for x in r:
 if x['backing_table']:print(query('SELECT TABLE_NAME,COLUMN_NAME,CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s',(x['backing_table'],)))
print(query('SELECT source_id,key_text,description FROM legacy_records WHERE source_id IN (SELECT id FROM sources WHERE table_id=%s) AND key_text=%s',('AZ1633','MF4050COOT04001200')))
