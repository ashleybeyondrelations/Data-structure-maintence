import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
r=query('SELECT * FROM c5_migration_sources WHERE source_id=13')[0];print(r['column_map'])
for key in ['AZ1001A008','AZ1002A058']:
 rec=m.records('AZ1002',keys=[key])[0];print(key,[(i,v.strip()) for i,v in enumerate(rec['strings']) if v.strip() and i not in [46,47,62]])
 print(query('SELECT * FROM '+r['backing_table']+' WHERE __legacy_key=%s',(key,)))
