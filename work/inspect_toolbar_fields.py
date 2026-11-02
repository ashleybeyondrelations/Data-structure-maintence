import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for t in ['AZ1312','AZ1018']:
 print(t)
 for d in m.records('AZ1002',prefix=t):
  s=d['strings'];print(d['key_text'],s[1].strip(),s[3].strip(),'target='+''.join(x.strip() for x in s[17:19]))
