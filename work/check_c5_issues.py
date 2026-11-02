import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
print(query('SELECT field_id,reason,COUNT(*) n FROM c5_migration_issues GROUP BY field_id,reason ORDER BY n DESC LIMIT 8'))
print(query('SELECT field_id,legacy_value FROM c5_migration_issues ORDER BY field_id LIMIT 4'))
