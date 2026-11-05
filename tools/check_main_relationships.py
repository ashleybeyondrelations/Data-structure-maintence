"""Read-only runtime scoping and Add/Edit matrix for every MAIN child list."""
import json,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,frames,embedded
from install_main_workspace import CHILDREN
USER={'username':'MAIN_RELATION_CHECK','studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
report=[];fail=[]
for t,children in CHILDREN.items():
 frame=frames.definition(t+'MAIN');parent=m.records(t)[0]['key_text']
 for sm in frame['screens'].values():
  for obj in sm.get('embeddedBrowsers',[]):
   panel=next(p['id'] for p in frame['panels'] if p['screen']==obj['screen'])
   try:
    plan=embedded.prepare(frame,USER,{'key':parent,'object':obj['id'],'selectedPanel':panel})
    actions=plan['route']['frameActions'];edit=next(a for a in actions if a['id']==plan['route']['defaultAction'])
    assert not edit.get('reason'),edit
    create=next(a for a in actions if a.get('create') and not a.get('reason'));assert create['containerKey']==obj['table']+'MAIN',create
    assert len(plan['scope'])==len(embedded.keys(t)),plan['scope']
    report.append({'parentTable':t,'childTable':obj['table'],'sampleParent':parent,'scope':plan['scope'],'editor':edit['containerKey'],'createEditor':create['containerKey']})
   except Exception as error:fail.append({'parent':t,'child':obj['table'],'error':str(error)})
(ROOT/'validation/main-relationships.json').write_text(json.dumps({'checked':report,'failures':fail},indent=2,default=str)+'\n');print(json.dumps({'passed':len(report),'failures':fail},indent=2));sys.exit(bool(fail))
