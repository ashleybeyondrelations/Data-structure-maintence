import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
for field in ['AZ1307A016','AZ1307A006','AZ1007A005']:
 rows=query('SELECT r.key_text,r.strings FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL',(field,));result=[]
 for r in rows:
  r=m.unpack(r);s=r['strings'];result.append({'key':r['key_text'],'title':s[1].strip(),'program':s[4].strip(),'table':''.join(x.strip() for x in s[5:7]) if len(s)>6 else None,'menuTarget':''.join(x.strip() for x in s[15:17]) if len(s)>16 else None})
 print(field,json.dumps(result))
