# User guide

This guide describes the local checkpoint at http://127.0.0.1:8766. Use a Studio-authorized account for design and schema work. Only available actions are implemented; a disabled Java routine is not a working web operation. See VALIDATION.md for the checks behind the instructions and DEVELOPMENT.md for limitations.

## Find your way around

Sign in with your existing User ID and password. Login uses the normal screen renderer with restricted prelogin controls. Site/location and “For 30 days?” depend on the configured feature/security rules; these inputs do not grant permissions.

**Applications** opens the menu root. The application shortcuts include **BDK menus**, **Workflow**, and **Design and administration**. Menu cards open another menu or a record browser. Browser cards retain the list/hamburger icon even when unavailable; grey disabled cards show their reason. Use breadcrumbs or **Parent menu** to go up, and the menu search to find tasks.

**Studio mode** adds design tools while keeping the current page/record context. It is available only to authorized users. The left **Find a screen** search accepts a title or full ID. A container holds a header plus optional tabs; a content frame defines the controls inside one of those regions. **Edit container** opens the visual designer for the current container. **Edit layout** is the older layout tool and exposes a different subset of properties; it is not a replacement for the full container editor.

After creating a new container, reload the page and turn Studio mode on again before searching for it. The current catalog does not refresh automatically after designer Save. Initial catalog/frame loads can be slow when metadata caches are cold; wait for the requested title and controls before entering data.

## Browse and edit records

Open a browser menu card. Use the search box, **Previous/Next**, selection checkboxes and the toolbar. Actions requiring a selection remain disabled until one is selected. Double-clicking a row runs its configured default action, which may be **Design screen** in an administration browser rather than ordinary record editing. **Preview** is a separate read-only view.

**Columns** opens the visual browser/lookup column editor. Select a heading to change caption, width, alignment, wrapping, mask or decimals. Drag headings to reorder, resize their right edge, or use the detailed settings view. Hidden and available dictionary fields can be added from the library. Save updates the shared browser/lookup definition; it can affect every place using that definition. Undo changes before saving if you are only experimenting.

**Filter & sort** builds a structured query. Pick **As field** for a value or **As key** to traverse an available relation, then add conditions and sort rules. This query traversal does not yet provide guided cross-table bean reads in screen design.

Open a record using the available toolbar/row action. **New/Add** clears the form to create a record; opening a form alone does not insert anything. **Save** writes to native SQL after permission, schema, version and lifecycle checks. **Open record** uses the current screen's record picker. Fields with lookup buttons can search and select related keys; Preview opens the referenced record without replacing the form. Child-list tabs are scoped to the selected parent record.

If Save says the record or metadata changed, reopen/reload before retrying. Do not overwrite another user's changes. Unported Java hooks, invalid references or schema drift can block Save with a reason. Delete is not available for every table.

## Create a screen and attach fields

1. Open **Design and administration → Screen containers → New container**.
2. Choose an existing, active registered table, a unique **Container ID** of up to six characters and a title. The full identity combines the six-character table ID and suffix, for example `AZ1791GUIDE1`.
3. Choose **New content frame**. Select the table, a unique frame suffix and title, and attach it as **Header** or **New tab**. A header uses the container's table. Tabs may use other tables, but their data relationship must already be supported.
4. Select **Fields**, choose the dictionary table and search by full field ID or caption. Click a field to add it to the selected content region, or drag it to a position. Select it in **Objects & fields** to set label, control, enabled state, width, rows and coordinates. Use the position inputs' committed change/blur before moving on.
5. Add panels with **Panel object**, and add existing frames by dragging the Frames library to the header/tab area. Content definitions may be shared: editing one changes every container that uses it.
6. Double-click a field, or choose **Edit default**, for literal/expression/inherited defaults. Use only supported expressions. The designer also offers explicit session-object controls under **Temporary fields**; those do not create database fields.
7. Use Preview, zoom/Fit screen, grid, Undo/Redo and keyboard positioning to review the result. **Save design** saves screen metadata; it does not save a business record. Reopen the saved design to verify it.
8. Reload the page, enable Studio mode and find the new full screen ID to open the normal rendered form. A separate browser/menu definition is needed to make it an ordinary application entry point.

## Add a database field through the interface

Adding a dictionary field, applying its SQL column and placing a control are three separate steps. Use an optional text field on the Parent interface test table for a first exercise. Do not use a retired table or change an existing key/type as this exercise.

The old Field forms disable SQL Name and omit SQL Type. The checkpoint guide example uses a small `AZ1002GUIDE1` **Guide field maintenance** screen built in the visual designer, so these values can be edited using application controls. Its eight controls bind to:

| Caption | Dictionary binding |
| --- | --- |
| Module | AZ1002C000 |
| Table | AZ1002C001 |
| Field | AZ1002C002 |
| Description | AZ1002A001 |
| SQL Name | AZ1002A003 |
| SQL Type | AZ1002A016 |
| Maximum length | AZ1002N002 |
| Precision | AZ1002N005 |

To build the same maintenance screen yourself, follow the previous screen-creation procedure using table **AZ1002 · Field**, with a new container and header content frame. Add those eight Fields controls and leave them enabled. Give each its caption and distinct vertical position. Save design, reload, then open its full ID from Studio search. This changes only metadata, not application code.

The example exercise uses `AZ1791A099`, SQL name `guide_note`, type `VARCHAR`, maximum length `80`, precision `0`. Once it exists in the checkpoint, use another unused `Axxx` ID and unique SQL name to repeat the exercise.

1. Open **Guide field maintenance** and choose **New**. Enter Module `AZ`, Table `1791`, Field `A099`, Description `Guide note`, SQL Name `guide_note`, SQL Type `VARCHAR`, Maximum length `80`, Precision `0`. Save and verify a successful database-save message. If a lookup shows an existing field, do not reuse its ID.
2. Open the Parent test screen (`AZ1791MASTER`) in Studio. Choose **SQL projection**. The current dialog still uses old “view” wording; its service reconciles a native base table. The dialog currently shows the existing CREATE TABLE statement and mapped-field count, not the proposed ALTER steps. For this tested optional-field exercise, choose **Apply generated view** and verify **Native schema verified; 1 changes applied.** General schema work needs better plan visibility; do not use this dialog to guess at incompatible changes. Existing-table changes that require backfills, renames, key changes or incompatible types are blocked and require an explicit migration.
3. Open **Edit container**, select the desired content frame and choose **Fields**, table `AZ1791`. Search `AZ1791A099` and add **Guide note**. Position it and Save design. Return to the normal form and choose **Refresh** to load the new control; the current return action can restore the prior form definition.
4. Create/open a Parent test record, enter a value in Guide note and Save. Reopen the same record and verify the value remains. This is the check that proves both the screen binding and physical SQL persistence.

This procedure extends an already registered table with an optional scalar field. It does not provide a complete UI for creating a brand-new physical table registration, SQL constraints, arbitrary foreign keys or required-column backfills. Those remain planned development work. Fields from other tables also need valid read-chain metadata; simply adding them from the palette is not enough.

## Tabs, child lists and mobile layouts

In Edit container, select a tab to see its child lists and **Add child list** from a registered lookup. Select a list to edit title, lookup, visibility and geometry. Its inspector shows the parent relationship and child editor; it can open the shared lookup column editor or the child container and return. New child bindings require a complete unambiguous parent relationship. Dragging/resizing list objects and their containing panels supports Undo.

The running form offers **Automatic / Desktop / Mobile**. Automatic chooses a layout on launch; resizing an already open form does not automatically replace it. Mode switches preserve the record key and reject unsaved changes. If no mobile alternate exists, authorized designers can generate one. In the container editor, **Create mobile version** creates and links a separate initial layout, stacking horizontal groups vertically. Review the result; existing alternates are not overwritten.

## Menus and other tools

**Menu page designer** or **Edit menu page** opens the visual menu editor. Pages contain vertical groups of launch controls. Move controls between groups, edit captions and access settings, and double-click to change a destination. A destination may be an existing/new page or a browser copied from a same-table template. **Save menus** commits changed pages and pending browser definitions; **Open saved page** checks the result. New standalone pages need a link from a reachable page.

**Interpreted metadata** shows inferred field definitions, confidence and evidence; provisional names need review. It is not a general schema-authoring wizard. **Class actions** shows registered actions; unsupported Java routines remain unavailable in the web runtime. Changes to metadata invalidate cached definitions, so other open designers may need to reload.
