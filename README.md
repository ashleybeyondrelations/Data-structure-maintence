# Data structure maintenance tool

Repository: `ashleybeyondrelations/Data-structure-maintence` (repository spelling retained).

A local, metadata-driven application design workspace and runtime. The immediate goal is to replace the BDK: maintain tables and interfaces through the UI and produce Java screens/beans approaching drop-in compatibility with the ERP. MAIN, GUI and legacy authoring paths intentionally share the same data. The longer-term goal is to migrate needed Java behavior into this application.

Python and browser JavaScript interpret native MySQL metadata into menus, browsers, editable screens, lookups, related lists and desktop/mobile layouts. Generation is deterministic and local. Native writes, permissions, sessions, conflict detection and regression coverage are implemented. Java output currently demonstrates feasibility; the replacement target is not yet established by those probes. Existing business routines require explicit adapters.

## Start here

- [Project charter: goals, users, standards and scope](docs/PROJECT_CHARTER.md)
- [Authoritative current work list and acceptance criteria](docs/DEVELOPMENT.md)
- [User guide and supported authoring paths](docs/USER_GUIDE.md)
- [Source and running application identity](docs/RUNTIME_IDENTITY.md)

The charter owns product guidance; DEVELOPMENT owns current status. Dated reviews, reports and test totals retain their historical scope. Do not use an old “pending” or “complete” label as current status without following its work-list entry.

## Operation and evidence

- [Restore and run](docs/RESTORE.md)
- [History and corrected route to this state](docs/PROJECT_HISTORY.md)
- [Metadata integration scope](docs/METADATA_INTEGRATION_SCOPE.md)
- [Validation evidence](docs/VALIDATION.md)
- [Customer/Bill-to schema comparison](docs/CUSTOMER_BILLTO_SCHEMA_VALIDATION.md)
- [Create a native table: narrated UI walkthrough](docs/videos/create-native-table.mp4)
- [Backup scope](backups/README.md)

## Layout

`outputs/prototype/` contains the application, browser assets, setup/migration utilities and Python/browser tests. `work/` contains development/audit helpers, not the original private workspace or virtualenv. `tools/` contains checkpoint tools. `references/` contains selected BDK generator listings and Java reference code. `outputs/` contains supporting audits and feasibility results.

The authoritative runtime uses the active `bdk` database only. The migration archive and original import files are deliberately excluded. Older dated reports and `outputs/prototype/README_HISTORY.md` describe intermediate states and are historical evidence; use the charter and current work list for the consolidated contract.

## Architecture

AZ1001/AZ1002 and normalized `sql_dictionary_*` records define table names, fields, types, keys and SQL attributes. `dictionary_schema` compiles these into schema plans, runtime bindings and write guards. Persistent business and UI metadata live in native SQL base tables. Compatibility snapshots retained inside some native rows support legacy decoding; they are not an alternative migration database or authoritative schema.

AZ1039 containers contain AZ1439 tabs and AZ1033 content frames. AZ1333 binds dictionary fields to controls; AZ1633 defines panels and embedded lists; AZ1339 defines commands. Definitions are cached and invalidated by metadata revision changes. Browsers, record forms and writers share the SQL dictionary and server permissions.

Temporary typed objects are session-owned and can pass values between routines without normal business-table persistence. Dictionary-linked temporary controls preserve Java-compatible AZ1030 bindings while the web app uses session properties. Login uses the common screen renderer with a restricted preauthentication projection. The exploratory Java emitter produces compilable bean/Swing probes, not production replacements for the Java ERP runtime.

Table and Field editors expose schema inputs, inferred defaults, presentation settings and legacy properties in separate tabs. Studio users can create a table through the UI, run **Update schema**, then **Build interface** to generate its ordinary browser/editor metadata and start entering native SQL records. Unsafe changes to existing storage still require explicit migrations.
