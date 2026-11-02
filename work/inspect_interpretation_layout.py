import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
print('AZ1002 key fields',[(d['key_text'],d['strings'][3].strip(),d['numbers'][3:5]) for d in m.records('AZ1002',prefix='AZ1002') if d['key_text'][6:7]=='C'])
print('Numeric field slots',[(d['key_text'],d['strings'][3].strip()) for d in m.records('AZ1002',prefix='AZ1002') if d['key_text'][6:7]=='N'])
print('Meta sources',query('SELECT id,path,row_count,revision FROM sources WHERE table_id=%s',('AZ1002',)))
print('Registry',query('SELECT source_id,backing_table,sql_name,column_map,key_columns FROM c5_migration_sources WHERE table_id=%s',('AZ1002',)))
for t in ['M14012','MF4007','MF4024','AA9008']:
 rows=query('SELECT s.id,s.path,HEX(LEFT(r.raw_record,80)) sampleHex,OCTET_LENGTH(r.raw_record) bytes,JSON_TYPE(r.strings) decoded FROM sources s JOIN legacy_records r ON r.source_id=s.id WHERE s.table_id=%s LIMIT 2',(t,));print(t,json.dumps(rows,default=str))
