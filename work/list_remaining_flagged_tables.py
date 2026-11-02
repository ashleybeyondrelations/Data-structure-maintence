import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp import metadata as m
from migrate_c5 import target
headers={r['key_text']:r for r in m.records('AZ1001')};fields={r['key_text']:r for r in m.records('AZ1002')};rows=query('SELECT i.field_id,i.reason,i.legacy_value,r.key_text,r.strings FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.ignored_reason IS NULL ORDER BY i.field_id,r.key_text');groups={}
for row in rows:
 table=row['field_id'][:6];field=fields[row['field_id']];record=m.unpack(row);value=json.loads(row['legacy_value']) if isinstance(row['legacy_value'],str) else row['legacy_value'];g=groups.setdefault(table,{'table':table,'description':headers[table]['strings'][1].strip(),'flags':0,'fields':{},'missingTargets':collections.Counter(),'records':[]});g['flags']+=1;g['fields'][row['field_id']]=field['strings'][1].strip();ref=' / '.join(str(v).strip() for v in value) if isinstance(value,list) else str(value);g['missingTargets'][ref]+=1;g['records'].append({'key':row['key_text'].strip(),'description':record['strings'][1].strip(),'field':row['field_id'],'reference':value,'targetTable':target(field)})
for g in groups.values():g['missingTargets']=dict(sorted(g['missingTargets'].items()))
report=json.load(open('outputs/c5-migration-report.json'));definitions=collections.defaultdict(list)
for issue in report.get('definitionIssues',[]):
 field=issue.get('field',issue.get('field_id'));d=fields[field];definitions[field[:6]].append({'field':field,'fieldDescription':d['strings'][1].strip(),'targetTable':target(d),'targetDescription':headers.get(target(d),{}).get('strings',['',''])[1].strip(),'reason':issue['reason']})
output={'rowFlags':sorted(groups.values(),key=lambda g:-g['flags']),'definitionWarnings':[{'table':table,'description':headers[table]['strings'][1].strip(),'warnings':items} for table,items in sorted(definitions.items())]}
Path('outputs/remaining-invalid-reference-tables.json').write_text(json.dumps(output,indent=2));print(json.dumps({'rowFlags':[{k:v for k,v in g.items() if k!='records'} for g in output['rowFlags']],'definitionWarnings':output['definitionWarnings']},indent=2))
lines=['Remaining tables with invalid references','',f"92 row-level flags across {len(groups)} owning tables.",'']
for g in output['rowFlags']:
 lines.append(f"{g['table']} — {g['description']} — {g['flags']} flags")
 lines.append('  Fields: '+', '.join(k+' '+v for k,v in g['fields'].items()))
 for reference,count in g['missingTargets'].items():lines.append(f"  Missing target: {reference} ({count})")
 lines.append('')
lines+=['Separate incomplete-key relationship definitions (18 warnings):','']
for g in output['definitionWarnings']:
 lines.append(g['table']+' — '+g['description'])
 for w in g['warnings']:lines.append('  '+w['field']+' '+w['fieldDescription']+' -> '+w['targetTable']+' '+w['targetDescription'])
 lines.append('')
Path('outputs/remaining-invalid-reference-tables.txt').write_text('\n'.join(lines)+'\n')
