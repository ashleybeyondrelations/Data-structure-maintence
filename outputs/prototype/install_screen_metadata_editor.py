"""Install the text layout editor as ordinary screen/container/lookup metadata.

Existing records are preserved on rerun. No custom record writer or renderer.
"""
from erp import metadata as m,frames,native,beans,navigation,dictionary_schema
from erp.db import connect
from erp.controls import text
from register_native import Registrar
from erp.details_properties import FIELD_GROUPS,OBJECT_GROUPS,group,enabled,help_content,evidence,used
CONTAINER='AZ1033WEBMET'
HEADER='AZ1033WHEAD';PROPERTIES='AZ1033WPROPS';FIELDS='AZ1033WFLDS';OBJECTS='AZ1033WOBJS'
TABLES=['AZ1039','AZ1439','AZ1033','AZ1333','AZ1633','AZ1003','AZ1004','AZ1303']

def editable(table):
 spec=dictionary_schema.definition(table)
 return sorted([c for c in spec['columns'] if c['binding']['kind'] in ['strings','numbers'] and c['code']!='A000' and not c['readOnly'] and not c['sensitive'] and used(table,c['code'])],key=lambda c:c['code'])

def install():
 added=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,TABLES)
   def put(table,key,s=None,n=None):
    existing=m.records(table,keys=[key])
    if existing:return existing[0]
    r=reg.record(table,key);r['strings'][0]=key
    for i,v in (s or {}).items():r['strings'][i]=v
    for i,v in (n or {}).items():r['numbers'][i]=str(v)
    reg.put(table,r);added.append(table+':'+key);return r
   put('AZ1039',CONTAINER,{1:'Details editor',15:'WHEAD',39:'Z'},{1:3,15:1,16:1,22:1140,23:900})
   for sid,title in [(HEADER,'Selected screen'),(PROPERTIES,'Screen properties'),(FIELDS,'Fields'),(OBJECTS,'Objects')]:put('AZ1033',sid,{1:title})
   # Stable existing tab identities; reorder selectors and group properties by function.
   for ordinal,sid,title,order in [(1000,PROPERTIES,'Screen properties',20),(2000,FIELDS,'Fields',0),(3000,OBJECTS,'Objects',7)]:
    key=CONTAINER.ljust(12)+str(ordinal).zfill(6);row=put('AZ1439',key,{1:title,2:title,11:'AZ',12:'1033',13:sid[6:]},{0:order,7:13})
    if float(row['numbers'][0] or 0)!=order:row['numbers'][0]=str(order);reg.put('AZ1439',row,replace=True)
   control_rows={}
   def control(sid,ordinal,table,code,label,x,y,enabled=True):
    dictionary=m.records('AZ1002',keys=[table+code])[0]
    kind='CHECKB' if text(dictionary,16).upper() in ['BOOLEAN','BOOL'] else (text(dictionary,29) or 'INPUTE')
    key=sid.ljust(12)+str(ordinal*100).zfill(6)
    if sid not in control_rows:control_rows[sid]=m.records('AZ1333',prefix=sid.ljust(12))
    existing=control_rows[sid]
    bound=next((r for r in existing if text(r,2)+text(r,3)+text(r,4)==table+code),None)
    if bound:key=bound['key_text']
    elif any(r['key_text']==key for r in existing):
     key=sid.ljust(12)+str(max([int(r['key_text'][12:]) for r in existing]+[0])+100).zfill(6)
    row=put('AZ1333',key,{1:label,8:label,2:table[:2],3:table[2:],4:code,30:kind}, {1:(x+240)//8,2:y//19,22:(x+240)%8,23:y%19,7:x//8,8:y//19,12:x%8,13:y%19,3:30,35:1,52:int(enabled),61:1})
    updates={}
    if sid in ['AZ1033WPROPS']+['AZ1033'+suffix for suffix,title in FIELD_GROUPS+OBJECT_GROUPS]:
     # Standard writer reconciles web absolute positions from these grid edits.
     target={'N001':str((x+240)//8),'N002':str(y//19),'N007':str(x//8),'N008':str(y//19),'N055':'0'}
     for code,value in target.items():
      if float(row['numbers'][int(code[1:])] or 0)!=float(value):updates[code]=value
    if text(row,30)=='INPUTE' and kind!='INPUTE':updates['A030']=kind
    if not enabled and str(row['numbers'][52]) not in ['0','0.0']:updates['N052']='0'
    if updates:
     plan=beans.definition('AZ1333');locked=beans.read(plan,key,q);beans.write(plan,key,updates,beans.version(locked),q);row=beans.read(plan,key,q)
    control_rows[sid]=[r for r in existing if r['key_text']!=key]+[row]
    return row
   for i,code in enumerate(['C000','C001','C002','A001'],1):control(HEADER,i,'AZ1033',code,{'C000':'Module','C001':'Table','C002':'Screen','A001':'Description'}[code],0,(i-1)*38,code=='A001')
   for sid,table in [(PROPERTIES,'AZ1033'),(FIELDS,'AZ1333'),(OBJECTS,'AZ1633')]:
    start=0
    if table!='AZ1033':
     lookup=table+'WEBMET';title='Fields' if table=='AZ1333' else 'Objects'
     put('AZ1004',lookup,{1:title+' by screen',2:'C000',3:'C001',4:'C002',5:'C003',11:'Z'})
     put('AZ1003',lookup,{1:title,4:'WEBMET'})
     for i,(code,width) in enumerate([('C003',12),('A001',36),('A008' if table=='AZ1333' else 'A003',30)],1):
      d=m.records('AZ1002',keys=[table+code])[0];label=text(d,1)
      put('AZ1303',lookup.ljust(12)+str(i*1000).zfill(6),{1:label,2:code,3:label,8:table[:2],9:table[2:]},{4:width,7:width})
     put('AZ1633',sid.ljust(12)+'001000',{1:title,3:title,10:table[:2],11:table[2:],12:'WEBMET'},{1:135,3:16,5:1})
     start=370
    for i,c in enumerate(editable(table) if table=='AZ1033' else [],1):
     if table=='AZ1033' and c['code']=='A001':continue # Header already edits the description.
     label=c['label']+' ['+c['code']+']'
     control(sid,i,table,c['code'],label,(i-1)%2*550,start+(i-1)//2*44,not ((table in ['AZ1333','AZ1633'] and c['code'] in ['N090','N091','N092','N093','N094','N095','N096']) or (table=='AZ1333' and c['code'] in ['N012','N013','N022','N023','N032','N033'])))
   # Ordinary child forms expose every editable property using the shared renderer.
   for table,sid,title in [('AZ1333',FIELDS,'Field details'),('AZ1633',OBJECTS,'Object details')]:
    editor=table+'WEBMET'
    put('AZ1039',editor,{1:title,15:'WEBMET',39:'Z'},{1:3,15:1,16:1,22:1140,23:900})
    put('AZ1033',editor,{1:title})
    for i,code in enumerate(['C000','C001','C002','C003'],1):control(editor,i,table,code,code,0,(i-1)*38,False)
    key=sid.ljust(12)+'001000';plan=beans.definition('AZ1633');row=beans.read(plan,key,q)
    if not str(beans.value(row,plan['fields']['A014']) or '').strip():beans.write(plan,key,{'A014':'WEBMET'},beans.version(row),q)
   refs=evidence()
   # Retire unused and moved controls before rebuilding compact active groups.
   managed=['WPROPS','WBIND','WPLACE','WLABEL','WSTYLE','WBEHAV','WHOOK','WOBIND','WOPOS','WOSTYL']
   for suffix in managed:
    for row in m.records('AZ1333',prefix=('AZ1033'+suffix).ljust(12)):
     table=text(row,2)+text(row,3);code=text(row,4)
     if table not in ['AZ1033','AZ1333','AZ1633']:continue
     active=used(table,code) and (suffix=='WPROPS' or group(table,code)==suffix)
     if bool(float(row['numbers'][55] or 0))==active:
      row['numbers'][55]='0' if active else '1';reg.put('AZ1333',row,replace=True)
   for container in [CONTAINER,'AZ1333WEBMET','AZ1633WEBMET']:
    for row in m.records('AZ1439',prefix=container.ljust(12)):
     suffix=text(row,13)
     if suffix in ['WBIND','WPLACE','WLABEL','WSTYLE','WBEHAV','WHOOK','WOBIND','WOPOS','WOSTYL'] and not float(row['numbers'][44] or 0):
      row['numbers'][44]='1';reg.put('AZ1439',row,replace=True)

   # Retain old flat property controls as ignored metadata rather than losing custom values.
   for sid,table in [(FIELDS,'AZ1333'),(OBJECTS,'AZ1633'),('AZ1333WEBMET','AZ1333'),('AZ1633WEBMET','AZ1633')]:
    for row in m.records('AZ1333',prefix=sid.ljust(12)):
     if text(row,2)+text(row,3)==table and text(row,4)[:1] in ['A','N'] and not float(row['numbers'][55] or 0):
      row['numbers'][55]='1';reg.put('AZ1333',row,replace=True)
   for table,groups,offset,order in [('AZ1333',FIELD_GROUPS,4000,1),('AZ1633',OBJECT_GROUPS,10000,8)]:
    buckets={suffix:[] for suffix,title in groups}
    for column in editable(table):buckets[group(table,column['code'])].append(column)
    for index,(suffix,title) in enumerate(groups):
     sid='AZ1033'+suffix;put('AZ1033',sid,{1:title})
     for container,position,sequence in [(CONTAINER,offset+index*1000,order+index),(table+'WEBMET',(index+1)*1000,index)]:
      key=container.ljust(12)+str(position).zfill(6)
      row=put('AZ1439',key,{1:title,2:title,11:'AZ',12:'1033',13:suffix},{0:sequence,7:13})
      row['strings'][1]=title;row['strings'][2]=title;row['strings'][13]=suffix;row['numbers'][0]=str(sequence);row['numbers'][44]='0';reg.put('AZ1439',row,replace=True)
     for ordinal,column in enumerate(buckets[suffix],1):
      row=control(sid,ordinal,table,column['code'],column['label']+' ['+column['code']+']',(ordinal-1)%2*550,(ordinal-1)//2*57,enabled(table,column['code']))
      description=help_content(table,column,refs)
      if text(row,90)!=description:
       if len(row['strings'])<=90:row['strings'].extend(['']*(91-len(row['strings'])))
       row['strings'][90]=description;reg.put('AZ1333',row,replace=True)
   # Selection and identity stay on the first tab; property tabs share its selected bean.
   for sid,table in [(FIELDS,'AZ1333'),(OBJECTS,'AZ1633')]:
    control(sid,900,table,'C003','Selected record',0,380,False)
   # Upgrade only the former default adapter captions; keep customized captions.
   from erp.app_surfaces import BINDINGS
   binding=BINDINGS.get('layoutDialog',{})
   for table,key,code,old,new in [
    ('AZ1039',CONTAINER,'A001','Screen metadata editor','Details editor'),
    ('AZ1039',BINDINGS.get('screenDesigner',{}).get('frame'),'A001','Screen container designer','GUI editor'),
    ('AZ1033',BINDINGS.get('screenDesigner',{}).get('frame'),'A001','Screen container designer','GUI editor'),
    ('AZ1339',BINDINGS.get('screenStudio',{}).get('buttons',{}).get('editContainer'),'A002','Edit container','Editor'),
    ('AZ1039',binding.get('frame'),'A001','Shape the generated screen','Edit screen metadata'),
    ('AZ1033',binding.get('frame'),'A001','Shape the generated screen','Edit screen metadata'),
    ('AZ1339',binding.get('buttons',{}).get('saveLayout'),'A002','Save metadata & render','Open metadata editor')]:
    if not key:continue
    plan=beans.definition(table);row=beans.read(plan,key,q)
    if row and str(beans.value(row,plan['fields'][code])).strip()==old:beans.write(plan,key,{code:new},beans.version(row),q)
   reg.finish();db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();frames.CACHE.clear();beans.CACHE.clear();native.invalidate();navigation.CACHE.clear()
 return {'container':CONTAINER,'added':added,'fields':len(editable('AZ1333')),'objects':len(editable('AZ1633'))}

if __name__=='__main__':
 import json
 print(json.dumps(install(),indent=2))
