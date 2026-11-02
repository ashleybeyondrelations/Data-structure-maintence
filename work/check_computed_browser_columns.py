import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
r=json.load(open('outputs/browser-column-cleanup-plan.json'));ids=[x['key'] for x in r['records'][:8]]
for d in m.records('AZ1002',prefix='AZ1318'):
 if 'displaycodevariable' in d['strings'][3].lower():print('COMPUTED SLOT',d['key_text'])
for row in m.records('AZ1318',keys=ids):print(row['key_text'],json.dumps({str(i):v.strip() for i,v in enumerate(row['strings']) if v.strip()}))
