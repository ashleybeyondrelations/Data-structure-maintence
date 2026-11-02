"""Add a metadata-defined child lookup tab to the Parent test container."""
from erp import metadata as m,frames,native
from erp.db import connect
from register_native import Registrar

PARENT='AZ1791MASTER';CONTENT='AZ1791CHILDS';LOOKUP='AZ1792CHILDS';OBJECT=CONTENT+'001000';TAB=PARENT+'001000'

def install():
 if not native.definition('AZ1791') or not native.definition('AZ1792'):raise ValueError('Install the Parent/Child test tables first.')
 added=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1033','AZ1439','AZ1633','AZ1003','AZ1004','AZ1303'])
   def put(table,key,strings=None,numbers=None):
    if m.records(table,keys=[key]):return
    r=reg.record(table,key);r['strings'][0]=key
    for i,v in (strings or {}).items():r['strings'][i]=v
    for i,v in (numbers or {}).items():r['numbers'][i]=str(v)
    reg.put(table,r);added.append(table+':'+key)
   put('AZ1033',CONTENT,{1:'Children'})
   put('AZ1004',LOOKUP,{1:'Children by parent',2:'N001',3:'C000',11:'Z'})
   put('AZ1003',LOOKUP,{1:'Children',4:'CHILDS'})
   spec=native.definition('AZ1792');by={c['name']:c for c in spec['columns']}
   for i,(name,width) in enumerate([('child_id',8),('parent_id',8),('sample_code',20),('name',30),('quantity',10),('active',7)],1):
    c=by[name];put('AZ1303',LOOKUP+str(i*1000).zfill(6),{1:c['label'],2:c['code'],3:c['label'],8:'AZ',9:'1792'},{4:width,7:width,19:2 if name=='quantity' else 0})
   put('AZ1633',OBJECT,{1:'Children',3:'Children',10:'AZ',11:'1792',12:'CHILDS',14:spec['editor']},{0:0,1:105,2:0,3:18,5:1})
   put('AZ1439',TAB,{1:'Children',2:'Children',11:'AZ',12:'1791',13:'CHILDS'},{0:1,7:13})
   changes=reg.finish();db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
 return {'parent':PARENT,'tab':TAB,'content':CONTENT,'lookup':LOOKUP,'object':OBJECT,'added':added,'sourceTransitions':changes}

if __name__=='__main__':
 import json
 print(json.dumps(install(),indent=2))
