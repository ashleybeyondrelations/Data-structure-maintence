import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for field in ['MF4279C000','AZ1311C000']:
 print('FIELD',field)
 for table,key in [('AZ1002',field),('AZ1001',field[:6])]:
  for r in m.records(table,keys=[key]):
   s=r['strings'];print(json.dumps({'record':key,'description':s[1].strip(),'sqlName':s[3].strip(),'strings':{str(i):v.strip() for i,v in enumerate(s) if v.strip()}},indent=2))
 for r in m.records('AZ1033',prefix=field[:6]):
  print('SCREEN',r['key_text'],r['strings'][1].strip())
