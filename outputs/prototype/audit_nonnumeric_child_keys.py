"""Read-only bulk audit of owning C5 components in multipart legacy keys."""
import collections,json,re,time
from erp import metadata as m
from erp.db import query,ROOT
from erp.migration_policy import exclusions
from migrate_c5 import keydefs,owner,code,target

def run():
 started=time.time();fields=collections.defaultdict(list)
 for d in m.records('AZ1002'):fields[d['key_text'][:6]].append(d)
 labels={d['key_text']:d['strings'][1].strip() for d in m.records('AZ1001')};retired=exclusions();sources=query('SELECT id,path,table_id,row_count FROM sources WHERE status=%s',('complete',));registry={r['source_id']:r for r in query('SELECT source_id,exclusion_kind FROM c5_migration_sources')};by_table=collections.defaultdict(list)
 for source in sources:by_table[source['table_id']].append(source)
 groups=[];unassessed=[];checked_sources=0;checked_records=0;checked_tables=0
 for table,source_rows in sorted(by_table.items()):
  fs=fields.get(table)
  if not fs:
   if sum(s['row_count'] for s in source_rows):unassessed.append({'table':table,'records':sum(s['row_count'] for s in source_rows),'reason':'No current field dictionary to identify multipart C5 owners'})
   continue
  kd=keydefs(fs);own=owner(table,fs)
  if len(kd)<2 or not own:continue
  owning_parts=[d for d in kd if d['strings'][2].strip()=='C5' and target(d) in ['',table]]
  for own in owning_parts:
   offset=int(float(own['numbers'][3] or 0));width=int(float(own['numbers'][4] or 0))
   if offset<1 or width<1:
    unassessed.append({'table':table,'field':own['key_text'],'reason':'Invalid child key offset/width'});continue
   checked_tables+=int(own is owning_parts[0]);checked_sources+=len(source_rows) if own is owning_parts[0] else 0;checked_records+=sum(s['row_count'] for s in source_rows) if own is owning_parts[0] else 0
   ids=[s['id'] for s in source_rows];source_map={s['id']:s for s in source_rows};slots=','.join(['%s']*len(ids))
   sql='SELECT source_id,key_text,description,TRIM(SUBSTRING(key_text,%s,%s)) child_value FROM legacy_records WHERE source_id IN ('+slots+") AND NOT REGEXP_LIKE(TRIM(SUBSTRING(key_text,%s,%s)),'^[+-]?[0-9]+$','c') ORDER BY source_id,key_text"
   rows=query(sql,[offset,width,*ids,offset,width]);scopes=collections.defaultdict(list)
   for row in rows:
    sid=row['source_id'];scope='retired_legacy' if table in retired or registry.get(sid,{}).get('exclusion_kind') else 'migrated_scope' if sid in registry else 'not_yet_migrated'
    scopes[scope].append({'sourceId':sid,'source':source_map[sid]['path'],'key':row['key_text'],'value':row['child_value'],'description':row['description'],'issue':'blank' if not row['child_value'] else 'nonnumeric'})
   for scope,bad in scopes.items():groups.append({'table':table,'description':labels.get(table,''),'field':own['key_text'],'fieldDescription':own['strings'][1].strip(),'scope':scope,'count':len(bad),'blankCount':sum(not x['value'] for x in bad),'distinctValues':sorted({x['value'] for x in bad}),'records':bad})
 report={'method':'Owning C5 component of multipart keys only; original packed-key slices from dictionary offsets. Single-part C5 identities may legitimately have legacy text IDs and are excluded. Referenced parent components are not relabeled as corrupt child IDs.','dataChanged':False,'checkedTables':checked_tables,'checkedSources':checked_sources,'checkedRecords':checked_records,'badRecords':sum(g['count'] for g in groups),'countsByScope':{scope:sum(g['count'] for g in groups if g['scope']==scope) for scope in ['migrated_scope','not_yet_migrated','retired_legacy']},'groups':groups,'unassessed':unassessed,'elapsedSeconds':round(time.time()-started,2)}
 (ROOT.parent/'nonnumeric-child-keys.json').write_text(json.dumps(report,indent=2))
 lines=['NONNUMERIC MULTIPART C5 CHILD KEYS','',report['method'],'',f"Checked {checked_tables} tables / {checked_sources} sources / {checked_records:,} records.",f"Found {report['badRecords']} bad records. Scope counts: {report['countsByScope']}",'']
 for g in groups:
  lines.append(f"{g['table']} — {g['description']} / {g['field']} ({g['fieldDescription']}) — {g['scope']}: {g['count']} records")
  for r in g['records']:lines.append(f"  {r['source']}: key={r['key']!r}, child={r['value']!r}, description={r['description']!r}")
  lines.append('')
 lines.append(f"Unassessed source tables without a usable current dictionary: {len(unassessed)} (details in JSON).")
 (ROOT.parent/'nonnumeric-child-keys.txt').write_text('\n'.join(lines)+'\n');print(json.dumps({k:v for k,v in report.items() if k not in ['groups','unassessed']},indent=2))
if __name__=='__main__':run()
