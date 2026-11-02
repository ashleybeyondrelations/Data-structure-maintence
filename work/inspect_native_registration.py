import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
for table in ['AZ1001','AZ1002']:
 src=m.source(table);row=m.records(table)[0]
 print(table,'source',src['id'],'shape',len(row['strings']),len(row['numbers']))
 print([(r['key_text'],r['strings'][1].strip(),r['strings'][3].strip()) for r in m.records('AZ1002',prefix=table) if r['key_text'][6:7]=='A'])
print('AZ table IDs present in 1700..1799',[(r['key_text'],r['strings'][1].strip()) for r in m.records('AZ1001',prefix='AZ17')])
print('menu checks',query("SELECT CONSTRAINT_NAME,CHECK_CLAUSE FROM information_schema.CHECK_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND CONSTRAINT_NAME LIKE 'app_menu%'"))
