import sys
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
wanted={'Global.username','Global.getNow()','"HRC"','1','"NEW"'}
rows=[r for r in m.records('AZ1333') if r['strings'][45].strip() in wanted and float(r['numbers'][52] or 0) and not float(r['numbers'][55] or 0) and not float(r['numbers'][25] or 0)]
for r in rows[:30]:print(r['key_text'],r['strings'][8].strip(),r['strings'][45].strip(),'force',r['numbers'][57])
