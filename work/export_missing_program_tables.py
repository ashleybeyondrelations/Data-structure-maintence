import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
rows=query('SELECT r.key_text,r.strings,i.legacy_value FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL ORDER BY r.key_text',('AZ1009A011',))
groups=collections.defaultdict(list)
for row in rows:
 row=m.unpack(row);s=row['strings'];parts=json.loads(row['legacy_value']) if isinstance(row['legacy_value'],str) else row['legacy_value'];table=''.join(str(v).strip() for v in parts)
 groups[table].append({'program':row['key_text'].strip(),'description':s[1].strip()})
items=[{'table':table,'programCount':len(records),'status':'Pending review','programs':records} for table,records in sorted(groups.items())]
out=Path('outputs');(out/'missing-program-tables.json').write_text(json.dumps(items,indent=2))
lines=[f'{len(items)} missing table IDs referenced by {len(rows)} Program (AZ1009) records.','All entries pending review. No program records have been removed.','']
for item in items:
 lines.append(item['table']+f" ({item['programCount']} program records)")
 for p in item['programs']:lines.append('  '+p['program']+(' — '+p['description'] if p['description'] else ''))
 lines.append('')
(out/'missing-program-tables.txt').write_text('\n'.join(lines)+'\n')
print(json.dumps({'missingTableIds':len(items),'programRecords':len(rows),'tables':list(sorted(groups))}))
