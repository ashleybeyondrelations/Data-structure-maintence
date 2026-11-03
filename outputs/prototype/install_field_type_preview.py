"""Read-only session SQL type preview in the metadata-defined Field header."""
import json
from erp import metadata as m,temporary_objects as temp,schema_authoring
from erp.db import connect
from register_native import Registrar
KEY='AZ1002SIDENT099000'
def install():
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1333','AZ1033'])
  old=m.records('AZ1333',keys=[KEY]);row=old[0] if old else reg.record('AZ1333',KEY)
  if old and old[0]['strings'][1].strip()!='Inferred SQL type':raise ValueError('Preview control identity occupied')
  s=row['strings'];n=row['numbers'];s[0]=KEY
  for i,v in {1:'Inferred SQL type',8:'Inferred SQL type',30:'INPUTE',90:'SQL column type inferred from the current field type, explicit SQL override, maximum length and precision. Invalid means those values do not form a supported SQL declaration. This preview is temporary and is not saved to the field record.'}.items():s[i]=v
  for i,v in {1:30,2:3,3:36,7:0,8:3,15:0,25:0,35:1,52:0,55:0,61:1,90:240,91:57,92:0,93:57,96:1}.items():n[i]=str(v)
  reg.put('AZ1333',row,replace=bool(old))
  header=m.records('AZ1033',keys=['AZ1002SIDENT'])[0];header['numbers'][17]=str(max(100,int(float(header['numbers'][17] or 0))));reg.put('AZ1033',header,replace=True)
  temp.bind(q,KEY,{'object':'fieldSchemaPreview','property':'sqlType','type':'string','sensitive':False,'default':'invalid'})
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 schema_authoring.invalidate();return {'control':KEY,'storage':'temporary','readOnly':True}
if __name__=='__main__':print(json.dumps(install()))
