# Workflo menu launch review

> Dated audit evidence from the menu review. Counts and adapter limitations below describe that run, not a fresh inventory. [DEVELOPMENT J04/J05](DEVELOPMENT.md#java-and-operational-compatibility) owns current disposition; the [charter](PROJECT_CHARTER.md) owns product scope.

The audit covered all 1,373 active Java-source entries across 15 menu classes, including generated panel navigation. Source files and SHA-256 values are recorded in `validation/workflo-menu-audit-applied.json`. No Java was executed.

823 menu entries were updated. Captions, access rules, user destination overrides and unrelated parameters were preserved. A pre-change application backup is available locally at `/home/devuser/backups/20261102-before-workflo-menu-audit`; it excludes the reference and archive databases.

| Classification | Entries |
|---|---:|
| mapped-browser-index | 823 |
| empty-java-handler | 35 |
| missing-browser-layout | 171 |
| not-browser | 42 |
| generated-menu-navigation | 297 |
| ambiguous-production-override | 2 |
| conditional-or-multiple-launches | 2 |
| mapped-production-item | 1 |

Of 824 mapped launches, 791 query definitions compile with the current adapters; 33 require adapters and remain unavailable rather than opening without their filter.

## How the references correspond to Java

`INTERPRET.menuBrowser(...)` checks SYSTEM MF4317 Menu override records. A unique override is stored as `parameters.productionReference` (group and item). Otherwise Java opens its browser layout with its selected/default index; we store that as `parameters.queryIndex`. A menu that browses MF4317, such as `MF4317ATABLE`, is a listing of production items and does not itself require an arbitrary MF4317 item override. Matching a destination browser alone is insufficient to pick one of its many production items.

The ordinary listing and explicit item references both use the shared metadata query adapter. Supported index rules, query clauses, ordering and selection scopes are retained. Explicit user production references and destination choices are preserved. Audited entries have local overrides so an older source-generation snapshot cannot silently replace their corrected launch metadata. Rerun `outputs/prototype/audit_workflo_menu_launches.py` for inspection; add `--apply` only to apply its literal mappings.

## Entries requiring a choice or feature adapter

- `JAVA:BillingMenu:btnWoToPrice1`: ambiguous-production-override. [{"group": "SYSTEM", "item": "0035"}, {"group": "SYSTEM", "item": "0070"}]
- `JAVA:Cloud1:btCustService`: conditional-or-multiple-launches. [{"kind": "browser", "browser": "MF4050CSEALT", "index": "", "conditions": ""}, {"kind": "browser", "browser": "MF4050CSERVE", "index": "", "conditions": ""}]
- `JAVA:WoMenu:btnWoToPrice1`: ambiguous-production-override. [{"group": "SYSTEM", "item": "0035"}, {"group": "SYSTEM", "item": "0070"}]
- `JAVA:Workflow3:btCustService`: conditional-or-multiple-launches. [{"kind": "browser", "browser": "MF4050CSEALT", "index": "", "conditions": ""}, {"kind": "browser", "browser": "MF4050CSERVE", "index": "", "conditions": ""}]

The two Item Prices links still need a choice between SYSTEM/0035 and SYSTEM/0070. The two Customer Service handlers select between CSEALT and CSERVE using the ORDER ENTRY ALTERNATE 1 feature. Their branching requires an explicit metadata/routine adapter rather than guessing one branch. The Tables handler retains the user-selected MF4317ATABLE destination despite its second Java browser call.

## Query adapters still required

| Browser | Index/item | Problem |
|---|---|---|
| `AP3040RECEIV` | `RECEIV` | This index rule needs a range or expression adapter. |
| `MF4050QUAREV` | `QUAREV` | This index rule uses an unsupported logical operation. |
| `AR2015APPROV` | `APPROV` | This index rule uses an unsupported logical operation. |
| `MF4040HLDREL` | `HLDREL` | This index rule uses an unsupported logical operation. |
| `M14005JAVA05` | `PAINTS` | This index rule needs a related-table adapter. |
| `M14005JAVA15` | `PAINTS` | This index rule needs a related-table adapter. |
| `M14005JAVA25` | `PAINTS` | This index rule needs a related-table adapter. |
| `M14005JAVA35` | `PAINTS` | This index rule needs a related-table adapter. |
| `M14005JAVA45` | `PAINTS` | This index rule needs a related-table adapter. |
| `M24022JAVA02` | `M24030` | This index rule uses an unsupported logical operation. |
| `M24022JAVA06` | `NDTNDT` | This index rule uses an unsupported logical operation. |
| `M24022JAVA05` | `PAINTS` | This index rule uses an unsupported logical operation. |
| `M24020JAVA02` | `M24030` | This index rule uses an unsupported logical operation. |
| `M24022JAVA12` | `NDTNDT` | This index rule uses an unsupported logical operation. |
| `M24020BANNER` | `M24030` | This index rule uses an unsupported logical operation. |
| `MF4050PROD01` | `PROD01` | This index rule uses an unsupported logical operation. |
| `MF4050COMPLT` | `COMPLT` | This index rule uses an unsupported logical operation. |
| `MF4050QUOTE1` | `QUOTE1` | This index rule needs an expression adapter. |
| `MF4050OLDWOS` | `{"group": "SYSTEM", "item": "0030"}` | Query function needs an adapter: DATEADD |
| `MF4050REWK00` | `REWKWO` | This index rule uses an unsupported logical operation. |
| `MF4050ASNORD` | `ASNORD` | This index rule uses an unsupported logical operation. |
| `MF4050EXPEDI` | `EXPEDI` | This index rule uses an unsupported logical operation. |
| `MF4050SHIP02` | `PICKUP` | This index rule needs a related-table adapter. |
| `MF4051NDTLOG` | `NDTLOG` | This index rule uses an unsupported logical operation. |
| `MF4950MASTER` | `MASTER` | No imported source is available for MF4950. |

The 171 missing-layout entries and 35 empty Java handlers remain listed individually in the JSON audit. Missing layout metadata is not invented or wholesale-imported. Generated panel links (297) are normal menu navigation and do not require Java action handlers.

## Menu editor

Select a browser card to see Launch settings immediately below its caption/destination. The production item field uses the standard scoped MF4317 lookup, including Edit and Select. The browser index/filter and toolbar references are editable and validated against the destination table. Query definition shows applied index rules and stored SQL clauses. Access settings are in their own expander; Stored generator metadata exposes the complete saved menu row and parameters, including source provenance. New browser buttons start with an existing default index when available.
