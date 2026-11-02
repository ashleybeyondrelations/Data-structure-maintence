import sys
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for table in ['AZ1039','AZ1439']:
 for d in m.records('AZ1002',prefix=table):
  code=d['key_text'][6:]
  if code.startswith('A') and 10<=int(code[1:])<=16:print(d['key_text'],d['strings'][1].strip(),d['strings'][3].strip())
for r in m.records('AZ1039',keys=['AA9001MASTER']):print(r['key_text'],[v.strip() for v in r['strings'][13:16]])
