import sys,json,re,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
fields=m.records('AZ1002');tables=m.records('AZ1001');sources=query('SELECT id,path,table_id,row_count,status FROM sources WHERE status="complete"');by={}
for f in fields:by.setdefault(f['key_text'][:6],[]).append(f)
own={t:[f for f in fs if f['key_text'][6:7]=='C' and f['strings'][2].strip()=='C5' and ''.join(x.strip() for x in f['strings'][17:19]) in ['',t]] for t,fs in by.items()}
active={s['table_id'] for s in sources if s['row_count']};activeown={t:fs for t,fs in own.items() if fs and t in active}
print(json.dumps({'activeC5Tables':len(activeown),'activeRowsAllNamespaces':sum(s['row_count'] for s in sources if s['table_id'] in activeown),'multipleOwnIdentity':[(t,len(fs)) for t,fs in own.items() if len(fs)>1],'sourcesWithC5':len([s for s in sources if s['table_id'] in activeown]),'example':[{'table':t,'field':fs[0]['key_text'],'name':fs[0]['strings'][3].strip()} for t,fs in list(activeown.items())[:8]]}))
open('work/c5-preflight.json','w').write(json.dumps({'fields':fields,'tables':tables,'sources':sources},default=str))
