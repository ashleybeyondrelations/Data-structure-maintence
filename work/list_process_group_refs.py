import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
from migrate_c5 import target
fields={d['key_text']:d for d in m.records('AZ1002') if target(d)=='M24022'}
tables={d['key_text']:d['strings'][1].strip() for d in m.records('AZ1001')}
result=[]
for table in sorted({f[:6] for f in fields}):
 fs=[f for f in fields if f[:6]==table];counts=query('SELECT field_id,COUNT(*) flags FROM c5_numeric_issues WHERE ignored_reason IS NULL AND field_id IN ('+','.join(['%s']*len(fs))+') GROUP BY field_id',fs)
 if not counts:continue
 sources=query('SELECT id,path,row_count FROM sources WHERE table_id=%s',(table,))
 count=query('SELECT COUNT(*) n FROM (SELECT source_id,key_hash FROM c5_numeric_issues WHERE ignored_reason IS NULL AND field_id IN ('+','.join(['%s']*len(fs))+') GROUP BY source_id,key_hash) x',fs)[0]['n']
 result.append({'table':table,'label':tables.get(table,''),'records':sum(s['row_count'] for s in sources),'affectedRecords':count,'flags':sum(c['flags'] for c in counts),'fields':[{'id':c['field_id'],'name':fields[c['field_id']]['strings'][3].strip(),'flags':c['flags']} for c in counts],'sources':sources})
print(json.dumps(result,indent=2))
open('outputs/missing-process-group-references.json','w').write(json.dumps(result,indent=2))
