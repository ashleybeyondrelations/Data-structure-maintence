import sys,json,re,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from erp.browser_columns import references
na={d['key_text']:d for d in m.records('AZ1002') if d['strings'][1].strip()=='N/A'};labels=collections.defaultdict(list);bindings=[];sources={t:m.source(t) for t in ['AZ1333','AZ1318','AZ1303','AZ1304','AZ1004','AZ1504']}
def good(s):return bool(s.strip()) and s.strip().upper() not in ['N/A','NA','NOTUSED','NOT USED','RESERVED BDK']
def label(key,value,origin):
 if key in na and good(value):labels[key].append((value.strip(),origin))
for t in ['AZ1333','AZ1318','AZ1303','AZ1304','AZ1004','AZ1504']:
 for r in m.records(t):
  s=[str(x).strip() for x in r['strings']];owner=r['key_text'][:6];targets=[]
  if t=='AZ1333':targets=[(''.join(s[2:5]),s[8] or s[1])]
  elif t=='AZ1318':targets=[(ref['table']+ref['field'],s[8] or s[1]) for ref in references(r) if ref['field']]
  elif t=='AZ1303':targets=[((s[8] or owner[:2])+(s[9] if s[9] not in ('','0000') else owner[2:])+s[2],s[3] or s[1])]
  elif t=='AZ1304':targets=[(owner+s[2],s[3] or s[1])]
  elif t=='AZ1504':targets=[((s[7] or owner[:2])+(s[8] if s[8] not in ('','0000') else owner[2:])+s[2],s[1] if good(s[1]) else 'Filter value '+s[2])]
  elif t=='AZ1004':
   # Index fields 1..8, with optional per-field module and table overrides.
   for index in range(8):
    code=s[2+index]
    if not re.fullmatch('[ANCX][0-9]{3}',code):continue
    i=index+2
    target=(s[i+11] or owner[:2])+(s[i+15] if s[i+15] not in ('','0000') else owner[2:])+code if i<6 else owner+code
    targets.append((target,'Index value '+code))
  matched=[key for key,title in targets if key in na]
  if matched:bindings.append({'table':t,'sourceId':sources[t]['id'],'record':r['key_text'],'fields':matched})
  for key,title in targets:label(key,title,t+':'+r['key_text'])
# Prior exhaustive occupancy scan: preserve every slot with stored nondefault data.
old=json.load(open('outputs/na-field-cleanup-plan.json'))
for key,item in old['retained'].items():
 if key in na and item['populatedRecords'] and not labels[key]:labels[key].append(('Legacy stored value '+key[6:],'stored data, meaning not inferred'))
# Retire BDK metadata placeholders even when generated management screens expose them.
for key in list(labels):
 if key.startswith('AZ'):del labels[key]
keep=set(labels);remove=sorted(na.keys()-keep)
relabels=[]
for key,options in sorted(labels.items()):
 counts=collections.Counter(value for value,origin in options);title=counts.most_common(1)[0][0]
 relabels.append({'field':key,'label':title,'evidence':options[:8]})
prune=[b for b in bindings if b['table']!='AZ1004' and any(key in remove for key in b['fields'])]
index_edits=[]
for r in m.records('AZ1004'):
 s=[str(x).strip() for x in r['strings']];owner=r['key_text'][:6];slots=[]
 for i in range(2,10):
  target=(s[i+11] or owner[:2])+(s[i+15] if s[i+15] not in ('','0000') else owner[2:])+s[i] if i<6 else owner+s[i]
  if target in remove:slots.extend([i,i+11,i+15] if i<6 else [i])
 if slots:index_edits.append({'table':'AZ1004','sourceId':sources['AZ1004']['id'],'record':r['key_text'],'clearSlots':sorted(set(slots))})
reference_edits=[]
regs=query('SELECT * FROM c5_migration_sources');reg_by_backing={r['backing_table']:r for r in regs};reg_by_source={r['source_id']:r for r in regs}
for source_id in {b['sourceId'] for b in prune}:
 deleted_keys=[b['record'] for b in prune if b['sourceId']==source_id];parent=reg_by_source[source_id]['backing_table'];groups=collections.defaultdict(list)
 for part in query('SELECT TABLE_NAME,CONSTRAINT_NAME,COLUMN_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s ORDER BY TABLE_NAME,CONSTRAINT_NAME,ORDINAL_POSITION',(parent,)):groups[(part['TABLE_NAME'],part['CONSTRAINT_NAME'])].append(part)
 for (child,constraint),parts in groups.items():
  join=' AND '.join('c.`'+x['COLUMN_NAME']+'`=p.`'+x['REFERENCED_COLUMN_NAME']+'`' for x in parts);placeholders=','.join(['%s']*len(deleted_keys))
  affected=query('SELECT c.__legacy_key FROM `'+child+'` c JOIN `'+parent+'` p ON '+join+' WHERE p.__legacy_key IN ('+placeholders+')',deleted_keys)
  if not affected:continue
  registry=reg_by_backing[child];mapping=json.loads(registry['column_map']) if isinstance(registry['column_map'],str) else registry['column_map'];reverse={v:k for k,v in mapping.items()};code=reverse[parts[-1]['COLUMN_NAME']];assert code.startswith('A')
  for row in affected:
   if any(b['sourceId']==registry['source_id'] and b['record']==row['__legacy_key'] for b in prune):continue
   reference_edits.append({'table':registry['table_id'],'sourceId':registry['source_id'],'record':row['__legacy_key'],'clearSlots':[int(code[1:])],'constraint':constraint})
# Merge multiple cleared references on one record so updates do not overwrite each other.
merged={}
for edit in reference_edits:
 key=(edit['sourceId'],edit['record'])
 if key in merged:merged[key]['clearSlots']=sorted(set(merged[key]['clearSlots']+edit['clearSlots']))
 else:merged[key]=edit
reference_edits=list(merged.values())
assert 'AZ1039A002' in remove
plan={'candidateCount':len(na),'remove':remove,'allowedNamedUnused':[k for k in remove if na[k]['strings'][3].strip()=='notUsed' and k[6]=='X'],'dictionaryRelabels':relabels,'retiredBindings':prune,'indexEdits':index_edits,'referenceEdits':reference_edits,'sourceSnapshot':query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id'),'dictionaryEpoch':m.epoch(),'retireGeneratorMetadataSlots':True,'authorization':'User authorized removing generator-referenced N/A placeholders, accepting future generators will use local variables. Meaningful live form/browser/index fields and populated slots are retained with corrected descriptions.','policy':'Retire generator-only padding despite historical references; preserve working inputs and stored data. Original raw arrays and files retain stable positions.'}
Path('outputs/na-generator-retirement-plan.json').write_text(json.dumps(plan,indent=2)+'\n')
print('remaining NA',len(na),'retire',len(remove),'relabel real fields',len(relabels),'retire bindings',collections.Counter(b['table'] for b in prune));print('example AZ1039A002 will be removed')
