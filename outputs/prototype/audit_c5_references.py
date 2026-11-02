"""Independent semantic audit: resolve original FK values to the original target
record, then compare the migrated columns with that exact record's migrated key.
Also checks actual MySQL constraints, integer types and missing-target coverage.
"""
import collections,json,re,time
from erp import metadata as m
from erp.migration_policy import related_read_state,transient_table_reference,retired_metadata_record
from erp.db import query,ROOT
from migrate_c5 import keydefs,tuplekey,code,target,owner,expression

def audit():
 started=time.time();registry=query('SELECT * FROM c5_migration_sources WHERE exclusion_kind IS NULL');by_sid={r['source_id']:r for r in registry};by_table={r['backing_table']:r for r in registry};defs=collections.defaultdict(dict)
 for d in m.records('AZ1002'):defs[d['key_text'][:6]][code(d)]=d
 columns={r['source_id']:json.loads(r['column_map']) if isinstance(r['column_map'],str) else r['column_map'] for r in registry}
 keys={r['source_id']:json.loads(r['key_columns']) if isinstance(r['key_columns'],str) else r['key_columns'] for r in registry}
 report={'foreignKeys':0,'compositeForeignKeys':0,'nonemptyLegacyReferences':0,'verifiedConvertedReferences':0,'blankReferences':0,'zeroSentinelSelections':0,'inactiveRelatedReadSources':0,'unresolvedLegacyReferences':0,'danglingConvertedReferences':0,'semanticMismatches':0,'typeMismatches':[],'mismatchExamples':[],'examples':[]};maps={}
 def targetmap(entry):
  sid=entry['source_id']
  if sid in maps:return maps[sid]
  kd=keydefs(list(defs[entry['table_id']].values()));names=keys[sid]
  types={r['COLUMN_NAME']:r['DATA_TYPE'] for r in query('SELECT COLUMN_NAME,DATA_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(entry['backing_table'],))}
  def normalize(parts):return tuple(str(int(value)) if types[name]=='bigint' and re.fullmatch('[+-]?[0-9]+',value) else value for name,value in zip(names,parts))
  exact={};normal={}
  sql='SELECT __legacy_key,'+','.join('`'+name+'`' for name in names)+f" FROM `{entry['backing_table']}`"
  for row in query(sql):
   raw=tuplekey(row['__legacy_key'],list(defs[entry['table_id']].values()));converted=tuple(row[name] for name in names)
   exact[raw]=None if raw in exact else converted
   token=normalize(raw)
   if token in normal and normal[token][0]!=raw:normal[token]=(None,None)
   else:normal[token]=(raw,converted)
  maps[sid]=(exact,normal,normalize,types);return maps[sid]
 for src in registry:
  sid=src['source_id'];reverse={v:k for k,v in columns[sid].items()};fs=defs[src['table_id']]
  constraints=query('SELECT CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND REFERENCED_TABLE_NAME IS NOT NULL ORDER BY CONSTRAINT_NAME,ORDINAL_POSITION',(src['backing_table'],));grouped=collections.defaultdict(list)
  for part in constraints:grouped[part['CONSTRAINT_NAME']].append(part)
  for name,parts in grouped.items():
   report['foreignKeys']+=1;report['compositeForeignKeys']+=len(parts)>1;parent=by_table[parts[0]['REFERENCED_TABLE_NAME']];exact,normal,normalize,types=targetmap(parent)
   source_fields=[reverse[p['COLUMN_NAME']] for p in parts];parent_names=[p['REFERENCED_COLUMN_NAME'] for p in parts]
   if parent_names!=keys[parent['source_id']]:raise ValueError('FK does not reference the full target business key: '+name)
   source_types={r['COLUMN_NAME']:r['COLUMN_TYPE'] for r in query('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(src['backing_table'],))}
   parent_types={r['COLUMN_NAME']:r['COLUMN_TYPE'] for r in query('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(parent['backing_table'],))}
   for part in parts:
    if source_types[part['COLUMN_NAME']]!=parent_types[part['REFERENCED_COLUMN_NAME']]:report['typeMismatches'].append({'constraint':name,'column':part['COLUMN_NAME']})
   select=['r.key_hash','r.key_text']+[expression(fs[c])+f' raw{i}' for i,c in enumerate(source_fields)]+[f"b.`{part['COLUMN_NAME']}` new{i}" for i,part in enumerate(parts)]
   conditional=src['table_id']=='AZ1333' and source_fields[-1]=='A069'
   if conditional:select.append("TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[5]'))) policy_key_field")
   sql='SELECT '+','.join(select)+f" FROM legacy_records r JOIN `{src['backing_table']}` b ON b.__legacy_hash=r.key_hash WHERE r.source_id=%s"
   verified=0;unresolved=0
   for row in query(sql,(sid,)):
    if retired_metadata_record(src['table_id'],row['key_text'],src['table_id']+source_fields[-1]):
     report['retiredMetadataReferences']=report.get('retiredMetadataReferences',0)+1
     continue
    raw=tuple(str(row['raw'+str(i)] or '').strip() for i in range(len(parts)));actual=tuple(row['new'+str(i)] for i in range(len(parts)))
    if conditional and related_read_state(row['policy_key_field'],raw[0],raw[-1])!='explicit_related_read_source':
     report['inactiveRelatedReadSources']+=1
     if any(v is not None for v in actual):report['semanticMismatches']+=1
     continue
    if transient_table_reference(parent['table_id'],raw):
     report['transientObjectReferences']=report.get('transientObjectReferences',0)+1
     if actual[-1] is not None:report['semanticMismatches']+=1
     continue
    if not raw[-1]:report['blankReferences']+=1;continue
    report['nonemptyLegacyReferences']+=1
    expected=exact.get(raw)
    if raw not in exact:expected=normal.get(normalize(raw),(None,None))[1]
    if (expected is None or any(value is None for value in expected)) and not source_fields[-1].startswith('C') and actual[-1] is None and re.fullmatch('0+',raw[-1]):
     report['zeroSentinelSelections']+=1;report['blankReferences']+=1;report['nonemptyLegacyReferences']-=1;continue
    if expected is None or any(value is None for value in expected):
     report['unresolvedLegacyReferences']+=1;unresolved+=1
     if all(v is not None for v in actual):report['danglingConvertedReferences']+=1
     continue
    if actual!=expected:
     report['semanticMismatches']+=1
     if len(report['mismatchExamples'])<20:report['mismatchExamples'].append({'sourceTable':src['table_id'],'constraint':name,'recordHash':row['key_hash'].hex(),'sourceFields':source_fields,'targetTable':parent['table_id']})
    else:report['verifiedConvertedReferences']+=1;verified+=1
   if parent['table_id']=='MF4051' and len(report['examples'])<8:report['examples'].append({'sourceTable':src['table_id'],'sourceColumns':[p['COLUMN_NAME'] for p in parts],'targetTable':parent['table_id'],'targetColumns':parent_names,'constraint':name,'verifiedRows':verified,'unresolvedRows':unresolved})
 migration=json.loads((ROOT.parent/'c5-migration-report.json').read_text());report['declaredDefinitionExceptions']=migration.get('definitionIssues',[]);report['knownMigrationIssues']=migration.get('unresolvedReferences');report['retiredLegacyPolicy']=migration.get('retiredLegacyPolicy',{})
 report['passed']=not (report['semanticMismatches'] or report['danglingConvertedReferences'] or report['typeMismatches']);report['elapsedSeconds']=round(time.time()-started,2)
 (ROOT.parent/'c5-reference-audit.json').write_text(json.dumps(report,indent=2,default=str));print(json.dumps(report,indent=2,default=str))
 if not report['passed']:raise SystemExit(1)
if __name__=='__main__':
 audit()
 from audit_c5_reference_coverage import coverage
 coverage()
