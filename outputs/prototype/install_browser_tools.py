"""Idempotent shared browser-tool class registration; no new business schema."""
import json
from erp import metadata as m
from erp.db import connect
from erp.browser_tools import ACTIONS,MODULE
from register_native import Registrar

def install_classes():
 added=[]
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1036'])
  try:
   for key,spec in ACTIONS.items():
    old=m.records('AZ1036',keys=[key.ljust(60)])
    if old:
     if old[0]['strings'][15].strip()!=MODULE or old[0]['strings'][16].strip()!=spec['method']:raise ValueError('Class identity already has another implementation: '+key)
     continue
    row=reg.record('AZ1036',key.ljust(60));row['strings'][0]=row['key_text'];row['strings'][1]='Delete selected browser records' if spec['operation']=='delete' else 'Clone browser record';row['strings'][15]=MODULE;row['strings'][16]=spec['method'];reg.put('AZ1036',row);added.append(key)
   reg.finish();db.commit()
  except BaseException:db.rollback();raise
 return {'classes':added}
def install():
 from install_toolbar_tabs import install as tabs
 return tabs()

if __name__=='__main__':print(json.dumps(install(),indent=2))
