import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
s=query('SELECT * FROM c5_migration_sources WHERE table_id=%s AND active=TRUE',('AZ1333',))[0];d=json.loads(s['column_map']);module,table=d['A068'],d['A069']
condition="TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[5]')))<>'' AND TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[68]')))<>'' AND TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[69]')))<>'0000'"
print(query(f"SELECT COUNT(*) explicit_rows,SUM(b.`{module}` IS NOT NULL AND b.`{table}` IS NOT NULL) valid_fk_pairs,SUM(TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[69]')))='') blank_explicit_table FROM `{s['backing_table']}` b JOIN legacy_records r ON r.key_hash=b.__legacy_hash AND r.source_id=%s WHERE {condition}",(s['source_id'],)))
