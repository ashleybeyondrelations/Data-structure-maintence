"""Replace the legacy table wizard launch with a registered selected-table SQL call."""
import json
from erp import metadata as m,dictionary_schema as ds,native,sql_storage
from erp.db import connect
from register_native import Registrar
CLASS='DATA_MAINTENANCE:UPDATE_TABLE_SCHEMA'
PATH='backend_methods.data_maintenance.dataMaintenance'
TOOLS=['AZ1001JAVAED02','AZ1001MASTER02']
def install():
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1036','AZ1312'])
  old=m.records('AZ1036',keys=[CLASS.ljust(60)])
  row=old[0] if old else reg.record('AZ1036',CLASS.ljust(60));row['strings'].extend(['']*max(0,92-len(row['strings'])))
  if old and row['strings'][90].strip() not in ['',PATH]:raise ValueError('Schema maintenance class ID already has another implementation.')
  row['strings'][0]=row['key_text'];row['strings'][1]='Update selected table SQL schema';row['strings'][90:92]=[PATH,'updateTableSchema'];reg.put('AZ1036',row,replace=bool(old))
  for key in TOOLS:
   rows=m.records('AZ1312',keys=[key])
   if not rows:raise ValueError('Missing table wizard tool: '+key)
   row=rows[0];s=row['strings']
   if s[3].strip() not in ['AZTW1001',''] or s[9].strip() not in ['',CLASS]:raise ValueError('Table tool has an unexpected target: '+key)
   s[0]=key;s[1]='Update table schema';s[2]='Update schema';s[3]='';s[9]=CLASS;s[17]='call("'+CLASS+'", azTable)';row['numbers'][8]=row['numbers'][9]='0';reg.put('AZ1312',row,replace=True)
   q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key=%s',[key]);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key=%s',[key])
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 m.CACHE.clear();ds.invalidate();native.invalidate();sql_storage.refresh()
 return {'class':CLASS,'path':PATH,'method':'updateTableSchema','tools':TOOLS}
if __name__=='__main__':print(json.dumps(install(),indent=2))
