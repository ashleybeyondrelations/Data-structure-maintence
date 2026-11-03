# Data structure maintenance tool

Repository: `ashleybeyondrelations/Data-structure-maintence` (repository spelling retained).

A local, metadata-driven ERP application and design workspace. Python and browser JavaScript compile native MySQL dictionary records into menus, browsers, editable screens, lookups, related child lists and desktop/mobile layouts. Generation is deterministic and does not call an LLM.

This checkpoint preserves the web application developed October 30–November 2, 2026. It is a development prototype with a live SQL writer, server-side permissions, session authentication, conflict detection and regression coverage. Existing Java business routines require explicit web adapters; a successful screen render does not mean every business workflow has been ported.

- [Restore and run](docs/RESTORE.md)
- [History and corrected route to this state](docs/PROJECT_HISTORY.md)
- [User guide](docs/USER_GUIDE.md)
- [Development plan and known bugs](docs/DEVELOPMENT.md)
- [Focused metadata integration scope: temporary objects, screens, layouts and callers](docs/METADATA_INTEGRATION_SCOPE.md)
- [Validation evidence](docs/VALIDATION.md)
- [Customer/Bill-to schema comparison](docs/CUSTOMER_BILLTO_SCHEMA_VALIDATION.md)
- [Create a native table: narrated UI walkthrough](docs/videos/create-native-table.mp4)
- [Backup scope](backups/README.md)

## Layout

`outputs/prototype/` contains the application, browser assets, setup/migration utilities and Python/browser tests. `work/` contains development/audit helpers, not the original private workspace or virtualenv. `tools/` contains checkpoint tools. `references/` contains selected BDK generator listings and Java reference code. `outputs/` contains supporting audits and feasibility results.

The authoritative runtime uses the active `bdk` database only. The migration archive and original import files are deliberately excluded. Older dated reports and the prototype README describe intermediate states and are historical evidence; use the documents above for the consolidated current contract.

## Architecture

AZ1001/AZ1002 and normalized `sql_dictionary_*` records define table names, fields, types, keys and SQL attributes. `dictionary_schema` compiles these into schema plans, runtime bindings and write guards. Persistent business and UI metadata live in native SQL base tables. Compatibility snapshots retained inside some native rows support legacy decoding; they are not an alternative migration database or authoritative schema.

AZ1039 containers contain AZ1439 tabs and AZ1033 content frames. AZ1333 binds dictionary fields to controls; AZ1633 defines panels and embedded lists; AZ1339 defines commands. Definitions are cached and invalidated by metadata revision changes. Browsers, record forms and writers share the SQL dictionary and server permissions.

Temporary typed objects are session-owned and can pass values between routines without normal business-table persistence. Dictionary-linked temporary controls preserve Java-compatible AZ1030 bindings while the web app uses session properties. Login uses the common screen renderer with a restricted preauthentication projection. The exploratory Java emitter produces compilable bean/Swing probes, not production replacements for the Java ERP runtime.

Table and Field editors expose schema inputs, inferred defaults, presentation settings and legacy properties in separate tabs. Studio users can create a table through the UI, run **Update schema**, then **Build interface** to generate its ordinary browser/editor metadata and start entering native SQL records. Unsafe changes to existing storage still require explicit migrations.
