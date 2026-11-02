import sys
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for table in ['AZ1633','AZ1003','AZ1018']:
 print('DICTIONARY',table)
 for r in m.records('AZ1002',prefix=table):
  if r['key_text'][6:7]=='A' or table=='AZ1633':print(r['key_text'],r['strings'][1].strip())
objects=[r for r in m.records('AZ1633') if float(r['numbers'][5] or 0)];print('SCROLL_COUNT',len(objects))
selected=objects[:5]+[r for r in objects if r['key_text'].startswith(('AA9501','MF4051','MF4050','AA9010','AA9001'))]
for r in selected:print('OBJECT',r['key_text'],{i:v.strip() for i,v in enumerate(r['strings']) if v.strip()},r['numbers'][:25])
for t in ['AA9501','MF4051','MF4050','AA9010','AA9001']:
 print('KEYS',t)
 for r in m.records('AZ1002',prefix=t):
  if r['key_text'][6:7]=='C':print(r['key_text'],{i:r['strings'][i].strip() for i in [1,2,3,17,18,20,21,22,23]},r['numbers'][:6])
 for r in m.records('AZ1003',keys=[t+'MASTER']):print('LOOKUP',r['key_text'],{i:v.strip() for i,v in enumerate(r['strings']) if v.strip()},r['numbers'][:12])
 for r in m.records('AZ1018',keys=[t+'MASTER']):print('BROWSER',r['key_text'],{i:r['strings'][i].strip() for i in [1,22,27,47,48,49]},r['numbers'][146])
