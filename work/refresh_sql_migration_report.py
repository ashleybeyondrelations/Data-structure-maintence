import sys,json
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import sql_storage as s
from erp.db import query
p=Path('outputs/sql-table-migration.json');old=json.loads(p.read_text());old['tablesDetail']=[s.decode(r['descriptor']) for r in query('SELECT descriptor FROM sql_table_migrations ORDER BY source_id')];old['structureAudit']='sql-structure-audit.json';old['tableNameMap']='native-sql-table-names.csv';old['latestSnapshotVerification']=json.loads(Path('work/sql-table-check-after-datetime.log').read_text().splitlines()[-1]);p.write_text(json.dumps(old,indent=2,default=str))
Path('outputs/sql-table-migration-summary.txt').write_text('''Physical SQL table migration — November 1, 2026

2,059 dictionary/source tables converted to named SQL base tables; 905,911
rows verified with no serialization or row-count failures. Together with the
three already-native registrations, 2,062 mapped base tables now exist.

Operational reads and writes use named physical SQL columns. Archived original
records, _sql_prior_* views and previous backing tables remain for rollback.
824 canonical SQL foreign keys were restored; lifecycle triggers maintain
source counts and metadata cache invalidation. AUTO_INCREMENT floors account
for preserved record keys. All 297 reviewed DATETIME fields are native SQL.

Validation details are in work/sql-table-check-after-datetime.log,
work/sql-table-lifecycle-final3.log, work/sql-lifecycle-fixture.log and the final
regression log. The detailed journal export is sql-table-migration.json.

Physical conversion does not complete all metadata/runtime convergence.
See sql-structure-audit.txt for the DbFixFields comparison, naming map,
remaining legacy date encoding, identity and metadata reconciliation gaps.
''')
