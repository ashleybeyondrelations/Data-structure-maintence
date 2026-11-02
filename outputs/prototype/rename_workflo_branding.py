"""Correct the ERP display name while preserving Java class and route identities."""
from erp.db import connect

def rename():
 with connect() as db,db.cursor() as q:
  q.execute('UPDATE app_menu_nodes SET title=%s WHERE node_id IN (%s,%s) AND title=%s',['Workflo','JAVA:entry','JAVA:Workflow3','Workflow'])
  changed=q.rowcount
  q.execute('SELECT node_id,title FROM app_menu_nodes WHERE node_id IN (%s,%s) ORDER BY node_id',['JAVA:entry','JAVA:Workflow3'])
  return {'changed':changed,'menus':q.fetchall()}
if __name__=='__main__':
 import json
 print(json.dumps(rename(),indent=2))
