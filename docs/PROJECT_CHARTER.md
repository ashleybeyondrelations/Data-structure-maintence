# Project charter

Agreed scope, consolidated 5 November 2026. This is the authority for product purpose, design principles and milestone boundaries. The [current work list](DEVELOPMENT.md) owns implementation status and feature acceptance criteria; the [user guide](USER_GUIDE.md) explains available workflows. Older reviews preserve evidence and decisions at the time, not competing current definitions.

## Purpose and users

Replace the BDK with a metadata-driven application design and maintenance workspace. Designers should be able to create and revise supported tables, fields, browsers, lookups, screens and actions through the interface without developer assistance. Shared metadata must also support generated output that approaches drop-in replacement for the Java ERP's generated screens and beans. The longer-term direction is to move needed Java behavior into this codebase and eventually retire Java.

The primary audiences are both experienced Workflo/BDK maintainers and data-savvy designers unfamiliar with BDK identifiers. Use descriptive terminology, useful defaults and contextual guidance while retaining identifiers, direct access and advanced properties for experienced users. Business record use must support testing the applications being authored; migrating every operational ERP routine is a separate undertaking.

## Current milestone

- Create new tables, define keys and ordinary/foreign fields, apply supported SQL changes, and build working record browsers and editors.
- Revise existing designs as well as create new ones. Evaluate both, with extra attention to frequent maintenance tasks.
- Support physical SQL column renaming with existing values carried to the new column/name and metadata references preserved. This is newly confirmed scope, not a claim of current implementation.
- Support straightforward, data-preserving type changes, including field-length increases and integer-to-decimal conversion. Existing safe widening covers only a subset; acceptance must account for keys, indexes, references, range and precision.
- Provide multiple authoring paths over the same authoritative data. MAIN is the structured path developed as a compromise between designers and intended particularly for those accustomed to Workflo's conventions. GUI is a valued, currently incomplete visual path. Paths may be tailored to user groups without forcing everyone through one layout. Preserve legacy screens where possible.
- Make Java generation approach drop-in compatibility with the actual ERP consumer. Current compilable probes demonstrate feasibility only. Consumer contracts and representative cases must be established before claiming this milestone complete.
- On phones, support full record use and simple design edits. Complex visual authoring is desktop-first.

## Architectural rules

Native SQL data and registered metadata are authoritative. Ordinary screen fields, bindings, panels, lists, actions and presentation should be authorable through the application. Shared renderers, writers, deterministic generators and backend methods supply reusable behavior. Partial self-referentiality does not require the application to author its own implementation source.

Choose existing metadata first, then a shared capability when necessary. Improvements to existing specialist dialogs/designers are appropriate. A new screen-specific overlay needs a concrete benefit and an explicit scope decision. Do not maintain independently editable copies of the same definition in JSON and SQL. Temporary instances, sessions, caches and protected runtime infrastructure have different responsibilities; integration exceptions are tracked explicitly in the work list.

All authoring paths must preserve settings they do not expose, raw/inherited values and target-specific metadata. Web and Java layouts may differ. Java supplies semantic and workflow guidance, not a mandate to copy its visual styling. Generation remains local and deterministic, with no external LLM calls.

Saving metadata, applying physical schema changes and building an interface are distinct operations. Preserve permissions, conflict detection, applicable SQL constraints and explicit review for destructive operations. Missing Java/backend save implementations produce a visible note under the established policy; errors in an available implementation and actual validation failures remain meaningful failures. Do not introduce blanket foreign-reference existence blocking across historical data.

## Interaction standards

- Make the current record, its owner, the task and the return path recognizable. Preserve context through nested editing and show what cancellation does to independently saved records.
- Keep equivalent actions recognizable across paths. Intentional metadata-driven differences, including close-on-save behavior, must remain understandable.
- Lead with ordinary decisions; group uncommon and Java-specific properties by function. Keep expert access available without requiring every user to understand every property.
- Explain disabled actions and prerequisites. Distinguish new, unsaved, saving, saved and failed states, and distinguish saved metadata from applied SQL.
- Preserve authored layouts and mobile alternates. Generated layouts are editable starting points; an existing design must not be silently replaced.
- Use shared visual regions, theme tokens, meaningful keyboard focus, accessible feedback, and usable touch controls. Validate representative desktop/phone widths and light/dark modes. These are acceptance goals, not a claim of accessibility certification.
- Measure task effort as well as visual quality: unnecessary decisions, repeated entry, detours, recovery, requests for help and end-to-end time. Compare warm and cold timings separately; set performance budgets from a stated baseline.

## Completion and evidence

Each work item has one status and one acceptance home in DEVELOPMENT.md. Detailed specifications and tests link from that item. State implemented, verified and deployed separately: source changes, a scoped passing test, and source/runtime identity establish different facts. Evidence must identify its date, version, data scope and limitations. Historical test totals do not describe the current build unless rerun on it.

A supported workflow is ready when a representative user can complete it through the UI, save/reopen its results, understand its next step, and recover from cancellation or a relevant failure without losing unrelated work. Verify permissions, stale edits and cross-path metadata preservation where affected. For schema changes, compare actual columns and data before/after. For Java output, compilation alone does not establish compatibility with the ERP's runtime contracts.

Use disposable fixtures for destructive checks, retain evidence, and remove test accounts/data. Keep the guide accurate through functional exercises; no regression test comparing guide prose is required. Capture exact source identity and the associated database checkpoint using the [runtime identity procedure](RUNTIME_IDENTITY.md); a backup is not proof of the current live database state.

## Release boundary and deferred work

Saved design changes remain immediately available in this development environment as definitions refresh. Production delivery currently occurs in grouped yearly updates. Packaging selected changes and linking them to tracked issues is a future requirement outside this milestone; a draft/review/publish system is not being introduced now.

Full Java business-code migration, Java retirement, arbitrary lossy schema conversions, general key restructuring and a universal fresh-import pipeline are outside this milestone. New capabilities proposed during usability review remain proposals until their scope is selected. The [metadata integration scope](METADATA_INTEGRATION_SCOPE.md) describes deferred authoring boundaries and alternatives, not an instruction to migrate all infrastructure.

## Documentation ownership

| Information | Authoritative home |
| --- | --- |
| Purpose, users, architectural and design rules, milestone boundaries | This charter |
| Current work, status, acceptance, evidence links | [DEVELOPMENT.md](DEVELOPMENT.md) |
| How to use available features | [USER_GUIDE.md](USER_GUIDE.md) |
| Restore, source deployment and runtime identity | [RESTORE.md](RESTORE.md), [RUNTIME_IDENTITY.md](RUNTIME_IDENTITY.md) |
| Test execution and historical results | [VALIDATION.md](VALIDATION.md) |
| Original requests, assessments and implementation chronology | [MAIN request](MAIN_WORKSPACE_REQUEST.md), dated reviews, [history](history/DEVELOPMENT_HISTORY_2026-11-05.md) |

When a finding is resolved, update its current work-list entry and attach evidence. Do not append a contradictory “now complete” paragraph while leaving a current-looking pending entry elsewhere. Historical reports retain their original facts with a clear historical label and a link to current status.
