# Validation evidence catalog

This catalog records checks performed at specific implementation checkpoints. It is not a single fresh regression run, a current deployment manifest, or a complete usability/accessibility assessment. Historical test counts, screenshots and database inventories apply to their recorded code and data; later entries do not imply earlier suites were rerun.

The [project charter](PROJECT_CHARTER.md) defines the acceptance principles, and [DEVELOPMENT.md](DEVELOPMENT.md) is the authoritative current work list. Follow [RESTORE.md](RESTORE.md) for installation; dated evidence below is not a migration replay procedure. The backup currently selected for restore is identified by [the backup manifest](../backups/manifest.json), not by older counts quoted in this file.

## Evidence entry points

| Capability | Recorded evidence | Scope |
| --- | --- | --- |
| MAIN refinement and shared regions | [MAIN evidence](../validation/main-refinement/) | Metadata preservation, representative save/reopen, navigation and light/dark/phone checks |
| Related display columns G27 | [Related-column evidence](../validation/related-columns/) | Explicit aliases, composite keys, missing rows, authorization, sorting/paging and native reads |
| Mobile pinning and initial generation G28 | [Pinning evidence](../validation/mobile-pinning/), [generation evidence](../validation/mobile-generator/) | Shared geometry plus editable generated SQL metadata and overwrite refusal |
| Parent recovery and build review U02/U15/U16 | [Recovery evidence](../validation/authoring-recovery/) | Nineteen distinct successful cases across runs, including seven focused tests, plus live browser workflow and cleanup |
| Java output | [Java feasibility artifacts](../outputs/java-feasibility/), [schema-authoring probe](../outputs/java-schema-authoring-proof/) | Compilation, selected JDBC/Swing and schema comparisons; no near drop-in ERP acceptance established |
| Recoverable database checkpoint | [Backup manifest](../backups/manifest.json), [restore result](../backups/restore-validation.json) | Exact snapshot identity and independent restore results; excludes migration archive |

No application regression suites were rerun merely to consolidate this catalog. The next hands-on usability pass must identify the source/deployment and database state it actually evaluates.

## Dark mode (2026-11-05)

`validation/theme-tests.log` runs Chromium against a representative fixture using every shared stylesheet. It checks dark surfaces and 4.5:1 text contrast on normal menu/form/embedded/dialog components, readable default black authored labels, keyboard toggling, preserved unsaved input/location, reload persistence, cross-tab synchronization, mobile availability and storage-denied fallback. With `ERP_THEME_BASELINE=b183a04`, the fixture's computed light-mode colors/backgrounds/borders also match the previous styles. Screenshots under `validation/theme/` were visually inspected on desktop and mobile.

`validation/theme-live.log` checks the deployed app with disposable authentication: the toggle is adjacent to Field help and independent of it; a dark menu survives reload; the standard Table renderer and lookup dialog are dark; switching back to light retains the current frame; and dark mode remains applied to the sign-in page after logout/reload. No application records were saved, and disposable accounts/sessions were removed. The tests preserve explicit authored colors rather than claiming contrast compliance for arbitrary custom metadata or sandbox content. This change requires only static assets and a browser refresh, with no database/schema changes or server restart.

## Immediate-parent foreign field authoring (2026-11-05)

`validation/immediate-parent-tests.log` records 11 passing Add Field/foreign-field regressions, including real SQL-backed metadata creation from one immediate parent for a three-part target key. The saved AZ1002 row retains all inferred ancestor slots. `immediate-parent-unit.log` adds four focused checks: dialog eligibility follows the related table even when SQL types differ, equal types with the wrong/no relationship are excluded, and recursive shorthand/expanded chains reject missing or cyclic ancestors. `immediate-parent-client.log` checks one selector, read-only ancestor preview, invalid/missing selection blocking, Cancel, the parent-only request, and unchanged type-specific dimensions. No user records or new database columns are required.

## Metadata-only Work Order parent selection (2026-11-05)

The SQL-compatibility eligibility rule described in this earlier checkpoint is superseded by the relationship/chain rule above. Saved SQL attributes still determine inherited declarations, but do not filter valid parent fields.

`validation/work-order-parent-tests.log` passes five foreign-field tests, including real creation of Work Order and Work Order Stop references before the disposable owning SQL table exists. The parent preserves its UNSIGNED attribute, appears among the child key's options, and is stored in AZ1002's preceding key-segment slot. Missing mappings and genuine signed/unsigned mismatches remain rejected. The existing end-to-end reference test covers multi-level ancestry, schema creation and generated UI bindings. Disposable fixture metadata/schema are removed. A read-only check of AA2000 offers its existing A003 (`wo`) for MF4051 C000; the user's records are unchanged. The fix is source-only.

## Text save normalization (2026-11-05)

`validation/text-normalization-tests.log`: 78 regressions passed across SQL/native/record writes, CT/MD01 notes, width checks, clone/delete, save hooks, pre-login rendering, authentication, sessions and frame-class registration. Real disposable SQL fixtures verify trimmed VARCHAR byte lengths, whitespace-only nullable text, unchanged JSON string content/binary bytes, preserved interior line breaks/tabs and exact addressing of historical padded identities. Metadata-writer checks verify normalized named values and their written compatibility snapshots while retaining packed technical keys. Cloning cleans the new copy without rewriting the original. The existing textarea test now expects the final newline to be trimmed; interior paragraph breaks remain. A no-op frame save leaves an already-trimmed class registration's revision unchanged.

`validation/text-normalization-live.log`: after deployment, a real authenticated `/api/native/save` request stores a whitespace-wrapped name as `Short value`, exactly 11 bytes, and trims its code. A dedicated password with surrounding spaces/tabs authenticates only with the exact password. Disposable records, sessions and accounts are removed. Startup warming completed without failures. The change adds no SQL schema/metadata fields and performs no historical bulk cleanup.

## Schema authoring validation (2026-11-02/03)

- `validation/schema-authoring-ui.log` and `schema-authoring-result.json`: Chromium created AZ1794, four field definitions, its native schema, browser/editor and two persistent records entirely through UI controls. The verifier independently checked MySQL and dictionary/schema agreement. Disposable authentication records were removed; the demonstration remains available.
- `validation/schema-authoring-dbfixfields.json`: all four selected columns match the unchanged original Java DbFixFields method output for SQL type, nullability and defaults; logical key definition matches. Java's `ap` prefix and NUMERIC/DECIMAL spelling are normalized. The disconnected harness does not execute Java DDL against either database.
- `validation/schema-authoring-java-ui.log`, `outputs/java-schema-authoring-proof/` and `docs/images/schema-java-ui-proof.png`: isolated generated Java bean and Swing screen compile and render headlessly with all four bindings. This checks feasibility, not full Java ERP runtime equivalence.
- `validation/schema-authoring-dispatch.log`: repeat schema dispatch and additive generation passed without stale metadata-write conflicts; fixture AZ1793 was removed.
- `validation/schema-authoring-regression.log`: 509 tests ran, 507 passed and two failed. Both causes were corrected: generated Create-tool flags and the navigation assertion for the two intentionally replaced Table Wizard links. `validation/schema-authoring-regression-recheck.log` passes all nine tests in those two modules. Do not read the original full-run log as a clean run. The final focused run in `validation/schema-authoring-final-focused.log` passes all 56 schema, defaults, backend-call, save-lifecycle, Create, navigation and Java-layout tests.
- `docs/videos/create-native-table.mp4`: actual UI recording, locally synthesized narration, captions and transcript. Save/menu waits are shortened. Video/audio streams decode and a rendered sample frame was visually checked. No external LLM generation was used.

The reduced Customer/Bill-to repeat also passed entirely through the UI: AZ1795 has six selected columns and AZ1796 has seven, with one synthetic record each. All selected structural column properties, primary keys, character profiles, row formats and table options match the original ERP reference; key metadata and every saved value were independently checked. The 172/314 omitted columns and differences from the migrated app copies are recorded in [the comparison](CUSTOMER_BILLTO_SCHEMA_VALIDATION.md), with evidence in `validation/customer-billto-*`.

The refreshed active-only snapshot `backups/bdk-20261103T060547Z.sql.gz` independently restored in an isolated MySQL 8.4 container: all 994 native tables, 377,866 rows and extended table checksums matched, with zero views and no archive database. See the historical run in `validation/schema-authoring-restore.log`; `backups/restore-validation.json` follows the currently selected snapshot and may describe a later restore.

## Initial checkpoint checks (2 November 2026)

`validation/regression-372.log`: **372 tests passed** in the full default discovery run against the running application and active native database. This includes the durable Chromium Parent/Child and touch regression, server permissions, login/session/temporary binding security, cache invalidation, SQL schema drift, save lifecycles, browser queries, menus, layouts, mobile conversion and designer checks.

Two old assertions were corrected: catalog coverage now matches registered native source IDs after archive removal; inactive related-read source references are tested for runtime inactivity rather than forced SQL NULL storage. Focused reruns passed (`validation/corrected-regressions.log`).

## Run the regression suite

Start MySQL and the application first. From repository root:

```sh
PYTHONPATH=outputs/prototype work/venv/bin/python -m unittest discover -s outputs/prototype -p 'test_*.py' -v
```

Integration tests create disposable records/accounts and clean them up, but several temporarily edit and restore metadata. Run on a development copy, with interactive authoring idle. Concurrent tests can correctly make an open designer's metadata token stale.

The browser regression needs Node, Playwright and Chromium. Configure `ERP_NODE_BIN`, `ERP_PLAYWRIGHT_MODULE` (path to installed Playwright module) and `ERP_CHROMIUM_BIN` when the original local defaults are unavailable. Missing browser dependencies fail instead of silently skipping. Python requirements are in outputs/prototype/requirements.txt. Browser/toolchain versions are environment prerequisites, not bundled binaries.

Focused browser command:

```sh
PYTHONPATH=outputs/prototype work/venv/bin/python -m unittest discover -s outputs/prototype -p test_parent_touch_ui.py -v
```

Its assertions cover actual scoped child rows, browser-only and no-layout rendering, child list inspector/column dialog, add/Undo, drag/resize, containing-panel moves, child-container return, real touch events without scroll, touch cancellation and desktop mouse dragging. Credentials pass through stdin; fixtures/artifacts are disposable.

## Other checks

- `outputs/prototype/audit_native_data.py`: native row counts, logical keys, enforced foreign keys/checks and live link identities. Run with the app idle after test cleanup.
- `work/verify_local_generation.py`: read-only representative generation with remote networking/process creation denied. Generation itself is local; dependency/toolchain installation and Git backup require network access.
- `work/audit_native_generator_dependencies.py`: an integration audit that also runs setup/menu publishers. It is **not read-only**; use only on a development copy and back up first.
- `work/audit_java_frame_editor_exposure.py`: direct generator-input inventory and manual review requirements. Dynamic indices/shared Java services are not exhaustively covered; source references do not prove functional Java parity.
- `outputs/java-feasibility/`: generated bean/Swing sources, source comparison and prior compilation/JDBC evidence. Java probe verification needs a JDK; `work/check_java_billto_probe.sh` retains the original local Java path, which may need adjustment. No live Java writes were used for the feasibility test.
- `tools/verify_checkpoint_restore.py`: independent MySQL 8.4 restore, every table's row count and extended checksum, database/view/archive exclusion. The temporary container is removed afterward.

The recorded guide workflows were exercised through the interface and corresponding functional tests at their checkpoints. No test compares prose to UI wording, as requested. Subsequent interface changes require relevant workflow checks; historical evidence does not automatically validate the current guide or application.

## Guide walkthrough evidence

The 2 November browser exercise created and saved `AZ1002GUIDE1` using **New container**, **New content frame**, dictionary field selection and inspector properties. The resulting eight-control form created `AZ1791A099` (`guide_note`, VARCHAR, length 80) using **New/Save**. **SQL projection → Apply generated view** reported “Native schema verified; 1 changes applied.” A direct SQL inspection confirmed `guide_note varchar(80)` and a matching dictionary schema.

The same UI then added `AZ1791A099` to the Parent container as control `AZ1791MASTER005200`, saved the design, returned and refreshed the runtime form. A new `GUIDE-20261102` Parent record (ID 148) was saved with “Saved from the user guide UI walkthrough”. Refresh reloaded that same value; SQL independently confirmed the named column value. These clearly named example definitions/data remain in the database backup. Disposable login accounts/sessions/drafts were removed.

The exercise exposed stale catalog/runtime refresh, incomplete legacy field forms, schema dialog wording/plan visibility and cold-load delays. These were findings at that checkpoint; their current disposition belongs in DEVELOPMENT.md, with applicable instructions in USER_GUIDE.md. Concurrent test metadata edits correctly rejected the first stale save; the successful walkthrough was repeated after full regression completion. No guide-prose comparison was added to regression testing.

| Guide topic | Functional evidence |
| --- | --- |
| Login, Studio authorization, prelogin boundary | test_sessions, test_prelogin_renderer, test_login_objects; direct sign-in/Studio walkthrough |
| Menus, unavailable cards and guarded launches | test_unified_menus, test_legacy_navigation, test_toolbar, test_launch_guard |
| Browser queries, As key, lookup search/paging | test_browser_query, test_query_adapters, test_runtime |
| Shared column editing | test_column_appearance, test_visual_columns; child-column dialog in live browser regression |
| Native record create/save/reopen/conflicts | test_native_backend, test_save_lifecycle, test_dictionary_schema; guide record save/reload |
| New container/content, field placement/defaults | test_screen_designer and direct AZ1002GUIDE1 creation/save/reopen |
| Field dictionary → native column → control | Direct guide walkthrough and schema/SQL inspection recorded above |
| Child tabs, geometry, touch and Undo | test_child_browser_designer, test_native_embedded, test_parent_touch_ui |
| Desktop/mobile selection and conversion | test_frame_variants; prior feature-specific browser evidence retained in outputs/prototype/MOBILE_FRAMES.md and associated development reports |
| Menu authoring | test_menu_designer and prior designer browser validation described in outputs/prototype/MENU_DESIGNER.md |
| Temporary/session bindings | test_temporary_objects, test_login_objects; generated Java login dual-binding probe evidence |
| Interpreted metadata evidence | test_interpretation, test_interpreted_metadata_db; UI remains evidence review, not an implemented general schema wizard |

Post-walkthrough: **30 focused tests passed** after the guide field/layout changes, including the real Parent/Child touch browser regression (`validation/post-guide-functional-tests.log`). The 194 packaged application/test/asset files match the tested working source byte for byte (`validation/source-copy-verification.json`). The packaged Java bean/Swing probe was recompiled and exercised successfully (`validation/java-probe.log`), and representative local-only generation was rerun (`validation/local-generation.log`).

Final native audit: 991 base tables, 375,788 rows, 836 foreign keys and five CHECK constraints inspected; zero views, historical runtime stores, active incomplete key rows or audit failures. Two preserved historical null logical-key rows remain explicitly reported. Every one of the 991 native schema plans matches (`validation/native-schema-audit.json`).

Independent restore: **passed**. Restored `bdk-20261102T115655Z.sql.gz` into a separate MySQL 8.4 container and compared all 991 table counts and extended checksums: zero mismatches, 375,788 restored rows, zero views and no archive database. The temporary container was removed. See the historical `validation/restore-check.log`; the current backup restore manifest may describe a later snapshot.

## Illustrated guide and Filter & sort update — November 2, 2026

The user guide now includes 13 actual interface screenshots with numbered highlights and legends. Raw screenshots, editable vector annotation layers, annotation coordinates and image hashes are retained under `docs/images/`. Every embedded figure exists and was visually checked; clipped/offscreen callouts were corrected before publication.

Direct browser checks verified: Parent baseline six rows; Sample code Starts with GUIDE- plus Active Equals Yes returns one row with all rules and five with any rule; two sort rules can move up/down; refresh preserves the applied view; removing/clearing pending rules then Cancel preserves it; Clear rules + Apply restores baseline; Child Parent id → As key → Parent Name Contains Alpha returns Child keys 1 and 2; adding description quick search “item two” narrows that to key 2. Views were reset, the draft new-container dialog was cancelled, and disposable accounts/sessions were removed. No record or design Save was performed during screenshot capture.

The focused browser-query/query-adapter suite passed **27 tests** (`validation/guide-filter-sort-tests.log`). The application source and database backup were not replaced by this documentation update. Screenshot/prose comparison has not been added to regression testing.

## Absolute positions and integer Java grid

The 385-test broad run initially had 382 passes, two outdated UI/coordinate fixtures, and one metadata-version conflict caused by null versus zero in unused legacy slots. The fixtures now target absolute placement and the input part explicitly; metadata versions canonicalize the unused-slot representation. The final targeted recheck passed all 28 tests, including all three previously failing checks and a new version-normalization regression (`validation/absolute-position-final-recheck.log`).

`validation/absolute-position-browser.log` verifies separate mouse input/label dragging, touch description dragging, pin preservation, integer coordinates at 150% zoom, Save/reload, nearest Java row/column, and zero offsets on changed axes. `tools/run_absolute_positions_check.py` creates and removes a disposable metadata fixture and accounts for that check. `test_positioning_ui.cjs` covers independent movement and panel-relative translation. The Java feasibility probe generated and compiled successfully (`validation/absolute-position-java.log`); it continues to use legacy placement for Java.

`validation/absolute-position-audit.json` confirms native BIGINT coordinate columns, matching SQL metadata, AZ1002 declarations, no fractional values, and initialized absolute positions. The backfill preserves legacy values; integer normalization then rounds 10 panel/object records and no field records, preserving the independent web pixels. Re-running integer migration changes zero records and retains pixel checksums (`validation/integer-position-idempotence.json`). No panel offsets were added. Read-only absolute/tweak controls keep Details editing focused on row/column.

## GUI zoom/hover and description reads

`validation/editor-hover-zoom-browser.log` verifies real Shift+wheel zoom in/out without page scrolling or coordinate changes, plus linked highlighting of all three field parts. The same walkthrough rechecks mouse/touch movement, pinning, zoomed integer placement, and native SQL Save/reload. `validation/editor-hover-description-tests.log` records 18 passing tests covering per-field and composite-key descriptions, clearing missing references, a live Bill-to country read against the related A001 field, frame behavior, and native child scopes. The GUI caption remains a placeholder; native tables retain their configured description-field semantics.

## Startup and sign-in splash

`validation/startup-splash-auth-tests.log`: **21 tests passed** across `test_prelogin_renderer`, `test_login_objects`, and `test_sessions`. `validation/startup-splash-browser.log` records the Playwright check in `tools/run_startup_splash_check.py`: delayed session/login-screen/menu responses stay behind the splash, successful sign-in never refocuses the user field, authenticated refresh skips login rendering, menu failure retries the valid session, and invalid credentials return an error with the password cleared. No browser JavaScript errors were observed. The splash was also visually checked at desktop size.

## Beycube reference and production-menu scopes

`validation/beycube-reference.json` records the verified dump checksum and 1,071 restored physical tables in the isolated reference database. `validation/beycube-production-import.json` records the selective native merge, explicit Old Orders reference, ambiguous Item Prices links and 55 deferred target-table references. `validation/beycube-production-postcheck.json` confirms all 94 source groups and 969 eligible source items are unchanged after the merge. `validation/beycube-readiness.json` verifies CT/TEXT for all three query clauses and no blocked schema differences for MF4317.

The new regressions passed **11 tests**: six integration checks in `validation/menu-production-integration.log`, one omitted-options preservation check in `validation/menu-production-preservation.log`, and four fail-closed/rendering checks in `validation/menu-production-render-tests.log`. They cover separate menu scopes sharing one browser, HTTP row filtering, out-of-scope toolbar selections, native reference persistence, incompatible/missing items, menu caption/identity, denied access and unsupported legacy filters. Disposable metadata and accounts are removed afterward.

`tools/run_menu_production_check.py` runs the Playwright selector check using those disposable fixtures. `validation/menu-production-browser.log` records compatible options, saving and reloading the selection from SQL metadata, and absence of browser JavaScript errors. This check waits for the completed menu save and refresh, not just the POST response.

## Lookup Edit actions

`validation/lookup-edit-tests.log`: **13 tests passed**, covering lookup edit resolution, composite-key preservation, server-selected targets, permission/save gating, missing-record rejection and existing embedded lookup rules. `tools/run_lookup_edit_check.py` exercises the UI with disposable native Parent/Child records and accounts; `validation/lookup-edit-browser.log` records touch opening, related-record Save, return with lookup search and unsaved calling-form values intact, Select, cancellation, editor-load failure recovery and embedded row Edit. It also verifies native SQL contains only the saved related edit and no cancelled or unsaved changes. The wrapper removes the test records and accounts afterward.

## Workflo Tables link

`validation/workflow-tables-tests.log`: 26 focused query/menu tests passed, followed by one additional malformed-index test (27 total). The actual authorized HTTP route opens `MF4317ATABLE` with the ATABLE index; returned rows satisfy its type and hidden rules. Forged preview and toolbar selections outside the index return 403. The repair and previous metadata are recorded in `validation/workflow-tables-link.json`.

## Menu generator fields and complete Workflo launch audit

`validation/menu-generator-fields-tests.log` records 14 passing parser, metadata save, scoped lookup and menu-document checks. `validation/menu-generator-clear-reference.log` adds one passing check that clearing an item reference preserves its explicit index and toolbar (15 total). `validation/menu-generator-fields-browser.log` confirms the lookup-backed item field, opening its record editor and returning to the menu draft, selecting an item, SQL save/re-render, clearing it, editing the index, preserving the toolbar, and absence of browser JavaScript errors. The browser check waits for the completed menu refresh as well as the save response. The inspector was visually checked at desktop size.

The source audit covered 1,373 entries across 15 local Java menu classes; `validation/workflo-menu-audit-applied.json` records 823 changed entries. `validation/workflo-menu-audit-postcheck.json` reports zero further changes. Generated panel navigation and empty Java handlers are classified separately. Source hashes, exact mappings and unresolved cases are included in the JSON reports and summarized in [Workflo menu review](WORKFLO_MENU_REVIEW.md). No Java code or external LLM was executed, and no additional business data was imported.

## Editor save/switch regression (2026-11-02)

`validation/editor-save-unit-tests.log`: 27 focused tests passed for whole-pixel/grid reconciliation, native SQL writes on both axes, embedded scope/security and Studio screen authorization. `test_editor_switcher.cjs` passed context round-trip, save/dirty guards and checkbox/radio preservation checks.

`validation/editor-save-browser.log`: Chromium passed GUI Save → Details → row/column Save → GUI, nested field Edit/Save → GUI, refresh persistence, second-tab selection retention and fresh Details values. Save requests are deliberately held to verify switches are disabled while saving. Disposable metadata/accounts are removed afterwards; native SQL asserts column/row and absolute X/Y. Run with `NODE`, `PLAYWRIGHT_MODULE`, `ERP_DB_CONFIG` and `PYTHONPATH=outputs/prototype` using `tools/run_editor_save_check.py`.

## Class callers, field help and grouped Details (2026-11-02)

- `validation/menu-caller-tests.log`: 37 menu/designer/native-storage regressions passed, including source-regeneration preservation.
- `validation/help-caller-focused-tests.log`: 32 focused tests passed after grouping, covering all 160 field and 44 object properties exactly once, native help storage, generator explanations, class authorization, authoring, positioning and editor saves.
- `validation/menu-caller-browser.log`: Chromium launched all three editor shortcuts through their AZ1036 callers and verified the caller destination UI.
- `validation/editor-save-browser.log`: Chromium passed grouped-tab selection, property hover help, both save/switch directions, nested record editing, rendered help on/off/focus/Escape/plain-text handling, refresh and a second content screen. Final SQL assertions verified both grid and pixel coordinates.

The screenshot `docs/images/details-position-help.png` was visually checked against the running grouped editor. Browser fixture records and accounts were removed after validation. The earlier caller browser timeout occurred during concurrent metadata/menu rebuilding; the isolated rerun passed.

## Full stability pass and login timeout (2026-11-02)

The complete default discovery run executed **442 tests** (`validation/stability-full-regression.log`). It reported two obsolete assertions from before class menu callers: the archive test assumed every route had a table, and the class-retirement test assumed the toolbar registry was the entire web class registry. Both assertions were updated to preserve their original invariants with class callers. The **22-test focused rerun passed** (`validation/stability-corrected-regressions.log`); the full-run log is retained unchanged for audit.

`validation/authoring-stability.log` records the full Chromium workflow on a dedicated temporary native table: create an AZ1002 field through the normal rendered form, apply its SQL column through the UI, add the field through the GUI palette, save the new control, preserve its permanent selection, run three multi-tab GUI/Details save cycles, then create/save/reopen a business record. SQL independently confirmed the dictionary field, physical column and final stored value. Fixture cleanup removed the table, dictionary and screens.

`validation/stability-editor-state.log` covers permanent identity restoration for new fields, panels, browsers, tabs and buttons. `validation/stability-command-guard.log` confirms New blocks input and editor entry while pending, then re-enables both without inserting a business record. `validation/stability-login-browser.log` passed successful sign-in, restored session, slow-menu splash, retry after a simulated menu failure, and invalid-password behavior.

The original shared-database sweep was interrupted when a cold menu rebuild caused login waits; its log is `validation/stability-initial-interrupted.log`. Profiling found repeated connection/TLS setup, repeated index metadata reads and full-catalog mobile searches. After bounded read-connection reuse and metadata reuse, profiled cold compilation fell from **88.6 s to 21.4 s**, with the same **1,829 routes**; a cached build took **0.040 s**. These are local profiler measurements, not an external-network latency guarantee (`validation/menu-performance-before.log`, `validation/menu-performance-after.log`). API requests use the same bounded connection scope; explicit writer transactions remain separate and TLS settings are unchanged.

`validation/stability-cleanup.log` confirms temporary fixtures are absent and the interrupted run's four disposable accounts were removed. A bdk-only pre-test snapshot was saved outside Git at `/home/devuser/backups/20261102-before-stability-pass`; it excludes the migration archive.

## Compact Details editor — November 2

The reviewed allowlist in `outputs/prototype/erp/details_usage.json` records generator, Java runtime, and explicit web runtime evidence. Rebuild it with `work/audit_details_usage.py --java-source /path/to/src/main/java`. BASIC DIM declarations, bean declarations and the metadata editors themselves do not establish runtime use. AZ1333 active property controls reduced from 160 to 85 and AZ1633 from 44 to 25. Inactive controls and stored values remain recoverable. Four field groups and two object groups replace six and three. Rows are repacked at 57 rather than 114 pixels; no global renderer CSS was changed.

Validation: eight integration checks passed (`validation/details-condensed-tests.log`), four group/spacing checks passed (`validation/details-condensed-groups.log`), and the isolated browser save/switch regression passed (`validation/details-condensed-browser.log`), including persisted row/column and absolute coordinates, child-editor return, help hover, and the second-screen flow. Disposable accounts/screens were removed by the runner. Updated guide screenshot was visually inspected.

## Studio delete/clone — November 2

`validation/browser-tool-tests.log`: 16 backend/class-registration checks passed. `validation/browser-tool-toolbar-regression.log`: 30 toolbar, direct-container, unified-menu and menu-caller checks passed. `validation/browser-tool-final-regression.log`: 29 operation, compact-editor, coordinate and toolbar checks passed, including the existing Java clone-class adapter. The targeted metadata-copy check in `validation/browser-tool-key-spelling.log` additionally covers preserved padded child IDs and a field’s reference to an owned object inserted later.

`validation/browser-tool-ui.log`: browser checks passed for Studio tab visibility, required clone values, automatic ID allocation, Cancel, reviewed multi-selection deletion, refresh, CSRF, non-Studio denial and native SQL persistence. A previous overlapping metadata test invalidated a reviewed operation as designed; the final UI pass was run sequentially. The dialog exposes Review again after stale-plan rejection. Tests use disposable native parent/child rows, metadata containers and accounts, with cleanup. No user business records were used for deletion.

The compact Details allowlist excludes BASIC DIM declarations and generated bean/editor declarations as usage evidence. Final installed counts are 85 field controls and 25 object controls; four field property groups and two object property groups retain the 57-pixel row spacing.

## Toolbar tab metadata — November 2

Installed AZ1312 A090 / native `azToolbarTool.toolTab`, with TOOLBAR as dictionary/SQL default. All 6,463 existing tools are TOOLBAR; AZ1312STUDIO01/02 are STUDIO and reference the bounded class callers. Standard tool forms expose Tool tab in their rendered content (MASTER uses TABCTL; ADMINS uses ADMINS). The shared Studio actions read tool records, and per-browser tools are routed by category; non-Studio users cannot launch Studio actions.

`validation/toolbar-tab-tests.log`: 28 dictionary/schema, backfill, category routing, standard writer, form exposure, toolbar and menu checks passed. `toolbar-tab-editor.log`: form exposure passed independently. Both installers were rerun successfully with zero schema changes (`toolbar-tab-idempotent.log`, `toolbar-tab-entrypoint.log`). `toolbar-tab-ui.log`: browser confirmation, clone/delete persistence, metadata tool IDs/categories, CSRF and non-Studio rejection passed; disposable data/accounts cleaned up. Java’s TOOLBAR-only loader/shortcut/default filtering is tracked as pending in DEVELOPMENT and the Java generator gap analysis. No Java source was changed.

## Deleting a desktop/mobile alternate — November 2

The reported HR7020LOGMOB container was referenced by HR7020LOGTMP’s AZ1039 A038 alternateFrameId. Preview now distinguishes that optional counterpart link from blocking foreign references: it lists clearing the link while preserving the referring container. No general forced unlink is enabled. The counterpart row is locked and fingerprinted; confirmation must acknowledge the reviewed link changes. Cleanup, trace and deletion are one transaction. Blocking references now identify example referring record keys.

`validation/mobile-delete-regression.log`: two targeted checks passed, covering both-selected planning, no mutation during preview, counterpart stale-row rejection, required reviewed-link acknowledgment, injected-delete rollback, successful cleanup preserving the desktop, and continued blocking of unrelated references. Disposable fixtures were removed. `validation/logmob-delete-preview.log`: real browser preview showed exactly three deletions plus the highlighted optional link cleanup. Cancel was used; SQL verified both HR7020 containers and their alternate links remained unchanged. The preview screenshot was visually inspected.

## Opt-in reference clearing — November 2

`validation/reference-clearing-tests.log`: four targeted checks passed for generic opt-in clearing with a preserved referring container, preview-token invalidation when changing the flag, blocking required SQL relationships, protecting identities/read-only fields, and the existing optional alternate-frame stale/rollback/acknowledgment checks. The checkbox is off by default; enabling/disabling it rebuilds the plan. Preview explicitly lists each affected record and cleared field. Java `beanAll.deleteData` / `clearForiegnLinks` supplied the behavior reference; the web keeps SQL constraints and Studio authorization in force.

`validation/reference-clearing-ui.log`: the real browser checkbox/preview cycle and confirmed deletion passed on disposable referenced containers. It verified off-by-default behavior, explicit preservation messaging, rebuilt plans when toggling, reviewed-link acknowledgment, browser refresh and native SQL target deletion with the source record preserved. Fixtures/accounts were cleaned up. `reference-clearing-identity.log` additionally verifies that the full-key A000 mirror cannot be cleared. SQL CHECK rejection is returned as a no-changes constraint error.

## Browser refresh after delete/clone — November 2

`validation/browser-mutation-refresh.log`: real browser checks passed for a 26-record filtered/sorted fixture. Deleting the last-page record refreshes even when the route descriptor object is replaced and clamps to the nearest valid page. Matching clones update counts and appear on the appropriate page without resetting search, structured filters, sort, or page/history state. A clone outside the active filter remains excluded. Native SQL confirmed three clones and one deletion; fixture rows/accounts were cleaned up. The shared refresh clears definition caches before asynchronous navigation checks, refreshes the currently visible browser, and avoids refreshing a different session or interrupting a non-browser view.

`validation/browser-mutation-metadata-refresh.log`: the metadata deletion/reference-clearing browser check also passed through menu/catalog reload and route re-resolution, with SQL confirming target deletion and preservation of the cleared source. All JavaScript syntax and whitespace checks passed.


## Create record toolbar — November 2

`validation/create-final-tests.log`: 33 focused tests passed, covering toolbar dispatch, real class targets, native/BDK blank launches, disabled missing editors, specialized-command preservation, key mirrors and removal of duplicate Create target authorities. Installer plan/apply/idempotence reports record 779 normalized tools and 268 additions; a rerun adds zero. A private application-database backup was taken before mutation (`create-toolbars-backup.log`); its dump is outside Git.

`validation/create-record-ui.log` records Chromium create/cancel/save checks with disposable accounts and records. The native test selects an existing row, confirms blank Create and no opening/cancellation insert, saves a SQL-assigned key and checks the filtered browser. The BDK test saves a composite-key Screen Form through its actual Java-compatible class. Container creation uses the standard Container Frame editor. SQL checks confirm the original is unchanged; fixtures are removed. Java source coverage is recorded separately; Java execution was not tested.

## Metadata backend focus calls — November 2

`backend-calls-tests.log` covers camel-case defaults, existing/manual-name preservation, real metadata dispatch, returning multiple changed fields, missing/outside code no-ops, dynamically discovering a newly added class file without generation, and existing toolbar behavior. `backend-focus-ui.log` checks actual description blur, SQL Name display, normal Save and SQL persistence with a disposable dictionary field. An intentionally delayed call verifies immediate Save waits for its result. Reopening and changing an existing description preserves SQL Name. Test fields/accounts/traces are removed; no physical business column is added by this test.

Final focused results: 15 backend/toolbar tests and six class-compatibility tests passed. The keyboard notification check also covers text, numeric, checkbox, select and multiline controls; it now waits for login bootstrap to finish before installing its isolated fixture.

## App-side call notation and off-screen changes

No Java conversion was performed. `validation/call-notation-backup.log` identifies a consistent private bdk-only backup taken before updating the app example; no migration archive was dumped.

The initial full discovery ran 483 tests: 481 passed, and two outdated assertions failed. The application-surface check incorrectly prohibited any reusable/unattached content frame (AZ1033WSTYLE and HR7020LOGMOB already existed); it now checks only application-owned surfaces. The legacy-launch check assumed all 491 original targets remained direct links, although the previous Create migration moved 12 to canonical Java frame-class references; it now verifies every original target through its correct authority. Neither fix deletes data or relaxes runtime access checks.

`validation/call-notation-final-tests.log`: 65 tests passed after those corrections, covering new/current/imported hidden-field Save, Cancel/discard, session/record binding, forged hidden inputs, protected identities, stale current and related records, related-write rollback, scalar/object/array/nested-call results, noneditable-control defaults, missing-method no-ops, before/after focus, frame actions, browser toolbar dispatch, and prior default/toolbar/navigation behavior.

`validation/call-notation-ui-final.log`: real Chromium checks use a disposable metadata screen and dynamically added backend module/class records. They verify returned default values, focus-gained and lost calls, partial returned objects, a hidden property absent from browser values, a custom action button, normal Save and cancellation of subsequent changes. SQL independently confirms hidden and visible fields were saved together and cancelled changes were not saved. Test metadata, backend module files, business rows, traces and accounts are cleaned up. The earlier combined UI log and existing field-metadata blur check provide additional evidence.


Lifecycle coverage additionally verifies header/tab initial calls, tab leave/entry, server-side before-write changes, after-write pending edits, close, missing routines, before-write rejection and honest reporting of post-commit errors. The final browser fixture exercises initial, before-write, after-write and close hooks with metadata-backed class records. It confirms that after-write hidden changes prevent automatic close, a second Save persists them, and close proceeds once clean. A simulated failed focus request blocks Save until a successful retry. SQL confirms subsequent cancellation preserved the saved values. Parameter/default widths are checked against both AZ1002-derived SQL definitions and actual native columns; no existing expressions were rewritten.

`validation/call-notation-field-meta-ui.log` reruns the original azField description/SQL-name workflow against the final implementation: blur, delayed-call immediate Save, SQL persistence and preservation of an existing field’s SQL name all pass.

Selected-table schema maintenance checks: `test_schema_maintenance.py` covers Studio/context authorization, saved-record selection, server-selected table authority, CT/non-TEXT conflicts, key widening rejection, lossless type changes, and zero DDL for a blocked plan. Existing dispatcher/call tests and shared SQL dictionary tests are also rerun. `tools/check_schema_maintenance.py` registers an isolated native table, checks a no-op, widens VARCHAR while preserving its row, rejects narrowing, adds a missing optional column, recreates the fixture from its complete native declaration, and removes its own metadata/table. `tools/run_schema_toolbar_check.py` uses disposable credentials and real Chromium to select AZ1791 in the Tables browser, click the metadata-defined Update schema tool, verify the no-op result and status message, and stay in the browser. The initial UI run had a test-selector timeout because the shortcut is part of the button name; the check now uses the tool metadata ID.

The active database was backed up before the installer at `/home/devuser/backups/schema-maintenance-20261102/bdk-20261103T032936Z.sql.gz` (SHA256 `37513b47854290c0a8a1edf0213408c680483e16fd4b3ad7f3e0a60e0c1d94bb`); no migration archive was included.

Final results: `validation/schema-maintenance-tests.log` records 35 passing focused regressions. `validation/schema-maintenance-native.log` records the disposable SQL integration checks and cleanup. `validation/schema-maintenance-browser.log` records the passing real toolbar invocation and displayed no-op result. The installer was rerun successfully and the registered method resolves from its class record.


## Details content-frame navigation

`validation/details-content-selector.log` passes the extended Chromium editor regression: header/tab choices come from the container metadata, switching re-scopes child fields, unsaved edits block switching without losing values, saved grid/pixel positions survive refresh, nested child saves retain GUI return, and returning to GUI uses the frame selected in Details. The isolated two-screen fixture and disposable account were removed. The updated help screenshot shows the new selector. JavaScript syntax checks and source diff checks passed.


## Setup keys / MD01 Notes

`validation/setup-keys-ui.log` passes the UI-only parent/child flow: saved SQL name is required, cancelling adds no fields, review precedes creation, parent segments are copied with the requested child size, A001 and MD01 are created, repeated setup preserves existing fields, and Update schema/Build interface produce working editors and browsers. Both records were reopened after a full page reload, and independent SQL reads confirmed primary keys and multiline TEXT values. All owned fixtures/accounts were removed.

`validation/setup-keys-regression.log` passes 120 targeted tests spanning schema compilation, both SQL writers, native MD binding, backend calls, browser queries/columns, save lifecycles, authentication, permissions and toolbar links. `validation/setup-keys-final-recheck.log` passes all nine focused tests after the final input-shape and key-plan refinements. The MD SQL test checks whitespace, optimistic version conflicts and unchanged legacy snapshot arrays. `validation/setup-keys-editor-links.log` verifies generated Edit/default actions; the generator now fills their missing direct links while Create remains class-based. The three retained earlier examples were repaired without changing their business rows or layouts. Java source was not changed; MD-prefix exclusion is gap G25.

`validation/setup-keys-md-query.log` additionally passes 28 MD/query-adapter/browser-filter tests. Native MD query projections preserve SQL NULL behavior and work with text filters on record-backed tables; non-MD native query bindings retain their existing adapter requirement.


## Table Add Field

`validation/add-field-regression.log` records **96 passing tests** across field creation, schema authoring/maintenance, SQL dictionary, native MD binding, backend calls, browser queries/appearance, defaults and frame commands. Coverage includes concurrent identifier allocation, duplicate detection, Java-safe names, type defaults and protection against undeclared occupied legacy slots.

`validation/add-field-ui.log` passes the real Chromium flow: create/save a table, Setup keys, cancel Add Field, add character/numeric/C5/Boolean/CT fields through the lookup, reject a duplicate while retaining entries, return to the Table form, Update schema, Build interface and save/reopen a record after full reload. Independent SQL verifies all eight field identities, Java flags, matching schema, leading-zero C5, decimal precision, Boolean and long multiline TEXT. Owned metadata, table, records and temporary account were removed. `validation/add-field-install.log` records the installed class/button metadata.


## Metadata save-return performance

Grouped cache / startup follow-up: `validation/grouped-cache-final.log` passes 52 cache, query, permission and SQL-backed fixture tests. Coverage includes transitive cached-child dependencies, empty selectors/inserts/deletes/renames, separate access identities, concurrent misses, a changed publication during validation, source/infrastructure fallback and startup cancellation/ordering. Real SQL and GUI-designer help edits refresh the owning frame while preserving the unrelated Table editor token and avoiding a menu rebuild. Browser-column edits leave a separate lookup cached. The measured post-field-edit menu validation/retrieval was 1.6006 seconds, including source/schema/dependency checking; the full menu compiler was not invoked. This is a component measurement, not complete Save latency.

`validation/grouped-cache-save-tests.log` passes 68 save, SQL bean, lifecycle, frame command and positioning checks. One obsolete assertion expected missing Java hooks to block Save; it now checks the already-established warning-and-save behavior. Synthetic fixtures clear the new cache explicitly. `grouped-cache-menu-tests.log` preserves the earlier 62-test menu/cache run. All disposable metadata/source/SQL fixtures are removed by their test cleanup. No persistent SQL table, column or application screen definition is added by the cache implementation.

`validation/cache-startup-live.log` records the deployed server's automatic startup worker, completing in 55.642 seconds with four access-profile menus, 72 editors, 72 browsers and 72 lookups, and zero failures. It ran while the HTTP service was available and without a login. `validation/grouped-cache-live.log` then checks a disposable account with the real user's access context: the first authenticated menu HTTP request took 0.0877 seconds, returned 4,086 launchable routes, and both AZ1001MASTER and AZ1002MASTER returned warm frame hits. Anonymous access remained unauthenticated and the disposable session/account was removed. The Cloudflare session endpoint also returned HTTP 200. These are local observations, not guaranteed timings on other hosts or networks.

November 4 follow-up: `validation/optimization-comparison.json` records three alternating before/after fresh-process runs using `tools/profile_metadata_return.py`. The baseline ERP package was copied to a temporary directory with the four changed modules restored from `89d68ca`; the optimized package used the working source. All six runs observed the same metadata revision and identical hashes covering menus, routes, screen permissions and table permissions. Median cold menu time changed from 12.3189 to 11.3873 seconds (7.6%); warm menu was 0.0340 versus 0.0346 seconds. Cold Table form was 1.3188 versus 1.3020 seconds, with both warm at 0.0090 seconds. No meaningful form or warm-menu speedup is claimed. Earlier single exploratory runs overlapped metadata-changing regressions and are excluded from this comparison.

`validation/optimization-tests.log` covers the query cache, revision changes, unsupported-query rejection, unexpected-error retry, qualified/ambiguous aliases, selected-browser membership filters/order/caps, production permissions, menu generation and pending-schema isolation. The initial 46-test suite passed before the alias-index change; the final focused suite checks the final alias implementation. This pass changes application source only; it adds no SQL tables, fields or application definitions. Regression fixtures restore their temporary menu edits.

`validation/metadata-return-before.json` and `metadata-return-after.json` compare the committed source with the optimized source in fresh processes against the same unchanged database revision, using request-scoped SQL connections. Cold Table form compilation changed from 2.4876 to 1.5517 seconds; cold Studio menu rebuild from 14.9175 to 6.8534 seconds. Warm calls remained approximately 9 ms and 36–39 ms respectively. Menu, route and screen/table permission descriptors have identical SHA256 hashes. These are component timings, not a complete browser Save latency or a statistically repeated benchmark. `tools/profile_metadata_return.py` reproduces the read-only measurement.

`validation/metadata-return-tests.log` records 154 passing regressions covering SQL writers/schema validation, backend calls and save lifecycle, creation, clone/delete, menu permissions, native access and temporary objects. `metadata-return-query-tests.log` records 19 focused tests after the final query projection change, including equivalence of consumed field slots, revision invalidation, archive exclusion equivalence and lazy compilation. `metadata-return-client.log` verifies concurrent refresh requests and distinct saving/committed status. The SQL preview now derives its ephemeral value without writing session-object rows. No schema migration or application definition changes are part of this optimization.

After deployment/restart, `validation/metadata-return-live.log` passes the real HTTP native save check: create, stale-version rejection, CSRF rejection, lower-privilege rejection and deletion of the disposable fixture.


## Add Field dimensions and lookup search

`validation/add-field-dimensions-tests.log` records 63 passing regressions: type-specific length/precision, zero precision, invalid dimensions, A/N allocation, duplicates, schema compilation/maintenance, native and record-backed lookup search, browser queries and production scope. SQL checks include binary Unicode lowercase conversion and literal wildcard escaping; all owned fixtures were removed. `validation/add-field-dimensions-client.log` tests type switching, hidden/disabled irrelevant inputs, required decimal precision and omission of hidden values using active type-policy fixtures. DbFixFields.upsertField uses maximumLength for character types, maximumLength+1/dataPrecision for numeric/decimal, and omits dimensions for DATE. No Java code or metadata records were changed. The existing full browser test helper was updated to choose type before filling relevant dimensions; this pass did not rerun that full UI script.

`validation/lookup-search-live.log` verifies the deployed authenticated AZ1028 lookup returns identical results for C0 and c0; disposable accounts were removed.


## Table header and clean tool launch

`validation/table-header-install.json` records the metadata-only layout update across MASTER/JAVAED/CREATE/ADMINS/W00001. `table-header-tests.log` passes 26 focused header/schema/call/command tests; `table-header-final-tests.log` rechecks the layout against retained AZ1791 rather than depending on a user's temporary table. All eight Definition properties are active in the header, their prior controls are inactive, and Columns is the first/default visible tab.

`table-tool-context-live.log` reproduces the launch failure caused by an expired in-memory call context and verifies that a fresh context launches Add Field and Setup keys without creating fields. `table-tool-context-client.log` checks the new clean-record reset and preservation of dirty/unrelated caller contexts. Manual browser inspection confirmed the header/Columns layout and Add Field opening on AA1001; no changes were saved to that table.


## Table Save stays open

AZ1039 N003 / isCloseOnSave was already compiled into commandPolicy.closeOnSave and honored by the standard command dispatcher. The Table header installer now sets it off on all five authoring variants. `table-keep-open-tests.log` passes ten metadata/command tests; `table-keep-open-client.log` verifies both close-policy values and the existing pending-change/post-save-error protections. `table-keep-open-browser.log` records a real UI Create/SQL-name/Save/Add Field flow without returning to the browser. Independent SQL confirmed the saved name; the disposable table definition, trace and accounts were removed, and no physical table or field was created.


## Add Field foreign references and composite keys

`validation/add-field-foreign-regression.log` records 74 passing regressions across foreign and ordinary field creation, native SQL schema/writers, lookup/query bindings and backend calls. `add-field-foreign-final.log` passes the final three tests, including Java data-family compatibility and archived-target rejection. The full foreign integration creates Customer and Bill-to references, a native C5/BIGINT reference and a three-part Module/Table/Field reference; it rejects incomplete or inconsistent mappings and stale metadata, applies the schema, generates the interface, checks complete lookup components and native relationship traversal, and saves an optional-reference row. All owned SQL tables, metadata, generated menus/classes/screens and sample data are removed.

`validation/add-field-foreign-client.log` verifies Save is disabled for missing/incomplete/inconsistent parent mappings, cancellation makes no field, and the complete mapping submits the target and metadata revision with inherited dimensions. The earlier dimension-switching test also passes. `add-field-foreign-ui.log` records the real browser Customer BillTo selection: inherited C1/VARCHAR(6), disabled Save until selecting A002 Customer ID, successful A003 creation and return to the same Table form. Independent native SQL evidence is in `add-field-foreign-ui-data.json`; all fixture records/accounts were removed. These are AZ1002 application links, matching Java beanAll.findLinks/key-segment conventions; SQL FOREIGN KEY constraints and Java source are not rewritten.

`add-field-foreign-query-final.log` additionally passes 28 browser/query tests, including precedence of physical constraints over conflicting metadata links.

### Contextual foreign-key lookups (2026-11-03)

Java reference: `rise/editAZ1018MASTER.java`, Index lookup handler around lines 3310–3329, passes the current module/table as conditions and assigns only the returned index ID. The app now derives the same preceding-key restrictions from the field's metadata components. Search, pagination and lookup Edit use the same server-derived scope; incomplete mappings and missing parent values fail closed. Existing protected keys are reloaded rather than accepted from submitted values. Selecting a child never overwrites its parent fields.

`test_field_lookup.py` covers scoped search/pagination, protected-key spoofing, out-of-scope Edit, stale metadata, incomplete mappings, missing parents and unique active foreign controls. `work/test_lookup_selection.cjs` covers client selection safety, unchanged parent values, exact numeric normalization and stale owner handling. No Java sources were modified.

Result: 34 focused Python regressions passed, client selection checks passed, and live HTTP checks returned 48 scoped indexes while rejecting cross-parent Edit with HTTP 403. The relationship-tab installer was repeated successfully without duplicating active controls.

### Creating records from lookups (2026-11-03)

`test_lookup_create.py` creates a disposable Browser without columns, opens its first new Column with all three parent segments, verifies related parent beans and protected controls, rejects parent tampering at evaluation and Save, writes through the normal frame writer and verifies the refreshed scoped lookup. Cancellation inserts nothing; creation requires the table's create capability, and contexts belong to the initiating session. `test_native_embedded.py` covers the same parent initialization for native child records. Java reference: `rise/lookupAll.java` `editAction` (MASTER frame construction/init), and `rise/editAZ1318MASTER.java` constructors plus parent-key field enablement.

Live browser validation: opened disposable Browser AZ1018CRTEST with zero columns, chose Create record without a selection, confirmed protected parent values, entered Column 990200 with its field binding, and saved. Save returned automatically to the parent Columns tab, which displayed the new row and a count of one. The disposable Browser, Column, accounts and test traces were removed afterward. Focused regression suite: 40 passing checks; additional contextual popup/native creation checks also passed.

The embedded Columns header now exposes Add column directly, using the existing authorized Create action. It remains visible while loading and when the parent is unsaved; disabled states explain the reason. `work/test_embedded_add_button.cjs` verifies empty-list availability, unsaved-parent guidance, read-only restrictions and no duplicate Create tool.

Browser editor coverage now explicitly checks Tool Buttons (AZ1312) and Actions (AZ1918), as well as Columns. Both use the shared embedded component and display Add record. Their new editors inherit the verified parent: Tool Buttons uses the referenced toolbar, while Actions uses the browser itself. The client checks render both generic Add buttons and the server test opens both editors without inserting records.

### Browser Save reference policy (2026-11-03)

Traced attempted Browser AA1001MAIN00: no row existed in azBrowser. Table AA1001 had no index/toolbar definitions; both Browser defaults were MASTER. The shared writer's blanket foreign-reference existence check rejected the missing Index. Per the requested policy, foreign-reference checks belong only in explicit table on-save code and the custom Add Field workflow. The generic writer now permits unresolved references, including numeric SQL codec fallbacks, while preserving known legacy identity remapping, field types, complete keys, schema guards, and physical database constraints. Table-specific lifecycle code and Add Field validation remain active.

Verification: 12 SQL writer tests passed, including unresolved text/numeric references, known identity translation, physical FK enforcement and rollback. The existing on-save lifecycle and custom Add Field checks passed; five incomplete-key/codec checks passed. A guarded AA1001MAIN00 save reached SQL insertion with the missing MASTER references and was intentionally intercepted without inserting the user record.

### Embedded C5 child allocation (2026-11-03)

Java reference: `rise/editAZ1318MASTER.java` ADD_RECORD calls `getKey.get` with every parent segment; `rise/handcode/getKey.java` uses the highest sibling ID plus table Sequence Interval, falling back to 1. User chose this exact Java rule over the initial rounding example. Checks cover scoped maximums (other parents do not affect allocation), empty lists, zero/negative intervals, complete composite C5 eligibility, known SQL identity conversion, simultaneous native saves, two bean editors sharing a suggestion, manual ID overrides, key-width exhaustion, and no insert on Cancel. Existing embedded Create, native child and backend-call regressions remain applicable.

Results: 33 focused regressions passed; after adding legacy parent-identity translation, 22 child-create/SQL-writer checks passed. The automatic first-column Save passed with no manually supplied ID. A live authenticated /api/embedded/launch → /api/frame/evaluate check preserved parent segments and returned Column ID 1900 using interval 100; the check created no business record.


## Frame save registration and class-backed Edit (2026-11-03)

`validation/frame-class-live-smoke.log` passes two HTTP checks against the restarted local application: login/logout/session expiry and authenticated menu/route/CSRF behavior. `frame-class-copy-fixes.log` passes the three targeted clone, mobile-delete and optional-reference-clearing checks.

The initial 42-test save regression had one failure: an unnecessary no-op AZ1039 rewrite. It was corrected; both focused no-op checks passed in `frame-class-noop.log`. The original log remains in `frame-class-save-initial.log` so it is not mistaken for a clean run. The earlier six registration tests passed in `frame-class-registration-initial.log`; the final run includes eight tests, adding mobile and browser cloning.

The separate legacy catalog audit in `frame-class-catalog-audit.log` has two errors in `test_create_tools` from an existing class mismatch: EDITAA9001MASTER (Site) points to AA1001MASTER with filename editAA1001MASTER.java. The implementation preserves that data pending an explicit choice about the redirect. This is not a clean full-catalog audit, and the on-save conflict guard intentionally refuses to overwrite a conflicting canonical class.

Final focused regression: `validation/frame-class-final.log` passes all 37 tests across automatic registration, browser clone/delete/reference clearing, toolbar actions and container links, and the child-browser GUI designer. Runtime files were deployed and the local application restarted successfully.


## Build interface choices and child lookups (2026-11-03)

`test_table_interface.py` creates two disposable metadata/native tables through Setup keys and Update schema, builds their interfaces, verifies Save/Edit/Create/Clone/Delete metadata and the frame class, and checks that no menu entry was created. The child lookup returns only the selected parent's row even without a physical SQL foreign key. Rebuild tests skip then add new controls/columns, preserve an edited absolute position, and confirm repeated generation does not duplicate the parent tab or tools. The Chromium companion runs from the real Tables browser toolbar, exercises Cancel/skip/add/repeat and saves a new record using the generated Save button. Fixture tables and accounts are removed afterward.

`validation/build-interface-ui.log` passes the complete initial integration/browser check. The subsequent broader run in `validation/build-interface-regression.log` passes 32 embedded-lookup, toolbar and backend-dispatch tests; its one error was an overlength custom label in the expanded test fixture, before generation. The fixture label was shortened to the declared database limit.

`validation/build-interface-preservation-final.log` passes the corrected expanded integration check, including the occupied custom default-action slot, no duplicated tools after UI rebuilds, and the generated Save operation. Together with the 32 passing related checks above, all 33 relevant tests have passed after correction. The running app uses the final runtime files.


## Short/padded frame drag and Details (2026-11-03)

`validation/padded-frame-editor.log`: all 16 focused designer, Details metadata and grouping tests passed. The new live Chromium regression opens a disposable container with a padded short ID, drags the real AA1001 MAIN content from the palette into its tab control, saves/reloads, opens Details, changes content selection, returns to GUI and opens Details again. It compares the shared AA1001 content/field/object records before and after, confirming no changes, and removes the disposable container/content/class and accounts. A no-op save also preserves the original physical padded key and all serialized values.

`validation/editor-switcher.log` passes the GUI/Details context, dirty/save guards, selection identity and checkbox/radio encoding test. Its extraction marker was updated for the existing Details-selector declaration so it executes the current switcher code.


## Workflo selected-browser Launch (2026-11-03)

`validation/selected-browser-final.log` passes 28 selected-browser, production, menu-render and toolbar checks. Its live HTTP/Chromium test selects AA1001 MAIN and AA9001 MASTER from the actual Workflo Browsers route, presses Launch for each, and waits for the correct browser and record list to render. Short SQL-padded browser keys are normalized only at the public route boundary. No application/browser records are changed; test accounts are removed.

`validation/selected-browser-initial.log` contains the earlier broader run: its one failure was a test URL containing an unencoded space in ADMIN BROWSE, before the endpoint was called. The corrected final live check above uses URL encoding and actual trimmed list keys. `validation/selected-browser-adapter-final.log` separately passes all six adapter checks, including explicit production-reference precedence, exact-expression matching, single selection, hidden/security restrictions, default MASTER and source catalog cap/filter preservation.

G26 in the Java generator gap analysis records the unchanged Java class/tool identity, the pre-change unavailable adapter and remaining runtime parity scope. The Java source review and fingerprints are in `validation/selected-browser-java-compatibility.json`; no live Java equivalence test or ERP code modification is claimed. The user confirmed Menu override has one edge-case use; that parity fixture remains deferred.

`validation/selected-browser-security-final.log` passes the remaining 12 production-menu and session/authorization checks against the final runtime. Together with the 28-test final run, all 40 relevant checks passed. G26 records the user's clarification that Menu override is a single edge case.


## Missing Java save hooks (2026-11-03)

`validation/missing-save-hook-final.log` passes four tests: before/after Java hooks are skipped rather than invoked; missing backend availability is rechecked without a metadata change; change-review still blocks; and a real AZ1312 toolbar tool saves with SCREEN_CODE ON_SAVE(AZ1312) on AZ1312TABCTL missing. The latter uses the standard seeded lookup-create context, verifies SQL persistence, returned warnings and audit/log notes, and runs Chromium to edit/Save the record and verify that its dismissible note survives leaving the form. Disposable tool/header/accounts and trace rows are removed.

The initial 27-test run (`missing-save-hook-initial.log`) passed 26 cases; its one test error came from attempting to edit read-only parent keys without the required seeded lookup context. The fixture was corrected and all four new tests rerun successfully. The 23 existing save lifecycle/schema tests passed, including implemented validation failure, after-hook rollback and trace rollback. The additional 12 screen lifecycle/backend-dispatch tests pass in `missing-save-hook-call-regression.log`, covering before-save failure and committed after-save failure behavior. All 39 relevant tests passed after the fixture correction.


## Lookup double-click activation (2026-11-03)

`validation/lookup-double-click.log` passes 12 tests: a live Chromium pointer regression plus lookup Edit authorization and native embedded relationship checks. The browser double-clicks a modal row, verifies one Select callback/closure, verifies a rejected async selection remains open without duplicate calls, and double-clicks an embedded child row while the client-visible default action is deliberately Create. Only the authorized Edit action opens the existing child. A second case disables Edit and confirms no fallback launch occurs. It asserts no save/designer mutation requests and no JavaScript errors; disposable parent/child data and test accounts are removed.


`validation/dictionary-delete-tests.log` records 24 passing server regression cases across the dictionary delete/recovery, schema maintenance, pending-schema menu, metadata-only field and existing browser-tool tests. Real disposable tables verify deferred field data retention, explicit Update schema removal, surviving records, generated interface cleanup, source-registration removal, actual SQL FK child-first order, metadata-failure compensation, startup restore/completion, and metadata-only table deletion. The browser DOM check verifies SQL table/data counts in review and the post-refresh field schema reminder. Live authenticated requests confirmed Delete selected is enabled on AZ1001 and AZ1002; no user table deletion was executed during that smoke check.

### MAIN workspace checkpoint

- The additive install preserved all **168,540** preexisting records in its affected metadata catalogs. Extensions and annotation updates touched only newly created MAIN records; original screens and menus remain in place.
- `tools/check_main_workspace.py`: **22/22** maintenance views compile with resolved controls, no duplicate active bindings, working Save/Create/Edit targets and no launch gaps. **128/128** metadata properties directly traced in Java `browserAll.java` are exposed; see `validation/browserall-main-coverage.json`.
- `tools/check_main_relationships.py`: **19/19** embedded-list runtime plans have complete parent scope and available MAIN Add/Edit targets, using existing saved metadata as read-only samples.
- `tools/run_main_workspace.py`: actual browser creation of a disposable table, keys and a field; field width edit through a scoped child; schema update; interface generation; browser-column navigation; selected screen/browser/lookup visual-editor launches; generated native record Save/reload; independent SQL width/value checks. No generated menu or Notes screen control. Fixture and test accounts removed.
- Eleven lookup-editor unit regressions, four child-create integration cases and seven field-lookup integration cases passed. The JS context-renewal harness verifies clean saved-form renewal, dirty-edit protection, preservation of new child scopes and returned call feedback.
- The walkthrough exposed missing form-call feedback and stale clean-form call contexts after schema changes; both were fixed and the full walkthrough rerun successfully. Only the final successful log is retained as `validation/main-workspace-ui.log`.

Screenshots are in `validation/main-workspace/`. The new definitions and menu nodes are exported in `outputs/main-workspace-data.json`; business records and session data are excluded. Reproduction and known boundaries are in [MAIN_WORKSPACE.md](MAIN_WORKSPACE.md).

The final visual pass also confirms the Java-only label and existing hover popup on a real MAIN Browser form. MAIN preferred container height is 480 pixels in metadata; longer property groups grow with their content. Existing form dimensions remain unchanged.

The Design workspace navigation pass was checked with real sign-in at 1440px and 390px: the four metadata-defined starting links, five catalog groups, search, selected sidebar section, both preference switches, opening Tables and returning to the workspace passed. The menu regression suite passed 13 tests, and a focused menu-metadata test verifies guidance and sections do not introduce new routes. See `validation/workspace-ux-tests.log` and the `workspace-ux-*.png` captures.


## MAIN refinement and shared presentation, 2026-11-05

`validation/main-refinement/forms-check.json` verifies all 22 MAIN forms, 623 preserved dictionary bindings and hooks/defaults, resolved unique list bindings, and 111,048 unchanged records outside MAIN. `ui-save-check.json` records disposable class creation, cross-tab editing, save and reopen verification; `cleanup.json` records cleanup. The shared shell pass is presentation-only and preserves authored coordinates. This checkpoint preceded the related-column, mobile-generator and authoring-recovery work recorded below; it did not itself resolve those findings.

The combined focused suite passed 32 tests. Live checks covered MAIN navigation, table browser and table form in light/dark themes and a 390 × 844 viewport; the viewport was reset afterward. A metadata-change notice during concurrent regression execution cleared after the tests completed and the page reloaded. The disposable visual-validation account was removed. Evidence: `shared-regions-check.json` and `screenshots/shared-*.png`. These checks are representative, not an exhaustive review of every legacy screen.

## Related display columns, 2026-11-05

The 60-test focused suite passed; a subsequent 20-test planner/presentation check passed after tightening the combined join limit and related-date formatting. Dedicated fixtures verify two customers followed by their descriptions, reordered columns, a missing customer, complete/incomplete composite mappings, chained browser aliases, conflicting aliases, access denial, per-column filtering/sorting, and stable root paging/counts. Four read-only existing metadata configurations were queried against native SQL tables. AA9043MASTER returned 18 records in related-column preview and sorted-browser checks without duplicate joins. No production business records or metadata definitions were changed for these tests. Evidence is in `validation/related-columns/`.

## Mobile generator refinement, 2026-11-05

Focused variant/positioning/layout tests passed; existing Node geometry checks passed. Disposable SQL generation verified reload, no-op save, unchanged desktop except alternate link, preserved defaults, manual mobile edits and overwrite refusal, followed by cleanup. The emitted SQL metadata was rendered by the shared renderer at 390 pixels with no page overflow and one visible group heading. Evidence: `validation/mobile-generator/`. Existing mobile screens were not regenerated.

## Consolidated checkpoint, 2026-11-05

The snapshot recorded for this checkpoint is `backups/bdk-20261105T183557Z.sql.gz` (SHA-256 `fb39f67c265a5b5c2cddbdf5085be476aa8914c68b647ca15ffcf8f7a6bd35f0`). The migration archive is excluded. Commit `660ad99` paired this SQL snapshot, including MAIN metadata, with application source and review evidence. The snapshot does not represent later edits to the live database. The checkpoint restore result is recorded in `backups/restore-validation.json`.

## Authoring recovery and build review

Seven focused tests passed for numeric key aliases/exhaustion, read-only first-call dispatch, stale preview rejection, transactional generation/idempotence, existing-layout append/skip preservation, parent creation/refresh and complete key mapping. Twelve Add Field/foreign-field regression cases passed in the preceding run; a test fixture missing header strings was fixed and its case rerun successfully. See the retained initial log and passing targeted log.

The live browser walkthrough used disposable AZ1797/AZ1798/AZ1799 tables. It verified nested-parent Cancel retains the child, parent Save refreshes/selects the new mapping, child Save persists that mapping and description, first-build Cancel leaves frame/browser absent, confirmed Build succeeds with legacy numeric tool spellings, and the existing-interface path uses the same review. SQL verification checked preserved tool records and unique numeric IDs. Fixtures/account were removed. Evidence and screenshots: `validation/authoring-recovery/`; repeatable fixture helper: `tools/check_authoring_recovery_ui.py`.
