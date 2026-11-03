"""Expose foreign-key metadata in its own tab without resetting other layouts."""
import copy,json
from erp import metadata as m,schema_authoring
from erp.db import connect
from register_native import Registrar
CODES=['A017','A018','A015','A020','A021','A022','A023']
def install():
 source='AZ1002SBEHAV';target='AZ1002SFORGN'
 controls=m.records('AZ1333',prefix=source)
 containers=[r for r in m.records('AZ1039',prefix='AZ1002') if r['strings'][15].strip()=='SIDENT']
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1033','AZ1333','AZ1439','AZ1039'])
  screen=copy.deepcopy(m.records('AZ1033',keys=[source])[0]);screen['key_text']=target;screen['strings'][0]=target;screen['strings'][1]='Foreign key'
  reg.put('AZ1033',screen,replace=bool(m.records('AZ1033',keys=[target])))
  for i,code in enumerate(CODES):
   original=next(r for r in controls if r['strings'][4].strip()==code)
   row=copy.deepcopy(original);key=target+str((i+1)*1000).zfill(6);row['key_text']=key;row['strings'][0]=key
   x=(i%2)*600;y=(i//2)*57+19
   for slot,value in {1:(x+240)//8,2:y//19,7:x//8,8:y//19,55:0,90:x+240,91:y,92:x,93:y,96:1}.items():row['numbers'][slot]=str(value)
   row['strings'][90]=('Local field ID providing parent key segment '+str(CODES.index(code)-2)+'. The lookup requires every preceding target key and limits results to those values.' if code.startswith('A02') else {'A017':'Module containing the foreign table.','A018':'Foreign table; the field links to its final C-key segment.','A015':'Browser used to look up the foreign key. Parent key values restrict the returned records.'}[code])
   reg.put('AZ1333',row,replace=bool(m.records('AZ1333',keys=[key])))
   original['numbers'][55]='1';reg.put('AZ1333',original,replace=True)
  remaining=[r for r in controls if r['strings'][4].strip() not in CODES and not float(r['numbers'][55] or 0)]
  for i,row in enumerate(remaining):
   x=(i%2)*600;y=(i//2)*57+19
   for slot,value in {1:(x+240)//8,2:y//19,7:x//8,8:y//19,90:x+240,91:y,92:x,93:y,96:1}.items():row['numbers'][slot]=str(value)
   reg.put('AZ1333',row,replace=True)
  behavior=m.records('AZ1033',keys=[source])[0];behavior['strings'][1]='Behavior';reg.put('AZ1033',behavior,replace=True)
  for container in containers:
   tabs=m.records('AZ1439',prefix=container['key_text']);existing=next((r for r in tabs if ''.join(v.strip() for v in r['strings'][11:14])==target),None)
   if not existing:
    template=next(r for r in tabs if ''.join(v.strip() for v in r['strings'][11:14])==source)
    row=copy.deepcopy(template);key=container['key_text']+'919000'
    if m.records('AZ1439',keys=[key]):raise ValueError('Occupied foreign-key tab: '+key)
    row['key_text']=key;row['strings'][0]=key;row['strings'][13]='SFORGN';tabs.append(row)
   else:row=existing
   row['strings'][1]=row['strings'][2]='Foreign key';row['numbers'][0]='1';row['numbers'][44]='0'
   reg.put('AZ1439',row,replace=bool(existing))
   for tab in tabs:
    sid=''.join(v.strip() for v in tab['strings'][11:14])
    if sid==source:tab['strings'][1]=tab['strings'][2]='Behavior'
    if sid not in [target,'AZ1002SDEFIN'] and not existing:tab['numbers'][0]=str(float(tab['numbers'][0] or 0)+1)
    if tab is not row:reg.put('AZ1439',tab,replace=True)
   container['numbers'][1]=str(sum(not float(t['numbers'][44] or 0) for t in tabs));reg.put('AZ1039',container,replace=True)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 schema_authoring.invalidate();return {'tab':target,'containers':[r['key_text'] for r in containers],'fields':CODES}
if __name__=='__main__':print(json.dumps(install(),indent=2))
