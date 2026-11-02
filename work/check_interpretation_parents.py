import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
plan=json.load(open('work/interpreted-metadata-plan.json'));modules={t['table'][:2] for t in plan['tables']};current={r['key_text'].strip() for r in m.records('AZ1000')};print('Missing modules',sorted(modules-current))
for t in ['AZ1000','AZ1001','AZ1002']:
 print(t,query('SELECT source_id,backing_table,column_map,key_columns,auto_increment_key FROM c5_migration_sources WHERE table_id=%s',(t,)))
for k in ['AZ1001N062','AZ1002N033']:print('existingflag',k,m.records('AZ1002',keys=[k]))
