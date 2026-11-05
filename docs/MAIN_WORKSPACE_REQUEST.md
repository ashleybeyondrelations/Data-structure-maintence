# Design workspace: original request and review brief

This preserves the requested outcome separately from the implementation report. Use it to compare the app with the request and refine the prompt. The implementation and audit are described in [MAIN_WORKSPACE.md](MAIN_WORKSPACE.md).

## User requests, in order

> We have at least enough function built in to start evaluating interface and user experience so this next goal shouldn't require much code. The current menus are full of stuff we didn't actually need for the lifecycle of table creation, browser and lookup views, screen design, and buttons to support all of these. Using our standard data controls you should be able to create new views for everything associated with the data to ui lifecycle in one menu item. I'd like to call these "MAIN" records; where needed you can append a identifing letters; like the header could be mainhd; a frame with a lookup mainlu. I want these new screens to function as elements used in the complete design and edition of fields needed to maintain our designs and Java designs. They do not have to have any elements that the bdk needed. I want the layouts built to be clean and concise; logically grouped with a focus on ease of use. Does that sound like something that can be done within the framework of our existing screen renderers and call design that is solely pulled from data?

> I want to leave the old screens in place where possible; and use only new screens for the entire lifecycle of field to screen. Lookups and browser should contain useful information for the user in maintaining this data. Go ahead and make a new menu item in the top level group for this. Can you validate to see any gaps first? I don't want to grant your response, but it should be complete; we've been managing the screen lifecycle through this data for years so I didn't expect many gaps if any; but a thorough check is wise

> Also include fields for browserall from Java in your designs

> For the screen, browser and lookup you can include a second button for the visual editor on the browser to access those as well (user preference)

> Is there a way to visually flag the ones that are Java only? Color maybe? I don't want to make it too busy or as a feature to renderer we haven't built yet; but would be useful to have a way to distinguish... Maybe hover text?

The quotations retain the original wording, including transcription and spelling ambiguities. The checklist below is an interpretation for review, not a replacement for those requests.

## Intended outcome

Create a coherent, data-defined authoring area for the complete lifecycle from dictionary/table fields to working screens, browser and lookup views, and the buttons and calls that support them. The primary goal is interface and user-experience evaluation, using the existing framework rather than a substantial new custom editor implementation.

### Scope and preservation

- Add one entry in the top-level application group for this authoring area.
- Leave the old screens and navigation in place where possible.
- Build new maintenance screens for the entire field-to-screen lifecycle.
- Use MAIN identities, adding identifying suffixes for supporting headers, frames and lookups as needed. MAINHD and MAINLU were examples, not an exhaustive naming scheme.
- Maintain the underlying data needed for both web designs and Java designs.
- Do not carry forward BDK-specific controls merely because the BDK had them.
- Audit the existing renderers, relationships and calls for gaps before building; report limitations accurately.

### Layout and usability

- Keep layouts clean, concise and logically grouped by function.
- Prioritize ease of use over reproducing old editor layouts.
- Give browsers and lookups useful maintenance information, rather than identifiers alone.
- Make the lifecycle navigable through the new screens and standard data controls.
- Reuse the existing metadata-driven renderers and call architecture wherever possible.

### Java coverage and visual editing

- Include metadata properties used by Java browserAll, alongside the properties needed by generators and Java screens.
- On the Screen, Browser and Lookup maintenance browsers, provide a second button opening the selected record in its visual editor.
- Keep the form-based editing option available so users can choose their preferred approach.
- Distinguish Java-only properties without making the interface busy or requiring a new renderer feature. Color and hover text were suggestions; the request did not mandate a particular color.

## Implementation choices to evaluate

These were implementation decisions, not names or exact layouts prescribed by the user:

- The top-level entry is named **Design workspace**.
- The workspace contains 22 maintenance views, with related lists providing a table-centered path.
- Property groups use MAIN01, MAIN02, etc.; related-list frames use MAINL1, MAINL2, etc.; additional browserAll properties use MAINBA.
- Confirmed Java-only controls use a small **(Java)** label suffix and existing hover help beginning **Java only —**. No new color convention was added.
- Shared lookup routing was extended to honor an explicitly declared ordinary editor, so MAIN lookups can open MAIN forms without changing global editor defaults.
- Clean saved forms renew call contexts after metadata changes; form calls show their returned messages in the existing status area.
- Existing visual-editor implementations and their original GUI/Details switcher remain available. This is a review point against the request to use new screens throughout the lifecycle.
- Supporting catalogs such as modules, field types, fonts, colors, sites and security groups retain their established lookup/editor definitions. Review whether any should also receive new MAIN views.
- Java-only classification is conservative: confirmed cases are marked; an unmarked property is not proof that both runtimes implement it.

## Review questions

1. Can a user complete table/field creation, schema update, browser/lookup design, screen design and button/call wiring without relying on the older maintenance screens?
2. Are any required properties missing, including properties consumed by browserAll or the Java generators/screens?
3. Which exposed controls are unnecessary BDK carryovers or operational details that should be removed, moved or made read-only?
4. Are related lists, parent context, Add/Edit actions, Save behavior and return navigation understandable?
5. Do browser and lookup columns help users identify, compare and maintain records?
6. Are the grouping, labels, spacing, tab count and preferred form dimensions concise enough?
7. Do the second visual-editor buttons open the selected record, and is the choice between form and visual editing clear?
8. Are Java-only markers and hover explanations useful without adding visual clutter?
9. Should the preserved visual-editor Details switcher and supporting catalogs be brought into the new MAIN path?

## Output and evidence for comparison

The first implementation was committed as **4719086**. It reports 22 validated forms, 19 validated child-list relationships and exposure of all 128 metadata properties directly traced in browserAll. Static tracing does not prove exhaustive dynamic or reflective Java access.

- [Implementation, navigation and known boundaries](MAIN_WORKSPACE.md)
- [Validation notes](VALIDATION.md)
- [New metadata checkpoint](../outputs/main-workspace-data.json)
- [Direct browserAll coverage](../validation/browserall-main-coverage.json)
- [Full lifecycle walkthrough log](../validation/main-workspace-ui.log)
- [Java-only label and hover screenshot](../validation/main-workspace/java-only-help.png)

This document records the request for review. It does not authorize further screen, metadata, schema or Java changes based on review findings; those changes should follow the next agreed refinement.
