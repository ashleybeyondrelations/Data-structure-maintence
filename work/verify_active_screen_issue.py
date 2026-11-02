import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
r=m.records('AZ1033',keys=['M24041ADMINS'])[0]
print(json.dumps({'screen':r['key_text'],'title':r['strings'][1].strip(),'moduleId3':r['strings'][35].strip(),'tableId3':r['strings'][36].strip(),'exactTargetExists':bool(m.records('AZ1001',keys=['9011'])),'tablesNumbered9011':[{'key':t['key_text'],'title':t['strings'][1].strip()} for t in m.records('AZ1001') if t['key_text'][2:]=='9011']}))
