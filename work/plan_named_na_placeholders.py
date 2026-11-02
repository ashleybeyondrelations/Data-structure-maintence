import json,sys
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
original=json.load(open('outputs/na-field-cleanup-plan.json'));first=json.load(open('outputs/na-field-cleanup.json'));defs={d['key_text']:d for d in m.records('AZ1002')};keys=[]
for key,review in original['retained'].items():
 if review['reasons']!=['has_explicit_SQL_name']:continue
 d=defs[key]
 assert key[6]=='X' and d['strings'][1].strip()=='N/A' and d['strings'][3].strip()=='notUsed'
 assert m.slot(key,d) is None
 assert not any(d['strings'][i].strip() for i in [12,17,20,21,22,23,24,58])
 keys.append(key)
retained={k:v for k,v in original['retained'].items() if k not in keys}
plan={'candidateCount':len(original['retained']),'remove':sorted(keys),'allowedNamedUnused':sorted(keys),'retained':retained,'sourceSnapshot':query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id'),'dictionaryEpoch':m.epoch(),'policy':'Additional N/A virtual X placeholders explicitly called notUsed, with no storage binding, source/metadata references, declared formula/default or data. Full audit evidence comes from na-field-cleanup-plan.json.','parentPlanSha256':first['planSha256']}
Path('outputs/na-named-placeholder-plan.json').write_text(json.dumps(plan,indent=2)+'\n');print('Additional verified virtual placeholders',len(keys))
