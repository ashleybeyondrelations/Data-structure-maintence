import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
r={x['key_text']:x for x in m.records('AZ1312',prefix='AP3089MASTER')};blank=r['AP3089MASTER  '];clone=r['AP3089MASTER10']
print('CLONE_DIFF',json.dumps({a:[{'slot':i,'blank':v,'clone10':clone[a][i] if i<len(clone[a]) else None} for i,v in enumerate(blank[a]) if i>=len(clone[a]) or v!=clone[a][i]] for a in ['strings','numbers']}))
for table in ['AA9004','AZ1311','M34008']:
 rows=query('SELECT path,schema_json FROM sources WHERE table_id=%s',(table,));print(table,json.dumps(rows,default=str))
