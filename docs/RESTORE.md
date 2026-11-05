# Restore and run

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

3. Before starting the app, inspect `schemaJournals` in the same snapshot's manifest. The SQL restore helper does **not** restore these files. Verify the listed journal checksums and restore those exact files into the private `work/schema-deletions` directory (or the configured `ERP_SCHEMA_JOURNAL_DIR`). If none are listed, use an empty journal directory for this restored instance. Do not reuse live journals or journals from another checkpoint. See [deletion recovery](#database-snapshot-and-deletion-recovery).

4. Start the app:

   ```sh
   work/venv/bin/python outputs/prototype/start.py
   ```

   Open http://127.0.0.1:8766 and use an existing application login from the backed-up database. No passwords or private SSH keys are supplied in documentation. The app account is created by MySQL initialization, while application accounts are restored from `bdk`.

5. Capture source/runtime identity using [RUNTIME_IDENTITY.md](RUNTIME_IDENTITY.md), then run the relevant checks in [VALIDATION.md](VALIDATION.md). Confirm native base-table counts, schema/data audits and representative workflows. `backups/restore-validation.json` records the independent restore check performed for this checkpoint.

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

## Start, restart and verify the intended source

Use the Python environment and private configuration associated with the intended runtime directory. On the original workstation the current live source is `outputs/prototype` under the original workspace named above; the repository is the source authority. Capture parity with:

```sh
python3 tools/runtime_identity.py --output validation/project-consolidation/runtime-identity.json
```

See [runtime identity](RUNTIME_IDENTITY.md) for the comparison scope, process evidence and loaded-revision limitation. Copy reviewed changes as a coherent source update and verify differences. Python/definition updates require a graceful restart using the matching runtime's `start.py --restart`; browser refresh loads static changes. Do not start competing copies on port 8766. A Git commit, a source copy and a database backup are three different checkpoints.

The app binds all IPv4 interfaces on port 8766 by default. Other machines use `http://<server-LAN-IP>:8766`. Set `ERP_BIND_HOST=127.0.0.1` for local-only access. Authentication, same-origin write and CSRF checks still apply.

The shared dependency cache warms enabled account-profile menus and common reachable definitions after the listener starts. Check the private server log for warmup progress/completion. `ERP_CACHE_WARMUP=0` disables warming for diagnostics; `ERP_WARMUP_DEFINITION_LIMIT=0` warms menus only. Warming does not establish that every business workflow is implemented.

## Database snapshot and deletion recovery

`backups/manifest.json` identifies the snapshot to restore. It is historical data, not a live metadata revision. Later source-only changes may need no new schema, but that does not make the old snapshot an exact copy of today's database. Use [current work/evidence](DEVELOPMENT.md) when evaluating the restored version.

Schema deletion recovery journals live beside the private database configuration in `work/schema-deletions`, or in `ERP_SCHEMA_JOURNAL_DIR`. The backup tool takes the same schema-maintenance lock and bundles pending journals with per-file checksums in the backup destination. Restore only the journals named by that snapshot's manifest before starting the restored app; use an empty journal directory if none are listed. Do not mix checkpoints or discard pending journals.

Table deletion stages storage before metadata removal; startup recovery completes or restores the reviewed operation according to committed metadata. Field deletion journals preserve exact pending SQL column identities until Update schema verifies reconciliation. These private journals are operational recovery state, not migration archive data.

## Older snapshots and historical installers

The [archived restore notes](history/RESTORE_NOTES_2026-11-05.md) preserve earlier installer recipes and their original snapshot assumptions. They are not the current deployment procedure. The latest snapshot already includes substantial MAIN/editor/schema metadata. Several installers preserve or replace different generations of layouts; do not replay them blindly over user-authored data.

For a specific older snapshot, compare its manifest and metadata with the intended source, select only required migrations, back it up, review the plan, and test on an isolated copy. A list of historical installers is not proof of a supported unattended upgrade path. Restore the named snapshot for a known baseline; never restore it over valuable live data.
