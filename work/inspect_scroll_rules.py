import sys,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for t in ['AZ1004','AZ1504','AZ1505']:
 print('DICTIONARY',t)
 for r in m.records('AZ1002',prefix=t):
  if r['key_text'][6:7]=='A' or t!='AZ1004':print(r['key_text'],r['strings'][1].strip())
for t,pre in [('AZ1504','AA9501MASTER'),('AZ1504','MF4051SCROLL'),('AZ1504','AZ1439MASTER'),('AZ1004','AZ1439MASTER'),('AZ1003','AZ1439MASTER')]:
 for r in m.records(t,prefix=pre):print('RULE',t,r['key_text'],{i:v.strip() for i,v in enumerate(r['strings']) if v.strip()},r['numbers'][:10])
for r in m.records('AZ1633'):
 if float(r['numbers'][5] or 0) and r['strings'][10].strip()=='AZ' and r['strings'][11].strip() in ['1439','1318','1333','1002']:print('SCROLL',r['key_text'],r['strings'][10:15])
for r in m.records('AZ1002',prefix='AZ1439'):
 if r['key_text'][6:7]=='C':print('KEY',r['key_text'],[r['strings'][i].strip() for i in [1,2,3,17,18,20,21,22,23]],r['numbers'][:6])
