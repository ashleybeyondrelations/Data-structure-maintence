"""Read-only confirmation of the retained UI-created Customer/Bill-to examples."""
import json,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp.db import query
from erp import native,dictionary_schema as ds
path=ROOT/'validation/customer-billto-schema-comparison.json'
report=json.loads(path.read_text())
for table in report['tables']:
 sql=table['sqlName'];fields=table['columnComparisons'];key_codes=[f for f in fields if f['field'].startswith('C')]
 meta=query('SELECT keySegments,keyLength FROM azTable WHERE tableKey=%s',[table['table']])[0]
 assert int(meta['keySegments'])==len(key_codes)
 assert int(meta['keyLength'])==sum(int(f['new']['COLUMN_TYPE'].split('(')[1].split(')')[0]) for f in key_codes)
 expected={'customerId':'90000001','nickname':'DEMO','customerDesc':'Validation customer','addressLine1':'100 Test Lane','city':'Austin','postalCode':'78701'} if table['table']=='AZ1795' else {'customerId':'90000001','customerBilltoId':'000001','customerBilltoDesc':'Validation billing office','nickname':'MAIN','addressLine1':'200 Billing Road','city':'Austin','postalCode':'78702'}
 actual=query('SELECT * FROM '+native.ident(sql));assert actual==[expected],(sql,actual)
 profile=query('SELECT TABLE_TYPE,ENGINE,TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[sql])[0];assert profile['TABLE_TYPE']=='BASE TABLE'
 baseline_db,baseline_table=table['baseline'].split('.')
 columns=lambda db,name:query('SELECT * FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=%s AND TABLE_NAME=%s ORDER BY ORDINAL_POSITION',[db,name])
 new_columns=columns('bdk',sql);new_names=[r['COLUMN_NAME'] for r in new_columns];old_columns=[r for r in columns(baseline_db,baseline_table) if r['COLUMN_NAME'] in new_names]
 assert [r['COLUMN_NAME'] for r in old_columns]==new_names
 # Reference access is deliberately SELECT-only; privileges are not schema.
 excluded={'TABLE_SCHEMA','TABLE_NAME','ORDINAL_POSITION','PRIVILEGES'}
 for old,new in zip(old_columns,new_columns):assert {k:v for k,v in old.items() if k not in excluded}=={k:v for k,v in new.items() if k not in excluded},(sql,old,new)
 options=lambda db,name:query('SELECT ROW_FORMAT,CREATE_OPTIONS FROM information_schema.TABLES WHERE TABLE_SCHEMA=%s AND TABLE_NAME=%s',[db,name])[0]
 assert options('bdk',sql)==options(baseline_db,baseline_table)
 table['allColumnPropertiesMatch']=True;table['selectedColumnOrderMatches']=True;table['rowFormatAndOptionsMatch']=True
 foreign=lambda db,name:query('SELECT CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=%s AND TABLE_NAME=%s AND REFERENCED_TABLE_NAME IS NOT NULL ORDER BY CONSTRAINT_NAME,ORDINAL_POSITION',[db,name])
 assert not foreign('bdk',sql) and not foreign(baseline_db,baseline_table)
 assert ds.plan(table['table'])['matches']
 table.update(keyMetadata=meta,sampleValuesMatch=True,tableProfile=profile,foreignKeysMatch=True)
 table['comparisonToCurrentApp']['primaryKey']=query('SELECT COLUMN_NAME FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND INDEX_NAME=%s ORDER BY SEQ_IN_INDEX',[table['comparisonToCurrentApp']['table'],'PRIMARY'])
 print('PASS:',sql,len(fields),'exact column matches;',len(table['skippedColumns']),'omitted; key metadata, sample values, native base table and absence of source foreign keys confirmed.')
path.write_text(json.dumps(report,indent=2,default=str)+'\n')
lines=['# Reduced Customer and Bill-to schema validation','','Both examples were created through the standard Table/Field forms, Update schema, Build interface and generated record editor. Only synthetic sample data was entered. No additional video was recorded.','','The primary comparison is the original Java ERP read-only database `beycube_reference_20261102`. The current app copies are compared separately below.','','| New table | Original ERP table | Included / omitted columns | Result |','| --- | --- | --- | --- |']
for t in report['tables']:lines.append(f"| `{t['table']}` · `{t['sqlName']}` | `{t['baseline'].split('.')[1]}` | {len(t['columnComparisons'])} / {len(t['skippedColumns'])} | Exact selected-column and primary-key match |")
lines+=['','For every included column, SQL name, type/width, nullability, default, EXTRA, character set and collation match. Both native tables use InnoDB and utf8mb3_general_ci, matching their originals. The source tables have no foreign keys. Each generated browser/editor saved and displayed one synthetic record; independent SQL reads confirmed every saved value.','']
for t in report['tables']:
 lines += ['## '+t['sqlName'],'','| Field | SQL column | SQL type | Nullable | Default |','| --- | --- | --- | --- | --- |']
 for p in t['columnComparisons']:
  c=p['new'];lines.append(f"| {p['field']} | `{p['name']}` | `{c['COLUMN_TYPE']}` | {c['IS_NULLABLE']} | {'NULL / none' if c['COLUMN_DEFAULT'] is None else repr(c['COLUMN_DEFAULT'])} |")
 lines += ['',f"Java key metadata: {int(t['keyMetadata']['keySegments'])} segment(s), {int(t['keyMetadata']['keyLength'])} total characters.",'']
lines+=['## Difference from the current app copies','','The migrated `arCustomer` and `arCustomerBillto` copies use a technical `__legacy_hash` primary key, nullable business-key columns and utf8mb4_bin text storage. These new tables reproduce the original ERP business-key primary keys and utf8mb3 text profile. Those differences from the migrated app copies are explicit; they are not claimed as matches. Neither source table was altered.','','Every omitted source column and every selected-column difference from the current app is enumerated in [the machine-readable comparison](../validation/customer-billto-schema-comparison.json). Omitted columns and their dependent business behavior were outside this reduced test. [UI execution log](../validation/customer-billto-authoring-ui.log) and [independent verification](../validation/customer-billto-verification.log) provide the checks.','','The examples remain under **Design and administration → Validation customer / Validation customer billto**, with generated containers `AZ1795MASTER` and `AZ1796MASTER`.']
(ROOT/'docs/CUSTOMER_BILLTO_SCHEMA_VALIDATION.md').write_text('\n'.join(lines)+'\n')
