"""Desktop/mobile frame selection and isolated metadata layout generation."""
import copy,re,math
from . import metadata as m,native
from .controls import text
from .layout import number
from .auth import allowed

ALTERNATE=38;MOBILE=38

def alternate(row):
 value=text(row,ALTERNATE)
 return row['key_text'][:6]+value if value and len(value)<=6 else value

def is_mobile(row):return bool(number(row,MOBILE))

def mobile_target(source,rows):
 if is_mobile(source):return source
 by={r['key_text']:r for r in rows};target=by.get(alternate(source))
 if target:return target if is_mobile(target) and target['key_text'][:6]==source['key_text'][:6] else None
 if alternate(source):return None
 candidates=[r for r in rows if is_mobile(r) and alternate(r)==source['key_text'] and r['key_text'][:6]==source['key_text'][:6]]
 return candidates[0] if len(candidates)==1 else None

def select(screen,mode='desktop',user=None):
 if mode not in ['desktop','mobile']:raise ValueError('Frame mode must be desktop or mobile.')
 rows=m.records('AZ1039');by={r['key_text']:r for r in rows};source=by.get(screen)
 if not source:raise KeyError('The screen container does not exist.')
 target=mobile_target(source,rows) if mode=='mobile' else source
 if mode=='desktop' and is_mobile(source):
  candidate=by.get(alternate(source))
  if candidate and not is_mobile(candidate) and candidate['key_text'][:6]==screen[:6]:target=candidate
 if not target or number(target,92) or (user and not allowed(user['group'],text(target,39))):return screen
 return target['key_text']

def can_generate(screen,user):
 if not user.get('studio'):return False
 rows=m.records('AZ1039');source=next((r for r in rows if r['key_text']==screen),None)
 return bool(source and not is_mobile(source) and not alternate(source) and mobile_target(source,rows) is None)

def validate(cid,alternate_id,mobile):
 if type(mobile) is not bool:raise ValueError('Mobile frame must be a boolean.')
 if not isinstance(alternate_id,str):raise ValueError('Choose an alternate frame ID.')
 if not alternate_id:return ''
 target=cid[:6]+alternate_id if len(alternate_id)<=6 else alternate_id
 if target==cid or target[:6]!=cid[:6] or not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',target):raise ValueError('The alternate must be a different frame for the same table.')
 rows=m.records('AZ1039',keys=[target])
 if not rows:raise ValueError('The alternate frame does not exist.')
 if is_mobile(rows[0])==mobile:raise ValueError('Link a desktop frame to a mobile frame, or a mobile frame to a desktop frame.')
 return target[6:]

def reflow(content,objects,width=352):
 """Pure best-guess vertical layout, retaining nested groups and field order."""
 from .panel_layout import parents,contains
 model=copy.deepcopy(content);panels=model['panels'];hierarchy=parents(panels);by={p['id']:p for p in panels};items={None:[]}
 for p in panels:items.setdefault(hierarchy.get(p['id']),[]).append(('panel',p));items.setdefault(p['id'],[])
 def owner(x,y,refs=None):
  refs=refs or {}
  for kind in ['horizontal','vertical']:
   found=next((p for p in panels if p.get('kind')==kind and refs.get(kind) not in [None,'','000000'] and (p['id']==refs[kind] or p['id'][12:]==refs[kind])),None)
   if found:return found['id']
  candidates=[p for p in panels if contains(p,{'x':x,'y':y,'width':0,'height':0})]
  return min(candidates,key=lambda p:(p['width']*p['height'],p['id']))['id'] if candidates else None
 for f in model['fields']:items[owner(f['x'],f['y'],f.get('panelRefs'))].append(('field',f))
 embeds=[]
 for r in objects:
  if number(r,5) and not number(r,20):
   item={'id':r['key_text'],'x':number(r,0)*8,'y':number(r,2)*19,'height':max(240,min(400,number(r,3)*19))};embeds.append(item);items[owner(item['x'],item['y'])].append(('embedded',item))
 # Capture source ordering before changing any coordinates.
 for group in items.values():group.sort(key=lambda entry:(entry[1]['y'],entry[1]['x'],entry[1]['id']))
 def place(parent,x,y,available,depth=0):
  cursor=y
  for kind,item in items.get(parent,[]):
   if kind=='panel':
    item.update(x=x,y=cursor,width=available)
    inset=12 if available>=288 else 0
    bottom=place(item['id'],x+inset,cursor+28,available-2*inset,depth+1)
    item['height']=max(57,bottom-cursor+20);cursor+=item['height']+16
   elif kind=='embedded':item.update(x=x,y=cursor,width=available);cursor+=item['height']+20
   else:
    f=item;ui=f.get('ui',{});static=ui.get('kind')=='static';label_height=max(19,math.ceil(len(f.get('label',''))*8/max(80,available))*19)
    f.update(x=x,y=cursor+(0 if static else label_height+4),labelX=x,labelY=cursor,unpinned=True)
    f['width']=max(1,min(f.get('width',12),int((available-(32 if f.get('lookup') else 0))/8)))
    height=(f.get('rows',4)*19 if ui.get('kind')=='textarea' else label_height if static else 32)
    f.update(descX=x,descY=f['y']+height+4)
    f['descriptionWidth']=max(1,int(available/8));f['labelWidth']=f['descriptionWidth']
    cursor=f['y']+height+(24 if not f.get('descHidden',True) else 0)+20
  return cursor
 bottom=place(None,12,12,width-32)
 return model,embeds,max(180,bottom+12)

def normalize_object_refs(record):
 """Zero pane/scroll IDs are the legacy absent-reference sentinel."""
 for slot in [13,14,39]:
  if text(record,slot)=='000000':record['strings'][slot]=''
 return record

def create(user,body):
 from . import screen_designer as sd,frames
 from .db import connect
 from register_native import Registrar
 sd.require(user);source_id=sd.identity(body.get('source'));source_doc=sd.document(source_id)
 if body.get('base')!=source_doc['base']:raise native.Conflict('The desktop frame changed. Reload it before creating a mobile version.')
 source=m.records('AZ1039',keys=[source_id])[0]
 if is_mobile(source):raise ValueError('Create a mobile version from a desktop frame.')
 if alternate(source) or mobile_target(source,m.records('AZ1039')):raise native.Conflict('This frame already has an alternate. Open that version to edit it.')
 requested=body.get('id','');cid=sd.identity(source_id[:6]+requested if isinstance(requested,str) and len(requested)<=6 else requested)
 if cid[:6]!=source_id[:6]:raise ValueError('Use the same table as the desktop frame.')
 if m.records('AZ1039',keys=[cid]):raise native.Conflict('That frame ID already exists.')
 width=body.get('width',352)
 if type(width) is not int or not 320<=width<=480:raise ValueError('Use a mobile canvas width between 320 and 480 pixels.')
 tabs=m.records('AZ1439',prefix=source_id.ljust(12));targets=list(dict.fromkeys(([source_id[:6]+text(source,15)] if text(source,15) else [])+[sd.ref(t) for t in tabs]))
 contents={};raw={};base=dict(source_doc['base'])
 for sid in targets:
  if not m.records('AZ1033',keys=[sid]):continue
  contents[sid]=sd.content(sid);base.update(contents[sid]['base']);raw[sid]={t:m.records(t,prefix=sid.ljust(12)) for t in ['AZ1333','AZ1633']}
 if not contents:raise ValueError('Attach a content panel before creating a mobile frame.')
 new_ids={};reserved={r['key_text'] for r in m.records('AZ1033')}
 for sid in contents:
  target=sid[:6]+cid[6:]
  if target in reserved:
   i=1
   while sid[:6]+'M'+str(i).zfill(5) in reserved:i+=1
   target=sid[:6]+'M'+str(i).zfill(5)
  new_ids[sid]=target;reserved.add(target)
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,sd.TABLES)
   # Source locks and full snapshots prevent partial copies of concurrent edits.
   source_snapshot={**base,**{'AZ1439:'+t['key_text']:sd.version(t) for t in tabs}}
   for ref,token in sorted(source_snapshot.items()):
    table,key=ref.split(':',1)
    if table=='TEMP':
     import hashlib,json
     q.execute('SELECT * FROM temporary_control_bindings WHERE control_id=%s FOR UPDATE',[key]);b=q.fetchone()
     model={'object':b['object_slot'],'property':b['property_name'],'type':b['value_type'],'sensitive':bool(b['is_sensitive']),'default':json.loads(b['default_json']) if isinstance(b['default_json'],str) else b['default_json']} if b else None
     if not model or hashlib.sha256(json.dumps(model,sort_keys=True).encode()).hexdigest()!=token:raise native.Conflict('A temporary binding changed while copying.')
     continue
    q.execute('SELECT key_text,strings,numbers FROM '+m.record_sql(reg.sources[table]['id'])+' WHERE source_id=%s AND key_text=%s FOR UPDATE',(reg.sources[table]['id'],key));row=q.fetchone()
    if not row or sd.version(m.unpack(row))!=token:raise native.Conflict('The source layout changed while copying. Reload it.')
   # Lock identity namespaces to serialize simultaneous mobile-copy requests.
   for table in ['AZ1039','AZ1033']:
    q.execute('SELECT key_text FROM '+m.record_sql(reg.sources[table]['id'])+' WHERE source_id=%s AND key_text LIKE %s FOR UPDATE',(reg.sources[table]['id'],source_id[:6]+'%'));q.fetchall()
   def clone(row,key):
    r=copy.deepcopy(row);r['key_text']=key;r['strings'][0]=key;return r
   heights={}
   for sid,content in contents.items():
    target=new_ids[sid];panel=clone(m.records('AZ1033',keys=[sid])[0],target);reg.put('AZ1033',panel)
    flowed,embeds,height=reflow(content,raw[sid]['AZ1633'],width);heights[sid]=height
    fields={f['id']:f for f in flowed['fields']};panels={p['id']:p for p in flowed['panels']};embedded={p['id']:p for p in embeds}
    for old in raw[sid]['AZ1633']:
     r=clone(old,target.ljust(12)+old['key_text'][12:]);item=embedded.get(old['key_text']) or panels.get(old['key_text'])
     if item:
      for i,name,unit in [(0,'x',8),(2,'y',19),(1,'width',8),(3,'height',19)]:r['numbers'][i]=str(item[name]/unit)
     reg.put('AZ1633',r)
    for old in raw[sid]['AZ1333']:
     r=clone(old,target.ljust(12)+old['key_text'][12:]);f=fields.get(old['key_text'])
     normalize_object_refs(r)
     if f:
      n=r['numbers']
      for i,name,unit,tweak in [(1,'x',8,22),(2,'y',19,23),(7,'labelX',8,12),(8,'labelY',19,13),(4,'descX',8,32),(5,'descY',19,33)]:n[i]=str(int(f[name]//unit));n[tweak]=str(f[name]%unit)
      n[9]=str(f['labelWidth']);n[3]=str(f['width']);n[6]=str(f['descriptionWidth']);n[61]='1'
     reg.put('AZ1333',r)
     if f and f.get('temporaryBinding'):
      from .temporary_objects import bind
      bind(q,r['key_text'],f['temporaryBinding'])
   mobile=clone(source,cid)
   if mobile['strings'][6].strip()=='EDIT'+source_id:mobile['strings'][6]=''
   mobile['strings'][1]=(text(source,1)+' · Mobile')[:90];mobile['strings'][ALTERNATE]=source_id[6:];mobile['numbers'][MOBILE]='1'
   header=source_id[:6]+text(source,15) if text(source,15) else None
   mobile['strings'][15]=new_ids[header][6:] if header in new_ids else ''
   actions=m.records('AZ1339',prefix=source_id.ljust(12));visible_tabs=[t for t in tabs if not number(t,44)]
   action_y=int(heights.get(header,0)+max([heights.get(sd.ref(t),0) for t in visible_tabs]+[0])+(64 if visible_tabs else 0)+16)
   mobile['numbers'][22]=str(width);mobile['numbers'][23]=str(max(300,action_y+52*sum(text(r,11)=='ACTION' for r in actions)+16))
   # The shared web renderer flows header and tab regions in document order.
   mobile['numbers'][40:44]=['0','0',str(width),'0'];reg.put('AZ1039',mobile)
   for old in tabs:
    r=clone(old,cid.ljust(12)+old['key_text'][12:]);target=new_ids.get(sd.ref(old))
    if target:r['strings'][11:14]=[target[:2],target[2:6],target[6:]]
    reg.put('AZ1439',r)
   for old in actions:
    r=clone(old,cid.ljust(12)+old['key_text'][12:])
    if text(r,11)=='ACTION':r['numbers'][0:4]=['12',str(action_y),str(width-24),'40'];action_y+=52
    reg.put('AZ1339',r)
   desktop=copy.deepcopy(source);desktop['strings'][ALTERNATE]=cid[6:];reg.put('AZ1039',desktop,replace=True)
   transitions=reg.finish();db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
 return {'saved':True,'document':sd.document(cid),'desktop':source_id,'panelCopies':new_ids,'sources':transitions,'schemaChanges':[]}
