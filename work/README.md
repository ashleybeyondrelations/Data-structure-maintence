# Development helpers

These scripts preserve useful investigation, browser validation, Java feasibility and historical migration work. Not every old helper is compatible with the native-only checkpoint: scripts referencing `legacy_records`, `c5_migration_sources` or retired archive tables are historical and must not be run as a recovery sequence. Some require original BDK/Java inputs and toolchains not distributed here.

The durable application regression suite is `outputs/prototype/test_*.py`, with its associated `.cjs` files. Use docs/VALIDATION.md for current commands and evidence. Do not copy production credentials into this directory or commit private local configuration.

Current project scope is in [PROJECT_CHARTER](../docs/PROJECT_CHARTER.md), and the authoritative work/status list is [DEVELOPMENT](../docs/DEVELOPMENT.md). Reports produced by these helpers retain their own observation dates and do not override the work list automatically.
