# Current work and acceptance

Consolidated 5 November 2026, after source checkpoint `6d960d4`. This is the authoritative work list. The [project charter](PROJECT_CHARTER.md) defines scope and standards; the [archived implementation journal](history/DEVELOPMENT_HISTORY_2026-11-05.md) retains the previous chronological record. Dated reviews and generated gap reports are supporting evidence, not additional live backlogs.

This consolidation changes documentation and verification tooling. It does not implement the newly clarified schema/Java targets, rerun every historical test, or start the next usability walkthrough.

## Status rules

- **Verified implementation:** scoped code/data behavior has linked passing evidence. This does not imply all adjacent behavior is complete or that evidence was rerun today.
- **Partial:** a supported subset exists; the remaining boundary is explicit.
- **Planned:** selected milestone work without completed acceptance evidence.
- **Recheck:** an earlier observation needs current reproduction before it is called an active defect or closed.
- **Future:** a recommendation outside current selected implementation work.

Deployment identity is recorded separately in [RUNTIME_IDENTITY.md](RUNTIME_IDENTITY.md). No issue becomes complete solely because source was committed, a document says so, or a related feature passed tests. Feature acceptance belongs in the entries below; test logs supply dated observations against it.

## Milestone work

| ID and status | Scope and acceptance | Implementation and evidence |
| --- | --- | --- |
| M01 — Planned validation | **Complete authoring walkthrough.** Exercise both creating a new table-to-interface design and revising an existing one through MAIN and representative GUI/Details paths. Cover keys, ordinary/foreign fields, schema update, browser/lookup columns, screen placement and action wiring; enter/reopen records. Record wrong-path starts, parent context, cancellation/return, unexplained disabled actions, help requests and timings. Evaluate both target audiences. | Prior examples exist in [VALIDATION](VALIDATION.md), `validation/main-workspace-ui.log`, `validation/customer-billto-schema-comparison.json`, and `validation/authoring-recovery/`. Those are scoped exercises, not completion of this new holistic pass. |
| M02 — Partial | **Replace BDK Java generation.** Establish a representative matrix of beans, headers/tabs/fields/objects, browserAll/lookupAll metadata and action/hook contracts. Compare generated output with the actual ERP consumer, compile and exercise agreed cases, preserving custom behavior and target-only settings. Report unsupported cases explicitly. Near drop-in acceptance requires consumer compatibility, not just a standalone Swing render. | `outputs/java-feasibility/`, `outputs/java-schema-authoring-proof/` are probes. Historical generator/input inventories remain evidence. Production BrBean/BrFrame integration, broad lifecycle/INSERT/DELETE and business routine compatibility remain incomplete. |
| M03 — Planned | **Physical field rename with data migration.** Preserve logical field identity, carry all existing values to the new SQL column/name, reconcile dependent metadata and applicable indexes/references, review impact, reject collisions/stale plans and verify save/reopen after migration. Define interruption recovery before enabling it. A description change is not this capability. | Newly confirmed milestone requirement. `erp/schema_maintenance.py` does not implement a general physical rename. Never infer rename success from a new empty column or a metadata-only SQL-name edit. |
| M04 — Partial | **Straightforward type conversions.** Retain bounded lossless widening; add integer-to-decimal with explicit digit/scale/range/default/nullability/sign handling and verified data preservation. Key/index/reference changes require an explicit supported plan; shrinking or lossy conversions remain outside this milestone. | `erp/schema_maintenance.py:widening/plan`, `test_schema_maintenance.py`. Current non-key type-only paths include same-family length growth, decimal growth retaining integral capacity, VARCHAR→sufficient TEXT and text-family expansion. Indexed/referenced columns and other changed semantics are guarded. Integer→decimal remains planned. |
| M05 — Partial | **Multiple authoring paths.** Improve GUI completeness and shared metadata fidelity while retaining MAIN and legacy paths. Test the same supported property edited in different paths without losing unexposed settings, inherited values, Java metadata, selection or return context. Tailored views for user groups are legitimate. | MAIN, GUI and WEBMET Details already coexist. Separate field-part positioning and current save/switch fixes have evidence. Older suggestions to force every path into MAIN are superseded; remaining typography, descriptions/hide controls, provenance and specialist objects need targeted exposure/runtime assessment. |
| M06 — Partial | **Self-referential authoring boundary.** Identify active editable definitions still outside standard authoring, especially menu guidance, temporary-object definitions/bindings, screen targets, layout overrides and caller mappings. Deliver separately selected slices with one authority, converter hooks where needed, normal permissions/conflicts and round-trips through existing editors. | [Integration scope](METADATA_INTEGRATION_SCOPE.md) specifies alternatives and acceptance detail. Ordinary screen/list/action metadata is already native and editable. Scope analysis is complete; wholesale infrastructure migration is not selected. |
| M07 — Recheck | **Old UI/schema observations.** Reproduce SQL projection wording/pending-plan display, catalog refresh after Save, return-from-GUI freshness, unexpected scroll and remaining unreachable tabs/actions. Fix only demonstrated current cases. | Earlier guide findings are preserved in [history](history/DEVELOPMENT_HISTORY_2026-11-05.md#issues-found-while-validating-this-checkpoint). MAIN density/shared regions and save-return fixes supersede parts of those observations; no blanket claim that all remain broken or all are fixed. |
| M08 — Partial | **Operational response and diagnostics.** Profile end-to-end warm/cold navigation, login, Save and schema operations with source/data context. Preserve permission/filter equivalence, bounded caches and visible progress; target remaining expensive reads/production-scope queries using measurements. | Grouped metadata dependency caches and startup warming implemented. `validation/optimization-comparison.json` is a dated component benchmark, not a current login/Save timing or service-level guarantee. |

Physical creation of new tables is already supported and belongs in M01 acceptance. Adding it to milestone scope does not mean reimplementing it. Safe widening already exists; only its unimplemented conversion cases belong in M04.

## Usability findings

The IDs below retain traceability to the [original task-effort assessment](USABILITY_TARGETS_2026-11-05.md). This table owns current status and acceptance. Completed layout work is distinct from proof that a target user can complete the task independently.

| ID | Current status and remaining acceptance |
| --- | --- |
| U01 | **Future:** shared whole-reference selection could populate module/table together. Preserve destination bindings, protected identities, dependent selections and ordinary scoped child lookups. No new composite control is selected by this cleanup. |
| U02 | **Verified implementation:** nested Add parent preserves child draft; saved parent remains after child cancellation; refresh selects a valid complete chain. Evidence: `validation/authoring-recovery/`, `test_authoring_recovery.py`, foreign-field tests. |
| U03 | **Partial:** MAIN lookup definitions are clearer, but Add Field/Setup keys custom callers may still use legacy default definitions. M01 should confirm picker routing and identification by description/module/table/SQL name, then select a bounded improvement. |
| U04 | **Partial:** guided Add Field versus full field editing is explained. M01 must confirm users choose the right path; generic Add wording or behavior unification remains a future capability decision. |
| U05 | **Verified metadata change; user outcome to validate in M01:** table identity/header and advanced grouping are installed. Preserve editable defaults and storage controls. Evidence: `validation/main-refinement/`. |
| U06 | **Partial:** sequence/prerequisite guidance exists. Live computed “schema pending” or readiness is future work; saved metadata must never be presented as proof of applied SQL. |
| U07 | **Verified implementation:** five task areas and 22 catalogs preserved. Independent task completion remains part of M01. Evidence: `validation/main-refinement/`. |
| U08 | **Verified scoped implementation:** compact owner-aware lists and G27 related display columns. Validate identification/context in M01; expression/query limitations remain under J04 below. |
| U09 | **Partial:** Field properties grouped and explained; Add Field already varies dimensions by type. Extending conditional controls to the full standard editor is a future shared-capability candidate. |
| U10 | **Partial:** scoped nested return/context paths have evidence. Arbitrary unsaved-draft resumption is future work; current scroll/return observations are M07 rechecks. |
| U11 | **Future shared refinement:** distinguish New record, Editing, Saving, Saved and failure consistently. Current `web/app.js` can label a new form “No record selected.” Verify status and focus across navigation. |
| U12 | **Verified metadata change; user outcome to validate in M01:** specific help replaced generic MAIN descriptions. Verify instructions guide decisions without clutter. Evidence: `validation/main-refinement/`. |
| U13 | **Future wording refinement:** distinguish Studio authorization from Studio mode. Keep actual permissions; prevent an Off switch implying authorized tools cannot be available. |
| U14 | **Scoped fixes verified; broader cases to validate:** MAINEM embedded definitions remove duplicate effective Edit actions, narrower forms/shared regions improve reachability. Verify actual target widths in M01 and reproduce residual cases under M07. |
| U15 | **Verified implementation:** first and existing Build interface paths review target IDs/options; Cancel has no generation; stale previews reject; existing field additions can be skipped. Evidence: `validation/authoring-recovery/`. |
| U16 | **Verified isolated fix:** numeric toolbar identity treats legacy `1 ` and Java `01` as the same native ID; allocation preserves existing tools. Isolated SQL + browser evidence in `validation/authoring-recovery/`; user AA1001 was not modified to verify the fix. |

## Java and operational compatibility

These are retained gaps, not a blanket authorization to modify the Java ERP during documentation cleanup. M02 determines which emitter/consumer work is necessary to replace BDK. Migrating all ERP business behavior to the web is longer-term.

| ID and status | Acceptance and boundary | Evidence or detailed scope |
| --- | --- | --- |
| J01 — Planned Java follow-up | Java ordinary toolbar loading, shortcuts and default actions must select `toolTab = TOOLBAR`; STUDIO tools stay web Studio-only. Preserve existing tool behavior. | Web AZ1312 A090 is implemented. Historical toolbar gap and tests in [journal](history/DEVELOPMENT_HISTORY_2026-11-05.md#java-browser-toolbar-tab-gap). |
| J02 — Future Java adaptation | Add Java call-handler support and convert selected defaults/calls with deduplicated AZ1036 records, typed contexts and consumer tests. App-side calls/defaults/focus/buttons/tools/lifecycle support already exists; arbitrary legacy Java expressions are not executable web code. | G24; `validation/shared-call-inventory.json`, [call history](history/DEVELOPMENT_HISTORY_2026-11-05.md#app-side-call-notation-and-pending-object-changes). No broad Java conversion selected. |
| J03 — Planned compatibility rule | Java generation/consumers must ignore the app-only MD field namespace where appropriate; verify existing Java output and metadata export. | G25. Setup keys adds MD01 Notes; Build interface excludes it from generated screen controls. Java exclusion itself remains pending. |
| J04 — Partial | Supported query/filter semantics must retain scope; unsupported expressions must fail explicitly instead of showing unrestricted records. Audit related-index expressions, dynamic/SQL Server clauses and conditional Workflo launches as separately selected cases. | [Dated Workflo menu review](WORKFLO_MENU_REVIEW.md), G19, G27. Display LEFT JOIN support does not establish arbitrary query-expression parity. SYSTEM/0035 versus /0070 choice and conditional Customer Service launches remain unresolved; the single-use Menu override edge case is deferred. |
| J05 — Recheck inventory | Review provisional semantic field names, CT fields with explicit non-TEXT storage and active references to absent/archived definitions before changing data. Do not bulk-recreate archived tables or normalize all historical schema automatically. | `validation/ct-sql-type-review.json`, dated source/menu audits. Historical counts require a fresh inventory before being used as current totals. |

## Implemented baseline and acceptance evidence

These entries prevent solved foundation work from reappearing as missing. Their evidence describes the tested scope, not total Java/runtime parity.

| Area | Established behavior and evidence |
| --- | --- |
| Native metadata and writes | Native SQL base tables, registered schema attributes, guarded writes, explicit schema actions, scoped delete/reference clearing and clone/create. [Validation catalog](VALIDATION.md), `test_schema_maintenance.py`, dictionary-delete/browser-tool tests. Fresh conversion of arbitrary external ERP data is not an unattended supported path. |
| Schema creation and field defaults | UI table creation, Setup keys, type-aware Add Field, inherited foreign types/complete parent chains, SQL-type preview, schema update and record entry. [Schema comparison](TABLE_FIELD_SCHEMA_COMPARISON.md), [Customer/Bill-to exercise](CUSTOMER_BILLTO_SCHEMA_VALIDATION.md). |
| Screen metadata and positioning | Container/tab/content model, embedded child lists, independent field parts, pinning, integer web XY/Java grid, GUI/Details save-return, touch drag, help. Evidence catalog links focused positioning/editor/touch checks. Broader Java typography/widgets are M05/M02, not automatically complete. |
| MAIN and shared regions | Five task menus, 22 edited forms/catalogs, preserved bindings/legacy screens, contextual lists/help and shared light/dark regions. `validation/main-refinement/`; original request retained separately. |
| G27 related columns | Read-only related columns with complete keys, distinct aliases, missing-target preservation, sorting/paging and access checks in browsers/lookups/previews. `validation/related-columns/`. General XML expressions, cross-table cell writes and reverse one-to-many expansion are outside this implemented scope. |
| G28 mobile | Pinned label-above/description-below geometry and improved initial mobile generation; integer coordinate synchronization; existing alternates protected and reused. `validation/mobile-pinning/`, `validation/mobile-generator/`. No regeneration/merge feature is needed to preserve current saved variants. |
| Call and save lifecycle | Supported backend calls return object changes through shared contexts. Missing hooks produce visible save notes; existing implementation failures, permissions, SQL constraints and stale writes remain enforced. `erp/lifecycle.py`, `erp/backend_calls.py`, related validation evidence. |
| Browser interaction | Scoped lookup Select versus embedded Edit, Add from lookups, parent-key seeding, Java child-ID allocation, selected-browser Launch, frame class registration and reviewed record operations. See [validation catalog](VALIDATION.md) for individual acceptance runs. |
| Cache and startup | Dependency-group definition reuse, conservative unknown-change fallback, permission-aware startup warmup and login splash. Dated benchmarks remain component results; M08 owns new profiling. |
| Authoring recovery | U02/U15/U16 implemented and checked: 19 distinct successful focused checks across runs plus live browser walkthrough; one initial mock-fixture error was corrected and rerun. `validation/authoring-recovery/results.json`. Source committed in `6d960d4`. |

## Historical gap index

G01–G23 were recorded before substantial later implementation. Their original missing/partial labels and priorities are historical observations and must not be used directly as today's backlog. Full acceptance details remain in `outputs/java-screen-generator-gap-analysis.json` and the exposure report; current ownership is mapped here.

| Historical IDs | Current acceptance home |
| --- | --- |
| G01–G06, G08, G10, G20 | M05 for authoring/runtime exposure and M02 for Java emission. Core layout, pinning and embedded lists already exist; assess remaining consumer semantics per case. |
| G07, G19 | M01 lookup/relationship tasks and J04 query limitations; G27 is implemented for its scoped display use. |
| G09, G11–G16, G18, G21–G23 | Implemented call/write/lifecycle baseline above; M01 for workflow acceptance, M02 for generated Java contracts, J02 for deferred adapters. Do not restore missing-hook save blocking. |
| G17 | M05 specialist objects; attachments/images/drawing support needs a separately selected consumer/use case. |
| G24, G25 | J02, J03 respectively. |
| G26 | Existing selected-browser class identity is supported in web; deferred Menu override/runtime parity edge cases under J04. |
| G27, G28 | Implemented baseline above with dedicated evidence directories. |

## Runtime traceability

T01 — **Verified audit implementation; loaded-source attestation remains future work.** The repeatable audit compares repository/live files, records the listener/process and verifies the named backup checksum. It does not prove the Python bytes already loaded or compare current database contents. See [runtime identity](RUNTIME_IDENTITY.md) and `validation/project-consolidation/runtime-identity.json`. Startup fingerprint capture would close that evidence gap without adding a release-publication system.

## Deferred product direction

Combined reference selectors, computed readiness, broader draft resumption and full-editor conditional controls remain future candidates unless selected above. Release packaging and links from changes to tracked issues are a future requirement; production delivery currently uses grouped yearly updates. A draft/review/publish system, full Java retirement, arbitrary lossy conversions/key restructuring and wholesale infrastructure migration are outside this milestone.

## Keeping this list current

Update the owning entry when scope or acceptance changes. Attach the source revision, relevant metadata/backup identity and scoped evidence; do not replace historical observations with invented current results. Move finished implementation narratives to the history/evidence catalog while retaining a concise implemented entry here. Before a usability pass, capture [runtime identity](RUNTIME_IDENTITY.md), choose representative creation and maintenance tasks, and agree which future candidate—if any—is being implemented.
