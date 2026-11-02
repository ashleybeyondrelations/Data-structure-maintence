# Beycube reference and production-browser launches

The local dump `/home/devuser/beycube-20261102.sql` is preserved unchanged. Its SHA-256 and physical-table inventory are recorded in `validation/beycube-reference.json`. It was restored to the separate `beycube_reference_20261102` database in the existing local MySQL container. The app still uses `bdk`. The app database account has SELECT access to the reference database; reference views, routines, events and grants were not imported. The reference database and dump are not included in application backups or Git.

Restore a fresh reference database with `python3 tools/restore_beycube_reference.py /path/to/dump.sql --database beycube_reference_YYYYMMDD`. The destination must not exist. This requires the existing local Docker MySQL container and its configured root environment. The utility imports physical tables and grants reference SELECT access to the existing `erp` account. A partial failed restore must be inspected before choosing a fresh destination.

## Java behavior traced

In `rise/handcode/INTERPRET.java`, `menuBrowser(browserIdBundle,index,conditions)` searches MF4317 for the target module/table/browser, group `SYSTEM`, a description containing `Menu override`, and the requested index or `MASTER`. It sets the browser's conditions, joins, order, index and caption from that item. `rise/handcode/SCREEN_CODE.java` also supports an explicit group/item via `launchBrowser`, and `LAUNCH_PROBR` accepts a selected MF4317 bean. MF4017 is the parent grouping; MF4317 supplies the actual browser target and query.

`beanMF4317.read(conditions)` does not order matching records. Beycube contains two matching Item Prices overrides (`SYSTEM/0035` and `SYSTEM/0070`) with different boolean grouping. The Billing and Work Order menu links are flagged unavailable until a production item is explicitly chosen. This avoids reproducing an unspecified first-match choice. The Old Orders link is explicitly mapped to Beycube's `SYSTEM/0030`; its SQL Server date functions still require a query adapter before launching in this app.

`rise/jndi/DbFixFields.java` (lines 550–551 in the reviewed checkout) forces SQL TEXT for field type CT, independently of the ordinary character length. Our three MF4317 query clauses retain CT and now declare TEXT in AZ1002 and native SQL. The prior VARCHAR limits were insufficient for Beycube's clauses. `install_production_query_text.py` performs this scoped metadata/schema correction without truncating data. Other CT fields with explicit non-TEXT types are inventoried in `validation/ct-sql-type-review.json` for separate review.

## Selective application merge

Back up the active application first using `tools/backup_active_database.py`. The pre-merge checkpoint is local at `/home/devuser/backups/20261102-before-beycube-production`.

With `ERP_DB_CONFIG` and `PYTHONPATH=outputs/prototype` set as in the normal project setup:

1. Run `outputs/prototype/install_production_query_text.py` to align query storage with CT.
2. Inspect `outputs/prototype/import_beycube_production.py --database beycube_reference_20261102` without `--apply`.
3. Apply only the reviewed production group/item merge with `--apply --report validation/beycube-production-import.json`.
4. Rerun inspection to confirm no pending inserts/updates for eligible reference records.

The completed merge added 301 MF4317 items, updated 303 items and 10 MF4017 groups, and preserved unmatched local definitions. Only mapped fields from those two tables were merged through the native record writer. No notes, business records or source dictionary definitions were imported. Fifty-five items whose target tables are absent from the active dictionary remain in the reference database; the report lists their identities and targets. Archived tables are not recreated to satisfy these references. The postcheck reports 94 unchanged groups and 969 unchanged eligible items, plus the 55 deferred items.

## Menu metadata and authoring

AZ1790's existing SQL-backed `parameters` field stores the composite reference:

```json
{"productionReference":{"group":"SYSTEM","item":"0030"}}
```

This remains separate from the AZ1018 browser layout destination. No new shadow menu registry or generated runtime files are required. In the menu editor, select a browser button and use **Production browser item** in the inspector. The choices are scoped to that button's browser. **Standard browser (no production item)** removes the production reference. Saving preserves unrelated launch options. Choosing an item clears the special ambiguity warning; custom disabled reasons remain.

Runtime checks the reference, target browser, features and permissions. Supported clauses are parsed into bound queries over metadata-derived native SQL tables; stored Java or arbitrary SQL is not executed. The production scope also applies to count, search, paging, user filters/sort and toolbar selection checks. Missing, malformed, mismatched and unsupported production definitions never silently launch an unfiltered browser. Unsupported dynamic Java expressions, SQL Server functions and other query gaps remain explicit development work.

## Workflo Tables menu correction

The Administration **Tables** action now opens `MF4317ATABLE` (Admin Tables), with `parameters.queryIndex="ATABLE"`. Java's `AdministrationMenu.btnAdsyTablesActionPerformed` calls both that listing and `AZ1001JAVA01`; the importer had classified the multi-call handler as unavailable. The requested web destination explicitly chooses the production-item listing only. Its existing local override is preserved across menu source regeneration. Reapply the correction with `outputs/prototype/repair_workflow_tables_link.py`; its report records the previous menu metadata.

The index's AZ1504 rules select `type='ADMIN TABLES'` and `isHidden=false`, currently yielding four items. A declared `queryIndex` is resolved through the same metadata query adapter used for production references; unsupported/missing indices cannot become unfiltered launches. Count, paging, search, user filters, previews and toolbar membership checks retain this scope. Ordinary menu links without a declared query index retain their current behavior.
