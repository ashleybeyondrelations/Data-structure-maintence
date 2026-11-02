import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
for t in ['M24022','M24020','AA9022','AR2014','MF4033','MF4051']:
 print('TABLE',t)
 print(json.dumps(query('SELECT id,path,row_count,status FROM sources WHERE table_id IN (%s,%s) ORDER BY row_count DESC',(t,t+'J'))))
 for d in m.records('AZ1002',prefix=t):
  if d['key_text'][6:7]=='C':print(json.dumps({'field':d['key_text'],'kind':d['strings'][2].strip(),'sql':d['strings'][3].strip(),'start':d['numbers'][3],'length':d['numbers'][4]}))
 src=m.source(t)
 if src:print(json.dumps(query('SELECT key_text,description FROM legacy_records WHERE source_id=%s ORDER BY key_text LIMIT 8',(src['id'],))))
