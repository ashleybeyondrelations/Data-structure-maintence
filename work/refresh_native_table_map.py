"""Export only currently published native SQL tables from the shared dictionary."""
import csv,sys
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import dictionary_schema as d,metadata as m
from erp.db import query
from erp.migration_policy import retired_kind
headers={r['key_text']:r for r in m.records('AZ1001')};rows=[]
for table in sorted(d.data()['tableRows']):
 s=d.definition(table,_refresh=False);h=headers[table];platform=s['role']=='platform'
 rows.append({'metadata_id':table,'sql_table':s['sqlName'],'java_sql_table':'' if platform else 'ap'+s['sqlName'],'title':s['title'],'metadata_java_enabled':bool(float(h['numbers'][27] or 0)),'storage_origin':'converted' if s['adapter']=='record' else 'native_registration','scope':'protected_support' if platform else 'archival' if retired_kind(h) else 'active','sql_object_type':'BASE TABLE'})
actual={r['TABLE_NAME'] for r in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE=%s',['BASE TABLE'])}
assert {r['sql_table'] for r in rows}==actual
with Path('outputs/native-sql-table-names.csv').open('w',newline='') as stream:
 writer=csv.DictWriter(stream,fieldnames=list(rows[0]));writer.writeheader();writer.writerows(rows)
print('Exported',len(rows),'published native tables.')
