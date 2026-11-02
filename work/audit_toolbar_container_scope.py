import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
frames={r['key_text']:r for r in m.records('AZ1039')};screens={r['key_text']:r for r in m.records('AZ1033')};tables={r['key_text'] for r in m.records('AZ1001')};refs=query('SELECT * FROM toolbar_frame_targets');groups=collections.defaultdict(list)
for r in refs:groups[r['frame_id']].append(r['toolbar_key'])
classes=collections.Counter();items=[]
for key,tools in sorted(groups.items()):
 status='existing_container' if key in frames else 'needs_wrapper' if key in screens and key[:6] in tables else 'missing_table_metadata' if key in screens else 'unbuilt_target'
 classes[status]+=1;items.append({'key':key,'status':status,'toolbarCount':len(tools),'toolbars':tools,'title':screens[key]['strings'][1].strip() if key in screens else frames[key]['strings'][1].strip() if key in frames else ''})
reg=query('SELECT * FROM c5_migration_sources WHERE table_id=%s AND active=TRUE',('AZ1039',))[0]
print(json.dumps({'targetCount':len(refs),'distinctTargets':len(groups),'statusCounts':classes,'containerSource':reg},default=str,indent=2));Path('work/toolbar-container-scope.json').write_text(json.dumps({'targets':items,'counts':classes,'targetCount':len(refs),'containerSource':reg},default=str,indent=2))
print('Wrapper examples',[(r['key'],r['title']) for r in items if r['status']=='needs_wrapper'][:12])
