import sys,json,collections,csv
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
rows=query('SELECT r.key_text,r.strings FROM legacy_records r JOIN c5_numeric_issues i ON i.source_id=r.source_id AND i.key_hash=r.key_hash WHERE i.field_id=%s AND (i.ignored_reason IS NULL OR i.ignored_reason="transient_screen_object") ORDER BY r.key_text',('AZ1036A003',))
groups=collections.defaultdict(list)
for row in rows:
 row=m.unpack(row);s=row['strings'];groups[s[2].strip()+s[3].strip()].append({'javaClass':row['key_text'].strip(),'frame':s[4].strip(),'browser':s[7].strip()})
items=[{'table':t,'status':'Confirmed deleted' if t=='M54023' else 'Confirmed transient object; no physical table expected' if t=='MF4999' else 'Keep: workflo data exists; edit screen never built','classCount':len(v),'entries':v} for t,v in sorted(groups.items())]
out=Path('outputs');(out/'missing-java-class-tables.json').write_text(json.dumps(items,indent=2))
lines=['# Missing table definitions referenced by Java Class entries','',f'{len(items)} distinct table IDs referenced by {len(rows)} Java Class entries. Missing from imported AZ1001 metadata; All listed persistent IDs are confirmed in use in workflo; MF4999 is transient. Other entries from the original review were removed with recovery copies.','','| Table ID | Java Class entries | Status |','|---|---|---|']
for x in items:lines.append('| '+x['table']+' | '+', '.join(e['javaClass'] for e in x['entries'])+' | '+x['status']+' |')
(out/'missing-java-class-tables.md').write_text('\n'.join(lines)+'\n')
with (out/'missing-java-class-tables.txt').open('w') as f:
 f.write(f'{len(items)} missing table IDs / {len(rows)} Java Class entries\nPersistent IDs: confirmed keep-list for workflo; toolbar edit-screen targets were never built. Missing imported metadata is unresolved; do not infer deleted tables. MF4999: transient object; no physical table expected.\n\n')
 for x in items:f.write(x['table']+(' [confirmed deleted]' if x['table']=='M54023' else ' [transient object; no physical table expected]' if x['table']=='MF4999' else '')+'\n'+''.join('  '+e['javaClass']+'\n' for e in x['entries']))
print(json.dumps({'tableCount':len(items),'classEntries':len(rows),'tables':[x['table'] for x in items]}))
