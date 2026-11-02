import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp.db import query
for table in ['M14012','MF4007','MF4024','AA9008','AZ1733']:
 r=query('SELECT r.raw_record,r.strings,r.numbers,r.key_text FROM sources s JOIN legacy_records r ON r.source_id=s.id WHERE s.table_id=%s LIMIT 1',(table,))[0];raw=r['raw_record'];parts=raw.split(b'\x0a');strings=json.loads(r['strings']) if isinstance(r['strings'],str) else r['strings'];numbers=json.loads(r['numbers']) if isinstance(r['numbers'],str) else r['numbers']
 print(table,'bytes',len(raw),'parts',len(parts),'stringcount',len(strings) if isinstance(strings,list) else None,'numericcount',len(numbers) if isinstance(numbers,list) else None,'tailhex',raw[-100:].hex(),'lastparts',[(len(p),p[:8].hex()) for p in parts[-8:]])
