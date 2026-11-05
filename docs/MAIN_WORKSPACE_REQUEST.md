# Design workspace: original request and review brief

**Historical request and review record.** This preserves the original wording and the interpretation used for the first MAIN pass. It is not the current backlog or a statement that every proposal below remains unfinished. The [project charter](PROJECT_CHARTER.md) now governs scope and design standards; [DEVELOPMENT.md](DEVELOPMENT.md) holds the current work list; [MAIN_WORKSPACE.md](MAIN_WORKSPACE.md) describes the implemented workspace.

The later scope clarification explicitly retains multiple authoring paths. MAIN serves Workflo-familiar maintainers and data-savvy designers, while GUI/Details remains a separate path to improve. Supporting older paths is intentional, so their presence alone is not a defect against the original “new screens throughout” wording. The immediate milestone is BDK replacement with near drop-in Java output as a target; current emission remains feasibility-level. New-table creation is implemented, bounded widening exists, and physical field renames/integer-to-decimal conversion remain capability work. Future release packaging and tracked-issue integration are outside this milestone.

## User requests, in order

> We have at least enough function built in to start evaluating interface and user experience so this next goal shouldn't require much code. The current menus are full of stuff we didn't actually need for the lifecycle of table creation, browser and lookup views, screen design, and buttons to support all of these. Using our standard data controls you should be able to create new views for everything associated with the data to ui lifecycle in one menu item. I'd like to call these "MAIN" records; where needed you can append a identifing letters; like the header could be mainhd; a frame with a lookup mainlu. I want these new screens to function as elements used in the complete design and edition of fields needed to maintain our designs and Java designs. They do not have to have any elements that the bdk needed. I want the layouts built to be clean and concise; logically grouped with a focus on ease of use. Does that sound like something that can be done within the framework of our existing screen renderers and call design that is solely pulled from data?

> I want to leave the old screens in place where possible; and use only new screens for the entire lifecycle of field to screen. Lookups and browser should contain useful information for the user in maintaining this data. Go ahead and make a new menu item in the top level group for this. Can you validate to see any gaps first? I don't want to grant your response, but it should be complete; we've been managing the screen lifecycle through this data for years so I didn't expect many gaps if any; but a thorough check is wise

> Also include fields for browserall from Java in your designs

> For the screen, browser and lookup you can include a second button for the visual editor on the browser to access those as well (user preference)

> Is there a way to visually flag the ones that are Java only? Color maybe? I don't want to make it too busy or as a feature to renderer we haven't built yet; but would be useful to have a way to distinguish... Maybe hover text?

> Take a pass at both design within that main section for guiding a user and sidebar/header interface with user experience in mind. I don't hate it's balance, but it's a bit busy and too easy to get lost in general

The quotations retain the original wording, including transcription and spelling ambiguities. The checklist below is an interpretation for review, not a replacement for those requests.

## Original intended outcome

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

### Guidance, sidebar and header

- Help users understand where to start and how to move through the table-to-screen lifecycle, while allowing them to go directly to a particular maintenance task.
- Organize the MAIN section by meaningful tasks so users can find related tools without knowing the underlying metadata tables first.
- Make the sidebar and header less busy and help users recognize their current location and how to return to the surrounding workspace.
- Preserve the general visual balance the user already likes; refine the existing interface rather than replace its visual identity.
- Keep Field help and Dark mode together and accessible, and maintain their independent settings. Existing navigation, search, screen editing and visual-editor entry points must remain usable.
- Use existing metadata and common rendering mechanisms for workspace-specific guidance and groupings where practical.

### Java coverage and visual editing

- Include metadata properties used by Java browserAll, alongside the properties needed by generators and Java screens.
- On the Screen, Browser and Lookup maintenance browsers, provide a second button opening the selected record in its visual editor.
- Keep the form-based editing option available so users can choose their preferred approach.
- Distinguish Java-only properties without making the interface busy or requiring a new renderer feature. Color and hover text were suggestions; the request did not mandate a particular color.

## Initial implementation choices recorded for evaluation

These were implementation decisions, not names or exact layouts prescribed by the user:

- The top-level entry is named **Design workspace**.
- The workspace contains 22 maintenance views, with related lists providing a table-centered path.
- Property groups use MAIN01, MAIN02, etc.; related-list frames use MAINL1, MAINL2, etc.; additional browserAll properties use MAINBA.
- Confirmed Java-only controls use a small **(Java)** label suffix and existing hover help beginning **Java only —**. No new color convention was added.
- Shared lookup routing was extended to honor an explicitly declared ordinary editor, so MAIN lookups can open MAIN forms without changing global editor defaults.
- Clean saved forms renew call contexts after metadata changes; form calls show their returned messages in the existing status area.
- Existing visual-editor implementations and their original GUI/Details switcher remain available. This is a review point against the request to use new screens throughout the lifecycle.
- Supporting catalogs such as modules, field types, fonts, colors, sites and security groups retain their established lookup/editor definitions. Review whether any should also receive new MAIN views.
- The MAIN landing page has an **A place to start** guide and five catalog sections: Tables and fields; Browsers and lookups; Screens; Toolbars and calls; and Production browsers. These are menu-page sections, not additional sidebar groups.
- Field help and Dark mode are together under the sidebar's **Preferences** disclosure. The sidebar highlights the current top-level section; the header shows the originating section while browsing records and the duplicate record-card title is hidden in run mode.
- The landing-page description, steps, links and section membership are stored in existing menu parameters. The shared menu renderer displays only links to available page items; search retains the existing cross-menu behavior.
- These were design choices at the initial review, not requirements that the exact grouping, copy, disclosure or layout remain unchanged.
- Java-only classification is conservative: confirmed cases are marked; an unmarked property is not proof that both runtimes implement it.

## Original review questions

1. Can a user complete table/field creation, schema update, browser/lookup design, screen design and button/call wiring without relying on the older maintenance screens?
2. Are any required properties missing, including properties consumed by browserAll or the Java generators/screens?
3. Which exposed controls are unnecessary BDK carryovers or operational details that should be removed, moved or made read-only?
4. Are related lists, parent context, Add/Edit actions, Save behavior and return navigation understandable?
5. Do browser and lookup columns help users identify, compare and maintain records?
6. Are the grouping, labels, spacing, tab count and preferred form dimensions concise enough?
7. Do the second visual-editor buttons open the selected record, and is the choice between form and visual editing clear?
8. Are Java-only markers and hover explanations useful without adding visual clutter?
9. Should the preserved visual-editor Details switcher and supporting catalogs be brought into the new MAIN path?
10. Does the starting guidance make the lifecycle and the next useful action clear, both for a first-time user and someone returning to a specific task?
11. Do the five MAIN catalog sections make the options easier to scan? Are any items misplaced, duplicated in a confusing way, or missing useful context?
12. Can users tell where they are and return to the workspace from browsers, records, nested lookups and editors? Does the sidebar highlight remain meaningful when searching across menus?
13. Does grouping Field help and Dark mode under Preferences reduce clutter without making either setting hard to discover or use?
14. Does the header add useful location and account context without repeating the page title or implying a connection status it cannot verify?
15. Does the layout remain readable and navigable on desktop and phone, including keyboard access, search, dialogs, dark mode and long labels?

## Output and evidence for comparison

The first implementation was committed as **4719086**. It reports 22 validated forms, 19 validated child-list relationships and exposure of all 128 metadata properties directly traced in browserAll. Static tracing does not prove exhaustive dynamic or reflective Java access. The subsequent guidance and navigation pass was committed as **0b5c23d**; its checks cover sign-in, grouped menus, search, preference switches and a browser return path at desktop and phone widths. These checks establish the tested flows, not a complete usability study.

- [Implementation, navigation and known boundaries](MAIN_WORKSPACE.md)
- [Validation notes](VALIDATION.md)
- [New metadata checkpoint](../outputs/main-workspace-data.json)
- [Direct browserAll coverage](../validation/browserall-main-coverage.json)
- [Full lifecycle walkthrough log](../validation/main-workspace-ui.log)
- [Java-only label and hover screenshot](../validation/main-workspace/java-only-help.png)
- [Desktop workspace capture](../validation/workspace-ux-1440.png)
- [Phone workspace capture](../validation/workspace-ux-390.png)
- [Workspace navigation checks](../validation/workspace-ux-tests.log)

The original request and questions remain evidence for comparison. Later agreed scope and implementation statuses are maintained in the charter and current work list rather than inferred from these historical questions.

## Review refinements agreed on 5 November 2026

- Evaluate the actual property editors as well as catalogs, and make browser/lookup summaries useful for the setup task.
- Prefer shared renderer improvements and ordinary editable metadata. An overlay is an exception to discuss for a specific benefit, not a blanket prohibition or a default workaround.
- Visually distinguish navigation, location/context, actions and displayed/edited content. Use stable regions so users can orient themselves without reading every section again.
- Inventory current screen patterns and reuse them to produce a unified interface across menus, browsers, forms, lookups and visual editors. Preserve task-specific layouts.
- Use Java as guidance for familiar actions and workflows, not a direct visual comparator; retain a fresh web identity.
- Scope related-table columns for browsers/lookups and mobile pinned-field stacking (label above, description below).
- Improve first-generation mobile layouts as editable metadata. Existing mobile screens already retain their manual edits and are selected at runtime; generation refuses an existing alternate. Do not add speculative replacement/merge behavior.

The [design review and proposed groupings](UX_REVIEW_2026-11-05.md) preserves the findings, priorities, shared-code boundaries, screenshots and validation limits from that review. MAIN regrouping, shared regions, related columns and mobile refinements were implemented afterward; use the current work list for their status.

## Task-effort follow-up and scope boundary

The follow-up asked for guidance that challenges unnecessary choices and detours, using a single module/table selector as the example. At that time, new controls were future targets and improvements to existing custom dialogs required their own scope. Add Field parent recovery, consistent Build interface review and the numeric toolbar-key fix were subsequently authorized and implemented. Combined reference selection remains a separate future target. This historical review does not turn the remaining ideas into automatic implementation instructions.

The [numbered findings and scope comparison](USABILITY_TARGETS_2026-11-05.md) preserve this distinction, the provenance of the user-raised combined selector, the targeted live walkthrough, and an independently discovered Build interface defect.
