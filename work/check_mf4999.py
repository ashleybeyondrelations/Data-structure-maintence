import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
rows=query('SELECT i.source_id,i.field_id,i.reason,i.legacy_value,r.key_text,r.strings FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.ignored_reason IS NULL')
out=[]
for row in rows:
 value=json.loads(row['legacy_value']) if isinstance(row['legacy_value'],str) else row['legacy_value']
 if isinstance(value,list) and len(value)>=2 and ''.join(str(x).strip() for x in value[:2])=='MF4999':
  row=m.unpack(row);out.append({k:row[k] for k in ('source_id','field_id','reason','legacy_value','key_text')})
print(json.dumps(out,default=str,indent=2))
