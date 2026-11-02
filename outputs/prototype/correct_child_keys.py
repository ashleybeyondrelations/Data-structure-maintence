"""Correct C5 migration: only single-part owning keys allocate IDs.

Multipart C5 components retain their legacy numeric value and parent context.
Builds a new generation; previous migrated tables and the raw import are retained.
"""
import collections,hashlib,json,re,time
from erp import metadata as m
from erp.migration_policy import exclusions,retired_relationship,related_read_state
from erp.db import connect,query,ROOT
from erp.screen_links import compatibility_columns
from migrate_c5 import keydefs,owner,tuplekey,code,target,columns,expression,valid
OUT=ROOT.parent/'c5-migration-report.json'
def number(value):
 text=str(value).strip()
 if not re.fullmatch('[+-]?[0-9]+',text):raise ValueError('Child C5 key is not an integer')
 value=int(text)
 if not -(2**63)<=value<2**63:raise ValueError('Child C5 key exceeds BIGINT range')
 return value

def repair():
 from erp.sql_storage import catalog
 if catalog():raise ValueError('SQL tables are authoritative. Refusing to rebuild legacy key projections over migrated tables.')
 started=time.time();ignored=exclusions();by=collections.defaultdict(list)
 for d in m.records('AZ1002'):by[d['key_text'][:6]].append(d)
 owners={t:owner(t,fs) for t,fs in by.items()};owners={t:d for t,d in owners.items() if d and t not in ignored}
 all_sources=query('SELECT * FROM c5_migration_sources ORDER BY source_id');sources=[r for r in all_sources if r['table_id'] not in ignored];source_info={s['id']:s for s in query('SELECT id,path,table_id,revision,row_count,export_sha FROM sources')};plans={};canonical={};by_ns={}
 previous_report=json.loads(OUT.read_text()) if OUT.exists() else {}
 (ROOT.parents[1]/'work/c5-before-child-correction.json').write_text(json.dumps(previous_report,indent=2))
 for row in sources:
  t=row['table_id'];fs=by[t];kd=keydefs(fs);own=owners.get(t);names,renamed=columns(fs)
  p={'source':row['source_id'],'table':t,'fields':fs,'dict':{code(d):d for d in fs},'keys':kd,'owner':code(own) if own else None,'auto':bool(own and len(kd)==1),'names':names,'old':row,'backing':'c5_numeric_'+str(row['source_id']),'refs':{},'physical':{code(d) for d in kd},'types':{},'rows':[],'renamed':renamed}
  for d in fs:
   if not retired_relationship(d['key_text']) and code(d) in names and target(d) in owners and code(d)!=p['owner'] and not (code(d)=='A000' and target(d)==t):
    parts=[v.strip() for v in d['strings'][20:24] if v.strip()]+[code(d)]
    p['refs'][code(d)]={'target':target(d),'parts':parts};p['physical'].update(part for part in parts if part in names)
  plans[row['source_id']]=p
  ns=source_info[row['source_id']]['path'].split('/')[0];by_ns[(t,ns)]=row['source_id']
  if row['active']:canonical[t]=row['source_id']
 def target_source(t,sid):
  if plans[sid]['old']['active']:return canonical.get(t)
  return by_ns.get((t,source_info[sid]['path'].split('/')[0]),canonical.get(t))
 def datatype(t,c,seen=None):
  seen=set(seen or [])
  if (t,c) in seen:return 'BIGINT'
  seen.add((t,c));d=next(d for d in by[t] if code(d)==c);kd=keydefs(by[t]);own=owners.get(t)
  if own is d:return 'BIGINT UNSIGNED' if len(kd)==1 else 'BIGINT'
  rt=target(d)
  if rt in owners:return datatype(rt,code(owners[rt]),seen)
  if d['strings'][2].strip()=='C5' and c.startswith('C'):return 'BIGINT'
  maximum=int(float(d['numbers'][2] or 0)) or int(float(d['numbers'][4] or 0)) or 255
  return 'VARCHAR('+str(maximum)+')'
 # Referencing a child carries the child's full parent context, not a global child ID.
 for p in plans.values():
  p['types']={c:datatype(p['table'],c) for c in p['physical']}
  for c,ref in p['refs'].items():
   target_keys=keydefs(by[ref['target']])
   if len(ref['parts'])==len(target_keys):
    for part,td in zip(ref['parts'],target_keys):
     if part in p['names']:
      p['physical'].add(part);p['types'][part]=datatype(ref['target'],code(td))
  p['keyColumns']=[p['names'][code(d)] for d in p['keys']]
 report={'status':'building_corrected_keys','keyPolicyVersion':2,'rules':{'singlePartC5':'BIGINT UNSIGNED AUTO_INCREMENT','multipartC5':'BIGINT, original numeric component, no AUTO_INCREMENT','childUniqueness':'parent components plus child component'},'ignoredLegacy':previous_report.get('ignoredLegacy',{}),'retiredLegacyPolicy':previous_report.get('retiredLegacyPolicy',{}),'excludedLegacyDefinitions':len(ignored),'excludedLegacySources':len(all_sources)-len(sources),'sources':len(plans),'tables':0,'records':0,'autoIncrementRows':0,'childNumericRows':0,'referencesConverted':0,'blankReferences':0,'unresolvedReferences':0,'invalidNumericKeys':0,'definitionIssues':[],'unsupportedDefinitions':previous_report.get('unsupportedDefinitions',[]),'tablesDetail':[]}
 with connect() as db,db.cursor() as q:
  q.execute('''CREATE TABLE IF NOT EXISTS c5_numeric_issues(source_id SMALLINT UNSIGNED NOT NULL,key_hash BINARY(32) NOT NULL,field_id VARCHAR(10) NOT NULL,reason VARCHAR(160) NOT NULL,legacy_value JSON,PRIMARY KEY(source_id,key_hash,field_id))''')
  for name,definition in [('key_policy_version','INT NOT NULL DEFAULT 1'),('auto_increment_key','BOOLEAN NOT NULL DEFAULT FALSE'),('key_columns','JSON NULL')]:
   q.execute('SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME="c5_migration_sources" AND COLUMN_NAME=%s',(name,))
   if not q.fetchone():q.execute(f'ALTER TABLE c5_migration_sources ADD COLUMN `{name}` {definition}')
  # Build fresh backing tables. No child table contains any AUTO_INCREMENT column.
  for sid,p in plans.items():
   declarations=['`__legacy_hash` BINARY(32) NOT NULL UNIQUE','`__legacy_key` TEXT COLLATE utf8mb4_bin NOT NULL']
   for c in sorted(p['physical']):
    column=p['names'][c];typ=p['types'][c]
    declarations.append(f'`{column}` {typ}'+(' COLLATE utf8mb4_bin' if typ.startswith('VARCHAR') else '')+(' NOT NULL AUTO_INCREMENT PRIMARY KEY' if p['auto'] and c==p['owner'] else ' NULL'))
   if not p['auto']:declarations.append('PRIMARY KEY (`__legacy_hash`)')
   q.execute(f"CREATE TABLE IF NOT EXISTS `{p['backing']}` ("+','.join(declarations)+') ENGINE=InnoDB')
   if p['auto']:
    col=p['names'][p['owner']];old=p['old'];q.execute(f"INSERT IGNORE INTO `{p['backing']}` (__legacy_hash,__legacy_key,`{col}`) SELECT __legacy_hash,__legacy_key,`{old['identity_column']}` FROM `{old['backing_table']}`")
   else:q.execute(f"INSERT IGNORE INTO `{p['backing']}` (__legacy_hash,__legacy_key) SELECT __legacy_hash,__legacy_key FROM `{p['old']['backing_table']}`")
   q.execute(f"INSERT INTO `{p['backing']}` (__legacy_hash,__legacy_key) SELECT r.key_hash,r.key_text FROM legacy_records r LEFT JOIN `{p['backing']}` b ON b.__legacy_hash=r.key_hash WHERE r.source_id=%s AND b.__legacy_hash IS NULL",(sid,))
   q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s',(sid,))
   report['records']+=source_info[sid]['row_count'];report['autoIncrementRows']+=source_info[sid]['row_count'] if p['auto'] else 0;report['childNumericRows']+=source_info[sid]['row_count'] if p['owner'] and not p['auto'] else 0
  print('Prepared',len(plans),'corrected schemas;',report['autoIncrementRows'],'single-key records;',report['childNumericRows'],'child records',flush=True)
  # Raw tuple -> numeric/string business tuple. Single-key IDs come from the
  # existing map; child values come exclusively from the original record key.
  maps={};raw_rows={};normalized={};modern_cache={};key_errors={};ambiguous=set()
  def normalize(sid,raw):
   p=plans[sid]
   return tuple(str(int(value)) if p['types'][code(d)].startswith('BIGINT') and re.fullmatch('[+-]?[0-9]+',value) else value for d,value in zip(p['keys'],raw))
  def rawmap(sid):
   if sid in maps:return maps[sid]
   p=plans[sid];expr='`'+p['names'][p['owner']]+'`' if p['auto'] else 'NULL';q.execute(f"SELECT __legacy_hash,__legacy_key,{expr} old_id FROM `{p['backing']}`");result={}
   raw_rows[sid]=q.fetchall()
   for row in raw_rows[sid]:
    raw=tuplekey(row['__legacy_key'],p['fields'])
    if raw in result:result[raw]=None;ambiguous.add((sid,raw))
    else:result[raw]=row
   norm={}
   for raw in result:
    token=normalize(sid,raw)
    if token in norm and norm[token]!=raw:norm[token]=None
    else:norm[token]=raw
   if not p['auto']:
    for raw in result:
     if norm[normalize(sid,raw)] is None:ambiguous.add((sid,raw))
   normalized[sid]=norm;maps[sid]=result;return result
  def modern(sid,raw,stack=None,record_override=None):
   mapping=rawmap(sid)
   if raw not in mapping:
    token=normalize(sid,raw)
    if token in normalized[sid] and normalized[sid][token] is None:raise ValueError('Ambiguous numeric compound key')
    raw=normalized[sid].get(token,raw)
   if raw in mapping and mapping[raw] is None and record_override is None:raise ValueError('Ambiguous legacy compound key')
   cachekey=(sid,raw,record_override['__legacy_hash'] if record_override and (sid,raw) in ambiguous else None)
   if cachekey in modern_cache:return modern_cache[cachekey]
   stack=set(stack or [])
   if cachekey in stack:raise ValueError('Cyclic parent key definition')
   stack.add(cachekey);p=plans[sid];record=record_override or mapping.get(raw)
   if not record:raise ValueError('Target record not found')
   indexes={code(d):i for i,d in enumerate(p['keys'])};result=[]
   for i,d in enumerate(p['keys']):
    c=code(d);value=raw[i]
    if c==p['owner']:
     try:value=record['old_id'] if p['auto'] else number(value)
     except ValueError as e:key_errors[(sid,record['__legacy_hash'],d['key_text'])]=(str(e),[raw[i]]);value=None
    elif target(d) in owners:
     parts=[v.strip() for v in d['strings'][20:24] if v.strip()]+[c];ts=target_source(target(d),sid)
     try:
      if ts is None:raise ValueError('Parent source unavailable')
      parentraw=tuple(raw[indexes[part]] for part in parts)
      parentkey=modern(ts,parentraw,stack);value=parentkey[-1]
      if any(v is None for v in parentkey):raise ValueError('Parent key is unresolved')
     except (KeyError,ValueError) as e:key_errors[(sid,record['__legacy_hash'],d['key_text'])]=(str(e),[raw[i]]);value=None
    elif d['strings'][2].strip()=='C5':
     try:value=number(value)
     except ValueError as e:key_errors[(sid,record['__legacy_hash'],d['key_text'])]=(str(e),[raw[i]]);value=None
    result.append(value)
   if (sid,raw) in ambiguous and not p['auto'] and result and all(v is not None for v in result):
    result[-1]=None;key_errors[(sid,record['__legacy_hash'],p['keys'][-1]['key_text'])]=('Ambiguous legacy compound key',list(raw))
   modern_cache[cachekey]=tuple(result);return tuple(result)
  def update(p,cols,rows):
   if not rows:return
   types=[p['types'][c] for c in cols];q.execute('DROP TEMPORARY TABLE IF EXISTS c5_numeric_batch')
   q.execute('CREATE TEMPORARY TABLE c5_numeric_batch(h BINARY(32) PRIMARY KEY,'+','.join(f'v{i} {typ}'+(' COLLATE utf8mb4_bin' if typ.startswith('VARCHAR') else '')+' NULL' for i,typ in enumerate(types))+') ENGINE=InnoDB')
   db.begin()
   sql='INSERT INTO c5_numeric_batch VALUES('+','.join(['%s']*(len(cols)+1))+')'
   for start in range(0,len(rows),1000):q.executemany(sql,rows[start:start+1000])
   assignments=','.join(f'b.`{p["names"][c]}`=v.v{i}' for i,c in enumerate(cols))
   q.execute(f"UPDATE `{p['backing']}` b JOIN c5_numeric_batch v ON b.__legacy_hash=v.h SET "+assignments);db.commit()
  # First restore all numeric children and their converted parent components.
  for sid,p in plans.items():
   cols=[code(d) for d in p['keys']]
   if not cols:continue
   rows=[]
   rawmap(sid)
   for record in raw_rows[sid]:
    raw=tuplekey(record['__legacy_key'],p['fields']);rows.append((record['__legacy_hash'],*modern(sid,raw,record_override=record)))
   if p['auto']:continue
   update(p,cols,rows)
  print('Restored child numbers and parent contexts',flush=True)
  # Then translate references to the same multipart business keys.
  for index,(sid,p) in enumerate(plans.items(),1):
   for c,ref in p['refs'].items():
    if c.startswith('C'):continue # handled with the business key above
    target_keys=keydefs(by[ref['target']]);parts=ref['parts'];ts=target_source(ref['target'],sid)
    if len(parts)!=len(target_keys) or any(part not in p['dict'] for part in parts):
     report['definitionIssues'].append({'field':p['table']+c,'reason':'Reference does not declare the full target key'});continue
    conditional=p['table']+c=='AZ1333A069'
    select=','.join(expression(p['dict'][part])+f' v{i}' for i,part in enumerate(parts))
    if conditional:select+=",TRIM(JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[5]'))) policy_key_field"
    q.execute('SELECT r.key_hash,'+select+' FROM legacy_records r WHERE r.source_id=%s',(sid,));data=q.fetchall();rows=[];cols=[part for part in parts if not (p['auto'] and part==p['owner'])];indices=[parts.index(part) for part in cols];errors=[];inactive_overrides=[]
    for r in data:
     raw=tuple(str(r['v'+str(i)] or '').strip() for i in range(len(parts)))
     if conditional and related_read_state(r['policy_key_field'],raw[0],raw[-1])!='explicit_related_read_source':
      inactive_overrides.append((r['key_hash'],*[None]*len(parts)));report['inactiveRelatedReadSources']=report.get('inactiveRelatedReadSources',0)+1;continue
     if not raw[-1]:report['blankReferences']+=1;value=[None]*len(parts)
     else:
      try:
       if ts is None:raise ValueError('Target source unavailable')
       value=modern(ts,raw)
       if any(v is None for v in value):raise ValueError('Target compound key is unresolved')
       report['referencesConverted']+=1
      except ValueError as e:
       value=[None]*len(parts)
       if re.fullmatch('0+',raw[-1]):report['blankReferences']+=1
       else:errors.append((sid,r['key_hash'],p['table']+c,str(e),json.dumps(raw)))
     # Never clear shared parent/key fields merely because an optional child
     # reference is blank or unresolved. Only its terminal component is NULL.
     if value[-1] is None:rows.append((r['key_hash'],None));continue
     rows.append((r['key_hash'],*value))
    # Valid links update their full context; unresolved links clear only the
    # terminal field, leaving this record's independent key components intact.
    valid_rows=[row for row in rows if len(row)==len(parts)+1 and row[-1] is not None]
    null_rows=[(row[0],None) for row in rows if row[-1] is None]
    if cols and valid_rows:update(p,cols,[(row[0],*[row[i+1] for i in indices]) for row in valid_rows])
    update(p,[c],null_rows)
    if inactive_overrides:update(p,parts,inactive_overrides)
    if errors:q.executemany('INSERT INTO c5_numeric_issues(source_id,key_hash,field_id,reason,legacy_value) VALUES(%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE reason=VALUES(reason),legacy_value=VALUES(legacy_value)',errors)
   if index%100==0:print('Translated',index,'/',len(plans),'sources',flush=True)
  if key_errors:
   errors=[(sid,h,f,reason,json.dumps(raw)) for (sid,h,f),(reason,raw) in key_errors.items()]
   for start in range(0,len(errors),1000):q.executemany('INSERT INTO c5_numeric_issues(source_id,key_hash,field_id,reason,legacy_value) VALUES(%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE reason=VALUES(reason),legacy_value=VALUES(legacy_value)',errors[start:start+1000])
  # Uniqueness is scoped by the full business key, never the child number alone.
  for sid,p in plans.items():
   if p['keys'] and not p['auto']:
    q.execute('SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND INDEX_NAME="business_key"',(p['backing'],))
    if not q.fetchone():q.execute(f"ALTER TABLE `{p['backing']}` ADD UNIQUE KEY business_key ("+','.join('`'+c+'`' for c in p['keyColumns'])+')')
  foreign_keys=0
  for sid,p in plans.items():
   for c,ref in p['refs'].items():
    ts=target_source(ref['target'],sid);parts=ref['parts']
    if ts is None or len(parts)!=len(plans[ts]['keys']) or any(part not in p['names'] for part in parts):continue
    if any(p['types'][part]!=plans[ts]['types'][code(td)] for part,td in zip(parts,plans[ts]['keys'])):report['definitionIssues'].append({'field':p['table']+c,'reason':'Conflicting parent/key SQL types'});continue
    name=f'c5n_fk_{sid}_{c}';q.execute('SELECT 1 FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME=%s AND CONSTRAINT_NAME=%s',(p['backing'],name))
    if not q.fetchone():q.execute(f"ALTER TABLE `{p['backing']}` ADD CONSTRAINT `{name}` FOREIGN KEY ("+','.join('`'+p['names'][part]+'`' for part in parts)+f") REFERENCES `{plans[ts]['backing']}` ("+','.join('`'+col+'`' for col in plans[ts]['keyColumns'])+')')
    foreign_keys+=1
  # Publish only after data and composite constraints are built successfully.
  for sid,p in plans.items():
   if not p['old']['active']:continue
   select=['r.key_text AS `_legacy_key`','HEX(r.key_bytes) AS `_legacy_key_hex`']
   for d in p['fields']:
    c=code(d)
    if c not in p['names']:continue
    expr=f"b.`{p['names'][c]}`" if c in p['physical'] else expression(d)
    if expr and p['table'] in {'AZ1001','AZ1002'} and p['names'][c]=='isInterpretedMetadata':expr="COALESCE(CAST("+expr+" AS UNSIGNED),0)"
    if expr:select.append(expr+f" AS `{p['names'][c]}`")
   select.extend(compatibility_columns(p['table'],set(p['names'].values())))
   q.execute(f"CREATE OR REPLACE VIEW `{p['old']['sql_name']}` AS SELECT "+','.join(select)+f" FROM legacy_records r JOIN `{p['backing']}` b ON r.source_id={sid} AND r.key_hash=b.__legacy_hash")
   report['tables']+=1
  for sid,p in plans.items():
   q.execute('UPDATE c5_migration_sources SET backing_table=%s,identity_column=%s,column_map=%s,key_policy_version=2,auto_increment_key=%s,key_columns=%s WHERE source_id=%s',(p['backing'],p['names'].get(p['owner'],'__legacy_hash'),json.dumps({c:p['names'][c] for c in p['physical']}),p['auto'],json.dumps(p['keyColumns']),sid))
   report['tablesDetail'].append({'sourceId':sid,'source':source_info[sid]['path'],'table':p['table'],'backing':p['backing'],'sqlName':p['old']['sql_name'],'autoIncrement':p['auto'],'keyColumns':p['keyColumns'],'rows':source_info[sid]['row_count']})
  report['ambiguousLegacyKeys']=len(ambiguous);report['foreignKeys']=foreign_keys;report['unresolvedReferences']=query('SELECT COUNT(*) n FROM c5_numeric_issues i JOIN c5_migration_sources s ON s.source_id=i.source_id WHERE s.exclusion_kind IS NULL AND i.ignored_reason IS NULL')[0]['n'];report['invalidNumericKeys']=query('SELECT COUNT(*) n FROM c5_numeric_issues i JOIN c5_migration_sources s ON s.source_id=i.source_id WHERE s.exclusion_kind IS NULL AND i.ignored_reason IS NULL AND (i.reason LIKE "%%not an integer%%" OR i.reason LIKE "%%BIGINT range%%")')[0]['n'];report['exceptionSummary']=query('SELECT i.field_id,i.reason,COUNT(*) count FROM c5_numeric_issues i JOIN c5_migration_sources s ON s.source_id=i.source_id WHERE s.exclusion_kind IS NULL AND i.ignored_reason IS NULL GROUP BY i.field_id,i.reason ORDER BY count DESC')
  report['status']='corrected_with_data_exceptions' if report['unresolvedReferences'] or report['definitionIssues'] else 'corrected';report['elapsedSeconds']=round(time.time()-started,2);report['rawImportUnchanged']=True
  OUT.write_text(json.dumps(report,indent=2,default=str));print(json.dumps({k:v for k,v in report.items() if k not in ['tablesDetail','exceptionSummary','definitionIssues']},indent=2),flush=True)
if __name__=='__main__':repair()
