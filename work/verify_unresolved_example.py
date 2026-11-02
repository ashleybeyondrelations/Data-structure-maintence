import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
key='AA9293000023';parts=[]
for field in ['AZ1101C000','AZ1101C001']:
 d=m.records('AZ1002',keys=[field])[0];b=m.slot(field,d);parts.append(key[b['start']:b['start']+b['length']].strip())
target=''.join(parts);print(json.dumps({'sourceRecord':key,'module':parts[0],'tableId':parts[1],'targetRecord':target,'targetExists':bool(m.records('AZ1001',keys=[target])),'targetSource':m.source('AZ1001')['path']}))
