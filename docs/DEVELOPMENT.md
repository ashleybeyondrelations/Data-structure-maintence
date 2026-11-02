# Development plan and known issues

This is the consolidated pending-work list. Completed historical audit findings are not automatically outstanding. The current Java editor review is `outputs/java-frame-editor-gap-review.txt`, with 216 inventoried direct input slots across 23 listings and 22 review groups. Detailed evidence is in the adjacent JSON/CSV.

## Next implementation slices

1. Establish an editing path for every supported Java frame generator input: shared inspector, advanced metadata properties, or dedicated Java layout editor. Classify derived/retired inputs explicitly. Web and Java output may differ; both must preserve and edit compatible underlying native metadata. Define explicit target-specific overrides and precedence when values differ.
2. Make input, label and description independently selectable/positionable. Expose the existing shared pin flag explicitly; dragging currently silently unpins and moves all three parts. Description coordinates and separate hide flags are not fully exposed. Do not claim two independent pin flags when Java has one.
3. Expose per-part typography, sizes, colors, attribute inheritance and raw/effective provenance. Correct explicit size 13 versus inherited-default handling, font restrictions, backgrounds and font-aware sizing. Verify actual Java border/hide emission before claiming parity.
4. Add guided cross-table As field / As key authoring and ordered read dependencies. Existing explicit related-read runtime support is partial; the palette alone does not author read chains. Preserve hidden intermediate reads, complete composite keys, Java-compatible source module/table/key references and diagnostic handling for cycles/missing/ambiguous records. One bean per table currently limits independent paths to the same table. Advanced global sources may be preserved and resolved only from established server context; a general global loader is deferred.
5. Expose lookup overrides, lookup-on-empty/disable flags, formatting/precision/password/date settings, keyboard focus order, field features, tab typography/context/permissions, frame flags and button icon/tooltip/shortcut/permissions. Some require runtime/compiler changes as well as UI controls.
6. Provide inspectable/editable Java routine references and specialized screen objects without implying arbitrary Java code execution or automatic web business-code porting.
7. Review running-screen versus Edit layout versus Edit container capability/appearance differences with the user. Child-list authoring is implemented; broader visual and authoring consolidation remains open.

## Known bugs and limitations to retain

- SQL projection dialog still says “Create or refresh a relational view” and “Apply generated view”, although the current schema service handles native base tables. Correct wording and show proposed additive steps/blocked reasons clearly before Apply. The dialog currently displays the existing CREATE TABLE SQL rather than the pending ALTER statements.
- Several prototype documents retain obsolete view-era counts, login descriptions and solved warnings. The consolidated docs supersede them; annotate or rewrite individual feature docs as those areas are revisited.
- Generic destructive schema changes, renames, type changes, required-column backfills and key changes require explicit migrations. The UI is not a complete DbFixFields replacement. Purely UI-based creation of new table registrations/SQL attributes needs verification and may require additional authoring controls.
- Arbitrary Java hooks/custom commands are not ported. Unknown routines and unverified mappings can deliberately block Save/launch. Generic converted-record Delete is restricted. Toolbar custom arguments and cross-table launch-key adapters remain incomplete.
- Remaining interpreted dictionaries with provisional semantic names require human review. Review outstanding disabled menu destinations rather than automatically manufacturing workflows.
- Physical compatibility identities/snapshots and legacy Julian date encodings remain in some native tables. They do not imply an archive dependency, but are not identical to the Java physical key/type model.
- The Java emitter is a feasibility probe: JDBC read/dirty update and Swing structure, not production BrBean/BrFrame lifecycle integration, full INSERT/DELETE, hooks or UI business logic.
- Full fresh conversion/reimport from arbitrary original inputs is not an unattended supported workflow. Restore the checkpoint for reproducibility.

## Completion checks

Each slice must round-trip raw metadata and inheritance, preserve settings used only by the other emitter, enforce permissions/stale tokens, exercise relevant desktop/touch/Undo paths and validate runtime behavior. Maintain focused regressions for behavior; the user guide itself need not be added to regression tests.

## Issues found while validating this checkpoint

- Newly saved containers are not immediately added to the in-memory Studio screen catalog. Reload the page before searching for a new ID. Refresh the catalog after designer Save in a future fix.
- The New container/table selectors include historical dictionary entries whose physical tables have been archived. Filter or clearly mark unavailable table registrations; dictionary presence alone is insufficient.
- Old AZ1002MASTER/ADMINS/CREATE forms disable SQL Name and do not expose the complete SQL field definition. A focused dictionary-maintenance container can be authored with the existing designer; the guide validation tests that path separately. A clear first-class field/schema authoring workflow remains preferable.
- Two regression assumptions predated the current architecture: requiring >2,000 converted tables after archival, and requiring unused related-source metadata to be SQL NULL. They were corrected to verify current dictionary catalog coverage and Java/runtime activation behavior while preserving inactive source references. No application data was erased to satisfy the tests.
- Cold metadata/frame/catalog loads can take roughly 50 seconds in this environment after broad invalidation. Investigate eager full-dictionary compilation and improve visible loading/error feedback before usability review.
- Returning from Edit container restores the prior running-form definition. Use Refresh to load newly added controls; automatically refresh a clean form after designer Save/return in a future fix.
- The guide's field-maintenance example exposes a layout issue: related description text near the Module key can overlap the key input after loading a record. Review label/input/description placement and pinning as part of the planned three-part field editor work; the SQL property inputs remain usable.
