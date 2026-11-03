"""Move Table Definition controls to the shared header; Columns is first."""
import copy,json
from erp import metadata as m,schema_authoring
from erp.db import connect
from register_native import Registrar

def install():
 source=m.records('AZ1333',prefix='AZ1001SDEFIN');header='AZ1001SIDENT'
 if len(source)!=8:raise ValueError('Expected the eight schema-authoring Definition controls.')
 containers=[r for r in m.records('AZ1039',prefix='AZ1001') if r['strings'][15].strip()=='SIDENT']
 template=next(r for r in m.records('AZ1439',prefix='AZ1001MASTER') if ''.join(v.strip() for v in r['strings'][11:14])=='AZ1002TABMEN')
 moved=[]
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1333','AZ1033','AZ1439','AZ1039'])
  for i,original in enumerate(source):
   key=header+str(10000+i*1000).zfill(6);old=m.records('AZ1333',keys=[key]);row=copy.deepcopy(old[0] if old else original)
   if old and row['strings'][4].strip()!=original['strings'][4].strip():raise ValueError('Occupied header control: '+key)
   row['key_text']=key;row['strings'][0]=key;n=row['numbers'];x=(i%2)*600;y=57+(i//2)*38
   for slot,value in {1:(x+240)/8,2:y/19,7:x/8,8:y/19,55:0,90:x+240,91:y,92:x,93:y,96:1}.items():n[slot]=str(int(value))
   reg.put('AZ1333',row,replace=bool(old));moved.append(key)
   original['numbers'][55]='1';reg.put('AZ1333',original,replace=True)
  row=m.records('AZ1033',keys=[header])[0];row['strings'][1]='Table definition';row['numbers'][17]='210';reg.put('AZ1033',row,replace=True)
  for container in containers:
   cid=container['key_text'];tabs=m.records('AZ1439',prefix=cid)
   columns=next((r for r in tabs if ''.join(v.strip() for v in r['strings'][11:14])=='AZ1002TABMEN'),None)
   if columns is None:
    key=cid+'001100'
    if m.records('AZ1439',keys=[key]):raise ValueError('Occupied Columns tab: '+key)
    columns=copy.deepcopy(template);columns['key_text']=key;columns['strings'][0]=key;tabs.append(columns)
   for tab in tabs:
    target=''.join(v.strip() for v in tab['strings'][11:14])
    if target=='AZ1001SDEFIN':tab['numbers'][44]='1'
    if tab is columns:tab['strings'][1]='Columns';tab['strings'][2]='Columns';tab['numbers'][44]='0';tab['numbers'][0]='0'
    elif not float(tab['numbers'][44] or 0):tab['numbers'][0]=str(max(1,float(tab['numbers'][0] or 0)))
    reg.put('AZ1439',tab,replace=tab is not columns or m.records('AZ1439',keys=[tab['key_text']])!=[])
   container['numbers'][3]='0' # AZ1039 Is Close on Save: keep table setup open.
   container['numbers'][1]=str(sum(not float(r['numbers'][44] or 0) for r in tabs));reg.put('AZ1039',container,replace=True)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 schema_authoring.invalidate();return {'header':header,'controls':moved,'containers':[r['key_text'] for r in containers],'firstTab':'Columns','closeOnSave':False}
if __name__=='__main__':print(json.dumps(install(),indent=2))
