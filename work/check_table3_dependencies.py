import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for d in m.records('AZ1002',prefix='AZ1033'):
 parts=[v.strip() for v in d['strings'][20:24] if v.strip()]
 if any(c in parts for c in ['A033','A035','A036']):print(json.dumps({'field':d['key_text'],'target':''.join(v.strip() for v in d['strings'][17:19]),'prefix':parts}))
