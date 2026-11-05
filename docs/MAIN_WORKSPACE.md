# Design workspace: MAIN authoring views

Applications → **Design workspace** provides the MAIN record-form path for the table-to-interface lifecycle. Access uses group Z, like the existing design tools. All original screens, browsers, lookups and menu entries remain in place. The [project charter](PROJECT_CHARTER.md) defines the agreed scope; the [current work list](DEVELOPMENT.md) is authoritative for status and acceptance criteria. This page explains how the implemented workspace is organized.

The record forms, tabs, controls, related lists, lookup columns, browser columns, Save buttons and toolbar launches are ordinary metadata. The web app uses its existing renderer, writer, schema calls and local generators. No SQL columns, new application tables, Java source changes or external generation calls are required for these views.

## Intended authoring paths

MAIN is a grouped metadata-maintenance path for experienced Workflo users and data-savvy designers. The GUI and its Details editor are parallel authoring paths over the same definitions, not temporary routes that must all be replaced by MAIN. Different user groups may use different forms and navigation without changing everyone else's workflow. The GUI path remains incomplete for some advanced properties; coverage gaps belong in the current work list.

The immediate product goal is BDK replacement, including near drop-in Java ERP screen generation. Current Java emission is feasibility-level; metadata exposure alone does not meet that target. Needed business behavior will move into the web application over time. Phone use prioritizes full record work and simple design edits, with complex visual design desktop-first.

## Navigation

Choose one of five task areas: **Tables and fields**, **Browsers and lookups**, **Screens**, **Toolbars and calls**, or **Production views**. All 22 catalogs remain available.

Start with **Tables and fields → Tables**. Create a definition, enter its description and SQL name, and Save. Save keeps this form open. Use **Setup keys**, **Add Field**, **Update schema** and **Build interface** in that order as appropriate. Schema updates and interface generation remain explicit actions; saving dictionary data alone does not update physical SQL.

The Table form has related lists for fields, indexes, lookups, browsers, screen containers, content frames, toolbars and filters. These are scoped by the selected table's saved keys. Their Add/Edit actions open the corresponding MAIN editor. Closing a child editor returns to its originating list. Unsaved parent key changes cannot silently change the list's scope.

Direct browsers in the same workspace provide access across tables:

| Area | Maintenance views |
|---|---|
| Dictionary | Tables, Fields, Indexes, Index rules, Filters, Filter rules |
| Browsing | Browsers, Browser columns, Browser actions, Lookups, Lookup columns |
| Screens | Screen containers, Content frames, Tabs, Screen fields, Screen objects, Screen buttons |
| Commands | Toolbars, Toolbar tools, Classes and calls |
| Production views | Production browsers, Production browser items and their query settings |

Use **Edit** for the grouped MAIN form. Screen-container, Browser and Lookup browsers also have a second **GUI editor / Visual editor** button for the selected record. Existing visual tools are reused. Their established GUI/Details switcher remains available; the new MAIN content-frame, field and object forms provide the separate data-maintenance path.

Container tabs edit their content references; the Content frames browser edits the referenced content, including its fields and objects. A browser's Toolbar lookup opens the toolbar and its tools. This respects that toolbars can be shared rather than pretending browser-owned columns and toolbar tools have the same parent key.

## Layout and naming

Each maintenance table has MAIN browser, lookup, index, toolbar and record-editor definitions. MAINHD is the identity header; MAIN01, MAIN02, etc. are compact property groups. MAINL1, MAINL2, etc. hold related lists. MAINBA contains additional browserAll-specific properties where needed. Supporting child identities use the normal padded parent-key and numeric sequence representation.

Identity stays in the header. The first property tab contains definition and binding inputs. Other tabs separate appearance, behavior, relationships, calls and Java options. Labels and descriptions use the normal field-help toggle. Browser and lookup columns include keys, descriptions and useful maintenance properties such as SQL names, types, widths, bound fields, editor/class references, tool categories and query/index references.

Legacy BDK programs, packing/export utilities, migration counters and unrelated administration controls were not copied wholesale. Existing stored values remain intact. A MAIN save writes changed properties through the standard writer; omitted properties are retained.

## Java browserAll coverage

The direct audit of `rise/browserAll.java` covers browser settings, browser-column presentation and binding, toolbar actions, class targets and shared dictionary properties. Its traced metadata properties are included in the relevant MAIN editors. In particular, browser Site ID and May hide/reveal records are retained, alongside summary visibility, refresh/sort behavior, scan hooks, dimensions, tool visibility and permissions. Column settings include totals, date formats, precision, formatting, colors, joins and focus-loss behavior.

Editing Java-consumed metadata does not implement Java behavior in the web runtime. Java-only settings remain maintainable for Java output; web execution still uses its supported adapters and expression/query subset. The audit records source locations and is evidence of static consumers, not proof of every reflective or dynamic access.

## Audit findings and boundaries

- Existing standard forms, child-key scoping, Add/Edit, Save, backend calls and frame-class registration cover the new authoring path.
- A field-selection lookup previously used only the table's global editor. The shared lookup path now honors an explicit ordinary class-backed Edit tool on its declared lookup/browser. Legacy direct adapters and custom visual actions retain the previous fallback. Authorization and Save capability checks still apply. MAIN references therefore open MAIN editors without changing global editor defaults.
- Browser actions and filter rules need their own child lists and editors; both are included.
- Native schema updates, destructive changes, query expression support, missing Java adapters and Java caller conversion retain their existing safeguards and documented gaps. This work does not expand arbitrary Java execution or claim unrestricted SQL-query parity.
- Supporting catalogs outside this workspace, such as field types, fonts, colors, sites and security groups, retain their established lookup/editor definitions. They are dependencies rather than newly redesigned lifecycle forms.
- The existing visual editor implementations and their original Details switcher are preserved. No existing screen is replaced by MAIN.

## Installation history and evidence

Restore the current application database using [RESTORE.md](RESTORE.md) to reproduce the current MAIN layouts. The installers below describe the original installation and are not a replay recipe for all later refinements.

`tools/audit_main_workspace.py` scans non-generated Java metadata consumers. Its `--only browserAll.java` mode records the direct shared-browser evidence. `outputs/prototype/install_main_workspace.py` prints a metadata plan by default; `--apply` installs new identities transactionally and refuses occupied identities. The explicit `--extend` mode recognizes only identities listed in this checkpoint's installer manifests and preserves those records while adding missing identities. It does not apply later layout edits to existing MAIN definitions. `outputs/prototype/install_main_guidance.py` added the original landing-page guidance and section groupings; later navigation/layout refinements are preserved in the current database checkpoint. Do not rerun historical installers to overwrite a tuned workspace.

The initial installation hashes every preexisting record in its affected catalogs and verifies preservation after commit. The current application database was privately backed up before installation; the migration archive was excluded. Installed records are also exported in the repository as a metadata checkpoint. See validation/main-workspace* and validation/browserall* for coverage, preservation and UI-check results.

## Recognizing Java-only settings

Confirmed Java-only browser settings have **(Java)** in the field label and help beginning **Java only —**. Enable Field help in the sidebar and hover or focus a control to read its role. Shared settings are not marked just because browserAll also reads them. The initial reviewed set covers Java summary-tab, mouse-capture, CSV-import and specific Java tool-permission flags. These are ordinary label/help metadata; no renderer color convention or new widget is introduced. Settings not yet conclusively classified remain unmarked rather than guessing.

Schema calls made from form buttons also display their returned message using the existing status area, so Update schema reports success or a reviewed block instead of appearing to do nothing.

MAIN properties now use compact functional tabs, with required identity fields in the header. The Fields header shows the inferred SQL type using the existing temporary preview binding. Hidden or ignored layout records remain listed with their status so they can be restored.

## Related columns in browsers and lookups

Related display columns now use the existing column metadata. For browser columns, choose the target module/table/field, source key module/table/field, and distinct destination join IDs when reading the same table twice. Source join ID 0 means the root table instance; a later join can use an earlier destination ID as its source. For lookup columns, choose the target module/table/field, the owner-table Key field and an alias suffix for each relationship. Each description column explicitly identifies its source; display order does not change that relationship. Use separate column records for the two descriptions even when both reference the same target field.

The source key field's AZ1002 parent segments supply composite-key mappings. Complete target primary keys are required. Related values are read-only, and a missing related record leaves its cells blank. Browser Filter & sort includes the configured related columns, and the visual designer previews their actual data and longest-first ordering independently. Invalid or inaccessible relationships are omitted and counted; Java-only XML expression columns remain outside this implementation.


## Add Field recovery and interface review

Add Field can create a missing immediate parent in a nested instance of the same dialog, preserve the child draft, and refresh/select the saved parent on return. Ancestors can be added the same way. Parent records save independently; cancelling a later child does not delete them. This uses existing metadata and backend calls, with no additional dictionary fields or generic writer validation.

Build interface always opens a review showing exact screen/content/browser/toolbar IDs and whether they exist. Cancel performs no generation. Existing designs allow skipping or appending missing fields/columns. New designs retain their normal initial-field generation. Numeric tool identity is normalized for allocation, so legacy `1 ` and Java-formatted `01` occupy the same slot. Existing tools/class links are preserved; newly allocated keys retain Java padding. A changed preview must be reopened before execution.
