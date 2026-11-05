# Desktop and mobile frames

**Feature history and reference.** This feature reference combines the original alternate-frame design with the 5 November generator checkpoint. Current status and acceptance criteria belong in the project work list; validation counts remain scoped to their recorded runs. See the [user guide](../../docs/USER_GUIDE.md), [current work list](../../docs/DEVELOPMENT.md), and [project charter](../../docs/PROJECT_CHARTER.md). Historical installers are not required restore steps.

AZ1039 containers support an alternate frame and a mobile flag. These registered AZ1002 fields are stored in the native `azJavaFrame` SQL table:

| Dictionary field | SQL name | Meaning |
| --- | --- | --- |
| AZ1039A038 | alternateFrameId | Alternate container suffix, referencing the same table's AZ1039 record through its existing composite key |
| AZ1039N038 | isMobile | Boolean: this is a mobile layout |

The original installer added ordinary management controls to AZ1039MASTER while preserving existing edits. Restored checkpoints already contain the definitions; do not rerun historical installers as an implicit upgrade. The active database uses native tables, not the earlier view-backed storage.

Open **Design and administration → Screen containers**, select a desktop container, then choose **Create mobile version…**. Supply a new frame ID and a 320–480 px canvas width. Save any pending desktop edits first. The utility immediately creates the mobile frame, links both versions and opens the new layout for review. Existing alternates are never overwritten.

The mobile flag and alternate can also be maintained through **Container properties**. The inspector accepts a full frame ID; the SQL record stores its suffix, consistent with the existing same-table composite foreign-key metadata. Pair validation requires an existing frame of the opposite mode for the same business table.

The generator copies container, tab, content, field, panel/embedded-browser and button records. Each content panel gets its own identity, even when it was shared on desktop. It preserves raw field bindings, defaults, hooks, security, visibility flags, tab IDs/features, browser queries and command routines. Fields retain source order and nested groups. Suitable short controls on the same source row may share a mobile row; lookups, related descriptions, long fields and text areas stay on full-width rows. Labels remain above inputs and descriptions below. Untitled wrappers use less spacing, empty panels consume no generated height, and duplicate nested captions are suppressed only when the parent caption is visible. Canvas padding is included in the width budget. Embedded tables receive separate vertical slots and keep scrolling columns. Positioned buttons are stacked below the content. The desktop layout remains unchanged apart from its new alternate link. This is an initial layout to review and refine, especially for unusually complex forms or long text.

At launch the renderer offers **Automatic**, **Desktop** and **Mobile**. Automatic uses mobile at viewport widths up to 760 px; explicit choices override it and persist in this browser. There is no automatic replacement of an already open form on resize. Mode switching keeps the record key and refuses to switch while the current form has unsaved changes. The old narrow-view button is removed and the old layout column-count setting is hidden; existing saved column overrides remain readable for compatibility.

`GET /api/frame?screen=...&mode=mobile` checks for a flagged alternate, or a unique flagged mobile frame pointing back to the requested desktop frame. A dangling reference, wrong flag/table, ambiguity, hidden target or insufficient security falls back to the original frame. It does not traverse chains. Navigation extends existing authorized desktop launches to their eligible mobile variant and its copied panels, retaining server checks. Evaluation, commands and writes use the selected frame's actual identity. The public login adapter uses the same mode selection while retaining its presentation-only allowlist.

The generator is studio-only, requires a current source snapshot, locks source rows and writes all metadata plus SQL backing rows in one transaction. Record identities and source revisions/counts are maintained by Registrar. No business data or business routines are executed during generation.

Validation:

- `test_frame_variants.py`: selection, fallback, security, cycles/ambiguity, pair validation, nested vertical layout and embedded-browser placement.
- `work/check_mobile_frames.py --ui`: disposable SQL fixtures; raw-property preservation, separate panel identities, unchanged desktop layout, no-op/mobile edits, physical SQL rows, stale/permission guards, HTTP launch/evaluation, automatic/explicit browser modes, phone rendering, unsaved-state protection and creation through the editor.
- Screenshots: `work/mobile-frame-phone.png`, `work/mobile-frame-editor.png`.


## Initial-generation refinement (2026-11-05)

Generation now writes integer absolute coordinates and nearest integer Java row/column values through the shared positioning helpers, with field offsets zero. This prevents copied active absolute coordinates from overriding the new mobile placement. Embedded objects also use their source absolute positions when assigning groups. Positioned action buttons are generated at 44 pixels high. Generated fields retain explicit independent label/input/description positions so the initial design is visible and editable in the normal GUI and Details editors; the separately implemented mobile pinning rule applies when a field is pinned.

The existing refusal to overwrite an alternate remains intact. Only new mobile generation uses these rules; existing mobile records and desktop layouts are not regenerated. Generation copies bindings/defaults/hooks and changes the desktop only to add its alternate link.

Validation recorded on 5 November 2026: `validation/mobile-generator/` contains focused regression results, a disposable native-SQL generate/save/reload/no-op/edit/refuse-regeneration check, comparisons of representative MAIN content, and a 390-pixel browser screenshot of the emitted metadata using the shared renderer. `tools/check_mobile_generation_roundtrip.py` repeats the SQL check and removes its reserved fixture records. Older `work/check_mobile_frames.py` references retired migration storage and is historical, not the current validation command.
