import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
rows=query('SELECT i.field_id,i.reason,COUNT(*) count FROM c5_numeric_issues i JOIN c5_migration_sources s ON s.source_id=i.source_id WHERE i.ignored_reason IS NULL AND s.exclusion_kind IS NULL GROUP BY i.field_id,i.reason ORDER BY count DESC LIMIT 8');print(json.dumps(rows))
field=rows[0]['field_id'];example=query('SELECT i.source_id,i.field_id,i.reason,i.legacy_value,s.path,r.key_text FROM c5_numeric_issues i JOIN sources s ON s.id=i.source_id JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.ignored_reason IS NULL AND i.field_id=%s LIMIT 1',(field,))[0]
d=m.records('AZ1002',keys=[field])[0];table=field[:6];td=m.records('AZ1001',keys=[table])[0]
print(json.dumps({'issue':example,'sourceTableLabel':td['strings'][1].strip(),'fieldLabel':d['strings'][1].strip(),'sqlName':d['strings'][3].strip(),'targetTable':''.join(s.strip() for s in d['strings'][17:19]),'prefixFields':[s.strip() for s in d['strings'][20:24] if s.strip()]}))
