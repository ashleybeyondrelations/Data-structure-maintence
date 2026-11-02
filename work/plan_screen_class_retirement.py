import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from erp.screen_links import container_target
p=json.load(open('work/screen-class-consumer-audit.json'));classes={r['id']:r for r in p['screenClasses']};targets={k:container_target(v['module'],v['table'],v['container'],v['tab']) for k,v in classes.items()};operations={};links=[];skipped=[]
for ref in p['consumers']:
 if ref['field'][:6]=='AZ1036' and ref['record'].strip() in classes:continue
 if ref['field']=='AZ1039A006':continue # literal implementation symbol; not a registry lookup
 if ref['field']=='AZ1312A009':continue # native direct toolbar targets are authoritative
 sid=ref['sourceId'];key=ref['record'];operations.setdefault((sid,key),{'sourceId':sid,'record':key,'clearFields':[]})['clearFields'].append(ref['field']);links.append({**ref,'target':targets[ref['legacyClass']]})
rows=m.records('AZ1312');by_key={r['key_text'].strip():r for r in rows};source=m.source('AZ1312');toolbar=query('SELECT * FROM toolbar_frame_targets')
for ref in toolbar:
 row=by_key.get(ref['toolbar_key']);assert row is not None
 old=row['strings'][9].strip()
 if old and old!=str(ref['legacy_class'] or '').strip():raise ValueError('Toolbar legacy reference was edited: '+ref['toolbar_key'])
 if old:operations.setdefault((source['id'],row['key_text']),{'sourceId':source['id'],'record':row['key_text'],'clearFields':[]})['clearFields'].append('AZ1312A009')
result={'retiredClasses':p['screenClasses'],'classCount':len(classes),'consumerUpdates':list(operations.values()),'directLinks':links,'toolbarSnapshot':toolbar,'implementationSymbolsPreserved':p['summary']['AZ1039A006'],'definitionChange':{'field':'AZ1039A006','label':'Container Implementation Symbol','meaning':'Literal implementation selector used by SCREEN_CODE; no AZ1036 relationship or registry lookup.'},'policy':'Java containers AZ1039 / tabs AZ1439 -> BDK content frames AZ1033/AZ1333. Zero tab ID means default tab.'}
Path('work/screen-class-retirement-plan.json').write_text(json.dumps(result,indent=2));print(json.dumps({'classes':len(classes),'updatedConsumerRecords':len(operations),'directLinks':len(links),'toolbarTargets':len(toolbar),'implementationSymbolsPreserved':result['implementationSymbolsPreserved']},indent=2))
