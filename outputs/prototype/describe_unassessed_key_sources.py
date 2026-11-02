"""Detail sources excluded from the child-key audit for missing dictionary metadata."""
import collections,json,re
from pathlib import Path
from erp import metadata as m
from erp.db import query,ROOT

def run():
 audit=json.loads((ROOT.parent/'nonnumeric-child-keys.json').read_text());wanted={r['table'] for r in audit['unassessed']};defs={r['key_text']:r for r in m.records('AZ1001')};fields=collections.Counter(r['key_text'][:6] for r in m.records('AZ1002'));class_names=collections.defaultdict(set)
 for r in m.records('AZ1036'):
  s=r['strings'];table=''.join(v.strip() for v in s[2:4])
  if table in wanted and s[1].strip():class_names[table].add(s[1].strip())
 # Recover descriptions from archived class records when current metadata is absent.
 archived_names=collections.defaultdict(set)
 for old in query("SELECT strings FROM cleared_legacy_records WHERE source_id IN (SELECT id FROM sources WHERE table_id='AZ1036')"):
  st=json.loads(old['strings']) if isinstance(old['strings'],str) else old['strings'];table=''.join(v.strip() for v in st[2:4])
  if table in wanted and st[1].strip():archived_names[table].add(st[1].strip())
 sources=query('SELECT id,path,table_id,row_count,schema_json FROM sources WHERE status=%s',('complete',));sources=[s for s in sources if s['table_id'] in wanted];stats={r['source_id']:r for r in query('SELECT source_id,COUNT(*) actualRecords,SUM(JSON_TYPE(strings)="ARRAY") decodedRecords,MIN(CHAR_LENGTH(key_text)) minKeyLength,MAX(CHAR_LENGTH(key_text)) maxKeyLength FROM legacy_records WHERE source_id IN ('+','.join(['%s']*len(sources))+') GROUP BY source_id',[s['id'] for s in sources])};keep=set(json.loads((ROOT.parent/'java-class-workflo-cleanup-plan.json').read_text())['keepTableIds']);grouped=collections.defaultdict(list)
 for source in sources:grouped[source['table_id']].append(source)
 items=[]
 for table in sorted(wanted):
  descriptions=[];source_details=[]
  for s in grouped[table]:
   schema=json.loads(s['schema_json']) if isinstance(s['schema_json'],str) else s['schema_json'];listing=Path(schema['listing']) if isinstance(schema,dict) and schema.get('listing') else None;description=''
   if listing and listing.exists():
    first=listing.open(errors='replace').readline().strip();description=first.split('|',1)[1].split(' IMP,',1)[0].strip() if '|' in first else ''
    if description:descriptions.append(description)
   detail={k:s[k] for k in ['id','path','row_count']};detail.update(stats.get(s['id'],{'actualRecords':0,'decodedRecords':0}));detail['legacySchema']=schema;detail['legacyListingDescription']=description
   detail['sampleKeys']=[r['key_text'] for r in query('SELECT key_text FROM legacy_records WHERE source_id=%s ORDER BY key_text LIMIT 3',(s['id'],))];source_details.append(detail)
  label=defs[table]['strings'][1].strip() if table in defs else next(iter(descriptions),'') or ' / '.join(sorted(class_names[table])) or ' / '.join(sorted(archived_names[table])) or '(description unavailable)'
  items.append({'table':table,'description':label,'descriptionSource':'AZ1001' if table in defs else 'legacy PUB header' if descriptions else 'Java Class descriptions' if class_names[table] else 'archived Java Class descriptions' if archived_names[table] else 'unavailable','records':sum(s['row_count'] for s in grouped[table]),'currentTableDefinition':table in defs,'currentFieldDefinitions':fields[table],'inConfirmedWorkfloKeepList':table in keep,'currentClassDescriptions':sorted(class_names[table]),'archivedClassDescriptions':sorted(archived_names[table]),'whyUnassessed':'Current field dictionary is absent; legacy array sizes do not identify key component types, positions, or parent relations.','sources':source_details})
 summary={'tables':len(items),'records':sum(i['records'] for i in items),'inConfirmedWorkfloKeepList':sum(i['inConfirmedWorkfloKeepList'] for i in items),'withCurrentTableDefinition':sum(i['currentTableDefinition'] for i in items),'withLegacyArraySchema':sum(any(isinstance(s['legacySchema'],dict) for s in i['sources']) for i in items),'withoutLegacyArraySchema':sum(not any(isinstance(s['legacySchema'],dict) for s in i['sources']) for i in items)}
 for item in items:
  item['decodedRecords']=sum(int(s.get('decodedRecords') or 0) for s in item['sources']);item['undecodedRecords']=item['records']-item['decodedRecords']
 summary.update(decodedRecords=sum(i['decodedRecords'] for i in items),undecodedRecords=sum(i['undecodedRecords'] for i in items),tablesWithAllRecordsDecoded=sum(i['decodedRecords']==i['records'] for i in items),tablesWithSomeRecordsDecoded=sum(0<i['decodedRecords']<i['records'] for i in items),tablesWithNoRecordsDecoded=sum(i['decodedRecords']==0 for i in items))
 result={'summary':summary,'scope':'All nonempty imported source tables unassessed by the owning-C5 child audit; no deletion or type inference applied.','tables':items}
 (ROOT.parent/'sources-without-key-metadata.json').write_text(json.dumps(result,indent=2,default=str))
 lines=['Source tables without current key metadata','',json.dumps(summary,indent=2),'','A legacy PUB schema may decode record arrays without describing typed key components. Schema availability may include empty sibling sources; decoded-record counts describe actual payload coverage.','The workflo marker means the ID appeared in the user-confirmed 129-table keep-list; it does not classify all other source tables as deleted.','']
 for item in items:
  lines.append(f"{item['table']} — {item['description']} — {item['records']:,} records"+(' [confirmed workflo keep-list]' if item['inConfirmedWorkfloKeepList'] else ''))
  lines.append(f"  AZ1001 table definition: {'present' if item['currentTableDefinition'] else 'missing'}; AZ1002 field definitions: {item['currentFieldDefinitions']}")
  for s in item['sources']:
   schema=s['legacySchema'];shape=f"strings[0..{schema.get('string_upper')}], numbers[0..{schema.get('numeric_upper')}]" if isinstance(schema,dict) else 'no decoded array schema'
   lines.append(f"  {s['path']}: {s['row_count']:,} records; {shape}; key lengths {s.get('minKeyLength','?')}–{s.get('maxKeyLength','?')}")
   lines.append('  Sample keys: '+', '.join(repr(k) for k in s['sampleKeys']))
  lines.append('')
 (ROOT.parent/'sources-without-key-metadata.txt').write_text('\n'.join(lines)+'\n');print(json.dumps(summary,indent=2))
if __name__=='__main__':run()
