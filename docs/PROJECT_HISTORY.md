# Project history and corrected reconstruction route

> Historical reconstruction guidance. Current scope and status live in the [charter](PROJECT_CHARTER.md) and [work list](DEVELOPMENT.md); restore/deploy instructions live in [RESTORE](RESTORE.md).

## How this checkpoint developed

1. Inspected BDK generators, Java ERP beans/frames and legacy metadata, then prototyped metadata-driven menus, browsers and screens.
2. Imported dictionary and business data, reconciled key encodings, linked Java containers/tabs/content, and implemented native SQL writes and lifecycle guards.
3. Replaced view-backed and migration-specific storage paths with native SQL base tables. Registered newer tables and protected runtime tables in the same dictionary.
4. Unified SQL name/type/length/precision/key declarations in the relational SQL dictionary. Added schema drift detection and additive reconciliation; rejected unsafe implicit destructive changes.
5. Reviewed stale references with user decisions, corrected incomplete keys, and moved migration evidence plus retired notes/logs into a separate archive. Runtime/generators cannot fall back to that archive.
6. Unified menus and control CSS, direct screen launch targets, browser query traversal, column editing, mobile layout conversion and Studio navigation.
7. Added Parent/Child test workflows, child browsers on tabs, touch dragging and child-list authoring in the container editor.
8. Introduced session objects, dual dictionary/session bindings and the restricted common login renderer. Compiled and exercised Java Bill To bean/screen feasibility probes.
9. Audited Java generator inputs against editor exposure. The review remains a development plan; it does not mean all those controls or Java features are implemented.

## Shorter route to a similar state

For recovery, restore this checkpoint directly using RESTORE.md. Do not replay the original import and cleanup scripts on top of it.

For a fresh conversion from different original ERP data:

1. Preserve original inputs separately and identify source ownership, active versus retired tables, transient objects, key formats and Java compatibility requirements before importing.
2. Establish one relational dictionary for all persistent tables from the start. Give every physical column an explicit dictionary name/type/size/precision and declare technical compatibility columns separately. Do not maintain newer-table schemas in JSON or frozen migration journals.
3. Profile data and validate complete composite keys before enforcing relationships. Preserve unresolved evidence for review; never invent parents, silently discard exceptions, or mistake retired logs for operational requirements.
4. Compile native base tables and guarded SQL writes from that dictionary immediately. Keep import provenance separate from runtime behavior. Avoid an intermediate operational view/serialization store.
5. Model container, tab and content identities separately. Resolve direct native launch references rather than depending on Java class aliases; keep Java symbols as compatibility metadata.
6. Build runtime and designer on shared definitions and rendering helpers. Preserve unedited metadata, raw inheritance and target-specific properties. Verify create/edit/save/reload on disposable records before presenting Save as functional.
7. Register protected support schemas, metadata invalidation, permissions and the prelogin boundary early. Session secrets must stay out of SQL values, drafts and responses.
8. Exercise representative parent/child lookups, composite keys, desktop/touch/mobile interactions, stale saves and denied actions. Compare Java source plus compilable probes without treating them as a complete business-code port.
9. Archive migration-only objects after verified backups and dependency audits. Confirm the runtime account cannot read the archive and generators reference only active native tables.
10. Maintain a versioned native database snapshot, source/tests and an explicit pending-work list together. Verify a restore before calling a checkpoint recoverable.

The historical scripts remain available as evidence and specialized conversion tools. They are not a supported one-command fresh import pipeline. Several explicitly refuse to overwrite authoritative native tables. Fresh conversion needs a reviewed input-specific plan; the corrected sequence above is architectural guidance, not a claim that unattended replay has been implemented.


## Native schema authoring follow-up

The read-only table/field comparison led to metadata-defined editor tabs, safe defaults, explicit SQL flags and charset/collation controls. The selected-table schema action now registers a new native table from saved metadata, and a local builder creates its browser/editor. The clean route is: save Table → save Fields and review inferred values → Update schema → Build interface → enter/reopen a record. There is no need for the earlier temporary Guide field screen or manual registration for a straightforward character-key table. Existing hash-backed imported adapters are preserved; converting their physical keys remains a separate migration.

Validation created AZ1794/studioStockDemo wholly through browser controls, compared its schema with the original DbFixFields method output in an isolated Java harness, compiled a Java UI/bean probe and recorded the workflow with local narration. Cold metadata rebuilds exposed a toolbar lock after route refresh and a stale returned table patch after DDL; both were fixed before the successful replay. Numeric SQL defaults compare as exact decimals, and Create tool metadata now matches the normal Java-compatible flags.
