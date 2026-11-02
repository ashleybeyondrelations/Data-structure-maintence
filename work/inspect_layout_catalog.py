import sys
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for t in ['AZ1070','AZ1071','AZ1072','AZ1048']:
 print(t,[(r['key_text'],r['strings'][1:14],r['numbers'][:10]) for r in m.records(t)[:4]])
