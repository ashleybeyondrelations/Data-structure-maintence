import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
rs=m.records('AZ1002'); c5=[r for r in rs if r['strings'][2].strip()=='C5'];keys=[r for r in c5 if r['key_text'][6:7]=='C'];tables=sorted(set(r['key_text'][:6] for r in keys))
result={'c5Fields':len(c5),'c5KeyFields':len(keys),'tables':tables,'keys':[{'key':r['key_text'],'sql':r['strings'][3].strip(),'label':r['strings'][1].strip(),'type':r['strings'][16].strip(),'numbers':r['numbers'][:8],'related':r['strings'][17:24]} for r in keys]}
print(json.dumps(result,indent=2));open('work/c5-audit.json','w').write(json.dumps(result,indent=2))
