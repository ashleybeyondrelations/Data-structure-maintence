# Zoom, alignment, and nested panel objects

**Feature history and reference.** This records the original zoom and panel implementation. Subsequent whole-pixel absolute positioning, Shift+wheel zoom and independent label/description dragging extend the original grid/together-movement descriptions. See the [user guide](../../docs/USER_GUIDE.md), [current work list](../../docs/DEVELOPMENT.md), and [project charter](../../docs/PROJECT_CHARTER.md). Historical installers are not required restore steps.

The screen container designer has **zoom out/in, a percentage selector, and Fit screen**. Ctrl/Cmd + plus/minus zooms, Ctrl/Cmd + 0 restores 100%, and Ctrl/Cmd + Alt + 0 fits the screen. Ctrl + mouse wheel zooms around the pointer. The canvas uses the remaining viewport height so its controls, library, and inspector remain usable on smaller displays. Zoom is view state only; positions, drag deltas, and grid snapping remain logical 8 × 19 coordinates.

**Align nearby** previews column/row alignment within the current panel group. Select a field to use it as the anchor, or select a panel to align its descendant controls within their own panel boundaries. Tolerance is measured in logical pixels at 100%, regardless of zoom. Labels and descriptions move with inputs; the entire operation can be undone.

**Panel object** adds horizontal or vertical AZ1633 objects. Choose an existing panel as the parent to create a nested panel, or drag the panel tool onto the canvas. The panel/field tree also selects controls that overlap on the canvas. The inspector edits bounds, kind, parent placement, top and bottom titles, title alignment, and border style. Drag a panel's grip to move it and its descendants together. The bottom-right handle resizes it; ancestors expand when needed to retain nesting. Shrinking is limited by the contained objects. Removing a panel keeps its fields and nested panels.

Blank-border legacy vertical panes remain transparent grouping wrappers; choosing a border makes their titles and outlines visible. Both editor and live renderer use the same containment rules and nested DOM containers. Field identities, values, lookup actions, and focus hooks survive reparenting. Textarea expansion propagates through enclosing panels. Cycles are excluded by strict geometric containment and by the editor's parent checks.

No SQL tables or columns are introduced. Panels use existing AZ1633 horizontal/vertical flags, geometry, title, border, and hidden fields. Field membership uses the existing AZ1333 A013/A014 pane references; new panel IDs are resolved in the save transaction. Panels themselves nest through their absolute saved bounds. SQL projections and raw metadata are synchronized by the existing Registrar, and stale-save checks remain in effect.

Checks: `test_panel_layout.py`, `work/check_panel_helpers.cjs`, `work/check_designer_tools.cjs`, and `work/check_zoom_panels_ui.cjs` with disposable metadata fixtures.
