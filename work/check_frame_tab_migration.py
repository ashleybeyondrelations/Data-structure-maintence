import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
frames=['MF4002PLATER','MF4002REVIEW','MF4002HEATER','M14005MASTER']
regs=query('SELECT source_id,backing_table,column_map,key_columns,active FROM c5_migration_sources WHERE table_id=%s',('AZ1439',));print('TAB_SOURCES',json.dumps(regs,default=str))
for frame in frames:
 print('FRAME',frame)
 for row in m.records('AZ1439',prefix=frame):print('RAW_TAB',json.dumps({'key':row['key_text'],'description':row['strings'][1].strip()}))
 for reg in regs:
  cols=json.loads(reg['key_columns']) if isinstance(reg['key_columns'],str) else reg['key_columns']
  print('MIGRATED',reg['source_id'],query('SELECT __legacy_key,'+','.join('`'+c+'`' for c in cols)+' FROM `'+reg['backing_table']+'` WHERE __legacy_key LIKE %s',(frame+'%',)))
for field in ['AZ1036A005']:
 for row in query('SELECT i.source_id,i.legacy_value,r.key_text,r.strings FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL',(field,)):
  r=m.unpack(row);reg=query('SELECT backing_table,column_map FROM c5_migration_sources WHERE source_id=%s',(r['source_id'],))[0];mapping=json.loads(reg['column_map']) if isinstance(reg['column_map'],str) else reg['column_map'];cols=[mapping[c] for c in ['A002','A003','A004','A005'] if c in mapping]
  print('REFERENCE',json.dumps({'class':r['key_text'].strip(),'raw':r['strings'][2:6],'issueValue':r['legacy_value'],'converted':query('SELECT '+','.join('`'+c+'`' for c in cols)+' FROM `'+reg['backing_table']+'` WHERE __legacy_key=%s',(r['key_text'],))},default=str))
for d in m.records('AZ1002',prefix='AZ1439'):
 if d['key_text'][6:7]=='C':print('KEY_DEFINITION',d['key_text'],d['strings'][1].strip(),d['strings'][2].strip(),d['strings'][3].strip(),d['numbers'][3:5])
