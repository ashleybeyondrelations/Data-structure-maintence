import sys,json,gzip,re,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from cleanup_na_fields import split_select
plan=json.load(open('outputs/na-generator-retirement-plan.json'));result=json.load(open('outputs/na-generator-retirement.json'));removed=set(result['removedFields']);dictionary={d['key_text']:d for d in m.records('AZ1002')}
assert 'AZ1039A002' not in dictionary
assert not removed & dictionary.keys()
assert not [d for d in dictionary.values() if re.fullmatch(r'N[\s./_-]*A',d['strings'][1].strip(),re.I)]
assert not query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',('azJavaFrame','legacy_A002'))
for relabel in result['relabels']:assert dictionary[relabel['field']]['strings'][1].strip()==relabel['label'][:90]
with gzip.open(result['recoveryFile'],'rt') as f:backup=json.load(f)
assert len(backup['dictionaryRecords'])==len(removed)
assert len(backup['relabelRecords'])==len(result['relabels'])
for binding in plan['retiredBindings']:
 assert not query('SELECT 1 FROM legacy_records WHERE source_id=%s AND key_text=%s',(binding['sourceId'],binding['record']))
for edit in plan['indexEdits']+plan['referenceEdits']:
 row=m.records(edit['table'],keys=[edit['record']])[0]
 assert all(not row['strings'][slot].strip() for slot in edit['clearSlots'])
views=set();columns=0
for view in backup['viewChanges']:
 assert view['view'] not in views;views.add(view['view'])
 old,_=split_select(view['before']);current=query('SELECT VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(view['view'],))[0]['VIEW_DEFINITION'];actual,_=split_select(current)
 expected=[item for item in old if not (re.search(r'\bas\s+`([^`]+)`\s*$',item,re.I) and re.search(r'\bas\s+`([^`]+)`\s*$',item,re.I)[1] in view['removedColumns'])]
 assert actual==expected,view['view']
 owners={int(x) for x in re.findall(r'`source_id`\s*=\s*(\d+)',current)};assert len(owners)==1
 count=query('SELECT COUNT(*) n FROM `'+view['view']+'`')[0]['n'];raw=query('SELECT COUNT(*) n FROM legacy_records WHERE source_id=%s',(next(iter(owners)),))[0]['n'];assert count==raw,view['view']
 columns+=len(view['removedColumns'])
# Validate every current browser and form reference to this retirement set.
from erp.browser_columns import references
for row in m.records('AZ1318'):
 assert not any(ref['field'] and ref['table']+ref['field'] in removed for ref in references(row)),row['key_text']
for row in m.records('AZ1333'):
 assert ''.join(x.strip() for x in row['strings'][2:5]) not in removed,row['key_text']
current={s['id']:s for s in query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id')};expected={s['id']:s for s in plan['sourceSnapshot']};changed={t['sourceId'] for t in result['sourceTransitions']}
for source_id,source in expected.items():
 if source_id not in changed:assert current[source_id]==source,source_id
for transition in result['sourceTransitions']:
 after=transition['after'];actual=current[transition['sourceId']];assert actual['revision']==after['revision'] and actual['row_count']==after['rows'] and actual['export_sha']==after['sha']
summary={**result['summary'],'remainingNAFields':0,'AZ1039A002RemovedFromDictionaryAndView':True,'survivingSQLExpressionsUnchanged':True,'viewRowCountsPreserved':True,'businessSourceManifestsUnchanged':True,'activeBindingsHaveNoRetiredFieldReferences':True,'recoveryCopyVerified':True,'affectedSources':sorted(changed)}
Path('outputs/na-generator-retirement-verification.json').write_text(json.dumps(summary,indent=2)+'\n');print(json.dumps(summary,indent=2))
