"""Replace Table Print Preview actions with the registered Add Field call."""
import json
from erp import metadata as m,frames,native,beans
from erp.db import connect
from register_native import Registrar
CLASS='DATA_MAINTENANCE:ADD_FIELD'
def install():
 changed=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1036','AZ1339']);rows=m.records('AZ1036',keys=[CLASS.ljust(60)]);row=rows[0] if rows else reg.record('AZ1036',CLASS.ljust(60))
   for i,v in {1:'Add Field',90:'backend_methods.data_maintenance.dataMaintenance',91:'addField'}.items():row['strings'][i]=v
   reg.put('AZ1036',row,replace=bool(rows))
   for row in m.records('AZ1339',prefix='AZ1001'):
    if row['strings'][14].strip()!='PREVIEW' and row['strings'][2].strip().replace('&','').lower()!='print preview' and row['strings'][20].strip()!=CLASS:continue
    for i,v in {1:'Add Field',2:'Add Field',13:'',14:'',20:CLASS,21:'call("'+CLASS+'", azTable)'}.items():row['strings'][i]=v
    row['numbers'][10]='0';row['numbers'][11]='0';reg.put('AZ1339',row,replace=True);changed.append(row['key_text'])
   if not changed:raise ValueError('No Table Print Preview / Add Field action exists.')
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();frames.CACHE.clear();beans.CACHE.clear();native.invalidate()
 return {'class':CLASS,'buttons':changed}
if __name__=='__main__':print(json.dumps(install(),indent=2))
