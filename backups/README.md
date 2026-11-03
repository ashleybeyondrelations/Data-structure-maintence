# Active application database checkpoint

Only the active `bdk` database is included. No migration archive database, original import dump, MySQL system database, connection configuration or SSH key is included.

The active database itself contains application data, login records and password hashes. Treat this repository and its backups as private. Some native rows retain compatibility snapshots used by the current application; those rows belong to the active snapshot and are not the separately archived migration tables.

`manifest.json` lists dump scope, checksum and database objects. `SHA256SUMS` verifies the compressed file. `restore-validation.json` records an independent restore of the latest snapshot named in the manifest. The older compressed snapshot is retained as historical fallback; the manifest and SHA256SUMS identify the current one. See ../docs/RESTORE.md for recovery instructions.

Archive verification manifests under ../outputs contain historical counts, checksums, DDL and metadata evidence required by some regression tests. Their presence does not include or restore the archive database or its business-row dump.
