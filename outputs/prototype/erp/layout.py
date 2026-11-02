"""Pure translation of legacy Java desktop layout metadata (8 × 19 grid)."""
def number(record, index, default=0):
 values=record.get('numbers') or []
 try:return float(values[index] or 0) if index<len(values) else default
 except (ValueError,TypeError):return default

def field(record):
 strings=record.get('strings') or []
 def text(i):return strings[i].strip() if i<len(strings) else ''
 result={'unpinned':bool(number(record,61))}
 for name,start,size,font in [('label',7,10,50),('data',1,20,55),('description',4,30,60)]:
  result[name]={'x':number(record,start)*8+number(record,size+2),'y':number(record,start+1)*19+number(record,size+3),'length':number(record,start+2),'hidden':bool(number(record,size+5)),'fontSize':number(record,size+7) or 13,'fontFace':text(font),'fontStyle':text(font+1)}
 from .positioning import field_layout
 return field_layout(record,result)

def screen(objects, fields):
 panels=[]
 for record in objects:
  s=record.get('strings') or []
  if not (number(record,16) or number(record,15)):continue
  from .positioning import object_position
  panels.append({**object_position(record),'id':record['key_text'],'title':s[3].strip() if len(s)>3 else '', 'description':s[1].strip() if len(s)>1 else '', 'width':max(8,number(record,1)*8),'height':max(19,number(record,3)*19),'rawHeight':max(19,number(record,3)*19),'hidden':bool(number(record,20)),'border':s[8].strip() if len(s)>8 else '', 'kind':'horizontal' if number(record,16) else 'vertical','bottomTitle':s[5].strip() if len(s)>5 else '', 'titleAlign':s[4].strip() if len(s)>4 else '', 'bottomAlign':s[6].strip() if len(s)>6 else ''})
 from .panel_layout import parents
 parent_ids=parents(panels)
 # Swing expands a pane to fit its multiline controls. Keep the same lower bound.
 for f in fields:
  if f.get('ui',{}).get('kind')!='textarea' or f['ignored']:continue
  data=f['placement']['data'];refs=f.get('panelRefs',{});explicit=next((p for p in panels if not p['hidden'] and refs.get(p['kind']) not in [None,'','000000'] and (p['id']==refs[p['kind']] or p['id'][12:]==refs[p['kind']])),None);owners=[p for p in panels if not p['hidden'] and p['x']<=data['x']<p['x']+p['width'] and p['y']<=data['y']<p['y']+p['height']]
  if owners or explicit:
   owner=explicit or min(owners,key=lambda p:(p['width']*p['height'],p['id']));owner['height']=max(owner['height'],data['y']+f['ui']['rows']*19+12-owner['y'])
 by_id={p['id']:p for p in panels}
 for _ in panels:
  changed=False
  for child in panels:
   parent=by_id.get(parent_ids.get(child['id']))
   if parent and child['y']+child['height']>parent['y']+parent['height']:
    parent['height']=child['y']+child['height']-parent['y']+12;changed=True
  if not changed:break
 for p in panels:p['parent']=parent_ids.get(p['id'])
 width=max([320]+[p['x']+p['width'] for p in panels]+[f['placement']['data']['x']+max(80,f['displayLength']*8)+210 for f in fields if not f['ignored']])
 height=max([80]+[p['y']+p['height'] for p in panels]+[f['placement']['data']['y']+(f.get('ui',{}).get('rows',4)*19 if f.get('ui',{}).get('kind')=='textarea' else 36) for f in fields if not f['ignored']])
 return {'mode':'java-desktop','grid':{'width':8,'height':19},'width':width+16,'height':height+16,'panels':panels,'provenance':'AZ1333 / AZ1633'}

def styles(fields, raw, catalogs):
 """Resolve catalog keys as data; never evaluate stored Java source."""
 def text(record,i):
  values=record.get('strings') or []
  return values[i].strip() if i<len(values) else ''
 def get(table,key):return catalogs.get(table,{}).get(key,{})
 for f,r in zip(fields,raw):
  for name,start,attribute in [('label',50,53),('data',55,58),('description',60,63)]:
   style=f['placement'][name];a=get('AZ1048',text(r,attribute))
   face=get('AZ1070',text(r,start) or text(a,9))
   style['fontFace']=text(face,3) or text(face,8) or 'Tahoma'
   style['fontStyle']=text(r,start+1) or text(a,10) or 'PLAIN'
   if style['fontSize']==13 and number(a,9)>0:style['fontSize']=number(a,9)
   color=get('AZ1066',text(r,start+2) or text(a,12))
   if color:style['color']='rgb('+','.join(str(max(0,min(255,int(number(color,i))))) for i in range(3))+')'
   elif a:style['color']='rgb('+','.join(str(max(0,min(255,int(number(a,i))))) for i in range(1,4))+')'
