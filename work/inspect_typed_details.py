import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for r in m.records('AZ1002',prefix='AZ1002'):
 if r['key_text'][6:] in ['A033','A034','A035','N005','N006','N007','N008','N009','N010','N011','N012','N013','N016']:print(r['key_text'],r['strings'][1].strip())
for r in m.records('AZ1028'):
 if r['key_text'].strip() in ['J0','J2','JA','JT','M2','N3','U8','U4','I4','MS','CT']:print('TYPE',r['key_text'].strip(),r['strings'][21].strip(),r['numbers'][:9])
for t in ['AA9011','AA9006','AA9002']:
 src=m.source(t)
 rows=m.query('SELECT key_text,numbers FROM legacy_records WHERE source_id=%s AND numbers IS NOT NULL LIMIT 2',(src['id'],)) if src else []
 for r in rows:print('ROW',t,r['key_text'],json.loads(r['numbers'])[:12])
