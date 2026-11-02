import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import dictionary_schema as d,metadata as m
from erp.db import query
out=[]
for table in ['AZ1033','AZ1333','MF4317']:
 s=d.definition(table);cols={c['code']:c for c in s['columns']};keys=[cols[c] for c in s['primaryKey']];names=[c['name'] for c in keys];where=' OR '.join('`'+n+'` IS NULL' for n in names)
 selected=['HEX(__legacy_hash) digest','__legacy_key']+['`'+n+'`' for n in names]
 if 'A001' in cols:selected+=['`'+cols['A001']['name']+'` description']
 rows=query('SELECT '+','.join(selected)+' FROM `'+s['sqlName']+'` WHERE '+where+' ORDER BY __legacy_key')
 print('\n'+table,s['sqlName'],'keys',[(c['code'],c['name'],c['sqlType'],c['binding']) for c in keys]);print(json.dumps(rows,indent=2,default=str));out.append({'table':table,'specKeys':keys,'rows':rows})
 print('dictionary',[(f['key_text'],f['strings'][2:4],f['strings'][17:24],f['numbers'][2:6]) for f in m.records('AZ1002',prefix=table) if f['key_text'][6]=='C'])
open('outputs/incomplete-key-investigation.json','w').write(json.dumps(out,indent=2,default=str))
