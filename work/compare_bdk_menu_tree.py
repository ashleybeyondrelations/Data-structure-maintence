import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,navigation as nav
from erp.auth import legacy_profile
headers=m.records('AZ1007');lines=m.records('AZ1307');graph=nav.public({**legacy_profile('PET010'),'studio':True})
all_nodes=m.query("SELECT * FROM app_menu_links WHERE active=TRUE AND source_system='bdk'")
by_id={r['node_id']:r for r in all_nodes};grouped=collections.defaultdict(list)
for r in lines:grouped[r['key_text'][:4]].append(r)
pages=[];problems=[];missing_destinations=[]
for header in headers:
 key=header['key_text'];raw=grouped[key];visible=[r for r in raw[:20] if r['strings'][1].strip()];imported=[r for r in all_nodes if r['parent_id']==key and r['node_kind']!='page']
 expected={r['key_text'] for r in visible};actual={r['node_id'] for r in imported};diff={'missing':sorted(expected-actual),'extra':sorted(actual-expected),'mismatches':[]}
 for r in visible:
  s=r['strings'];n=by_id.get(r['key_text'])
  if not n:continue
  if n['title']!=s[1].strip():diff['mismatches'].append({'id':r['key_text'],'field':'title'})
  if not s[4].strip():
   target=s[15].strip()+s[16].strip()
   if target not in {h['key_text'] for h in headers}:missing_destinations.append({'from':key,'entry':r['key_text'],'title':s[1].strip(),'target':target})
   elif n['target_menu_id']!=target:diff['mismatches'].append({'id':r['key_text'],'field':'destination','expected':target,'actual':n['target_menu_id']})
 row={'id':key,'title':header['strings'][1].strip(),'sourceVisibleEntries':len(visible),'appEntries':len(imported),'reachableForTestUser':key in graph['pages'],'branches':[{'entry':r['key_text'],'label':r['strings'][1].strip(),'target':r['strings'][15].strip()+r['strings'][16].strip()} for r in visible if not r['strings'][4].strip()],**diff};pages.append(row)
 if diff['missing'] or diff['extra'] or diff['mismatches']:problems.append(row)
report={'sourcePages':len(headers),'importedPages':sum(r['node_kind']=='page' for r in all_nodes),'reachablePagesForTestUser':sum(p['reachableForTestUser'] for p in pages),'sourceMenuRecords':len(lines),'pagesWithDifferences':len(problems),'missingDestinations':missing_destinations,'pages':pages}
Path('outputs/bdk-menu-tree-comparison.json').write_text(json.dumps(report,indent=2));print(json.dumps({k:v for k,v in report.items() if k!='pages'},indent=2))
for p in problems:print('DIFFERENCE',json.dumps(p))
