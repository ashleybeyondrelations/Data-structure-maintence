"""Register backend method metadata and wire field-description focus-lost calls."""
import json
from erp import metadata as m,native,dictionary_schema as ds,sql_storage
from erp.db import connect
from erp.interpretation import field_record
from register_native import Registrar
CLASS='VALIDATE_FIELD_META'
FIELDS=[('A090','backendPath','Backend code path',160),('A091','backendMethod','Backend method',60)]
def invalidate():m.CACHE.clear();ds.invalidate();native.invalidate();sql_storage.refresh()
def install():
 from widen_call_parameters import install as widen_parameters
 widened=widen_parameters()
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1002'])
  for code,name,title,width in FIELDS:
   existing=m.records('AZ1002',keys=['AZ1036'+code])
   if existing and existing[0]['strings'][3].strip()!=name:raise ValueError('Dictionary field already occupied: '+code)
   if not existing:
    row=field_record('AZ1036',code,name,title,width,'VARCHAR',flag=False);row['strings'][16]='VARCHAR';row['strings'][34]='Backend';row['strings'][0]=row['key_text'];reg.put('AZ1002',row)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 invalidate();plan=ds.plan('AZ1036')
 if plan['blocked']:raise ValueError(str(plan['blocked']))
 with connect() as db,db.cursor() as q:
  for statement in plan['steps']:q.execute(statement)
 invalidate();updated=[];enabled=[]
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1036','AZ1333'])
  old=m.records('AZ1036',keys=[CLASS.ljust(60)]);row=old[0] if old else reg.record('AZ1036',CLASS.ljust(60));row['strings'].extend(['']*max(0,92-len(row['strings'])));row['strings'][0]=row['key_text'];row['strings'][1]='Validate field metadata';row['strings'][90:92]=['backend_methods.field_metadata.FieldMetadata','validateFieldMeta'];reg.put('AZ1036',row,replace=bool(old))
  for row in m.records('AZ1333'):
   s=row['strings'];binding=''.join(v.strip() for v in s[2:5])
   if binding=='AZ1002A001' and not float(row['numbers'][55] or 0):
    if s[44].strip() not in ['',CLASS]:raise ValueError('Description already has an after class: '+row['key_text'])
    s[44]=CLASS;s[32]='call("'+CLASS+'", azField)';reg.put('AZ1333',row,replace=True);updated.append(row['key_text'])
   elif binding=='AZ1002A003' and not float(row['numbers'][55] or 0):
    row['numbers'][52]='1';reg.put('AZ1333',row,replace=True);enabled.append(row['key_text'])
   elif binding in ['AZ1333A031','AZ1333A032','AZ1333A045']:
    from erp.details_properties import help_content
    spec=ds.definition('AZ1333');column=next(c for c in spec['columns'] if c['code']==binding[6:]);s[90]=help_content('AZ1333',column);reg.put('AZ1333',row,replace=True)
  # Backend path/method are ordinary editable class-screen fields, including Details properties.
  for sm in m.records('AZ1033',prefix='AZ1036'):
   if sm['key_text'][6:].strip() not in ['MASTER','CREATE','ADMINS']:continue
   existing_controls=m.records('AZ1333',prefix=sm['key_text']);base_row=max([float(r['numbers'][2] or 0) for r in existing_controls if r['key_text'][12:14]!='98']+[0])+2
   for i,(code,name,title,width) in enumerate(FIELDS):
    key=sm['key_text']+'98'+str(i).zfill(2)+'00';old=m.records('AZ1333',keys=[key])
    if old:
     row=old[0];row['numbers'][2]=str(base_row+i*2);reg.put('AZ1333',row,replace=True);continue
    row=reg.record('AZ1333',key);row['strings'][0]=key;row['strings'][1]=title;row['strings'][2:5]=['AZ','1036',code];row['strings'][8]=title;row['strings'][30]='INPUTE';row['strings'][90]='Trusted Python implementation under backend_methods. Missing files/methods are ignored; no code generation is required.';row['numbers'][1]='2';row['numbers'][2]=str(base_row+i*2);row['numbers'][3]='60';row['numbers'][52]='1';reg.put('AZ1333',row)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 invalidate();return {'widenedParameters':widened,'class':CLASS,'path':'backend_methods.field_metadata.FieldMetadata','method':'validateFieldMeta','descriptionControls':updated,'sqlNameControlsEnabled':enabled}
if __name__=='__main__':print(json.dumps(install(),indent=2))
