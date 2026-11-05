"""Desktop/mobile frame selection and isolated metadata layout generation."""
import copy,re,math
from . import metadata as m,native,positioning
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
 """Generate editable mobile metadata, preserving groups and read/binding order.

Short controls sharing a source row may share a mobile row. All other fields
flow vertically; no semantic grouping is guessed from field names.
 """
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
 from .positioning import object_position
 for r in objects:
  if number(r,5) and not number(r,20):
   pos=object_position(r);item={'id':r['key_text'],'x':pos['x'],'y':pos['y'],'height':max(228,min(320,number(r,3)*19))};embeds.append(item);items[owner(item['x'],item['y'])].append(('embedded',item))
 for group in items.values():group.sort(key=lambda entry:(entry[1]['y'],entry[1]['x'],entry[1]['id']))
 source_y={f['id']:f['y'] for f in model['fields']}
 def caption(p):return bool(p.get('title')) and not(p.get('kind')=='vertical' and not p.get('border'))
 source_titles={p['id']:p.get('title','').strip().casefold() if caption(p) else '' for p in panels}
 def kind(f):return f.get('ui',{}).get('kind') or {'CHECKB':'boolean','RADIOB':'radio','STATIC':'static','INPUTB':'textarea','INPUTD':'date','INPUTX':'date'}.get(f.get('control'),'text')
 def visible(f):return not(f.get('labelHidden') and f.get('dataHidden') and f.get('descHidden',True))
 def has_description(f):return not f.get('descHidden',True) and (not f.get('placement') or bool(f.get('lookup')) or f.get('placement',{}).get('description',{}).get('length',0)>0)
 def compact(f):return visible(f) and not f.get('lookup') and not has_description(f) and not f.get('dataHidden') and len(f.get('label',''))<=20 and (kind(f) in ['boolean','radio'] or kind(f) in ['text','integer','decimal','number'] and f.get('width',12)<=8)
 def field(f,x,y,available):
  k=kind(f);static=k=='static';style=f.get('placement',{});font=max(8,min(32,style.get('label',{}).get('fontSize',13)));line=math.ceil(max(19,font*1.4));label_height=0 if f.get('labelHidden') else max(line,math.ceil(len(f.get('label',''))*font*.6/max(80,available))*line)
  input_y=y+(0 if static else label_height+(4 if label_height else 0))
  f.update(x=int(x),y=int(input_y),labelX=int(x),labelY=int(y),unpinned=True)
  reserve=32 if f.get('lookup') else 0
  natural=max(1,int(f.get('width',12)))
  f['width']=max(1,int((available-reserve)/8)) if k=='textarea' or natural>8 else min(natural,max(1,int((available-reserve)/8)))
  input_height=0 if f.get('dataHidden') else (max(3,min(6,int(f.get('rows',4))))*19 if k=='textarea' else label_height if static else 32)
  if k=='textarea':f['rows']=max(3,min(6,int(f.get('rows',4))))
  f.update(descX=int(x),descY=int(input_y+input_height+4))
  f['descriptionWidth']=f['labelWidth']=max(1,int(available/8))
  if not visible(f):return y
  desc_height=23 if has_description(f) else 0
  return int(input_y+input_height+desc_height)
 def place(parent,x,y,available,depth=0):
  cursor=int(y);entries=items.get(parent,[]);i=0
  while i<len(entries):
   entry_kind,item=entries[i];i+=1
   if entry_kind=='panel':
    # Preserve each panel identity while suppressing repeated nested captions.
    parent_title=source_titles.get(parent,'')
    if item.get('title','').strip().casefold()==parent_title and parent_title:item['title']=''
    titled=caption(item);top=26 if titled else 10
    inset=8 if available>=288 else 0
    item.update(x=int(x),y=cursor,width=int(available))
    bottom=place(item['id'],x+inset,cursor+top,available-2*inset,depth+1)
    occupied=bottom>cursor+top
    item['height']=max(0,int(bottom-cursor+(10 if occupied else 0))) if occupied else 0
    if occupied:cursor+=item['height']+12
   elif entry_kind=='embedded':
    item.update(x=int(x),y=cursor,width=int(available));cursor+=item['height']+16
   else:
    pair=None
    if available>=264 and compact(item) and i<len(entries):
     next_kind,next_item=entries[i]
     if next_kind=='field' and compact(next_item) and abs(source_y[item['id']]-source_y[next_item['id']])<=8:pair=next_item;i+=1
    if pair:
     half=int((available-12)//16)*8
     bottom=max(field(item,x,cursor,half),field(pair,x+half+12,cursor,half))
    else:bottom=field(item,x,cursor,available)
    if bottom>cursor:cursor=bottom+12
  return int(cursor)
 bottom=place(None,8,8,int((width-56)//8)*8)
 return model,embeds,max(180,bottom+8)

def apply_mobile_field(record,field):
 """Write generated pixels through the same integer-coordinate path as GUI edits."""
 positioning.gui_field(record['numbers'],field,None)
 n=record['numbers'];n[9]=str(field['labelWidth']);n[3]=str(field['width']);n[6]=str(field['descriptionWidth']);n[29]=str(field.get('rows',4));n[61]='1'
 return record

def apply_mobile_object(record,item,panel=False):
 positioning.gui_object(record['numbers'],item,None)
 record['numbers'][1]=str(max(1,int(item['width']//8)));record['numbers'][3]=str(max(0,math.ceil(item['height']/19)))
 if panel:record['strings'][3]=item.get('title','')
 return record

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
      apply_mobile_object(r,item,old['key_text'] in panels)
     reg.put('AZ1633',r)
    for old in raw[sid]['AZ1333']:
     r=clone(old,target.ljust(12)+old['key_text'][12:]);f=fields.get(old['key_text'])
     normalize_object_refs(r)
     if f:
      apply_mobile_field(r,f)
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
    if text(r,11)=='ACTION':r['numbers'][0:4]=['12',str(action_y),str(width-24),'44'];action_y+=52
    reg.put('AZ1339',r)
   desktop=copy.deepcopy(source);desktop['strings'][ALTERNATE]=cid[6:];reg.put('AZ1039',desktop,replace=True)
   transitions=reg.finish();db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
 return {'saved':True,'document':sd.document(cid),'desktop':source_id,'panelCopies':new_ids,'sources':transitions,'schemaChanges':[]}
