"""Read-only mapping/audit against the local Java DbFixFields contract."""
import sys,csv,json,collections,re,copy
from decimal import Decimal
from pathlib import Path
from unittest.mock import patch
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,sql_storage as s,native,dictionary_schema as ds
from erp.db import query,ROOT
from erp.migration_policy import retired_kind,TRANSIENT_OBJECTS
out=ROOT.parent
headers=m.records('AZ1001');fields=m.records('AZ1002');plans={p['table']:p for p in s.catalog().values()};by=collections.defaultdict(list)
for f in fields:by[f['key_text'][:6]].append(f)
def text(r,i):return str(r['strings'][i] or '').strip() if i<len(r['strings']) else ''
def flag(r,i):
 try:return Decimal(str(r['numbers'][i] or 0))!=0 if i<len(r['numbers']) else False
 except Exception:return False
actual={r['TABLE_NAME']:r for r in query('SELECT TABLE_NAME,TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')}
rows=[];missing=[]
for h in headers:
 t=h['key_text'];name=text(h,3);live=actual.get(name);kind=retired_kind(h);native_spec=None
 try:native_spec=native.table_definition(t)
 except ValueError:pass
 if live and live['TABLE_TYPE']=='BASE TABLE':
  if t not in plans and not (native_spec and native_spec.get('storage')=='native'):continue
  rows.append({'metadata_id':t,'sql_table':name,'java_sql_table':'ap'+name,'title':text(h,1),'metadata_java_enabled':flag(h,27),'storage_origin':'converted' if t in plans else 'native_registration','scope':'protected_support' if native_spec and native_spec.get('role')=='platform' else 'archival' if kind else 'active','sql_object_type':live['TABLE_TYPE']})
 elif flag(h,27) and name and t not in TRANSIENT_OBJECTS and not kind:
  missing.append({'metadata_id':t,'sql_table':name,'actual_type':live['TABLE_TYPE'] if live else 'missing','fields':len(by[t]),'has_source':bool(m.source(t))})
rows.sort(key=lambda r:r['metadata_id']);names={r['sql_table'] for r in rows};ids={r['metadata_id'] for r in rows}
with (out/'native-sql-table-names.csv').open('w',newline='') as stream:
 writer=csv.DictWriter(stream,fieldnames=list(rows[0]));writer.writeheader();writer.writerows(rows)
columns={}
for start in range(0,len(names),300):
 part=sorted(names)[start:start+300]
 for c in query('SELECT TABLE_NAME,COLUMN_NAME,DATA_TYPE,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,NUMERIC_PRECISION,NUMERIC_SCALE,CHARACTER_MAXIMUM_LENGTH FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME IN ('+','.join(['%s']*len(part))+')',part):columns[(c['TABLE_NAME'],c['COLUMN_NAME'])]=c
indexes=query('SELECT TABLE_NAME,COLUMN_NAME,SEQ_IN_INDEX FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND INDEX_NAME="PRIMARY" ORDER BY TABLE_NAME,SEQ_IN_INDEX');primary=collections.defaultdict(list)
for idx in indexes:primary[idx['TABLE_NAME']].append(idx['COLUMN_NAME'])
browsers={r['key_text'][:6] for r in m.records('AZ1018')};frames={r['key_text'][:6] for r in m.records('AZ1039')}
field_java_false=[];blank_named_fields=[];dates=[];json_conflicts=[];column_renames=[]
for f in fields:
 t=f['key_text'][:6];code=f['key_text'][6:]
 if t not in ids:continue
 p=plans.get(t);physical=p['fields'].get(code) if p else None
 if physical:
  if not flag(f,14):field_java_false.append(f['key_text'])
  if not text(f,3):blank_named_fields.append(f['key_text'])
  elif text(f,3)!=physical['column']:column_renames.append({'field':f['key_text'],'metadata_name':text(f,3),'sql_column':physical['column']})
  c=columns.get((p['sqlName'],physical['column']))
  if text(f,16)=='DATE' and c and c['DATA_TYPE']!='date':dates.append({'field':f['key_text'],'sql_type':c['COLUMN_TYPE']})
 else:
  d=native.column_definition(f)
  if d and d['sqlType'].startswith('decimal'):
   scale=int(d['sqlType'].split(',')[1].split(')')[0]);legacy=int(Decimal(str(f['numbers'][5] or 0)))
   if scale!=legacy:json_conflicts.append({'field':f['key_text'],'metadata_data_precision':legacy,'native_json_sql_type':d['sqlType'],'actual_sql_type':columns.get((next(r['sql_table'] for r in rows if r['metadata_id']==t),d['name']),{}).get('COLUMN_TYPE')})
# Mock the shared compiler's standard SQL dictionary input, without editing data.
state=ds.data();mocked={**state,'fieldsByTable':dict(state['fieldsByTable'])};mocked['fieldsByTable']['AA9001']=copy.deepcopy(state['fieldsByTable']['AA9001']);mocked['fieldsByTable']['AA9001']['AA9001A003']['sqlName']='audit_only_changed_column_name'
with patch.object(ds,'data',return_value=mocked),patch.object(ds,'CACHE',{}):probe=m.schema_plan('AA9001')
active=[r for r in rows if r['scope']=='active']
summary={'database':'bdk','mappedBaseTables':len(rows),'convertedTables':len(plans),'alreadyNativeTables':len(rows)-len(plans),'activeTables':len(active),'protectedSupportTables':sum(r['scope']=='protected_support' for r in rows),'archivalTables':sum(r['scope']=='archival' for r in rows),'javaEnabledMappedTables':sum(r['metadata_java_enabled'] for r in rows),'javaDisabledMappedTables':sum(not r['metadata_java_enabled'] for r in rows),'javaEnabledMissingTables':missing,'javaPrefix':'ap','javaPrefixedMetadataTableExists':'apazTable' in actual,'convertedTablesWithTechnicalPrimaryKey':sum(primary[p['sqlName']]==['__legacy_hash'] for p in plans.values()),'convertedTablesWithBusinessPrimaryKey':sum(primary[p['sqlName']]!=['__legacy_hash'] for p in plans.values()),'convertedNonJavaFields':len(field_java_false),'convertedFieldsWithoutDeclaredSqlName':len(blank_named_fields),'renamedPhysicalColumns':column_renames,'dateFieldsNotNativeDate':dates,'nativeJsonPrecisionConflicts':json_conflicts,'activeWithoutBrowserMetadata':[r['metadata_id'] for r in active if r['metadata_id'] not in browsers],'activeWithoutContainerMetadata':[r['metadata_id'] for r in active if r['metadata_id'] not in frames],'schemaRenameProbe':{'field':'AA9001A003','mockedChangeOnly':True,'matches':probe['matches'],'blocked':probe['blocked']},'nativeDatetimeColumns':sum(f.get('codec',{}).get('kind')=='datetime' for p in plans.values() for f in p['fields'].values()),'wholeSecondDatetimeColumns':[p['table']+code for p in plans.values() for code,f in p['fields'].items() if f.get('codec',{}).get('kind')=='datetime' and f['codec'].get('precision')==0],'unresolvedActiveC5References':json.loads((out/'migration-archive.json').read_text())['knownReferenceIssues']['count'],'remainingNonBackupViews':[r['TABLE_NAME'] for r in query("SELECT TABLE_NAME FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME NOT LIKE '_sql_prior_%%'")]}
(out/'sql-structure-audit.json').write_text(json.dumps(summary,indent=2,default=str))
print(json.dumps({k:len(v) if isinstance(v,list) else v for k,v in summary.items()},indent=2,default=str))
