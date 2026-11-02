import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for d in m.records('AZ1002',prefix='AZ1036'):print(d['key_text'],d['strings'][1].strip(),d['strings'][3].strip())
