# Reports and generated evidence

This directory contains application source in [prototype](prototype/README.md), generated probes, audit results and historical reports. Product purpose and design rules live in [PROJECT_CHARTER](../docs/PROJECT_CHARTER.md); current work, status and acceptance live in [DEVELOPMENT](../docs/DEVELOPMENT.md).

## Interpret report status correctly

`java-screen-generator-gap-analysis.*`, `java-frame-editor-gap-review.*`, `native-table-metadata-gap-analysis.*` and related inventory files record observations against their source/data baseline. Their missing/partial/complete fields and priority labels are not a live issue tracker. Subsequent source changes can supersede individual observations; the current work list maps historical G and U identifiers to their current acceptance owner.

Retain these files as source-comparison evidence. Do not infer that a feature is absent from an old report, or that Java runtime parity is achieved because an isolated probe compiled. The Java feasibility directories contain limited validation, not production replacement artifacts.

Audit scripts under `work/` may regenerate baseline reports and may require original reference inputs. A regenerated inventory becomes current evidence only for the behavior it actually inspects; reconcile relevant work-list entries rather than copying its entire missing list into a new backlog. Historical migration scripts are not a restore sequence.
