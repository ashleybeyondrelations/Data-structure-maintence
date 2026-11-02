import sys
sys.path.insert(0,'outputs/prototype')
from erp import frames,metadata as m
from erp.auth import profile
from erp.db import query
u=profile(query("SELECT * FROM web_accounts WHERE username='PET010'")[0])
for sid in ['AA9011MASTER','AA9002MASTER','AA9030MASTER','AZ1002MASTER']:
 try:
  f=frames.definition(sid);r=frames.run(f,u,event='new');print('FRAME',sid,'APPLIED',r['defaultsApplied'],'WARN',[(w['code'],w.get('field')) for w in r['warnings'] if 'default' in w['code']])
  for s in f['screens'].values():
   for field in s['fields']:
    if field['id'] in r['defaultsApplied']:print(field['id'],field['label'],field['default'],r['values'].get(field['key']))
 except Exception as ex:print('ERROR',sid,type(ex).__name__,str(ex));raise
