import sys
sys.path.insert(0,'outputs/prototype')
from erp import embedded as e,frames
from erp.auth import profile
from erp.db import query
user=profile(query("SELECT * FROM web_accounts WHERE username='PET010'")[0]);frame=frames.definition('AZ1001MASTER')
for screen in frame['screens'].values():
 for item in screen.get('embeddedBrowsers',[]):
  if item['table']!='AZ1002':continue
  body={'key':'AZ1039','object':item['id']}
  try:
   first=e.rows(frame,user,body);second=e.rows(frame,user,{**body,'offset':25});print('PAGING',item['id'],first['total'],len(first['rows']),len(second['rows']),len(set(r['key'] for r in first['rows'])&set(r['key'] for r in second['rows'])))
  except e.Unavailable as ex:print('GUARDED',str(ex))
