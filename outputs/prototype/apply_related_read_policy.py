"""Validate AZ1333's source override only when Java actually uses it."""
import json
from erp.db import connect,query,ROOT
from erp.migration_policy import related_read_state

def run():
 result={'rule':'AZJFRM30 related read requires Key Field; blank source module or table 0000 uses the owning screen','inactiveRows':0,'defaultSourceRows':0,'explicitSourceRows':0,'normalizedPairs':0,'issuesExcluded':0,'sources':[]}
 with connect() as db,db.cursor() as q:
  for src in query('SELECT * FROM c5_migration_sources WHERE table_id=%s AND exclusion_kind IS NULL',('AZ1333',)):
   mapping=json.loads(src['column_map']) if isinstance(src['column_map'],str) else src['column_map'];module_col,table_col=mapping['A068'],mapping['A069']
   q.execute(f"SELECT r.key_hash,TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[5]'))) key_field,TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[68]'))) source_module,TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[69]'))) source_table,b.`{module_col}` converted_module,b.`{table_col}` converted_table FROM legacy_records r JOIN `{src['backing_table']}` b ON b.__legacy_hash=r.key_hash WHERE r.source_id=%s",(src['source_id'],));rows=q.fetchall();inactive=[];flags=[]
   issue_keys={r['key_hash'] for r in query("SELECT key_hash FROM c5_numeric_issues WHERE source_id=%s AND field_id='AZ1333A069'",(src['source_id'],))}
   for row in rows:
    state=related_read_state(row['key_field'],row['source_module'],row['source_table'])
    if state=='explicit_related_read_source':result['explicitSourceRows']+=1
    else:
     result['inactiveRows' if state=='unused_related_read' else 'defaultSourceRows']+=1;inactive.append((row['key_hash'],))
     if row['converted_module'] is not None or row['converted_table'] is not None:result['normalizedPairs']+=1
    if row['key_hash'] in issue_keys:flags.append((None if state=='explicit_related_read_source' else state,src['source_id'],row['key_hash']))
   q.execute('CREATE TEMPORARY TABLE IF NOT EXISTS inactive_related_source(key_hash BINARY(32) PRIMARY KEY) ENGINE=InnoDB');q.execute('DELETE FROM inactive_related_source');db.begin()
   for start in range(0,len(inactive),1000):q.executemany('INSERT INTO inactive_related_source VALUES(%s)',inactive[start:start+1000])
   q.execute(f"UPDATE `{src['backing_table']}` b JOIN inactive_related_source i ON i.key_hash=b.__legacy_hash SET b.`{module_col}`=NULL,b.`{table_col}`=NULL")
   # Flag existing issues individually; a different row with an active override
   # remains actionable even though it uses the same dictionary field.
   for start in range(0,len(flags),1000):
    for reason,sid,h in flags[start:start+1000]:q.execute("UPDATE c5_numeric_issues SET ignored_reason=%s WHERE source_id=%s AND key_hash=%s AND field_id='AZ1333A069' AND (ignored_reason IS NULL OR ignored_reason IN ('unused_related_read','default_related_read_source'))",(reason,sid,h))
   db.commit();result['sources'].append(src['source_id'])
  result['issuesExcluded']=query("SELECT COUNT(*) n FROM c5_numeric_issues WHERE field_id='AZ1333A069' AND ignored_reason IN ('unused_related_read','default_related_read_source')")[0]['n']
  active=query('SELECT i.field_id,i.reason,COUNT(*) count FROM c5_numeric_issues i JOIN c5_migration_sources s ON s.source_id=i.source_id WHERE s.exclusion_kind IS NULL AND i.ignored_reason IS NULL GROUP BY i.field_id,i.reason ORDER BY count DESC');result['remainingIssues']=sum(r['count'] for r in active)
  p=ROOT.parent/'c5-migration-report.json';report=json.loads(p.read_text());report['exceptionSummary']=active;report['unresolvedReferences']=result['remainingIssues'];report['conditionalRelatedReadPolicy']=result;report.setdefault('ignoredLegacy',{})['conditionalSourceIssueCount']=result['issuesExcluded'];report['ignoredLegacy']['issueCount']=query('SELECT COUNT(*) n FROM c5_numeric_issues WHERE ignored_reason IS NOT NULL')[0]['n'];p.write_text(json.dumps(report,indent=2))
  (ROOT.parent/'related-read-source-policy.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
if __name__=='__main__':run()
