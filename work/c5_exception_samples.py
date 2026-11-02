import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
for field in ['AZ1101C001','AZ1002A018','AZ1033A016']:
 rows=query('SELECT i.field_id,s.path,r.key_text,i.legacy_value FROM c5_migration_issues i JOIN sources s ON s.id=i.source_id JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s LIMIT 2',(field,));print(json.dumps(rows))
