"""Record preexisting metadata checkpoints; no SQL or business-data mutations."""
import json,os
from pathlib import Path
plan=json.load(open('outputs/na-field-cleanup-plan.json'));report_path=Path('outputs/na-field-cleanup.json');report=json.loads(report_path.read_text());backup_dir=Path(report['recoveryFile']).parent
manifest_path=Path('outputs/unused-business-data-clearing.json');manifest=json.loads(manifest_path.read_text());snapshot=json.load(open('work/c5-source-snapshot.json'))
backup_path=backup_dir/'clearing-ledger-before-checkpoints.json'
if not backup_path.exists():backup_path.write_bytes(manifest_path.read_bytes());os.chmod(backup_path,0o600)
first=next(i for i,c in enumerate(manifest['tables']) if c.get('operation','').startswith('remove_verified_unused_'))
for transition in manifest['tables'][:first]:
 sid=str(transition['sourceId']);assert snapshot[sid]==transition['before'];snapshot[sid]=transition['after']
# Only the recorded state before this task is used, never the state after deletion.
checkpoints=[]
for source in plan['sourceSnapshot']:
 sid=str(source['id']);after={'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']};before=snapshot[sid]
 if before==after:continue
 assert before['sha']==after['sha'] and after['revision']>=before['revision']
 checkpoints.append({'sourceId':source['id'],'operation':'preexisting_metadata_revision_checkpoint','before':before,'after':after,'metadataOnly':True,'databaseMutationThisStep':False,'reason':'Metadata editor/installer changes already present when this N/A audit began; the older source-clearing ledger had not recorded these revisions. This checkpoint does not claim to re-audit those historical edits.','evidence':'outputs/na-field-cleanup-plan.json:sourceSnapshot'})
# All differences are previously edited BDK metadata sources, not business sources.
import sys
sys.path.insert(0,'outputs/prototype')
from erp.db import query
sources={s['id']:s for s in query('SELECT id,table_id,path FROM sources')}
for checkpoint in checkpoints:
 checkpoint['table']=sources[checkpoint['sourceId']]['table_id'];assert checkpoint['table'].startswith('AZ')
manifest['tables'][first:first]=checkpoints;manifest_path.write_text(json.dumps(manifest,indent=2))
Path('outputs/na-cleanup-ledger-reconciliation.json').write_text(json.dumps({'databaseMutations':0,'preexistingMetadataCheckpoints':checkpoints,'backup':str(backup_path)},indent=2)+'\n')
original=backup_dir/'cleanup-report-before-view-count-deduplication.json'
if not original.exists():original.write_bytes(report_path.read_bytes());os.chmod(original,0o600)
unique={}
for view in report['views']:
 if view['view'] in unique:assert unique[view['view']]==view
 else:unique[view['view']]=view
report['registryCountCorrection']={'reason':'One archived registry entry shares the active aaNotificationOptions view; count its removed SQL columns once.','registryEntries':len(report['views']),'distinctViews':len(unique),'initialRegistryColumnCount':report['summary']['removedSQLViewColumns']}
report['views']=list(unique.values());report['summary']['changedSQLViews']=len(unique);report['summary']['removedSQLViewColumns']=sum(len(v['removedColumns']) for v in unique.values());report['preexistingLedgerCheckpointReport']='outputs/na-cleanup-ledger-reconciliation.json';report_path.write_text(json.dumps(report,indent=2)+'\n')
print('Recorded',len(checkpoints),'preexisting metadata checkpoints; no SQL data changed.')
print(json.dumps(report['summary'],indent=2))
