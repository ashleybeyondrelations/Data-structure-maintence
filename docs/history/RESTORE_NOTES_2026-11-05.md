# Historical restore and upgrade notes

> Archived 5 November 2026. This combines instructions from different checkpoints. It is not an upgrade or restore sequence for the latest snapshot. Use [current restore guidance](../RESTORE.md), the [charter](../PROJECT_CHARTER.md) and [work list](../DEVELOPMENT.md). Never replay historical installers over authored layouts merely because they appear here.

Use Python 3.12 or compatible newer Python, Docker, MySQL 8.4, and a modern browser. Start in this repository's root. Keep the repository private: its database snapshot contains application records and authentication data.

## Recover this checkpoint

1. Create a virtual environment and install the pinned application dependencies:

   ```sh
   mkdir -p work
   python3 -m venv work/venv
   work/venv/bin/python -m pip install -r outputs/prototype/requirements.txt
   work/venv/bin/python outputs/prototype/start_mysql.py
   ```

   This creates a dedicated `bdk-mysql-prototype` container, named data volume and private `work/mysql-config.json` with fresh database connection credentials. It binds MySQL only to localhost port 3307. An existing container with this name is reused: do not restore over valuable data. Use a separate Docker environment for a clean recovery.

2. Verify `backups/SHA256SUMS` against the compressed SQL file from inside `backups/`. Restore **only into an empty checkpoint database** using the helper below. The dump includes `CREATE DATABASE bdk`/`USE bdk`, tables, data, triggers, routines and events. It does not create MySQL accounts or grant archive access.

   ```sh
   work/venv/bin/python tools/restore_active_database.py backups/bdk-TIMESTAMP.sql.gz
   ```

   Replace the filename with the actual file named in `backups/manifest.json`. The helper refuses a nonempty database and streams SQL through `docker exec` using the newly generated root credential, without exposing it in arguments or output. It does not import the migration archive.

3. Start the app:

   ```sh
   work/venv/bin/python outputs/prototype/start.py
   ```

   Open http://127.0.0.1:8766 and use an existing application login from the backed-up database. No passwords or private SSH keys are supplied in documentation. The app account is created by MySQL initialization, while application accounts are restored from `bdk`.

4. Run the checks in VALIDATION.md. Confirm native base-table counts, schema/data audits and representative workflows. `backups/restore-validation.json` records the independent restore check performed for this checkpoint.

`ERP_DB_CONFIG` can select a private connection configuration path. `erp.db.connect` uses database `bdk`, app user `erp` and localhost; custom database names/users are not currently configurable. The original app and these utilities assume the project layout retained here (`outputs/prototype`, `work`).

## Generate a later checkpoint

Stop authoring/test writers and avoid DDL during the snapshot. Run:

```sh
work/venv/bin/python tools/backup_active_database.py backups
```

The backup is a single-transaction dump of `bdk` only, not `--all-databases`. Verify decompression, checksum and a clean independent restore. Review files before committing: omit connection configs, session cookies, temporary test credentials, private keys, virtualenvs, downloaded toolchains and migration archive dumps. Never add a backup containing real application data to a public repository.

## Fresh conversion

Use PROJECT_HISTORY.md for the corrected high-level sequence. The legacy import scripts depend on original external files that are intentionally absent. Restoring this active database is the supported route to this exact development state; replaying all old migration/cleanup scripts is not.

On the original workstation the live app remains in `/home/devuser/Documents/Codex/2026-10-30/erp-web-migration`; this checkout is `/home/devuser/Data-structure-maintence`. They share no committed connection config. To run this checkout against the existing container, privately copy the existing `work/mysql-config.json` into this checkout's ignored `work/` directory before launch (or supply its path through `ERP_DB_CONFIG` to the server). Do not generate unrelated credentials for an already initialized container or restore the checkpoint over the live database.

### Upgrade notes for older snapshots

The latest snapshot in `backups/manifest.json` includes the metadata editor, positioning, help, tools, backend calls, schema-authoring screens and all three demonstration tables. The following installer notes apply when upgrading an older snapshot; they are not needed after restoring the latest one.

Earlier snapshots predate the metadata-defined text editor. With the restored application's database configuration active, run `python outputs/prototype/install_screen_metadata_editor.py`. This adds ordinary AZ1039/AZ1033/AZ1439/AZ1333/AZ1633 and lookup definitions without replacing existing user edits. Run `python outputs/prototype/install_app_surfaces.py` first to register the editor switch buttons, then the metadata-editor installer. **Editor** opens the GUI editor; **Details editor** opens `AZ1033WEBMET`, initially on its Fields tab. The Java menu reference files needed by the menu-regeneration regression are included under `work/java-menus`.

### Apply absolute/integer positioning

For an older snapshot without absolute positioning, run with the private app database configuration:

```sh
work/venv/bin/python outputs/prototype/install_absolute_positions.py
work/venv/bin/python outputs/prototype/backfill_absolute_positions.py
work/venv/bin/python outputs/prototype/integerize_position_grid.py
work/venv/bin/python outputs/prototype/install_app_surfaces.py
work/venv/bin/python outputs/prototype/install_screen_metadata_editor.py
work/venv/bin/python outputs/prototype/backfill_absolute_positions.py
```

The final backfill initializes any new metadata-editor controls. Absolute pixels are whole numbers; Details grid edits intentionally move them onto the Java grid. Existing initialized web coordinates are preserved on rerun. These scripts apply the subsequent metadata/schema changes to older dumps.

### LAN access

The app listens on all IPv4 interfaces at port 8766 by default, so other machines can use `http://<server-LAN-IP>:8766`. Set `ERP_BIND_HOST=127.0.0.1` before starting the server to restrict it to this machine. Browser writes must have an Origin matching the Host used to access the app; authentication and CSRF checks remain in place.

After the base menu/designer registrations, run `python outputs/prototype/install_menu_callers.py` to register AZ1790 A019 and the class-backed editor shortcuts. Run `python outputs/prototype/install_field_help.py` to register AZ1333 A090, reconcile its native TEXT column and expose it in the metadata-defined Details forms. Restart the application after installing. These installers preserve existing user-authored records.

For the Studio browser record tools, run `python outputs/prototype/install_browser_tools.py` after the base dictionary/class registrations. It registers the two bounded AZ1036 callers. Rerun `install_screen_metadata_editor.py` with the current source to install the consumed-property allowlist, compact rows and consolidated tabs. It marks unused controls/tabs inactive and preserves their records. Restart after code upgrades.

Run `python outputs/prototype/install_toolbar_tabs.py` after the browser-tool class installer. It registers AZ1312 A090 / `toolTab`, reconciles its native SQL column/default, backfills ordinary tools to TOOLBAR, registers the two shared STUDIO tool records, and exposes the field on the standard toolbar-tool edit forms.


After older class cleanup, Studio-action and toolbar-tab installers, run `outputs/prototype/install_create_tools.py --apply` with the configured Python environment/database. It restores Java-compatible frame classes and fills missing Create tools; reruns add no duplicates. Apply it last so older cleanup does not remove restored frame references. Current native-table registration also installs these tools automatically.

Run `install_backend_calls.py` after restoring older metadata. It registers the AZ1036 backend path/method dictionary fields, applies their native SQL columns, registers VALIDATE_FIELD_META, exposes the class properties and wires description after-call metadata. It is repeatable and refuses occupied dictionary identities or an existing different after class. Deploy `backend_methods/` with the application source.

The app-side call-notation phase adds no persistent pending-change table: deploy `erp/call_context.py` with the dispatcher/parser/writer and web changes. Re-run `install_backend_calls.py` to update the app's VALIDATE_FIELD_META example to `call("VALIDATE_FIELD_META", azField)`. Existing Java calls/generators are not migrated. Unsaved contexts are session-bound memory and intentionally do not survive a server restart; saved data remains in native SQL.

Deploy `erp/definition_cache.py`, `erp/cache_warmup.py` and their matching renderer/compiler/server source together. There is no cache schema installer or cache data to restore. On launch the server accepts requests and builds enabled users' distinct access-profile menus in a background worker, then common reachable definitions. Check `work/server.log` for `Cache warm-up complete`. `ERP_CACHE_WARMUP=0` disables the worker for isolated tests/diagnostics; `ERP_WARMUP_DEFINITION_LIMIT=0` keeps menu warming and skips secondary definitions (default 24 per context). Permission checks and ordinary lazy compilation remain active in either mode.

The installer also runs `widen_call_parameters.py` to reconcile existing parameter/default columns with dictionary lengths of at least 1,000. Copy that installer helper with the app. Widening preserves existing values, never shrinks a column, and can be resumed after interruption. Screen lifecycle expressions use existing AZ1033 fields; no Java code or existing Java call expression is converted.

Deploy `backend_methods/data_maintenance.py` and `erp/schema_maintenance.py`, then run `install_data_maintenance.py` after `install_backend_calls.py`. This registers `DATA_MAINTENANCE:UPDATE_TABLE_SCHEMA` with backend path `backend_methods.data_maintenance.dataMaintenance`, method `updateTableSchema`, and replaces both AZ1001 Table Wizard launches with `call("DATA_MAINTENANCE:UPDATE_TABLE_SCHEMA", azTable)`. It removes their obsolete direct-frame targets, preserves their toolbar grouping, and can be rerun. No Java sources are converted.


## Schema-authoring upgrade after an older snapshot

With the app idle and a fresh backup, run `PYTHONPATH=outputs/prototype work/venv/bin/python outputs/prototype/install_schema_authoring.py` against the intended ERP_DB_CONFIG. It registers the five new dictionary-backed properties, reconciles their native columns, preserves existing policies, installs class calls and groups Table/Field forms. Restart the app so the updated Python modules and metadata are loaded. It is additive and rerunnable; existing metadata layouts are retained but superseded by the new groups. This source upgrade is not a substitute for restoring the database snapshot listed in backups/manifest.json. The latest snapshot includes the demonstration records documented under validation/; older snapshots can recreate them through the UI tools. The migration archive is not needed.


## Setup keys upgrade after the snapshot

Deploy the current source, then run `PYTHONPATH=outputs/prototype work/venv/bin/python outputs/prototype/install_table_keys.py` against the intended ERP_DB_CONFIG and restart. The installer updates the existing Table Trace button in place and registers its backend class. The current database snapshot predates that button change; no new core dictionary columns are required. MD01 Notes definitions are created on demand by Setup keys, then reconciled through Update schema. For an older generated browser whose Edit action is unavailable, rerun Build interface; it now fills missing ordinary Edit/default links while preserving existing controls and Create class handling. This repair was applied to AZ1794/AZ1795/AZ1796 in the live checkpoint.


## Add Field upgrade after the snapshot

After the schema-authoring and Setup keys installers, deploy the current source and run `PYTHONPATH=outputs/prototype work/venv/bin/python outputs/prototype/install_add_field.py` with the intended ERP_DB_CONFIG, then restart. It idempotently registers the backend class and replaces the Table Print Preview tools. No additional core dictionary columns are needed; the existing snapshot plus installers reproduces this change.

Run `install_field_type_preview.py` after schema-authoring installation to register the temporary SQL preview control in the Field header. Deploy its matching renderer/schema-default code and restart.

Run `install_table_editor_header.py` after an older schema-authoring layout to move the eight Table Definition controls into the shared header and put Columns first. The current `install_schema_authoring.py` invokes this step automatically. Prior Definition controls/tabs remain inactive for recovery; table records are unchanged. Deploy the matching `web/frame_commands.js` for fresh clean-record Table tool contexts.

The current `install_table_editor_header.py` also sets AZ1039 N003 (Is Close on Save) off on the five Table authoring variants, preserving the save-and-continue workflow after restoring an older snapshot.

Foreign Add Field needs only the current application source (`erp/foreign_fields.py`, Add Field/backend/browser-query modules and web dialog). It uses existing AZ1002 relationship fields and SQL dictionary attributes; no core schema migration or new class registration is needed. Restart after deploying Python code and refresh the page for the new dialog.


Schema deletion recovery journals live beside the private database configuration in `work/schema-deletions` (or `ERP_SCHEMA_JOURNAL_DIR`). Back up this directory with a database checkpoint whenever schema deletions are pending. Field journals record exact pending SQL column identities for the next Update schema; they are removed after reconciliation verifies successfully. Table deletion temporarily renames owned SQL storage, commits reviewed metadata removal, then drops staged storage. On startup, the runtime restores staged storage if metadata deletion did not commit, or completes the already-approved SQL cleanup if it did. The same advisory lock serializes schema updates, table deletion and recovery. Keep journals until the operation finishes; do not manually discard them during recovery. These private files are excluded from Git. No migration archive is involved.

The active-database backup tool now takes the same schema lock while dumping and bundles any pending journals under `schema-deletions-<timestamp>` in the backup destination. `manifest.json` lists each journal and its checksum. Restore the matching journals into the private `work/schema-deletions` directory before starting the restored app; use a clean journal directory when the manifest lists none. Do not mix journals from another checkpoint. The database dump still includes only `bdk`, not the migration archive.
