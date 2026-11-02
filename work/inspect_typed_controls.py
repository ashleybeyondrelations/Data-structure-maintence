import sys,collections,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for t in ['AZ1002','AZ1333','AZ1028','AZ1601','AZ1069']:
 if t in ['AZ1002','AZ1333']:continue
 print(t,[(r['key_text'].strip(),{i:s.strip() for i,s in enumerate(r['strings']) if s.strip()},r['numbers'][:10]) for r in m.records(t)[:12]])
defs={r['key_text']:r for r in m.records('AZ1002')};samples=collections.defaultdict(list);counts=collections.Counter()
for r in m.records('AZ1333'):
 s=r['strings'];d=defs.get(''.join(x.strip() for x in s[2:5]));ds=d['strings'] if d else ['']*63;c=s[30].strip() or ds[29].strip()
 if c not in ['INPUTN','INPUTD','INPUTX','RADIOB','LISTBN','STATIC','ACTION','INPUTB']:continue
 counts[(c,ds[2].strip(),ds[16].strip())]+=1
 if len(samples[c])<4:samples[c].append({'id':r['key_text'],'key':d['key_text'] if d else '', 'label':s[8].strip() or s[1].strip(),'screenStrings':{i:s[i].strip() for i in [7,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,43,44,45,46,47,48,67] if i<len(s) and s[i].strip()},'dictStrings':{i:ds[i].strip() for i in [2,7,12,16,17,18,29,30,31,32,33,34,35,36] if ds[i].strip()},'dictNumbers':d['numbers'][:16] if d else [],'screenNumbers':r['numbers'][20:50]})
print('COUNTS',counts);print('SAMPLES',json.dumps(samples,indent=2))
