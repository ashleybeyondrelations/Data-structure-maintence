"""Add guidance to the existing Design workspace page using its menu metadata."""
import json
from erp.db import connect
DESCRIPTION='Design the data, views and screens your application uses. Start with a table or go directly to the part you want to maintain.'
GUIDANCE=[
 {'title':'Tables','description':'Create a table, set up its keys and add fields. Save before updating its SQL schema.','route':'APP:MAIN:AZ1001'},
 {'title':'Browsers','description':'Choose the columns and actions used to browse records. Use Visual editor for the layout.','route':'APP:MAIN:AZ1018'},
 {'title':'Lookups','description':'Choose what people see when they search for a related record.','route':'APP:MAIN:AZ1003'},
 {'title':'Screen containers','description':'Organize tabs and buttons, then open the GUI editor to arrange a screen.','route':'APP:MAIN:AZ1039'}]
SECTIONS=[
 {'title':'Tables and fields','routes':['AZ1001','AZ1002','AZ1004','AZ1504','AZ1005','AZ1505']},
 {'title':'Browsers and lookups','routes':['AZ1018','AZ1318','AZ1918','AZ1003','AZ1303']},
 {'title':'Screens','routes':['AZ1039','AZ1033','AZ1439','AZ1333','AZ1633','AZ1339']},
 {'title':'Toolbars and calls','routes':['AZ1012','AZ1312','AZ1036']},
 {'title':'Production browsers','routes':['MF4017','MF4317']}]
for section in SECTIONS:section['routes']=['APP:MAIN:'+route for route in section['routes']]
def install():
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT parameters FROM app_menu_nodes WHERE node_id=%s FOR UPDATE',['APP:MAIN']);row=q.fetchone()
   if not row:raise ValueError('Design workspace menu is missing.')
   old=json.loads(row['parameters']) if isinstance(row['parameters'],str) else row['parameters'] or {}
   if not isinstance(old,dict):raise ValueError('Unexpected menu parameters; preserve them for review.')
   for k,v in [('description',DESCRIPTION),('guidance',GUIDANCE),('sections',SECTIONS)]:
    if k in old and old[k]!=v:raise ValueError('Existing '+k+' is different; preserve it for review.')
   updated={**old,'description':DESCRIPTION,'guidance':GUIDANCE,'sections':SECTIONS}
   if updated!=old:q.execute('UPDATE app_menu_nodes SET parameters=%s WHERE node_id=%s',[json.dumps(updated),'APP:MAIN']);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
   db.commit()
  except BaseException:db.rollback();raise
 return {'menu':'APP:MAIN','priorParameters':old,'parameters':updated}
if __name__=='__main__':print(json.dumps(install(),indent=2))
