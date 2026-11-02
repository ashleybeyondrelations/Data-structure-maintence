import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import dictionary_schema as d
mapped={r['sqlName'] for t in d.data()['tableRows'] for r in [d.definition(t)]}
all=query('SELECT TABLE_NAME,TABLE_TYPE,TABLE_ROWS,DATA_LENGTH+INDEX_LENGTH bytes FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME')
other=[r for r in all if r['TABLE_NAME'] not in mapped]
open('outputs/archive-inventory-before.json','w').write(json.dumps({'mappedTables':len(mapped),'objects':all,'unmappedObjects':other},indent=2,default=str))
groups=collections.Counter()
for r in other:
 name=r['TABLE_NAME'];group='_sql_prior_*' if name.startswith('_sql_prior_') else 'c5_numeric_[id]' if __import__('re').fullmatch('c5_numeric_[0-9]+',name) else 'c5_data_[id]' if __import__('re').fullmatch('c5_data_[0-9]+',name) else name
 groups[group]+=1
print(json.dumps(dict(groups),indent=2));print('unmapped',len(other),'bytes',sum(r['bytes'] or 0 for r in other))
print('external constraints',json.dumps(query("SELECT TABLE_NAME,CONSTRAINT_NAME,REFERENCED_TABLE_SCHEMA,REFERENCED_TABLE_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME IS NOT NULL AND REFERENCED_TABLE_SCHEMA<>DATABASE()")))
