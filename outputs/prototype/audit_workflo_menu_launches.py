"""Audit all active Workflo actions against local Java; apply only literal launches.
No Java is executed. Unrelated captions, access rules and custom destinations survive.
"""
import argparse,copy,csv,hashlib,json,re
from collections import Counter
from pathlib import Path
from erp import metadata as m,production
from erp.db import query,connect
from generate_menus import body_for
from import_workflow_menus import clean
SOURCE=Path('/home/devuser/beyondrelations-workflo/src/main/java/rise')
AUTO_REASONS={'This Java action requires a business-logic adapter.','This browser layout is missing.','Choose an explicit production-browser item: multiple SYSTEM Menu override records match.'}
LITERAL=r'"(?:\\.|[^"\\])*"'
CALL=re.compile(r'(INTERPRET\.menuBrowser|SCREEN_CODE\.(?:launchBrowser|LAUNCHBROWSER))\s*\(([^;]*)\)\s*;')
def literal_launch(body):
 match=CALL.fullmatch(clean(body).strip())
 if not match:return None
 args=re.findall(LITERAL,match[2])
 if not args or not re.fullmatch(r'\s*'+LITERAL+r'(?:\s*,\s*'+LITERAL+r')*\s*',match[2]):return None
 args=[json.loads(a) for a in args]
 if match[1]=='INTERPRET.menuBrowser' and 1<=len(args)<=3:
  return {'kind':'browser','browser':args[0],'index':args[1] if len(args)>1 else '', 'conditions':args[2] if len(args)>2 else ''}
 if match[1]!='INTERPRET.menuBrowser' and len(args)==2:return {'kind':'production','reference':{'group':args[0],'item':args[1]}}
 return None

def fingerprint(row):return hashlib.sha256(json.dumps(row,sort_keys=True,default=str).encode()).hexdigest()
def audit(source=SOURCE,apply=False):
 revision=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision'];epoch=m.epoch();headers={r['key_text']:r for r in m.records('AZ1018')};indexes={r['key_text'] for r in m.records('AZ1004')};items={production.identity(r['key_text']):r for r in m.records('MF4317')}
 # Match the database used by the reviewed Java client, not retained unmatched
 # definitions from older imports that happen to share a browser destination.
 refs=query('SELECT productionBrowserId,proBrowserItemsId,moduleid,tableid,browserid,browserIndex,proBrowserItemsDesc FROM beycube_reference_20261102.apmfProBrowserItems')
 overrides=[r for r in refs if r['productionBrowserId'].upper()=='SYSTEM' and 'menu override' in (r['proBrowserItemsDesc'] or '').lower()]
 nodes=query("SELECT * FROM app_menu_nodes WHERE source_system='java' AND active=TRUE AND node_kind NOT IN ('page','group') ORDER BY node_id");sources={};report=[];updates=[]
 for node in nodes:
  _,name,button=node['node_id'].split(':',2);path=source/(name+'.java');entry={'node':node['node_id'],'title':node['title'],'sourceClass':name,'method':button+'ActionPerformed','status':'not-browser','changes':{}}
  if not path.exists():entry.update(status='missing-source');report.append(entry);continue
  if name not in sources:
   text=path.read_text();sources[name]={'text':text,'sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'path':str(path)}
  src=sources[name];body=body_for(src['text'],button);method=re.search(r'private void '+re.escape(button)+r'ActionPerformed\(',src['text']);entry.update(sourceLine=src['text'][:method.start()].count('\n')+1 if method else None,sourceSha=src['sha256'])
  if ':panel:' in node['node_id'] and node['node_id'].endswith(':open'):entry['status']='generated-menu-navigation';report.append(entry);continue
  if not body:entry['status']='empty-java-handler' if method else 'missing-handler';report.append(entry);continue
  launch=literal_launch(body);calls=[literal_launch(c[0]) for c in re.finditer(r'(?:INTERPRET\.menuBrowser|SCREEN_CODE\.(?:launchBrowser|LAUNCHBROWSER))\s*\([^;]*\)\s*;',body)]
  calls=[c for c in calls if c]
  params=json.loads(node['parameters']) if isinstance(node['parameters'],str) else copy.deepcopy(node['parameters'] or {})
  current=(node['browser_module'] or '')+str(node['browser_table'] or '').zfill(4)+(node['browser_id'] or '')
  if not launch:
   # Retain the explicitly chosen Tables destination; do not collapse feature branches.
   if len(calls)>1:
    entry['candidates']=calls
    if node['local_override'] and node['node_kind']=='browser' and current in [c.get('browser') for c in calls] and not re.search(r'\b(?:if|else|switch)\b',body):launch=next(c for c in calls if c.get('browser')==current);entry['sourceSelection']='existing explicit destination retained'
    else:entry['status']='conditional-or-multiple-launches';report.append(entry);continue
   else:
    if calls or CALL.search(body):entry['status']='launch-with-other-code-needs-adapter';entry['candidates']=calls
    report.append(entry);continue
  entry['javaLaunch']=launch
  browser=launch.get('browser');reference=launch.get('reference')
  if reference:
   item=items.get(production.reference_identity(reference))
   if not item:entry.update(status='missing-production-item',reference=reference);report.append(entry);continue
   browser=''.join(v.strip() for v in item['strings'][2:5])
  entry['browser']=browser;header=headers.get(browser)
  if not header:entry['status']='missing-browser-layout';report.append(entry);continue
  if node['local_override'] and (node['node_kind'] in ['menu','frame'] or node['node_kind']=='browser' and current!=browser):entry['status']='custom-destination-retained';report.append(entry);continue
  if launch.get('conditions'):entry.update(status='literal-conditions-need-adapter');report.append(entry);continue
  desired=copy.deepcopy(params);desired['sourceLine']=entry['sourceLine']
  index=(launch.get('index') or header['strings'][4].strip() or 'MASTER')
  if not reference:
   matches=[r for r in overrides if (r['moduleid'] or '')+(r['tableid'] or '')+(r['browserid'] or '')==browser and (r['browserIndex'] or '') in ((launch.get('index') or ''),'MASTER')]
   entry['productionCandidates']=[{'group':r['productionBrowserId'],'item':r['proBrowserItemsId']} for r in matches]
   if len(matches)>1:
    current_ref=params.get('productionReference')
    if current_ref and any(production.reference_identity(current_ref)==production.reference_identity(r) for r in entry['productionCandidates']):reference=current_ref
    else:entry['status']='ambiguous-production-override';report.append(entry);continue
   elif len(matches)==1:reference=entry['productionCandidates'][0]
  if reference:
   existing=params.get('productionReference')
   if existing and production.reference_identity(existing)!=production.reference_identity(reference):entry['status']='custom-production-reference-retained';report.append(entry);continue
   desired['productionReference']=reference;desired.pop('queryIndex',None);entry['reference']=reference
   item=items.get(production.reference_identity(reference))
   if not item:entry['status']='missing-production-item';report.append(entry);continue
   route={'browser':browser,'productionKey':item['key_text'].strip()}
  else:
   if params.get('productionReference'):entry['status']='custom-production-reference-retained';report.append(entry);continue
   if node['local_override'] and params.get('queryIndex') and params['queryIndex']!=index:entry.update(status='custom-index-retained',index=params['queryIndex'],javaIndex=index);report.append(entry);continue
   if browser[:6]+index not in indexes:entry.update(status='missing-browser-index',index=index);report.append(entry);continue
   desired['queryIndex']=index;entry['index']=index;route={'browser':browser,'queryIndex':index}
  problem=None
  try:production.query_plan(route)
  except ValueError as error:problem=str(error)
  entry['queryStatus']='needs-adapter' if problem else 'supported';entry['queryProblem']=problem
  values={'node_kind':'browser','browser_module':browser[:2],'browser_table':int(browser[2:6]),'browser_id':browser[6:],'requested_target':browser,'target_menu_id':None,'container_module':None,'container_table':None,'container_id':None,'parameters':json.dumps(desired),'source_sha':src['sha256'],'local_override':1}
  if node['disabled_reason'] in AUTO_REASONS:values['disabled_reason']=None
  changes={k:v for k,v in values.items() if (json.loads(v)!=json.loads(node[k]) if k=='parameters' else v!=node[k])}
  entry['changes']={k:(json.loads(v) if k=='parameters' else v) for k,v in changes.items()};entry['status']='mapped-production-item' if reference else 'mapped-browser-index'
  if changes:updates.append((node,changes))
  report.append(entry)
 if apply:
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE')
    if q.fetchone()['revision']!=revision or m.epoch()!=epoch:raise ValueError('Metadata changed during audit. Retry before applying.')
    for before,changes in updates:
     q.execute('SELECT * FROM app_menu_nodes WHERE node_id=%s FOR UPDATE',[before['node_id']])
     if fingerprint(q.fetchone())!=fingerprint(before):raise ValueError('A menu item changed during audit. Retry.')
     q.execute('UPDATE app_menu_nodes SET '+','.join('`'+k+'`=%s' for k in changes)+' WHERE node_id=%s',[*changes.values(),before['node_id']])
    db.commit()
   except BaseException:db.rollback();raise
 return {'applied':apply,'sourceRoot':str(source),'referenceDatabase':'beycube_reference_20261102','policy':'literal Java launch mappings only; explicit local destination choices and custom references preserved; no arbitrary Java execution or wholesale data import','summary':dict(Counter(r['status'] for r in report)),'querySummary':dict(Counter(r['queryStatus'] for r in report if 'queryStatus' in r)),'changedItems':len(updates),'sourceFiles':{n:{k:v for k,v in s.items() if k!='text'} for n,s in sources.items()},'items':report}
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--source',type=Path,default=SOURCE);p.add_argument('--apply',action='store_true');p.add_argument('--report',type=Path,default=Path('validation/workflo-menu-audit.json'));a=p.parse_args();result=audit(a.source,a.apply);a.report.write_text(json.dumps(result,indent=2)+'\n');print(json.dumps({k:v for k,v in result.items() if k not in ['items','sourceFiles']},indent=2))
