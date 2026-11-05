# Historical prototype implementation notes

This preserves the former prototype README as historical evidence from the import and early implementation stages. **Do not use its commands as a current installation or migration sequence.** Several sections describe replaced views, retired migration stores, old login behavior, obsolete frame-class handling and superseded hook policies.

Use the [repository README](../../README.md), [project charter](../../docs/PROJECT_CHARTER.md), [current work list](../../docs/DEVELOPMENT.md), [restore guide](../../docs/RESTORE.md) and [user guide](../../docs/USER_GUIDE.md). Counts and completion claims below belong to their original checkpoints. In particular, current missing-hook policy records a nonblocking note for absent adapters; implemented validation and write guards still apply.

## Preserved original notes

Generation is local deterministic Python/JavaScript over local metadata and MySQL; it has no LLM service dependency. `work/verify_local_generation.py` exercises representative read-only generation paths with remote sockets/DNS and subprocess.Popen blocked. See `../local-generation-audit.txt` and `../local-generation-verification.json` for evidence and setup/network distinctions.

Site-wide CSS is audited by `work/audit_site_css.py` (audit-only dependencies in `work/css-audit-requirements.txt`). Shared control state colors live in `web/control_states.css`; compact authored geometry stays in the layout stylesheets. The November 1 audit removed conflicting/duplicate declarations and verified all 605 loaded rules. See `../site-css-audit-summary.txt` for scope and evidence.

Menu cards use one shared renderer (`sharedMenuCard`) and stylesheet (`web/menu_cards.css`) across BDK, workflow, administration, search and designer previews. Group layout only controls placement. Icons remain visible; unavailable actions are disabled grey cards with a visible reason; hover and keyboard focus styles are shared. Older card-specific CSS overrides have been removed.

Unavailable browser menu links retain the ☷ browser icon and render as disabled grey cards with the reason displayed. Availability remains separate from the declared destination type; unavailable entries are excluded from launch routes.

## Native-only database and archive — November 1, 2026

`bdk` contains 2,081 metadata-defined base tables and no views or migration stores. Historical C5 tables, raw records, ledgers and backup views reside in `bdk_migration_archive_20261101`, inaccessible to the app account, with a separately verified private compressed backup. The 19 retained support tables have protected metadata definitions. Runtime and generators have no archival fallback; menu and toolbar joins use current tables. See `../migration-archive-summary.txt` for the data findings, checksums and validation evidence.

## Storage contract — November 1, 2026

Imported and subsequently created tables must both have SQL metadata and typed native SQL base tables. Import provenance must not select different generation, lookup, editing or persistence behavior. Metadata drives the common runtime definitions and cache invalidation for all tables. Retained original import bytes are archival evidence, not the intended operational record store.

Physical conversion and schema-definition convergence are complete: all 2,081 retained tables use one compiler from the standard SQL dictionary and normalized relational SQL attributes. SQL names, types, sizes and precision no longer come from JSON schemas or frozen journal descriptors. Both form layouts save through `/api/records/save` and the shared SQL row writer. Compatibility codecs preserve older key spellings and undeclared slots. Schema drift blocks saves; renames/incompatible changes require explicit data-preserving migrations. The full comparison now verifies all 2,081 tables / 48,262 fields. See `../dictionary-schema-unification.txt` for details and remaining date/key/business-rule work.

## Parent/Child interface test workflow — November 1, 2026

The Parent editor now has a Children tab declared through AZ1439/AZ1033/AZ1633 and an AZ1003/AZ1004/AZ1303 lookup. It uses the shared embedded browser renderer and server endpoints. Its SQL scope comes from the saved parent's declared foreign-key relationship. This follows Java `lookupAll` and the generated workorder tab's parent-condition/index/refresh sequence. Native SQL bindings now work in the same lookup column and index machinery. Cross-parent selections and forged parent keys are rejected. Four live SQL tests in `test_native_embedded.py` supplement the eight existing embedded-browser tests. The remaining compatibility storage adapter is covered by the storage contract above.

Open **Applications → Design and administration → Interface tests**. Both entries now open working browsers with Edit and New record actions. Parent test records use AZ1791 / `interface_test_parents`; Child test records use AZ1792 / `interface_test_children`. Their dictionary, browser columns and edit/create frames are registered in AZ1001/AZ1002, AZ1018/AZ1318 and AZ1033/AZ1039/AZ1333. Runtime definitions use the existing caches and SQL writers; there is no dedicated test-form renderer.

Four parent and five child samples are retained, including a linked pair created and saved through the browser. The Child form’s Parent lookup returns a real numeric key and displays the parent name. Keys allocate on Save. The database enforces the parent relationship, nonnegative quantities and unique sample codes. Rerunning `install_interface_tests.py` adds missing seed samples while preserving existing sample edits and the browser-created records. It rejects schema drift and preserves the metadata version on a no-op run. This setup registers the physical test tables; interactive creation of arbitrary physical SQL tables remains a separate capability.

All SQL controls now use the shared dictionary definitions; native decimal controls use its declared precision/scale. Native numeric relationships use SQL record keys rather than the imported-record padding adapter. Validation covered 12 native backend tests, 13 control tests, 9 frame tests, authenticated HTTP create/edit/lookup/conflict/permission checks, and actual browser Save for both tables. See `../interface-tests-implementation.json` for registration details.

## Generate a mobile layout from the view switch — November 1, 2026

When Mobile is selected without a linked variant, Studio users see **Generate mobile layout…** next to the mode selector. Choose a frame ID and canvas width, then create the linked mobile metadata. The current record is reopened in the generated layout. Save or discard record edits first. Users without Studio access can use existing mobile layouts but cannot create shared designs.

Conversion stacks sibling panels and fields in source reading order, preserves nested groups, places labels above inputs, clamps field widths, and gives embedded browsers their own vertical slots. Deep groups stop adding indentation to preserve control width. Bindings, defaults, tabs and actions are copied; mobile tabs inherit the linked desktop frame’s tab permissions; desktop content is unchanged. Review unusual screens in Edit layout. Generation is explicit and persisted, then normal metadata caches handle reuse.

## Save lifecycle and tab permissions — November 1, 2026

The metadata SQL writer now runs named BEFORE_SAVE and ON_SAVE adapters, Java-compatible phone formatting, server revision stamps and AA9088 application tracing in the same transaction. A hook or trace failure rolls back the record. Field validation errors return field-specific messages. Shared tab permissions control visibility and editing on both the server and screen. Definitions remain cached until metadata or access configuration changes.

The hook inventory recognizes 59 of 419 declared assignments; the remaining domain routines explicitly block affected saves. Pricing, workorder processing and automatic default-address creation still need adapters. See `../save-lifecycle-implementation.txt` and `../save-lifecycle-inventory.json` for exact coverage and source evidence.

Validation: 294 regression tests passed before the final lookup correction; all focused lifecycle, preview and control tests passed afterward, plus HTTP transaction checks and composite lookup tests. A live AR2011ADMINS BillTo save and reopen verified the formatted phone, State IL, combined address and two transactional trace records. Disposable fixtures were removed. The browser check also exposed and fixed stale-control/composite-key lookup selection.

## SQL record writer and metadata cache — November 1, 2026

The generic form Save now writes imported table records to MySQL through `erp/beans.py` and `/api/records/save`. Native adopted tables retain their SQL writer. Older draft-only descriptions below document earlier stages and no longer describe ordinary form Save.

Bean descriptors are compiled from AZ1001/AZ1002 and cached by metadata version. They map keys and typed values to the current SQL storage; no per-table Python/Java source files are generated. Converted tables update named SQL columns and their compatibility snapshots in one transaction. Original imported raw bytes and undeclared array slots are preserved. Named base tables immediately expose the changes. Single owning C5 keys allocate on Save through MySQL AUTO_INCREMENT; compound keys retain supplied numeric child components. SQL constraints, field validation, optimistic record versions, metadata tokens, command authorization and disabled-field checks apply. Verified loaded related beans can participate in the same transaction; unresolved related records are not created implicitly.

Screens now check their compiled-container cache before assembling metadata. Content definitions and menus already have metadata-version caches. The browser caches frame definitions, checks the current metadata/access version, and refreshes definitions after detected changes. A dirty instance stops Save when its metadata changes so edits can be reviewed. Layout override saves now increment the metadata epoch too. Record state and versions remain per instance, outside shared definition caches.

This is a generic SQL persistence path, not execution of arbitrary Java code. Configured Java save hooks use named adapters; unported hooks and composite command routines block Save explicitly. Unknown controls, sensitive-field editors, unverified references and unsupported numeric timestamp encodings are not silently written. Existing generic imported-record Delete remains unavailable. Original BDK files and the Java application are unchanged.

# BDK metadata runtime prototype

Open **http://127.0.0.1:8766/**. This address is intentionally stable. Sign in using an imported BDK login-enabled account and its password. The default workspace is now the application's menu, not the screen catalog.

## User workspace and navigation

Menu pages and lines are interpreted from AZ1007 and AZ1307. The runtime checks the user group against page and line requirements using the comparison found in AZRTN009.PUB. Navigation only exposes reachable pages. Supported AZIN0000 entries open a searchable, paginated browser with columns from AZ1318; choosing a record opens its mapped AZ1033 screen. Breadcrumbs, application shortcuts, task search, back-to-records, and sign-out work without menu-number entry. Unmigrated legacy routines are shown as unavailable and are never executed.

Application studio is available only when the user's group meets the imported AZ05 page requirement. Its access is checked by the server for layouts and SQL projection operations. Screen and lookup endpoints also check the user's reachable menu scope; hiding controls is not the permission boundary.

Eligible HR7020 accounts (N024 = 1 with a nonempty legacy password) are seeded once into separate web accounts using salted scrypt hashes. Existing ERP passwords and records are not changed. The legacy PET010 password-skip is deliberately not reproduced. Sessions use random tokens stored as hashes in MySQL, HttpOnly/SameSite=Strict cookies, an eight-hour absolute expiry, a thirty-minute idle expiry, and CSRF tokens for writes. Five failed attempts lock an account for five minutes. Logout revokes the current session. Drafts belong to their signed-in user and cannot be overwritten by another user.

The current company and location are shown from the imported user defaults. These are snapshot context; multi-company data partitioning and comprehensive row/field security have not been ported. This remains a localhost development prototype, not a production authentication deployment.

The application has one shared renderer, not generated HTML per screen. Its catalog comes from AZ1033; fields from AZ1333 and AZ1002; lookup columns from AZ1318; tabs from AZ1439. The screen cache checks metadata revisions and per-screen override revisions on every definition request, and HTTP ETags allow the browser to reuse unchanged definitions. Database triggers invalidate definitions after direct metadata edits. The first implementation invalidates conservatively across all metadata rather than maintaining a fine-grained dependency graph.

Use **Edit layout** to store titles, labels, rows, column ordering, group headings, spans, and column counts in MySQL. Saving immediately renders the revised definition. No frontend build is required. For migrated tables, **SQL projection** reviews the published physical-table mapping; it must not recreate the old view. The following describes the historical projection convention: Its name comes exactly from AZ1001 string[3] (SQL Name), preserving case; columns come from AZ1002 string[3]. For example, AA9001 becomes `aaSite`, with `siteId`, `siteDesc`, and `settingsId` columns. Missing, invalid, duplicate table names and conflicts with runtime storage tables produce validation errors. Existing `erp_<legacy_id>` views are retained as compatibility aliases when their canonical view is applied.

Related fields use **…** lookup dialogs with server-side search, pagination, and metadata-defined columns. Selection returns the key and description. No large relationship dropdowns are generated. **Open record** loads a snapshot into the form; **Save test draft** writes a separate draft. Imported ERP records are never updated by this prototype.

## Run

From the original chat workspace:

```sh
work/venv/bin/python outputs/prototype/start.py
```

Dependencies are pinned in `requirements.txt` and installed in the workspace's `work/venv`. Docker container: `bdk-mysql-prototype`; volume: `bdk-mysql-prototype-data`; MySQL: `127.0.0.1:3307`. Credentials are generated into a private file under `work/`, never checked into source. `start_mysql.py` reuses its own existing container and does not alter other containers or the DevOps installer.

To resume or repeat conversion:

```sh
work/venv/bin/python outputs/prototype/import_data.py --all
work/venv/bin/python outputs/prototype/verify_import.py
work/venv/bin/python outputs/prototype/test_runtime.py
work/venv/bin/python outputs/prototype/test_sessions.py
work/venv/bin/python outputs/prototype/test_frames.py
```

Use `start.py --restart` after changing server code; metadata changes require no server restart.

The importer reads the existing verified exports under `/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/table-export`. Completed files with matching export hashes are skipped. The original source is not modified. The trigger setup uses the database administrator inside this container, which requires Docker access.

## Storage and limits

All 2,605 keyed files retain their source namespace, key bytes, raw record bytes, and decoded arrays where their layouts are known. Two plain-text files are stored separately. Decimal numbers remain strings, and no date semantics are guessed. The 304 files without confirmed layouts remain raw-only. That was the initial import layer. Named operational tables have since been converted to physical SQL tables; original raw evidence remains archival. See the current storage contract above.

Frames now use AZ1039 headers and AZ1439 panels, sharing a per-user browser record context across tabs. Without a matching JFRM, the requested screen becomes TABCTL/header content on a synthetic single-screen container. Cached definitions contain no user record state. Edits survive panel changes and the in-app Refresh action; a full browser reload discards unsaved instances. Save test draft includes fields from the entire frame. Edit layout selects the header or a specific panel screen.

Defaults use AZ1333 string[45] (Java default), falling back to string[25] (legacy literal); numeric[57] forces assignment. Empty text, numeric zero, and false checkboxes follow JFRM default eligibility. Defaults apply to visible controls on the header and selected panel. A bounded settling pass handles defaulted related keys and field references. Supported expressions include literals, selected Global session members, direct bean field references, comparisons, Boolean operators, concatenation, trim/isEmpty/equals. Java methods, handcode, legacy brace expressions, date conversions and unknown feature flags require adapters. Unsupported behavior is reported in runtime metadata. No arbitrary code is evaluated. AZ1333 string[48] is used for visibility, matching AZJFRM30 despite its dictionary label saying Enable Condition; numeric[52] controls enablement, [55] skips a control, and [67] disables lookup.

Related beans load only through explicit AZ1333 key-field links or dictionary-backed lookup references. Composite keys use AZ1002 prefix components and target key widths. Changing or clearing a key removes stale related values; ambiguous aliases and unverified relationships produce diagnostics, and unresolved related fields are disabled. This does not implement Java TabView/TabEdit permissions, feature evaluation, all lookup filters, general field hooks, validators, business writes, or comprehensive legacy row/field permissions. Hooks are never executed. Explicit legacy object metadata is retained for inspection; the renderer currently uses shared-Y ordering plus metadata overrides for grouping rather than interpreting every legacy panel style.

The catalog contains 4,147 definitions, but only representative screens have been exercised end to end. Some specialized controls still fall back to text inputs. The generated HR7020TABSEC screen remains a metadata/layout example; the dedicated sign-in entry point uses the session service described above. Password fields are masked and excluded from draft persistence and snapshot hydration.

Compare legacy layouts using **BDK Application Manager → Presentation Layouts → All Screen Forms → Screen Forms → V → F9 Preview**. The successful terminal preview is documented in the adjacent `bdk-runtime-status.json`.

## Modern key policy and migration

Only an owning C5 key on a table with exactly one key component becomes BIGINT UNSIGNED AUTO_INCREMENT. A C5 component of a multipart key becomes BIGINT and retains its original numeric value. For example, MF4051 uses its parent key plus its numeric child/item number; child number 1 may recur under different parents. Foreign keys carry the complete parent/child context and never allocate their own counters. C0 keys are unpadded VARCHAR values with their dictionary maximum length. Key count comes from all AZ1002 C### definitions, not the position of one field.

Run `work/venv/bin/python outputs/prototype/migrate_c5.py` (which delegates to the corrected `correct_child_keys.py`), followed by `work/venv/bin/python outputs/prototype/verify_c5.py`. The corrected backing tables are `c5_numeric_<source_id>`. Genuine single-key records retain the IDs allocated by the earlier migration. Multipart numeric components come from the untouched original keys. Child tables have no AUTO_INCREMENT columns; a unique constraint covers the full business key. A binary legacy hash identifies preserved/quarantined records internally without inventing a child number. Composite foreign keys enforce resolved relationships.

Historical C5 phase: canonical SQL views retained the AZ1001 SQL names. The current migration replaces those views with named physical tables. A000 full-key mirrors remain compatibility data, not invented integer identities. `c5_migration_sources` records `key_policy_version`, `auto_increment_key`, and `key_columns`, as well as backing-table mappings. Previous `c5_data_*` tables are retained as migration history and are no longer the active backing after correction.

Invalid numeric child values, ambiguous dictionary/key layouts, unresolved parent records, and incomplete reference definitions are reported rather than assigned replacement numbers. Their original records remain intact. Nullable unresolved components quarantine those relationships; complete business keys remain unique. Review `outputs/c5-migration-report.json` and the database `c5_numeric_issues` table. The source manifest is in `work/c5-source-snapshot.json`.

The web frame/lookup runtime now reads physical tables through a compatibility serializer. Existing previews retain their legacy display keys; switching the UI/API identity contract is separate. SQL projection regeneration preserves the corrected typed views. The raw import, authentication, and drafts are not rewritten.

Run `work/venv/bin/python outputs/prototype/audit_c5_references.py` for an independent reference audit. It compares original source reference values with the exact original target records and their migrated compound keys, checks MySQL column types, and compares declared relationships to actual constraints. The report is `outputs/c5-reference-audit.json`. Legacy zero-valued empty selections are classified separately; incomplete key definitions remain explicit coverage exceptions.

## Retired notes and per-table trace

The Java beans carry notes in a `notes` text column, and Global writes application-wide trace through AA9088. Migration scope excludes all AZ1001 Note-flavor tables and Log-flavor tables explicitly marked "Not an SQL Table". This uses dictionary flavor, not name matching. AA9088 application trace, Notes Type, and genuine business logs (such as IC5395 CAS Monthly Log) remain active.

`retire_legacy_notes_trace.py` marks those sources archival, flags their issue rows with `ignored_reason`, and removes their obsolete FK dependencies. Records and existing archive views remain available; this operation does not fold note content into new text fields or delete history. Removed constraints have restoration SQL in `c5_retired_constraints`. Active reports, verification and future migration runs exclude retired relationships. SQL generation refuses to regenerate those retired tables. See `outputs/legacy-note-trace-policy.json`.

## Retired screen-wide related-record slot

AZ1033 A033 (fieldId2), A035 (moduleId3), and A036 (tableId3) are compatibility-only metadata. Older AZJTAB07/AZTABC07 used them to read an extra tab record from the primary key plus a configured field. Current JFRM discovers required beans from screen fields and dictionary key ancestry, with related reads defined per AZ1333 field. Use those mechanisms instead of inferring or repairing the obsolete screen-wide slot.

`retire_screen_table3.py` preserves original slot values in SQL projections, removes the obsolete FK, and archives its validation issues. Future migrations skip this rule. AZ1333 field-level lookup overrides and related-read source bindings remain active. See `outputs/screen-table3-retirement.json` and `outputs/screen-table3-analysis.json`.

## Conditional field-level related reads

AZJFRM30 performs RELATED_READ only when AZ1333 string[5] (Key Field) is populated. Within that read, a blank string[68] (Key Field Module) or string[69] equal to 0000 uses the owning screen table. A source override is therefore validated only when the Key Field and module are set and the table is not 0000. This rule does not retire field-level related reads.

`apply_related_read_policy.py` clears the normalized source-FK pair for inactive/default overrides, preserving raw metadata. Existing unused-source warnings are flagged per record, while configured source overrides retain their FK and remain actionable when invalid. Metadata interpretation, migration and reference auditing use the same activation rule. See `outputs/related-read-source-policy.json`.


Remaining flag review (2026-10-31): Java source review retired obsolete browser note pointers, per-table trace pointers, AZ1034/AZ1334 style structures, AZ1333 stored pane identifiers, and AZ1301 legacy relation registry. Current JFRM geometry, AZ1633 containers, AZ1002 relations, field-level lookups, Java classes and business references remain active. Original records and compatibility values are retained; retired FK restoration SQL is archived. See ../remaining-flag-review.json for all 30 reviewed groups and the 18 unresolved full-key definition warnings. Active issue rows: 1,016 (72 retired this review). Next business-data issue: 173 Asset processGroupId links into empty M24022.

User-authorized data clearing: M24005 Asset (622 rows) and M24022 Process Group (already empty) are now empty in the prototype. The lossless recovery copy is cleared_legacy_records; the source transition manifest is ../unused-business-data-clearing.json. Original legacy files are unchanged. Active issue rows decreased from 1,016 to 843; remaining tables require separate ownership review.

Process Group reference cleanup complete: user also authorized clearing MF4470 Standard Inspection (176 records) and M24016 Process Type (732 records). Recovery rows and per-source transitions are retained in cleared_legacy_records and ../unused-business-data-clearing.json. No unresolved references to M24022 remain; 512 other active issue rows remain.

User confirmed Shift Schedule MF4609 is no longer used: cleared 192 prototype records, resolving 96 flags. Recovery copy and source transitions retained; original files unchanged. 416 active issue rows remain.

MF4999 is a user-confirmed transient screen-input object used by code, not a persistent table. Preserve EDITMF4999MASTER; its absent AZ1001 physical-table target is an explicit transient_screen_object exception. Do not create an SQL table or delete the class entry to resolve this flag. Other missing tables remain flagged.

Java Class cleanup: applied the user-provided 129 workflo table keep-list only within the original missing-table review, preserving MF4999 as a transient object. Removed 122 obsolete class entries across 112 table IDs, retaining recovery rows and source-transition manifest. Existing valid-table class entries unchanged. The retained 129 persistent IDs still lack imported AZ1001 metadata and await the user explanation before automatic reconciliation. Active issues: 293.

Browser-to-frame launch guard: missing screen mappings, referenced screens, table metadata, or editable field definitions produce an Edit screen unavailable dialog and leave the originating browser search/page and existing frame state intact. Browser launch preflight uses /api/frame?launch=browser after normal authorization. MF4999 does not require physical-table metadata. Studio can still inspect incomplete definitions. Legacy AZ1312 toolbar rendering is not yet implemented; the existing browser Open action uses this guarded shared launch path. Validation: test_launch_guard.py, test_launch_guard_ui.cjs, and full Python regression suite.

Direct toolbar screen references: convert_toolbar_frames.py imports frame-launch actions into toolbar_frame_targets (2,945 initial references), retaining frame ID, tab ID, and legacy class ID as provenance. erp.toolbar runtime uses only direct frame targets plus AZ1312 labels/security/flags, not AZ1036. Browser primary Edit (tool 01 or 99) now uses this reference; no matching tool retains the previous metadata screen fallback. Explicit tab targets are honored or warned if missing. Hidden/feature-restricted/group-restricted tools are excluded. Custom argument expressions and cross-table key mappings are blocked pending their adapter. Custom Java code actions remain unchanged and are not executed by the web runtime. The legacy Java client source has not been modified; this is the web port of its screen-launch lookup. Direct targets survive reimport (INSERT IGNORE); edits should increment metadata_epoch to invalidate menu caches.

User confirmed all 20 missing Program table references obsolete. cleanup_program_review.py removed only the 120 reviewed AZ1009 registrations; retained recovery rows and source-transition manifest. Original legacy files unchanged. Active issue rows now 173, including 133 retained workflo edit-screen declarations.

User confirmed four frame-tab launch references stale. cleanup_stale_frame_tabs.py removed those AZ1036 launcher rows and cleared their four imported direct-target tab selections (frame targets retained). Recovery rows are in cleared_legacy_records and retired_toolbar_frame_targets. The four old AZ1312 A010 tab references are compatibility-only archived issues; all actual frame/tab definitions unchanged. Active flags: 161.

Clone toolbar key corrected: AP3089MASTER blank child -> AP3089MASTER03 (numeric Tool ID 3), per user selection of an unused ID after ID 1 collision. IDs 1/2/10 retained. Original row archived; packed key/hash/decoded key field and typed child updated atomically; original raw payload retained for provenance. Bulk active child-key audit now has zero nonnumeric keys. Source coverage details are ../sources-without-key-metadata.txt and JSON (125 tables, 38,937 records, 56 on confirmed workflo keep-list).

Interpreted metadata generation: 123 AZ1001 headers and 3,631 AZ1002 fields created, excluding abandoned M34418 and obsolete AZ1225. Two new explicit dictionary flags define AZ1001N062 and AZ1002N033 (isInterpretedMetadata); original records default false, interpreted records true. SQL azTable/azField expose the flag. metadata_interpretations stores confidence/evidence/review status; original explicit metadata is never overwritten by apply_interpreted_metadata.py. Native layouts: 58; raw delimiter candidates: 64; AA9010 body is unknown (key only). Generic positional names require semantic review. No inferred C5 IDs or FK rules. Inferred record-array overlays preserve original data and are used only while raw SHA-256 matches. Original business data and files unchanged. Application Studio > Interpreted metadata and /api/metadata/interpretations provide authenticated studio-only review. Best-guess table SQL names use interpreted_<tableid>; they are provisional. BB/IN module definitions remain unresolved. 75 tests and browser/database audits passed. See ../interpreted-metadata-summary.txt and ../interpreted-field-definitions.json.

Browser-column cleanup: scanned 18,889 AZ1318 records; archived and removed four invalid references (M44004A016, M54013, AA9075 stored join pointer, M54521 active join). 302 computed no-table placeholders preserved along with X-prefixed virtual columns. Post-cleanup audit: 18,885 columns, zero invalid declared table/field references. New erp.browser_columns validation runs before browser reads and checks explicit/interpreted metadata, inherited defaults, active join fields and declared parent key parts. Invalid bindings are omitted and a skipped-column count is exposed to the browser. Original Java client/legacy files unchanged. Source transitions/recovery copy retained. See ../browser-column-cleanup-summary.txt.

User confirmed Stop Lots embedded screen object MF4050COOT04001200 (AZ1633) dead. Archived and removed that single record after verifying zero inbound field dependencies. Original files unchanged; source counts/manifest and metadata epoch updated. Active issue rows: 96.

User confirmed zero-length Filter key in dataJ/AZ1005J bad data. Archived and removed the single record after checking zero inbound FK dependencies. Original files unchanged, source transition retained. Active issues: 95. Next business issue: Quotation legacy key 00001066 refers to missing customer contact JOH010/000100.

User authorized removing only stale Quotation MF4060 legacy key 00001066. Archived and removed that one record after checking no inbound FK dependents; other quotations retained. Original files unchanged. Active flags: 94. Next business issue: Order Charges MF4066 key 00000001 has two references using nonexistent work order 00000000 and item/stop 4000.

User confirmed Order Charges data stale: archived and removed the single reviewed MF4066 key 00000001 (two orphan reference flags), with zero dependent records. Other records retained; original files unchanged. Active ledger: 92 = 77 retained legacy screen-launch references + 15 menu references explicitly deferred. No other business-record flags remain in the current ledger; 18 incomplete-key relationship definition warnings and the interpreted metadata review queue remain separate.

Screen class retirement: removed all 1,618 frame-launch AZ1036 records, retaining 1,101 custom-code/browser classes. Converted 2,945 toolbar references plus 382 other actions; cleared old class pointer values from 3,327 records. Native direct links are keyed by owner record and field, not by class alias. AZ1039 A006 is implementationContainerId: 1,128 self-implementations derive from the container key; 136 genuine aliases remain as native IDs. Canonical SQL derives javaClassId only as a compatibility symbol; it does not read AZ1036. This extra projection is generator-owned. Retired the invalid old toolbar-tab FK and restored custom class values to raw-text projection. Java container (AZ1039), Java tab (AZ1439) and BDK content frame (AZ1033/AZ1333) are distinct kinds. Container loading no longer requires a same-named content frame; standalone content uses a synthetic container. Zero tab means default, modern tab references are nullable integers. Original Java files/data untouched; Java-specific execution adapters are still required for unported behaviors. Recovery copies retained. See ../screen-class-retirement-summary.txt. Remaining row flags: 15 menus, deliberately deferred; 18 relation-definition warnings remain separate.

Final screen-class migration verification: 96 tests passed, key verification and semantic audit passed, real Chromium Edit launch passed. The 77 active class-reference flags and one archived transient-reference ledger row were removed with their redundant class records; MF4999 remains a transient model. The only 15 remaining row flags are the user-deferred menu references.

### Parent/Child tab and touch regression

`test_parent_touch_ui.py` runs automatically with normal `unittest discover`.
It creates disposable parents, children and a login account, checks the child
browser's parent scoping and browser-only/no-layout rendering, and uses Chromium
touch events to verify dragging without page/editor scrolling, Undo, touch
cancellation and continued mouse dragging. It rejects unexpected browser saves
and removes its fixtures afterward; existing samples/designs are not changed.

Run just this regression from the project root:

```sh
PYTHONPATH=outputs/prototype work/venv/bin/python -m unittest discover -s outputs/prototype -p test_parent_touch_ui.py -v
```

It requires the running local prototype/MySQL plus Node, Playwright and Chromium.
`ERP_NODE_BIN`, `ERP_PLAYWRIGHT_MODULE` and `ERP_CHROMIUM_BIN` can override the
local runtime paths. Missing browser dependencies fail the test rather than
silently skipping it.
