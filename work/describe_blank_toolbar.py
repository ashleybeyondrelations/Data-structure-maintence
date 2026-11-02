import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
rows=m.records('AZ1312',prefix='AP3089MASTER')
for r in rows:
 if not r['key_text'][12:].strip():
  print(json.dumps({'key':r['key_text'],'strings':{str(i):v.strip() for i,v in enumerate(r['strings']) if v.strip()},'numbers':{str(i):v for i,v in enumerate(r['numbers']) if str(v) not in ['','0']}},indent=2))
for r in m.records('AZ1001',keys=['AP3089']):print('TABLE',r['strings'][1].strip())
