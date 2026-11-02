import sys,collections,re,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.screen_links import implementation_target
count=collections.Counter();examples=[]
for r in m.records('AZ1039'):
 value=r['strings'][6].strip()
 if not value:count['already_default']+=1;continue
 target=implementation_target(r['key_text'],value)
 if target['kind']=='java_implementation_symbol':count['custom_symbol']+=1;examples.append({'container':r['key_text'],'symbol':value})
 elif target['id']==r['key_text'].strip():count['redundant_self']+=1
 else:count['implementation_alias']+=1
print(json.dumps({'counts':count,'customSymbols':examples[:8]},indent=2))
