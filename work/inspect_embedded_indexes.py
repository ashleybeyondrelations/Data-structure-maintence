import sys
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for r in m.records('AZ1001'):
 if r['key_text'].startswith('AZ') and any(x in r['strings'][1].lower() for x in ['index','filter','condition']):print('CATALOG',r['key_text'],r['strings'][1].strip())
for t in ['AZ1004','AZ1304','AZ1104','AZ1005','AZ1305']:
 print('SAMPLE',t)
 for r in m.records(t,prefix='AA9501')[:4]:print(r['key_text'],{i:v.strip() for i,v in enumerate(r['strings']) if v.strip()},r['numbers'][:12])
print('CHILD COUNTS')
for t in ['AA9501','MF4051','AZ1439','AZ1318']:
 src=m.source(t)
 if src:
  print(t,src['row_count'],m.query('SELECT key_text FROM legacy_records WHERE source_id=%s ORDER BY key_text LIMIT 3',(src['id'],)))
