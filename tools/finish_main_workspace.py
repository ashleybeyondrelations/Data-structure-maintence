"""Finalize labels/help and tab counts only on the new, manifest-owned MAIN data."""
import json,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,frames,native
from erp.db import connect
from register_native import Registrar
from install_main_workspace import TITLES
notes=json.loads((ROOT/'outputs/prototype/erp/main_workspace_properties.json').read_text());owned=set()
for name in ['main-workspace-installed.json','main-workspace-extension.json','main-workspace-browserall.json']:owned.update(json.loads((ROOT/'validation'/name).read_text())['added'])
changes=[]
with connect() as db,db.cursor() as q:
 db.begin()
 try:
  reg=Registrar(q,['AZ1333','AZ1039']);dictionary={r['key_text']:r for r in m.records('AZ1002')}
  for row in m.records('AZ1333'):
   key=row['key_text'];s=row['strings'];field=''.join(v.strip() for v in s[2:5])
   if 'AZ1333:'+key not in owned or field not in notes:continue
   s[8]=dictionary[field]['strings'][1].strip()+' (Java)';s[90]=notes[field];reg.put('AZ1333',row,replace=True);changes.append({'record':key,'field':field,'change':'Java label and hover help'})
  for t in TITLES:
   cid=t+'MAIN';frame=m.records('AZ1039',keys=[cid])[0]
   assert 'AZ1039:'+cid in owned
   count=len(m.records('AZ1439',prefix=cid))
   if float(frame['numbers'][1] or 0)!=count or float(frame['numbers'][23] or 0)!=480:
    frame['numbers'][1]=str(count);frame['numbers'][23]='480';reg.put('AZ1039',frame,replace=True);changes.append({'record':cid,'change':'tab count / compact preferred height','tabCount':count,'height':480})
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 except BaseException:db.rollback();raise
(ROOT/'validation/main-workspace-finalize.json').write_text(json.dumps({'changes':changes,'scope':'Only MAIN records created by this checkpoint; no original records.'},indent=2)+'\n')
print(json.dumps({'changedNewRecords':len(changes),'javaOnlyLabels':len(notes)}));m.CACHE.clear();native.invalidate()
