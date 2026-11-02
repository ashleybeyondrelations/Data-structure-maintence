"""Register app adapter frames and actions in existing metadata catalogs. Safe to rerun."""
import json,re,sys
from pathlib import Path
from html.parser import HTMLParser
sys.path.insert(0,str(Path(__file__).resolve().parent))
from erp import metadata as m
from erp.db import connect
from register_native import Registrar
ROOT=Path(__file__).resolve().parent
web=ROOT/'web'
bindings_path=ROOT/'erp/app_surfaces.json'
previous=json.loads(bindings_path.read_text()) if bindings_path.exists() else {}
roots={'applicationHome':'Applications','runtimeBrowser':'Application records','screenStudio':'Screen workspace','screenDesigner':'Screen container designer','menuDesigner':'Menu page designer','recordActions':'Record actions','lookup':'Find a record','layoutDialog':'Shape the generated screen','schemaDialog':'SQL projection','frameLaunchWarning':'Action unavailable','interpretedReview':'Interpreted metadata','browserQueryDialog':'Filter & sort','appearanceDialog':'Column appearance','recordPreview':'Related record preview','sdNew':'New screen container','sdDefault':'Field default','sdContent':'New content frame','sdPanelNew':'New panel object','sdAlignDialog':'Align nearby controls','mdControl':'Add menu control','mdName':'Menu page','vtChoose':'Browser & lookup designer','sdMobileCopy':'Create mobile frame'}
# Stable adapter identities bind DOM surfaces to ordinary SQL catalog records.
out={k:{'frame':'AZ1790U'+str(i).zfill(5),'title':v,'buttons':{}} for i,(k,v) in enumerate(roots.items(),1)}
class Scan(HTMLParser):
 def __init__(self,owner=None):super().__init__();self.stack=[];self.owner=owner;self.button=None
 def handle_starttag(self,tag,attrs):
  a=dict(attrs);owner=a.get('id') if a.get('id') in roots else (self.stack[-1][1] if self.stack else self.owner)
  if tag not in ['input','br','hr','img','meta','link']:self.stack.append((tag,owner))
  if tag=='button' and a.get('id') and owner:self.button=[owner,a['id'],'']
 def handle_data(self,data):
  if self.button:self.button[2]+=data
 def handle_endtag(self,tag):
  if tag=='button' and self.button:
   owner,key,label=self.button;label=' '.join(label.split());self.button=None
   if label and '${' not in label:out[owner]['buttons'][key]=label
  for i in range(len(self.stack)-1,-1,-1):
   if self.stack[i][0]==tag:self.stack=self.stack[:i];break
Scan().feed((web/'index.html').read_text())
for filename,owner in [('screen_designer.js','screenDesigner'),('menu_designer.js','menuDesigner'),('screen_designer_tools.js','screenDesigner'),('table_designer.js','appearanceDialog'),('frame_variants.js','sdMobileCopy')]:
 for html in re.findall(r'innerHTML\s*=\s*`(.*?)`', (web/filename).read_text(),re.S):Scan(owner).feed(html)
out['screenDesigner']['buttons']['sdCreateMobile']='Create mobile version…'
with connect() as db,db.cursor() as q:
 db.begin();reg=Registrar(q,['AZ1039','AZ1033','AZ1339']);added=0
 for dom,spec in out.items():
  cid=spec['frame']
  for table in ['AZ1039','AZ1033']:
   if m.records(table,keys=[cid]):continue
   r=reg.record(table,cid);r['strings'][0]=cid;r['strings'][1]=spec['title']
   if table=='AZ1039':r['strings'][15]=cid[6:];r['numbers'][22:24]=['1000','760']
   reg.put(table,r);added+=1
  existing_buttons={r['key_text']:r for r in m.records('AZ1339',prefix=cid)}
  for i,(domid,label) in enumerate(spec['buttons'].items(),1):
   key=previous.get(dom,{}).get('buttons',{}).get(domid)
   # Retired/unbound SQL controls still own their IDs. Never borrow one just
   # because it disappeared from the current DOM binding file.
   if key in existing_buttons and existing_buttons[key]['strings'][1].strip()!=domid:key=None
   if not key:
    owned=[k for k,r in existing_buttons.items() if r['strings'][1].strip()==domid]
    if len(owned)==1:key=owned[0]
   used_keys=set(existing_buttons)|set(previous.get(dom,{}).get('buttons',{}).values())|{v for v in spec['buttons'].values() if isinstance(v,str) and v.startswith(cid)}
   if not key:
    j=i*1000
    while cid+str(j).zfill(6) in used_keys:j+=1000
    key=cid+str(j).zfill(6)
   spec['buttons'][domid]=key
   if m.records('AZ1339',keys=[key]):continue
   r=reg.record('AZ1339',key);s,n=r['strings'],r['numbers'];s[0]=key;s[1]=domid;s[2]=label[:30];s[11]='ACTION';n[0]=str((i-1)%6*140);n[1]=str((i-1)//6*40);n[2:4]=['132','32'];reg.put('AZ1339',r);added+=1
 transitions=reg.finish()
 if transitions:q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 db.commit()
bindings_path.write_text(json.dumps(out,indent=2)+'\n')
print(json.dumps({'surfaces':len(out),'newRecords':added,'buttons':sum(len(v['buttons']) for v in out.values())}))
