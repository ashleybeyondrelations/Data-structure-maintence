"""Register toolbar tab metadata and the shared Studio tools through native SQL."""
import json
from erp import metadata as m,dictionary_schema as ds,native,sql_storage
from erp.db import connect
from erp.interpretation import field_record
from erp.toolbar_tabs import FIELD,SHARED_TOOLBAR
from erp.browser_tools import ACTIONS
from register_native import Registrar

def install():
 from install_browser_tools import install_classes as classes
 classes()
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1002']);old=m.records('AZ1002',keys=[FIELD])
   if old and old[0]['strings'][3].strip()!='toolTab':raise ValueError(FIELD+' is already in use.')
   if not old:
    row=field_record('AZ1312','A090','toolTab','Tool tab',16,'VARCHAR',flag=False);row['strings'][12]='TOOLBAR';reg.put('AZ1002',row)
   # Normal SQL attributes/default, alongside the ordinary AZ1002 field definition.
   q.execute("INSERT IGNORE INTO sql_dictionary_fields(`field_id`,`ordinal_position`,`nullable`,`default_kind`,`default_value`,`extra`,`charset`,`collation`,`read_only`,`sensitive`,`browse`,`blank_is_null`,`unsigned`,`converted`) SELECT %s,COALESCE((SELECT MAX(f.ordinal_position) FROM sql_dictionary_fields f WHERE LEFT(f.field_id,6)='AZ1312'),0)+1,1,'literal','TOOLBAR','',t.charset,t.collation,0,0,0,0,0,0 FROM sql_dictionary_tables t WHERE t.table_id='AZ1312'",[FIELD])
   for index,value in enumerate(['TOOLBAR','STUDIO'],1):q.execute('INSERT IGNORE INTO sql_dictionary_choices(field_id,ordinal_position,scalar_value) VALUES(%s,%s,%s)',[FIELD,index,value])
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 ds.invalidate();sql_storage.invalidate();native.invalidate();m.CACHE.clear()
 plan=ds.plan('AZ1312')
 if plan['blocked']:raise ValueError(str(plan['blocked']))
 with connect() as db,db.cursor() as q:
  for statement in plan['steps']:q.execute(statement)
 ds.invalidate();sql_storage.invalidate();sql_storage.refresh();native.invalidate();m.CACHE.clear()
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1312','AZ1333']);spec=ds.definition('AZ1312')
   # Assign every pre-existing tool; preserve explicitly edited tab values on rerun.
   q.execute('UPDATE '+native.ident(spec['sqlName'])+" SET toolTab='TOOLBAR' WHERE toolTab IS NULL OR TRIM(toolTab)='' ")
   for i,(class_id,action) in enumerate(ACTIONS.items(),1):
    key=SHARED_TOOLBAR+str(i).zfill(2);found=m.records('AZ1312',keys=[key])
    if found:
     row=found[0]
     if row['strings'][9].strip()!=class_id:raise ValueError('Shared tool identity is already in use: '+key)
    else:
     row=reg.record('AZ1312',key);row['strings'][1]=row['strings'][2]='Delete selected' if action['operation']=='delete' else 'Clone record';row['strings'][4]='Z';row['strings'][9]=class_id;row['numbers'][0]=str(i)
    if len(row['strings'])<=90:row['strings'].extend(['']*(91-len(row['strings'])))
    row['strings'][90]='STUDIO';reg.put('AZ1312',row,replace=bool(found))
   # Expose the category on the standard metadata-defined tool edit forms.
   for sid in ['AZ1312TABCTL','AZ1312ADMINS']:
    existing=m.records('AZ1333',prefix=sid.ljust(12))
    if any(r['strings'][2:5]==['AZ','1312','A090'] for r in existing):continue
    ordinal=max([int(r['key_text'][12:]) for r in existing]+[0])+100
    row=reg.record('AZ1333',sid.ljust(12)+str(ordinal).zfill(6));row['strings'][1]=row['strings'][8]='Tool tab';row['strings'][2:5]=['AZ','1312','A090'];row['strings'][25]='TOOLBAR';row['strings'][30]='INPUTE'
    if len(row['strings'])<=90:row['strings'].extend(['']*(91-len(row['strings'])))
    row['strings'][90]='TOOLBAR appears in ordinary browser actions. STUDIO appears in shared Studio browser tools; Java browser filtering is pending.'
    row['numbers'][1]='30';row['numbers'][2]=str(int(max([float(r['numbers'][2] or 0) for r in existing]+[0]))+3);row['numbers'][3]='16';row['numbers'][52]='1';row['numbers'][61]='1';row['numbers'][7]='0';row['numbers'][8]=row['numbers'][2];reg.put('AZ1333',row)
   for row in m.records('AZ1333',prefix='AZ1312MASTER'):
    if row['strings'][2:5]==['AZ','1312','A090'] and not float(row['numbers'][55] or 0):row['numbers'][55]='1';reg.put('AZ1333',row,replace=True)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();ds.invalidate();sql_storage.invalidate();native.invalidate()
 return {'field':FIELD,'column':'toolTab','sharedToolbar':SHARED_TOOLBAR,'schemaChanges':len(plan['steps'])}
if __name__=='__main__':print(json.dumps(install(),indent=2))
