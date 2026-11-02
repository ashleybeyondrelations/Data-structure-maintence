import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query,ROOT
from migrate_c5 import code,expression
by=collections.defaultdict(dict)
for d in m.records('AZ1002'):by[d['key_text'][:6]][code(d)]=d
zero=0
for src in query('SELECT * FROM c5_migration_sources'):
 mapping=json.loads(src['column_map']) if isinstance(src['column_map'],str) else src['column_map'];reverse={name:c for c,name in mapping.items()};groups=collections.defaultdict(list)
 for fk in query('SELECT CONSTRAINT_NAME,COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND REFERENCED_TABLE_NAME IS NOT NULL ORDER BY CONSTRAINT_NAME,ORDINAL_POSITION',(src['backing_table'],)):groups[fk['CONSTRAINT_NAME']].append(fk)
 for parts in groups.values():
  column=parts[-1]['COLUMN_NAME'];c=reverse[column]
  if c.startswith('C'):continue
  expr=expression(by[src['table_id']][c]);sql=f"SELECT COUNT(*) n FROM legacy_records r JOIN `{src['backing_table']}` b ON b.__legacy_hash=r.key_hash WHERE r.source_id=%s AND b.`{column}` IS NULL AND TRIM({expr}) REGEXP '^[0]+$'"
  zero+=query(sql,(src['source_id'],))[0]['n']
p=ROOT.parent/'c5-reference-audit.json';report=json.loads(p.read_text());report['zeroSentinelSelections']=zero;report['blankReferences']+=zero;report['nonemptyLegacyReferences']-=zero;report['unresolvedLegacyReferences']-=zero;report['knownMigrationIssues']=json.loads((ROOT.parent/'c5-migration-report.json').read_text())['unresolvedReferences'];p.write_text(json.dumps(report,indent=2));print(json.dumps({k:v for k,v in report.items() if k not in ['coverage','examples','mismatchExamples','declaredDefinitionExceptions']},indent=2))
