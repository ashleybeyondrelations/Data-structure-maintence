# Focused metadata integration scope

> This is a scoped design analysis and alternative-storage proposal. The [project charter](PROJECT_CHARTER.md) owns current goals; [DEVELOPMENT M06](DEVELOPMENT.md#milestone-work) owns implementation status. These alternatives are not competing authoritative storage systems or an instruction to implement all of them.

Recorded November 3, 2026. **Planning only: no application, schema, data or Java changes are authorized by this document.** Candidate table/field names below are proposals; no dictionary IDs or field slots are reserved.

## Intent and boundary

The metadata is application data: it should author the definitions the web application consumes, rather than merely describe independently maintained infrastructure. Current GUI, Details and menu editors must retain their workflows through conversion hooks where necessary. Web and Java need usable representations of the same authored intent; they do not need identical runtime behavior or one-to-one storage. Java compatibility can be provided by an explicit emitter into a flatter, unhooked data file.

Limit this review to four areas: temporary-object authoring, screen configuration, layout overrides and caller architecture. The preferred caller direction is extending the existing class-call mechanism. Accounts, sessions, source tracking, interpretation evidence and a wholesale SQL-dictionary rewrite are outside this scope. Existing infrastructure protections need not be removed globally.

All infrastructure tables already have AZ1001/AZ1002 registrations. Their protected registration is not equivalent to authoring their full behavior through metadata. This work concerns authority, editable relationships, conversion and runtime consumption—not another registration sweep.

## Current implementation anchors

- AZ1039 containers, AZ1439 tabs, AZ1033 content frames, AZ1333 screen fields, AZ1633 panels and AZ1339 commands are existing screen-definition records. Extend these before creating replacements.
- `temporary_control_bindings` (AZ9019) associates an AZ1333 control with an object slot, property, scalar type, sensitivity and literal default. `temporary_objects` (AZ9021) and `temporary_object_values` (AZ9020) hold session/request instances. `erp/temporary_objects.py` manages ownership, typed values and expiry; sensitive values can remain in process memory. The designers already preserve dictionary-linked temporary bindings.
- `direct_screen_links` (AZ9000), `toolbar_frame_targets` (AZ9015) and `toolbar_target_provenance` (AZ9016) supply specialized target resolution. `erp/screen_links.py` and `erp/relational_links.py` distinguish content frames, containers, implementation symbols and toolbar targets.
- `layout_overrides` (AZ9001) holds JSON overlays read by `metadata.definition`; server endpoints write them separately. Base geometry and styling already exist in the ordinary screen records, including distinct web absolute coordinates and Java grid coordinates.
- AZ1036 already has app backendPath/backendMethod fields alongside Java class metadata. The dispatcher supports call notation, passed objects, returned changes and screen lifecycle calls. AZ1790 menu definitions have caller_class, but `erp/menu_callers.py` still restricts resolution through a fixed CALLERS adapter dictionary. Java implementation symbols and direct screen references are not interchangeable with callable classes.

## 1. Temporary objects: author definitions, instantiate at runtime

### Required authoring model

Add a metadata-managed **Temporary object definition** table and child **Temporary property definition** table if reusable authorable definitions are desired. These are definitions, not extra copies of runtime values.

Candidate parent fields: definition key, name, description, scope (session/request), enabled status and revision. Candidate child fields: property key/name, scalar type, sensitivity, default mode/value, required status, length/precision where applicable, display label and help. A nullable Java dictionary-field reference can live on a property or binding; decide where it belongs based on whether the same property may map differently on different screens.

Extend existing binding metadata to reference definition/property keys while preserving object-slot aliases. Permit a dictionary-field reference to coexist with temporary storage, as it does today. If a screen-specific anonymous property remains useful, explicitly distinguish it from a reusable definition; avoid an accidental second authoritative definition.

### Editor/runtime work

- Provide an object/property browser and edit screen through metadata, with child property lookup.
- Extend the current field palette with temporary properties; placing one creates an ordinary AZ1333 control plus its temporary binding. A physical business-table column is not required.
- Add conversion hooks to GUI and Details saves so existing binding controls continue to work; load hooks reconstruct the same editor model.
- Validate property names/types, defaults and dictionary compatibility before save. Renaming a property must update references or refuse while referenced.
- Runtime resolves the definition, creates session-owned instances and validates passed values. Existing ownership, expiry and sensitive-value behavior remains enforced by backend methods.
- Define a policy for already-open objects when definitions change: detect revision mismatch and migrate explicitly or require reopening; do not silently reinterpret stored values.

### Java output

Only explicitly mapped properties emit AZ1030-compatible ties or another supported Java representation. Unmapped web-only properties are omitted with a clear export report. Never export session instances, passwords or other runtime values. Rare replacement of an AZ1030 tie must have a declared mapping and preservation test, not an automatic rewrite of every AZ1030 field.

### Size

Moderate: two proposed definition tables, binding extensions, palette/editor integration, runtime definition resolution and an optional Java conversion adapter. Existing session storage can stay intact.

## 2. Screen configuration: one editable target model

Keep the existing screen tables authoritative for content, placement, tabs, panels and controls. Inventory properties each editor actually reads/writes before selecting new fields; much of this is already modeled.

For specialized navigation references, compare two implementations:

1. Extend existing owner records with explicit target fields where each owner has one fixed target slot.
2. Add a shared **Screen/action target** child table where owners have multiple events or targets. Candidate fields: owner table/record/field-or-event, target kind, container or content-frame reference, optional tab, caller-class reference, arguments and enabled status.

These are alternatives, not instructions to duplicate every target in both places. Use typed owner references and explicit target kinds; preserve the distinction between container, content frame, class action and Java implementation symbol. A lookup must validate the target against its kind. Prefer class calls for operations, including designer launches, rather than disguising operations as browser or container destinations.

### Conversion work

- Enumerate consumers of AZ1339 commands, AZ1312 toolbar tools, AZ1790 menus and existing direct links.
- Supply a common target resolver plus converters for old owner/event encodings and existing editor payloads.
- Migrate usable `direct_screen_links` and `toolbar_frame_targets` records losslessly; keep import evidence in provenance rather than treating it as a runtime destination.
- Preserve unresolved targets as explicit diagnostics; never guess a different class or screen.
- Update save, clone, delete/reference clearing and browser refresh paths to handle the new relationships transactionally.
- Export only the target representation each Java consumer understands. Navigation resolution must not execute arbitrary Java classes in the web server.

### Size

Moderate to large depending on whether targets become one reusable child table or a small set of owner fields. The difficult work is consumers and round trips, not adding columns.

## 3. Layout overrides: converge supported properties

First inspect the retained override records and classify every property: already represented in ordinary metadata, genuinely web-specific, transient/editor-only, or unsupported. Do not introduce a replacement table simply to preserve an unexplained JSON blob.

Preferred treatment:

- Convert values already represented into the existing AZ1333/AZ1633/AZ1033/AZ1039/AZ1439 records using editor conversion hooks.
- Add explicit fields to the appropriate existing table for stable missing properties. Examples to assess include web-only sizing/responsive settings and per-part presentation; these are candidates, not findings that every example is currently absent.
- If a property varies by desktop/mobile or another named variant, use the existing variant structures where sufficient. Consider a **Layout variant/property** child table only for combinations those structures cannot express cleanly. Avoid an untyped property bag as the default design.
- Exclude selection, zoom, unsaved edits and other editor/session state from persistent screen definitions unless there is a separate deliberate preference model.

An old override loader may temporarily become a read converter over the canonical records. Save must update canonical metadata through one transaction and invalidate the compiled screen cache. Once all properties have a disposition, retire the overlay as an independent writer. A compatibility export can retain the old shape without making it authoritative.

Test initial positions, pinned/unpinned labels/descriptions, panel-relative coordinates, integer web pixels, nearest Java row/column, variants and edits in both editors. Preserve intentionally different Java/web coordinates and the existing rule that Details grid edits move web coordinates to the corresponding grid point.

### Size

Small to moderate if the live override uses already-modeled properties; larger only where the inventory reveals missing semantics. Inspect the payload before estimating migration effort more tightly.

## 4. Callers: extend AZ1036 and call notation

Preferred direction: reuse AZ1036 and the existing backend dispatcher rather than add another parallel caller registry. Keep Java code identity/method metadata and web backend identity distinct on the same record.

Review existing class, action, parameter and lifecycle fields before assigning any new fields. Candidate extensions, only where existing metadata cannot express them:

- Supported invocation contexts (menu, browser tool, screen command, field event, lifecycle).
- Declared argument/object contract and result/action kind, possibly as child parameter/result records where cardinality requires it.
- Required access/feature gate and missing-implementation policy.
- Target-specific export mapping when Java cannot directly consume the shared call expression.

The implementation must distinguish a server method result, a browser navigation result and a request to launch an editor. Preserve the standard writer/context handling for returned object changes; do not let UI callers invent privileged writes or execute arbitrary module paths.

Replace the fixed menu CALLERS routing incrementally with registered class capabilities and a bounded client action-result handler. Keep a capability check for supported UI operations; data registration alone cannot make the browser implement a new operation. File-based backend methods can remain extensible without regeneration.

Existing absent backend implementations should retain their agreed ignore behavior where applicable. Explicit user navigation/action launches should still provide an honest unavailable result instead of claiming completion. Define this per invocation context during implementation.

Java emitter adapters may flatten call metadata into the old class/argument form or emit a compatibility file. Unsupported web-only calls must be identified. No Java dispatcher conversion, Java source edits or broad default-expression conversion is part of this scoped plan.

### Size

Moderate, with result/navigation handling and permissions more significant than schema changes. A separate caller table is a fallback only if concrete class-model constraints justify it.

## Storage and compatibility choices

### A. Canonical metadata tables with edge converters — preferred

Edit metadata-managed application tables directly. Existing editors convert their payloads into these records; runtime compiles/caches them. Java consumes an emitted file. This provides one authoritative representation and the fewest synchronization paths.

### B. New canonical definition tables

Useful for reusable temporary definitions or repeated typed targets that do not fit existing records. Register tables, fields, keys and relationships through the normal dictionary. Existing editors need read/write adapters; runtime and export consume these records. Do not create new tables solely to rename existing adequate ones.

### C. Metadata read views with a nonstandard write middleman

A viable transitional alternative when preserving current application storage substantially reduces risk:

1. Existing application base tables remain authoritative during the transition.
2. A stable SQL view projects their data in the shape exposed by metadata browsers/editors.
3. An explicit write adapter receives create/update/delete intentions, validates them and converts them into transactional writes to the application base tables.
4. Reads return through the view; the writer reloads the result and refreshes the browser/editor.

This is **not available merely by registering a view today**. It requires a new storage-adapter contract: separate read relation and write handler, logical keys, writable/derived fields, row-version computation across contributing rows, permissions, reference traversal and error translation. Schema maintenance must operate on base tables, not attempt ALTER TABLE on the view. Clone/delete must use the converter and cannot bypass ownership/cascade rules.

Avoid direct SQL writes to a multi-table view and do not assume MySQL makes it safely updatable. Converters must join the caller's transaction, validate all changes before mutation, and avoid recursive metadata evaluation. Cache invalidation must occur on all successful base-table write paths. Conflict detection must cover the source rows, not merely the displayed projection.

For legacy-shaped consumers, the inverse is also possible: canonical metadata base tables with compatibility read views over them. That is preferable once canonical ownership moves to metadata. Pick one authority per phase; do not maintain two independently editable representations with bidirectional synchronization.

### D. Java snapshot emitter

A separate deterministic exporter reads a coherent metadata revision, validates references, applies explicit Java mappings and writes a versioned flat artifact atomically. Include a manifest, source revision and unsupported-property report. No secrets, sessions or transient instances. Repeat export must be reproducible; export does not write back into metadata. Whether the output is an old-layout data file or another format depends on the actual Java reader contract, which needs a focused feasibility check.

## Suggested sequence and acceptance

1. Inventory the four areas and their active payloads/consumers; identify one authority and property disposition for each. Freeze a backup and baseline before any later implementation.
2. Prototype one reusable temporary object/property placed from the palette, and one menu/designer launch through the expanded class-call path. Choose direct tables versus a view adapter from these examples.
3. Add typed screen-target conversion, migrate the single retained layout override only after property review, then round-trip both existing editors.
4. Add Java export adapters only for required shared cases; do not block useful web authoring on broad Java parity.

Acceptance checks: create/edit definitions entirely through the interface; add a temporary property to a screen; save/reopen in GUI and Details without lost properties; preserve existing Java AZ1030 mapping; validate session isolation and sensitive values; resolve menu/tool/field calls correctly; test clone/delete/reference clearing; reject stale writes; invalidate caches; compare layout before/after; and verify export/readback against the actual Java consumer when that emitter is undertaken.

No change to the remaining infrastructure tables is needed to deliver this scope. Schema inventory coverage already exists. The missing work is a consistent authoring/conversion contract across these four areas, not wholesale infrastructure replacement.
