import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import embedded as e,frames,metadata as m
from erp.auth import profile
from erp.db import query
user=profile(query("SELECT * FROM web_accounts WHERE username='PET010'")[0]);frame=frames.definition('AZ1039MASTER')
print('SCROLLS',[(s['id'],s.get('embeddedBrowsers')) for s in frame['screens'].values() if s.get('embeddedBrowsers')])
for parent in ['AA9001MASTER','AA9002MASTER']:
 try:
  result=e.rows(frame,user,{'object':'AZ1439TABMEN001100','key':parent})
  print('RESULT',parent,result['total'],result['scope'],[(r['key'],r['cells'][:3]) for r in result['rows']],[(a['id'],a['reason']) for a in result['route']['frameActions']])
 except Exception as ex:print(type(ex).__name__,str(ex));raise
