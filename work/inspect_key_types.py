import sys
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for key in ['AA9001C000','MF4000C000','AR2010C000','AZ1002C000']:
 for r in m.records('AZ1002',keys=[key]):
  print(key, {i:r['strings'][i].strip() for i in [1,2,3,16]}, {i:r['numbers'][i] for i in [2,3,4]})
