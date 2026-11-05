"""Group MAIN using ordinary menu records. Dry-run by default; preserves route IDs."""
import argparse,json
from pathlib import Path
from erp.db import connect

AREAS=[
 ('DATA','Tables and fields','Start with a table, then maintain its fields, indexes and filters. Save definitions before updating SQL schema.', ['AZ1001','AZ1002','AZ1004','AZ1005','AZ1504','AZ1505']),
 ('VIEWS','Browsers and lookups','Choose a browser or lookup, then maintain its columns and actions. Use its Visual editor to arrange the list.', ['AZ1018','AZ1003','AZ1318','AZ1303','AZ1918']),
 ('SCREENS','Screens','Choose a screen container, then maintain its tabs, content, fields and buttons. Use GUI or Details editing for the selected design.', ['AZ1039','AZ1033','AZ1439','AZ1333','AZ1633','AZ1339']),
 ('ACTIONS','Toolbars and calls','Maintain reusable toolbars and the class calls their tools run. Screen-specific buttons are also available from their screen.', ['AZ1012','AZ1312','AZ1036']),
 ('PRODUCTION','Production views','Choose which browser a production item opens and the query and access settings it applies.', ['MF4017','MF4317'])]

def apply(write=False,backup=None):
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');revision=q.fetchone()
   q.execute("SELECT * FROM app_menu_nodes WHERE node_id='APP:MAIN' OR node_id LIKE 'APP:MAIN:%' ORDER BY node_id FOR UPDATE")
   rows=q.fetchall();by={r['node_id']:r for r in rows}
   if by.get('APP:MAIN',{}).get('node_kind')!='page':raise ValueError('Missing MAIN page')
   expected={'APP:MAIN:'+t for _,_,_,tables in AREAS for t in tables}
   for key in expected:
    if by.get(key,{}).get('node_kind')!='browser':raise ValueError('Missing catalog '+key)
   for slug,title,description,tables in AREAS:
    for key,kind in [('APP:MAIN:'+slug,'page'),('APP:MAIN:AREA:'+slug,'menu')]:
     if key in by and by[key]['node_kind']!=kind:raise ValueError('Occupied identity '+key)
   report={'catalogs':len(expected),'areas':[{'id':'APP:MAIN:'+s,'title':t,'catalogs':ts} for s,t,_,ts in AREAS],'applied':write}
   if not write:db.rollback();return report
   if not backup:raise ValueError('A new backup path is required')
   with Path(backup).open('x') as f:json.dump({'revision':revision,'nodes':rows},f,indent=2,default=str)
   for order,(slug,title,description,tables) in enumerate(AREAS,1):
    page='APP:MAIN:'+slug;link='APP:MAIN:AREA:'+slug
    for key,kind,parent in [(page,'page','APP:MAIN'),(link,'menu','APP:MAIN')]:
     if key not in by:
      q.execute("INSERT INTO app_menu_nodes(node_id,parent_id,node_kind,title,sort_order,required_group,parameters,source_system,local_override,active,target_menu_id) VALUES(%s,%s,%s,%s,%s,'Z','{}','app',TRUE,TRUE,%s)",[key,parent,kind,title,order,page if kind=='menu' else None])
    q.execute('UPDATE app_menu_nodes SET title=%s,parameters=%s WHERE node_id=%s',[title,json.dumps({'description':description}),page])
    for i,table in enumerate(tables,1):q.execute('UPDATE app_menu_nodes SET parent_id=%s,sort_order=%s,local_override=TRUE WHERE node_id=%s',[page,i,'APP:MAIN:'+table])
   params=by['APP:MAIN']['parameters'];params=json.loads(params) if isinstance(params,str) else dict(params or {})
   params.pop('guidance',None);params.pop('sections',None)
   params['description']='Choose the part of your application you want to design. Each area contains its definitions and supporting catalogs.'
   q.execute('UPDATE app_menu_nodes SET parameters=%s WHERE node_id=%s',[json.dumps(params),'APP:MAIN'])
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
   return report
  except BaseException:db.rollback();raise

if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--apply',action='store_true');p.add_argument('--backup');args=p.parse_args()
 print(json.dumps(apply(args.apply,args.backup),indent=2))
