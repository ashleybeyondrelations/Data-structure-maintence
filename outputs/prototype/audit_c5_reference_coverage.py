"""Compare declared references to migrated C5 keys with actual FK constraints."""
import collections,json,re
from erp import metadata as m
from erp.migration_policy import exclusions,retired_relationship
from erp.db import query,ROOT
from migrate_c5 import owner,keydefs,code,target

def coverage():
 ignored=exclusions();by=collections.defaultdict(list)
 for d in m.records('AZ1002'):by[d['key_text'][:6]].append(d)
 owners={t:owner(t,fs) for t,fs in by.items()};owners={t:d for t,d in owners.items() if d and t not in ignored}
 registry=query('SELECT * FROM c5_migration_sources WHERE exclusion_kind IS NULL');table_ids={r['table_id'] for r in registry};actual={r['CONSTRAINT_NAME'] for r in query('SELECT DISTINCT k.CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE k JOIN c5_migration_sources s ON s.backing_table=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() AND k.REFERENCED_TABLE_NAME IS NOT NULL')}
 result={'conditionalRelationships':[],'declaredRelationships':0,'enforcedRelationships':0,'retiredNoteTraceDefinitionsExcluded':len(ignored),'retiredScreenRelationshipsExcluded':0,'legacyFullKeyMirrorsExcluded':0,'missingConstraints':[]}
 for src in registry:
  table,sid=src['table_id'],src['source_id']
  for d in by[table]:
   c,rt=code(d),target(d)
   if not re.fullmatch('[ANC][0-9]{3}',c) or rt not in owners or d is owners.get(table):continue
   if retired_relationship(d['key_text']):result['retiredScreenRelationshipsExcluded']+=1;continue
   if c=='A000' and rt==table:result['legacyFullKeyMirrorsExcluded']+=1;continue
   if d['key_text']=='AZ1333A069':result['conditionalRelationships'].append({'field':d['key_text'],'activation':'Key Field is set; source module is set; source table is not 0000'})
   result['declaredRelationships']+=1;name=f'c5n_fk_{sid}_{c}'
   if name in actual:result['enforcedRelationships']+=1;continue
   parts=[s.strip() for s in d['strings'][20:24] if s.strip()]+[c]
   reason='target schema unavailable' if rt not in table_ids else 'incomplete target key definition' if len(parts)!=len(keydefs(by[rt])) else 'unclassified'
   result['missingConstraints'].append({'source':sid,'field':d['key_text'],'target':rt,'reason':reason})
 result['unclassifiedMissingConstraints']=sum(r['reason']=='unclassified' for r in result['missingConstraints'])
 report_path=ROOT.parent/'c5-reference-audit.json'
 if report_path.exists():
  report=json.loads(report_path.read_text());report['coverage']=result;report['fullyConverted']=not result['missingConstraints'] and not report.get('unresolvedLegacyReferences');report['passed']=report['passed'] and not result['unclassifiedMissingConstraints'];report_path.write_text(json.dumps(report,indent=2))
 else:(ROOT.parent/'c5-reference-coverage.json').write_text(json.dumps(result,indent=2))
 print(json.dumps(result,indent=2))
if __name__=='__main__':coverage()
