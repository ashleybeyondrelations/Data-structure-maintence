import collections,gzip,json,re,sys
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from cleanup_na_fields import split_select
reports=[json.loads(p.read_text()) for p in [Path('outputs/na-field-cleanup.json'),Path('outputs/na-named-placeholder-cleanup.json')] if p.exists()]
removed={k for r in reports for k in r['removedFields']};dictionary=m.records('AZ1002');present={r['key_text'] for r in dictionary}
assert not removed & present
view_checks=0;column_checks=0;seen_views=set()
for report in reports:
 with gzip.open(report['recoveryFile'],'rt') as f:backup=json.load(f)
 assert {r['key_text'] for r in backup['dictionaryRecords']}==set(report['removedFields'])
 for view in backup['viewChanges']:
  if view['view'] in seen_views:continue
  seen_views.add(view['view'])
  old,_=split_select(view['before']);current=query('SELECT VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(view['view'],))[0]['VIEW_DEFINITION'];actual,_=split_select(current)
  expected=[part for part in old if not (re.search(r'\bas\s+`([^`]+)`\s*$',part,re.I) and re.search(r'\bas\s+`([^`]+)`\s*$',part,re.I)[1] in view['removedColumns'])]
  assert actual==expected,view['view']+' changed surviving projection expressions'
  owners={int(value) for value in re.findall(r'`source_id`\s*=\s*(\d+)',current)};assert len(owners)==1
  count=query('SELECT COUNT(*) n FROM `'+view['view']+'`')[0]['n'];raw_count=query('SELECT COUNT(*) n FROM legacy_records WHERE source_id=%s',(next(iter(owners)),))[0]['n'];assert count==raw_count,view['view']
  view_checks+=1;column_checks+=len(view['removedColumns'])
original=json.load(open('outputs/na-field-cleanup-plan.json'));before={s['id']:s for s in original['sourceSnapshot']};current={s['id']:s for s in query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id')};changed=[]
for sid,old in before.items():
 if old!=current[sid]:changed.append(sid)
assert changed==[m.source('AZ1002')['id']],changed
assert before[changed[0]]['row_count']-current[changed[0]]['row_count']==len(removed)
remaining=[r for r in dictionary if re.fullmatch(r'N[\s./_-]*A',r['strings'][1].strip(),re.I)]
retained={k:v for k,v in original['retained'].items() if k not in removed}
summary={'removedDictionaryFields':len(removed),'removedSQLViewColumns':column_checks,'changedSQLViews':view_checks,'droppedPhysicalColumns':sum(r['summary']['droppedPhysicalColumns'] for r in reports),'remainingNAFields':len(remaining),'dictionaryFieldsNow':len(dictionary),'businessSourceManifestsUnchanged':True,'survivingSQLExpressionsUnchanged':True,'changedViewRowCountsPreserved':True,'allRemovedDefinitionsAbsent':True,'recoveryCopiesVerified':True,'removedByKind':dict(collections.Counter(k[6] for k in removed)),'tablesWithRemovedFields':len({k[:6] for k in removed}),'auditCoverage':original['coverage'],'retentionReasonCounts':dict(collections.Counter(reason for r in retained.values() for reason in r['reasons']))}
Path('outputs/na-field-cleanup-verification.json').write_text(json.dumps(summary,indent=2)+'\n')
lines=['N/A field cleanup','=================','',f"Removed {len(removed):,} verified unused N/A dictionary definitions across {summary['tablesWithRemovedFields']} tables.",f"Removed {column_checks:,} SQL view columns from {view_checks} views. No physical backing columns needed removal.",f"Remaining N/A definitions: {len(remaining):,}. Kept fields with data, source/metadata references, explicit names requiring review, or unresolved dynamic usage.",'','Checks: all removed dictionary definitions absent; all surviving SQL projection expressions unchanged; changed-view row counts preserved; business source manifests unchanged; recovery copies verified.','The original BDK files and raw imported record layouts remain intact; slot indices were not shifted.','',f"Coverage: {original['coverage']['basicFiles']:,} BASIC listings, {original['coverage']['fullJavaFiles']:,} Java source files, {original['coverage']['rewriteFiles']} rewrite source/configuration files, and {original['coverage']['recordRows']:,} relevant imported rows.",'','Recovery copies (outside the database):']+[r['recoveryFile'] for r in reports]+['','Detailed removal lists: outputs/na-field-cleanup.json and outputs/na-named-placeholder-cleanup.json.','Retained-field evidence: outputs/na-field-cleanup-plan.json (minus the named placeholders removed in the second batch).']
Path('outputs/na-field-cleanup-summary.txt').write_text('\n'.join(lines)+'\n');print(json.dumps(summary,indent=2))
