import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,query_adapters as q,native
native.begin_request();version=m.epoch();headers={r['key_text']:r for r in m.records('AZ1018')};results=[]
for row in m.records('MF4317'):
 browser=''.join(v.strip() for v in row['strings'][2:5]);entry={'key':row['key_text'],'title':row['strings'][1].strip(),'browser':browser}
 try:
  if browser not in headers:raise ValueError('Missing browser header')
  q.plan(row,headers[browser],version=version);entry['supported']=True
 except ValueError as error:entry.update(supported=False,reason=str(error))
 results.append(entry)
Path('outputs/production-query-adapter-coverage.json').write_text(json.dumps(results,indent=2))
print(json.dumps({'supported':sum(r['supported'] for r in results),'definitions':len(results),'blocked':collections.Counter(r['reason'] for r in results if not r['supported'])},indent=2))
