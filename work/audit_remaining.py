import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
rows=query('SELECT i.field_id,i.reason,COUNT(*) count FROM c5_numeric_issues i JOIN c5_migration_sources s ON s.source_id=i.source_id WHERE i.ignored_reason IS NULL AND s.exclusion_kind IS NULL GROUP BY i.field_id,i.reason ORDER BY count DESC')
defs={d['key_text']:d for d in m.records('AZ1002')};tables={d['key_text']:d for d in m.records('AZ1001')}
for row in rows:
 d=defs[row['field_id']];row.update(label=d['strings'][1].strip(),name=d['strings'][3].strip(),tableLabel=tables[row['field_id'][:6]]['strings'][1].strip(),target=''.join(s.strip() for s in d['strings'][17:19]),prefix=[s.strip() for s in d['strings'][20:24] if s.strip()]);row['samples']=query('SELECT r.key_text,i.legacy_value FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.ignored_reason IS NULL AND i.field_id=%s LIMIT 2',(row['field_id'],))
open('work/remaining-flags.json','w').write(json.dumps(rows,indent=2));print(json.dumps(rows,indent=2))
