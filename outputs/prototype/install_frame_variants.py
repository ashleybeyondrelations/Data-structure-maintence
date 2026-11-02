"""Register unused AZ1039 slots as mobile frame metadata; preserve existing SQL names."""
import copy,re
from erp import metadata as m,native
from erp.db import connect,query
from register_native import Registrar

def install():
 rows=m.records('AZ1039')
 for arr,slot in [('strings',38),('numbers',38)]:
  dictionary=m.records('AZ1002',keys=['AZ1039'+('A' if arr=='strings' else 'N')+'038'])[0]
  if dictionary['strings'][3].strip() in ['alternateFrameId','isMobile']:continue
  if dictionary['strings'][3].strip() or any((r[arr][slot].strip() if arr=='strings' else float(r[arr][slot] or 0)) for r in rows):raise ValueError('Reserved variant slot already has a meaning or data.')
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1002','AZ1333']);created=[];controls=m.records('AZ1333',prefix='AZ1039MASTER')
  for code,template,name,label in [('A038','A037','alternateFrameId','Alternate frame ID'),('N038','N060','isMobile','Mobile frame')]:
   old=m.records('AZ1002',keys=['AZ1039'+code])[0]
   if old['strings'][3].strip()!=name:
    r=copy.deepcopy(m.records('AZ1002',keys=['AZ1039'+template])[0]);r['key_text']='AZ1039'+code;r['strings'][0]=r['key_text'];r['strings'][1]=label;r['strings'][3]=name
    for i in [9,10,37,46,47,48]:r['strings'][i]=label
    r['strings'][12]='';r['numbers'][9]='0';reg.put('AZ1002',r,replace=True)
   owner='AZ1039MASTER'
   if not any(r['strings'][2].strip()+r['strings'][3].strip()+r['strings'][4].strip()=='AZ1039'+code for r in controls):
    idx=max([int(r['key_text'][12:]) for r in controls if r['key_text'][12:].isdigit()]+[0])+100
    r=reg.record('AZ1333',owner+str(idx).zfill(6));s,n=r['strings'],r['numbers'];s[0]=r['key_text'];s[1]=s[8]=label;s[2:5]=['AZ','1039',code];s[30]='CHECKB' if code.startswith('N') else 'INPUTE';n[52]='1';n[61]='1';n[1]='26';n[7]='2';n[2]=n[8]=str(max([float(c['numbers'][2] or 0) for c in controls]+[0])+2);n[3]='6' if code.startswith('A') else '1';n[35]='1';reg.put('AZ1333',r);created.append(r['key_text']);controls.append(r)
  transitions=reg.finish();db.commit()
 # Names and types are reconciled against native SQL; never recreate projections.
 plan=m.schema_plan('AZ1039')
 if not plan['matches']:raise ValueError('Mobile metadata requires an explicit native SQL schema migration: '+' '.join(plan['blocked']))
 m.CACHE.clear();native.invalidate()
 return {'dictionaryFields':['AZ1039A038','AZ1039N038'],'managementControls':created,'sourceChanges':len(transitions),'schemaChanges':[]}
if __name__=='__main__':print(install())
