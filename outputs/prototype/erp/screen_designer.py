"""Visual authoring of the existing AZ screen catalogs; no parallel design schema."""
import hashlib,json,re,copy
from . import metadata as m,native,frames
from .db import connect
from .controls import text
from .layout import number,field as field_placement
from . import positioning
TABLES=['AZ1039','AZ1439','AZ1033','AZ1333','AZ1339','AZ1633']
IDENT=re.compile(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}')

def require(user):
 if not user.get('studio'):raise PermissionError('Application studio access is required to design screens.')
def version(row):
 # The metadata projection presents undeclared/empty numeric slots as zero.
 # Normalize only that representation difference for optimistic locking.
 arrays=[['' if v is None else v for v in row['strings']],['0' if v is None else v for v in row['numbers']]]
 return hashlib.sha256(json.dumps(arrays,sort_keys=True).encode()).hexdigest()
def ref(row):return ''.join(text(row,i) for i in [11,12,13])
def identity(value):
 if not isinstance(value,str) or len(value)>12 or not IDENT.fullmatch(value.rstrip(' ')):raise ValueError('Use a defined table plus a container/frame ID of up to six characters.')
 return value.rstrip(' ')

def content(screen):
 screen=identity(screen);rs=m.records('AZ1033',keys=[screen])
 if not rs:raise ValueError('This content frame is not defined.')
 row=rs[0];runtime=m.definition(screen)[0];runtime_fields={f['id']:f for f in runtime['fields']};fields=[];panels=[];base={'AZ1033:'+screen:version(row)}
 for r in m.records('AZ1333',prefix=screen.ljust(12)):
  base['AZ1333:'+r['key_text']]=version(r)
  if number(r,55) or number(r,84):continue
  placement=runtime_fields.get(r['key_text'],{}).get('placement') or field_placement(r)
  fields.append({'id':r['key_text'],'field':text(r,2)+text(r,3)+text(r,4),'label':text(r,8) or text(r,1),'control':text(r,30),'helpContent':text(r,90),'x':placement.get('data',{}).get('x',0),'y':placement.get('data',{}).get('y',0),'labelX':placement.get('label',{}).get('x',0),'labelY':placement.get('label',{}).get('y',0),'descX':placement.get('description',{}).get('x',0),'descY':placement.get('description',{}).get('y',0),'width':number(r,3) or 12,'rows':number(r,29) or 4,'defaultMode':'expression' if text(r,45) else 'literal' if text(r,25) else 'inherit','defaultValue':text(r,45) or text(r,25),'forceDefault':bool(number(r,57)),'labelHidden':bool(number(r,15)),'dataHidden':bool(number(r,25)),'enabled':bool(number(r,52)),'masked':bool(number(r,66))})
 for r in m.records('AZ1633',prefix=screen.ljust(12)):
  base['AZ1633:'+r['key_text']]=version(r)
  if (number(r,16) or number(r,15)) and not number(r,20):panels.append({**positioning.object_position(r),'id':r['key_text'],'title':text(r,3),'description':text(r,1),'width':number(r,1)*8,'height':number(r,3)*19,'border':text(r,8),'kind':'horizontal' if number(r,16) else 'vertical','bottomTitle':text(r,5),'titleAlign':text(r,4) or 'LEFT','bottomAlign':text(r,6) or 'LEFT'})
 for f in fields:
  live=runtime_fields.get(f['id'],{});f.update(placement=live.get('placement',{}),ui=live.get('ui',{}),lookup=live.get('lookup'),unpinned=live.get('placement',{}).get('unpinned',False),descHidden=live.get('placement',{}).get('description',{}).get('hidden',True),panelRefs=live.get('panelRefs',{'vertical':'','horizontal':''}))
  if live.get('temporaryBinding'):
   f['temporaryBinding']=copy.deepcopy(live['temporaryBinding']);base['TEMP:'+f['id']]=hashlib.sha256(json.dumps(f['temporaryBinding'],sort_keys=True).encode()).hexdigest()
   f['defaultMode']='inherit';f['defaultValue']=''
   if f['temporaryBinding']['default'] is not None:
    f['defaultMode']='literal';f['defaultValue']=f['temporaryBinding']['default'] if f['temporaryBinding']['type']=='string' else json.dumps(f['temporaryBinding']['default'])
 browsers=[]
 for item in runtime.get('embeddedBrowsers',[]):
  spec=native.definition(item['table']) if native.table_definition(item['table']) else None
  relationships=[]
  if spec:
   for fk in spec.get('foreignKeys',[]):
    relationships.append({'parent':fk['targetTable'],'fields':fk['fields'],'targetFields':fk['targetFields']})
  from .column_appearance import catalog as column_catalog
  try:
   columns,_,_=column_catalog(item['table'],item['browser'],'lookup')
   preview=[{'label':c['label'],'width':c['appearance']['width'] or c['suggestedWidth']} for c in columns if c['appearance']['visible']]
  except ValueError:preview=[]
  browsers.append({'columnsPreview':preview,**{k:copy.deepcopy(v) for k,v in item.items() if k not in ['geometry','screen','provenance']},**item['geometry'],'resolvedEditor':item['editScreen'] or (spec or {}).get('editor',''),'relationships':relationships,'savedBrowser':item['browser']})
 return {'id':screen,'title':text(row,1),'fields':fields,'panels':panels,'browsers':browsers,'base':base}

def document(container):
 container=identity(container);rs=m.records('AZ1039',keys=[container])
 if not rs:raise ValueError('The screen container does not exist.')
 row=rs[0];base={'AZ1039:'+container:version(row)};tabs=[];buttons=[]
 for r in m.records('AZ1439',prefix=container.ljust(12)):
  base['AZ1439:'+r['key_text']]=version(r)
  if not number(r,44):tabs.append({'id':r['key_text'],'title':text(r,2) or text(r,1),'screen':ref(r),'order':number(r,0),'feature':text(r,20)})
 tabs.sort(key=lambda t:(t['order'],t['id']))
 for r in m.records('AZ1339',prefix=container.ljust(12)):
  base['AZ1339:'+r['key_text']]=version(r)
  if text(r,11) not in ['TOOLBN','ACTION'] or number(r,44):continue
  buttons.append({'id':r['key_text'],'label':text(r,2) or text(r,1),'standard':text(r,13),'control':text(r,11),'x':number(r,0),'y':number(r,1),'width':number(r,2) or 100,'height':number(r,3) or 28})
 header=container[:6]+text(row,15) if text(row,15) else None;screens={}
 for target in dict.fromkeys([t for t in [header]+[t['screen'] for t in tabs] if t]):
  try:screens[target]=content(target);base.update(screens[target]['base'])
  except ValueError:pass
 
 if number(row,38):
  for screen in screens.values():
   for field in screen['fields']:field['mobileMode']=True
 return {'id':container,'title':text(row,1),'width':max(320 if number(row,38) else 400,number(row,22) or 1000),'height':max(300,number(row,23) or 760),'header':header,'tabs':tabs,'buttons':buttons,'screens':screens,'base':base,'new':False,'isMobile':bool(number(row,38)),'alternateFrameId':(container[:6]+text(row,38)) if text(row,38) else ''}

def library():
 from .db import query
 editors={r['table_id']:r['editor'] for r in query('SELECT table_id,editor FROM sql_dictionary_tables')}
 lookups=[{'id':r['key_text'],'title':text(r,1),'table':r['key_text'][:6],'editor':editors.get(r['key_text'][:6]) or ''} for r in m.records('AZ1003')]
 return {'lookups':lookups,'tables':[{'id':r['key_text'],'title':text(r,1)} for r in m.records('AZ1001')],'frames':[{'id':r['key_text'].rstrip(),'title':text(r,1)} for r in m.records('AZ1033') if not number(r,84)],'buttons':[{'id':r['key_text'].strip(),'title':text(r,1),'routine':text(r,13)} for r in m.records('AZ1063') if text(r,13) and not text(r,13).endswith('_ROUTINES:')],'controls':[{'id':r['key_text'].strip(),'title':text(r,1)} for r in m.records('AZ1069') if r['key_text'].strip() in ['INPUTE','INPUTN','INPUTD','INPUTX','INPUTB','CHECKB','RADIOB','LISTBN','STATIC','ACTION']]}

def dictionary(table):
 if not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}',table):raise ValueError('Invalid table.')
 return [{'id':r['key_text'],'label':text(r,10) or text(r,1),'control':text(r,29),'type':text(r,16),'datatype':text(r,2),'lookup':{'table':text(r,17)+text(r,18)} if text(r,18) not in ['','0000'] else None,'width':min(60,max(6,number(r,25) or number(r,22) or number(r,2) or 18)),'default':text(r,12)} for r in m.records('AZ1002',prefix=table) if re.fullmatch(r'(?:[ACN][0-9]{3}|MD[0-9]{2})',r['key_text'][6:])]

def num(value,low=0,high=5000):
 if type(value) not in [int,float] or not low<=value<=high:raise ValueError('Control positions and sizes must be within the design canvas limits.')
 return value

def metric(model,original,name,low=0,high=5000):
 value=model.get(name,0)
 return value if original is not None and original.get(name)==value else num(value,low,high)

def save(user,body):
 require(user);model=body.get('document');base=body.get('base')
 if not isinstance(model,dict) or not isinstance(base,dict) or len(base)>5000:raise ValueError('Invalid design document.')
 cid=identity(model.get('id'));new=bool(model.get('new'));title=model.get('title','')
 if not isinstance(title,str) or not title.strip() or len(title)>90:raise ValueError('Enter a screen title of at most 90 characters.')
 if not m.records('AZ1001',keys=[cid[:6]]):raise ValueError('Choose a table already defined in SQL metadata.')
 old=m.records('AZ1039',keys=[cid])
 if new and old:raise native.Conflict('This container ID already exists.')
 if not new and not old:raise native.Conflict('The container no longer exists.')
 current=document(cid) if old else None
 from . import frame_variants
 mobile=model.get('isMobile',(current or {}).get('isMobile',False));alternate_id=model.get('alternateFrameId',(current or {}).get('alternateFrameId',''))
 alternate_value=frame_variants.validate(cid,alternate_id,mobile) if (not current or mobile!=current.get('isMobile') or alternate_id!=current.get('alternateFrameId')) else (alternate_id[6:] if alternate_id else '')
 # A complete initial snapshot prevents silent overwrites of added/removed children.
 if current:
  for key,token in current['base'].items():
   if base.get(key)!=token:raise native.Conflict('This screen changed in another session. Reload before saving.')
 header=model.get('header');tabs=model.get('tabs',[]);screens=model.get('screens',{});buttons=model.get('buttons',[])
 if header and (identity(header)[:6]!=cid[:6]):raise ValueError('The header must use the container table. Other-table frames can be attached as tabs.')
 if not isinstance(tabs,list) or len(tabs)>100 or not isinstance(screens,dict) or not isinstance(buttons,list) or len(buttons)>150:raise ValueError('Invalid screen design size.')
 linked={identity(t['screen']) for t in tabs if not t.get('removed')};linked.update([header] if header else [])
 if not linked:raise ValueError('Attach a header frame or at least one tab.')
 if set(screens)!=linked:raise ValueError('The design must include exactly its attached content frames.')
 original_screens={}
 for sid in screens:
  try:original_screens[sid]=content(sid)
  except ValueError:pass
 tab_order_changed=[t['id'] for t in (current or {}).get('tabs',[])]!=[t['id'] for t in tabs if not t.get('removed')]
 standards={r['key_text'].strip():r for r in m.records('AZ1063')};controls={r['key_text'].strip() for r in m.records('AZ1069')}
 from register_native import Registrar
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   registrar=Registrar(q,TABLES)
   def existing(table,key):
    src=registrar.sources[table];q.execute('SELECT key_text,strings,numbers FROM '+m.record_sql(src['id'])+' WHERE source_id=%s AND key_text=%s FOR UPDATE',[src['id'],key]);r=q.fetchone()
    if r:
     r=m.unpack(r)
     if base.get(table+':'+key)!=version(r):raise native.Conflict('Metadata changed while this design was open. Reload before saving.')
    return r
   def write(table,key,update,only=None):
    r=existing(table,key)
    if not r and base.get(table+':'+key):raise native.Conflict('A design record was removed in another session.')
    before=version(r) if r else None;original=copy.deepcopy(r) if r else None
    r=r or registrar.record(table,key)
    if original is None:r['strings'][0]=key
    update(r['strings'],r['numbers'])
    if original and only is not None:
     for array in ['strings','numbers']:
      for i in range(len(r[array])):
       if i not in only.get(array,set()):r[array][i]=original[array][i]
    if table=='AZ1039' and version(r)==before:
     from .frame_classes import before_save
     before_save(q,r)
    if version(r)!=before:registrar.put(table,r,replace=before is not None)
   allocated={};identities=[]
   def child_id(table,owner,temporary):
    if isinstance(temporary,str) and temporary.startswith(owner.ljust(12)) and re.fullmatch(r'\d{6}',temporary[12:]):return temporary
    if not isinstance(temporary,str) or not temporary.startswith('new:'):raise ValueError('Invalid control identity.')
    src=registrar.sources[table];q.execute('SELECT key_text FROM '+m.record_sql(src['id'])+' WHERE source_id=%s AND key_text LIKE %s FOR UPDATE',[src['id'],owner.ljust(12)+'%']);ids=[int(r['key_text'][12:]) for r in q.fetchall() if r['key_text'][12:].isdigit()];number=((max(ids+[allocated.get((table,owner),0)],default=0)//100)+1)*100
    allocated[(table,owner)]=number
    if number>999999:raise ValueError('No unused control IDs remain in this screen.')
    key=owner.ljust(12)+str(number).zfill(6)
    identities.append({'table':table,'owner':owner,'temporary':temporary,'id':key})
    return key
   def changes(before,after,mapping):
    if before is None:return None
    result={'strings':set(),'numbers':set()}
    for prop,(array,indices) in mapping.items():
     if before.get(prop)!=after.get(prop):result[array].update(indices)
    return result
   # Create content headers before their FK-constrained child controls and tab links.
   for sid,screen in screens.items():
    identity(sid)
    if sid!=screen.get('id'):raise ValueError('Invalid content frame identity.')
    if not m.records('AZ1001',keys=[sid[:6]]):raise ValueError('The content table is not registered.')
    def set_screen(s,n,screen=screen):s[1]=str(screen['title'])[:90]
    write('AZ1033',sid,set_screen,changes(original_screens.get(sid),screen,{'title':('strings',[1])}))
   def set_container(s,n):
    s[38]=alternate_value;n[38]=str(int(mobile));s[1]=title;s[15]=header[6:] if header else '';n[22]=str(metric(model,current,'width',320 if mobile else 400));n[23]=str(metric(model,current,'height',300));n[15]=str(int(any(not t.get('removed') for t in tabs)));n[1]=str(sum(not t.get('removed') for t in tabs));n[16]='1'
   write('AZ1039',cid,set_container,changes(current,model,{'isMobile':('numbers',[38]),'alternateFrameId':('strings',[38]),'title':('strings',[1]),'header':('strings',[15]),'width':('numbers',[22]),'height':('numbers',[23]),'tabs':('numbers',[15,1])}))
   for index,t in enumerate(tabs):
    key=child_id('AZ1439',cid,t['id']);target=identity(t['screen'])
    def set_tab(s,n,t=t,target=target,index=index):s[1]=str(t['title'])[:90];s[2]=s[1];s[11:14]=[target[:2],target[2:6],target[6:]];n[0]=str(index);n[44]=str(int(bool(t.get('removed'))))
    write('AZ1439',key,set_tab,changes(next((x for x in (current or {}).get('tabs',[]) if x['id']==key),None),{**t,'order':index if tab_order_changed else t.get('order',index)},{'title':('strings',[1,2]),'screen':('strings',[11,12,13]),'order':('numbers',[0]),'removed':('numbers',[44])}))
   for sid,screen in screens.items():
    fields=screen.get('fields',[]);panels=screen.get('panels',[])
    if not isinstance(fields,list) or len(fields)>500 or not isinstance(panels,list) or len(panels)>100:raise ValueError('Too many controls in one frame.')
    panel_ids={p['id']:child_id('AZ1633',sid,p['id']) for p in panels}
    if len(panel_ids)!=len(panels):raise ValueError('Duplicate panel identity.')
    oldfields={f['id']:f for f in original_screens.get(sid,{}).get('fields',[])}
    for f in fields:
     original_field=oldfields.get(f.get('id'))
     f={**(original_field or {}),**f}
     if original_field==f:continue
     from . import temporary_objects as temporary
     binding=temporary.validate_binding(f['temporaryBinding']) if f.get('temporaryBinding') else None
     key=child_id('AZ1333',sid,f['id']);field=f.get('field') or '';defs=m.records('AZ1002',keys=[field]) if isinstance(field,str) and field else []
     if not defs and not binding:raise ValueError('Choose a dictionary field or a temporary-object property.')
     if field and not defs:raise ValueError('Choose an existing dictionary field.')
     d=defs[0] if defs else {}
     if binding:binding=temporary.validate_dictionary(binding,d)
     control=f.get('control') or text(d,29) or 'INPUTE'
     if control not in controls:raise ValueError('Choose a registered control type.')
     help_content=f.get('helpContent','')
     if not isinstance(help_content,str) or len(help_content)>4000:raise ValueError('Help content must contain at most 4000 characters.')
     mode=f.get('defaultMode','inherit');value=f.get('defaultValue','')
     refs=f.get('panelRefs',{'vertical':'','horizontal':''})
     if not isinstance(refs,dict):raise ValueError('Invalid panel reference.')
     resolved_refs={}
     for orientation in ['vertical','horizontal']:
      ref=refs.get(orientation,'') or ''
      if ref in ['', '000000']:resolved_refs[orientation]=ref;continue
      candidates=[p for p in panels if not p.get('removed') and p.get('kind','horizontal')==orientation and (p['id']==ref or p['id'][12:]==ref)]
      if not candidates:raise ValueError('Choose a panel from this content frame.')
      resolved_refs[orientation]=panel_ids[candidates[0]['id']][12:]
     if mode not in ['inherit','literal','expression'] or not isinstance(value,str) or len(value)>1000:raise ValueError('Invalid default definition.')
     if binding:
      if mode=='expression':raise ValueError('Temporary properties use typed literal defaults; routines can assign dynamic values.')
      binding['default']=temporary.coerce_screen(binding['type'],value) if mode=='literal' else binding['default']
      binding=temporary.validate_binding(binding)
     def set_field(s,n,f=f,field=field,control=control,mode=mode,value=value,d=d):
      if len(s)<=90:s.extend(['']*(91-len(s)))
      s[90]=f.get('helpContent','')
      s[13]=resolved_refs['vertical'];s[14]=resolved_refs['horizontal'];s[1]=str(f['label'])[:90];s[8]=s[1];s[2:5]=[field[:2],field[2:6],field[6:]];s[30]=control
      if not binding:s[25]=value if mode=='literal' else '';s[45]=value if mode=='expression' else ''
      positioning.gui_field(n,f,original_field)
      n[61]=str(int(bool(f.get('unpinned',False))));n[3]=str(metric(f,original_field,'width',1,200));n[29]=str(metric(f,original_field,'rows',1,30));n[52]=str(int(bool(f.get('enabled',True))));n[55]=str(int(bool(f.get('removed'))));n[57]=str(int(bool(f.get('forceDefault'))));n[66]=str(int(bool(f.get('masked')) or text(d,2)=='C9'))
     write('AZ1333',key,set_field,changes(original_field,f,{'helpContent':('strings',[90]),'panelRefs':('strings',[13,14]),'label':('strings',[1,8]),'field':('strings',[2,3,4]),'control':('strings',[30]),'defaultMode':('strings',[25,45]),'defaultValue':('strings',[25,45]),'x':('numbers',[1,90,91,92,93,94,95,96,22]),'y':('numbers',[2,90,91,92,93,94,95,96,23]),'labelX':('numbers',[7,61,90,91,92,93,94,95,96,12]),'labelY':('numbers',[8,61,90,91,92,93,94,95,96,13]),'unpinned':('numbers',[61]),'descX':('numbers',[4,90,91,92,93,94,95,96,32]),'descY':('numbers',[5,90,91,92,93,94,95,96,33]),'width':('numbers',[3]),'rows':('numbers',[29]),'enabled':('numbers',[52]),'removed':('numbers',[55]),'forceDefault':('numbers',[57]),'masked':('numbers',[66])}))
     if binding and not f.get('removed'):temporary.bind(q,key,binding)
     elif original_field and original_field.get('temporaryBinding'):q.execute('DELETE FROM temporary_control_bindings WHERE control_id=%s',[key])
    for panel in panels:
     key=panel_ids[panel['id']]
     original_panel=next((p for p in original_screens.get(sid,{}).get('panels',[]) if p['id']==key),None)
     legacy_caption=bool(original_panel and 'description' not in panel and not original_panel['title'] and panel.get('title')==original_panel.get('description'))
     panel={**(original_panel or {}),**panel}
     if legacy_caption:panel['title']=original_panel['title']
     def set_panel(s,n,panel=panel):
      kind=panel.get('kind','horizontal')
      if kind not in ['horizontal','vertical']:raise ValueError('Invalid panel kind.')
      border=panel.get('border','')
      if border not in ['','EMPTY_BORDER','LINE_BORDER','ETCHED_BORDER','BEVEL_BORDER'] and (not original_panel or border!=original_panel.get('border')):raise ValueError('Choose a supported panel border.')
      s[1]=str(panel.get('description',panel['title']))[:90];s[3]=str(panel['title'])[:90];s[5]=str(panel.get('bottomTitle',''))[:90];s[8]=border
      for slot,name in [(4,'titleAlign'),(6,'bottomAlign')]:
       align=panel.get(name,'LEFT') or 'LEFT'
       if align not in ['LEFT','CENTER','RIGHT'] and (not original_panel or align!=original_panel.get(name)):raise ValueError('Invalid panel title alignment.')
       s[slot]=align
      for slot,name,unit,minimum in [(1,'width',8,8),(3,'height',19,19)]:n[slot]=str(metric(panel,original_panel,name,minimum)/unit)
      positioning.gui_object(n,panel,original_panel)
      n[15]=str(int(kind=='vertical'));n[16]=str(int(kind=='horizontal'));n[20]=str(int(bool(panel.get('removed'))))
     write('AZ1633',key,set_panel,changes(next((p for p in original_screens.get(sid,{}).get('panels',[]) if p['id']==key),None),panel,{'title':('strings',[3]),'description':('strings',[1]),'bottomTitle':('strings',[5]),'titleAlign':('strings',[4]),'bottomAlign':('strings',[6]),'border':('strings',[8]),'kind':('numbers',[15,16]),'x':('numbers',[0,90,91,96]),'y':('numbers',[2,90,91,96]),'width':('numbers',[1]),'height':('numbers',[3]),'removed':('numbers',[20])}))
   # Browser objects live beside panel objects in AZ1633, with their own type.
   for sid,screen in screens.items():
    old_browsers={b['id']:b for b in original_screens.get(sid,{}).get('browsers',[])}
    browsers=screen.get('browsers',list(old_browsers.values()))
    if not isinstance(browsers,list) or len(browsers)>100:raise ValueError('Too many child lists in one content frame.')
    new_context=new or sid not in (current or {}).get('screens',{})
    seen=set()
    for b in browsers:
     if not isinstance(b,dict):raise ValueError('Invalid child-list object.')
     original=old_browsers.get(b.get('id'));b={**(original or {}),**b}
     if b['id'] in seen:raise ValueError('Duplicate child-list identity.')
     seen.add(b['id'])
     if b==original and not new_context:continue
     key=child_id('AZ1633',sid,b['id'])
     if not original and not b['id'].startswith('new:'):raise ValueError('This object is not an existing child list.')
     if any(p['id']==b['id'] for p in screen.get('panels',[])):raise ValueError('A panel and a child list cannot share an identity.')
     browser=identity(b.get('browser'));table=browser[:6]
     if not m.records('AZ1003',keys=[browser]):raise ValueError('Choose an existing child lookup definition.')
     caption=b.get('title','')
     if not isinstance(caption,str) or not caption.strip() or len(caption)>90:raise ValueError('Enter a child-list title of at most 90 characters.')
     editor=b.get('editScreen','')
     if editor and (identity(editor)[:6]!=table or not m.records('AZ1039',keys=[editor])):raise ValueError('Choose an existing editor for the child table.')
     if native.table_definition(table):
      spec=native.definition(table)
      if editor and editor!=spec['editor']:raise ValueError('The native child editor must match its declared table editor.')
      if new_context or not original or browser!=original['browser']:
       parent=native.definition(cid[:6])
       matches=[fk for fk in spec.get('foreignKeys',[]) if parent and fk['targetTable']==cid[:6] and set(fk['targetFields'])==set(parent['primaryKey'])]
       if len(matches)!=1:raise ValueError('This child table needs one unambiguous parent relationship.')
     def set_browser(st,n,b=b,browser=browser,editor=editor,caption=caption):
      positioning.gui_object(n,b,original)
      st[1]=caption;st[3]=caption;st[10:13]=[browser[:2],browser[2:6],browser[6:]];st[13]=b.get('defaultCommand','');st[14]=editor[6:] if editor else '';n[5]='1';n[20]=str(int(bool(b.get('removed') or b.get('hidden'))))
      for slot,name,unit,minimum in [(1,'width',8,320),(3,'height',19,240)]:n[slot]=str(metric(b,original,name,minimum)/unit)
     write('AZ1633',key,set_browser,changes(original,b,{'title':('strings',[1,3]),'browser':('strings',[10,11,12]),'defaultCommand':('strings',[13]),'editScreen':('strings',[14]),'x':('numbers',[0,90,91,96]),'y':('numbers',[2,90,91,96]),'width':('numbers',[1]),'height':('numbers',[3]),'hidden':('numbers',[20]),'removed':('numbers',[20])}))
   for b in buttons:
    key=child_id('AZ1339',cid,b['id']);standard=b.get('standard','')
    if standard and standard not in standards:raise ValueError('Choose an existing standard button.')
    def set_button(s,n,b=b,standard=standard):
     s[1]=str(b['label'])[:90];s[2]=s[1];s[11]=b.get('control','ACTION') if b.get('control') in ['ACTION','TOOLBN'] else 'ACTION';s[13]=standard
     for i,name in enumerate(['x','y','width','height']):n[i]=str(num(b[name],1 if i>1 else 0))
     n[44]=str(int(bool(b.get('removed'))));n[11]=n[44]
    write('AZ1339',key,set_button,changes(next((b for b in (current or {}).get('buttons',[]) if b['id']==key),None),b,{'label':('strings',[1,2]),'control':('strings',[11]),'standard':('strings',[13]),'x':('numbers',[0]),'y':('numbers',[1]),'width':('numbers',[2]),'height':('numbers',[3]),'removed':('numbers',[44,11])}))
   transitions=registrar.finish();db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
 return {'saved':True,'document':document(cid),'identities':identities,'sources':transitions,'schemaChanges':[]}
