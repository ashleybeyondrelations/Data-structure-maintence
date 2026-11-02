"""Expose existing browser/lookup catalogs through a visual editor; no schema additions."""
import json
from erp.db import connect

def install():
 with connect() as db,db.cursor() as q:
  q.execute("INSERT IGNORE INTO app_menu_nodes(node_id,parent_id,node_kind,title,sort_order,browser_module,browser_table,browser_id,required_group,parameters,source_system,local_override,active) VALUES('APP:TABLEDESIGN','APP:DESIGN','browser','Browser & lookup designer',3,'AZ',1790,'MASTER','Z',%s,'app',TRUE,TRUE)",[json.dumps({'editor':'table-layout'})])
 return {'menu':'APP:TABLEDESIGN','schemaChanges':[]}
if __name__=='__main__':print(json.dumps(install()))
