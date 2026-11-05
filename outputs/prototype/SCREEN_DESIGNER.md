# Visual screen container editor

**Feature history and reference.** This records the visual screen editor implementation and later feature notes. Subsequent absolute-position and independent-part work extends the initial whole-field dragging description. GUI and MAIN are intentional alternate authoring paths over shared metadata. See the [user guide](../../docs/USER_GUIDE.md), [current work list](../../docs/DEVELOPMENT.md), and [project charter](../../docs/PROJECT_CHARTER.md). Historical installers are not required restore steps.

Open the third application menu, **Design and administration → Screen containers**. Select a container and choose **Design screen**, or choose **New container**.

Drag an existing frame into Header, the tab strip, or the tab content area. Dropping in either tab area creates a tab. Headers use the container's table; tabs may use another registered table. New content frames also use existing registered tables. Content frames are shared definitions: editing one affects every container that uses it.

Select **Fields** to choose an existing SQL dictionary field, then drag it into a frame. Clicking a field in the library adds it to the selected frame. Drag existing controls to move them; the label and description move with the input. The inspector supports precise positions, captions, sizes, control types, and tab ordering. Double-click a field to edit its literal, expression, or inherited default and the existing force-default flag.

Existing toolbar buttons appear in a tray. Drag one onto the canvas to make it a positioned ACTION button, or drag a standard action from the Buttons library. Existing routine bindings and runtime permission checks remain authoritative. Unsupported business routines remain unavailable.

Use the grid, drag ghost, drop highlights, preview, undo/redo, and arrow keys while editing. **Save design** (Ctrl/Cmd+S) writes the metadata; preview and editing do not execute business actions. A stale editor must reload after conflicting metadata changes.

## Persistence

No new SQL tables or fields are introduced. Both decoded catalog records and their existing SQL projections are maintained transactionally through `register_native.Registrar`. Untouched properties and hidden legacy records are preserved. Removed controls and tabs use their existing hidden/ignore flags.

| Catalog | Existing metadata used |
| --- | --- |
| AZ1039 | Container title, header frame, dimensions, tab-control flag/count |
| AZ1439 | Tab caption, frame reference, order, hidden flag |
| AZ1033 | Content frame identity/title |
| AZ1333 | Dictionary binding, control type, coordinates/tweaks, display size, defaults |
| AZ1633 | Existing panel caption and bounds |
| AZ1339 | Button caption, standard action, ACTION/TOOLBN type, bounds, hidden flag |
| AZ1001 / AZ1002 | Existing table and field definitions; no business fields are created |
| AZ1063 / AZ1069 | Existing standard actions and control types |
| AZ1018 / AZ1318 | Registered AZ1039VISUAL screen-container browser and its columns |
| app_menu_nodes (AZ1790) | Administration page and browser launch parameter |

`install_screen_designer.py` is idempotent and registers the browser and menu through the existing catalogs. Its menu overrides survive menu regeneration. Browser launch configuration uses the existing `parameters` JSON with `editor: screen-container`.

Validation: `test_screen_designer.py`, `work/check_screen_designer_backend.py`, `work/check_screen_designer_ui.cjs`, and `work/check_screen_designer_save_ui.cjs`. Integration checks create and remove disposable screen identities, without changing business records.

## Child lists on tabs

Edit container now includes AZ1633 child-browser objects in the canvas and
outline, rather than omitting browser-only tab content. Select a tab to find its
child lists or add a list from an existing lookup definition. Select the list to
change its title, source lookup, geometry or visibility. Drag/resize works like
other objects, and moving a containing panel moves its child list too.

The inspector shows the parent relationship and child editor, opens the shared
lookup column editor, and can open the child container with a return link to the
parent container. Column changes affect every screen using that lookup; normal
container edits use the existing Save/Undo workflow. The canvas shows actual
column headings without reading business rows.

New native child-list bindings require a complete, unambiguous foreign key to
the container's parent table. Runtime parent scoping and permissions remain in
the normal embedded-browser service. Old editor payloads that omit child-list
objects preserve the existing records. No separate layout schema is introduced.

Regression coverage: `test_child_browser_designer.py` checks native metadata
create/edit/hide, no-op saves, old-client preservation, invalid bindings and
stale saves. `test_parent_touch_ui.py` includes child inspector/column editing,
add/undo, drag/resize, containing-panel movement and child-container return.
