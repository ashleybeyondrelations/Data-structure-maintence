# Shared visual rendering and table authoring

**Feature history and reference.** This records the initial shared geometry and visual-column implementation. Later work added integer absolute positions, independent field parts and real-data browser/lookup previews; the older grid-only and illustrative-preview descriptions below belong to the initial checkpoint. See the [user guide](../../docs/USER_GUIDE.md), [current work list](../../docs/DEVELOPMENT.md), and [project charter](../../docs/PROJECT_CHARTER.md). Historical installers are not required restore steps.

Screens and menu pages use the same geometry and appearance in the visual designer and in the live application. `layout_metrics.js` supplies screen control dimensions, frame extents, font handling and menu button markup. `layout_shared.css` supplies the common surfaces, tabs, panels, buttons and vertical menu groups after the legacy stylesheets. Runtime controls are reparented, preserving their values, handlers and authorization rules.

Screen coordinates stay in the existing AZ1333 grid/tweak fields. Newly authored controls and independently moved labels use the existing N061 independent-position flag. Container dimensions stay in AZ1039; panel bounds stay in AZ1633. Positioned buttons use their metadata captions, locations and dimensions; unsupported routines remain guarded. Designer-only drop zones and grips are excluded from preview.

## Browser and lookup designer

Use **Design and administration → Browser & lookup designer**, or **Columns** on a browser or lookup. The same editor supports both contexts:

- Drag headings to reorder; drag their right edge to resize.
- Drag hidden columns or existing dictionary fields from the palette into the table.
- Edit captions, width, alignment, wrapping, masks and precision in the inspector.
- Undo/redo, detailed settings and keyboard heading controls are available. Alt+arrows reorders; Shift+arrows resizes.
- The preview uses illustrative values with the same cell formatting and fixed column sizing as live browser, lookup and embedded tables. A character unit is 10 pixels.

Changes apply when **Save SQL definition** is selected. Entire-layout revision snapshots reject stale reorder operations. Sensitive and masked fields remain excluded.

## Persistence

No new SQL tables or columns are introduced. Legacy browser layouts use AZ1318; lookup layouts use AZ1303/AZ1003. Ordering uses the existing N001 data-column position, widths use the existing appearance slots, and captions use the existing 30-character caption fields. Adding a field creates only a column-control row referencing an existing AZ1002 dictionary field, never a business-data field.

When a lookup previously inherited browser columns, its first edit materializes dedicated AZ1303 rows, creating its AZ1003 header only if necessary. This leaves the browser layout unchanged. Native SQL tables store per-browser/per-context presentation in their existing registered AZ1002 descriptor JSON (`appearanceByView`), preserving physical SQL column positions and schema definitions.

Writes synchronize decoded records, raw records, registered SQL projections, row counts and source revisions through `Registrar` in a single transaction. No client storage is authoritative.

Validation includes backend round trips, dedicated lookup independence, native context independence, stale-save checks, and browser tests comparing designer/live field, label, panel, tab, button and menu-card dimensions.
