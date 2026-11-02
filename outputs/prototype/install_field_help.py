"""Register per-screen-field plain-text help through the standard SQL dictionary."""
from erp import metadata as m,dictionary_schema as ds,native,sql_storage
from erp.db import connect
from erp.interpretation import field_record
from register_native import Registrar

def install():
 with connect() as db,db.cursor() as q:
  reg=Registrar(q,['AZ1002']);old=m.records('AZ1002',keys=['AZ1333A090'])
  if old and old[0]['strings'][3].strip()!='webHelpContent':raise ValueError('AZ1333A090 is already in use.')
  if not old:
   row=field_record('AZ1333','A090','webHelpContent','Help content',4000,'VARCHAR',flag=False);row['strings'][16]='TEXT';row['strings'][29]='INPUTB';reg.put('AZ1002',row)
  reg.finish()
 ds.invalidate();native.invalidate();sql_storage.refresh();plan=ds.plan('AZ1333')
 if plan['blocked']:raise ValueError(str(plan['blocked']))
 with connect() as db,db.cursor() as q:
  for statement in plan['steps']:q.execute(statement)
 ds.invalidate();sql_storage.invalidate();sql_storage.refresh();native.invalidate();m.CACHE.clear()
 from install_screen_metadata_editor import install as editors
 editors()
 return {'field':'AZ1333A090','sqlColumn':'webHelpContent','schemaChanges':len(plan['steps'])}
if __name__=='__main__':
 import json
 print(json.dumps(install(),indent=2))
