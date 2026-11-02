import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
rs=query('SELECT r.key_text,r.strings FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL',('AZ1333A069',));groups=collections.Counter();samples=collections.defaultdict(list)
for r in rs:
 s=json.loads(r['strings']) if isinstance(r['strings'],str) else r['strings'];keyfield=s[5].strip();module=s[68].strip();table=s[69].strip();reason='related_read_unused' if not keyfield else 'default_source' if not module or table=='0000' else 'explicit_source_missing'
 groups[reason]+=1
 if len(samples[reason])<4:samples[reason].append({'id':r['key_text'],'label':s[8].strip() or s[1].strip(),'boundTable':''.join(x.strip() for x in s[2:4]),'keyField':keyfield,'sourceOverride':module+table,'sourceExists':bool(m.records('AZ1001',keys=[module+table])) if module else False})
print(json.dumps({'groups':dict(groups),'samples':samples},indent=2))
