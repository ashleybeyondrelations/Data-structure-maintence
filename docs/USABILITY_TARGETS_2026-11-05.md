# Usability and workflow targets

5 November 2026. Companion to the [MAIN and shared-interface design](UX_REVIEW_2026-11-05.md).

**Scope:** this is a findings list and direction of travel. New controls and new workflow features are **future targets, not instructions to implement them in the next pass**. Metadata-only improvements for MAIN are folded into the next design pass below. Small improvements to **existing custom dialogs** are separately marked as candidates for consideration, following the user's later clarification. They are not automatically approved additions. No application code or screen metadata was changed by this review.

## What this review adds

The first review concentrated on information hierarchy, density and navigation. The user supplied the combined module/table example; it was not independently identified in that first review. This follow-up evaluates the work needed to complete a task: decisions, repeated inputs, prerequisites, detours, recovery and confirmation of success.

The earlier 22-catalog walkthrough and full MAIN metadata inventory remain evidence. A targeted live follow-up inspected Tables → AA1001, Add Field → related-table selection → missing parent, Build interface, and Fields → Add record. No field was saved. Build interface unexpectedly started generation immediately rather than opening a review dialog; it failed and rolled back. The metadata revision was unchanged. A temporary review account and its sessions were removed. Browser-control problems interrupted the attempted return from the unsaved field form; **that return path is inconclusive, not an established application defect**.

The evaluation uses established principles concerning meaningful tasks, visible status, consistency, recognition, error prevention and recovery. These are heuristic criteria, not a certification of usability. [Nielsen Norman Group's usability heuristics](https://www.nngroup.com/articles/ten-usability-heuristics/)

Accessibility criteria provide more specific checks: reuse information already provided in the same process, maintain meaningful keyboard focus order, and label inputs clearly. Separate module and table fields are not automatically a WCAG violation; their usability cost and their accessibility compliance must be assessed separately. [W3C: Redundant entry](https://www.w3.org/WAI/WCAG22/Understanding/redundant-entry.html), [Focus order](https://www.w3.org/WAI/WCAG22/Understanding/focus-order.html), [Labels or instructions](https://www.w3.org/WAI/WCAG22/Understanding/labels-or-instructions.html)

## Numbered findings and expected position after the design pass

“Expected addressed” means after the planned change is implemented and checked; nothing is closed merely because it appears in a document. Value is an assessment of likely user benefit, not a measured saving. The baseline is the existing design proposal, including its separately scoped shared-renderer work.

| ID | Problem and evidence | Proposed direction / value | Expected after the planned pass |
| --- | --- | --- | --- |
| U01 | A reference to one table can require choosing its module first, then its table. User-raised; ordinary lookup code requires parent keys and returns only the last component. | One searchable table reference that assigns the existing module/table pair together. **High** value for repeated design work. | **Still active: future capability.** Better grouping/labels do not remove this extra decision. No new control in the next pass. |
| U02 | Add Field cannot complete a child relationship when the immediate parent field is absent. Live: AA1001 → Work Order Stops (MF4051) offers no parent option and instructs Cancel/add/repair first. | Add the missing parent field on the same destination table while preserving the child draft, then return and refresh the mapping. **High** recovery value. | **Implemented:** nested Add parent field preserves the child draft and refreshes its mapping; parent cancellation and actual saves verified in the running app. |
| U03 | Add Field's table picker uses the legacy MASTER lookup: `tabl`, description, Strings, Numerics, Key Length; module and SQL name are absent. Live search includes Stops, Stops Note and Stops Log with little suitability guidance. | Show description, module, table ID and SQL name; include concise relationship context where already supported. **High** identification value. | **Partly addressed** by MAIN lookup metadata. This custom caller currently selects the default lookup, so changing MAIN alone will not update it. Routing it to the new definition is a candidate existing-dialog change. Do not globally hide note/log or legacy records without a separate rule. |
| U04 | Two nearby creation paths have different requirements: Add Field assigns A/N IDs; Fields → Add record opens the full editor with a blank Field ID and more settings. Both were inspected live. | Explain guided creation versus advanced definition. Keep both purposeful and discoverable. **High** reduction in wrong-path starts. | **Metadata guidance included.** Unifying behavior or changing the generic embedded Add label needs additional shared/caller work; remains a future target. |
| U05 | The opening Table tab exposes character set, collation, key segment count and key length alongside description/SQL name, before its Fields list. Live and metadata evidence. | Lead with identity, purpose and fields; move storage tuning/key bookkeeping to a clearly explained advanced group. **Medium/high** reduction in unnecessary decisions. | **Expected addressed by metadata regrouping.** Preserve access and defaults. Do not make controls read-only or change inference merely on the assumption that all are derived. |
| U06 | Save, Setup keys, Add Field, Update schema and Build interface are peer actions, while completing the lifecycle requires knowing their dependencies. Live evidence; saved metadata does not itself prove applied SQL. | Put concise sequence and prerequisites beside the relevant actions. A later live “schema pending” indication could show actual state. **High** error-prevention value. | **Partly addressed:** guidance belongs in metadata now. A computed readiness/status feature remains future shared work; never use a static label to claim schema is current. |
| U07 | Users encounter 22 catalogs and 12 Table tabs; the primary next task is often behind configuration tabs. Earlier walkthrough/inventory. | Five task areas; child lists early; experienced users retain direct catalogs. **High** reduction in navigation decisions. | **Expected addressed** by the proposed MAIN menus and tab order, subject to walkthrough validation. |
| U08 | Child lists repeat known owner IDs, while global lists need that context; raw headings and numeric IDs increase interpretation effort. Earlier walkthrough and live Fields list. | Compact embedded definitions, useful global columns, clearer captions. Related descriptions require G27. **High** scan/selection value. | **Partly addressed by metadata;** related-table display remains dependent on the separately planned shared resolver. |
| U09 | The initial Field form exposes type, SQL type, length, precision, overrides and substring bookkeeping together. Add Field already has conditional dimensions, but the full editor is more demanding. | Explain source type versus explicit SQL override; separate ordinary definition, relationship, presentation and legacy controls. **Medium/high** value. | **Metadata organization/help included.** New conditional UI must wait unless already expressible by the renderer's existing metadata behavior. Preserve Java authoring. |
| U10 | Parent identity and a dependable return path are difficult to scan when drilling into child editors; horizontal scroll can carry into another form. Earlier observed; the follow-up did not complete return validation because browser control timed out. | Show concise owner context and predictable Back behavior; reset record scroll appropriately. **High** orientation value. | **Expected improved** by planned shared navigation work plus metadata headers. Reliable unsaved-draft resumption across arbitrary detours is broader future work. |
| U11 | A new Fields form displays “No record selected” while also showing defaults and “Unsaved changes.” Live follow-up capture. | Distinguish New record, Editing existing record, Saving and Saved in the common status presentation. **Medium** trust/clarity value. | **Still active shared-interface refinement.** This is runtime wording/state, not a metadata-only fix. It can be evaluated with the already planned header work but is not silently included. |
| U12 | MAIN help frequently states that metadata is shared without explaining its effect; crucial choices require inferring terminology. Inventory: 430 of 623 active controls use generic help. | Specific examples, consequences and defaults; essential prerequisites visible inline, optional detail in help. **High** learning value. | **Expected substantially addressed** by metadata help/caption work. This is different from removing all explanatory text. |
| U13 | Studio mode Off coexists with Studio tools for an authorized user. Earlier and follow-up live views. | Explain role permission versus authoring mode consistently. **Medium** expectation value. | **Still active unless the shared-shell wording is explicitly included.** Menu regrouping alone does not fix it. No permission changes proposed. |
| U14 | Duplicate embedded Edit actions and tabs/Add buttons outside the visible area create ambiguity and detours. Earlier walkthrough; duplicate Edit reconfirmed in Fields. | One effective primary action, reachable tabs/actions, concise widths. **High** operation value. | **Expected addressed** by the existing shared-action/layout fixes and metadata density pass. Validate at actual viewport widths. |
| U15 | Build interface uses different interaction patterns: it can generate immediately for missing MASTER definitions, but opens options for existing ones. Source and live AA1001 failure. Its target is not presented first in the immediate path. | Use the existing dialog to explain target IDs and proposed additions before either path proceeds. **High** predictability value. | **Implemented:** first builds and existing interfaces use the same target/options review. Cancel and confirmed generation were verified in the running app. |
| U16 | Build interface on AA1001 fails with a duplicate toolbar business key and displays only “Write failed; see local server log.” Live failure and server traceback. | Fix key identity/allocation; provide a useful operation-specific failure and recovery path. **High: functional blocker**, not just smoothing. | **Fixed in the follow-up:** numeric tool allocation recognizes equivalent legacy/Java key spellings, preserves existing records and emits padded new IDs. Reproduced and verified with isolated SQL fixtures; AA1001 itself was not modified. |

### Already present: avoid inventing new gaps

- Saved mobile variants already retain manual edits and are reused; generation refuses existing alternates. Preservation is **already implemented**, not work that a future pass will resolve.
- Add Field already varies length/precision controls by type and inherits foreign key type/size. Keep and reuse that behavior; the newly identified issue is recovery when prerequisites are missing.
- Embedded creation in the inspected Fields flow already copied the owner module/table and protected them. The new full editor asked for the **field ID**, not for parent module/table again. Do not characterize all child creation as redundant parent entry.
- Add Field and Setup keys already have whole-table pickers in their custom workflows. The future U01 target is to make that interaction available declaratively to ordinary reference fields, not to build the concept from nothing.

## U01: combined reference selection, future design target

Illustrative control: **Table: Bill-to — AR / 2011**. Search by description, SQL name or identifier; module can be an optional narrowing filter. The selected record determines both stored components. Keep the identifying codes visible for disambiguation and expert use.

Prefer a shared presentation/binding capability over a new authoritative composite database field. The existing module/table columns can continue to serve native SQL, relationships and Java. A stored concatenation would create an additional consistency obligation without yet demonstrating a need.

This needs an explicit declared selection contract. Current `erp/field_lookup.py:prepare` requires the preceding key values, and `web/controls.js:applyLookupSelection` verifies them and updates the last key only. Those safeguards are useful for ordinary scoped child lookups. Do not simply remove them globally. A future reference-selection mode would declare which destination fields the selected record may populate and whether the parent scope is fixed or selectable.

Before adopting it, resolve these cases:

1. Assign the mapped components as one pending form change, then refresh dependent lookups/descriptions once. Save still goes through the standard writer and hooks.
2. Do not change protected identity keys on an existing record. Choosing another table reference and creating a table's own new identity are different tasks.
3. If changing a table invalidates a selected field/index/browser, explain the consequence and clear or reselect the dependent value deliberately. Do not silently retain an incompatible child.
4. Keep Cancel harmless; define whether Clear removes all mapped reference parts. Respect scope, authorization, stale metadata and draft state.
5. Support keyboard search/selection and an understandable accessible label. Retain a visible description plus qualified identity where names collide.
6. Author the target, output bindings and relevant behavior through registered metadata usable by GUI and Details. Do not infer pairs merely because two labels say Module/Table, or add a per-screen JSON cover.
7. Do not introduce broad foreign-reference save blocking across existing data. This concerns the selected reference and declared output fields, not a new global data-cleanliness policy.

A wider version could later select a frame, browser or field and populate its full reference. That is a candidate extension of the same semantic operation, not a request to add several custom widgets now.

## U02: proposed exception for the existing Add Field dialog

The user suggested creating the prerequisite before closing the unfinished child. Because Add Field is already a custom dialog, this is eligible for next-pass consideration separately from U01.

Possible flow: **Add parent field → create a field linked to the required immediate-parent table → return to the child draft → refresh the available mappings → select the new field if valid.** Preserve the child's description, selected related table, inherited type/dimensions and pending choices. Canceling parent creation returns to the child unchanged.

The parent is a new **AZ1002 field on the same destination table**, not a new business record in the foreign table. Reuse the existing field-adder and metadata-chain validation. If the parent also needs a missing ancestor, handle or clearly limit nesting without discarding the initial draft. The current dialog uses fixed DOM IDs and local state; nesting it unchanged would risk collisions and incorrect return handling, so scope the existing-dialog state changes explicitly.

If the parent field is saved and the user then cancels the child, the parent remains saved. Explain that boundary rather than pretending the entire nested workflow is one reversible database transaction.

## Metadata-only additions folded into the next MAIN design pass

These refine the proposed metadata work; they do not authorize writing the data during this review.

- Move Table identity/description/SQL name into a concise header and make Fields the first working tab. Place tuning/bookkeeping properties in a clearly named advanced group while retaining access.
- Place Browser/Lookup Columns and Actions before infrequent Java settings. Keep source/binding and target identity first in their child editors.
- Add ordinary static/help content explaining the guided Add Field path versus the full field-definition path. Use precise field labels and examples instead of relying on a generic Add record label to explain both.
- Keep the current owner identifiable through existing header bindings/related descriptions; omit redundant owner columns from context-specific embedded lookup definitions.
- Improve MAIN lookup columns to show the identity a user needs to choose confidently. Audit references to those definitions; do not assume a custom caller using MASTER will automatically follow MAIN.
- Explain Save → schema update → interface generation using ordinary metadata text and action captions. Keep the statement factual and avoid a static “up to date” status.
- Replace generic help with decision guidance: what can be left at its default, what is required, what changes SQL, what affects appearance, and what only Java consumes.

If one of these requires a new control, new binding behavior or a new computed status, stop classifying that portion as metadata-only. Keep it in the future/candidate list for scope review.

## Existing custom surfaces to consider separately

| Existing surface | Current implementation | Candidate refinement / boundary |
| --- | --- | --- |
| Add Field | `web/add_field.js` | U02 parent creation with child draft retained; U03 useful lookup selection; clearer ordinary-versus-related choice. Candidate, not implemented. |
| Setup keys | `web/table_keys.js` | Retain its review-before-create model; improve parent table picker information consistently. Avoid inventing a new wizard. Source reviewed; this follow-up did not run Create fields. |
| Build interface | `web/table_interface.js`, `backend_methods/data_maintenance.py` | U15 consistent review/target summary; U16 defect. No new generation was committed. |
| Browser Clone/Delete review | `web/browser_tools.js` | Reuse its affected-record review and explicit confirmation as a pattern. No new defect asserted from this source inventory; destructive actions were not exercised. |
| Mobile creation | `web/frame_variants.js` | Existing separate-record creation and overwrite guards remain. Its coordinate issue is already tracked in G28; do not add a duplicate preservation task. |
| GUI screen/browser/menu designers | Existing specialized editors | Apply shared visual conventions while keeping their specialist tools. This inventory does not authorize replacement controls or migration of all editors. |

## Functional defect detail: U16

From Tables → AA1001 → Build interface, the UI reported `Write failed; see local server log.` The server failed inserting `azToolbarTool` with duplicate business key `AA-1001-MASTER-1`. Existing metadata includes tool key `AA1001MASTER1 ` linked to `EDITAA1001MAIN`; the generator proposes zero-padded suffixes such as `01`. Text-key comparison versus equivalent native numeric business keys is the likely cause and should be confirmed with an isolated regression fixture before fixing.

The generator uses MASTER as its fixed target when deciding whether to show the existing-interface options. The reviewed request reached its immediate generation path and rolled back on the error. Both new MASTER frame and browser remained absent; the metadata epoch fingerprint stayed unchanged. See [rollback evidence](../validation/ux-review-2026-11-05/workflow-followup/build-interface-rollback.json) and [existing toolbar keys](../validation/ux-review-2026-11-05/workflow-followup/toolbar-keys.json). Do not rerun this against user records to investigate; use an isolated fixture for implementation.

## How to judge improvement

Use representative tasks with both experienced Workflo users and someone learning the metadata tools: create a field; link a foreign child with a missing parent; add a browser column; place a field on a screen; save and return; and understand whether schema work remains. Capture completion, wrong-path starts, repeated information, returns to prerequisites, recovery after cancellation, and requests for help. Count meaningful decisions and rework as well as clicks. Retain necessary review of schema/destructive changes.

No timed user study or formal accessibility audit was performed. Do not publish a usability score or claim compliance from this walkthrough. For each implemented finding, repeat the corresponding task and check the expected result; a moved control alone does not establish that its workflow problem is solved.

## Evidence

[Prior complete review](UX_REVIEW_2026-11-05.md) · [Related-table picker capture](../validation/ux-review-2026-11-05/workflow-followup/table-picker.jpg) · [Missing-parent capture](../validation/ux-review-2026-11-05/workflow-followup/missing-parent.jpg) · [Ordinary create-field capture](../validation/ux-review-2026-11-05/workflow-followup/ordinary-create-field.jpg) · [Build failure capture](../validation/ux-review-2026-11-05/workflow-followup/build-interface-failure.jpg) · [Cleanup and unchanged metadata](../validation/ux-review-2026-11-05/workflow-followup/cleanup.json).


## Current implementation checkpoint

The findings above retain their original review status. Subsequent work implemented MAIN's five-area navigation and 22 metadata editor/list refinements, the shared visual regions, G27 related display columns, and G28 mobile pinning/initial generation. These changes do not imply that every future usability target is complete.

Recommended next slice: reproduce and fix U16, the AA1001 Build interface duplicate toolbar-key failure, then walk through Table → Setup keys/Add Field → Update schema → Build interface → create/reopen data using MAIN. Validate the existing workflow before adding further capabilities. U02 add-parent recovery and U15 consistent Build interface review remain candidate improvements to existing custom dialogs. U01 composite selectors and other new controls remain future targets requiring separate scope.


## Authoring recovery implementation checkpoint

U02, U15 and U16 are implemented following separate user authorization. The earlier defect evidence remains historical. No new tables, metadata fields, class records or Java changes were required for these features. The existing Add Field dialog and call handler serve nested parents; standard validation still requires a complete mapping. Build interface uses its existing review dialog on both entry paths and checks its preview token before transactional generation. Evidence: `validation/authoring-recovery/`.

The next usability work is a complete MAIN lifecycle walkthrough and remaining identification/context issues such as U03's legacy table picker. Composite reference controls and wider workflow features remain future targets rather than automatic additions.
