"""Read-only live metadata validation for the additive MAIN workspace."""
import json,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from install_main_workspace import TITLES,CHILDREN
from erp import metadata as m,frames,embedded,navigation,lookup_edit,frame_commands,backend_calls
USER={'username':'MAIN_VALIDATION','studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
report={};failures=[];exposed=set()
graph=navigation.graph(USER)
for t in TITLES:
 cid=t+'MAIN'
 try:
  frame=frames.definition(cid);assert not frame['warnings'],frame['warnings'];assert not frames.launch_problem(frame),frames.launch_problem(frame)
  controls=[f for s in frame['screens'].values() for f in s['fields'] if not f['ignored']]
  codes=[f['key'] for f in controls];exposed.update(codes);assert len(codes)==len(set(codes)),('duplicate control',t)
  assert all(f['resolved'] for f in controls),'unresolved dictionary binding'
  unsupported=[(f['key'],f['control'],f.get('ui')) for f in controls if f.get('ui',{}).get('kind')=='unsupported'];assert not unsupported,unsupported
  commands=frame_commands.definition(cid,USER,frame.get('native'),security_group=frame['securityGroup']);assert any(c['operation']=='save' and not c['reason'] for c in commands),commands
  assert lookup_edit.target(USER,t,browser=cid)['containerKey']==cid
  route=graph['routes']['APP:MAIN:'+t];assert not route.get('reason'),route
  assert route['frameAction']['containerKey']==cid,route
  assert any(a.get('recordOperation')=='new' and a.get('containerKey')==cid and not a.get('reason') for a in route['frameActions']),route
  lists=[b for s in frame['screens'].values() for b in s.get('embeddedBrowsers',[])]
  for obj in lists:
   assert obj['editScreen']==obj['table']+'MAIN',obj
   embedded.find(frame,obj['id'],USER)
  report[t]={'frame':cid,'controls':len(controls),'tabs':[p['label'] for p in frame['panels']],'childLookups':[o['table'] for o in lists],'columns':len(m.records('AZ1318',prefix=cid.ljust(12))),'lookupEditor':cid}
 except Exception as error:failures.append({'table':t,'error':str(error)})
consumer=json.loads((ROOT/'validation/browserall-consumer-audit.json').read_text())
traced={t+c for t,fields in consumer['tables'].items() for c in fields if c!='A000'}
missing=sorted(traced-exposed)
if_missing={'missing':missing,'tracedFields':len(traced),'present':len(traced&exposed),'source':'rise/browserAll.java'}
(ROOT/'validation/browserall-main-coverage.json').write_text(json.dumps(if_missing,indent=2)+'\n')
if missing:failures.append({'browserAllMissing':missing})
result={'tables':report,'failures':failures,'policy':'Read-only definition compilation, launch authorization and relationship checks; no record saves.'}
(ROOT/'validation/main-workspace-check.json').write_text(json.dumps(result,indent=2,default=str)+'\n')
print(json.dumps({'passed':len(report),'failures':failures},indent=2));sys.exit(bool(failures))
