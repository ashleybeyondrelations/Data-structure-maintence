"""Retain AZ1030 field identities on the temporary-object login and its mobile copy."""
import json,hashlib
from pathlib import Path
from erp import metadata as m,screen_designer as sd,frame_variants
FIELDS={'password':'AZ1030A002','rememberMe':'AZ1030N001'}
def run():
 source={t:m.records(t,prefix='HR7020LOGINS' if t not in ['AZ1033','AZ1333','AZ1633'] else 'HR7020TABSEC') for t in ['AZ1039','AZ1339','AZ1439','AZ1033','AZ1333','AZ1633']}
 before=hashlib.sha256(json.dumps(source,sort_keys=True,default=str).encode()).hexdigest();changed=[]
 for target in dict.fromkeys(['HR7020LOGTMP',frame_variants.select('HR7020LOGTMP','mobile')]):
  doc=sd.document(target);count=0
  for screen in doc['screens'].values():
   for f in screen['fields']:
    b=f.get('temporaryBinding')
    if b and b['object']=='login' and b['property'] in FIELDS:
     expected=FIELDS[b['property']]
     if f['field']!=expected:f['field']=expected;count+=1
  if count:
   sd.save({'username':'DUAL_BINDING_MIGRATION','group':'Z','studio':True},{'document':doc,'base':doc['base']});changed.append({'frame':target,'fields':count})
 after={t:m.records(t,keys=[r['key_text'] for r in rows]) for t,rows in source.items()}
 assert hashlib.sha256(json.dumps(after,sort_keys=True,default=str).encode()).hexdigest()==before,'Original Java LOGINS was modified'
 report={'sourceUnchanged':True,'frames':['HR7020LOGTMP',frame_variants.select('HR7020LOGTMP','mobile')],'fields':FIELDS,'changed':changed,'webStorage':'session temporary objects','javaIdentity':'AZ1030 dictionary references'}
 Path('outputs/dual-login-bindings.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(report))
if __name__=='__main__':run()
