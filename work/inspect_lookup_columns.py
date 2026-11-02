import sys
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for r in m.records('AZ1002',prefix='AZ1303'):
 if r['key_text'][6:7]=='A':print(r['key_text'],r['strings'][1].strip())
for p in ['AZ1439MASTER','AZ1002SCROLL']:
 for t in ['AZ1003','AZ1303']:
  for r in m.records(t,prefix=p)[:3]:print(t,r['key_text'],{i:v.strip() for i,v in enumerate(r['strings']) if v.strip()},r['numbers'][:12])
