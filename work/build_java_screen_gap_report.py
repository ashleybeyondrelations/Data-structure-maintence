import json,hashlib
from pathlib import Path
ROOT=Path.cwd();OUT=ROOT/'outputs';inventory=json.loads((OUT/'java-screen-gap-inventory.json').read_text())
generators=Path('/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/current-generators')
gaps=[]
def gap(id,area,status,priority,java,current,metadata,impact,acceptance,evidence):
 gaps.append(dict(id=id,area=area,status=status,priority=priority,java=java,current=current,metadata=metadata,impact=impact,acceptance=acceptance,evidence=evidence))
gap('G01','Container/header/tab composition','partial','P0',
 'AZ1039 owns the frame and header; AZ1439 owns tab content and attachment modes. Java retains each component as a distinct container.',
 'Explicit real containers, header and selected tab work, but the renderer concatenates their form rows and omits most tab/container flags. Frame draft saving first resolves the container ID through the content-screen definition API.',
 'AZ1039, AZ1439, AZ1033; present',
 '288 containers have no same-named AZ1033 content screen; their draft-save path can fail before resolving the frame. Three declared tab content references are missing.',
 'Compile and save by container identity; render persistent header and tab regions separately; never require a same-named content screen.',
 ['AZJFRM2A.BBR:1230-2675','erp/frames.py:definition','web/frames.js:screenModel','server.py:/api/draft'])
gap('G02','Desktop frame sizing and chrome','missing','P1',
 'Frame dimensions, tab-control bounds/margins, maximization, close policy, navigation, record controls and status region come from metadata.',
 'One generic web card/page with fixed application chrome; configured frame sizes and tab-control bounds are not interpreted.',
 'AZ1039 N020-N047 and other frame flags; present',
 '1,264 of 1,427 declared frames have configured width and height.',
 'Apply preferred/minimum desktop frame and content-region sizes with scrolling; preserve web navigation without copying OS-specific window-manager behavior.',
 ['AZJFRM2A.BBR:1145-1470','AZJFRM2A.BBR:2800-3200','work/java-reference/view_BrFrame.java:reflectDefaultMaximizationPreference'])
gap('G03','Panel hierarchy and layout groups','missing','P1',
 'GroupLayout organizes horizontal/vertical panes; fields live inside positioned panels with borders, margins and scroll behavior.',
 'AZ1633 objects are returned only as legacyContainers id/label/geometry. web/app.js does not instantiate them.',
 'AZ1633; present',
 '8,965 connected object records include 2,605 vertical-pane flags and 2,658 horizontal-pane flags; flags can overlap.',
 'Build a frame -> header/tabs -> panels -> objects layout tree, preserving pane membership and sizing rules.',
 ['AZJFRM2A.BBR:BUILD_PANELS','AZJFRM2C.BBR:READ_PANEL_PLACEMENT','erp/metadata.py:definition','web/app.js:render'])
gap('G04','Independent label/input/description placement','missing','P1',
 'Input, label and related description have independent coordinates, pinning, offsets, sizes and parent panels. Font metrics convert source geometry.',
 'Only input x/y drive sorting. Rows default to two equal columns and adjacent singleton rows are compacted. Labels are above fields and descriptions below.',
 'AZ1333 N001-N008, tweaks and pinning flags; present',
 '25,050 connected fields have label X values; 4,596 have description coordinates. These positions are currently discarded.',
 'Desktop compatibility layout preserves source row/column gaps and pinning. Disable automatic two-column packing in that profile; do not rewrite source coordinates.',
 ['AZJFRM2C.BBR:8000-8370','erp/metadata.py:definition rows/compact','web/app.js:render'])
gap('G05','Fonts, sizing, masks and alignment','partial','P1',
 'Separate label/data/description font face, style, size, color and attributes; component widths and numeric alignment depend on type and font metrics.',
 'Generic CSS styles, field maximum length and password masking. mask/displayLength are retained but not rendered as Java format masks or source widths.',
 'AZ1333 A050-A063, A067 and numeric geometry; AZ1002 format data; present',
 '10,917 connected fields have data font sizes; 11,251 have label font/color overrides.',
 'Honor configured typography, preferred field width, numeric alignment and mask semantics; compare layout at a documented reference font/DPI.',
 ['AZJAVA46.BBR:1000-3070','AZJFRM2C.BBR:STANDARD','web/app.js:render'])
gap('G06','Control-specific widgets','partial','P1',
 'Separate generators implement INPUTE, INPUTN, INPUTB, INPUTD, INPUTX, LISTBN, RADIOB, CHECKB, STATIC, ACTION and notes-oriented controls.',
 'DOM selection mostly uses Boolean type, maximum length and native choices. This is not a control-type dispatcher. Radio controls may become checkboxes; legacy list controls do not get their list semantics; dates remain legacy text/numbers.',
 'AZ1333 A030, AZ1002, AZ1069 and Java field overrides; present',
 'Connected non-ignored controls: 702 radio, 676 list, 862 date, 165 date-time, 847 text-area, 1,383 static, 67 action controls.',
 'Use a typed control registry; unsupported types produce explicit diagnostics instead of silently becoming generic editable text fields.',
 ['AZJFRM1C.BBR:SCAN_SCREEN','AZJFRM04.BBR:INPUTB/RADIOB/LISTBN','AZJFRM4C.BBR:INPUTX','web/app.js:render'])
gap('G07','Relations and lookup behavior','partial','P0',
 'Lookup/read behavior observes parent key components, descriptions, lookup filters, lookup-on-empty and key/bean context.',
 'The ... lookup, basic composite keys, related hydration and descriptions work. Aliases/multiple records of one table and Java lookup-specific behavior remain incomplete.',
 'AZ1002 A020-A023; AZ1333 related-read and lookup fields; present',
 '9,297 connected fields declare related tables. A letters-only module regex drops 2,029 configured M1-M6 relationships despite valid dictionary IDs.',
 'Accept dictionary-valid module IDs, including M1-M6; preserve composite key components; test parent changes, empty relations, aliases and filtered lookups.',
 ['AZJFRM30.BBR:RELATED_READ','AZJFRM4B.BBR:lookup actions','erp/metadata.py:definition/lookup','erp/frames.py:run'])
gap('G08','Embedded child browsers and detail records','missing','P1',
 'AZ1633 scroll objects embed lookup/browser components with parent filters, selection, refresh, double-click and child add/edit/insert/delete actions.',
 'Standalone browser tables exist, but content-frame scroll objects are not rendered or connected to frame record context.',
 'AZ1633 Scroll and target/index fields; AZ1439/AZ1339; present',
 '439 connected objects are flagged Scroll. Site Options already contains an embedded scroll panel in generated Java.',
 'Reuse the shared browser component inside panels with verified parent-key filtering and child toolbar/return refresh; never load unrestricted children.',
 ['AZJFRM1C.BBR:SCROLL_OBJECT','AZJFRM30.BBR:1840-1950','AZJFRM4C.BBR:0720-0940','work/java-reference/editAA9001MASTER.java:394'])
gap('G09','Frame/tab buttons and standard commands','partial','P1',
 'AZ1339 and standard controls generate navigation, record commands and custom actions with conditions and target context.',
 'Browser AZ1312 toolbars work. Some direct frame action targets are exposed by frames.definition, but there is no general frame-button renderer/dispatcher for AZ1339.',
 'AZ1339, AZ1063, AZ1042/AZ1342 and existing direct screen links; present',
 '42,422 connected button/control records, including repeated standard controls; not 42,422 distinct business operations.',
 'Render metadata-defined frame/tab button regions and route through one authorized action dispatcher; retain explicit unavailable-action explanations.',
 ['AZJFRM2B.BBR','AZJFRM4B.BBR:SCAN_BUTTONS','erp/screen_links.py:container_actions','web/app.js:render'])
gap('G10','Visibility, enable/disable features and tab gates','partial','P0',
 'Show, enable and disable features are separate; tab view/edit checks and record/key state affect controls. A048 is used for visibility despite its dictionary label.',
 'Small visibility expression subset is supported. Feature-tagged fields and tabs are hidden unconditionally; separate A054/A059 enabling and disabling behavior is not applied.',
 'AZ1333 A048/A054/A059/A064; AZ1439 A020; present',
 '1,426 connected fields and 406 connected tabs carry show/enable feature tags.',
 'Evaluate current feature state and exact Java precedence; enforce visible/editable state on the server before writes or actions.',
 ['AZJFRM2C.BBR:1298-1378','AZJFRM2A.BBR:2575-2675','AZJFRM30.BBR:MANAGE_FOCUS/GET_ENABLED','erp/frames.py:run'])
gap('G11','Default assignment and dependency order','partial','P1',
 'Defaults run within repaint/active-panel semantics, honor overwrite/empty rules and can call Java helper behavior.',
 'Literal/session/bean expression subset, force/empty rules and bounded re-evaluation exist. General Java methods, dates and many expression forms have no adapter.',
 'AZ1333 A025/A045 and N057; present',
 '2,480 connected fields contain Java defaults. Existing defaults should not be reported as wholly absent.',
 'Port common expressions declaratively; preserve default timing and overwrite semantics; report unsupported calls and dependency cycles.',
 ['AZJAVA46.BBR:JF_JAVA_DEFAULT','AZJFRM30.BBR:SET_DEFAULT','erp/expressions.py','erp/frames.py:run','test_frames.py'])
gap('G12','Focus events and repaint scheduling','partial','P1',
 'Focus gain/loss invokes before/after hooks, lookup-on-empty, numeric conversion, related reads, validation and configured repaint behavior.',
 'Client handles input/change and panel repaint, but does not dispatch Java focus hooks or preserve Java focus flow/order semantics.',
 'AZ1333 A043/A044/A065/A066; N038/N047/N070; present',
 '95 focus-gained and 495 focus-lost hook assignments in connected non-ignored fields.',
 'Define an explicit event pipeline and focus order; use supported adapters, preserve in-progress input during repaint and avoid recursive event storms.',
 ['AZJFRM4C.BBR:0650-0655','AZJAVA46.BBR:0300-0310','AZJFRM30.BBR:MANAGE_FOCUS','web/app.js:generatedForm change/input'])
gap('G13','Input validation and business formatting','partial','P0',
 'Typed controls, formatting, bean validation and screen actions collaborate before persistence, including related keys and business rules.',
 'Maximum text length and generic input types exist. Native metadata CRUD validates SQL types/nullability/constraints; ordinary ERP drafts do not implement the Java validation/business-rule path.',
 'AZ1002, AZ1333, bean rules and Java helpers; data plus code adapters needed',
 'A valid-looking rendered form is not evidence its entered values meet Java ERP rules.',
 'Add server-side typed/required/related-key and business validation, with field errors and identical rules across all save/action paths.',
 ['AZJFRM4C.BBR:INPUTN/INPUTD','AZJFRM4B.BBR:SAVE_RECORD','erp/native.py:coerce/save','server.py:/api/draft'])
gap('G14','Frame/tab/field authorization','partial','P0',
 'Java checks frame group/security, tab view/edit access, action rights and editable state derived from record keys.',
 'Session, menu/browser/table/screen access and studio policy exist. Full Java frame A039, tab View/Edit and field/action authorization semantics are not implemented; run accepts submitted nonsensitive fields regardless of all UI disabled states.',
 'AZ1039 A039; AZ1439 tab rights; permission data and Java security adapters',
 'Required before real ERP writes; native SQL CRUD permissions do not establish general Java screen authorization parity.',
 'Central server policy must authorize frame open, tab view/edit, field changes and commands; UI flags mirror server decisions.',
 ['AZJFRM2A.BBR:1035/2575/2645','AZJFRM30.BBR:GET_ENABLED','erp/navigation.py:require_screen','erp/frames.py:run allowed/submitted'])
gap('G15','ERP persistence and create/copy/delete lifecycle','partial','P0',
 'Java saves real beans, executes before/after save logic, trace, confirmations, close behavior and parent/child record operations.',
 'Ordinary ERP forms save personal drafts. Real CRUD currently exists for adopted native metadata tables such as AZ1790; clone/copy and view-only toolbar actions remain guarded.',
 'Existing table/key metadata, frame flags and hooks; transactional persistence/business adapters needed',
 'Current ERP form interaction is a preview, not equivalent to Java editing. Draft container identity also needs G01 correction.',
 'Implement authorized transactions, correct single/multipart C5 rules, create/copy distinction, child operations, conflict handling and before/after hooks.',
 ['AZJFRM4B.BBR:ADD_RECORD/SAVE_RECORD/DELETE_RECORD','web/app.js:generatedForm submit','server.py:/api/draft','erp/native.py:save'])
gap('G16','Record navigation, dirty state and close policy','partial','P1',
 'Java provides next/previous/first/last, add/save/cancel/delete, dirty checks, confirmation and configurable close-on-save/cancel.',
 'Client instances track dirty state and cached values; generic Clear and Save test draft are present. No complete generated record navigation, undo/cancel or leave-with-unsaved-work policy.',
 'AZ1039 flags, AZ1339/AZ1063 commands; present',
 'Changing tabs is supported, but a Java-like record session and command lifecycle is incomplete.',
 'Test record traversal, unsaved navigation, cancellation, failed save, successful save/close and browser refresh as one session model.',
 ['AZJFRM2A.BBR:ToolBar layout','AZJFRM4B.BBR:SAVE_RECORD/EXIT','web/frames.js:FrameInstance','web/app.js:clear/back actions'])
gap('G17','Attachments, inline notes, images and drawing objects','missing','P2',
 'Attachment tabs and notes controls have special bindings; screen objects include images, lines, boxes and other non-field content.',
 'No attachment-tab implementation or AZ1633 graphics renderer. Large strings may become textareas, but this does not implement Java notes binding or attachment behavior.',
 'AZ1439 N001; AZ1333 N068; AZ1633 object flags; existing Java notes/application trace model',
 '254 line flags and 15 box flags in connected objects; notes imported from workflo remain in raw payloads, not an inline notes editor.',
 'Bind inline notes to application text storage and attachments to attachment services; preserve application-wide trace instead of restoring obsolete note/trace tables.',
 ['AZJFRM2A.BBR:2600-2620','AZJAVA46.BBR:0165/0255/0375','AZJFRM2C.BBR:graphics','erp/frames.py:definition'])
gap('G18','Custom code, lifecycle hooks and action adapters','missing','P1',
 'Generated screens call registered Java methods/actions at initialization, focus, save, delete and custom button stages.',
 'Arbitrary Java is not executed. Portable expression subset and a few launch adapters exist; general lifecycle actions and code overrides are not dispatched.',
 'AZ1033 lifecycle fields, AZ1339, AZ1433, AZ1533 and Java helper code; implementation adapters required',
 'Some behavior is code, not recoverable from coordinates or field definitions alone.',
 'Inventory utilized methods and implement named adapters with explicit capabilities; unsupported behavior must be visible and cannot imply successful processing.',
 ['AZJFRM4B.BBR:2720/2890','AZJFRM4C.BBR:BEFORE_ROUTINE/AFTER_ROUTINE','AZJCALLS.BBR calls','erp/expressions.py:Unsupported'])
gap('G19','Shared query behavior for lookups/detail/production browsers','partial','P1',
 'Browser/index definitions, parent context and production query fragments determine record sets and ordering.',
 'Shared browser controls and production launches exist, but many SQL filters/joins/order clauses are guarded; generic lookup does not reproduce the Java index/filter engine.',
 'AZ1018/AZ1004/AZ1005/AZ1318, AZ1633 and MF4317; present but needs query adapters and any referenced missing tables',
 'The imported dump has 1,245 production definitions with query expressions. Embedded child browsers need the same query service.',
 'Compile metadata-bound, parameterized queries against canonical SQL names with converted keys; do not silently drop parent filters or execute arbitrary Java.',
 ['work/java-reference/browserAll.java:setupIndex','work/java-reference/handcode_SCREEN_CODE.java:launchBrowser','erp/metadata.py:lookup','erp/production.py'])
gap('G20','Metadata authoring and regeneration','partial','P1',
 'Layout, controls, tabs and actions derive from the dictionary and related application metadata, then regenerate.',
 'Runtime definition caches and direct targets are metadata-driven. layout_overrides is an uncataloged helper sidecar and its generic row/column model cannot express Java panel geometry.',
 'Reuse AZ1039/AZ1439/AZ1033/AZ1333/AZ1633/AZ1339; catalog extensions when genuinely needed',
 'Do not create bespoke screen components or another permanent layout/config table outside the metadata backend.',
 'Persist edits in existing metadata or explicitly registered extensions; retain provenance, invalidate caches and regenerate without hand-maintained screen code.',
 ['erp/metadata.py:definition','server.py:/api/layout','outputs/native-table-adoption-status.json','outputs/native-table-metadata-gap-analysis.txt'])
gap('G21','Diagnostics and trustworthy capability reporting','partial','P0',
 'A generated Java component has a specific control implementation and associated behaviors; the generator may also contain historical special cases.',
 'Unsupported defaults/conditions/relations report warnings, but unsupported widget semantics, ignored layout and focus hooks can silently fall back or disappear.',
 'Existing dictionary/control metadata; capability reporting can be derived',
 'Current screenshots and warning counts overstate behavioral parity if silent fallbacks are counted as supported.',
 'Publish per-frame layout/control/event/query capabilities and unresolved dependencies; make critical unsupported behavior explicit.',
 ['erp/frames.py:warn/run','erp/metadata.py:hooksPresent/legacyContainers','web/app.js:render/status'])
gap('G22','Transient forms and sensitive fields','partial','P1',
 'Some forms are ephemeral input objects; password/secret fields and their operations need dedicated semantics.',
 'MF4999 is correctly treated as transient; sensitive fields are masked/excluded from draft saves. This is not a full credential-edit or transient action submission workflow.',
 'Existing transient policy and explicit control/action metadata',
 'Do not create physical tables for transient UI objects or weaken secret-handling rules merely to mimic a Java text field.',
 'Run transient forms through typed action payloads; implement credential changes through dedicated write-only operations with explicit permission checks.',
 ['erp/migration_policy.py:TRANSIENT_OBJECTS','erp/metadata.py:sensitive','erp/frames.py:allowed','server.py:/api/draft'])

source_files=list(generators.glob('AZJFRM*.BBR'))+[generators/n for n in ['AZJAVA45.BBR','AZJAVA46.BBR','AZJAVA51.BBR']]
source_files += [ROOT/'work/java-reference'/n for n in ['editAA9001MASTER.java','view_BrFrame.java','browserAll.java','handcode_SCREEN_CODE.java','EditPanels.java']]
source_files += [ROOT/'outputs/prototype'/n for n in ['erp/metadata.py','erp/frames.py','erp/expressions.py','erp/native.py','erp/screen_links.py','erp/navigation.py','erp/production.py','server.py','web/app.js','web/frames.js','web/style.css']]
manifest=[{'path':str(p),'sha256':hashlib.sha256(p.read_bytes()).hexdigest()} for p in source_files]
report={'baseline':'Current Java AZJFRM generator listings plus shared Java runtime and generated AA9001 frame','scope':inventory['scope'],'method':'Static source comparison plus read-only metadata inventory and eight existing frame-runtime tests; no side-by-side live Java UI or pixel comparison was performed','target':'Desktop Java-like layout and behavior first; mobile transformation deferred','gaps':gaps,'inventory':'java-screen-gap-inventory.json','sourceEvidence':manifest,'metadataChanged':False,'applicationCodeChanged':False}
(OUT/'java-screen-generator-gap-analysis.json').write_text(json.dumps(report,indent=2))
lines=['Java screen generator gap analysis','==================================','','Conclusion','----------','The current app is a metadata-driven form preview and partial frame interpreter. It is not yet a Java-equivalent screen runtime. The largest layout gaps are renderer omissions: much of the panel, positioning, typography and control data already exists. Full behavior also needs shared runtime services and adapters for Java business logic.','','Agreed target','-------------','Use current Java behavior/layout as the desktop reference. Preserve explicit frames, headers, tabs, panels, lookup buttons and dense desktop structure. Do not apply a mobile redesign or rewrite coordinates to make two-column forms. A later mobile profile should consume the same semantic model with explicit responsive hints where required.','','Evidence and limits','-------------------',report['method'],'Generator evidence uses BASIC statement numbers or named routines, not filesystem line numbers. Python/JavaScript evidence uses function/endpoint names.',
'Inspected 15 AZJFRM listings, AZJAVA45/46/51, shared BrFrame/browser/SCREEN_CODE helpers, generated editAA9001MASTER, and the current Python/JavaScript renderer. Counts cover declared imported containers and their connected content, including definitions that may be obsolete; they are not active-user usage counts. Passing tests prove the supported subset, not full Java parity.','','Current inventory','-----------------',f"Containers: {inventory['tableCounts']['AZ1039']:,}; tabs: {inventory['connectedTabRecords']:,}; linked content screens: {inventory['linkedContentScreens']:,}.",f"Non-ignored connected fields: {inventory['nonIgnoredConnectedFieldRecords']:,}; connected screen objects: {inventory['connectedObjectRecords']:,}; connected frame button/control records: {inventory['connectedFrameButtonRecords']:,}.",'Control assignments: '+', '.join(f'{k}={v:,}' for k,v in sorted(inventory['controlCounts'].items()))+'.','Java defaults: 2,480; focus-gain hooks: 95; focus-loss hooks: 495; show-feature fields: 1,426; feature-tagged tabs: 406.','','Capability matrix','-----------------','P0 = foundational correctness/authorization before real editing; P1 = desktop parity; P2 = specialized follow-up. Priorities are sequencing, not a claim of measured usage frequency.']
for g in gaps:
 lines += ['',f"{g['id']} | {g['area']} | {g['status'].upper()} | {g['priority']}",'  Java: '+g['java'],'  Current: '+g['current'],'  Metadata: '+g['metadata'],'  Impact: '+g['impact'],'  Acceptance: '+g['acceptance'],'  Evidence: '+'; '.join(g['evidence'])]
lines += ['','','Implementation sequence','-----------------------',
'1. Define a versioned semantic frame model and capability manifest. Keep container identity distinct from content identity. Resolve dictionary IDs, relations and authorization; fix M1-M6 lookup handling and the draft identity bug. No individual hand-built screens.',
'2. Add a Java desktop layout profile: header/tab regions, AZ1633 pane hierarchy, original label/input/description coordinates, pinning, preferred sizes, margins and fonts. Disable automatic singleton packing in this profile. Use a minimum desktop canvas and scrolling rather than squeezing a dense form onto a phone.',
'3. Implement the control registry and typed value/mask/validation semantics. Include radio groups, metadata-defined lists, dates/date-times, multiline and static/action controls. Keep related keys as ... lookups unless metadata intentionally requests a list.',
'4. Add embedded browsers and metadata-defined frame/tab buttons, reusing shared browser/toolbar services. Build the common metadata query engine for parent-filtered children, lookups and production browsers; preserve converted numeric/composite keys.',
'5. Complete the event/default/feature/security lifecycle and the supported business-action adapters. Add dirty navigation, record commands, inline notes and attachment modes. Do not execute arbitrary Java strings.',
'6. Enable real ERP create/save/copy/delete only after validation, permissions, related-record transactions, conflict handling, audit and close/refresh rules have parity tests. Native metadata CRUD remains a useful existing implementation to reuse, not proof of general ERP persistence.',
'7. Later introduce a mobile rendering profile over the same semantic model, with authored logical groups/order/priority and detail-to-drilldown hints. Preserve desktop source geometry; do not use viewport stacking as evidence of mobile workflow readiness.',
'','','Representative acceptance fixtures','-----------------------------------',
'AA9001MASTER / Site: header + Site/Options tabs, panel geometry, related fields, defaults, and the embedded Options scroll panel. Generated Java source is available for direct comparison.',
'MF4040EDITOR / Part Plan Editor: dense relationships, child operations and tab behavior.',
'MF4050APT010 / APT Order Entry: a concrete declared work-order container for a richer workflow; use its actual metadata and corresponding generated Java implementation, not an assumed MF4050MASTER layout.',
'HR7020MASTER / Person and HR7020LOGINS / Log In: feature/security and sensitive-field behavior; keep authentication and credential handling explicit.',
'AZ1790MASTER / Menu definitions: regression fixture for existing real native CRUD; this is not an original-Java layout reference.',
'For each fixture: compare component tree, panel/field bounds, labels and related descriptions, selected tab, tab/focus order, widget type, enable/visible states, defaults/events, browser query scope, action result, validation and save/cancel outcome. Document record keys, font/DPI/viewport, source versions and any intentionally different web chrome. Initially compare read-only; only test writes in isolated data.',
'','','Data issues separated from renderer issues','------------------------------------------',
'Three declared tab content references are missing: '+', '.join(r['frame']+' -> '+r['screen'] for r in inventory['missingContentReferences'])+'.',
'Keep inferred dictionary definitions flagged and separate from explicit metadata. Missing browser layouts/tables, 78 imported production references and SCRIPTS/D-07 remain data review items; adding rendering capability cannot repair them.',
'Java helper logic, raw SQL fragments and custom generated overrides may require adapters. Where metadata is adequate, fix the renderer rather than editing every screen. Where responsive semantics do not exist, add explicit registered fields only when the mobile work begins.',
'','','Metadata ownership','------------------',
'Reuse AZ1039 (container), AZ1439 (tabs), AZ1033 (content), AZ1333 (controls), AZ1633 (panels/objects), AZ1339/AZ1063 (buttons/commands), AZ1001/AZ1002 (table/field semantics), AZ1069 (control types), and existing action/condition records. No new permanent table is proposed by this analysis. New persistent capabilities must be defined in the dictionary-backed metadata model. layout_overrides remains an adoption/consolidation gap; do not add another unregistered sidecar.',
'','','Deliverables and validation','---------------------------','java-screen-gap-inventory.json contains counts, examples, missing references and the metadata field catalog.','java-screen-generator-gap-analysis.json contains structured gaps and SHA-256 fingerprints of inspected source files.','Eight existing frame-runtime tests passed. No application behavior or database records were changed during this analysis.']
(OUT/'java-screen-generator-gap-analysis.txt').write_text('\n'.join(lines)+'\n')
print('Wrote',len(gaps),'capability gaps and',len(manifest),'source fingerprints.')
