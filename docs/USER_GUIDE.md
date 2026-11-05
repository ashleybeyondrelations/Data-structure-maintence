# User guide

This guide describes supported workflows in the application at http://127.0.0.1:8766. Use a Studio-authorized account for design and schema work. Read the [project charter](PROJECT_CHARTER.md) for the agreed product scope, the [current work list](DEVELOPMENT.md) for capability gaps, and [validation evidence](VALIDATION.md) for the checks behind these instructions. Screenshots and the video retain their original tested examples; differences from current controls are called out where relevant. An enabled action does not imply that every Java routine behind the original ERP workflow has been ported.

Jump to: [Navigation](#find-your-way-around) · [Records](#browse-and-edit-records) · [Filter & sort](#filter-and-sort-your-browser-view) · [Create screens](#create-a-screen-and-attach-fields) · [Database fields](#add-a-database-field-through-the-interface) · [Tabs and mobile](#tabs-child-lists-and-mobile-layouts) · [Menus](#menus-and-other-tools)

![Login inputs and the Log in action highlighted](images/01-login.png)

## Choose an authoring path

The paths edit shared metadata and are intentional alternatives:

- **Applications → Design workspace (MAIN)** provides grouped record forms and related lists for tables, fields, screens, browsers, lookups, tools and calls. It serves experienced Workflo maintainers and data-savvy designers; the current scope is replacing BDK authoring.
- **GUI editor** provides visual placement and manipulation. Its **Details editor** (`AZ1033WEBMET`) is the accompanying property editor, distinct from MAIN's record forms. The GUI path is still incomplete for some advanced authoring; use the metadata forms for properties it does not expose.
- **BDK menus** and existing administration editors remain available for familiar or specialized maintenance. They are not scheduled for removal merely because MAIN exists.

Choose the path that suits the task. A saved definition can be used by the other paths and by every screen or browser that references it. Design saves make changes available after definition refresh; they are not isolated previews. Database changes still require **Update schema**. Java output currently remains a feasibility implementation; near drop-in replacement generation is the milestone target, not an established capability.

Phone layouts support record use and simple design edits. Use desktop for complex visual authoring.

## Find your way around

Sign in with your existing User ID and password. Login uses the normal screen renderer with restricted prelogin controls. Site/location and “For 30 days?” depend on the configured feature/security rules; these inputs do not grant permissions.

On opening the app, a loading splash checks your session before showing sign-in. If you are still signed in, it opens your workspace directly. The server prepares permission-specific menus and common screen definitions in the background when it starts. Logging in immediately after a restart can still require a wait while that work finishes; less frequently used forms may build on first opening. After **Log in**, the splash remains until your workspace is ready. A loading failure offers **Try again**. If it says **You’re signed in**, retry opens the workspace without re-entering credentials. Invalid credentials return to the sign-in screen with an error.

**Applications** opens the menu root. The application shortcuts include **Design workspace**, **BDK menus**, **Workflo**, and **Design and administration**. Menu cards open another menu or a record browser. Browser cards retain the list/hamburger icon even when unavailable; grey disabled cards show their reason. Use breadcrumbs or **Parent menu** to go up, and the menu search to find tasks.

**Studio mode** adds design tools while keeping the current page/record context. It is available only to authorized users. The left **Find a screen** search accepts a title or full ID. A container holds a header plus optional tabs; a content frame defines the controls inside one of those regions. **Editor** opens the **GUI editor** for the current container. Its **Details editor** button switches to the standard metadata-defined property editor (`AZ1033WEBMET`); **GUI editor** switches back. Save changes before switching views. Older screenshots show the former **Edit container** and **Edit layout** labels.

**Dark mode: On/Off**, directly beside **Field help** in the sidebar, switches the application palette without leaving the current screen or changing your edits. Light mode is the default. Your choice is remembered in this browser for this site address, stays in sync across its open tabs, and applies to sign-in after signing out. It is independent of Field help and Studio mode.

![Studio mode, screen search and application menus highlighted](images/02-navigation.png)

If a newly created container is missing from Find a screen, reload the page before searching again. Initial catalog/frame loads can take longer when metadata caches are cold; wait for the requested title and controls before entering data. Catalog refresh and timing findings are tracked in the [current work list](DEVELOPMENT.md), rather than treated as permanent application behavior.

## Browse and edit records

**Create record** opens the table's configured editor with a blank record, even if a browser row is selected. Opening or cancelling the form inserts nothing; **Save** writes the new record. SQL-generated IDs are assigned on Save. This uses the same toolbar frame-class reference as Java. Specialized business creation commands retain their own behavior. A disabled Create explains when its editor or adapter is unavailable.

Save trims leading and trailing whitespace from text fields, including tabs and whitespace at the ends of Notes. It does not pad short values to their maximum length. Spaces, tabs and line breaks inside the text are preserved. Clones apply the same cleanup to their new text values; existing records are not bulk-cleaned.


Open a browser menu card. Use the search box, **Previous/Next**, selection checkboxes and the toolbar. Actions requiring a selection remain disabled until one is selected. Double-clicking a row runs its configured default action, which may be **Design screen** in an administration browser rather than ordinary record editing. **Preview** is a separate read-only view.

In Studio mode, **Edit browser** or **Edit lookup** opens the visual browser/lookup editor. Select a heading to change caption, width, alignment, wrapping, mask or decimals. Drag headings to reorder, resize their right edge, or use the detailed settings view. Hidden and available dictionary fields can be added from the library. Save updates the shared browser/lookup definition; it can affect every place using that definition. Undo changes before saving if you are only experimenting.

For conditions, related-table fields and multi-field ordering, see [Filter and sort your browser view](#filter-and-sort-your-browser-view) below.

Open a record using the available toolbar/row action. **New/Add** clears the form to create a record; opening a form alone does not insert anything. **Save** writes to native SQL after permission, schema, version and lifecycle checks. **Open record** uses the current screen's record picker. Use **…** beside a field to search related records. Lookup results offer **Select** to fill the key or **Edit** to open that record’s authorized editor. Save or cancel there, then return to the lookup with the search and original form’s unsaved values preserved. If Edit is disabled, hover over it for the reason. The former preview icon beside the field has been removed. Older lookup screenshots show the former Preview action. Child-list tabs are scoped to the selected parent record.

Studio users have a second browser toolbar tab, **Studio tools**. Tool records use **Tool tab** (AZ1312 A090): `TOOLBAR` for normal actions and `STUDIO` for Studio actions. The shared Delete selected and Clone record entries are ordinary AZ1312 records (`AZ1312STUDIO01` and `AZ1312STUDIO02`), backed by their registered class callers. Select one record and choose **Clone record**. Review the included tables and child counts, enter the new ID when it is not automatic, and supply any required unique values. **Review changes**, then **Clone record**, writes the copy. Ordinary non-key references keep pointing to their existing records; owned key-prefix children are copied. Existing Java clone toolbar buttons use this same operation for Studio users.

To delete, select records using row checkboxes (or the page checkbox), open **Studio tools → Delete selected**, review the records and owned children, then confirm. **Cancel** leaves everything unchanged. The preview explicitly lists optional desktop/mobile alternate-frame links that will be cleared, keeping the referring containers. Those changes are committed with the deletion. For other references, enable **Clear references in other records before deleting**. The preview refreshes and lists the records and fields that would be cleared; those records are kept. Confirm with **Delete and clear references**. Required SQL links, protected fields and record keys remain blocked. Unchecking the option rebuilds the plan without clearing those links. A changed record or definition requires **Review again** before retrying. The complete operation either commits or rolls back. After deleting or cloning, the visible browser re-queries its current filter/search and sort, updating matching rows and counts. It keeps the current page when possible; if deletion empties the last page, it moves to the nearest remaining page. A clone that does not match the filter stays excluded. Table/field dictionary cloning remains in schema maintenance. Table deletion uses the schema-aware handler described below; protected storage and unsupported dependent metadata require their own adapters. Up to 250 selected roots and 5,000 total reviewed records are supported.

![Reviewing two selected records before deletion](images/browser-delete-review.png)


If Save says the record or metadata changed, reopen/reload before retrying. Do not overwrite another user's changes. A missing Java/backend save-hook implementation produces a dismissible note after a successful Save; implemented validation failures, permission checks, SQL constraints and schema/version conflicts still apply. Delete is not available for every table.

## Filter and sort your browser view

Open any available record browser and choose **Filter & sort** in the browser toolbar. This changes which rows you see and their order; it does not edit records, column layouts or shared browser definitions. Studio mode is not required if you already have access to the browser.

![Browser actions, quick search, Filter & sort and Columns highlighted](images/03-record-browser.png)

### Add conditions

1. Choose **Add filter** in the left pane. The hint confirms that the next field you choose will become a filter.
2. Pick a field under **Browser columns** or **Other fields**. **Find a field** searches the current table's labels, SQL names and field IDs; it does not search record values. A field need not be a visible browser column to be used here.
3. On the right, choose an operator and enter a value. Text fields offer **Contains**, **Starts with**, **Ends with**, comparisons, **Between**, **Is empty** and **Is not empty**. Number/date fields offer the relevant comparisons and range controls. Boolean fields use **Yes/No**. The actual menu depends on the field type.
4. Add further filters in the same way. Choose **Match all rules** when every condition must hold (AND), or **Match any rule** when at least one may hold (OR). This one setting applies to the whole filter list; nested groups are not provided.
5. Choose **Apply view**. The browser reloads from the first page and clears its row selection. The button badge and summary show the active filter and sort counts, not the number of matching records.

![Two conditions and the all/any match control highlighted](images/04-filter-sort.png)

**Example using the checkpoint's Parent records:** open **Design and administration → Interface tests → Parent test records**. Add **Sample code → Starts with → GUIDE-** and **Active → Equals → Yes**, with **all rules**. This selects the saved user-guide example. The same two rules with **any rule** also include other active parents. During validation these returned one and five rows respectively; your counts can change as you add data.

**Between** takes lower and upper values and includes both endpoints. **Is empty / Is not empty** needs no value; zero and No are values, not empty numbers/booleans. Enter ordinary text rather than SQL or wildcard syntax. Percent and underscore are treated as literal text in Contains/Starts with/Ends with.

The browser's quick-search box still applies in addition to these rules. Quick search follows that browser's key/description search; it does not necessarily search every visible column. For example, use a Sample code filter when you need to match that specific column. Its existing scope and permissions also remain in force: **any rule** does not bypass them. If a view unexpectedly returns no rows, check both quick search and the advanced filters.

### Choose the order

1. Choose **Add sort**, then pick a field from the same left-hand chooser. This adds a sort rule rather than another filter.
2. Set **Ascending ↑** or **Descending ↓**. Ascending puts smaller numbers and earlier dates first; descending reverses the order. Text ordering follows the table's configured text comparison rules.
3. Add another sort field to break ties. The first field takes priority; the second orders rows with equal first-field values, and so on.
4. Use the small **↑ / ↓** buttons to change rule priority. An arrow at the beginning/end is disabled. **×** removes that sort rule. Scroll the right pane if the sort list is below the filters.
5. Choose **Apply view** to use the new order. With no sort rules, the browser uses its default order.

![Sort priority arrows and Apply, Cancel and Clear rules highlighted](images/06-sort-priority.png)

For example, **Name → Ascending**, followed by **Parent id → Descending**, sorts names first and puts higher IDs first only where names are equal. You can apply sorts without any additional filters. The limit is **20 filters and five sort fields** per view.

### Use a related table: As field versus As key

A foreign-key field offers two choices:

- **As field** uses the key value stored on the current record. In the Child browser, **Parent id → As field** lets you compare the child's parent ID number.
- **As key →** follows the declared relationship and shows fields of the referenced table. **Parent id → As key → Name** lets you filter or sort Child rows using the Parent's name.

![As field and As key choices highlighted on the Child Parent id field](images/07-as-field-as-key.png)

The breadcrumb path shows the related table you are exploring. Select a breadcrumb to go back; use **Find a field** within the current table. You can follow another available key to continue down a chain. Only accessible fields and complete supported relationships are offered. This works for both **Add filter** and **Add sort**; it does not automatically add columns to the browser or author screen related-read bindings.

![A Parent name condition with its relationship path highlighted](images/08-related-filter.png)

**Related-field example:** open **Child test records**, choose **Add filter → Parent id → As key → Name**, then **Contains → Alpha**. Apply the view to see children whose Parent name contains Alpha, rather than children whose own name contains Alpha.

### Apply, cancel, clear and remember

| Control | Effect |
| --- | --- |
| **Apply view** | Applies the pending filters and sort order to this browser view. |
| **Cancel** or the dialog's close **×** | Discards dialog edits and keeps the previously applied view. |
| **×** beside a filter/sort rule | Removes that rule in the dialog; choose Apply view to use the removal. |
| **Clear rules**, then **Apply view** | Removes all added filters and sorts and restores the browser's default view. The quick-search text is separate and is not cleared. |
| Click the selected field button on a rule | Switches the chooser into replacement mode; the hint says you are replacing the selected field. |

![Applied view summary and matching guide record highlighted](images/05-filter-results.png)

The view is saved for the signed-in user and browser route in **this browser tab**. Refresh retains it; another route has its own view. It is not a shared saved filter or a change to another user's screen, and it is not a preference synchronized across devices. Closing the tab ends its normal session-storage lifetime. To reset immediately, clear quick search and use **Clear rules → Apply view**.

## Create a screen and attach fields

1. Open **Design and administration → Screen containers** and choose **Create record** on the normal toolbar. This opens the standard Container Frame form.
2. Enter the module, table, unique container suffix (up to six characters), and description; Save. The full identity combines the six-character table ID and suffix, for example `AZ1791GUIDE1`. Return to the browser, select the new container and choose **Design screen**.
3. Choose **New content frame**. Select the table, a unique frame suffix and title, and attach it as **Header** or **New tab**. A header uses the container's table. Tabs may use other tables, but their data relationship must already be supported.
4. Select **Fields**, choose the dictionary table and search by full field ID or caption. Click a field to add it to the selected content region, or drag it to a position. Select it in **Objects & fields** to set label, control, enabled state, width, rows and coordinates. Use the position inputs' committed change/blur before moving on.
5. Add panels with **Panel object**, and add existing frames by dragging the Frames library to the header/tab area. Content definitions may be shared: editing one changes every container that uses it.
6. Double-click a field, or choose **Edit default**, for literal/expression/inherited defaults. Use only supported expressions. The designer also offers explicit session-object controls under **Temporary fields**; those do not create database fields.
7. Use Preview, zoom/Fit screen, grid, Undo/Redo and keyboard positioning to review the result. **Save design** saves screen metadata; it does not save a business record. Reopen the saved design to verify it.
8. Reload the page, enable Studio mode and find the new full screen ID to open the normal rendered form. A separate browser/menu definition is needed to make it an ordinary application entry point.

![Dictionary library, selected control, inspector and Save design highlighted](images/11-screen-binding.png)

The saved example is selected here. **Save design** becomes available after a design change.

## Add a database field through the interface

Use **Applications → Design workspace → Tables and fields** or the established **BDK menus → Tables / Fields** with Studio access. Both maintain the shared dictionary through ordinary screen metadata, the standard renderer and the standard writer. The older Guide field maintenance screen is no longer required.

The header contains required identity and, on Table forms, the main definition properties. The field list is first: **Fields** in MAIN, **Columns** in the established Table editors. Field editors group definition, relationships, appearance, behavior and Java/legacy settings; exact tab captions vary by authoring path. Enable **Field help** in the sidebar to read explanations by hover or keyboard focus.

### Create a native table and its fields

The guided route is **Save Table → Setup keys → Add Field → Update schema → Build interface**. Setup keys supplies the standard key, description and notes definitions; Add Field assigns ordinary field IDs and defaults. The numbered example below also documents the full field-record route for explicit control of those properties. Both paths use the same dictionary.

The [narrated UI walkthrough](videos/create-native-table.mp4) creates the retained **AZ1794 · Studio stock demo**, generates its browser/editor and saves two records. [Transcript](videos/create-native-table-transcript.md) and [captions](videos/create-native-table.vtt) are included. Use a different unused table ID and SQL name to repeat it.

1. In **Tables**, choose **Create record**. Enter Module `AZ`, an unused four-character Table ID, and a Description. The new SQL name is suggested in camelCase; replace it if needed. Leave **Is Java** enabled for definitions intended for both emitters. New tables default to `utf8mb4` and its default collation; copying a reference schema may require a different character set and collation. Save the table definition.
2. In **Fields**, choose **Create record** for each field. Supply the same Module/Table, a new Field ID and Description. Use consecutive `C000`, `C001`, etc. for business keys, `A001` onward for ordinary text and `N001` onward for numbers. Do not create `A000`; it is the legacy full-key mirror. Set **Field type**, then review the inferred SQL type, width, precision and SQL name before saving.
3. For a simple key, use `C000`, Field type `C0`, Maximum length `12`. It infers required status, Java key width `12` and key start `1`. For text use `C0` with width `80`. For quantity use `N2`, Maximum length `9`, Precision `2`, Default value `5`: this creates `DECIMAL(10,2)`. For long notes use `CT`, which creates `TEXT`.
4. **Explicit SQL type** preserves a deliberate base-type override; otherwise Field type supplies it. **SQL required** controls `NOT NULL` and keys are required. **Infer SQL default** is on for new fields: blank text becomes an empty-string SQL default and blank numbers become zero. Turn it off to preserve an existing SQL default or to create a new column without a literal default. `call(...)` screen defaults never become executable SQL. Explicit precision `0` stays zero.
5. Save every field. Return to **Tables**, select the table and choose **Update schema**. This uses the saved metadata to register/reconcile the native table; it also updates the table's key count and total Java key width. Review the status before proceeding. It does not silently rename, narrow, alter an existing key or backfill required columns.
6. With the table selected, choose **Build interface**. This creates ordinary browser, container, frame, field, class and toolbar metadata locally. No menu entry is added; attach the browser to a menu separately if desired. The generated screen has **New**, **Save** and **Abandon changes**, and its browser has **Edit** and **Create** on the normal toolbar, with **Clone record** and **Delete selected** on **Studio tools** only. Clone/Delete retain Studio authorization and their impact-review dialogs. Rebuilding moves earlier generated web Clone/Delete tools to the Studio tab in place, preserving their IDs and other settings; custom Java toolbar entries retain their configured placement. Build interface always shows the screen, content, browser and toolbar targets before writing, including first-time generation. New definitions include their listed fields; for existing designs choose whether to append missing screen fields and browser columns, or cancel. Existing controls/layouts remain intact. Open the browser, choose **Create record**, enter values and **Save**. Reopen the record to verify persistence.

![Update schema action and successful completion](images/schema-update-native-table.png)

![Generated stock browser with two saved records](images/schema-generated-records.png)

The recorded walkthrough predates the current Build interface review and still shows the older automatic menu entry. Current Build interface always presents its targets/options first and does not add menu entries.

For a child table with a complete AZ1002 parent-key relationship, Build interface also creates a normal lookup definition and adds a scoped child tab to the parent editor when it exists. If the parent editor is not built yet, build it and then rebuild the child to attach the tab. Existing child tabs are preserved.

The reduced [Customer/Bill-to examples](CUSTOMER_BILLTO_SCHEMA_VALIDATION.md) also remain available as **Validation customer** and **Validation customer billto** under Design and administration.

### Set up standard keys and fields

On a saved Table form, **Setup keys** replaces **Trace**. It requires a saved SQL name and Studio access. Save your table edits first.

For a table without keys, enter the **new key segment size** (a whole number from 1 to 255) and choose **Top-level** or **Child**. For a child, use **Choose parent…** to select its parent from the standard table lookup. The tool copies the parent’s C segments, then adds one child segment of the size entered. Key starts are cumulative, beginning at 1. Parent segments must be character fields with matching SQL and Java key widths.

Choose **Review keys**, inspect the proposed fields, then **Create fields**. Cancel writes nothing. Setup adds `C000` onward, **A001 Description** (90-character VARCHAR, semantic type CA) when missing, and **MD01 Notes** (`notes`, semantic type CT, SQL TEXT) when missing. New key/description SQL names are based on the saved table SQL name. Existing C keys and standard fields are preserved; already-keyed tables offer only missing standard fields. Occupied/conflicting field IDs or SQL names require explicit correction rather than replacement. System metadata tables use their explicit schema migrations.

This saves AZ1002 field metadata and the new table’s key count/length. Use **Update schema** afterward to apply the native SQL columns/key, then **Build interface** to include the fields in the generated browser/editor. Notes is stored directly in its native TEXT column. Build interface does not automatically add MD01 Notes to screens; add it manually in the GUI editor when wanted. MD01 is marked non-Java; the broader Java ERP exclusion for all `MD*` fields is tracked as gap G25 and has not been converted in Java source.

To add a field to an existing registered table, create and save its dictionary field, select the table and run **Update schema**, then add the control using the GUI editor's **Fields** palette or run **Build interface** to append missing controls. Supported widening is bounded: same-family character/binary length increases, decimal expansions that retain the existing integral digits and scale, and supported moves to larger TEXT types. These changes must pass the non-key/index/reference and remaining-column-semantics guards; eligible default changes can also be applied. Physical SQL column renames and integer-to-decimal conversions are milestone work, not currently supported by this automatic path. Narrowing, key/constraint changes, existing-table character-set changes, arbitrary foreign keys and required-column backfills need explicit migration handling. Related-table fields still need valid read-chain metadata. The [schema implementation](../outputs/prototype/erp/schema_maintenance.py) and [focused tests](../outputs/prototype/test_schema_maintenance.py) define the current widening subset; the [work list](DEVELOPMENT.md) tracks its expansion.

Java DbFixFields uses the same effective widths and numeric precision rule, including CT/TEXT. The web SQL name omits Java's `ap` prefix. The included Java output is an isolated feasibility probe, not a replacement for the production BrBean/BrFrame generator. See [validation](VALIDATION.md) for the measured comparison.

## Tabs, child lists and mobile layouts

In the GUI editor, select a tab to see its child lists and **Add child list** from a registered lookup. Select a list to edit title, lookup, visibility and geometry. Its inspector shows the parent relationship and child editor; it can open the shared lookup column editor or the child container and return. New child bindings require a complete unambiguous parent relationship. Dragging/resizing list objects and their containing panels supports Undo.

The running form offers **Automatic / Desktop / Mobile**. Automatic chooses a layout on launch; resizing an already open form does not automatically replace it. Mode switches preserve the record key and reject unsaved changes. If no mobile alternate exists, the desktop fallback offers generation to authorized designers. **Create mobile version** creates and links a separate, editable initial layout. It retains source groups and reading order, stacks wider controls, and can pair short controls when they fit. Existing alternates are reused and are not overwritten by generation.

On mobile, pinned fields render their label above the input and related description below it. Unpinned parts retain their authored positions. This runtime rule does not rewrite saved desktop coordinates. Review a new mobile layout in its normal editors and save refinements on that separate mobile record.

## Menus and other tools

**Menu page designer** or **Edit menu page** opens the visual menu editor. Pages contain vertical groups of launch controls. Move controls between groups, edit captions and access settings, and double-click to change a destination. A destination may be an existing/new page or a browser copied from a same-table template. **Save menus** commits changed pages and pending browser definitions; **Open saved page** checks the result. New standalone pages need a link from a reachable page.

**Interpreted metadata** shows inferred field definitions, confidence and evidence; provisional names need review. It is not a general schema-authoring wizard. **Class actions** shows registered actions; unsupported Java routines remain unavailable in the web runtime. Changes to metadata invalidate cached definitions, so other open designers may need to reload.

### Edit screen, field, and object properties

In Studio mode, open a screen and select **Editor**. In the GUI editor, select the content frame or a control within it and press **Details editor**. The editor itself is defined in the ordinary screen tables and uses the standard renderer and Save command.

- **Screen properties** edits the selected AZ1033 record. The header identifies its module, table, and screen; its description is editable there.
- **Fields** lists AZ1333 records belonging to that screen. This is the first tab: select a row, then use **Binding**, **Position & size**, **Labels & appearance**, or **Behavior & Java**. The selected field stays active across these tabs; controls remain disabled until a field is selected.
- **Objects** does the same for AZ1633 records, including panels and child-browser objects. Select an object here, then edit **Object binding** or **Position & appearance**. All object types share the selector; object-type filtering is deferred.

Switch **Field help** on to see explanations of property behavior and checked Java-generator references when hovering or focusing a property control. Property labels include dictionary codes such as `N027`. These are the shared metadata used by web and Java emitters. Coordinates retain their character/line units and pixel tweak properties; zero/blank values may mean inheritance. Java hooks and other Java-only settings remain metadata and do not become executable Java in the web app. `N061` unpins both the label and description. The compact property tabs expose settings consumed by the checked generators, Java runtime, or web renderer. Unused legacy controls are hidden; their underlying metadata and saved values remain intact. Rows use a tighter three-line grid spacing. This editor does not yet cover all container, tab, font-catalog, and button metadata from the wider Java gap review.

Use **Save** before selecting a different child record. The standard writer changes edited properties and checks record versions. **Back to …** returns to the originating screen; use **Refresh** there to load the changed design. The editor does not remove any older web layout overrides, which can still take precedence in web rendering. Press **GUI editor** to return to dragging and visual layout work, including after saving a field or object through its row **Edit** button. The selected content screen, tab, and control are retained, and saved metadata is reloaded automatically. Save changes before switching in either direction; switching with unsaved changes shows a save-first message.

![Grouped Details property tabs with generator help for Data Column](images/details-position-help.png)

In Details, use **Content frame** beside **GUI editor** to select the current container’s header or a tab’s content frame. The Fields and Objects lists follow that selection. Save or abandon unsaved edits before changing frames. Returning to GUI targets the chosen content frame; a prior frame’s object selection is cleared when you switch. The choices come from the existing container/tab metadata.

### Positioning in GUI and Details editors

The GUI editor works in whole pixels. Select the **input**, **label**, or **description** separately, then drag it or edit its pixel coordinates. Mouse and touch use the same movement rules. With Snap to grid off, movement remains at whole-pixel precision even when zoomed. With snapping on, drag movement follows the existing 8 × 19 grid.

Saving a changed position also writes the nearest whole Java column/row (`column = nearest(X / 8)`, `row = nearest(Y / 19)`) and clears the corresponding field offsets to zero. Panels and child-browser objects use precise web X/Y plus rounded Java grid coordinates, with no new Java panel offsets. The original Java generator is unchanged; the Java feasibility emitter reads the legacy grid and offset coordinates rather than web absolute positions.

The **Details editor** edits whole column/row values. Its web absolute coordinates and legacy tweaks are displayed read-only. Changing a column sets web X to `column × 8`; changing a row sets web Y to `row × 19`. Only edited axes are recalculated. Merely opening or switching editors, or saving an unrelated property, does not snap the web position.

For example, GUI X **83** is stored as web X **83** and Java column **10**, corresponding to Java X **80**. Changing that column to **11** in Details intentionally moves web X to **88**. Similarly, a panel can retain web Y **642** while Java row **34** corresponds to Y **646**. Editing its row to **35** sets web Y to **665**. These are the expected differences between pixel placement and grid placement, not accumulated rounding errors.

**Pinned to input** keeps the label and description following the input. Their own absolute coordinates remain stored but inactive; dragging the input preserves pinning. Choose **Independent positions** to activate their stored positions and drag them separately. Selecting any of the three parts edits the same underlying field. Unpinning can visibly move the label/description to their saved positions. Moving an entire panel translates its fields and their stored coordinates together, preserving the panel-relative layout and pin flags.

Font metrics and Java's existing control-specific spacing rules can still produce different appearances. No Java pixel-perfect matching or offset modifier has been added.

### Zoom and identify a field's pieces

Over the GUI canvas, hold **Shift** and scroll up/down to zoom in/out around the pointer. **Ctrl+scroll** remains available. Ordinary scrolling is unchanged; zoom does not alter saved coordinates.

Hover an input, label, or description to highlight all visible pieces belonging to that same control in the current content frame. Hovering does not change selection or edit data. Moving away clears the highlight.

The GUI's **Related description** caption is a layout placeholder. In the running form, the description beside a lookup field comes from the related record selected by that field's key, rather than the table definition or the field's label. Existing ERP relationships read the related A001 description as the original Java generator does. Native tables use their configured description field, which can have a different code.

### Production browser items on menu buttons

In Studio mode, open **Edit menu page** and select a browser button. **Launch settings** shows the browser layout, production item, index/filter and toolbar. Use **…** beside **Production browser item** to open the standard MF4317 lookup, scoped to this layout. **Edit** opens the production definition; closing returns to the lookup and your unsaved menu. **Select** stores its group/item reference. **Clear production item** removes it.

Without an item override, choose **Browser index / filter** to apply the index rules used by the browser. For example, the Tables listing uses MF4317ATABLE with index ATABLE. When an item is selected, it supplies the effective index and the stored menu index control is inactive. **Toolbar** can inherit the browser default or reference another registered toolbar for the same table. **Query definition** shows the referenced rules and query clauses. Expand **Access and availability** for permission settings and **Stored generator metadata** for the saved source data and provenance. Save to write your changes; missing or unsupported definitions stay unavailable with a reason. See the [Workflo menu review](WORKFLO_MENU_REVIEW.md) for the full source audit.

### Class callers on menus

In Menu page designer, add a control or choose **Change destination…**, then select **Class caller** under Launch. Choose a supported **Caller class (AZ1036)** and save the menu. These links use the native menu Caller class field (`AZ1790 A019` / `caller_class`); browser and production-browser settings apply only to Browser destinations. The editor shortcuts use registered Studio classes, and access checks still apply. Screen designer opens the container catalog so you can select the screen to edit.

### Hover help on application screens

Set a screen field's **Help content** in the GUI inspector or Details field properties (AZ1333 A090). Save the definition. On rendered application screens, **Field help: On/Off** in the sidebar controls whether hovering or focusing a field shows its help. The preference is remembered in this browser. Escape dismisses the help. The text is plain text, not HTML. The GUI canvas does not show hover help. The Details property tabs use rendered metadata screens and provide help explaining their generator settings.

## Field-description defaults and backend calls

On a new field definition, leave Description to suggest its **SQL Name** in camel case. The value remains unsaved until Save. An existing field's SQL name, or a name you have supplied yourself, is preserved.

A screen-field's **Java After Class** reference also identifies a registered web backend call; **After Parameters** names its passed SQL objects (currently `azField`). The class record's **Backend code path** and **Backend method** select the trusted implementation. For the supplied example they are `backend_methods.field_metadata.FieldMetadata` and `validateFieldMeta`. These properties are ordinary metadata backed by native SQL. Unsupported/missing backend methods do nothing. The Java method properties remain separate.

## Calling backend methods from defaults and events

Use `call("VALIDATE_FIELD_META", azField)` in **After Parameters** to run the supplied field-metadata validator when Description loses focus. Its class record supplies the backend path and method. A missing backend implementation does nothing.

For your own registered method, use the same notation in a default, Before Parameters, After Parameters, a frame button's Java parameters, or a browser tool's Java arguments. Arguments can include loaded SQL objects, their properties, literal values and arrays. A default method returns its field value; an event method can modify passed objects. This is app-side behavior; Java conversion has been deferred.

Properties on the current record need not have controls on the screen. Backend changes remain unsaved until **Save**, and **Abandon changes** discards them along with visible edits. **Related record changes are saved before the method returns** and remain saved if you later abandon the current record. Browser toolbar calls operate immediately on the selected saved record. These methods retain normal access, identity, type and concurrency checks.

Reopen an unsaved call-backed form after a server restart or expired edit context. Adding a new backend class file and metadata record requires no code generation; replacing an already imported implementation requires a server restart.

Screen lifecycle calls use the existing screen metadata parameter fields:

| When | Parameter field |
| --- | --- |
| Screen opens / tab is entered | Initial Parameters — AZ1033 A025 |
| Tab is left | Before Check Parameters — A026 |
| Before Save writes | Before Write Parameters — A027 |
| After Save commits | After Write Parameters — A028 |
| Explicit Close / Abandon | Exit Parameters — A029 |

Use the same `call("CLASS_ID", sqlObject)` notation. These controls are already available in screen properties/Java settings. The corresponding class-reference fields can remain populated for future Java work.

Use **Before Write** to change values that must be included in that Save. Changes to the current record made by **After Write** remain unsaved and keep the form open; another Save persists them. If the routine produces no further changes, normal automatic close can proceed. An after-write error is reported separately because the record has already been saved. Close callbacks run before the edit is discarded; use before-write rather than close to persist changes to the current record.


## Add a field from its Table form

Save the table with its SQL name first, then click **Add Field** (replaces Print Preview on Table forms). Enter a description and use **Choose type…** to select from the field-type lookup. Length appears for character and decimal types; decimals also expose **Precision (decimal places)**, including zero. Dates, Boolean, integer and TEXT fields omit these SQL dimensions and retain inferred Java display defaults. The decimal SQL digit count is Length + 1, matching DbFixFields; for example length 8 and precision 2 produces DECIMAL(9,2). Save creates the field and returns to the saved Table record. Cancelling before any field is saved creates nothing; a parent saved separately during child authoring remains saved.

For a foreign field, choose **Choose related table…**. The key supplies its type and dimensions. If it is a child table, select a field linked to its immediate parent. When that field is missing, click **Add parent field…**. The nested form is already linked to the required parent table; enter its description and supply any earlier parent mapping. Saving returns to the child draft, refreshes the choices and selects the new parent. Cancelling the nested form keeps the child unchanged. **Refresh parent fields** picks up fields added elsewhere without discarding the draft. All required parent segments are still validated before Save. Parent fields save independently: cancelling the child does not undo them. Run **Update schema** afterward to apply the new metadata to SQL.

The active type's String/Numeric data flags determine the next A001–A999 or N001–N999 identifier. Numbering follows the highest existing identifier in that family, preserving gaps. C5 is a character type; Boolean and date types use N identifiers. The new field has Java enabled and inferred SQL name, SQL type, precision, control and defaults. Duplicate descriptions or SQL names within the table are rejected without losing the dialog entries.

Click **Update schema** afterward to add its physical column. Use **Build interface** for generated screens, or add the field to an existing screen through the editors. Add Field itself saves metadata; it does not silently change the physical table or existing screen layouts.

The Field editor header shows **Inferred SQL type**, a read-only temporary value recalculated from current type, length, precision and explicit-override settings on evaluation. `invalid` means those settings cannot produce a supported SQL type. It is not a saved field property.

Lookup quick search ignores case in both record-backed and native tables, while treating `%` and `_` as literal characters. Record-key identity and production filters are unchanged.

Table edit forms keep the main definition properties in the header above the tabs. The first/default tab shows the table’s field records: **Fields** in MAIN and **Columns** in the established editors. Additional properties and related records remain grouped in the tabs for that authoring path. Add Field and Setup keys require a saved SQL name and clean record; they start a fresh call context so an expired context from an earlier visit or server restart does not block opening their dialogs.

The Table editor stays open after **Save**. Set the SQL name, save, then use **Setup keys** or **Add Field** directly. The frame setting is **Is Close on Save** (AZ1039 N003); it is disabled for the Table edit variants. Other frames retain their own setting.


### Add a foreign field

In **Add Field**, use **Choose related table…** instead of selecting a type. The field inherits the selected table’s final C-key type, SQL declaration, length and precision. Supply a description; the usual A/N allocation and Java flag apply.

For a child/composite-key table, select just the existing field linked to its **immediate parent table**. For example, add a Customer reference first, then select it when adding Bill-to. For a deeper chain such as Module → Table → Field, select the Table reference; its saved Module reference is inferred automatically. The dialog shows the resulting key chain. Fields qualify by the tables they reference, rather than by matching SQL types. Save remains disabled until a complete parent chain is selected. Use **Add parent field…** to create a missing parent while retaining the child draft, or **Refresh parent fields** after repairing one elsewhere. The complete inferred chain is saved in the existing metadata, supporting up to four preceding segments.

Saving writes AZ1002 Related Module, Related Table ID, Lookup ID MASTER, the preceding Key Segment fields and the complete-record rule. These are Java-style application references, not automatically added SQL FOREIGN KEY constraints. Use Update schema to add the native column, then add it to a screen or Build interface. Its lookup and related-browser paths use the complete mapping. Choosing a type instead switches back to an ordinary field.

Field editing includes relationship properties in MAIN and a **Foreign key** tab in the established Field editors. Set the related module/table and lookup in that group. Key Segments 1–4 identify existing fields on the **local table** that supply the foreign table's preceding key parts; they are not literal key values. For example, a Browser's Index lookup uses its module and table to show only indexes for that table. Set every parent value before opening a composite lookup. Searching and paging retain these restrictions, and selecting a record changes only the final foreign-key field.

To add the first column to a browser, save/open the Browser record, choose its Columns tab, then choose **Add column** in the Columns lookup header. No existing column needs to be selected. The Column editor receives the browser's module, table and browser ID; these parent fields remain fixed. Enter the new column's ID, description and field binding, then Save. On returning, Columns reloads and shows records matching that parent and your current search. The same Create record control is available above a screen field's lookup results, including empty results, when creation is permitted. Cancelling a new editor inserts nothing.

Embedded Add record also fills the final C-key when it is type **C5** and all preceding key segments come from the parent. The ID follows Java's rule: highest saved ID under that parent plus the child table's **Sequence Interval**; zero/negative intervals use 1. An empty child list starts at that interval. Set Sequence Interval on the child table's Behavior tab. The suggestion appears in the new editor; an unchanged suggestion is rechecked during Save so concurrent inserts receive distinct keys. A manually edited ID is preserved. Character keys remain manual, and single-field SQL auto-increment keys retain their existing behavior.


### Linking an editor to toolbar buttons

Save the frame in GUI or Details first. Saving automatically creates its Java-compatible class registration, so a frame AA1001MAIN00 normally supplies class EDITAA1001MAIN00. In a toolbar tool, select that class in the class field and use the Create flag for a new-record action; leave Create off for Edit of the selected record. Edit links use the class's frame and tab directly. There is no separate target mapping to generate. Existing custom implementation classes are preserved.


### Launching a browser from Workflo

In **Workflo → Browsers**, select the browser definition and choose **Launch** to open that browser's records. Launch uses the selected module/table/browser ID; it does not open the definition editor. The selected browser's permissions, hidden status and configured query/index still apply. Production-browser items (MF4317) continue to launch their own configured production queries.


If a screen names a Java save hook that has no implementation in this app, **Save** still writes the record and shows a dismissible note identifying the skipped hook. The note remains visible if the form closes. Implemented validations still run and can reject a Save; a missing-hook note does not mean those checks were bypassed.


Double-click a data row in a selection lookup to select it, just like **Select**. In an embedded lookup/child list on a screen, double-click a row to run its authorized **Edit** action. Enter on a focused row performs the same action. Buttons, checkboxes and links retain their own behavior; an unavailable Edit does not fall back to Create or another default action.


### Shared Bridge workspace

Open **Design and administration → Bridge** with a Studio-enabled login. Browsers using the same login share one workspace; different logins have separate workspaces. Try dragging a card into a group, or use its destination selector on a touchscreen. Open Bridge in a second browser with the same login to see changes, normally within a second. Notes are shared too: if another browser changes the same draft, the app asks you to use the shared notes rather than overwriting them.

Bridge is a place to discuss and arrange proposals. Moving cards does not change application metadata. Ask for the agreed arrangement to be applied separately.

**Edit canvas** accepts custom HTML, inline CSS and JavaScript. Publishing keeps shared state unless you explicitly replace it. **Download snapshot** saves the HTML and state together; import it through Edit canvas to restore it. Generated code runs in an isolated frame with network and application credential access blocked. It can use the Bridge shared-state API described in [Bridge authoring](BRIDGE.md).

Content is kept outside SQL in private files and memory. Each accepted update is saved atomically, and graceful shutdown flushes the cache. Restarting the application restores the workspace. Only its menu link and class registration are ordinary application database records.


New fields added through the GUI editor start with their label and description pinned to the input. Choose independent positions to unpin them. Existing explicit pinning settings are preserved. Empty panels disappear on rendered screens; the GUI editor keeps a small 24-pixel target so they can still be selected and dragged. Panels containing a child list or populated nested panel remain visible. This changes display only, without rewriting stored panel dimensions or positions.

Rendered populated panels fit the bottom of their visible content, including nested panels, child lookups, and independently positioned labels and descriptions, with a small bottom margin. Stored panel dimensions and control coordinates stay unchanged; populated panels retain their design height in the GUI editor.


### Browser and lookup editor

Open **Design and administration → Browser & lookup designer**. The entry page has separate searchable lookups for browser definitions and lookup definitions. Choose **Design**, double-click a row, or press Enter on a focused row to open its layout. Each catalog has its own search and paging controls.

For browser layouts, expand **Toolbar tools**, then expand a tool to edit its description, label, program/class, pass parameters, security group, tab, position, Create/selection flags, or hidden flag. **Save tool** writes only changed properties through the shared metadata writer; a stale record is rejected. These are shared toolbar records, so changes affect all browsers using that toolbar. Save pending tool edits before saving or closing the layout. Column layout saves remain separate.

With **Studio mode on**, **Edit browser** opens the current browser definition. **Edit lookup** is available in both selection lookup dialogs and embedded child lists, and opens that lookup's layout. The links follow the definition currently displayed.


Browser and lookup visual designers preview real SQL records, 25 per page. Use **Previous records** and **Next records** to page through them. **Longest ↓** on a heading orders matching records by the trimmed character length of that field, longest first. Each click makes that column the highest priority; earlier clicked columns remain as tie-breakers. Priority numbers and the summary show the order. **Clear preview sorts** restores the preview's normal order. These sorts are temporary inspection tools and do not change or dirty the saved browser/lookup definition. New unsaved columns also use their real field values. Empty or unavailable data is reported without invented sample records.

Build interface skips MD01 Notes when creating screen controls or offering missing screen fields. It preserves existing Notes controls and keeps the Notes database field and browser-column behavior unchanged.


### Deleting table and field definitions

In the BDK Tables browser, select records and use **Studio tools → Delete selected**. Review the owned field, screen, browser and tool metadata, plus each physical SQL table and its data-record count. Confirming deletes the reviewed metadata and SQL storage. Metadata-only tables can also be deleted before their SQL table exists. This handler supports owned native SQL storage for both record-adapter and direct-column tables, and removes its source registration when one exists. Shared, unregistered SQL objects and core/runtime storage remain protected for a dedicated migration. Original reference/import files are not deleted. External SQL references must be resolved first, even when the referencing table has no rows. Selected tables with supported SQL dependencies are removed child-first.

In the Fields browser, **Delete selected** removes the field metadata and reviewed owned records. Resolve existing uses, or review **Clear references** where available. Key fields, indexed/referenced SQL columns, generated columns and protected runtime fields require an explicit migration. The physical SQL column and its data remain until you select the owning table and run **Update schema**. Both the deletion review and the result show this reminder. **Update schema removes the pending column and its data**; it uses the captured SQL column identity rather than guessing from the remaining fields. Other data is retained. A browser whose schema is pending may be unavailable until the update, while Tables and the rest of the menu remain accessible.

### Design workspace

Open **Applications → Design workspace** for the new MAIN maintenance views. Start with Tables, save its definition, then use Setup keys, Add Field, Update schema and Build interface as needed. Related tabs open the new MAIN forms for fields and designs; the same menu provides direct browsers across tables. Screen containers, Browsers and Lookups offer both Edit and a second visual-editor button. Existing menus and screens remain available.

Confirmed Java-only settings carry a small **(Java)** suffix. With Field help enabled, their help begins **Java only —** and describes the Java behavior. Shared properties remain unmarked. See [the Design workspace guide](MAIN_WORKSPACE.md) for the complete navigation and audit boundaries.

The Design workspace landing page opens five task areas: **Tables and fields**, **Browsers and lookups**, **Screens**, **Toolbars and calls**, and **Production views**. Each contains its related catalogs. Search still searches application tasks. The sidebar highlights your current section; expand **Preferences** for Field help and Dark mode.
