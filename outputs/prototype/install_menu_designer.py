"""Idempotent visual menu editor registration in the existing managed menu table."""
import json
from erp.db import connect

def install():
 with connect() as db,db.cursor() as q:
  q.execute("INSERT IGNORE INTO app_menu_nodes(node_id,parent_id,node_kind,title,sort_order,browser_module,browser_table,browser_id,required_group,parameters,source_system,local_override,active) VALUES('APP:MENUDESIGN','APP:DESIGN','browser','Menu page designer',0,'AZ',1790,'MASTER','Z',%s,'app',TRUE,TRUE)",[json.dumps({'editor':'menu-page'})])
 return {'menu':'APP:MENUDESIGN','metadataTable':'AZ1790','schemaChanges':[]}
if __name__=='__main__':print(json.dumps(install()))
