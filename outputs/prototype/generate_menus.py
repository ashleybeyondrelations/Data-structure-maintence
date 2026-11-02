"""Normalize BDK pages and Java designer panels into one menu metadata table.
Re-run after importing source changes. Rows marked local_override are retained.
Runtime rendering reads app_menu_nodes only; it never parses Java or dispatches
legacy programs. Source code is used only by this importer.
"""
import hashlib,json,re,xml.etree.ElementTree as ET
from pathlib import Path
from erp import metadata as m,native,native_schema
from erp.db import ROOT,query,connect
from import_workflow_menus import CLASSES,extract,clean

def node(key,kind,title='',parent=None,**kw):
 value=dict(id=key,kind=kind,title=title,parent=parent,order=0,source='java',sourceKey=None,sourcePanel=None,sourceSha=None,requiredGroup='',permission=None,feature=None,menu=None,browser=None,frame=None,requested=None,reason=None,params={})
 value.update(kw);return value

def body_for(text,button):
 code=clean(text);match=re.search(r'private void '+re.escape(button)+r'ActionPerformed\([^)]*\)\s*\{',code)
 if not match:return ''
 start=match.end();depth=1;i=start
 for token in re.finditer(r'"(?:\\.|[^"\\])*"|[{}]',code[start:]):
  if token[0]=='{':depth+=1
  elif token[0]=='}':depth-=1
  if not depth:return code[start:start+token.start()].strip()
 return ''

def frame_link(body):
 """Recognize a destination, never execute constructors, key allocation or Java."""
 targets=set(re.findall(r'new\s+edit([A-Z0-9]{2}[0-9]{4}[A-Za-z0-9_-]+)\s*\(',body))
 for match in re.finditer(r'SCREEN_CODE\.showFrame\(\s*bean([A-Z0-9]{2}[0-9]{4})\.bdkModuleId\s*,\s*bean\1\.bdkTableId\s*,\s*"([A-Za-z0-9_-]+)"',body):targets.add(match[1]+match[2])
 if len(targets)!=1:return None
 target=next(iter(targets)).upper();unsafe=bool(re.search(r'\b(?:writeData|createNewOrder|prepQuoteFrom|requestCustomerBeforeNewEstimate)\s*\(',body))
 return target,unsafe

def panel_groups(name,path,entries):
 """Return all ancestor panels/tabs that contain declared menu actions."""
 if not path.exists():return [],{}
 root=ET.parse(path).getroot();members={r['id'].rsplit(':',1)[1] for r in entries};groups=[];owners={};sequence=0
 def visit(element,parent):
  nonlocal sequence
  if element.tag=='Container':
   descendants={c.get('name') for c in element.iter('Component')}
   if not descendants&members:return
   pname=element.get('name');key='JAVA:'+name+':panel:'+pname
   title=element.find('./Properties/Property[@name="border"]/Border/TitledBorder')
   caption=title.get('title','') if title is not None else ''
   tab=element.find('./Constraints/Constraint/JTabbedPaneConstraints/Property[@name="tabTitle"]')
   if tab is None:tab=element.find('./Constraints/Constraint/TabbedPaneConstraints/Property[@name="tabTitle"]')
   if tab is not None:caption=tab.get('value','')
   # NetBeans serializes tab captions as an attribute in older .form files.
   tabold=element.find('./Constraints/Constraint/JTabbedPaneConstraints')
   if tabold is not None:caption=tabold.get('tabTitle',tabold.get('tabName',caption))
   if not caption:
    labels=[c.find('./Properties/Property[@name="text"]') for c in element.findall('./SubComponents/Component[@class="javax.swing.JLabel"]')]
    texts=[c.get('value','') for c in labels if c is not None and c.get('value')]
    if texts:caption=' / '.join(dict.fromkeys(t.strip() for t in texts))
   sequence+=1;g=node(key,'group',caption,parent);g.update(order=sequence,sourceKey=name,sourcePanel=pname,sourceSha=hashlib.sha256(path.read_bytes()).hexdigest());groups.append(g);parent=key
  for component in element.findall('./SubComponents/*'):
   if component.get('name') in members:owners[component.get('name')]=parent
   if component.tag=='Container':visit(component,parent)
 visit(root,'JAVA:'+name)
 return groups,owners

def panel_pages(name,groups,owners,entries):
 """Persist panel destinations and explicit links; layout-only wrappers stay groups."""
 by_id={g['id']:g for g in groups};direct={key for key in owners.values() if key in by_id}
 promoted={g['id'] for g in groups if g['title'] or g['id'] in direct}
 # Workflow's colored panels have no captions in Java; author readable page titles.
 workflow_titles={'jPanel2':'Sales and customer service','jPanel3':'Order processing and shipping','jPanel1':'Accounting and operations','jPanel4':'Quick entry','jPanel6':'Application menus','jPanel7':'Customer service','jPanel5':'Setup and reference data'}
 def parent_page(key):
  seen=set()
  while key in by_id and key not in promoted and key not in seen:seen.add(key);key=by_id[key]['parent']
  return key
 result=[]
 for original in groups:
  g=dict(original)
  if g['id'] not in promoted:result.append(g);continue
  title=g['title'] or (workflow_titles.get(g['sourcePanel']) if name=='Workflow3' else None)
  if not title:
   raw=re.sub(r'^(?:mjp|jp|jtp|tp)','',g['sourcePanel'])
   title=re.sub(r'(?<=[a-z])(?=[A-Z])',' ',raw).strip()
   if re.fullmatch(r'jPanel\d+|panel\d+',title,re.I):
    labels=[r['title'].strip(' *') for r in entries if owners.get(r['id'].rsplit(':',1)[-1])==g['id']]
    title=' / '.join(labels[:2]) or 'Tasks'
  parent=parent_page(g['parent']);g.update(kind='page',title=title,parent=parent);result.append(g)
  link=node(g['id']+':open','menu',title,parent,menu=g['id'],order=g['order'],sourceKey=g['sourceKey'],sourcePanel=g['sourcePanel'],sourceSha=g['sourceSha']);result.append(link)
 return result,{button:parent_page(owner) for button,owner in owners.items()}

def build():
 nodes=[];frames={r['key_text'] for r in m.records('AZ1039')};browsers={r['key_text'] for r in m.records('AZ1018')};contents={r['key_text']:r for r in m.records('AZ1033')};pages=m.records('AZ1007');root=next((r['key_text'] for r in pages if r['key_text']==''.join(v.strip() for v in r['strings'][4:6])),None)
 for r in pages:
  s=r['strings'];n=node(r['key_text'],'page',s[1].strip(),''.join(v.strip() for v in s[4:6]));n.update(source='bdk',sourceKey='AZ1007:'+r['key_text'],requiredGroup=s[7].strip());n['parent']='APP:ROOT' if r['key_text']==root else n['parent'];nodes.append(n)
 for r in m.records('AZ1307'):
  s=r['strings'];title=s[1].strip()
  if not title:continue
  key=r['key_text'];program=s[4].strip();table=s[5].strip()+s[6].strip();layout=next((s[i].strip() for i in [11,10,9] if s[i].strip()),'MASTER');n=node(key,'unavailable',title,key[:4]);n.update(source='bdk',sourceKey='AZ1307:'+key,order=int(key[4:]) if key[4:].isdigit() else 0,requiredGroup=s[7].strip(),params={'legacyProgram':program,'index':s[13].strip(),'filter':s[14].strip(),'toolbar':s[8].strip()})
  if not program:n.update(kind='menu',menu=''.join(v.strip() for v in s[15:17]))
  elif program=='AZIN0000':n.update(kind='browser',browser=table+layout)
  else:
   # Menu utilities are programs, not launches just because they accept a screen.
   n.update(reason='This legacy action is not available yet.',requested=table+layout)
  nodes.append(n)
 for name,(title,permission,feature) in CLASSES.items():
  text=(ROOT.parents[1]/'work/java-menus'/(name+'.java')).read_text();entries=extract(text,name);page=node('JAVA:'+name,'page',title,'JAVA:categories' if name!='Workflow3' else 'APP:ROOT');page.update(permission=permission,feature=feature,sourceKey=name,sourceSha=hashlib.sha256(text.encode()).hexdigest());nodes.append(page)
  form_path=ROOT.parents[1]/'work/java-menus'/(name+'.form')
  if form_path.exists():
   component_names={c.get('name') for c in ET.parse(form_path).getroot().iter('Component')}
   entries=[r for r in entries if r['id'].rsplit(':',1)[1] in component_names]
  groups,owners=panel_groups(name,form_path,entries);groups,owners=panel_pages(name,groups,owners,entries);nodes+=groups
  for r in entries:
   button=r['id'].rsplit(':',1)[1];n=node(r['id'],r['kind'],r['title'],owners.get(button,'JAVA:'+name));n.update(order=r['order'],sourceKey=name+':'+button,sourcePanel=owners.get(button),sourceSha=r['sourceSha'],feature=r['feature'],permission=r['permission'],reason=r['reason'],params={'sourceLine':r['sourceLine']})
   if r['kind']=='menu':n['menu']=r['target']
   elif r['kind']=='browser':n['browser']=r['target']
   else:
    link=frame_link(body_for(text,button))
    if link:
     target,unsafe=link;n.update(kind='frame',frame=target,requested=target,reason='This action requires setup logic that is not available yet.' if unsafe else None);n['params'].update(mode='create',previewOnly=True)
   nodes.append(n)
 # Category browsing is metadata, not special cases in the renderer.
 nodes.append(node('JAVA:categories','page','Other Java menus','JAVA:Workflow3'))
 nodes.append(node('APP:ROOT','page','Applications','APP:ROOT',source='app'))
 nodes.append(node('APP:BDK','menu','BDK menus','APP:ROOT',menu=root,source='app',order=0))
 nodes.append(node('JAVA:entry','menu','Workflow','APP:ROOT',menu='JAVA:Workflow3',source='app',order=1))
 nodes.append(node('JAVA:other','menu','Other Java menus','JAVA:Workflow3',menu='JAVA:categories',order=-1,source='app'))
 for i,(name,(title,permission,feature)) in enumerate(CLASSES.items()):
  if name=='Workflow3':continue
  n=node('JAVA:category:'+name,'menu',title,'JAVA:categories');n.update(menu='JAVA:'+name,permission=permission,feature=feature,order=i,source='app');nodes.append(n)
 return nodes,'APP:ROOT',frames,browsers

def run():
 nodes,root,frames,browsers=build();ids={r['id'] for r in nodes};missing=[]
 for n in nodes:
  target=n['menu'] or n['browser'] or n['frame']
  n['requested']=n['requested'] or target
  if n['kind']=='menu' and n['menu'] not in ids:n.update(menu=None,reason='This menu page is missing.')
  if n['kind']=='browser' and n['browser'] not in browsers:n.update(browser=None,reason='This browser layout is missing.')
  if n['kind']=='frame' and n['frame'] not in frames:n.update(frame=None,reason='This container is missing.')
  if n['reason']:missing.append({'id':n['id'],'title':n['title'],'target':n['requested'],'reason':n['reason']})
 with connect() as db,db.cursor() as q:
  binding=next((r['key_text'] for r in m.records('AZ1001') if r['strings'][3].strip()=='app_menu_nodes'),None)
  if not binding or not native.definition(binding):raise ValueError('Register the menu table in AZ1001/AZ1002 before source regeneration.')
  schema=native_schema.plan(binding)
  if not schema['matches']:raise ValueError('Native menu schema requires a reviewed migration before source regeneration: '+str(schema['blocked'] or schema['steps']))
  db.begin()
  try:
   # Mark removed imported source records inactive, without deleting user edits.
   q.execute("UPDATE app_menu_nodes SET active=FALSE WHERE local_override=FALSE AND source_system IN ('bdk','java','app')")
   # First insert every identity so self-referencing parent/menu FKs are valid.
   for n in nodes:q.execute('INSERT IGNORE INTO app_menu_nodes(node_id,node_kind,title,source_system) VALUES(%s,%s,%s,%s)',(n['id'],n['kind'],n['title'],n['source']))
   for n in nodes:
    b=n['browser'];f=n['frame'];q.execute('''UPDATE app_menu_nodes SET parent_id=%s,node_kind=%s,title=%s,sort_order=%s,target_menu_id=%s,requested_target=%s,browser_module=%s,browser_table=%s,browser_id=%s,container_module=%s,container_table=%s,container_id=%s,required_group=%s,feature_id=%s,permission_flag=%s,disabled_reason=%s,parameters=%s,source_system=%s,source_key=%s,source_panel=%s,source_sha=%s,active=TRUE WHERE node_id=%s AND local_override=FALSE''',(n['parent'] if n['parent'] in ids else None,n['kind'],n['title'],n['order'],n['menu'],n['requested'],b[:2] if b else None,int(b[2:6]) if b else None,b[6:] if b else None,f[:2] if f else None,int(f[2:6]) if f else None,f[6:] if f else None,n['requiredGroup'],n['feature'],n['permission'],n['reason'],json.dumps(n['params']),n['source'],n['sourceKey'],n['sourcePanel'],n['sourceSha'],n['id']))
   db.commit()
  except BaseException:db.rollback();raise
 from collections import Counter
 report={'root':root,'nodeCounts':dict(Counter(n['kind'] for n in nodes)),'sourceCounts':dict(Counter(n['source'] for n in nodes)),'nodes':len(nodes),'unavailableLinks':missing,'policy':'BDK pages and Java panels normalize into app_menu_nodes. Native browser/container foreign keys enforce resolved targets. local_override rows survive source regeneration. No legacy code is executed.'};(ROOT.parent/'unified-menu-generation.json').write_text(json.dumps(report,indent=2));print(json.dumps({k:v for k,v in report.items() if k!='unavailableLinks'},indent=2))
if __name__=='__main__':run()
