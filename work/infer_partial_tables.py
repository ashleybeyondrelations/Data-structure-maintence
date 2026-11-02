import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query,ROOT
catalog={r['key_text']:r['strings'][1].strip() for r in m.records('AZ1001')};by_number=collections.defaultdict(list)
for key in catalog:by_number[key[2:]].append(key)
screens=m.records('AZ1033');by_base=collections.defaultdict(list)
for row in screens:by_base[row['key_text'][:6]].append(row)
field_source=m.source('AZ1333');field_rows=query("SELECT LEFT(key_text,12) screen,CONCAT(TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[2]'))),TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[3]')))) bound_table,COUNT(*) n FROM legacy_records WHERE source_id=%s GROUP BY screen,bound_table",(field_source['id'],));bindings=collections.defaultdict(dict)
for row in field_rows:bindings[row['screen']][row['bound_table']]=row['n']
issues=query('SELECT r.key_text,r.strings FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL',('AZ1033A036',));results=[];counts=collections.Counter()
for issue in issues:
 s=json.loads(issue['strings']) if isinstance(issue['strings'],str) else issue['strings'];sid=issue['key_text'];number=s[36].strip();module=s[35].strip();candidates=by_number.get(number,[]) if not module or module=='NO' else [module+number] if module+number in catalog else []
 details=[]
 for candidate in candidates:
  evidence=[]
  if candidate in bindings[sid]:evidence.append('screen_fields_bind_table')
  if candidate==sid[:6]:evidence.append('screen_primary_table')
  if candidate in [''.join(x.strip() for x in s[9:11]),''.join(x.strip() for x in s[2:4])]:evidence.append('other_screen_table_slot')
  siblings=[r['key_text'] for r in by_base[sid[:6]] if ''.join(x.strip() for x in r['strings'][35:37])==candidate]
  if siblings:evidence.append('sibling_layout_explicit_third_table')
  details.append({'table':candidate,'title':catalog[candidate],'evidence':evidence,'boundFields':bindings[sid].get(candidate,0),'siblings':siblings[:5]})
 supported=[c for c in details if c['evidence']]
 status='possible_disabled_slot' if module=='NO' else 'context_supported' if len(supported)==1 else 'ambiguous_context' if len(supported)>1 else 'unique_number_only' if len(candidates)==1 else 'no_candidate' if not candidates else 'ambiguous_number'
 counts[status]+=1
 results.append({'screen':sid,'title':s[1].strip(),'module':module,'number':number,'status':status,'candidates':details,'boundTables':bindings[sid]})
report={'counts':dict(counts),'total':len(results),'results':results};(ROOT.parent/'partial-table-inference.json').write_text(json.dumps(report,indent=2));print(json.dumps({'counts':dict(counts),'total':len(results),'supportedExamples':[r for r in results if r['status']=='context_supported'][:8],'originalExample':next((r for r in results if r['screen']=='M24041ADMINS'),None)},indent=2))
