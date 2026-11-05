# Application source

This directory contains the metadata-driven web runtime, deterministic local generators, backend calls, setup utilities and tests. Current project guidance lives at repository level:

- [Project definition and standards](../../docs/PROJECT_CHARTER.md)
- [Current work list and acceptance criteria](../../docs/DEVELOPMENT.md)
- [Restore and run](../../docs/RESTORE.md)
- [User guide](../../docs/USER_GUIDE.md)
- [Validation evidence](../../docs/VALIDATION.md)

Persistent application and dictionary records use native SQL base tables in the active `bdk` database. Import archives are separate historical evidence. A stored Java routine reference does not establish a web implementation; absent save adapters produce a note while implemented validation, permissions, SQL constraints and conflict checks remain enforced.

The former README is preserved in [historical implementation notes](README_HISTORY.md). Its import/migration commands and intermediate storage descriptions are not the supported reconstruction route. Restore the documented checkpoint rather than replaying those experiments.

The other feature notes in this directory provide implementation background. Current feature status belongs in DEVELOPMENT.md; current user-facing behavior and instructions belong in USER_GUIDE.md. Changes to shared runtime behavior should update those references and retain scoped validation evidence.
