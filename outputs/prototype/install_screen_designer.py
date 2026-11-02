"""Register the visual screen browser/menu using existing SQL catalogs."""
import copy,json
from erp import metadata as m
from erp.db import connect
from register_native import Registrar

def install():
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   r=Registrar(q,['AZ1018','AZ1318']);key='AZ1039VISUAL'
   if not m.records('AZ1018',keys=[key]):
    originals=m.records('AZ1018',keys=['AZ1039MASTER']) or m.records('AZ1018',prefix='AZ1039')
    header=copy.deepcopy(originals[0]);old=header['key_text'];header['key_text']=key;header['strings'][0]=key;header['strings'][1]='Screen containers';header['strings'][22]='Z';r.put('AZ1018',header)
    for column in m.records('AZ1318',prefix=old.ljust(12)):
     column=copy.deepcopy(column);column['key_text']=key+column['key_text'][12:];column['strings'][0]=column['key_text'];r.put('AZ1318',column)
   r.finish()
   for node,kind,title in [('APP:DESIGN','page','Design and administration'),('APP:DESIGNOPEN','menu','Design and administration'),('APP:SCREENADMIN','browser','Screen containers')]:
    q.execute('INSERT IGNORE INTO app_menu_nodes(node_id,node_kind,title,source_system,local_override,active) VALUES(%s,%s,%s,\'app\',TRUE,TRUE)',(node,kind,title))
   q.execute("UPDATE app_menu_nodes SET required_group='Z',local_override=TRUE WHERE node_id='APP:DESIGN'")
   q.execute("UPDATE app_menu_nodes SET parent_id='APP:ROOT',target_menu_id='APP:DESIGN',sort_order=99,required_group='Z',local_override=TRUE,active=TRUE WHERE node_id='APP:DESIGNOPEN'")
   q.execute("UPDATE app_menu_nodes SET parent_id='APP:DESIGN',title='Menu data',sort_order=1,local_override=TRUE WHERE node_id='APP:MENUADMIN'")
   q.execute("UPDATE app_menu_nodes SET parent_id='APP:DESIGN',sort_order=2,browser_module='AZ',browser_table=1039,browser_id='VISUAL',parameters=%s,required_group='Z',local_override=TRUE,active=TRUE WHERE node_id='APP:SCREENADMIN' AND node_kind<>'caller'",(json.dumps({'editor':'screen-container'}),))
   db.commit()
  except BaseException:db.rollback();raise
 print(json.dumps({'browser':'AZ1039VISUAL','menu':'APP:DESIGN','schemaChanges':[]}))
if __name__=='__main__':install()
