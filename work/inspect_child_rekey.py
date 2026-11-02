import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
for r in m.records('AZ1312',prefix='AP3089MASTER'):print(json.dumps({'key':r['key_text'],'description':r['strings'][1].strip()}))
print(query('SELECT * FROM c5_migration_sources WHERE table_id=%s',('AZ1312',)))
print('DICTIONARY',[(d['key_text'],d['strings'][3].strip(),d['numbers'][3:5]) for d in m.records('AZ1002',prefix='AZ1312') if d['key_text'][6:7]=='C'])
