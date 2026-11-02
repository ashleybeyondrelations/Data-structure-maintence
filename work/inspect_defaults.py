import sys,collections,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
rows=m.records('AZ1333');defs={r['key_text']:r for r in m.records('AZ1002')};groups=collections.defaultdict(collections.Counter);examples={}
for r in rows:
 s=r['strings'];key=''.join(v.strip() for v in s[2:5]);d=defs.get(key);name=d['strings'][3] if d else ''
 if m.sensitive({'name':name,'label':s[8] or s[1]}):continue
 for slot,kind in [(45,'java'),(25,'legacy')]:
  expr=s[slot].strip()
  if expr:groups[kind][expr]+=1;examples.setdefault((kind,expr),r['key_text'])
for kind,counts in groups.items():
 print(kind,'total',sum(counts.values()),'unique',len(counts))
 for expr,count in counts.most_common(70):print(count,repr(expr),examples[kind,expr])
