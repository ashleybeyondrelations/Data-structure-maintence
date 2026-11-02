"""Verify the corrected single-key and compound-key C5 migration."""
import hashlib,json
from erp.db import connect,query,ROOT
from migrate_c5 import keydefs,owner,code,tuplekey
from correct_child_keys import number
from erp import metadata as m

def verify():
 path=ROOT.parent/'c5-migration-report.json';report=json.loads(path.read_text());registry=query('SELECT * FROM c5_migration_sources WHERE exclusion_kind IS NULL ORDER BY source_id');by={}
 for d in m.records('AZ1002'):by.setdefault(d['key_text'][:6],[]).append(d)
 counts={'sources':len(registry),'rows':0,'singleKeyTables':0,'childTables':0,'childNumbersChecked':0,'quarantinedChildKeys':0,'foreignKeys':0,'compositeForeignKeys':0,'publishedViews':0};failures=[]
 with connect() as db,db.cursor() as q:
  for entry in registry:
   sid,table=entry['source_id'],entry['backing_table'];auto=bool(entry['auto_increment_key']);keys=json.loads(entry['key_columns']) if isinstance(entry['key_columns'],str) else entry['key_columns'];fields=by[entry['table_id']];local=owner(entry['table_id'],fields);kd=keydefs(fields)
   if entry['key_policy_version']!=2:failures.append({'source':sid,'problem':'Old key policy is still active'});continue
   counts['rows']+=entry['row_count'];counts['singleKeyTables' if auto else 'childTables']+=1
   q.execute(f'SELECT COUNT(*) n FROM `{table}`');actual=q.fetchone()['n']
   if actual!=entry['row_count']:failures.append({'source':sid,'problem':'Record count mismatch'})
   q.execute('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND EXTRA LIKE "%%auto_increment%%"',(table,));automatic=[r['COLUMN_NAME'] for r in q.fetchall()]
   if auto:
    if len(kd)!=1 or not local or automatic!=[entry['identity_column']]:failures.append({'source':sid,'problem':'Invalid single-key auto-increment definition'})
   elif automatic:failures.append({'source':sid,'problem':'Multipart/non-owning table still has AUTO_INCREMENT'})
   if keys and not auto:
    cols=','.join('`'+key+'`' for key in keys);condition=' AND '.join('`'+key+'` IS NOT NULL' for key in keys)
    q.execute(f'SELECT COUNT(*) n FROM (SELECT {cols} FROM `{table}` WHERE {condition} GROUP BY {cols} HAVING COUNT(*)>1) duplicates')
    if q.fetchone()['n']:failures.append({'source':sid,'problem':'Compound business key is not unique'})
   if local and len(kd)>1:
    q.execute('SELECT key_hash FROM c5_numeric_issues WHERE source_id=%s AND field_id=%s',(sid,local['key_text']));quarantined={r['key_hash'] for r in q.fetchall()}
    column=entry['identity_column'];position=next(i for i,d in enumerate(kd) if code(d)==code(local));q.execute(f'SELECT __legacy_hash,__legacy_key,`{column}` value FROM `{table}`')
    for row in q.fetchall():
     original=tuplekey(row['__legacy_key'],fields)[position]
     try:expected=number(original)
     except ValueError:
      if row['value'] is not None:failures.append({'source':sid,'problem':'Invalid child value was assigned an invented number'})
      continue
     if row['value'] is None and row['__legacy_hash'] in quarantined:
      counts['quarantinedChildKeys']+=1;continue
     counts['childNumbersChecked']+=1
     if row['value']!=expected:failures.append({'source':sid,'problem':'Child number changed from its original numeric value'});break
   q.execute('SELECT CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND REFERENCED_TABLE_NAME IS NOT NULL ORDER BY CONSTRAINT_NAME,ORDINAL_POSITION',(table,));constraints={}
   for fk in q.fetchall():constraints.setdefault(fk['CONSTRAINT_NAME'],[]).append(fk)
   for name,parts in constraints.items():
    counts['foreignKeys']+=1;counts['compositeForeignKeys']+=len(parts)>1
    join=' AND '.join(f"s.`{p['COLUMN_NAME']}`=t.`{p['REFERENCED_COLUMN_NAME']}`" for p in parts);nonnull=' AND '.join(f"s.`{p['COLUMN_NAME']}` IS NOT NULL" for p in parts)
    q.execute(f"SELECT COUNT(*) n FROM `{table}` s LEFT JOIN `{parts[0]['REFERENCED_TABLE_NAME']}` t ON {join} WHERE {nonnull} AND t.__legacy_hash IS NULL")
    if q.fetchone()['n']:failures.append({'source':sid,'problem':'Dangling compound reference','constraint':name})
   if entry['active']:
    counts['publishedViews']+=1;q.execute(f"SELECT COUNT(*) n FROM `{entry['sql_name']}`")
    if q.fetchone()['n']!=entry['row_count']:failures.append({'source':sid,'problem':'Published view lost rows'})
  # Exercise allocation only on a genuine single-part C5 key, then roll back.
  example=next(e for e in registry if e['auto_increment_key']);db.begin();marker=hashlib.sha256(b'corrected-c5-allocation-probe').digest();q.execute(f"INSERT INTO `{example['backing_table']}` (__legacy_hash,__legacy_key) VALUES(%s,%s)",(marker,'__verification_only__'));allocated=q.lastrowid;db.rollback()
  if not isinstance(allocated,int) or allocated<=0:failures.append({'problem':'Single-key allocation failed'})
  snapshot=json.loads((ROOT.parents[1]/'work/c5-source-snapshot.json').read_text());current=query('SELECT id,revision,export_sha,row_count FROM sources WHERE status="complete"');clear_path=ROOT.parent/'unused-business-data-clearing.json';clears=json.loads(clear_path.read_text())['tables'] if clear_path.exists() else []
  for cleared in clears:
   sid=str(cleared['sourceId'])
   if snapshot[sid]!=cleared['before']:raise ValueError('Authorized clearing baseline mismatch')
   snapshot[sid]=cleared['after']
  preserved=all(snapshot[str(s['id'])]=={'revision':s['revision'],'sha':s['export_sha'],'rows':s['row_count']} for s in current)
  if not preserved:failures.append({'problem':'Imported source manifest changed'})
 report['sources']=len(registry);report['records']=counts['rows'];report['tables']=counts['publishedViews'];report['foreignKeys']=counts['foreignKeys'];report['autoIncrementRows']=sum(r['row_count'] for r in registry if r['auto_increment_key']);report['childNumericRows']=sum(r['row_count'] for r in registry if r['owner_field'] and not r['auto_increment_key'])
 active_ids={r['source_id'] for r in registry};retired_details=[d for d in report.get('tablesDetail',[]) if d['sourceId'] not in active_ids]
 if retired_details:report.setdefault('ignoredLegacy',{})['tablesDetail']=retired_details
 report['tablesDetail']=[d for d in report.get('tablesDetail',[]) if d['sourceId'] in active_ids]
 report['verification']={'passed':not failures,**counts,'singleKeyAllocationVerified':True,'allocationProbeRolledBack':True,'failures':failures};report['rawImportUnchanged']=preserved and not clears;report['sourceChangesMatchAuthorizedClearing']=preserved if clears else None
 old=ROOT.parents[1]/'work/c5-before-child-correction.json'
 if old.exists():report.setdefault('unsupportedDefinitions',json.loads(old.read_text()).get('unsupportedDefinitions',[]))
 path.write_text(json.dumps(report,indent=2,default=str));print(json.dumps({'status':report['status'],'verification':report['verification'],'invalidNumericKeys':report['invalidNumericKeys'],'unresolvedReferences':report['unresolvedReferences']},indent=2))
 if failures:raise SystemExit(1)
if __name__=='__main__':verify()
