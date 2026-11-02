"""Explicitly select the Tables production listing from Java's two-call handler."""
import json
from pathlib import Path
from erp import metadata as m
from erp.db import connect
NODE='JAVA:AdministrationMenu:btnAdsyTables'
def repair():
 header=m.records('AZ1018',keys=['MF4317ATABLE'])
 if not header:raise ValueError('The MF4317ATABLE browser is missing.')
 index=header[0]['strings'][4].strip()
 if not index or not m.records('AZ1004',keys=['MF4317'+index]):raise ValueError('The Tables index is missing.')
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT * FROM app_menu_nodes WHERE node_id=%s FOR UPDATE',[NODE]);before=q.fetchone()
   if not before:raise ValueError('The Tables menu entry is missing.')
   parameters=json.loads(before['parameters']) if isinstance(before['parameters'],str) else before['parameters'] or {};parameters.pop('productionReference',None);parameters['queryIndex']=index
   values={'node_kind':'browser','browser_module':'MF','browser_table':4317,'browser_id':'ATABLE','requested_target':'MF4317ATABLE','disabled_reason':None,'target_menu_id':None,'container_module':None,'container_table':None,'container_id':None,'parameters':json.dumps(parameters),'local_override':1}
   changed={k:v for k,v in values.items() if (json.loads(v)!=json.loads(before[k]) if k=='parameters' else before[k]!=v)}
   if changed:q.execute('UPDATE app_menu_nodes SET '+','.join('`'+k+'`=%s' for k in changed)+' WHERE node_id=%s',[*changed.values(),NODE])
   db.commit()
  except BaseException:db.rollback();raise
 return {'node':NODE,'destination':'MF4317ATABLE','queryIndex':index,'changed':list(changed),'before':before,'parameters':parameters,'reason':'Java handler launches MF4317ATABLE and AZ1001JAVA01. The requested web action selects only the production-item listing, retaining metadata index filters.'}
if __name__=='__main__':
 r=repair();Path('validation/workflow-tables-link.json').write_text(json.dumps(r,indent=2,default=str)+'\n');print(json.dumps({k:v for k,v in r.items() if k!='before'},indent=2))
