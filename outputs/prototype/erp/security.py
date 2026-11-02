"""Read-only port of Global.checkSecurity / checkGroupedSecurity for frame tabs.

Java can create default security records during a check. The web policy uses the
same effective defaults without writing permission data while authorizing.
"""
from threading import RLock
from . import metadata as m
from .auth import allowed
from .layout import number

CACHE={};LOCK=RLock()
def catalog():
 epoch=m.epoch()
 with LOCK:
  if epoch in CACHE:return CACHE[epoch]
 result={t:m.records(t) for t in ['AA9086','HR7315','MF4000']}
 with LOCK:
  CACHE.clear();CACHE[epoch]=result
 return result

def check(user,table,keys,default='',records=None,grouped=False,members=()):
 keys=[str(k).strip().upper() for k in keys]
 matching=[]
 for row in records or []:
  s=row['strings']
  if s[10].strip()+s[11].strip()!=table:continue
  if [s[3+i].strip().upper() for i in range(len(keys))]==keys:matching.append(row)
 if not matching:return allowed(user.get('group',''),default) if default else True
 memberships={r['key_text'][:int(float(r.get('_groupWidth',1)))].strip() for r in members if r['strings'][2].strip().upper()==user.get('username','').upper()}
 for r in matching:
  required=r['strings'][9].strip() or 'A';exact=bool(number(r,1));groups=[user.get('group','')]+(list(memberships) if grouped else [])
  if any(g==required or not exact and g>required for g in groups if g):return True
 return False

def tabs(frame,user,data=None):
 if not frame.get('enforceSecurity'):return {p['id']:{'view':True,'edit':True} for p in frame['panels']}
 data=catalog() if data is None else data
 settings=next((r for r in data['MF4000'] if r['key_text'].strip()==user.get('settingsId','MASTER')),None)
 grouped=bool(settings and number(settings,82));result={}
 for p in frame['panels']:
  identity=p['id'];policy_identity=frame.get('securitySourceFrameId',frame['id']).ljust(12)+identity[12:];keys=[policy_identity[:2],policy_identity[2:6],policy_identity[6:12].strip(),policy_identity[12:].strip()]
  result[identity]={mode:check(user,'AZ1439',keys+[operation],records=data['AA9086'],grouped=grouped,members=data['HR7315']) for mode,operation in [('view','TabView'),('edit','TabEdit')]}
 return result
