import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
for table,index in [('AZ1001',8),('AZ1002',58)]:
 source=m.source(table);print(table,index,query("SELECT COUNT(*) n FROM legacy_records WHERE source_id=%s AND TRIM(COALESCE(JSON_UNQUOTE(JSON_EXTRACT(strings,%s)),''))<>''",(source['id'],'$['+str(index)+']')))
print('AZ1790 sources',query("SELECT id,path FROM sources WHERE table_id='AZ1790'"));print('AZ1790 definitions',len(m.records('AZ1001',keys=['AZ1790'])),len(m.records('AZ1002',prefix='AZ1790')))
for t in ['AZ1033','AZ1333','AZ1039','AZ1018','AZ1318','AZ1002','AZ1001']:
 r=m.records(t)[0];print(t,m.source(t)['id'],len(r['strings']),len(r['numbers']))
print('checks',query("SELECT c.CONSTRAINT_NAME,c.CHECK_CLAUSE FROM information_schema.CHECK_CONSTRAINTS c JOIN information_schema.TABLE_CONSTRAINTS t ON t.CONSTRAINT_SCHEMA=c.CONSTRAINT_SCHEMA AND t.CONSTRAINT_NAME=c.CONSTRAINT_NAME WHERE t.TABLE_SCHEMA=DATABASE() AND t.TABLE_NAME='app_menu_nodes'"))
