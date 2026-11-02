"""Archive retired per-table notes/logs in migration scope; never delete records."""
import collections,json
from erp.db import connect,query,ROOT
from erp import metadata as m
from migrate_c5 import target
from erp.migration_policy import exclusions,apply_report_scope,retired_relationship,transient_table_reference,retired_metadata_record

def run():
 ignored=exclusions();relation_targets={d['key_text']:target(d) for d in m.records('AZ1002')};registry=query('SELECT * FROM c5_migration_sources');by_backing={r['backing_table']:r for r in registry};retired={r['source_id']:r for r in registry if r['table_id'] in ignored}
 report={'policy':'Java-supported legacy exclusions: inline notes, application trace, JFRM geometry, and AZ1002 relationship dictionary','excludedDefinitions':ignored,'excludedSources':len(retired),'archivedRecords':sum(r['row_count'] for r in retired.values()),'constraintsRemoved':[]}
 with connect() as db,db.cursor() as q:
  q.execute('SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME="c5_migration_sources" AND COLUMN_NAME="exclusion_kind"')
  if not q.fetchone():q.execute('ALTER TABLE c5_migration_sources ADD COLUMN exclusion_kind VARCHAR(32) NULL')
  q.execute('SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME="c5_numeric_issues" AND COLUMN_NAME="ignored_reason"')
  if not q.fetchone():q.execute('ALTER TABLE c5_numeric_issues ADD COLUMN ignored_reason VARCHAR(32) NULL')
  q.execute('''CREATE TABLE IF NOT EXISTS c5_retired_constraints(source_table VARCHAR(64) NOT NULL,constraint_name VARCHAR(64) NOT NULL,restore_sql LONGTEXT NOT NULL,PRIMARY KEY(source_table,constraint_name))''')
  parts=query('SELECT k.TABLE_NAME,k.CONSTRAINT_NAME,k.COLUMN_NAME,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE k JOIN c5_migration_sources s ON s.backing_table=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() AND k.REFERENCED_TABLE_NAME IS NOT NULL ORDER BY k.TABLE_NAME,k.CONSTRAINT_NAME,k.ORDINAL_POSITION');groups=collections.defaultdict(list)
  for part in parts:groups[(part['TABLE_NAME'],part['CONSTRAINT_NAME'])].append(part)
  for (table,name),ps in groups.items():
   src=by_backing[table];destination=by_backing.get(ps[0]['REFERENCED_TABLE_NAME'])
   field=src['table_id']+name.rsplit('_',1)[-1]
   if src['source_id'] not in retired and (not destination or destination['source_id'] not in retired) and not retired_relationship(field):continue
   sql=f'ALTER TABLE `{table}` ADD CONSTRAINT `{name}` FOREIGN KEY ('+','.join('`'+p['COLUMN_NAME']+'`' for p in ps)+f") REFERENCES `{ps[0]['REFERENCED_TABLE_NAME']}` ("+','.join('`'+p['REFERENCED_COLUMN_NAME']+'`' for p in ps)+')'
   q.execute('INSERT IGNORE INTO c5_retired_constraints VALUES(%s,%s,%s)',(table,name,sql));q.execute(f'ALTER TABLE `{table}` DROP FOREIGN KEY `{name}`');report['constraintsRemoved'].append({'sourceTable':src['table_id'],'targetTable':destination['table_id'] if destination else None,'constraint':name})
  for src in retired.values():q.execute('UPDATE c5_migration_sources SET exclusion_kind=%s,active=FALSE WHERE source_id=%s',(ignored[src['table_id']]['kind'],src['source_id']))
  report['constraintsRemovedThisRun']=len(report['constraintsRemoved'])
  archived_constraints=query('SELECT source_table,constraint_name FROM c5_retired_constraints')
  report['constraintsRemoved']=[{'sourceTable':by_backing[r['source_table']]['table_id'],'constraint':r['constraint_name'],'restoreSqlStored':True} for r in archived_constraints if r['source_table'] in by_backing]
  issues=query('SELECT source_id,field_id,reason,COUNT(*) count FROM c5_numeric_issues GROUP BY source_id,field_id,reason')
  for item in issues:
   excluded=item['source_id'] in retired or relation_targets.get(item['field_id']) in ignored or retired_relationship(item['field_id'])
   reason=retired_relationship(item['field_id']) or ('retired_legacy_structure' if excluded and (ignored.get(item['field_id'][:6],{}).get('kind','').startswith('legacy_') or ignored.get(relation_targets.get(item['field_id']),{}).get('kind','').startswith('legacy_')) else 'retired_note_or_trace' if excluded else None)
   if excluded:q.execute('UPDATE c5_numeric_issues SET ignored_reason=%s WHERE source_id=%s AND field_id=%s',(reason,item['source_id'],item['field_id']))
   else:q.execute("UPDATE c5_numeric_issues SET ignored_reason=NULL WHERE source_id=%s AND field_id=%s AND ignored_reason IN ('retired_note_or_trace','legacy_screen_related_record')",(item['source_id'],item['field_id']))
  # Preserve virtual object registry records, but do not demand a physical table.
  for issue in query("SELECT source_id,key_hash,field_id,legacy_value FROM c5_numeric_issues WHERE ignored_reason IS NULL"):
   value=json.loads(issue['legacy_value']) if isinstance(issue['legacy_value'],str) else issue['legacy_value']
   if isinstance(value,list) and transient_table_reference(relation_targets.get(issue['field_id']),value):
    q.execute("UPDATE c5_numeric_issues SET ignored_reason='transient_screen_object' WHERE source_id=%s AND key_hash=%s AND field_id=%s",(issue['source_id'],issue['key_hash'],issue['field_id']))
  for issue in query("SELECT i.source_id,i.key_hash,i.field_id,r.key_text FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.ignored_reason IS NULL"):
   if retired_metadata_record(issue['field_id'][:6],issue['key_text'],issue['field_id']):
    q.execute("UPDATE c5_numeric_issues SET ignored_reason='retired_metadata_record' WHERE source_id=%s AND key_hash=%s AND field_id=%s",(issue['source_id'],issue['key_hash'],issue['field_id']))
  classified=query('SELECT source_id,field_id,reason,ignored_reason,COUNT(*) count FROM c5_numeric_issues GROUP BY source_id,field_id,reason,ignored_reason');active=[i for i in classified if i['ignored_reason'] is None];archived=[i for i in classified if i['ignored_reason'] is not None]
  report['ignoredScreenRelationshipIssues']=sum(i['count'] for i in archived if i['ignored_reason']=='legacy_screen_related_record');report['ignoredIssues']=sum(i['count'] for i in archived if i['ignored_reason']=='retired_note_or_trace');report['ignoredConditionalSourceIssues']=sum(i['count'] for i in archived if i['ignored_reason'] in ['unused_related_read','default_related_read_source']);report['remainingIssues']=sum(i['count'] for i in active);report['ignoredIssueSummary']=archived
  path=ROOT.parent/'c5-migration-report.json';old=json.loads(path.read_text());old.setdefault('historicalMigration',{}).setdefault('unresolvedReferences',old.get('unresolvedReferences'));old['historicalMigration'].setdefault('records',old.get('records'));old=apply_report_scope(old,ignored,relation_targets);old['unresolvedReferences']=report['remainingIssues'];old['records']=sum(r['row_count'] for r in registry if r['source_id'] not in retired);old['sources']=len(registry)-len(retired);old['invalidNumericKeys']=sum(i['count'] for i in active if 'not an integer' in i['reason'] or 'BIGINT range' in i['reason']);old['tables']=sum(bool(r['active']) for r in registry if r['source_id'] not in retired);old['ignoredLegacy']['issueCount']=sum(i['count'] for i in archived);old['retiredLegacyPolicy']={'excludedDefinitions':len(ignored),'excludedSources':len(retired),'archivedRecords':report['archivedRecords'],'noteReplacement':'inline notes text','traceReplacement':'AA9088 application trace'};old['status']='corrected_with_data_exceptions' if report['remainingIssues'] or old.get('definitionIssues') else 'corrected'
  old['exceptionSummary']=[{'field_id':i['field_id'],'reason':i['reason'],'count':i['count']} for i in active]
  if 'verification' in old:old['verification']['scopeChanged']=True
  path.write_text(json.dumps(old,indent=2));(ROOT.parent/'legacy-note-trace-policy.json').write_text(json.dumps(report,indent=2))
  print(json.dumps({k:v for k,v in report.items() if k not in ['excludedDefinitions','constraintsRemoved','ignoredIssueSummary']},indent=2));print('Removed constraints:',len(report['constraintsRemoved']))
if __name__=='__main__':run()
