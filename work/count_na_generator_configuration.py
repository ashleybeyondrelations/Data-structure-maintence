import json,sys
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
p=Path('outputs/na-generator-field-audit.json'); report=json.loads(p.read_text()); counts={}
tables={}
for key,refs in report['fields'].items():
 if not any(h['category']=='read' for h in refs):continue
 table=key[:6]; arr='strings' if key[6]=='A' else 'numbers'; index=int(key[7:])
 if table not in tables:tables[table]=m.records(table)
 records=tables[table]; populated=0
 for record in records:
  values=record.get(arr) or []
  value=values[index] if index<len(values) else None
  if value is not None and str(value).strip() not in ('','0','0.0','null'):populated+=1
 counts[key]={'records':len(records),'nonblankOrNonzero':populated,'method':'metadata.records, including normalized storage reconstruction'}
report['configurationCounts']=counts;p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(counts,indent=2))
