"""Plan explicitly authorized retirement of the remaining 452 legacy slots."""
import sys,json,re,collections,hashlib
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from erp.browser_columns import references
previous=json.load(open('outputs/na-generator-retirement.json'));selected={r['field']:r for r in previous['relabels']};dictionary={r['key_text']:r for r in m.records('AZ1002')}
assert len(selected)==452
for key,old in selected.items():
 d=dictionary[key];assert d['strings'][1].strip()==old['label'][:90] and not d['strings'][3].strip() and float(d['numbers'][14] or 0)==0
# Known canonical visibility fields: same-table, exact declared SQL name, Java enabled.
replacements={}
for key,old in selected.items():
 if old['label'].replace(' ','').casefold()!='ishidden':continue
 targets=[d for d in dictionary.values() if d['key_text'][:6]==key[:6] and d['strings'][3].strip().casefold()=='ishidden' and float(d['numbers'][14] or 0)!=0 and d['key_text'] not in selected]
 assert len(targets)==1;replacements[key]=targets[0]['key_text']
assert replacements['HR7020N076']=='HR7020N092'
tables=['AZ1333','AZ1318','AZ1303','AZ1304','AZ1504'];sources={t:m.source(t) for t in tables+['AZ1004']};prune=[];edits=[];index_edits=[]
for table in tables:
 for record in m.records(table):
  s=[str(x).strip() for x in record['strings']];owner=record['key_text'][:6];refs=[]
  if table=='AZ1333':refs=[(''.join(s[2:5]),4)]
  elif table=='AZ1318':refs=[(ref['table']+ref['field'],4 if ref['role']=='display column' else 5) for ref in references(record) if ref['field']]
  elif table=='AZ1303':refs=[((s[8] or owner[:2])+(s[9] if s[9] not in ('','0000') else owner[2:])+s[2],2)]
  elif table=='AZ1304':refs=[(owner+s[2],2)]
  elif table=='AZ1504':refs=[((s[7] or owner[:2])+(s[8] if s[8] not in ('','0000') else owner[2:])+s[2],2)]
  affected=[(key,slot) for key,slot in refs if key in selected]
  if not affected:continue
  base={'table':table,'sourceId':sources[table]['id'],'record':record['key_text']}
  if any(key not in replacements for key,slot in affected):prune.append({**base,'fields':sorted({key for key,slot in affected})})
  else:edits.append({**base,'clearSlots':[],'setSlots':{str(slot):replacements[key][6:] for key,slot in affected},'reason':'Use the existing named isHidden field instead of its obsolete slot'})
for record in m.records('AZ1004'):
 s=[str(x).strip() for x in record['strings']];owner=record['key_text'][:6];clear=[];sets={}
 for i in range(2,10):
  key=(s[i+11] or owner[:2])+(s[i+15] if s[i+15] not in ('','0000') else owner[2:])+s[i] if i<6 else owner+s[i]
  if key in replacements:sets[str(i)]=replacements[key][6:]
  elif key in selected:clear.extend([i,i+11,i+15] if i<6 else [i])
 if clear or sets:index_edits.append({'table':'AZ1004','sourceId':sources['AZ1004']['id'],'record':record['key_text'],'clearSlots':sorted(set(clear)),'setSlots':sets})
regs=query('SELECT * FROM c5_migration_sources');reg_by_backing={r['backing_table']:r for r in regs};reg_by_source={r['source_id']:r for r in regs};focus_edits=[]
for source_id in {b['sourceId'] for b in prune}:
 keys=[b['record'] for b in prune if b['sourceId']==source_id];parent=reg_by_source[source_id]['backing_table'];groups=collections.defaultdict(list)
 for part in query('SELECT TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s ORDER BY TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION',(parent,)):groups[(part['TABLE_NAME'],part['CONSTRAINT_NAME'])].append(part)
 for (child,constraint),parts in groups.items():
  join=' AND '.join('c.`'+p['COLUMN_NAME']+'`=p.`'+p['REFERENCED_COLUMN_NAME']+'`' for p in parts)
  hits=query('SELECT c.__legacy_key FROM `'+child+'` c JOIN `'+parent+'` p ON '+join+' WHERE p.__legacy_key IN ('+','.join(['%s']*len(keys))+')',keys)
  registry=reg_by_backing[child];mapping=json.loads(registry['column_map']) if isinstance(registry['column_map'],str) else registry['column_map'];reverse={v:k for k,v in mapping.items()}
  for hit in hits:
   if any(b['sourceId']==registry['source_id'] and b['record']==hit['__legacy_key'] for b in prune):continue
   code=reverse[parts[-1]['COLUMN_NAME']];assert code.startswith('A');focus_edits.append({'table':registry['table_id'],'sourceId':registry['source_id'],'record':hit['__legacy_key'],'clearSlots':[int(code[1:])],'setSlots':{},'reason':'Clear obsolete generated control focus/range reference','constraint':constraint})
merged={}
for edit in edits+focus_edits:
 key=(edit['sourceId'],edit['record'])
 if key not in merged:merged[key]=edit
 else:
  merged[key]['clearSlots']=sorted(set(merged[key]['clearSlots']+edit['clearSlots']));merged[key].setdefault('setSlots',{}).update(edit.get('setSlots',{}))
for edit in merged.values():
 for slot in edit['clearSlots']:edit.get('setSlots',{}).pop(str(slot),None)
plan={'candidateCount':452,'remove':sorted(selected),'approvedRelabeledFields':{k:dictionary[k]['strings'][1].strip() for k in selected},'allowStoredImportValuesForRetirement':True,'requireCompleteRetirement':True,'retiredBindings':prune,'referenceEdits':list(merged.values()),'indexEdits':index_edits,'fieldReplacements':replacements,'sourceSnapshot':query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id'),'dictionaryEpoch':m.epoch(),'fallbackSourceSha256':hashlib.sha256(Path('outputs/prototype/migrate_c5.py').read_bytes()).hexdigest(),'authorization':'User explicitly requested pulling all remaining 452 fields and their generated bindings while retaining the legacy naming fallback. Original stored/import values remain intact for recovery.','policy':'No new database fields; obsolete visibility references are redirected only to same-table fields with exact declared SQL name isHidden and Is Java enabled.'}
Path('outputs/final-452-retirement-plan.json').write_text(json.dumps(plan,indent=2)+'\n')
print(json.dumps({'fields':452,'deleteBindings':dict(collections.Counter(x['table'] for x in prune)),'referenceEdits':len(merged),'indexEdits':len(index_edits),'canonicalVisibilityMappings':replacements},indent=2))
