"""Remove verified unused N/A dictionary fields and their SQL projections.

Audit plan is produced by work/audit_na_cleanup.py. Default is preflight only.
Recovery copies are files, not new live database tables or dictionary entries.
"""
import argparse,collections,datetime,gzip,hashlib,json,os,re
from pathlib import Path
from erp import metadata as m
from erp.db import query,connect,ROOT
from migrate_c5 import columns
PROJECT=ROOT.parents[1]
PLAN=ROOT.parent/'na-field-cleanup-plan.json'
REPORT=ROOT.parent/'na-field-cleanup.json'

def split_select(definition):
 """Split only the outer SELECT list, respecting SQL strings, quotes and nesting."""
 match=re.match(r'\s*select\s+',definition,re.I)
 if not match:raise ValueError('Expected plain SELECT view')
 start=match.end();part=start;depth=0;quote=None;items=[];i=start
 while i<len(definition):
  char=definition[i]
  if quote:
   if char=='\\' and quote!='`':i+=2;continue
   if char==quote:
    if i+1<len(definition) and definition[i+1]==quote:i+=2;continue
    quote=None
  elif char in "'\"`":quote=char
  elif char=='(':depth+=1
  elif char==')':depth-=1
  elif depth==0:
   if char==',':items.append(definition[part:i].strip());part=i+1
   elif definition[i:i+4].lower()=='from' and (i==0 or definition[i-1].isspace()) and (i+4==len(definition) or definition[i+4].isspace()):
    items.append(definition[part:i].strip());return items,definition[i:]
  i+=1
 raise ValueError('Missing outer FROM clause')

def remove_columns(definition,names):
 items,tail=split_select(definition);removed=[];kept=[]
 for item in items:
  alias=re.search(r'\bas\s+`([^`]+)`\s*$',item,re.I)
  if alias and alias[1] in names:removed.append(alias[1])
  else:kept.append(item)
 if not kept:raise ValueError('Refusing empty SQL projection')
 return 'SELECT '+','.join(kept)+' '+tail,removed

def pack(value):
 if isinstance(value,bytes):return {'__bytes_hex__':value.hex()}
 if isinstance(value,(datetime.datetime,datetime.date)):return {'__datetime__':value.isoformat()}
 return str(value)

def owns_projection(registry,definition):
 sources={int(value) for value in re.findall(r'`source_id`\s*=\s*(\d+)',definition)}
 return registry['source_id'] in sources if sources else bool(registry['active'])

def preflight():
 plan=json.loads(PLAN.read_text());current=query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id')
 if current!=plan['sourceSnapshot']:raise ValueError('Source revisions changed; rebuild the audit before applying')
 if m.epoch()!=plan['dictionaryEpoch']:raise ValueError('Metadata changed; rebuild audit')
 wanted=set(plan['remove']);dictionary=m.records('AZ1002');defs={d['key_text']:d for d in dictionary};bytable=collections.defaultdict(list)
 for key in wanted:
  d=defs.get(key)
  named_placeholder=bool(d and key in plan.get('allowedNamedUnused',[]) and key[6]=='X' and d['strings'][3].strip()=='notUsed')
  approved_relabel=bool(d and key in plan.get('approvedRelabeledFields',{}) and d['strings'][1].strip()==plan['approvedRelabeledFields'][key] and not d['strings'][3].strip() and float(d['numbers'][14] or 0)==0)
  if not d or (not re.fullmatch(r'N[\s./_-]*A',d['strings'][1].strip(),re.I) and not approved_relabel) or (d['strings'][3].strip() and not named_placeholder):raise ValueError('Candidate no longer verified for retirement: '+key)
  bytable[key[:6]].append(key)
 regs=query('SELECT * FROM c5_migration_sources');regbyview={r['sql_name']:r for r in regs};views={r['TABLE_NAME']:r['VIEW_DEFINITION'] for r in query('SELECT TABLE_NAME,VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE()')}
 usage=collections.defaultdict(set)
 for row in query('SELECT VIEW_NAME,TABLE_NAME FROM information_schema.VIEW_TABLE_USAGE WHERE VIEW_SCHEMA=DATABASE() AND TABLE_SCHEMA=DATABASE()'):usage[row['TABLE_NAME']].add(row['VIEW_NAME'])
 blocked=collections.defaultdict(set);changes=[];physical=[]
 for reg in regs:
  table=reg['table_id'];keys=bytable.get(table,[])
  if not keys:continue
  names,_=columns([d for d in dictionary if d['key_text'].startswith(table)]);cm=json.loads(reg['column_map']) if isinstance(reg['column_map'],str) else reg['column_map'];fieldnames={key:names[key[6:]] for key in keys if key[6:] in names}
  view=reg['sql_name'];definition=views.get(view)
  if not definition:continue
  items,_=split_select(definition)
  for key,name in fieldnames.items():
   quoted='`'+name+'`'
   # Any use beyond the field's own projection is an unresolved dependency.
   for item in items:
    alias=re.search(r'\bas\s+`([^`]+)`\s*$',item,re.I)
    expression=item[:alias.start()] if alias else item
    if quoted in expression and (not alias or alias[1]!=name):blocked[key].add('another_SQL_projection_expression')
   for dependent in usage.get(view,set()):
    if dependent!=view and (quoted in views.get(dependent,'') or re.search(r'(?:\w+\.)?\*',views.get(dependent,''))):blocked[key].add('dependent_SQL_view:'+dependent)
   if key[6:] in cm:
    for row in query('SELECT INDEX_NAME FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',(reg['backing_table'],cm[key[6:]])):blocked[key].add('physical_SQL_index:'+row['INDEX_NAME'])
    for row in query('SELECT TABLE_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND ((TABLE_NAME=%s AND COLUMN_NAME=%s) OR (REFERENCED_TABLE_NAME=%s AND REFERENCED_COLUMN_NAME=%s))',(reg['backing_table'],cm[key[6:]],reg['backing_table'],cm[key[6:]])):blocked[key].add('physical_SQL_constraint')
    physical.append({'field':key,'table':reg['backing_table'],'column':cm[key[6:]],'sourceId':reg['source_id']})
  # Several archived sources can share one published view name. Only its actual
  # source (or the active registry entry) owns that SQL projection.
  if owns_projection(reg,definition):
   changes.append({'view':view,'before':definition,'fields':fieldnames,'sourceId':reg['source_id']})
 # Views outside the registry may still directly project the same source arrays. Protect
 # matching field codes rather than silently leave an exposed SQL alias behind.
 own_views={c['view'] for c in changes}
 for view,definition in views.items():
  if view in own_views:continue
  for reg in regs:
   if reg['table_id'] not in bytable:continue
   if re.search(r'`source_id`\s*=\s*'+str(reg['source_id'])+r'\b',definition):
    for key in bytable[reg['table_id']]:
     if re.search(r'\bas\s+`(?:legacy_)?'+re.escape(key[6:])+r'`',definition,re.I):blocked[key].add('additional_SQL_projection:'+view)
 # Recheck stored values: business writes need not increment metadata revisions.
 for source_row in query("SELECT id,table_id FROM sources WHERE status='complete' AND row_count>0"):
  table=source_row['table_id'].removesuffix('J') if len(source_row['table_id'])==7 and source_row['table_id'].endswith('J') else source_row['table_id']
  fields=[k for k in bytable.get(table,[]) if k[6] in 'AN' and k not in blocked]
  if not fields:continue
  for row in query('SELECT strings,numbers FROM legacy_records WHERE source_id=%s',(source_row['id'],)):
   arrays={a:json.loads(row[a]) if isinstance(row[a],str) else row[a] for a in ['strings','numbers']}
   if any(arrays[a] is None for a in arrays):
    for key in fields:blocked[key].add('unparsed_record_at_preflight')
    continue
   for key in fields:
    values=arrays['strings' if key[6]=='A' else 'numbers'];index=int(key[7:]);value=values[index] if index<len(values) else None
    empty=('',) if key[6]=='A' else ('','0','0.0','0.00')
    metadata_retirement=plan.get('retireGeneratorMetadataSlots') and key.startswith('AZ')
    authorized_stored_retirement=plan.get('allowStoredImportValuesForRetirement') and key in plan.get('approvedRelabeledFields',{})
    if value is not None and str(value).strip() not in empty and not (metadata_retirement or authorized_stored_retirement):blocked[key].add('nondefault_value_at_preflight')
 # Preserve the generated names of every surviving SQL column.
 for table,keys in bytable.items():
  before,_=columns([d for d in dictionary if d['key_text'].startswith(table)])
  after,_=columns([d for d in dictionary if d['key_text'].startswith(table) and (d['key_text'] not in wanted or d['key_text'] in blocked)])
  if any(before[code]!=name for code,name in after.items()):
   for key in keys:blocked[key].add('would_rename_surviving_SQL_column')
 final=wanted-blocked.keys();finalchanges=[]
 for change in changes:
  fields={k:v for k,v in change['fields'].items() if k in final};after,removed=remove_columns(change['before'],set(fields.values()))
  if removed:finalchanges.append({**change,'fields':fields,'after':after,'removedColumns':removed})
 # Only delete definition rows that have no physical incoming key references.
 source=m.source('AZ1002');dictreg=next(r for r in regs if r['source_id']==source['id'])
 incoming=query('SELECT TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s ORDER BY TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION',(dictreg['backing_table'],))
 if incoming:raise ValueError('Dictionary has incoming SQL keys; extend preflight with row-level join checks')
 # Retired generated controls/columns must not leave references to removed fields.
 for binding in plan.get('retiredBindings',[]):
  if not set(binding['fields']) & final:raise ValueError('Binding no longer belongs to a retired field')
 related_sources={}
 for change in plan.get('retiredBindings',[])+plan.get('indexEdits',[])+plan.get('referenceEdits',[]):
  if change['sourceId'] not in related_sources:
   related_sources[change['sourceId']]=query('SELECT * FROM sources WHERE id=%s',(change['sourceId'],))[0]
  registry=next(r for r in regs if r['source_id']==change['sourceId']);mapping=json.loads(registry['column_map']) if isinstance(registry['column_map'],str) else registry['column_map']
  if any('A'+str(slot).zfill(3) in mapping for slot in change.get('setSlots',{})):raise ValueError('Retargeted slot needs physical reference conversion; review plan')
 # Preflight incoming SQL references before deleting generated metadata rows.
 deleted={(b['sourceId'],b['record']) for b in plan.get('retiredBindings',[])}
 reference_edits={(b['sourceId'],b['record']):b for b in plan.get('referenceEdits',[])}
 for source_id in {b['sourceId'] for b in plan.get('retiredBindings',[])}:
  registry=next(r for r in regs if r['source_id']==source_id)
  incoming=query('SELECT TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s ORDER BY TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION',(registry['backing_table'],));groups=collections.defaultdict(list)
  for part in incoming:groups[(part['TABLE_NAME'],part['CONSTRAINT_NAME'])].append(part)
  target_keys=[b['record'] for b in plan.get('retiredBindings',[]) if b['sourceId']==source_id]
  for (child,constraint),parts in groups.items():
   join=' AND '.join('c.`'+p['COLUMN_NAME']+'`=p.`'+p['REFERENCED_COLUMN_NAME']+'`' for p in parts)
   hits=query('SELECT c.__legacy_key FROM `'+child+'` c JOIN `'+registry['backing_table']+'` p ON '+join+' WHERE p.__legacy_key IN ('+','.join(['%s']*len(target_keys))+')',target_keys)
   child_registry=next(r for r in regs if r['backing_table']==child);mapping=json.loads(child_registry['column_map']) if isinstance(child_registry['column_map'],str) else child_registry['column_map']
   for hit in hits:
    key=(child_registry['source_id'],hit['__legacy_key'])
    if key in deleted:continue
    edit=reference_edits.get(key)
    if not edit or not any(mapping.get('A'+str(slot).zfill(3))==parts[-1]['COLUMN_NAME'] for slot in edit['clearSlots']):raise ValueError('Unrepaired generated binding reference: '+constraint)
 return {'fields':sorted(final),'blocked':{k:sorted(v) for k,v in blocked.items()},'views':finalchanges,'physical':[p for p in physical if p['field'] in final],'source':source,'dictionaryRegistry':dictreg,'planSha256':hashlib.sha256(PLAN.read_bytes()).hexdigest(),'plan':plan,'registries':regs,'relatedSources':related_sources}

def apply():
 if REPORT.exists():print(json.dumps(json.loads(REPORT.read_text())['summary'],indent=2));return
 review=preflight();keys=review['fields']
 if (review['plan'].get('retireGeneratorMetadataSlots') or review['plan'].get('requireCompleteRetirement')) and review['blocked']:raise ValueError('Retirement preflight has unresolved dependencies; inspect blocked fields')
 if not keys:raise ValueError('No verified fields to remove')
 source=review['source'];sid=source['id'];reg=review['dictionaryRegistry'];backing=reg['backing_table']
 stamps=datetime.datetime.now(datetime.timezone.utc).strftime('%Y%m%dT%H%M%SZ');recovery=PROJECT/'work/na-field-recovery'/stamps;recovery.mkdir(parents=True,mode=0o700)
 placeholders=','.join(['%s']*len(keys))
 rows=query('SELECT * FROM legacy_records WHERE source_id=%s AND key_text IN ('+placeholders+')',[sid,*keys]);assert len(rows)==len(keys)
 digests=[r['key_hash'] for r in rows];hashes=','.join(['%s']*len(digests))
 backup={'dictionaryRecords':rows,'dictionaryBackingRows':query('SELECT * FROM `'+backing+'` WHERE __legacy_hash IN ('+hashes+')',digests),'numericIssues':query('SELECT * FROM c5_numeric_issues WHERE (source_id=%s AND key_hash IN ('+hashes+')) OR field_id IN ('+placeholders+')',[sid,*digests,*keys]),'interpretations':query('SELECT * FROM metadata_interpretations WHERE record_id IN ('+placeholders+')',keys),'source':source,'dictionaryRegistry':reg,'viewChanges':review['views'],'physicalChanges':review['physical'],'planSha256':review['planSha256']}
 backup['relatedRecords']=[];backup['relatedBackingRows']=[];backup['relatedNumericIssues']=[];backup['relatedSources']=review['relatedSources'];backup['relabelRecords']=[]
 reg_by_source={r['source_id']:r for r in review['registries']}
 for change in review['plan'].get('retiredBindings',[])+review['plan'].get('indexEdits',[])+review['plan'].get('referenceEdits',[]):
  original=query('SELECT * FROM legacy_records WHERE source_id=%s AND key_text=%s',(change['sourceId'],change['record']))
  if len(original)!=1:raise ValueError('Generated binding changed; rebuild plan')
  backup['relatedNumericIssues'].extend(query('SELECT * FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s',(change['sourceId'],original[0]['key_hash'])))
  backup['relatedRecords'].append(original[0]);registry=reg_by_source[change['sourceId']]
  backup['relatedBackingRows'].append({'table':registry['backing_table'],'rows':query('SELECT * FROM `'+registry['backing_table']+'` WHERE __legacy_hash=%s',(original[0]['key_hash'],))})
 for change in review['plan'].get('dictionaryRelabels',[]):
  original=query('SELECT * FROM legacy_records WHERE source_id=%s AND key_text=%s',(sid,change['field']))
  if len(original)!=1:raise ValueError('Relabel target changed; rebuild plan')
  backup['relabelRecords'].append(original[0])
 backup['physicalTableDefinitions']={};backup['physicalRows']={}
 for table in {p['table'] for p in review['physical']}:
  backup['physicalTableDefinitions'][table]=query('SHOW CREATE TABLE `'+table+'`')[0]['Create Table']
  names=[p['column'] for p in review['physical'] if p['table']==table]
  backup['physicalRows'][table]=query('SELECT __legacy_hash,'+','.join('`'+name+'`' for name in names)+' FROM `'+table+'`')
 path=recovery/'recovery.json.gz'
 with gzip.open(path,'wt') as f:json.dump(backup,f,default=pack)
 os.chmod(path,0o600)
 # Verify backup can be opened before the first database mutation.
 with gzip.open(path,'rt') as f:assert len(json.load(f)['dictionaryRecords'])==len(keys)
 (recovery/'plan.json').write_bytes(PLAN.read_bytes());os.chmod(recovery/'plan.json',0o600)
 changed=[];related_transitions=[]
 try:
  for change in review['views']:
   query('CREATE OR REPLACE VIEW `'+change['view']+'` AS '+change['after']);changed.append(change)
  manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text())
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    # Recheck against concurrent metadata edits immediately before deleting.
    q.execute('SELECT revision,row_count FROM sources WHERE id=%s FOR UPDATE',(sid,));fresh=q.fetchone()
    if fresh['revision']!=source['revision'] or fresh['row_count']!=source['row_count']:raise ValueError('Concurrent dictionary edit; rebuild audit')
    for other_sid,other in sorted(review['relatedSources'].items()):
     q.execute('SELECT revision,row_count FROM sources WHERE id=%s FOR UPDATE',(other_sid,));current=q.fetchone()
     if current['revision']!=other['revision'] or current['row_count']!=other['row_count']:raise ValueError('Concurrent binding edit; rebuild audit')
    from register_native import raw
    # Correct existing descriptions using actual screen labels; SQL names stay intact.
    originals={r['key_text']:r for r in backup['relabelRecords']}
    for change in review['plan'].get('dictionaryRelabels',[]):
     record=m.unpack(dict(originals[change['field']]));record['strings']=list(record['strings'])
     if record['strings'][1].strip()!='N/A':raise ValueError('Description changed during cleanup')
     title=change['label'];record['strings'][1]=title[:90];record['strings'][37]=title[:30];record['strings'][46]=title.upper()[:60];record['strings'][47]=title.upper()[:90]
     q.execute('UPDATE legacy_records SET strings=%s,raw_record=%s,description=%s WHERE source_id=%s AND key_hash=%s',(json.dumps(record['strings']),raw(record),title[:90],sid,record['key_hash']))
    originals={(r['source_id'],r['key_text']):r for r in backup['relatedRecords']};removed_by_source=collections.Counter()
    for change in review['plan'].get('indexEdits',[])+review['plan'].get('referenceEdits',[]):
     record=m.unpack(dict(originals[(change['sourceId'],change['record'])]));record['strings']=list(record['strings'])
     for slot in change['clearSlots']:record['strings'][slot]=''
     for slot,value in change.get('setSlots',{}).items():record['strings'][int(slot)]=value
     q.execute('UPDATE legacy_records SET strings=%s,raw_record=%s WHERE source_id=%s AND key_hash=%s',(json.dumps(record['strings']),raw(record),change['sourceId'],record['key_hash']))
     registry=reg_by_source[change['sourceId']];mapping=json.loads(registry['column_map']) if isinstance(registry['column_map'],str) else registry['column_map']
     cleared=[mapping['A'+str(slot).zfill(3)] for slot in change['clearSlots'] if 'A'+str(slot).zfill(3) in mapping]
     if cleared:q.execute('UPDATE `'+registry['backing_table']+'` SET '+','.join('`'+column+'`=NULL' for column in cleared)+' WHERE __legacy_hash=%s',(record['key_hash'],))
    for change in review['plan'].get('retiredBindings',[]):
     other_sid=change['sourceId'];record=originals[(other_sid,change['record'])];other_reg=reg_by_source[other_sid]
     q.execute('DELETE FROM `'+other_reg['backing_table']+'` WHERE __legacy_hash=%s',(record['key_hash'],))
     q.execute('DELETE FROM interpreted_record_arrays WHERE source_id=%s AND key_hash=%s',(other_sid,record['key_hash']))
     q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s',(other_sid,record['key_hash']))
     q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_hash=%s',(other_sid,record['key_hash']));assert q.rowcount==1;removed_by_source[other_sid]+=1
    for other_sid,other in review['relatedSources'].items():
     count=removed_by_source[other_sid]
     q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',(count,other_sid))
     q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=%s WHERE source_id=%s',(count,other['revision']+1,other_sid))
     related_transitions.append({'table':other['table_id'],'sourceId':other_sid,'operation':'retire_na_generator_bindings','before':{'revision':other['revision'],'sha':other['export_sha'],'rows':other['row_count']},'after':{'revision':other['revision']+1,'sha':other['export_sha'],'rows':other['row_count']-count},'removedRecords':count})
    q.execute('DELETE FROM `'+backing+'` WHERE __legacy_hash IN ('+hashes+')',digests);assert q.rowcount==len(keys)
    q.execute('DELETE FROM interpreted_record_arrays WHERE source_id=%s AND key_hash IN ('+hashes+')',[sid,*digests])
    q.execute('DELETE FROM metadata_interpretations WHERE record_id IN ('+placeholders+')',keys)
    q.execute('DELETE FROM c5_numeric_issues WHERE (source_id=%s AND key_hash IN ('+hashes+')) OR field_id IN ('+placeholders+')',[sid,*digests,*keys]);issues=q.rowcount
    q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_hash IN ('+hashes+')',[sid,*digests]);assert q.rowcount==len(keys)
    q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',(len(keys),sid))
    q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=%s WHERE source_id=%s',(len(keys),source['revision']+1,sid))
    q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
   except BaseException:db.rollback();raise
 except BaseException:
  for change in reversed(changed):query('CREATE OR REPLACE VIEW `'+change['view']+'` AS '+change['before'])
  raise
 transition={'table':'AZ1002','sourceId':sid,'operation':'remove_verified_unused_na_fields','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']-len(keys)},'removedRecords':len(keys)}
 manifest['tables'].extend(related_transitions+[transition]);manifest_path.write_text(json.dumps(manifest,indent=2))
 # Physical fields, if any, are unconstrained and fully backed up above; update
 # registry mapping as well so subsequent metadata writes cannot resurrect them.
 for p in review['physical']:
  query('ALTER TABLE `'+p['table']+'` DROP COLUMN `'+p['column']+'`')
  old=next(r for r in review['registries'] if r['source_id']==p['sourceId']);cm=json.loads(old['column_map']) if isinstance(old['column_map'],str) else old['column_map'];cm.pop(p['field'][6:],None);old['column_map']=cm
  query('UPDATE c5_migration_sources SET column_map=%s WHERE source_id=%s',(json.dumps(cm),p['sourceId']))
 result={'summary':{'removedDictionaryFields':len(keys),'removedSQLViewColumns':sum(len(c['removedColumns']) for c in review['views']),'changedSQLViews':len(review['views']),'droppedPhysicalColumns':len(review['physical']),'retainedNAFields':review['plan']['candidateCount']-len(keys),'businessRecordRowsChanged':0,'numericIssuesRemoved':issues},'removedFields':keys,'retainedByPreflight':review['blocked'],'recoveryFile':str(path),'sourceTransitions':[transition],'planSha256':review['planSha256'],'originalBDKFilesChanged':False,'rawImportPayloadSlotsRenumbered':False,'views':[{'view':v['view'],'removedColumns':v['removedColumns']} for v in review['views']]}
 result['summary'].update(relabeledRealFields=len(review['plan'].get('dictionaryRelabels',[])),retiredGeneratedBindings=len(review['plan'].get('retiredBindings',[])),updatedIndexDefinitions=len(review['plan'].get('indexEdits',[])))
 result['summary']['updatedGeneratorReferences']=len(review['plan'].get('referenceEdits',[]))
 result['summary']['retainedNAFields']-=len(review['plan'].get('dictionaryRelabels',[]))
 result['sourceTransitions']=related_transitions+[transition];result['relabels']=review['plan'].get('dictionaryRelabels',[])
 REPORT.write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(result['summary'],indent=2))

if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('--apply',action='store_true');parser.add_argument('--plan',type=Path);parser.add_argument('--report',type=Path);args=parser.parse_args()
 if args.plan:PLAN=args.plan
 if args.report:REPORT=args.report
 if args.apply:apply()
 else:
  r=preflight();summary={'removeFields':len(r['fields']),'blocked':r['blocked'],'changedViews':len(r['views']),'SQLViewColumns':sum(len(c['removedColumns']) for c in r['views']),'physicalColumns':r['physical']};(ROOT.parent/'na-field-cleanup-preflight.json').write_text(json.dumps(summary,indent=2)+'\n');print(json.dumps(summary,indent=2))
