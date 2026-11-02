"""Register class-backed menu callers and migrate editor shortcuts off browser columns."""
import json
from erp import metadata as m,native,dictionary_schema as ds,sql_storage
from erp.db import connect
from erp.interpretation import field_record
from erp.menu_callers import CALLERS,MODULE
from register_native import Registrar
LINKS={'APP:MENUDESIGN':'WEB:MENU:EDIT','APP:SCREENADMIN':'WEB:SCREEN:CATALOG','APP:TABLEDESIGN':'WEB:LAYOUT:CATALOG'}
def install():
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1002','AZ1036','AZ1333'])
   old=m.records('AZ1002',keys=['AZ1790A019'])
   if old and old[0]['strings'][3].strip()!='caller_class':raise ValueError('AZ1790A019 is already in use.')
   if not old:
    row=field_record('AZ1790','A019','caller_class','Caller class',60,'VARCHAR',flag=False);row['strings'][16]='VARCHAR';row['strings'][17:19]=['AZ','1036'];row['strings'][34]='Destination';reg.put('AZ1002',row)
   q.execute("INSERT IGNORE INTO sql_dictionary_choices VALUES('AZ1790A002',6,'caller')")
   for key,spec in CALLERS.items():
    old=next((r for r in m.records('AZ1036') if r['key_text'].strip()==key),None)
    if old:
     if old['strings'][15].strip()!=MODULE or old['strings'][16].strip()!=spec['method']:raise ValueError('Class is already registered for another implementation: '+key)
    else:
     row=reg.record('AZ1036',key.ljust(60));row['strings'][1]=spec['title'];row['strings'][15]=MODULE;row['strings'][16]=spec['method'];reg.put('AZ1036',row)
   # Expose the native field in the ordinary menu record editor too.
   key='AZ1790MASTER025000'
   if not m.records('AZ1333',keys=[key]):
    row=reg.record('AZ1333',key);row['strings'][1]='Caller class';row['strings'][2:5]=['AZ','1790','A019'];row['strings'][8]='Caller class';row['strings'][30]='INPUTE';row['numbers'][1]='0';row['numbers'][2]='12';row['numbers'][3]='60';row['numbers'][52]='1';reg.put('AZ1333',row)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 ds.invalidate();native.invalidate();sql_storage.refresh()
 # Standard metadata-driven SQL reconciliation adds the nullable native column.
 plan=ds.plan('AZ1790')
 if plan['blocked']:raise ValueError(str(plan['blocked']))
 with connect() as db,db.cursor() as q:
  for statement in plan['steps']:q.execute(statement)
 ds.invalidate();native.invalidate()
 with connect() as db,db.cursor() as q:
  for node,key in LINKS.items():
   q.execute('SELECT parameters FROM app_menu_nodes WHERE node_id=%s',[node]);row=q.fetchone()
   if not row:continue
   params=json.loads(row['parameters'] or '{}');params.pop('editor',None)
   q.execute("UPDATE app_menu_nodes SET node_kind='caller',caller_class=%s,browser_module=NULL,browser_table=NULL,browser_id=NULL,container_module=NULL,container_table=NULL,container_id=NULL,target_menu_id=NULL,requested_target=%s,parameters=%s,local_override=TRUE WHERE node_id=%s",[key,key,json.dumps(params),node])
  q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 m.CACHE.clear();ds.invalidate();native.invalidate()
 return {'links':LINKS,'field':'AZ1790A019','schemaChanges':len(plan['steps'])}
if __name__=='__main__':print(json.dumps(install(),indent=2))
