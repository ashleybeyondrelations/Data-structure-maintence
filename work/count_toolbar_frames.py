import sys,collections,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
classes={r['key_text'].strip():r for r in m.records('AZ1036')};n=collections.Counter();examples=[]
for r in m.records('AZ1312'):
 s=r['strings'];c=classes.get(s[9].strip())
 if c and c['strings'][4].strip():
  n['frameActions']+=1;n['create' if float(r['numbers'][8] or 0) else 'edit']+=1
  if len(examples)<5:examples.append({'tool':r['key_text'],'label':s[2].strip(),'class':s[9].strip(),'target':''.join(v.strip() for v in c['strings'][2:5])})
print(json.dumps({'counts':n,'examples':examples}))
