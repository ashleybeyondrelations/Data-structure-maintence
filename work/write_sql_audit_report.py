from pathlib import Path
import json
root=Path('.'); out=root/'outputs'; a=json.loads((out/'sql-structure-audit.json').read_text())
report='''SQL structure audit — November 1, 2026

Current physical storage
2,062 mapped BASE TABLES: 2,059 converted tables plus three already-native
registrations. Converted tables contain 905,911 rows at final migration check.
966 mapped tables are active; 1,096 are archival. No Java-enabled dictionary
table is missing its physical table. Complete names: native-sql-table-names.csv.
The java_sql_table CSV column is the name the extracted Java naming rule would
produce, not a claim that those prefixed tables exist in this database.
Original views are retained as _sql_prior_* rollback objects; original backing
tables and legacy_records are archival. Three other views remain: erp_aa9001,
toolbar_container_links and app_menu_links. They are aliases/platform projections.

DbFixFields reference
work/java-reference/DbFixFields.java:72 starts schema synchronization; line 141
selects its table scope. Lines 507–580 derive SQL types through AZ1002 -> AZ1028
-> AZ1021, apply maximumLength/dataPrecision, notes TEXT and key NOT NULL rules.
Its key reconciliation also checks actual primary-key definitions. This is a
valuable specification for a local metadata-driven schema reconciler.
It must not be run unchanged here: BrBean.java:20 sets prefix "ap", and
Global.java:1588–1636 reads apazTable and prepends that prefix. Current names
are unprefixed (aaSite, azTable, azField, etc.). Java also filters isJava;
1,272 mapped tables, including all three new registrations, have that flag false.
That flag cannot be the new runtime's eligibility rule.

Confirmed remaining disconnects, in priority order
1. Schema reconciliation is incomplete. A read-only mocked rename of AA9001A003
   still returned matches=true with no blocking reasons. Migration descriptors
   are frozen separately in sql_table_migrations; the checker does not fully
   reconcile current dictionary SQL names/types/lengths/precision with them.
   Do not interpret a matching plan as a complete DbFixFields-equivalent check.
2. Physical tables are native, but the runtime is not fully unified. Converted
   tables retain _bdk_* serialization snapshots and legacy key compatibility;
   the three newer registrations use native JSON column definitions and a
   separate writer path. Normal converted-table writes now update named SQL
   columns, not the archival record store. These remaining representations
   should converge onto one authoritative metadata/CRUD contract.
3. Identity differs from Java's dictionary primary-key model: 1,985 converted
   tables use __legacy_hash as primary key; 74 use another primary key. Business
   uniqueness/foreign keys are preserved where validated. This is not identical
   to making every dictionary key the physical primary key. Legacy display
   keys and modern numeric identities still need consistent relationship rules.
4. SQL typing is not yet entirely dictionary-native: 1,463 DATE fields remain
   non-DATE SQL columns (legacy Julian encoding). All 297 reviewed DATETIME
   fields are native; 11 work-order fields use whole-second precision due to
   wide-row limits. Migration numeric types can be data-profiled rather than
   exactly the Java maximumLength+1/dataPrecision convention. One new-native
   JSON precision definition conflicts with its AZ1002 definition (details JSON).
5. SQL column naming needs explicit reconciliation: 1,997 converted fields had
   no declared SQL name; 147 physical names were sanitized/disambiguated. The
   journal records their bindings, but the dictionary alone cannot reproduce
   the full physical schema until these mappings are reconciled into it.
6. There are 94 unresolved active C5 reference issue records. Migration retained
   their data/quarantine semantics; it did not invent missing parent identities.
7. Base-table presence does not imply a generated workflow: 123 active tables
   have no direct browser metadata and 124 have no direct container metadata.
   These are candidates for review, not proof all need standalone screens:
   child/support tables can intentionally be reached through another workflow.
8. Old initial-import/rebuild tools are blocked from overwriting authoritative
   tables. A recurring SQL-aware reimport path is not yet implemented. Generic
   Java business hooks/delete lifecycles also remain separate porting work;
   table conversion does not automatically implement their business behavior.

Recommended next implementation
Build a shared local schema compiler/reconciler from current AZ metadata,
incorporating the useful DbFixFields rules and explicit web naming/key policy.
Use one definition for DDL, writers, lookups and cache fingerprints; detect all
metadata drift before writing. Produce reviewable additive/backfill plans and
preserve data when applying renames/type changes. Reconcile the column mappings,
date encodings and native JSON precision conflict, then consolidate writers.

Evidence
sql-structure-audit.json contains detailed lists; native-sql-table-names.csv
contains every mapped table. The rename probe only patched in-memory metadata;
it did not rename a live database column. Counts are a point-in-time audit.
'''
(out/'sql-structure-audit.txt').write_text(report)
p=out/'prototype/README.md'; text=p.read_text(); text=text.replace('The current implementation has not completed that convergence: imported tables still use SQL views over record arrays and C5 backing columns, while adopted native tables use typed base tables. Both use SQL metadata, but those storage representations are not equivalent. The compatibility adapter is migration debt; it is not the target architecture.','Physical conversion is complete: 2,059 converted tables and three existing native registrations are SQL base tables. Converted-table reads and saves now use their named physical columns; original import records and `_sql_prior_*` views are archival/rollback objects. Runtime convergence remains incomplete: converted tables retain compatibility serialization and a migration journal, while new registrations use native column definitions. The schema checker does not yet fully reconcile live dictionary changes. See `../sql-structure-audit.txt` and `../native-sql-table-names.csv` for the current contract, gaps and complete naming map.'); text=text.replace('Imported arrays and migrated key/reference backing columns update in one transaction.','Converted tables update named SQL columns and their compatibility snapshots in one transaction.').replace('SQL views immediately expose the changes.','Named base tables immediately expose the changes.'); text=text.replace('Use **SQL projection** to review and apply a named relational view.','For migrated tables, **SQL projection** reviews the published physical-table mapping; it must not recreate the old view. The following describes the historical projection convention:'); text=text.replace('Generated SQL views expose named fields over this lossless import layer; a fully typed schema, indexes, foreign keys, and validated semantic conversions are subsequent migration work.','That was the initial import layer. Named operational tables have since been converted to physical SQL tables; original raw evidence remains archival. See the current storage contract above.'); text=text.replace('Canonical SQL views retain the AZ1001 SQL names. Other columns still project the preserved imported arrays; this is not a complete typed business-data rewrite.','Historical C5 phase: canonical SQL views retained the AZ1001 SQL names. The current migration replaces those views with named physical tables.'); text=text.replace('The web frame/lookup runtime still reads the raw-import compatibility representation.','The web frame/lookup runtime now reads physical tables through a compatibility serializer.'); p.write_text(text)
p=out/'interface-children-implementation.txt'; text=p.read_text(); text=text[:text.index('Storage clarification and outstanding migration')]+'''Storage update — November 1, 2026
Physical conversion is complete: 2,059 converted tables plus three pre-existing
native registrations are base tables. Named SQL columns are operational;
original import records remain archival. Compatibility serialization, separate
native definitions and incomplete metadata-to-DDL reconciliation remain debt.
See sql-structure-audit.txt for the confirmed gaps and full name mapping.
'''; p.write_text(text)
p=out/'sql-writer-implementation.txt'; text=p.read_text(); p.write_text('CURRENT STORAGE UPDATE: named imported views have been replaced with physical\nSQL tables. The following describes the earlier writer stage. See\nsql-structure-audit.txt for current behavior and remaining convergence work.\n\n'+text if not text.startswith('CURRENT STORAGE UPDATE') else text)
