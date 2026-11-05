# Visual menu page editor

**Feature history and reference.** This records the visual menu designer implementation and its original launch registration. Later class-call routing and MAIN navigation changes supersede older launch/install details. Ordinary metadata remains authoritative. See the [user guide](../../docs/USER_GUIDE.md), [current work list](../../docs/DEVELOPMENT.md), and [project charter](../../docs/PROJECT_CHARTER.md). Historical installers are not required restore steps.

Open **Design and administration → Menu page designer**, or choose **Edit menu page** while viewing a menu with studio access. The raw **Menu data** editor remains available.

The left library selects pages for editing and supplies page/browser destinations to drag onto the canvas. Each canvas column is a vertical group. Drag buttons within a stack or between groups; the blue insertion marker shows their next position. Named groups can be added and reordered by their grip. Buttons have no free-position coordinates.

**New control** creates or retargets a launch button. Its destination can be an existing menu page, a new menu page, an existing browser, or a new browser copied from a definition for the same existing table. The browser copy reuses its columns, query, toolbar and access metadata. Browser IDs are limited to the existing six-character catalog key. A new page can be designed immediately through **Edit destination page** before saving.

Use the inspector to change captions and existing security/feature/permission settings. Double-click a button to change its destination. Preview, undo/redo and Ctrl/Cmd+S are available. **Save menus** commits changed pages and pending destinations together. **Open saved page** shows the live application menu. Standalone new pages need a menu link before they become reachable from the application root.

## SQL metadata

No tables or columns are added. Pages, groups, button membership, order, access rules and launch targets remain in the registered **app_menu_nodes / AZ1790** table. The existing page `parameters` JSON stores `layout: vertical-groups`, which the normal menu renderer honors. Imported launch parameters and provenance are preserved unless the destination is explicitly changed. Changed nodes use the existing `local_override` flag, so menu regeneration retains visual edits. Removal uses the existing active flag; inactive source rows remain preserved.

New browser definitions and columns are written through the existing AZ1018/AZ1318 catalogs and their SQL projections using `Registrar`. A failed save rolls back menu and browser writes together. Menu snapshots reject stale saves, and all authoring endpoints require studio access.

`install_menu_designer.py` idempotently adds the designer entry through AZ1790. Its launch uses the existing menu parameters mechanism (`editor: menu-page`).

Validation: `test_menu_designer.py`, `work/check_menu_designer_backend.py`, and `work/check_menu_designer_ui.cjs`. Integration tests use disposable pages, buttons, groups and browser definitions and remove them afterward.
