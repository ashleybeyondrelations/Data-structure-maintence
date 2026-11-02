import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import query
plan=json.load(open('outputs/browser-column-cleanup-plan.json'));hashes=[bytes.fromhex(r['keyHash']) for r in plan['records']];marks=','.join(['%s']*len(hashes))
print('Referencing source',query('SELECT id,path,table_id FROM sources WHERE id=%s',(333,)))
for column in ['browserColumnIdFrom','browserColumnIdThrough']:
 sql='SELECT c.__legacy_key child,p.__legacy_key target FROM c5_numeric_333 c JOIN c5_numeric_208 p ON c.moduleId=p.moduleId AND c.tableId=p.tableId AND c.browserId=p.browserId AND c.`'+column+'`=p.browserColumnId WHERE p.__legacy_hash IN ('+marks+')'
 print(column,query(sql,hashes))
