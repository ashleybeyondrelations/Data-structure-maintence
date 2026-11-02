import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,navigation as nav
from erp.auth import legacy_profile
from erp.db import query
headers=m.records('AZ1007');entries=m.records('AZ1307');nodes=query("SELECT node_id,parent_id,node_kind,title,target_menu_id,browser_key,container_key,source_system,source_key,local_override,active FROM app_menu_links WHERE source_system='bdk' OR node_id IN ('APP:BDK','APP:ROOT') ORDER BY parent_id,node_id")
by={n['node_id']:n for n in nodes};source_pages={r['key_text']:r for r in headers};diff=[];page_rows=[]
for header in headers:
 owner=header['key_text'];own=[r for r in entries if r['key_text'][:4]==owner and r['strings'][1].strip()];expected={r['key_text'] for r in own};actual={n['node_id'] for n in nodes if n['active'] and n['parent_id']==owner and n['node_kind']!='page'}
 if expected!=actual:diff.append({'page':owner,'missing':sorted(expected-actual),'extra':sorted(actual-expected)})
 for r in own:
  s=r['strings'];n=by.get(r['key_text'])
  if not n:continue
  if n['parent_id']!=owner:diff.append({'entry':r['key_text'],'expectedParent':owner,'actualParent':n['parent_id']})
  if not s[4].strip():
   target=s[15].strip()+s[16].strip()
   if target in source_pages and (n['node_kind']!='menu' or n['target_menu_id']!=target):diff.append({'entry':r['key_text'],'expectedTarget':target,'actualTarget':n['target_menu_id'],'actualKind':n['node_kind']})
 page_rows.append({'id':owner,'title':header['strings'][1].strip(),'parent':''.join(v.strip() for v in header['strings'][4:6]),'entries':len(own),'menuLinks':[{'id':r['key_text'],'title':r['strings'][1].strip(),'target':r['strings'][15].strip()+r['strings'][16].strip()} for r in own if not r['strings'][4].strip()]})
report={'sourcePages':len(headers),'importedPages':sum(n['source_system']=='bdk' and n['node_kind']=='page' and n['active'] for n in nodes),'sourceNamedEntries':sum(p['entries'] for p in page_rows),'ownershipOrLinkDifferences':diff,'entryPoint':by.get('APP:BDK'),'pages':page_rows}
Path('outputs/bdk-page-navigation-audit.json').write_text(json.dumps(report,indent=2,default=str))
print(json.dumps({k:v for k,v in report.items() if k!='pages'},indent=2,default=str),flush=True)
for p in page_rows:
 if p['id'] in ['!!05','AZ05','AZ10','AZ40','AZ41','AZ45','AZ46']:print(json.dumps(p),flush=True)
user={**legacy_profile('PET010'),'studio':True};g=nav.public(user);runtime=[]
for pid in ['!!05','AZ05','AZ10','AZ40']:
 p=g['pages'].get(pid);runtime.append({'id':pid,'title':p['title'] if p else None,'items':[{'id':i['id'],'title':i['title'],'kind':i['kind'],'target':i.get('page') or i.get('browser')} for i in p['items']] if p else []})
report['runtimePages']=runtime;Path('outputs/bdk-page-navigation-audit.json').write_text(json.dumps(report,indent=2,default=str));print('RUNTIME',json.dumps(runtime),flush=True)
