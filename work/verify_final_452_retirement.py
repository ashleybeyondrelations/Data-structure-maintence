import sys,json,gzip,re,hashlib
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from erp.browser_columns import references
from cleanup_na_fields import split_select
from migrate_c5 import columns
plan=json.load(open('outputs/final-452-retirement-plan.json'));result=json.load(open('outputs/final-452-retirement.json'));removed=set(result['removedFields']);dictionary={d['key_text']:d for d in m.records('AZ1002')}
assert len(removed)==452 and not removed & dictionary.keys()
original={r['key_text'] for r in json.load(open('work/na-field-inventory.json'))['fields']};assert len(original)==18422 and not original & dictionary.keys()
assert hashlib.sha256(Path('outputs/prototype/migrate_c5.py').read_bytes()).hexdigest()==plan['fallbackSourceSha256']
assert columns([{'key_text':'ZZ9999A123','strings':['','','','']}])[0]=={'A123':'legacy_A123'}
with gzip.open(result['recoveryFile'],'rt') as f:backup=json.load(f)
assert len(backup['dictionaryRecords'])==452
for binding in plan['retiredBindings']:assert not query('SELECT 1 FROM legacy_records WHERE source_id=%s AND key_text=%s',(binding['sourceId'],binding['record']))
old={(r['source_id'],r['key_text']):r for r in backup['relatedRecords']}
for edit in plan['indexEdits']+plan['referenceEdits']:
 before=old[(edit['sourceId'],edit['record'])];s=json.loads(before['strings']) if isinstance(before['strings'],str) else before['strings'];s=list(s)
 for slot in edit['clearSlots']:s[slot]=''
 for slot,value in edit.get('setSlots',{}).items():s[int(slot)]=value
 actual=m.records(edit['table'],keys=[edit['record']])[0];assert actual['strings']==s,edit['record']
for source,target in plan['fieldReplacements'].items():
 assert source not in dictionary and dictionary[target]['strings'][3].strip()=='isHidden' and float(dictionary[target]['numbers'][14] or 0)!=0
views=set();removed_columns=0
for view in backup['viewChanges']:
 assert view['view'] not in views;views.add(view['view']);before,_=split_select(view['before'])
 current=query('SELECT VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(view['view'],))[0]['VIEW_DEFINITION'];actual,_=split_select(current)
 expected=[item for item in before if not (re.search(r'\bas\s+`([^`]+)`\s*$',item,re.I) and re.search(r'\bas\s+`([^`]+)`\s*$',item,re.I)[1] in view['removedColumns'])]
 assert actual==expected,view['view'];owners={int(x) for x in re.findall(r'`source_id`\s*=\s*(\d+)',current)};assert len(owners)==1
 assert query('SELECT COUNT(*) n FROM `'+view['view']+'`')[0]['n']==query('SELECT COUNT(*) n FROM legacy_records WHERE source_id=%s',(next(iter(owners)),))[0]['n']
 removed_columns+=len(view['removedColumns'])
for table in ['AZ1333','AZ1318','AZ1303','AZ1304','AZ1004','AZ1504']:
 for row in m.records(table):
  s=[x.strip() for x in row['strings']];owner=row['key_text'][:6];refs=[]
  if table=='AZ1333':refs=[''.join(s[2:5])]
  elif table=='AZ1318':refs=[ref['table']+ref['field'] for ref in references(row) if ref['field']]
  elif table=='AZ1303':refs=[(s[8] or owner[:2])+(s[9] if s[9] not in ('','0000') else owner[2:])+s[2]]
  elif table=='AZ1304':refs=[owner+s[2]]
  elif table=='AZ1504':refs=[(s[7] or owner[:2])+(s[8] if s[8] not in ('','0000') else owner[2:])+s[2]]
  elif table=='AZ1004':refs=[(s[i+11] or owner[:2])+(s[i+15] if s[i+15] not in ('','0000') else owner[2:])+s[i] if i<6 else owner+s[i] for i in range(2,10)]
  assert not set(refs)&removed,(table,row['key_text'])
current={s['id']:s for s in query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id')};before={s['id']:s for s in plan['sourceSnapshot']};changed={t['sourceId'] for t in result['sourceTransitions']}
for sid,old in before.items():
 if sid not in changed:assert old==current[sid],sid
for transition in result['sourceTransitions']:
 actual=current[transition['sourceId']];after=transition['after'];assert actual['revision']==after['revision'] and actual['row_count']==after['rows'] and actual['export_sha']==after['sha']
summary={**result['summary'],'all452DefinitionsRemoved':True,'allOriginal18422PlaceholderDefinitionsRemoved':True,'dictionaryFieldsNow':len(dictionary),'legacyNamingFallbackUnchangedAndFunctional':True,'survivingSQLExpressionsUnchanged':True,'viewRowCountsPreserved':True,'canonicalVisibilityFieldsPreserved':len(plan['fieldReplacements']),'activeBindingsHaveNoRetiredFieldReferences':True,'businessSourceManifestsUnchanged':True,'recoveryCopyVerified':True}
Path('outputs/final-452-retirement-verification.json').write_text(json.dumps(summary,indent=2)+'\n');print(json.dumps(summary,indent=2))
