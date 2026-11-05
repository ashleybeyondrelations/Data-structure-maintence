# Source and running application identity

Use this check before a usability review or after copying an implementation to the live application. It records the source revision, compares deployed runtime files, identifies the listening process and verifies the named database backup. These are separate facts: matching files do not prove the Python code already loaded in memory, and an earlier backup does not identify current database contents.

The [project charter](PROJECT_CHARTER.md) defines product scope. The [development work list](DEVELOPMENT.md) is authoritative for feature status. This procedure provides deployment evidence for that list; it does not publish designs or package releases.

## Current locations

| Role | Location |
| --- | --- |
| Versioned source | `/home/devuser/Data-structure-maintence` |
| Live runtime copy | `/home/devuser/Documents/Codex/2026-10-30/erp-web-migration/outputs/prototype` |
| Local application | `http://127.0.0.1:8766` |
| Named database backup | `backups/manifest.json` and its referenced SQL archive |

## Run the read only audit

From the repository root:

```sh
python3 tools/runtime_identity.py --output validation/project-consolidation/runtime-identity.json
```

For another checkout or deployment, provide `--repo`, `--live` and optionally `--port`. Without `--output`, the report goes to standard output. The tool uses the Python standard library and Git; listener inspection additionally uses Linux `/proc` and `ss`. It does not require database credentials, sign in, change source files or contact the database. Its only optional write is the requested report.

Exit status is **0** when the scoped runtime files match, **1** for file drift or missing/unreadable source, and **2** when the audit cannot complete. A zero exit status alone does not establish that the service is healthy, its loaded revision is verified, or the backup checksum matches; inspect those report fields separately.

The comparison includes `server.py`, `start.py`, `start_mysql.py`, `requirements.txt`, Python files under `erp/` and `backend_methods/`, the three known definition JSON files, and web scripts/styles/assets. It reports extra live source as well as missing or changed files. Tests, documentation, installer/migration/audit tools, generated output, caches, dependency installations, journals and private configuration are excluded. Symbolic links in the runtime scope are reported instead of silently followed. Extend the inventory when a new runtime file format or source root is introduced.

## Read the result

- `source.commit` identifies Git HEAD. `runtimeSourceDirty` and `changedRuntimePaths` distinguish uncommitted runtime edits; documentation-only edits do not mark the runtime dirty.
- `onDiskRuntime` contains SHA256 tree identities, file counts and differences. A clean source tree with matching live files attributes the scoped files on disk to that commit.
- `process` records the listening PID, start time, executable and whether its server script matches the live location. It reports Python/definition files and static assets modified after process start. It never records environment variables, arbitrary command arguments, credentials or session values.
- `loadedSourceRevision` is deliberately null. This server has no source fingerprint captured at startup. Even an empty “modified after start” list is supporting evidence, not proof of the loaded Python bytes. A listening socket also does not establish successful login/menu loading.
- `backup` records the manifest's historical snapshot and verifies its archive checksum when present. It does not compare the current database or claim that newer metadata edits are in that snapshot. Use the existing backup/restore workflow for a new recoverable data checkpoint.

The [5 November consolidation audit](../validation/project-consolidation/runtime-identity.json) found all 122 scoped live files matching commit `6d960d4`. The matching server process was listening on port 8766. No Python or definition file had a later modification time than process start; two static files did. The named 5 November SQL snapshot passed its checksum check. Rerun the audit for later evaluations rather than treating this report as permanent status.

## Deployment and review procedure

1. Identify the source revision and any intentional uncommitted runtime changes. Copy the reviewed source changes to the live location using the established deployment procedure; do not copy credentials, runtime state or database archives as application assets.
2. Run the audit and resolve unexpected differences, missing files and extra executable source. Do not label an installation “the latest commit” solely because a few selected files were copied.
3. When Python code or startup-loaded definitions change, use the existing graceful `start.py --restart` procedure from [Restore and run](RESTORE.md). Static assets require a browser refresh; this does not reload Python modules.
4. Run the audit again and exercise the relevant live flow. Keep source parity, observed process identity and the actual live check together as deployment evidence. The process revision remains unverified unless a future startup fingerprint mechanism is added.
5. Record the metadata/database evidence separately. A source-only fix can reuse a historical backup reference, but that does not establish a new full application-data checkpoint.

The next possible traceability improvement is capturing a source digest and deployment identifier at process startup. That would close the loaded-revision evidence gap; it is separate from design drafts, publication or issue-linked release packaging. This consolidation introduced no startup instrumentation and performed no restart.

## Verify the audit tool

```sh
python3 -m unittest discover -s tools -p test_runtime_identity.py -v
```

The focused tests use disposable directories to check matching trees, ignored private/runtime files, changed/missing/extra source, deleted tracked files, symbolic links and empty inventories. They do not exercise or mutate the application database.
