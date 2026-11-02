"""Install the text layout editor as ordinary screen/container/lookup metadata.

Existing records are preserved on rerun. No custom record writer or renderer.
"""
from erp import metadata as m,frames,native,beans,navigation,dictionary_schema
from erp.db import connect
from erp.controls import text
from register_native import Registrar
CONTAINER='AZ1033WEBMET'
HEADER='AZ1033WHEAD';PROPERTIES='AZ1033WPROPS';FIELDS='AZ1033WFLDS';OBJECTS='AZ1033WOBJS'
TABLES=['AZ1039','AZ1439','AZ1033','AZ1333','AZ1633','AZ1003','AZ1004','AZ1303']

def editable(table):
 spec=dictionary_schema.definition(table)
 return sorted([c for c in spec['columns'] if c['binding']['kind'] in ['strings','numbers'] and c['code']!='A000' and not c['readOnly'] and not c['sensitive']],key=lambda c:c['code'])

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
   for i,(sid,title) in enumerate([(PROPERTIES,'Screen properties'),(FIELDS,'Fields'),(OBJECTS,'Objects')],1):
    put('AZ1439',CONTAINER.ljust(12)+str(i*1000).zfill(6),{1:title,2:title,11:'AZ',12:'1033',13:sid[6:]},{0:i,7:13})
   def control(sid,ordinal,table,code,label,x,y,enabled=True):
    dictionary=m.records('AZ1002',keys=[table+code])[0]
    kind='CHECKB' if text(dictionary,16).upper() in ['BOOLEAN','BOOL'] else (text(dictionary,29) or 'INPUTE')
    key=sid.ljust(12)+str(ordinal*100).zfill(6)
    row=put('AZ1333',key,{1:label,8:label,2:table[:2],3:table[2:],4:code,30:kind}, {1:(x+240)//8,2:y//19,22:(x+240)%8,23:y%19,7:x//8,8:y//19,12:x%8,13:y%19,3:30,35:1,52:int(enabled),61:1})
    updates={}
    if text(row,30)=='INPUTE' and kind!='INPUTE':updates['A030']=kind
    if not enabled and str(row['numbers'][52]) not in ['0','0.0']:updates['N052']='0'
    if updates:
     plan=beans.definition('AZ1333');locked=beans.read(plan,key,q);beans.write(plan,key,updates,beans.version(locked),q)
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
    for i,c in enumerate(editable(table),1):
     if table=='AZ1033' and c['code']=='A001':continue # Header already edits the description.
     label=c['label']+' ['+c['code']+']'
     control(sid,i,table,c['code'],label,(i-1)%2*550,start+(i-1)//2*44,not ((table in ['AZ1333','AZ1633'] and c['code'] in ['N090','N091','N092','N093','N094','N095','N096']) or (table=='AZ1333' and c['code'] in ['N012','N013','N022','N023','N032','N033'])))
   # Ordinary child forms expose every editable property using the shared renderer.
   for table,sid,title in [('AZ1333',FIELDS,'Field details'),('AZ1633',OBJECTS,'Object details')]:
    editor=table+'WEBMET'
    put('AZ1039',editor,{1:title,15:'WEBMET',39:'Z'},{1:3,15:1,16:1,22:1140,23:900})
    put('AZ1033',editor,{1:title})
    for i,code in enumerate(['C000','C001','C002','C003'],1):control(editor,i,table,code,code,0,(i-1)*38,False)
    for i,c in enumerate(editable(table),5):
     code=c['code'];enabled=code not in ['N090','N091','N092','N093','N094','N095','N096'] and not (table=='AZ1333' and code in ['N012','N013','N022','N023','N032','N033'])
     control(editor,i,table,code,c['label']+' ['+code+']',(i-5)%2*550,170+(i-5)//2*44,enabled)
    key=sid.ljust(12)+'001000';plan=beans.definition('AZ1633');row=beans.read(plan,key,q)
    if not str(beans.value(row,plan['fields']['A014']) or '').strip():beans.write(plan,key,{'A014':'WEBMET'},beans.version(row),q)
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
