"""Install only Bridge's class-backed menu entry. Workspace content never uses SQL."""
import json
from erp import metadata as m,native
from erp.db import connect
from erp.menu_callers import MODULE
from register_native import Registrar
CLASS='WEB:BRIDGE:OPEN'
def install():
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   if not m.records('AZ1036',keys=[CLASS.ljust(60)]):
    reg=Registrar(q,['AZ1036']);r=reg.record('AZ1036',CLASS.ljust(60));r['strings'][0]=r['key_text'];r['strings'][1]='Shared Bridge workspace';r['strings'][15]=MODULE;r['strings'][16]='bridgeOpen';reg.put('AZ1036',r);reg.finish()
   else:
    r=m.records('AZ1036',keys=[CLASS.ljust(60)])[0]
    if r['strings'][15].strip()!=MODULE or r['strings'][16].strip()!='bridgeOpen':raise ValueError('Bridge class ID already belongs to another implementation.')
   q.execute("SELECT node_kind,caller_class FROM app_menu_nodes WHERE node_id='APP:BRIDGE'");old=q.fetchone()
   if old and (old['node_kind']!='caller' or old['caller_class']!=CLASS):raise ValueError('Bridge menu ID is already used.')
   if not old:q.execute("INSERT INTO app_menu_nodes(node_id,parent_id,node_kind,title,sort_order,required_group,parameters,source_system,local_override,active,caller_class,requested_target) VALUES('APP:BRIDGE','APP:DESIGN','caller','Bridge',5,'Z','{}','app',TRUE,TRUE,%s,%s)",[CLASS,CLASS])
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();native.invalidate()
 return {'menu':'APP:BRIDGE','class':CLASS,'contentStorage':'private file snapshots and memory; no content tables'}
if __name__=='__main__':print(json.dumps(install(),indent=2))
