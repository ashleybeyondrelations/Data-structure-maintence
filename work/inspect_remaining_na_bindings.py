import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.browser_columns import references
D={d['key_text']:d for d in m.records('AZ1002') if d['strings'][1].strip()=='N/A'};refs=collections.defaultdict(list)
for table in ['AZ1333','AZ1318','AZ1303','AZ1304','AZ1004','AZ1305','AZ1005']:
 for r in m.records(table):
  s=r['strings'];owner=r['key_text'][:6];targets=[]
  if table=='AZ1333':targets=[s[2].strip()+s[3].strip()+s[4].strip()]
  elif table=='AZ1318':targets=[x['table']+x['field'] for x in references(r) if x['field']]
  else:
   # Conservative local code references; inspect exact catalog layout before deleting.
   targets=[owner+v.strip() for v in s[1:] if __import__('re').fullmatch('[ANCX][0-9]{3}',v.strip())]
  for key in set(targets)&D.keys():refs[key].append({'table':table,'record':r['key_text'],'label':s[1].strip(),'ignored':bool(float(r['numbers'][55] or 0)) if table=='AZ1333' and len(r['numbers'])>55 else None})
summary={'candidates':len(D),'referencedFields':len(refs),'referenceCounts':collections.Counter(x['table'] for rs in refs.values() for x in rs),'refs':refs,'named':[{'field':k,'name':d['strings'][3].strip()} for k,d in D.items() if d['strings'][3].strip()]}
open('work/remaining-na-bindings.json','w').write(json.dumps(summary,indent=2));print({k:v for k,v in summary.items() if k not in ['refs','named']});print('bindings sample',list(refs.items())[:14]);print('named',summary['named'][:8])
