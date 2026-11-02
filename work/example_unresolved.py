import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
rows=query("SELECT i.source_id,i.key_hash,i.field_id,i.reason,i.legacy_value,s.path,r.key_text FROM c5_numeric_issues i JOIN sources s ON s.id=i.source_id JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.reason LIKE %s LIMIT 1",('AZ1101C001','%not found%'))
for row in rows:
 row.pop('key_hash');print(json.dumps(row))
 d=m.records('AZ1002',keys=[row['field_id']])[0];print(json.dumps({'fieldLabel':d['strings'][1].strip(),'sqlName':d['strings'][3].strip(),'target':''.join(v.strip() for v in d['strings'][17:19]),'prefixFields':[s.strip() for s in d['strings'][20:24] if s.strip()]}))
 vals=json.loads(row['legacy_value']);target=''.join(vals);rs=m.records('AZ1001',keys=[target]);print(json.dumps({'targetLegacyKey':target,'targetExists':bool(rs),'sourceTableLabel':m.records('AZ1001',keys=['AZ1101'])[0]['strings'][1].strip()}))
