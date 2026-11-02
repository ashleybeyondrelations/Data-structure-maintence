import sys,json,collections,re
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from migrate_c5 import keydefs,owner,tuplekey,code
rs=m.records('AZ1002');by=collections.defaultdict(list)
for d in rs:by[d['key_text'][:6]].append(d)
registry=query('SELECT * FROM c5_migration_sources');summary=collections.Counter();bad=[];duplicates=[]
for row in registry:
 fs=by[row['table_id']];own=owner(row['table_id'],fs)
 if not own:continue
 kd=keydefs(fs);single=len(kd)==1;summary['singleTables' if single else 'childTables']+=1;summary['singleRows' if single else 'childRows']+=row['row_count']
 if single:continue
 own_index=next(i for i,d in enumerate(kd) if code(d)==code(own));seen=set()
 for r in query(f"SELECT __legacy_key FROM `{row['backing_table']}`"):
  parts=list(tuplekey(r['__legacy_key'],fs));v=parts[own_index]
  if not re.fullmatch(r'[+-]?\d+',v):bad.append({'source':row['source_id'],'field':own['key_text'],'value':v});continue
  parts[own_index]=int(v);key=tuple(parts)
  if key in seen:duplicates.append({'source':row['source_id'],'field':own['key_text']})
  seen.add(key)
print(json.dumps({'summary':dict(summary),'nonnumeric':len(bad),'duplicates':len(duplicates),'nonnumericExamples':bad[:8]}));open('work/child-key-audit.json','w').write(json.dumps({'summary':dict(summary),'nonnumeric':bad,'duplicates':duplicates},indent=2))
