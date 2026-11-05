# Development history through 5 November 2026

> Historical implementation journal, archived during the 5 November 2026 consolidation. Pending, complete, current and uncommitted statements below describe their original checkpoints and are not current instructions. Use the [project charter](../PROJECT_CHARTER.md) and [authoritative work list](../DEVELOPMENT.md) for current scope and status. Preserve this journal as evidence; do not append current work here.

This is the consolidated pending-work list. Completed historical audit findings are not automatically outstanding. The current Java editor review is `outputs/java-frame-editor-gap-review.txt`, with 216 inventoried direct input slots across 23 listings and 22 review groups. Detailed evidence is in the adjacent JSON/CSV.

## Current checkpoint and recommended next slice

MAIN metadata refinements, shared visual regions, related display columns (G27), and mobile pinning/initial generation (G28) are implemented. Later dated checkpoints below supersede older descriptions of those specific capabilities. Validation evidence is under `validation/main-refinement`, `validation/related-columns`, `validation/mobile-pinning` and `validation/mobile-generator`.

The follow-up implements U16's numeric toolbar allocation fix, U02's nested add-parent recovery and U15's consistent Build interface review. Next, validate the complete MAIN table-to-data lifecycle and review remaining picker/context friction. Composite selectors and remaining Java adapters are still future work.

## Java browser toolbar-tab gap

AZ1312 A090 (`toolTab`, SQL VARCHAR(16)) now separates `TOOLBAR` from `STUDIO`. Existing tool records are backfilled to `TOOLBAR`; shared Delete selected and Clone record records are `STUDIO`. Pending Java change: make the Java browser tool query/load path select **only `toolTab = 'TOOLBAR'`**. Add the field to Java’s AZ1312 bean/dictionary mapping and retain the default/backfill when importing or creating tools. Studio actions must not appear in Java’s ordinary toolbar, shortcuts or default-action selection. Update the relevant BDK emitter if it produces that query. Verify existing Java toolbars remain unchanged and exclude STUDIO and unknown categories. The web implements both categories; the Java filtering change is intentionally pending.

## Next implementation slices

1. Establish an editing path for every supported Java frame generator input: shared inspector, advanced metadata properties, or dedicated Java layout editor. Classify derived/retired inputs explicitly. Web and Java output may differ; both must preserve and edit compatible underlying native metadata. Define explicit target-specific overrides and precedence when values differ.
2. Independent input/label/description selection, positioning, explicit shared pinning, integer web pixels, and integer Java-grid synchronization are implemented. Description coordinates and separate hide flags are not fully exposed. Do not claim two independent pin flags when Java has one.
3. Expose per-part typography, sizes, colors, attribute inheritance and raw/effective provenance. Correct explicit size 13 versus inherited-default handling, font restrictions, backgrounds and font-aware sizing. Verify actual Java border/hide emission before claiming parity.
4. Add guided cross-table As field / As key authoring and ordered read dependencies. Existing explicit related-read runtime support is partial; the palette alone does not author read chains. Preserve hidden intermediate reads, complete composite keys, Java-compatible source module/table/key references and diagnostic handling for cycles/missing/ambiguous records. One bean per table currently limits independent paths to the same table. Advanced global sources may be preserved and resolved only from established server context; a general global loader is deferred.
5. Expose lookup overrides, lookup-on-empty/disable flags, formatting/precision/password/date settings, keyboard focus order, field features, tab typography/context/permissions, frame flags and button icon/tooltip/shortcut/permissions. Some require runtime/compiler changes as well as UI controls.
6. Provide inspectable/editable Java routine references and specialized screen objects without implying arbitrary Java code execution or automatic web business-code porting.
7. Review running-screen versus Edit layout versus Edit container capability/appearance differences with the user. Child-list authoring is implemented; broader visual and authoring consolidation remains open.

## Known bugs and limitations to retain

- SQL projection dialog still says “Create or refresh a relational view” and “Apply generated view”, although the current schema service handles native base tables. Correct wording and show proposed additive steps/blocked reasons clearly before Apply. The dialog currently displays the existing CREATE TABLE SQL rather than the pending ALTER statements.
- Several prototype documents retain obsolete view-era counts, login descriptions and solved warnings. The consolidated docs supersede them; annotate or rewrite individual feature docs as those areas are revisited.
- Generic destructive schema changes, renames, type changes, required-column backfills and key changes require explicit migrations. The UI is not a complete DbFixFields replacement. Purely UI-based creation of new table registrations/SQL attributes needs verification and may require additional authoring controls.
- Arbitrary Java hooks/custom commands are not ported. Unknown routines and unverified mappings can deliberately block Save/launch. Generic converted-record Delete is restricted. Toolbar custom arguments and cross-table launch-key adapters remain incomplete.
- Remaining interpreted dictionaries with provisional semantic names require human review. Review outstanding disabled menu destinations rather than automatically manufacturing workflows.
- Physical compatibility identities/snapshots and legacy Julian date encodings remain in some native tables. They do not imply an archive dependency, but are not identical to the Java physical key/type model.
- The Java emitter is a feasibility probe: JDBC read/dirty update and Swing structure, not production BrBean/BrFrame lifecycle integration, full INSERT/DELETE, hooks or UI business logic.
- Full fresh conversion/reimport from arbitrary original inputs is not an unattended supported workflow. Restore the checkpoint for reproducibility.

## Completion checks

Each slice must round-trip raw metadata and inheritance, preserve settings used only by the other emitter, enforce permissions/stale tokens, exercise relevant desktop/touch/Undo paths and validate runtime behavior. Maintain focused regressions for behavior; the user guide itself need not be added to regression tests.

## Issues found while validating this checkpoint

- Newly saved containers are not immediately added to the in-memory Studio screen catalog. Reload the page before searching for a new ID. Refresh the catalog after designer Save in a future fix.
- The New container/table selectors include historical dictionary entries whose physical tables have been archived. Filter or clearly mark unavailable table registrations; dictionary presence alone is insufficient.
- Old AZ1002MASTER/ADMINS/CREATE forms disable SQL Name and do not expose the complete SQL field definition. A focused dictionary-maintenance container can be authored with the existing designer; the guide validation tests that path separately. A clear first-class field/schema authoring workflow remains preferable.
- Two regression assumptions predated the current architecture: requiring >2,000 converted tables after archival, and requiring unused related-source metadata to be SQL NULL. They were corrected to verify current dictionary catalog coverage and Java/runtime activation behavior while preserving inactive source references. No application data was erased to satisfy the tests.
- Cold metadata/frame/catalog loads can take roughly 50 seconds in this environment after broad invalidation. Investigate eager full-dictionary compilation and improve visible loading/error feedback before usability review.
- Returning from Edit container restores the prior running-form definition. Use Refresh to load newly added controls; automatically refresh a clean form after designer Save/return in a future fix.
- The guide's field-maintenance example exposes a layout issue: related description text near the Module key can overlap the key input after loading a record. Review label/input/description placement and pinning as part of the planned three-part field editor work; the SQL property inputs remain usable.

### Metadata-defined text editor (2026-11-02)

`install_screen_metadata_editor.py` installs `AZ1033WEBMET`, with a key/description header, a Screen properties tab, and scoped Fields/Objects lookup tabs. The child property controls bind to the selected AZ1333/AZ1633 beans through the existing embedded selection mechanism. No separate editor API, JSON property store, renderer, writer, or object-type filter was introduced. The visual container designer is unchanged.

After restoring the earlier checkpoint database, run `python outputs/prototype/install_screen_metadata_editor.py` using the application's database configuration. Installation is transactional and preserves existing records on rerun. The earlier checkpoint dump is intentionally unchanged; this installer recreates the new metadata.

Follow-up usability work: group advanced properties into shorter forms, provide property discovery/help and lookup references, and consider editable row expanders as a reusable renderer capability. Wider Java gaps remain for AZ1039 containers, AZ1439 tabs, AZ1339 commands, specialized object rendering, target-specific precedence, and safe runtime read-chain support. Existing web overrides can mask native edits and need an explicit reconciliation UI. Filtering by object type is deferred at the user's request.

Validation: the broad run completed 375 tests with 374 passes and one missing Java-menu-fixture error. Adding `work/java-menus` from the local Java reference source allowed that regeneration test to pass on recheck. After correcting the generated control types, 18 focused tests passed, including the new metadata-editor checks. `test_frame_selected_versions.cjs` covers selection version updates while preserving stale-write protection for already-loaded records. The browser walkthrough passed Fields/Objects selection and binding without JavaScript errors. Logs are in `validation/screen-metadata-*` and `validation/menu-regeneration-recheck.log`.

Browser regression: run `node tools/check_screen_metadata_editor.cjs` with a disposable studio account JSON (`username` and `password`) on stdin. Set `PLAYWRIGHT_MODULE` and `CHROMIUM_PATH` if needed. The test uses the existing Site content frame `AA9001TABCTL`, opens the metadata editor from Edit layout, checks both child tabs and their selected-record versions, and does not save design changes.

The earlier `java-frame-editor-gap-review.txt` is a checkpoint audit of the visual inspector and remains historical evidence; it does not measure the new SQL-defined property forms. Their AZ1033/AZ1333/AZ1633 dictionary coverage is checked by `test_screen_metadata_editor.py`.

### Unified editor entry and switcher

The single **Editor** button defaults to **GUI editor**. **Details editor** switches to the selected content frame's metadata properties; **GUI editor** returns to the same container and content frame. Switching requires saving current edits first. The original record/return callback is retained. Switch buttons are ordinary app surface metadata controls. The retired Edit layout picker is removed. Run the app-surfaces installer before the metadata-editor installer when restoring the earlier checkpoint. Checkbox/radio controls retain their original encoding when unchanged so opening a property tab does not falsely create unsaved changes. Regression coverage: `test_editor_switcher.cjs`, the updated browser walkthrough, and focused Python checks.

### Independent absolute web positions

AZ1002 registers AZ1333 N090–N095 (input/label/description absolute X/Y) and N096 (activation), plus AZ1633 N090/N091/N096 (object X/Y and activation). Absolute coordinates and legacy position columns are native SQL BIGINT fields. Offsets are retained for compatibility; a changed coordinate clears its offset. The shared bean writer reconciles Details grid edits server-side. GUI metadata saves preserve untouched SQL columns, including optional references, rather than reconstructing all converted values on every edit.

Bootstrap order after restoring the older checkpoint: install absolute-position fields; backfill web coordinates from the existing layout; integerize legacy position columns; install/update the Details editor and app-surface controls. All scripts preserve initialized web positions on rerun. Integer normalization rounded 10 legacy panel/object records and no field records; existing web pixels remained independent. No Java panel offsets or original generator changes were added. Remaining review areas include font-aware dimensions, inherited typography, Java spacing rules, and broader Java hook/read-chain support. The backfill and integer-migration validation reports are under `validation/`.

### GUI hover/zoom and related descriptions

Shift+wheel now shares pointer-anchored zoom with Ctrl+wheel in the canvas; linked hover outlines visible parts of one control within its content frame. The layout description remains a placeholder. Runtime legacy description reads now resolve each field's own composite key and read related A001 directly, instead of reusing whichever bean was last loaded for that table. This fixes multiple foreign-key fields pointing to different rows of the same table, and self-references. Native relationships retain configured description-field semantics. Java's original A001 assumption and configurable native description fields remain a parity consideration for future emitter work. No raw Java SQL or business code is executed.

## Resolved startup transition

The initial HTML now shows a loading splash rather than an obsolete login form. Session validation precedes metadata login rendering. Successful sign-in resets workspace state without focusing sign-in controls, and the splash remains until the menu/catalog and requested initial route are ready. Menu loading precedes catalog loading to avoid overlapping cold menu builds. Workspace load errors retain the authenticated session and offer retry.

## Production-browser follow-up

Beycube is isolated as a reference, and MF4017/MF4317 were selectively merged through native SQL. Menu buttons can store and edit explicit production references in AZ1790 parameters. See [reference, Java trace and import policy](../BEYCUBE_REFERENCE.md).

Pending: choose between SYSTEM/0035 and SYSTEM/0070 for the two Item Prices menu links; adapt required SQL Server/dynamic clauses (including Old Orders DATEADD/GETDATE); review the 55 production items targeting absent/archived tables without recreating those tables automatically. Separately review the 585 remaining CT dictionary fields with explicit non-TEXT types against Java DbFixFields semantics; inventory is `validation/ct-sql-type-review.json`. No general CT schema rewrite was performed in this change.

## Lookup record editing

Lookup result rows now use Edit rather than Preview; the extra preview icon beside form lookup buttons is removed. Popup lookup Edit resolves the table's MASTER container (or its configured native editor), following Java `lookupAll.editAction`, while retaining the existing server screen, table, write and Save-command authorization. No new screen permissions are granted. Missing or unsupported editors show a disabled Edit action with a reason. Embedded lookup rows use their existing scoped edit toolbar action.

Closing the related editor restores the calling frame and popup search/paging context. Calling-frame unsaved values remain in its own instance; opening its own record through a lookup isolates that edit. Lookup contexts clear previous rows on open/restore, and failed editor loading returns to the lookup rather than a standalone browser warning. Browser record previews remain available outside these lookup controls.

## Workflo menu generator metadata review

The [full menu review](../WORKFLO_MENU_REVIEW.md) records 823 corrected launch mappings and the remaining layout/query/conditional gaps. The editor exposes a standard lookup for production-item references, explicit index and toolbar references, query details and complete stored source metadata. Pending items include 171 missing-layout entries, 35 empty Java handlers, 33 unsupported query mappings, two feature-dependent Customer Service handlers and the two ambiguous Item Prices links. Generated panel links are accounted for separately.

## Editor save and switch lifecycle

GUI saves preserve the selected content frame, tab and control. Details switches open fresh record instances and reload saved metadata before returning. Nested field/object forms keep the same GUI return context; saves block switching until completion. Details metadata writes skip synchronous menu/catalog regeneration, while later menu requests still use metadata revision invalidation. Studio screen authorization checks declared nonarchived frames directly instead of rebuilding the menu graph for each editor request.

`install_screen_metadata_editor.py` registers full Field details and Object details forms using the standard metadata renderer/writer. The Details related lists declare these editors through AZ1633 A014. That field stores the six-character screen suffix alongside A010/A011; the API exposes the full ID. Existing full IDs remain readable for compatibility.

## Class-backed menu callers

Menu node kind `caller` uses native `app_menu_nodes.caller_class`, registered as AZ1790 A019 in AZ1002. `erp.menu_callers` validates AZ1036 class/module/method against implemented Studio adapters; registered Java or arbitrary class names are never executed. Menu, screen-catalog and table-layout shortcuts clear their browser/container columns. The screen-catalog adapter resolves its own catalog browser and keeps the existing class-backed editor toolbar actions. Source menu regeneration preserves these local overrides.

Run `install_menu_callers.py` after the base menu/designer installers when restoring an earlier database. It registers the field and classes, reconciles the native column through the dictionary schema plan and migrates the three editor shortcuts. It is safe to rerun; the older screen installer preserves migrated caller links.

## Rendered-screen field help

AZ1333 A090 (`webHelpContent`, native SQL TEXT) stores plain-text help for each screen-field instance. The standard renderer carries it to field boxes in flow, desktop and mobile layouts. `field_help.js` provides a browser-persisted hover/focus toggle, Escape dismissal, safe text rendering and an accessible tooltip association. The GUI canvas suppresses help display. The metadata-defined Details property tabs provide generator-specific help through the same rendered-screen mechanism. Both editors can author the property. The metadata-editor installer reuses controls by binding so adding dictionary fields cannot shift existing property bindings.

## Grouped Details metadata

AZ1033WEBMET opens on its existing Fields selector (tab identity 2000). Six ordinary content frames group all editable AZ1333 properties by binding, position, label/description, appearance, defaults/behavior and Java/routines. The Objects selector leads to three AZ1633 property frames. The standalone field/object editors reuse these content frames. Selected child beans persist across tabs through the existing embedded-selection mechanism; there is no custom record editor or writer.

`erp.details_properties` declares the groups and property help. Help differentiates supported web behavior, Java grid/tweaks, web-only absolute pixels, and retained properties without a verified generator use. References come from the checked Java frame-generator inventory in `outputs/java-frame-generator-inputs.csv`; source listings live under `references/bdk-generators`. The installer writes these explanations into AZ1333 A090 on the editor’s controls. Old flat controls are retained as ignored metadata so their previous custom properties are recoverable.

## Stability: menu compilation and first-save identity

Menu compilation reuses already loaded browser headers and its metadata version when validating indexes. Mobile candidates are restricted to the same table before applying the existing selector. `db.read_session()` borrows one context-local autocommit connection for a bounded API request or menu compilation; explicit writer transactions always open their own connections. Nested scopes reuse the reader, and cleanup resets it even on errors. TLS configuration is unchanged. Static asset requests no longer initialize SQL metadata.

Screen-designer Save returns scoped temporary-to-permanent identities for newly added controls, objects, tabs and buttons. The GUI uses that mapping when restoring selection after the first save. Record commands make the form inert and temporarily disable editor entry so New/Save cannot race with typing or an editor switch.

`tools/run_authoring_stability_check.py` creates a dedicated native table and metadata forms, then uses Chromium to create a field through the interface, apply its SQL column, add its screen control, cycle GUI/Details and save/reopen a business record. It verifies SQL independently and removes its fixture in `finally`. It refuses existing fixture identities. Run mutating integration tests serially with interactive authoring idle; global metadata revision changes invalidate compiled menus and screens.

## Studio browser record tools

`install_toolbar_tabs.py` registers AZ1312 A090 (`toolTab`) and the shared AZ1312STUDIO01/02 records. Normal and Studio tabs read these metadata categories; local toolbar actions marked STUDIO are available only in the Studio tab. `erp.browser_tools` implements two bounded AZ1036 callers in module `web.browser_tools`: `WEB:BROWSER:DELETE` / `deleteSelected` and `WEB:BROWSER:CLONE` / `cloneRecord`. Register them with `install_browser_tools.py`. `navigation.frame_actions` passes the metadata version into the cached class registry; existing direct container links continue to resolve without class lookup. Existing `COPY_DATA.CLONE_GLOBAL` class actions reuse the clone adapter.

Java references: `browserAll.java` Delete Selected listener and `SCREEN_CODE.DELETE_RANGE` establish selection/count confirmation; `beanAll.deleteData` and `beanAll.copy` establish key-owned child handling; `COPY_DATA.CLONE_GLOBAL` preserves ancestor key parts and assigns a new final key. The web implementation merges physical foreign keys with complete AZ1002 relationship segments, copies/deletes owned key-prefix descendants, and keeps other references unchanged. Deletion now offers Java-style explicit reference clearing. It clears writable non-key nullable anchors to SQL NULL, or blankable text anchors on dictionary-only relationships to an empty string, while preserving the referring records. Required physical FK links, key fields, sensitive/read-only columns, protected tables and change-review adapters remain blocked. AZ1039 A038 alternate-frame cleanup remains directly listed in the ordinary preview. The flag, affected source-row fingerprints, fields and values participate in stale-plan detection; execution also requires acknowledgment of the reviewed links. Schema validation includes the updated tables, and metadata epoch invalidation includes updated references. All updates, traces and deletions commit or roll back together. Protected cascading metadata requires a specific adapter. AZ1001/AZ1002 operations require schema maintenance; native column tables retain their allowCreate/allowDelete policy.

Both endpoints independently require Studio, authorized route scope, production/index filters, structured filters and quick search membership. Preview includes affected table counts and full-row fingerprints. Execute locks the metadata epoch and affected rows, rebuilds the plan, checks schema consistency, then commits or rolls back the entire operation. Manual clone IDs cannot overwrite existing keys; automatic SQL IDs remain automatic. Non-key unique root values need review; sensitive values and serialized copies are cleared. Internal nullable FK anchors can be staged without disabling constraints. Successful metadata changes increment the epoch and clear/reload browser and definition caches. Root operation traces are written in the same transaction. Limits: 250 selected roots / 5,000 reviewed rows.

Run database and menu tests sequentially before browser confirmation tests, because metadata changes correctly invalidate an already reviewed operation. `tools/run_browser_tools_check.py` uses disposable accounts and parent records and verifies SQL cleanup. The shared tab currently applies to main browser pages, with existing normal clone actions adapted; embedded child lookups retain their own toolbar.


## Java-compatible Create toolbar — November 2

`install_create_tools.py --apply` normalizes 779 ordinary Create tools and adds 268 missing tools across 1,039 active BDK toolbar groups. AZ1312 `javaClass` references canonical `EDIT{container}` AZ1036 records with module/table/frame populated. Java `browserAll.withBehavior` constructs `edit{module}{table}{frame}` and calls `ADD_RECORD(false, !isDoNotCopyOnCreate)`. N010 controls the optional Java copy lookup; it does not turn Create into Clone. New normalized entries suppress that lookup. Eleven specialized business commands retain their existing classes; conditional/argument-based Java actions require explicit adapters.

`erp.record_creation` resolves Create through actual AZ1036 frame data and checks editor permissions and storage policy. It caches minimal class/frame SQL projections by metadata revision. Ordinary Edit retains native direct targets; converted Create tools no longer have a second native target. Native registration installs missing Create metadata, including the already-registered repair path. The former web-only New container button now opens the standard Container Frame editor. Opening/cancelling never inserts; Save uses the normal writer and SQL key allocation.

Outstanding: AZ9999MASTER is absent, so its Create is disabled with an explanation. Source coverage found 803 of 862 target Java frame files. Of the 59 absent files, 55 belong to tables not marked Java; four Java-enabled tables lack supplied frames: M54032, M54033, MF4015 and IC5094. See `validation/create-java-frame-coverage.json`. This verifies source/class conventions, not a compiled Java runtime run. Emit/build those frames before relying on the corresponding Java buttons. Java's pending TOOLBAR-only tool filter remains required.

## Backend focus methods

Trusted Python code lives in `outputs/prototype/backend_methods/`. AZ1036 A090 (`backendPath`) and A091 (`backendMethod`) are ordinary dictionary fields/native SQL columns; existing Java class/method properties remain separate. A screen field's AZ1333 A044 names the class and A032 lists comma-separated SQL object names, for example `azField`. No arbitrary expressions are evaluated. The server selects the hook from the authorized screen definition; requests cannot choose a code path or supply arbitrary objects. Only modules below `backend_methods` and public functions or static/class methods defined in those modules are callable. Missing class/file/function references are no-ops. Real method failures are reported; they are not mistaken for missing implementations.

Methods receive mutable dictionary objects keyed by SQL column name, with server-supplied `is_new` context. Mutate in place, or return a replacement dictionary for a single passed object. Changed fields are validated and returned to the unsaved screen; normal Save remains the only database write. The initial implementation restricted outputs to bound, editable nonsensitive fields; the app-side call-notation phase below replaces that restriction with server-held pending changes. Related objects must already be loaded by the standard renderer. Adding another module and an AZ1036 record, then setting A044/A032, requires no generator change or allowlist edit. Metadata changes invalidate definitions normally; refresh/reopen the screen. New module files are discovered dynamically; restart the server when replacing an already imported module's implementation.

`VALIDATE_FIELD_META` points to `backend_methods.field_metadata.FieldMetadata.validateFieldMeta`. Active field-description controls bound to AZ1002 A001 pass `azField`. For new fields with a blank SQL name it derives a camel-case identifier from the description; manually supplied names and existing records remain unchanged. SQL Name controls are editable so returned values can save through the ordinary writer. This is a web backend implementation; it does not add a corresponding Java method. Class records retain their Java slots for a future Java implementation.

The browser queues focus calls, waits for evaluation first, merges only fields unchanged since dispatch, and makes record commands wait for pending calls. It updates controls in place to retain focus. No hook runs in the unauthenticated login renderer.

To add a call: (1) add a module under `backend_methods/` with a public function or class/static method; (2) create an AZ1036 class record and set Backend code path and Backend method; (3) set the screen-field's Java After Class reference to that record and After Parameters to the required SQL object names; (4) reopen the screen and blur the control. The dispatcher derives the objects from the authorized record context, not from arbitrary JSON supplied by the client.

## Shared Java/backend calls: feasibility audit

Read-only audit against current native metadata and `beycube_reference_20261102`, plus the BDK generators and supplied Java source. Reproduce with `tools/audit_shared_calls.py`; full inventory is `validation/shared-call-inventory.json`. No calls/defaults were converted during this assessment.

| Inventory | Current nonignored controls referenced by container headers/tabs | Production reference, nonignored controls |
| --- | ---: | ---: |
| Controls | 51,235 | 29,853 |
| Fields with Java defaults | 3,931 | 1,229 |
| Distinct default expressions | 857 | 432 |
| Default occurrences with call syntax | 1,172 | 253 |
| Distinct defaults with call syntax | 284 | 111 |
| Before/after hook uses | 1,054 | 278 |
| Distinct hook class references | 94 | 52 |

The current metadata is a broader collection than the production snapshot, not a like-for-like version difference. Container references do not prove menu reachability or user/feature visibility. Call syntax includes ordinary Java helpers/getters, nested calls and constructors: these figures are not counts of new class records or Python implementations. Syntax parsing alone is not a behavioral compatibility test.

Existing hooks already resolve AZ1036: AZJFRM4C passes class IDs and parameters to AZJCALLS; that generator emits Java class/method calls, respecting static methods and defaulting missing method names to `main`. Keep those records and add backend implementations to the same identities. One registration is reusable across fields; do not create one class per field. Resolve aliases/overloads before generating new registrations. Production has one dangling hook class reference, AP_UTILITIES COMBINE_AS_CSZ, used four times.

Defaults differ: AZJAVA46 reads AZ1333 A045 and rewrites the `nrhs` shorthand; AZJFRM30 emits the expression directly as `TABLE.FIELD = expression`. Supporting a new `call(...)` form requires generator/runtime handling, type-safe return assignment and regeneration/compilation of affected Java frames. Existing valid Java expressions need not be rewritten: extend the web's bounded expression interpreter to resolve registered Java method targets to their backend equivalents, while retaining legacy syntax. Keep `call(...)` optional for newly authored metadata. Translate SQL object names to Java bean variables through the dictionary, rather than rewriting every parameter string by hand.

The main work is semantic compatibility, not record creation. Current hook uses include 417 bean-only parameter lists, 171 empty lists, 304 scalar/expression/array lists and 162 frame/event/feature-cache lists. The production subset has 122, 59, 72 and 25 respectively. Current web dispatch supports whole SQL objects only. Further phases need typed scalar/field arguments, result types, overloads and adapters for session/features, old/new bean values and UI dependencies. For example, Java getShipMethodFromNewCustomer reads ship-to data, compares saved bean values and mutates several properties; OrderRelatedUpdates.dfq reads and updates a feature cache. These are not direct text substitutions.

Defaults returning a value and routines mutating objects must be separate invocation contracts. The current validateFieldMeta mutates azField; it is not a scalar-returning default suitable for direct assignment. Default reevaluation must also preserve overwrite/empty-value rules and avoid repeated side effects or loops. Web outputs currently require editable screen bindings; wider object mutation needs an explicit save/context design.

Recommended sequence: retain current Java syntax and class IDs; produce deduplicated proposed registrations without mutation; extend typed parameter/result support; pilot one scalar default and one mutating hook in both runtimes; then add backend logic by workflow. Registry population and straightforward substitutions are automatable. Full pricing/order/process behavior is a substantial staged port, not a bulk metadata conversion. Effort estimates should follow the dual-runtime pilot rather than assume every call is equivalent.

## App-side call notation and pending object changes

No Java source, BDK generator or existing ERP calls were converted. This phase implements the web side only. The earlier Java-conversion assessment remains a future plan.

`call("CLASS_ID", sqlObject, sqlObject.property, 3, true, ["A", "B"])` uses the bounded expression parser; it never evaluates Python or Java text. Class IDs resolve AZ1036 Backend code path/method. SQL object names and optional table-ID aliases resolve only already-loaded beans. Methods can accept whole mutable objects, scalar properties/literals, arrays and nested calls. Missing implementations skip the call and default assignment without replacing existing values with null. Existing literals/portable Java expressions and existing simple class-reference hooks continue to work.

Supported app entry points:

| Area | Stored expression |
| --- | --- |
| Screen-field default | AZ1333 A045; A025 also accepts call notation |
| Dictionary default | AZ1002 A012 |
| Focus gained | AZ1333 A031 (Before Parameters); A043 may retain the class reference |
| Focus lost | AZ1333 A032 (After Parameters); A044 may retain the class reference |
| Frame action/button | AZ1339 A021 (Java parameters); use a short routine name such as BACKEND_CALL and retain A020 class reference if desired |
| Browser toolbar action | AZ1312 A017 (Java arguments); A009 may retain the class reference |

A full expression in a hook's class slot or a button/tool's routine slot is also recognized when it fits that column, but parameter columns are the intended storage for longer calls. Do not insert new web-only notation into existing Java workflows expecting the old generator to understand it; the Java conversion is deferred. Metadata schemas/controls already expose these fields, so no extra registry generation is necessary. Only the app's previously added VALIDATE_FIELD_META example was updated to explicit call notation.

Methods can mutate passed objects, return a replacement object for a single-object call, return a scalar, or return `CallResult(value=..., objects={"sqlName": changedProperties}, refresh=True)`. Defaults use the scalar value; focus/action sites merge record changes. `refresh=True` requests a standard reevaluation/render and preserves focus while suppressing refresh-generated backend focus hooks. Mutations to one passed object are shared if it appears multiple times in a call. Unknown, sensitive, read-only, generated-key and existing-key properties are rejected; SQL types/lengths and write access are checked.

Current-record changes, including unbound/noneditable screen properties, live in `erp.call_context`: bounded, expiring in-memory state bound to the authenticated session, frame, record and metadata token. The browser receives an opaque context token, visible changes and a dirty flag, never hidden writable fields. Save merges only server-held changes into the standard native/imported writer in the same transaction as the visible record. Editable visible user changes can override prior suggestions; browser-supplied hidden fields are still rejected. Failed Save preserves the patch. Cancel discards it. Existing record versions prevent stale saves. The context expires after at most one hour of inactivity or session expiry; server restart requires reopening unsaved call-backed records.

Changes to verified, existing related records are validated and committed before returning to the form, as requested. All related writes from one invocation share a transaction and use their original loaded versions; failures roll back related writes and restore the pending current patch. Related versions/original visible values are acknowledged separately so the current record's original concurrency token is never silently refreshed. Related writes remain saved if the user later cancels the current record. A browser toolbar call is an explicit action without an unsaved editor: selected-record and related changes are persisted before browser refresh. No automatic related-row creation or arbitrary new object loading is allowed.

Calls are queued around normal evaluations and record commands. Clean editors without call sites do not allocate pending-call state. Class-registration detection uses a metadata-version cache rather than resolving/importing every Java class during menu compilation. All code remains local under `backend_methods/`.

Screen lifecycle hooks are included in the app-side phase. They reuse AZ1033 A025/A077 (initial/header open or tab entry), A026/A078 (tab leave/before check), A027/A079 (before write), A028/A080 (after write), and A029/A081 (explicit close). Put call notation in the parameter field; existing Java references and expressions are retained. Only accessible active content runs, and initial hooks do not run again for the ordinary post-save repaint. A failed tab-leave hook preserves the previous selected tab.

Before-write hooks execute on the server after Save authorization, metadata-token checking and an early record-version check. Their current-record changes join the ordinary Save. After-write runs only after that Save commits. Its current-record changes become a new pending edit, including hidden properties; automatic close is suppressed until those changes are saved or abandoned. If an after-write routine fails, the response reports that the record was saved and separately reports the routine failure; it does not claim rollback. Close runs on explicit Close/Abandon (and normal automatic close after Save); current-record changes are discarded when closing, while related writes remain committed. Browser-tab/process termination cannot guarantee a close callback. Use before-write for current-record changes that must join the initial Save.

`widen_call_parameters.py`, called by the backend installer, widens the existing parameter/default fields to at least 1,000 characters through AZ1002 definitions and native VARCHAR columns. It never shrinks storage and preserves existing expression contents. This includes dictionary defaults and the old 30-character before-check/exit parameter fields. The widening is explicit and restartable; all affected dictionary/physical schemas are reconciled afterward. It is not a Java conversion.

Callback inputs ignore forged noneditable/hidden control values, and outputs do not expose denied tabs. Server-held changes still persist when their column has no available control. A genuine focus-call failure blocks the UI Save until that focus call succeeds; missing implementations remain no-ops. Save-time business validation belongs in a before-write routine or the shared writer lifecycle, rather than relying solely on a browser focus event.


Pending Java follow-up (gap G24): wire the Java call handler/generator support, convert applicable defaults to call notation, and create/reuse the corresponding deduplicated AZ1036 call records with Java class/method targets. Preserve default return types, bean changes and argument context; review the proposed mapping and validate both runtimes before rollout. Java conversion remains deferred. See outputs/java-screen-generator-gap-analysis.json and validation/shared-call-inventory.json.

Selected-table schema maintenance now uses a registered `dataMaintenance.updateTableSchema` backend call, referenced by both AZ1001 Table Wizard toolbar records. Java `rise/jndi/DbFixFields.java` is the reference for character length, decimal precision (`maximumLength + 1`), and CT/TEXT behavior. The native dictionary remains authoritative: the call uses its SQL names without the Java `ap` prefix. Explicit CT/non-TEXT metadata conflicts are reported for correction rather than silently overriding metadata. Safe additions and non-key type-only widening are automatic; narrowing, renamed columns, key/constraint changes and required-column backfills still need explicit migrations. Missing plain native tables can be created from complete declarations; imported/generated storage is not silently recreated. DDL is not transactional: failures report completed changes, and metadata caches are invalidated even after partial completion. Java conversion remains deferred.

The read-only [BDK table/field schema and Java comparison](../TABLE_FIELD_SCHEMA_COMPARISON.md) inventories 165 properties across 37 containers, traces DbFixFields and available Java/generator references, and separates missing editor controls from safe inference opportunities. It proposes shared effective values with explicit/inferred provenance rather than identical app/Java rules. No inference backfill or editor changes have been applied by that audit.


## Table and field schema authoring

`install_schema_authoring.py` installs grouped, metadata-defined Table/Field editors and registered backend calls. Required IDs are in the header; Definition contains schema inputs, Behavior contains nonvisual settings, Appearance contains presentation properties, and Legacy preserves the remaining properties. Existing content frames remain recoverable. Help is stored in ordinary AZ1333 Web Help Content fields.

AZ1002 N034/N035/N036 are native dictionary-backed flags for explicit SQL type, SQL required and inferred SQL default. AZ1001 A090/A091 store SQL character set/collation. New definitions infer type from AZ1028/AZ1021, CT/TEXT, camelCase SQL name, width/scale, Java key width/start and Java participation. Explicit choices survive subsequent defaults calls; zero decimal precision is a valid explicit value. Existing default/type policies are backfilled from native declarations without overwriting user choices. Screen defaults and SQL defaults are distinct: only safe typed literals become SQL, never backend-call text.

`dataMaintenance.updateTableSchema` now declares missing native storage from saved azTable/azField records, then applies the schema plan. New SQL tables use ordinary business-key primary keys, without JSON record serialization or technical hash keys. Existing imported codecs retain their native key/nullability representation. Metadata declaration and MySQL DDL are separate phases; DDL can partially complete and must be inspected before retrying. Narrowing, key changes, renames, required-data backfills, foreign-key design and existing charset/collation migrations remain explicit work.

`dataMaintenance.generateTableInterface` locally creates standard browser/editor/toolbar/class/menu metadata. Repeating it preserves existing controls and appends missing fields. The initial design is a simple vertical layout; complex layouts still need GUI/Details authoring. No Java business-source conversion was performed. The isolated Java probe now namespaces action/object component IDs to avoid collisions with field IDs while preserving old aliases where unambiguous.

The retained stock demonstration is AZ1794/studioStockDemo. The original Java DbFixFields methods were compiled unchanged in a disconnected harness, and their emitted columns/defaults/key requirements compared with the native table. The `ap` naming prefix and NUMERIC/DECIMAL alias are normalized. An independent Java Swing/bean feasibility output is under outputs/java-schema-authoring-proof; it does not claim production BrBean/BrFrame compatibility. See USER_GUIDE.md and the local narrated recording for the UI workflow.


The Details navigation chrome now offers Content frame selection from the current AZ1039 header and AZ1439 tab references, using the same designer document as GUI. It loads the selected AZ1033 through the standard renderer; property controls and writers remain metadata-defined. Switching requires clean current/parent Details records, resets stale child selections, and updates the GUI return target. No persistent property or schema extension is needed for this navigation context.


## Setup keys and app-only Notes

`install_table_keys.py` replaces the AZ1001 MASTER Trace record in place with class `DATA_MAINTENANCE:SETUP_KEYS`, backend path `backend_methods.data_maintenance.dataMaintenance`, method `setupKeys`, expression `call("DATA_MAINTENANCE:SETUP_KEYS", azTable)`. The backend requires Studio, a saved table and a saved SQL name. Generic frame calls now accept a bounded-request JSON `callInput` object; the method validates its own stage/size/parent/token. Initial calls request a dialog; preview is read-only; create rechecks the current metadata and commits all fields plus inferred new-key count/length together. Physical DDL remains the separate Update schema operation.

Missing keys use Java-compatible C1 VARCHAR segments with cumulative positions and ancestor relation references. A child inherits parent SQL names/types/widths and appends one segment. A001 defaults to CA/VARCHAR(90); MD01 is CT/TEXT named notes, with isJava off. Existing C fields are retained and only missing standard fields are offered. Existing MD01 must already be a compatible Notes definition. SQL-name collisions are blocked. Parent widths must agree between SQL and Java key metadata; parents with more than four components require explicit read-chain mapping. New segments are 1–255 characters and new combined keys are limited to 768 characters for a portable utf8mb4 primary key. Core metadata tables use dedicated schema migrations rather than publishing an unapplied column into the live metadata reader.

The app recognizes MDnn field IDs in dictionary compilation, schema planning, designer field libraries, rendering, filters and column settings. On record adapters MD fields have direct native-column bindings, with an SQL-computed map for hydration; they have no A/N slot and are not written into legacy snapshot arrays. Optimistic versions include their native values. The SQL-backed regression verifies multiline/whitespace persistence, stale-write rejection and unchanged legacy arrays. Java source remains unchanged: gap G25 covers unconditional MD-prefix exclusion across ERP readers, DbFixFields and bean/screen/browser/lookup generation while retaining the native app data.

Follow-up: extend parent-key copying to native numeric/C5 keys only after validating signedness, allocation ownership and legacy/native reference mapping; the current Setup keys path deliberately requires character segments.


## Table Add Field

`install_add_field.py` replaces Table Print Preview tools in place with `call("DATA_MAINTENANCE:ADD_FIELD", azTable)`. The registered class resolves `backend_methods.data_maintenance.dataMaintenance.addField`; Studio, saved-record and SQL-name checks are server-side. The dialog uses the standard AZ1028 lookup and the backend validates its active String/Numeric flags against existing A/N metadata. Allocation, duplicate checks, AZ1002 registration and epoch update share a transaction; concurrent allocation is covered. Undeclared occupied legacy array slots are refused. System metadata tables retain explicit migrations.

Shared schema defaults supply SQL type, numeric precision, controls and compatible type defaults; Java is enabled. Reserved Java names receive a field prefix. BIT/BOOL normalize to BOOLEAN, @TODAY resolves as a date default, and C5 display/filter behavior follows its actual SQL type so new character codes preserve leading zeroes while historical numeric columns remain numeric. Update schema remains a separate reviewed action. No Java source was converted.


## Focused metadata integration — proposed, not implemented

The next integration scope is limited to authorable temporary-object definitions, screen configuration, layout overrides and caller architecture. Prefer extending class calls and existing screen records, with conversion hooks for current editors and an optional Java snapshot emitter. See [the detailed scope and storage alternatives](../METADATA_INTEGRATION_SCOPE.md), including the additional adapter work needed for metadata read views with converter-backed writes. Accounts/sessions, source tracking and a wholesale dictionary rewrite are outside this proposal.


## Metadata rebuild performance and further cache work

The application theme is client-only: `web/theme.js` runs in the document head, restores `bdk.theme` from localStorage before paint and binds the sidebar toggle on DOM readiness. No user/account/metadata field is added. `web/theme.css` supplies the shared dark palette; component styles use semantic `--theme-*` tokens with their previous light colors as fallbacks. Keep future shared components on these tokens rather than adding separate editor/runtime dark styles or image inversion. Native controls use `color-scheme`. `screenFont` adapts the default authored black foreground through the shared ink token; explicit other metadata colors remain authored values. Bridge's surrounding UI is themed; sandbox-published content retains its own styles. Theme changes do not rerender a form, navigate, save metadata, or modify shared Bridge state. Storage failures retain an in-memory toggle; storage events synchronize tabs.

Authored text normalization is shared by controls, SQL beans, native-column writes, metadata registration through `sql_storage.put`, and cloning. `erp.text_values` trims Unicode whitespace at the two ends of CHAR/VARCHAR/TEXT values without collapsing interior formatting. Text is trimmed before width validation; textarea/CT/MD01 fields follow the same edge rule. SQL snapshots for written fields are kept consistent with named columns. JSON content, binary data and dedicated password handling are excluded. Packed `__legacy_key` / `_legacy_key` identities retain their fixed-width geometry, and existing native keys are addressed exactly and not renamed on a normal update. No historical bulk cleanup or SQL type conversion is performed. Frame-class key mirrors compare their trimmed value to avoid a perpetual no-op class rewrite after normalization.

The runtime already caches database dictionary rows and compiled definitions by metadata revision. The save-return optimization removes unnecessary legacy-array reconstruction, compiles storage adapters on demand, reads narrow class registries and reuses cached native dictionary columns for production-query compilation. Metadata refresh requests after Save are concurrent, with explicit saving/refreshed status. The read-only SQL-type preview does not need a persisted session object; it is derived per evaluation.

Grouped definition reuse is now implemented in `erp.definition_cache`. The original global monotonic publication remains authoritative for transaction checks and cross-process observation; modification timestamps are not used. Compiled menus, content/container screens, table beans and browser/lookup columns record their metadata dependencies. Record selectors retain exact keys or prefixes, including empty selections, so inserts, deletes and renames are noticed. A container inherits dependencies from cached child definitions. On a new publication, unchanged source revisions avoid rereads; changed selectors are fingerprinted and only affected consumers rebuild. Field dictionary reads belong to the field group and feed their consuming table/screen/browser/lookup entries. Schema consumers also fingerprint their table's native SQL attributes. Groups include table, field, screen, browser, lookup, toolbar, class, index, menu and type.

Narrow SQL registries and older revision-cached helpers explicitly declare source-revision dependencies, including class registrations and archive policy. New cached helpers must do the same: use `m.records()` within a captured compilation, propagate nested cache dependencies, or declare `definition_cache.revision(table)` / `definition_cache.table(table)`. Do not cache business rows or session objects here. Column catalogs return defensive copies; menu keys include group, Studio access, menu flags/access and settings identity. Cache reuse cannot confer another user's permissions. Global revision changes during compilation or validation reject the result; unchanged content tokens survive unrelated edits while save checks use the validated current publication.

Infrastructure/SQL-attribute changes, source creation/removal/rebinding, epoch-only changes and unclassified metadata retain global invalidation. Infrastructure fingerprints cover existing epoch-trigger tables outside source-backed storage and the older manually-published structures. The low-level shared SQL dictionary still refreshes conservatively by the global epoch; this pass avoids recompiling unrelated consuming definitions, rather than replacing every bootstrap cache. The cache holds at most 1,024 entries, preferring to retain menus over secondary definitions. Concurrent misses share compilation.

`erp.cache_warmup` starts a read-only background worker after the HTTP socket is bound. It resolves enabled account profiles, builds each distinct permission-context menu before anyone logs in, then warms up to 24 common reachable editors, browsers and lookups per context (prioritizing the authoring screens). It does not load business records or create sessions. Menus come first; rarely-used forms remain lazy. Warm-up progress, completion and failures appear in `work/server.log`. The server accepts requests during warming; an immediate request can wait for the same compilation rather than duplicate it. `ERP_CACHE_WARMUP=0` disables warming; `ERP_WARMUP_DEFINITION_LIMIT` adjusts secondary warming, with zero meaning menus only. Graceful shutdown cancels the worker. Unsupported definitions do not prevent normal lazy loading of the rest of the app.

The earlier November 4 optimization pass retained conservative invalidation. Production-query compilation indexes table aliases once per revision, shares identical effective queries across production-item identities, and caches unsupported-query diagnostics within the bounded revision-keyed cache. Unsupported queries remain blocked; unexpected runtime failures are retried. Menu construction passes already-loaded production/browser records and its revision into selected-browser scope compilation. The SQL membership filter, ordering and cap are still executed against current data; the grouped cache above extends that earlier work.

Comparison with the existing optimization plan:

| Work | Status after this pass |
| --- | --- |
| Bounded read-connection reuse; cached dictionary/definitions; narrow dictionary projections | Already implemented; retained |
| Remove repeated compilation and metadata reads inside a menu build | Extended in this pass |
| Refresh by monotonic metadata revision | Retained, including unsupported-query diagnostics |
| Invalidate only affected definitions and dependencies | Implemented for observed records/schema consumers; unknown/infrastructure changes retain global fallback |
| Prepare caches before login | Implemented: background startup warming by actual access profile; bounded secondary definition warming |
| Reduce remaining cold-start catalog reads and production-scope SQL cost | Next profiling target; preserve record codecs, filters and permissions |

Three alternating fresh-process comparisons against commit `89d68ca`, at one unchanged database revision, reduced median cold menu compilation from 12.3189 to 11.3873 seconds (7.6%). Warm menu time remained approximately 35 ms; Table form timings were essentially unchanged. All six menu/route/permission descriptor hashes match. These are local component timings, not end-to-end login or Save timings, and are not directly comparable to older measurements with a smaller menu catalog. See `validation/optimization-comparison.json` and the validation notes.


Add Field now publishes type-specific dimension requirements to the dialog and validates them again server-side. Character types require length; NUMBER/DECIMAL require length and precision, using the DbFixFields length+1 convention and MySQL digit/scale bounds. Dimensionless SQL types discard stale dimension inputs and keep catalog display width with zero SQL precision. The create call accepts an optional precision argument; omitted decimal precision retains the catalog default. The shared literal quick-search helper converts binary projections to UTF-8 before lowercase comparison, applying consistent case-insensitive lookup search without changing identity comparisons or explicit query predicates.


## Foreign Add Field

`erp.foreign_fields` resolves the target’s contiguous C-key sequence, offers compatible saved local fields for earlier segments, and checks existing parent-link ancestry. Add Field inherits the last key’s semantic type/A-N family plus effective native SQL type; this preserves C5 keys whose physical SQL is BIGINT instead of treating them as fresh VARCHAR fields. AZ1002 A004/A015/A017/A018/A020–A023 and the normal scalar properties carry the relationship. Java remains enabled; key generators and required-key/default semantics are not inherited.

Parent eligibility follows related-module/table identity in the child's preceding C-key segments, not SQL type, width, signedness or A/N family. The dialog asks for only the immediate parent field and previews its inferred ancestors. The server follows that field's saved local parent references, verifies each ancestor's related table, rejects missing/cyclic/inconsistent chains, and writes the expanded ancestor list to the existing AZ1002 slots. Full older `keySegments` payloads remain accepted only when they match that inferred chain. New requests send `parentField`; this is a request property, not a new database field. Java `beanAll`'s ordered C-key ancestry and related-module/table matching remain the reference; Java still receives the standard expanded metadata without source changes.

SQL declaration inheritance is separate from eligibility. The metadata-only type path reads saved SQL attributes even before the owning SQL table exists, preserving UNSIGNED and other declarations for the newly created child field. It does not change the chosen parent field's SQL declaration. Existing schema reconciliation and SQL constraints remain in place.

The existing backend class accepts a foreign-description stage and a create request containing relatedTable, keySegments and a metadata revision token. Save rereads the target/local definitions inside the metadata allocation transaction; missing mappings, incompatible types, inconsistent parent chains and changed metadata cannot create partial fields. SQL field attributes preserve native unsigned/character settings, nullable references and blank-as-NULL behavior through Update schema. Native browser relationship traversal now recognizes complete AZ1002 links alongside physical SQL constraints, as the record adapter and delete/reference analysis already do. No Java source or new dictionary columns are required.

`install_field_relationship_tab.py` exposes AZ1002's existing relationship fields on a dedicated Foreign key tab without resetting other layouts or the SQL-type header preview. It retires the duplicate Behavior controls and condenses the remaining controls. `install_schema_authoring.py` invokes it for rebuilds. `/api/frame/lookup` and `/api/frame/lookup/edit` derive parent restrictions from the authorized frame/field metadata and the standard record binder. Generic wizard lookups remain separate.

Lookup creation uses the ordinary record editor/writer and `new_record_action`, matching Java `lookupAll.editAction`'s MASTER editor/init flow and `editAZ1318MASTER`'s constructor-supplied parent beans. Embedded Create tools use their declared Java editor; a generic lookup Create action is supplied when needed. The server computes parent seeds from the verified embedded relation or field-lookup components, stores them in a session-bound call context, and applies them before resolving related reads/defaults. Parent values are disabled in the editor and checked again on evaluate/save. New records persist only on Save. No Java source conversion is involved.

Reference-validation policy: the shared SQL/bean writer permits unresolved foreign values while historical metadata is being cleaned up. Business/reference validation runs only in an explicit table on-save routine or the custom Add Field workflow. Do not add a blanket foreign-record existence gate to ordinary saves or identity conversion. Known legacy SQL identity remapping remains active; unresolved values retain their direct SQL representation when the field type permits it. Database constraints, required keys, type checks, schema/version guards and editor permissions still apply.

`erp/child_keys.py` implements Java `rise.handcode.getKey.get(module, table, parentKeys)` for embedded Create: scoped SQL maximum plus AZ1001.N039 Sequence Interval (minimum 1), with parent SQL identity translation where needed. It does not use Sequence Begin, a power-of-ten formula, or rounding. `lookup_edit.create(..., allocate_child=True)` records the suggestion in the existing session call context; only embedded launch enables it. The shared bean/native writers recheck an unchanged suggestion inside their existing locked Save transaction. Parent seeds remain protected; edits to the suggested child ID stay explicit. Opening/cancelling a new editor creates no SQL record. Key-width/type bounds and schema/version guards continue to apply.


## Frame class registration on save

`erp.frame_classes` runs inside the standard SQL writer transaction for AZ1039; ordinary forms, Details, GUI, interface generation and mobile generation share it. Saves of header/content fields, objects, tabs and frame buttons ensure registrations for their owning containers. Browser Clone explicitly invokes the same helper because its insert path uses raw SQL. No regeneration or Java source changes are required.

A normal frame `AA1001MAIN00` receives AZ1036 `EDITAA1001MAIN00`, target AA/1001/MAIN00, Java filename `editAA1001MAIN00.java`, and a blank AZ1039 A006 is filled with that class ID. Existing implementation aliases and custom class properties remain intact. A conflicting canonical class target aborts the transaction rather than overwriting another frame. Automatically maintained descriptions follow title changes only while they still match the prior automatic title. No-op frame saves can repair a missing registration.

Toolbar Edit and AZ1312 A009 editor links resolve the live AZ1036 target/tab, as Create already does. Specialized Java methods, argument-dependent actions and cross-table Edit mappings still need adapters; legacy unregistered actions retain their existing fallback. Metadata revision changes invalidate the cached registry.

New registrations carry `Frame registration: <container>` in existing AZ1036 A012. Delete treats only that exact marked canonical registration as owned by the frame, showing it in the reviewed impact; unmarked/custom classes remain ordinary references. Clone does not copy the registration and instead registers the new frame. Generated SQL columns are excluded from raw clone inserts.


## Build interface updates

`table_interface.prepare` is read-only and returns the optional-additions dialog for an existing MASTER screen/browser. The backend call accepts boolean `addScreenFields`/`addBrowserFields` options; a fresh interface still receives all fields. Browser-toolbar calls now validate and pass an optional object `callInput` through the same execution context as frame calls. Every submission reauthorizes the action and selected record. The frontend shares one rebuild dialog between frame and browser callers. Cancel performs no generation.

Generation does not insert/update/delete menu nodes. It ensures ordinary New/Save/Abandon frame buttons and Edit/Create toolbar classes, preserving occupied/custom IDs and using the active toolbar/header. Studio-authorized Clone/Delete tools use the existing reviewed operations; a regular-toolbar Delete action supports multiple selected rows. Frame classes are repaired through the shared transactional registration hook even for an existing frame.

Child lookups use AZ1003/AZ1004/AZ1303 plus parent AZ1033/AZ1633/AZ1439 records. They are added only from a verified complete C-key parent prefix, preserve existing child lists, and do not create physical foreign keys. Native embedded lookups can use that complete type-compatible AZ1002 relationship when no SQL dictionary foreign key exists; ambiguous/incomplete/mismatched relations remain unavailable. No generic foreign-record save validation was added. Java source is unchanged.


Short frame IDs use a trimmed public identity in GUI documents/library entries and retain their original fixed-width SQL identity on writes. `screen_designer.identity` accepts trailing space padding within the twelve-character key width; content/document loaders normalize it before building base-token and screen maps. Existing rows retain their key mirror on no-op/shared-frame saves. Client attachment also normalizes old cached palette IDs. Empty containers still require attached, saved content before switching to Details; the status explains that step.


`erp.selected_browsers` adapts the existing Java AZ1312 `INTERPRET MENUBROWSER` action for the exact AZ1018 C000/C001/C002 expression stored on ADMINS/JAVA01 toolbars. No Java expression is executed. The selected stored AZ1018 key supplies the destination; short padded IDs are normalized and a blank browser segment defaults to MASTER. Explicit production-reference fields retain precedence. The adapter runs before generic frame-class Edit resolution.

Navigation registers BROWSER destinations only through reachable selected-browser launch tools. Source production-catalog predicates/caps, target hidden/security settings, archived storage restrictions and native read policies remain enforced. Existing target indexes and custom SQL go through the query adapter; unsupported configured queries never fall back to an unrestricted browser. Metadata revision invalidation refreshes the route graph. No class/menu records, Java files or SQL schema were changed.


## G26: selected-browser shared Java identity review

The Launch fix already retains the same `INTERPRET MENUBROWSER` AZ1036 class and AZ1312 parameter expression used by Java. Before the fix the app exposed that action as unavailable; Java already resolves it to `rise.handcode.INTERPRET.menuBrowser`. No Java changes, new class record or call conversion are required for this specific identity. Detailed before/after findings, optional G24 dispatcher work and acceptance checks are in `outputs/java-screen-generator-gap-analysis.txt`/`.json` (G26), with source fingerprints in `validation/selected-browser-java-compatibility.json`.

Full runtime parity remains unclaimed: compare account/browser/developer security and window/index semantics. The user confirmed Java's SYSTEM “Menu override” behavior has one edge-case use; retain it as a deferred low-priority parity fixture, not a blocker or a mainstream migration task. No ERP changes were made.


## Unimplemented save-hook policy

Missing Java save adapters no longer reject an ordinary Save. `lifecycle.SaveContext` invokes supported adapters only and returns structured `missing-save-hook` warnings plus skipped lifecycle events for hooks on the saved tables. Explicit backend call hooks whose module/class/method is absent also produce a warning; availability is checked dynamically on Save rather than cached with metadata. Existing implemented validation, SQL constraints, stale-write checks and change-review policy remain enforced. Import/runtime errors in an existing implementation are not treated as missing hooks.

The save result carries the warning text (routine, arguments, screen, table and phase). A dismissible global save note remains visible across form closure/pane changes, clears on a later warning-free Save, and is removed on logout/session reset. Skips are logged after a successful commit; record-adapter audit descriptions include the skip note when auditing is enabled. Native column saves return/log warnings without changing their existing audit policy. No metadata or Java hooks are deleted or rewritten.


Lookup activation is shared with existing buttons: modal row double-click/Enter invokes the Select callback with the same parent scope, and guards against concurrent selection/edit operations. Embedded row double-click/Enter invokes the exact action selected for its Edit button, respecting editScreen, reason, table and permission checks; it never substitutes the browser default action. Plain single-click highlights immediately, with the related-record read briefly deferred so rerendering cannot destroy the row between the two clicks. Pending reads are cancelled by activation, refresh or rerender; checkbox, modified selection and keyboard navigation retain their existing immediate selection paths. No save or Java metadata changes are involved.


Dictionary Delete selected dispatches from `erp.browser_tools.execute` to `erp.dictionary_delete` for AZ1001 roots. The ordinary AZ1036 browser-delete class remains the entry point. Owned metadata and SQL/source registrations are reviewed together; unknown/shared ownership, core/runtime storage, external SQL constraints and cycles block deletion. Physical tables are renamed to private staged names before the metadata transaction and restored on rollback. Durable private journals complete or restore interrupted DDL at startup under the schema-maintenance advisory lock. AZ1002 deletion uses the ordinary reviewed record engine, captures exact pending column identities, and leaves SQL storage until Update schema reconciles the journal. It never guesses a removed field's SQL name from ordinals. Other native/imported browser operations keep their existing authorization, cascade, clear-reference and stale-token checks.

### MAIN design workspace

The additive metadata workspace is documented in [MAIN_WORKSPACE.md](../MAIN_WORKSPACE.md). Its top-level Design workspace entry uses MAIN record editors, browsers, lookups, indexes and toolbars for the data-to-interface lifecycle; original screens remain intact. Screen, Browser and Lookup catalogs include both form Edit and the existing visual-editor class action. Definition compilation, child relations and source consumer coverage are audited separately from the disposable live creation flow.

Two shared runtime adjustments support the new data: lookup Add/Edit honors an explicit ordinary class-backed editor on the requested browser/lookup, and form backend calls display returned messages in the existing status area. Neither requires a MAIN-specific renderer. Java-only labels/help are ordinary AZ1333 records; reviewed authoring text lives in erp/main_workspace_properties.json for reproducibility. No Java source was changed.

Remaining boundaries: Java-only controls are editable metadata, not new Java execution adapters; dynamic/reflection consumers cannot be exhaustively proven by a static scan. The original visual-editor Details switcher and supporting catalogs are preserved. The new MAIN path offers independent grouped maintenance of content, fields and objects. Existing gaps in Java call conversion, arbitrary query expressions, runtime infrastructure integration and mobile presentation remain tracked here and in the scope documents; MAIN does not implicitly resolve them.

Design workspace guidance and catalog sections are stored in the existing `APP:MAIN` menu parameters. The common menu renderer presents those descriptions, route links and groupings only for menu items the user can access. `install_main_guidance.py` adds this data without replacing other parameters; run it after installing the MAIN workspace. The sidebar groups the existing help and theme switches under Preferences. No additional SQL columns or tables are required.

### MAIN and shared-interface design review — 2026-11-05

The [design review](../UX_REVIEW_2026-11-05.md) assesses partial self-referentiality, all 22 MAIN catalogs, the metadata for all 22 forms, representative live edit/lookup/editor flows and desktop/phone navigation. It proposes five ordinary submenu task areas, concise owner-aware lists, function-based form groups, specific help, and consistent navigation/context/action/content regions. Reuse existing theme/component patterns across surfaces; Java is a familiarity guide for workflows, not a visual target. Preserve the original screens and keep the new views editable through standard metadata tools. No screen-specific JSON overlays are proposed.

Pending shared work includes reachable actions/tabs, record scroll reset, duplicate embedded Edit cleanup, numeric display formatting, and authoring access for menu guidance currently stored in read-only parameters. Related-table browser/lookup display columns are scoped as G27; mobile pinned geometry and initial generation refinement as G28. The review found that mobile generation's old coordinate-copy loop needs alignment with the current absolute/integer positioning helpers before layout refinement.

Saved mobile variants already preserve edits and are reused. Generation is offered when an eligible desktop frame has no alternate; the server refuses an existing alternate or destination ID. No regeneration/merge feature is needed for the current flow. The existing variant suite reports 12/13 passing unmodified; its navigation fixture passes when the newer outer definition cache is isolated (13/13 for that diagnostic run). Fix the fixture's cache isolation before treating it as a clean regression result. Review evidence and limitations are linked from the design document. This update is documentation only; no application or Java implementation was changed.

### Usability targets and next-pass boundaries — follow-up

[USABILITY_TARGETS_2026-11-05.md](../USABILITY_TARGETS_2026-11-05.md) lists 16 findings, likely value, evidence and expected status after the proposed pass. Fold only its metadata-only MAIN refinements into the design plan: task-first tabs, compact owner-aware lists, meaningful headings/help, and guidance distinguishing Add Field from the full field-definition form. A combined module/table reference selector and other new controls remain future targets. Existing custom-dialog improvements (especially creating a missing parent field while retaining the Add Field child draft, better lookup routing and a consistent Build interface review) are candidates for separate scope selection, not already approved implementation tasks.

**Unresolved defect U16:** AA1001 → Build interface reports `Write failed` after a duplicate `azToolbarTool.business_key` (`AA-1001-MASTER-1`). The existing projected key is `AA1001MASTER1 `; generator allocation compares text keys and proposes zero-padded suffixes. Confirm canonical native-key handling in an isolated regression fixture. The failed live request rolled back, the metadata revision was unchanged, and no new MASTER frame/browser remained. No fix was made during review. Also assess the inconsistent preflight: a missing MASTER interface generates immediately, whereas an existing one opens a choices dialog. See the follow-up's evidence and U15/U16 scope distinction.

### Implemented MAIN navigation refinement

After implementation authorization, `refine_main_navigation.py` moved the 22 existing MAIN catalog links into five ordinary menu pages. The root now offers five task areas. All changes are restricted to `APP:MAIN` menu records; target and access fields are preserved. Runtime graph checks preserve all 22 routes with no unavailable reasons, and 13 unified-menu tests pass. A pre-change metadata backup and scope checks are under `validation/main-refinement/`. This checkpoint implements navigation grouping only; proposed form, list and shared shell changes remain pending. No commit was made.

### MAIN refinement and shared regions completion

MAIN metadata refinements are applied and validated (22 forms, 623 preserved bindings, 111,048 outside records unchanged). The separately authorized shared visual-region pass adds `web/workspace_regions.css` and semantic shell labels without changing authored coordinates or backend behavior. The focused suite passed 32 tests; representative live light/dark and phone-width checks completed. See the UX review completion checkpoint and validation artifacts. Changes remain uncommitted.

### Related display columns (G27)

Implemented shared LEFT JOIN resolution from existing AZ1303/AZ1318/AZ1002 metadata. Duplicate target fields retain column identities; two source customer fields can precede both description columns. Related values are read-only; joins require complete keys and target access. Browser/selection/embedded lists, designer preview and browser filter/sort share the handling. Java and metadata schema unchanged. Tests and live read evidence: `validation/related-columns/`.

### Mobile pinning renderer

Rendered mobile pinned fields use label above input and related description below, with runtime row clearance and wrapping. Desktop, explicit unpinned geometry, stored coordinates and the generator are unchanged. Validation: `validation/mobile-pinning/`; initial mobile generation improvements remain pending.

### Initial mobile generator refinement

G28 initial generation now preserves groups while pairing suitable short source-row neighbors, tightening wrappers, keeping meaningful captions, fitting the actual content width, and generating thumb-sized positioned actions. Coordinates use the shared integer positioning path, fixing stale copied absolutes. Existing mobile alternates remain protected. Verification and screenshot: `validation/mobile-generator/`; repeatable disposable SQL check: `tools/check_mobile_generation_roundtrip.py`.

### Authoring recovery follow-up

Add Field preserves a child draft while creating its required parent, refreshes the related-key token/options and supports earlier ancestors through the same dialog. Root/ancestor cancellation semantics are explicit; saved parents remain saved. Parent dialogs inherit their required target/type. No generic writer validation was added.

Build interface now always returns a preview first. It shows target IDs and existing/new state; saved designs retain append/skip choices. Under the metadata transaction lock, generation rejects stale previews. Tool allocation normalizes child IDs numerically while retaining Java-padded output and existing records. Duplicate SQL identities roll back with an operation-specific message. Unit/native-SQL and live browser checks are under `validation/authoring-recovery/`. No changes were made to AA1001 or Java source.
