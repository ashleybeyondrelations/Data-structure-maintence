"""Idempotently attach orphan AZ1033 panels to new AZ1039 containers."""
import copy,json
from pathlib import Path
from erp import metadata as m
from erp.db import connect
from register_native import Registrar

def install():
 containers=m.records('AZ1039');used={r['key_text'] for r in containers};panels=m.records('AZ1033');refs={r['key_text'][:6]+r['strings'][15].strip() for r in containers if r['strings'][15].strip()}
 refs.update(''.join(x.strip() for x in r['strings'][11:14]) for r in m.records('AZ1439'))
 templates={}
 for r in sorted(containers,key=lambda r:not r['key_text'].endswith('MASTER')):templates.setdefault(r['key_text'][:6],r)
 links=[]
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1039'])
  for panel in panels:
   pid=panel['key_text']
   if pid in refs:continue
   cid=pid
   if cid in used:
    i=1
    while pid[:6]+'W'+str(i).zfill(5) in used:i+=1
    cid=pid[:6]+'W'+str(i).zfill(5)
   template=templates.get(pid[:6]);r=copy.deepcopy(template) if template else reg.record('AZ1039',cid)
   r['key_text']=cid;r['strings'][0]=cid;r['strings'][1]=panel['strings'][1];r['strings'][15]=pid[6:]
   # Carry security/display settings only; no inherited Java implementation or tabs.
   if template:r['strings'][6]='';r['numbers'][1]='0';r['numbers'][15]='0'
   reg.put('AZ1039',r);used.add(cid);refs.add(pid);links.append({'frame':cid,'panel':pid,'securitySource':template['key_text'] if template else None})
  changes=reg.finish()
  if changes:q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  db.commit()
 report=Path('work/panel-container-links.json')
 if links:report.write_text(json.dumps({'links':links,'sourceTransitions':changes},indent=2)+'\n')
 print(json.dumps({'createdContainers':len(links),'report':str(report)}))
if __name__=='__main__':install()
