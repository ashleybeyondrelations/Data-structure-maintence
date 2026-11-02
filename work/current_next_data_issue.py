import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
for field in ['AZ1318A014','AZ1318A003','MF4060A010','MF4066A003','MF4066A004','AZ1633A011','AZ1005C001']:
 rows=query('SELECT r.key_text,r.strings,i.legacy_value FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL',(field,))
 for r in rows:
  r=m.unpack(r);print(json.dumps({'field':field,'record':r['key_text'].strip(),'description':r['strings'][1].strip(),'reference':r['legacy_value'],'browserJoinField':r['strings'][15].strip() if field=='AZ1318A014' else None}))
