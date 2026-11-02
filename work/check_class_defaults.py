import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
r=query('SELECT r.key_text,r.strings FROM legacy_records r JOIN c5_numeric_issues i ON i.source_id=r.source_id AND i.key_hash=r.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL',('AZ1036A003',));counts=collections.Counter();examples=[]
for x in r:
 x=m.unpack(x);s=x['strings'];counts['blank_module' if not s[2].strip() else 'explicit_module']+=1;counts['blank_table' if not s[3].strip() else 'explicit_table']+=1
 if len(examples)<6:examples.append({'key':x['key_text'].strip(),'module':s[2],'table':s[3],'frame':s[4]})
print(json.dumps({'counts':counts,'examples':examples},indent=2))
for f in ('AZ1036C000','AZ1036A002','AZ1036A003','AZ1036A004'):
 print(f,[d for d in m.records('AZ1002') if d['key_text']==f])
