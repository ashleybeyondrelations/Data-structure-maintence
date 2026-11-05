'use strict';
const $=id=>document.getElementById(id);
let allScreens=[],model=null,currentRecord='',draftId=null,lookupState=null,lookupTimer,lookupSequence=0,schemaPlan=null;
const definitions=new Map(),frameDefinitions=new Map(),frameInstances=new Map();
let activeFrame=null,frameChangeTimer;
let browserRenderSequence=0;
let menuRequest=0,menuAccessVersion=null;
let sessionTemporaryObjects={};
let sessionUser=null,appMode='run',menuGraph=null,menuTrail=[],currentPage=null,currentRoute=null,browserOffset=0,browserTimer;
function el(tag,cls,text){const n=document.createElement(tag);if(cls)n.className=cls;if(text!==undefined)n.textContent=text;return n;}
async function api(path,options){const viewer=sessionUser,r=await fetch(path,{credentials:'same-origin',...options});if(r.status===401){if(viewer&&sessionUser===viewer)showSignin('Your session ended. Sign in again.');throw Error('Your session ended. Sign in again.');}if(!r.ok){const d=await r.json();const error=Error(d.error||r.statusText);error.fieldErrors=d.fieldErrors||{};throw error;}return r.json();}
const post=(path,body)=>api(path,{method:'POST',headers:{'Content-Type':'application/json',...(sessionUser?{'X-CSRF-Token':sessionUser.csrf}:{})},body:JSON.stringify(body)});
function status(s){$('status').textContent=s;}
function showSaveWarnings(result){
 let notice=$('saveWarningNotice');const warnings=result.warnings||[];
 if(!warnings.length){if(notice)notice.hidden=true;return;}
 if(!notice){notice=el('div','notice');notice.id='saveWarningNotice';notice.setAttribute('role','status');notice.setAttribute('aria-live','polite');document.querySelector('main').prepend(notice);}
 notice.hidden=false;notice.replaceChildren(el('strong','','Record '+result.key+' saved.'));
 for(const warning of warnings)notice.append(el('p','',warning.message));
 const dismiss=el('button','','Dismiss save note');dismiss.type='button';dismiss.onclick=()=>notice.hidden=true;notice.append(dismiss);
}

function listScreens(){const q=$('screenSearch').value.toLowerCase();const matches=allScreens.filter(s=>(s.id+' '+s.title).toLowerCase().includes(q));$('catalog').replaceChildren();for(const s of matches.slice(0,100)){const b=el('button','screen-link'+(s.id===model?.id?' selected':''));b.append(el('span','',s.title),el('small','',s.id+' · '+(s.kind==='java_container'?'Container':'BDK content')));b.onclick=()=>enterStudio(s.id);$('catalog').append(b);}if(matches.length>100)$('catalog').append(el('div','empty',`${matches.length.toLocaleString()} matches · refine your search`));}
async function fetchDefinition(id){const previous=definitions.get(id),headers={};if(previous)headers['If-None-Match']='"'+previous.cacheToken+'"';const r=await fetch('/api/screen?id='+encodeURIComponent(id),{headers,credentials:'same-origin'});if(r.status===304)return {...previous,cacheHit:true};if(!r.ok)throw Error((await r.json()).error);const value=await r.json();definitions.set(id,value);return value;}
function captureFrame(report=false){if(!activeFrame||!model)return true;try{const readings=new Map();for(const f of model.fields){const input=$(f.id);if(input&&!input.disabled)readings.set(f.id,readTypedValue(f,input));}activeFrame.capture(model,f=>readings.get(f.id));activeFrame.invalidInput=false;return true;}catch(e){activeFrame.invalidInput=true;status(e.message);if(report)$('generatedForm').reportValidity();return false;}}
async function fetchFrameDefinition(id,fromBrowser=false){
 const revision=await api('/api/metadata-version'),mode=requestedFrameMode(),key=JSON.stringify([id,mode,fromBrowser,revision.accessVersion]);
 const cached=frameDefinitions.get(key);
 if(cached?.metadataVersion===revision.metadataVersion){cached.cacheHit=true;return cached;}
 const value=await api('/api/frame?screen='+encodeURIComponent(id)+'&mode='+mode+(fromBrowser?'&launch=browser':''));
 if(frameDefinitions.size>128)frameDefinitions.clear();value.accessVersion=revision.accessVersion;frameDefinitions.set(key,value);return value;
}

function syncFrame(){model=activeFrame.screenModel();currentRecord=activeFrame.key;draftId=activeFrame.draftId;render();restore(Object.fromEntries(model.fields.map(f=>[f.id,activeFrame.values[f.key]])));for(const f of model.fields){const input=$(f.id),control=activeFrame.controls[f.id];if(!input)continue;if(control){if(control.valueHint){input.placeholder=control.valueHint;input.title=control.valueHint;input.closest('.field-box').title=control.valueHint;input.setAttribute('aria-description',control.valueHint);}input.closest('.field-box').hidden=!control.visible;input.disabled=!control.enabled||['static','action','unsupported'].includes(f.ui?.kind);const button=input.closest('.field-box').querySelector('button[data-lookup]');if(button)button.disabled=!control.lookupEnabled;for(const b of input.closest('.field-box').querySelectorAll('[data-calendar]'))b.disabled=!control.enabled||input.readOnly;}const desc=$('desc-'+f.id);if(desc)desc.textContent=activeFrame.descriptions[f.id]||'';}loadControlOptions(activeFrame);const count=activeFrame.warnings.length;status(count?`${count} metadata behavior${count===1?'':'s'} need an adapter. See metadata details.`:activeFrame.dirty?'Unsaved changes.':'');$('metadata').textContent=JSON.stringify({definition:activeFrame.definition,runtime:{recordKeys:activeFrame.recordKeys,defaultsApplied:activeFrame.defaultsApplied,defaultTimezone:activeFrame.defaultTimezone,warnings:activeFrame.warnings,dirty:activeFrame.dirty}},null,2);}
async function load(id,keep=false,key=undefined,fromBrowser=false,launchAction=null){const originRoute=currentRoute;try{$('generatedForm').classList.add('loading');if(!launchAction?.skipCapture&&!captureFrame(true))return false;const definition=await fetchFrameDefinition(id,fromBrowser);const instanceKey=definition.id+'\0'+(key??(keep&&activeFrame?.definition.id===id?activeFrame.key:''));const creating=!!(launchAction?.create||launchAction?.mode==='create');let instance=creating||launchAction?.fresh||(launchAction?.isolated&&frameInstances.get(instanceKey)===activeFrame)?null:frameInstances.get(instanceKey);if(creating){const pending=frameInstances.get(instanceKey);if(pending?.dirty&&!window.confirm('Discard the unsaved new record and start a fresh one?'))return false;}const tabValue=fromBrowser?(launchAction||originRoute?.frameAction)?.tab:null;const launchTab=tabValue===null||tabValue===undefined||Number(tabValue)===0?null:Number(tabValue);const panel=launchTab?definition.panels.find(p=>(p.tabId??Number(p.id.slice(12).trim()))===launchTab):null;if(launchTab&&!panel)throw Error('The edit screen is unavailable because its tab reference data is missing.');if(!instance){instance=new FrameInstance(definition,key??'',launchAction?.temporaryObjects);if(launchAction?.callContext)instance.callContext=launchAction.callContext;if(launchAction?.temporaryValues)instance.values={...launchAction.temporaryValues};if(panel)instance.selectedPanel=panel.id;if(launchAction?.embeddedSelections)instance.embeddedSelections={...launchAction.embeddedSelections};await instance.evaluate(creating?'new':'open');frameInstances.set(instanceKey,instance);}else{instance.definition=definition;if(panel)instance.selectedPanel=panel.id;await instance.evaluate('repaint');}if(fromBrowser&&currentRoute!==originRoute)return false;activeFrame=instance;syncFrame();showPane('screenStudio');if(appMode==='studio'&&!currentRoute&&!fromBrowser)history.replaceState(null,'','#screen/'+id);listScreens();return true;}catch(e){if(launchAction?.onError)launchAction.onError(e);else if(fromBrowser){if(currentRoute===originRoute)warnFrameLaunch(e.message);}else status(e.message);return false;}finally{$('generatedForm').classList.remove('loading');}}
async function repaintFrame(){const instance=activeFrame;if(!instance)return;if(!captureFrame())return;try{if(await instance.evaluate('change')&&activeFrame===instance)syncFrame();}catch(e){status(e.message);}}
async function selectPanel(id){if(!captureFrame(true))return;const instance=activeFrame,previous=instance.selectedPanel;instance.selectedPanel=id;try{await instance.evaluate('repaint');if(activeFrame===instance)syncFrame();}catch(error){instance.selectedPanel=previous;status(error.message);if(activeFrame===instance)syncFrame();}}
function renderFrameFields(model,host,tabs,instance,onSelect=()=>{}){
 if(host.contains(tabs))host.before(tabs);host.replaceChildren();
 let lastGroup='';const canonicalFields=new Map(model.fields.map(f=>[f.id,f]));
 for(const row of model.rows){const group=row.fields[0]?.group||'';if(group&&group!==lastGroup){host.append(el('h2','group-heading',group));lastGroup=group;}
  const line=el('div','field-row');line.style.setProperty('--columns',Math.min(model.columns,row.fields.length));
  for(const rowField of row.fields){const f=canonicalFields.get(rowField.id)||rowField;if(f.ignored)continue;const box=el('div','field-box');box.style.setProperty('--span',Math.max(1,Math.min(f.span||1,row.fields.length)));const label=el('label','',f.label);label.htmlFor=f.domId||f.id;if(f.interpretedFromData){label.append(el('small','interpreted-badge',' · Interpreted'));label.title='Interpreted from table data; not explicitly defined.';}box.append(label);const input=createTypedInput(f,box,instance);
   const help=el('div','field-help');help.append(el('span','',f.key+(f.resolved?'':' · unresolved')));const desc=el('span','relation-desc');desc.id='desc-'+f.id;help.append(desc);box.append(help);if(f.ui?.kind==='date'||f.ui?.kind==='datetime')help.firstChild.textContent+=' · '+f.ui.kind;
   if(f.table!==model.table&&!f.sensitive){help.firstChild.textContent+=' · related table';}
   line.append(box);
  }host.append(line);
 }
 tabs.replaceChildren();for(const t of model.tabs){const b=el('button','',t.label);b.type='button';b.style.fontSize=Math.max(8,Math.min(32,t.fontSize||13))+'px';b.classList.toggle('active',t.id===instance?.selectedPanel);b.setAttribute('aria-selected',String(t.id===instance?.selectedPanel));b.onclick=()=>onSelect(t.id);tabs.append(b);}
 if(model.regions?.some(s=>s.layout?.mode==='java-desktop'))renderJavaLayout(model,host,tabs,instance);else{host.before(tabs);for(const region of model.regions||[])for(const object of region.embeddedBrowsers||[]){if(object.hidden)continue;const grid=createEmbeddedBrowser(object,instance);grid.classList.add('flow-embedded-browser');grid.style.height=object.geometry.height+'px';host.append(grid);}}
 bindFieldHelp(model,host);

}
function render(){
 const tabNav=$('tabs');if(tabNav&&$('fields').contains(tabNav))document.querySelector('.frame-command-area').before(tabNav);
 $('backToBrowser').textContent=model.id==='AZ1033WEBMET'&&editorContext?'← Back from editor':embeddedOrigins.length?'← Back to '+(embeddedOrigins.at(-1).pane==='menuDesigner'?'menu editor':embeddedOrigins.at(-1).instance?.definition.title||'previous page'):currentRoute?.kind==='frame'?'← Back to menu':'← Back to records';$('title').textContent=model.title;$('crumb').textContent=model.title;$('subtitle').textContent=appMode==='run'?'Edit the record and save changes to the local database.':'Responsive rows, related records, and reusable field semantics.';$('screenName').textContent=model.title;$('screenId').textContent=model.id;$('screenStudio').dataset.frame=model.id;$('frameModeStatus').textContent=activeFrame.definition.isMobile?'Mobile frame':activeFrame.definition.requestedMode==='mobile'?'Desktop · no mobile variant':'Desktop frame';updateMobileOffer();$('comparisonId').textContent=model.id+' · '+'Java container'+' → BDK content';$('recordLabel').textContent=currentRecord?'Record: '+currentRecord:'No record selected';$('fields').replaceChildren();renderFrameFields(model,$('fields'),$('tabs'),activeFrame,id=>selectPanel(id).catch(e=>status(e.message)));
 const lookups=model.fields.filter(f=>f.lookup).length;$('metrics').replaceChildren();for(const [n,label] of [[model.fields.length,'Fields'],[lookups,'Related lookups'],[model.tabs.length,'Defined tabs']]){const div=el('div');div.append(el('strong','',String(n)),el('small','',label));$('metrics').append(div);}
 const native=activeFrame?.definition.native;renderFrameCommands();if(native){$('subtitle').textContent=native.affectsMenus?'Manage application definitions.':'Edit the record and save changes to the local database.';$('screenNotice').textContent=native.affectsMenus?'Saving updates the application immediately. Your edits are retained when source menus are regenerated.':'Changes are saved to the local database.';}
 $('cache').textContent=(model.cacheHit?'Cached definition reused':'Definition interpreted from MySQL')+' · version '+model.cacheToken.slice(0,12);$('metadata').textContent=JSON.stringify(model,null,2);
}
function snapshot(){const values={};for(const f of model.fields){const input=$(f.id);if(input&&!f.sensitive){const v=readTypedValue(f,input);if(v!==undefined)values[f.id]=v;}}return values;}
function restore(values){for(const f of model.fields){const input=$(f.id);if(input&&(!f.sensitive||f.temporaryBinding))writeTypedValue(f,input,values[f.id],activeFrame?.controls[f.id]?.display);}}
function clearLookupResults(){$('lookupCreate').disabled=true;$('lookupRows').replaceChildren();$('lookupHead').replaceChildren();$('lookupCount').textContent='Loading records…';$('previous').disabled=$('next').disabled=true;}
async function openLookup(table,label,select,browser,options={}){clearLookupResults();lookupState={table,label,select,browser:browser||table+'MASTER',offset:0,options};$('lookupTitle').textContent=label+' · '+table;$('lookupSearch').value='';$('lookup').showModal();$('lookupSearch').focus();await searchLookup();}
async function searchLookup(){const state=lookupState,sequence=++lookupSequence;try{const fieldContext=state.options?.fieldContext,d=fieldContext?await post('/api/frame/lookup',{...fieldLookupBody(fieldContext),search:$('lookupSearch').value,offset:state.offset}):await api('/api/lookup?'+new URLSearchParams({table:state.table,q:$('lookupSearch').value,offset:state.offset,browser:state.browser,context:'lookup',...(state.options?.scope||{})}));if(sequence!==lookupSequence||lookupState!==state)return;const columns=effectiveColumns(d);$('lookupCreate').hidden=!!state.options?.selectOnly;$('lookupCreate').disabled=!d.createAction?.containerKey||!!state.editing;$('lookupCreate').title=d.createAction?.reason||'Create a related record';$('lookupRows').replaceChildren();$('lookupHead').replaceChildren();const heading=el('tr');heading.append(...tableHead(columns),el('th','','Actions'));$('lookupHead').append(heading);applyTableLayout($('lookupHead').closest('table'),columns,0,165);for(const r of d.rows){const tr=el('tr');tr.dataset.key=r.key;tr.append(...tableCells(effectiveRecord(r,d),columns));const td=el('td');const edit=el('button','','Edit');edit.type='button';edit.dataset.lookupEditKey=r.key;edit.disabled=!d.editAction?.containerKey;edit.title=d.editAction?.reason||'Edit selected record';edit.onclick=()=>editLookupRecord(state,r,edit);const select=el('button','','Select');select.type='button';const choose=async()=>{if(lookupState!==state||state.selecting||state.editing)return;state.selecting=true;try{const applied=await state.select({...r,parentScope:d.parentScope});if(applied!==false&&lookupState===state)$('lookup').close();}catch(error){$('lookupCount').textContent=error.message;}finally{state.selecting=false;}};select.onclick=choose;tr.tabIndex=0;tr.ondblclick=e=>{if(!e.target.closest('button,input,select,textarea,a'))choose();};tr.onkeydown=e=>{if(e.target===tr&&e.key==='Enter'){e.preventDefault();choose();}};if(!state.options?.selectOnly)td.append(edit);td.append(select);tr.append(td);$('lookupRows').append(tr);}if(!d.rows.length){const td=el('td','empty',d.unavailable?'No imported source is available for this relation.':'No matching records.');td.colSpan=columns.length+1;const tr=el('tr');tr.append(td);$('lookupRows').append(tr);}$('lookupColumns').hidden=!sessionUser?.studio;$('lookupCount').textContent=`${d.total?state.offset+1:0}–${Math.min(state.offset+25,d.total)} of ${d.total.toLocaleString()} records`;$('previous').disabled=state.offset===0;$('next').disabled=state.offset+25>=d.total;}catch(e){$('lookupCount').textContent=e.message;}}
$('lookupSearch').oninput=()=>{clearTimeout(lookupTimer);lookupState.offset=0;lookupTimer=setTimeout(searchLookup,200);};$('next').onclick=()=>{lookupState.offset+=25;searchLookup();};$('previous').onclick=()=>{lookupState.offset=Math.max(0,lookupState.offset-25);searchLookup();};$('closeLookup').onclick=()=>$('lookup').close();
$('record').onclick=()=>openLookup(model.table,'Open '+model.title,async r=>load(activeFrame.definition.id,false,r.key));
$('generatedForm').addEventListener('change',()=>{clearTimeout(frameChangeTimer);repaintFrame();});
$('generatedForm').addEventListener('input',()=>{if(!captureFrame()){renderFrameCommands();return;}renderFrameCommands();status(activeFrame?.dirty?'Unsaved changes.':'');});
$('generatedForm').onsubmit=async e=>{e.preventDefault();const action=activeFrame?.definition.commands?.find(a=>a.operation==='save'&&!a.reason);if(action)await dispatchFrameCommand(action.id);};
async function saveFrameRecord(command){
 if(!captureFrame(true))throw Error('Correct the invalid field before saving.');
 const instance=activeFrame;status('Saving record…');await instance.evaluate('repaint');syncFrame();
 const result=await post('/api/records/save',{screen:instance.definition.id,command,key:instance.key,values:instance.recordValues(),temporaryObjects:instance.temporaryObjects,recordKeys:instance.recordKeys,recordVersions:instance.recordVersions,metadataToken:instance.definition.cacheToken,callContext:instance.callContext,selectedPanel:instance.selectedPanel,embeddedSelections:instance.embeddedSelections});
 showSaveWarnings(result);
 frameInstances.delete(instance.definition.id+'\0'+instance.key);instance.callContext=result.afterCall?.callContext||null;instance.backendDirty=!!result.afterCall?.backendDirty;instance.key=result.key;instance.values={};instance.touched.clear();
 status('Record saved. Refreshing the screen and browser…');
 if(result.metadataChanged){
  if(inDetailsEditor())instance.definition=await fetchFrameDefinition(instance.definition.id);
  else{const [definition,menus,screens]=await Promise.all([fetchFrameDefinition(instance.definition.id),api('/api/menu'),api('/api/screens')]);instance.definition=definition;menuGraph=menus;allScreens=screens;applicationNav();listScreens();}
 }
 frameInstances.set(instance.definition.id+'\0'+instance.key,instance);await instance.evaluate('saved');syncFrame();status(result.postSaveErrors?.length?'Record saved; after-save call failed: '+result.postSaveErrors.join('; '):instance.backendDirty?'Record saved; after-save changes remain unsaved.':'Record saved to the database.');return result;
}
async function saveNativeRecord(operation='save',command){
 const instance=activeFrame,cap=instance.definition.native;if(!cap)throw Error('No native table is selected.');
 const result=await post('/api/records/save',{screen:instance.definition.id,command,key:instance.key,values:operation==='delete'?{}:instance.recordValues(),temporaryObjects:instance.temporaryObjects,recordKeys:instance.recordKeys,recordVersions:instance.recordVersions,metadataToken:instance.definition.cacheToken,callContext:instance.callContext,selectedPanel:instance.selectedPanel,operation});
 if(!result.deleted)showSaveWarnings(result);
 frameInstances.delete(instance.definition.id+'\0'+instance.key);
 if(cap.affectsMenus){menuGraph=await api('/api/menu');applicationNav();}
 if(result.deleted){activeFrame=null;if(currentRoute?.kind==='browser'){showPane('runtimeBrowser');await renderBrowser();}else showMenu(currentPage||menuGraph.root);return;}
 instance.callContext=result.afterCall?.callContext||null;instance.backendDirty=!!result.afterCall?.backendDirty;instance.key=result.key;instance.values={};instance.touched.clear();frameInstances.set(instance.definition.id+'\0'+result.key,instance);await instance.evaluate('saved');syncFrame();status(result.postSaveErrors?.length?'Record saved; after-save call failed: '+result.postSaveErrors.join('; '):instance.backendDirty?'Record saved; after-save changes remain unsaved.':'Record saved.');return result;
}
$('deleteNativeRecord').onclick=async()=>{try{await saveNativeRecord('delete');}catch(e){status(e.message);}};
$('nativeNewRecord').onclick=()=>load(currentRoute.native.editor,false,'',true,{create:true});
$('clear').onclick=async()=>{try{const definition=activeFrame.definition;activeFrame=new FrameInstance(definition);frameInstances.set(definition.id+'\0',activeFrame);await activeFrame.evaluate('new');syncFrame();}catch(e){status(e.message);}};
$('refresh').onclick=()=>load(activeFrame.definition.requestedFrameId||model.id,true,activeFrame.key);
$('screenSearch').oninput=()=>{$('catalog').classList.add('visible');listScreens();};$('screensNav').onclick=()=>$('screenSearch').focus();
let editorContext=null,detailsFrameBusy=false;
function inDetailsEditor(){
 if(!editorContext)return false;
 const root=frame=>frame?.definition.id==='AZ1033WEBMET'&&String(frame.key||'').trim()===String(editorContext.screen||'').trim();
 return root(activeFrame)||embeddedOrigins.slice(editorContext.stackDepth||0).some(o=>root(o.instance));
}
function detailsFrameChoices(doc){
 const choices=new Map();
 const add=(id,label)=>{if(id&&doc.screens[id])choices.set(id,choices.has(id)?choices.get(id)+' / '+label:label);};
 add(doc.header,'Header');for(const tab of doc.tabs.filter(t=>!t.removed))add(tab.screen,'Tab: '+tab.title);
 for(const [id,screen] of Object.entries(doc.screens))if(!choices.has(id))add(id,screen.title||'Content');
 return [...choices].map(([id,label])=>({id,label:label+' · '+id}));
}
async function switchDetailsFrame(screen){
 const context=editorContext;
 if(!context||!inDetailsEditor()||screen===context.screen)return;
 if(frameCommandBusy){status('Wait for the Details save to finish.');return;}
 if(!context.choices?.some(choice=>choice.id===screen))return;
 if(!captureFrame(true))return;
 const related=embeddedOrigins.slice(context.stackDepth||0).map(o=>o.instance).filter(Boolean);
 if(activeFrame.dirty||related.some(frame=>frame.dirty)){status('Save or abandon your Details changes before choosing another content frame.');return;}
 const previous=context.screen,tab=activeFrame.selectedPanel;
 const category=activeFrame.definition.panels.find(p=>p.id===tab)?.screen;
 context.screen=screen;
 const selectedTab=category==='AZ1033WPROPS'?1000:category?.startsWith('AZ1033WO')?3000:2000;
 const loaded=await load('AZ1033WEBMET',false,screen,true,{tab:selectedTab,fresh:true,skipCapture:true,onError:error=>status(error.message)});
 if(!loaded){context.screen=previous;return;}
 embeddedOrigins.splice(context.stackDepth||0);
 context.guiView={...context.guiView,screen,selected:null};
 updateStudioTools();
}
$('detailsFrame').onchange=async()=>{if(detailsFrameBusy)return;const screen=$('detailsFrame').value;detailsFrameBusy=true;updateStudioTools();try{await switchDetailsFrame(screen);}catch(error){status(error.message);}finally{detailsFrameBusy=false;updateStudioTools();}};
async function switchToDetailsEditor(){
 if(!screenDesign||screenDesign.doc.new){sdMessage('Save the new container before opening the Details editor.');return;}
 if(screenDesign.saving){sdMessage('Wait for the GUI save to finish.');return;}
 if(screenDesign.dirty){sdMessage('Save your GUI changes before switching to the Details editor.');return;}
 const doc=screenDesign.doc,screen=screenDesign.selected?.screen||screenDesign.targetScreen||doc.header||doc.tabs.find(t=>!t.removed)?.screen;
 if(!screen){sdMessage('Attach a content frame to Header or the tab area, then save before opening Details.');return;}
 const previous=editorContext;
 editorContext={container:doc.id,screen,choices:detailsFrameChoices(doc),guiView:sdViewState(),stackDepth:embeddedOrigins.length,returnTo:screenDesignerReturn,origin:previous?.container===doc.id?previous.origin:(screenDesignerReturn?{instance:activeFrame,route:currentRoute}:null)};
 const selected=screenDesign.selected,object=selected&&['panel','browser'].includes(selected.kind),embeddedSelections=selected?.id&&['field','panel','browser'].includes(selected.kind)?{[object?'AZ1033WOBJS 001000':'AZ1033WFLDS 001000']:selected.id}:{};
 sd('Details').disabled=true;
 try{if(await load('AZ1033WEBMET',false,screen,true,{tab:object?3000:2000,embeddedSelections,fresh:true,skipCapture:true,onError:error=>sdMessage(error.message)})){$('backToBrowser').textContent='← Back from editor';updateStudioTools();}}finally{sd('Details').disabled=false;}
}
async function switchToGuiEditor(){
 if(!editorContext)return;
 if(frameCommandBusy){status('Wait for the Details save to finish.');return;}
 if(!captureFrame(true))return;
 const context=editorContext,related=embeddedOrigins.slice(context.stackDepth||0).map(o=>o.instance).filter(Boolean);
 if(activeFrame?.dirty){status('Save your Details changes before switching to the GUI editor.');return;}
 if(related.some(frame=>frame.dirty)){status('The parent Details screen has unsaved changes. Return to it to save or abandon them before switching.');return;}
 await openScreenDesigner(context.container,context.returnTo);
 embeddedOrigins.splice(context.stackDepth||0);
 if(context.origin?.instance){activeFrame=context.origin.instance;currentRoute=context.origin.route;syncFrame();}else{activeFrame=null;model=null;}
 sdRestoreView(context.guiView);screenDesign.targetScreen=context.screen;
 const tab=screenDesign.doc.tabs.find(t=>t.screen===context.screen);if(tab)screenDesign.active=tab.id;sdRender();
}
$('detailsToGui').onclick=async()=>{$('detailsToGui').disabled=true;try{await switchToGuiEditor();}catch(e){status(e.message);}finally{$('detailsToGui').disabled=false;}};
$('schema').onclick=async()=>{try{schemaPlan=await api('/api/schema?table='+model.table);$('schemaTitle').textContent=model.table+' → '+schemaPlan.view+' · '+schemaPlan.columns.length+' mapped fields';$('schemaSQL').textContent=schemaPlan.sql;$('schemaStatus').textContent=schemaPlan.strategy;$('schemaDialog').showModal();}catch(e){status(e.message);}};
$('closeSchema').onclick=()=>$('schemaDialog').close();$('applySchema').onclick=async()=>{try{const hash=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(schemaPlan.sql));const digest=Array.from(new Uint8Array(hash),x=>x.toString(16).padStart(2,'0')).join('');const d=await post('/api/schema/apply',{table:schemaPlan.table,digest,nativePlanToken:schemaPlan.nativePlanToken});$('schemaStatus').textContent=d.storage==='native'?`Native schema verified; ${d.changes} changes applied.`:`Created ${d.view} with ${d.columns} metadata-mapped columns.`;}catch(e){$('schemaStatus').textContent=e.message;}};
function resetWorkspace(){if(typeof resetBridge==='function')resetBridge();$('saveWarningNotice')?.remove();menuRequest++;menuAccessVersion=null;for(const id of ['recordPreview','appearanceDialog','lookup','browserToolDialog'])if($(id)?.open)$(id).close();lookupState=null;browserToolState=null;if($('browserQueryDialog')?.open)$('browserQueryDialog').close();embeddedOrigins.length=0;sessionUser=null;sessionTemporaryObjects={};screenDesignerReturn=null;editorContext=null;for(const input of document.querySelectorAll('input[type=password]'))input.value='';$('fields').replaceChildren();currentRoute=null;clearTimeout(browserTimer);menuTrail=[];currentPage=null;resetBrowserSelection();activeFrame=null;frameInstances.clear();definitions.clear();frameDefinitions.clear();allScreens=[];model=null;menuGraph=null;}
async function showSignin(message=''){
 const generation=++startupGeneration;resetWorkspace();
 showSplash('Opening sign-in','Preparing your sign-in screen…');
 try{await loadLoginScreen();if(generation!==startupGeneration)return;
  document.body.classList.remove('signed-in');document.body.classList.add('signed-out');
  if($('password'))$('password').value='';$('signinError').textContent=message;
  hideSplash();$('username')?.focus();
 }catch(error){if(generation===startupGeneration)showStartupError(error,()=>showSignin(message));}
}

function showPane(id){if(id!=='bridgeWorkspace'&&typeof pauseBridge==='function')pauseBridge();for(const pane of ['applicationHome','runtimeBrowser','screenStudio','screenDesigner','menuDesigner','bridgeWorkspace'])if($(pane))$(pane).hidden=pane!==id;updateStudioTools();}
function updateStudioTools(){
 const enabled=appMode==='studio'&&!!sessionUser?.studio,button=$('studioNav');
 button.hidden=!sessionUser?.studio;button.setAttribute('aria-pressed',String(enabled));button.textContent='▦  Studio mode: '+(enabled?'On':'Off');button.title=enabled?'Turn off editor tools here':'Show editor tools here';
 const editor=$('editContainer'),id=activeFrame?.definition.id;
 const details=inDetailsEditor();
 const frameSelect=$('detailsFrame');$('detailsFrameControl').hidden=!(details&&sessionUser?.studio&&editorContext?.choices?.length);
 frameSelect.replaceChildren(...(editorContext?.choices||[]).map(choice=>new Option(choice.label,choice.id)));frameSelect.value=editorContext?.screen||'';frameSelect.disabled=!!frameCommandBusy||detailsFrameBusy;
 $('detailsToGui').hidden=!(details&&sessionUser?.studio);$('detailsToGui').disabled=!!frameCommandBusy||detailsFrameBusy;$('backToBrowser').disabled=!!(details&&(frameCommandBusy||detailsFrameBusy));
 editor.disabled=!!frameCommandBusy;editor.hidden=details||!(enabled&&id)||!!appSurfaceDefinitions.screenStudio?.buttons?.editContainer?.hidden;
 editor.dataset.container=id||'';editor.title=id?'Open GUI editor for '+id:'Open GUI editor';
}
function setMode(mode){
 if(mode==='studio'&&!sessionUser?.studio)return;
 appMode=mode;document.body.classList.toggle('run-mode',mode==='run');document.body.classList.toggle('studio-mode',mode==='studio');
 $('navCaption').textContent=mode==='run'?'APPLICATIONS':'APPLICATION STUDIO';$('workspaceLabel').textContent=mode==='run'?'Applications':'Application studio';$('screenEyebrow').textContent=mode==='run'?'RECORD WORKSPACE':'LIVE METADATA · AZ1033 / AZ1333';
 updateStudioTools();
}
function toggleStudio(){setMode(appMode==='studio'?'run':'studio');}
async function editCurrentContainer(){
 if(frameCommandBusy){status('Wait for the record command to finish before opening the editor.');return;}
 if(appMode!=='studio'||!sessionUser?.studio||!activeFrame||!captureFrame(true))return;
 const frame=activeFrame,origin=currentRoute,scroll={x:window.scrollX,y:window.scrollY};
 const returnToRecord=async()=>{
  activeFrame=frame;currentRoute=origin;syncFrame();showPane('screenStudio');
  try{
   const revision=await api('/api/metadata-version');
   if(frame.definition.metadataVersion!==revision.metadataVersion||frame.definition.accessVersion!==revision.accessVersion){
    if(frame.dirty)status('The layout changed. Your unsaved record edits are preserved; reopen the record before saving.');
    else{await frame.evaluate('open');syncFrame();}
   }
  }catch(error){status(error.message);}
  updateStudioTools();requestAnimationFrame(()=>window.scrollTo(scroll.x,scroll.y));
 };
 $('editContainer').disabled=true;
 try{editorContext={container:frame.definition.id,returnTo:returnToRecord,origin:{instance:frame,route:origin}};await openScreenDesigner(frame.definition.id,returnToRecord);}catch(error){status(error.message);}finally{$('editContainer').disabled=false;}
}
$('editContainer').onclick=editCurrentContainer;
function menuPath(page){const path=[],seen=new Set();while(page&&menuGraph.pages[page]&&!seen.has(page)){seen.add(page);path.unshift(page);const parent=menuGraph.pages[page].parent;if(parent===page)break;page=parent;}return path;}
function applicationNav(){const container=$('applicationNav');container.replaceChildren();const home=menuGraph.pages[menuGraph.root];for(const item of home?.items||[]){if(item.kind!=='menu')continue;const b=el('button','',item.title);b.onclick=()=>showMenu(item.page);if(menuTrail.includes(item.page)){b.classList.add('active');b.setAttribute('aria-current','page');}container.append(b);}}
async function showMenu(page,push=true){
 const viewer=sessionUser,request=++menuRequest;
 try{
  const current=await api('/api/metadata-version');
  if(!sessionUser||sessionUser!==viewer||request!==menuRequest)return;
  if(menuGraph?.metadataVersion!==current.metadataVersion||(menuAccessVersion&&menuAccessVersion!==current.accessVersion)){
   const graph=await api('/api/menu');
   if(!sessionUser||sessionUser!==viewer||request!==menuRequest)return;
   menuGraph=graph;applicationNav();
  }
  menuAccessVersion=current.accessVersion;
  renderCurrentMenu(menuGraph.pages[page]?page:menuGraph.root,push);
 }catch(error){if(request===menuRequest)$('homeSubtitle').textContent=error.message;}
}
function renderMenuGuidance(page){
 const host=$('menuGuidance');host.replaceChildren();const steps=Array.isArray(page?.guidance)?page.guidance:[];
 const visible=steps.filter(step=>typeof step?.title==='string'&&typeof step?.description==='string'&&(!step.route||page.items.some(item=>item.id===step.route&&!item.reason)));
 host.hidden=!visible.length;if(!visible.length)return;
 const heading=el('div','menu-guidance-heading');heading.append(el('strong','','A place to start'),el('span','','Follow the path that fits your task.'));host.append(heading);
 const list=el('ol','menu-guidance-steps');for(const step of visible){const li=el('li'),title=el('strong','',step.title);li.append(title,el('p','',step.description));if(step.route){const button=el('button','','Open '+step.title);button.type='button';button.onclick=()=>openRoute(step.route);li.append(button);}list.append(li);}host.append(list);
}
function renderCurrentMenu(page,push=true){embeddedOrigins.length=0;const saved=!push&&history.state?.menuTrail;const validSaved=Array.isArray(saved)&&saved.at(-1)===page&&saved.every(id=>menuGraph.pages[id]);if(validSaved)menuTrail=[...saved];else if(push&&currentPage&&menuGraph.pages[currentPage]?.items.some(i=>i.kind==='menu'&&i.page===page)){const index=menuTrail.indexOf(page);menuTrail=index>=0?menuTrail.slice(0,index+1):[...menuTrail,page];}else if(push&&menuTrail.includes(page))menuTrail=menuTrail.slice(0,menuTrail.indexOf(page)+1);else menuTrail=menuPath(page);currentPage=page;currentRoute=null;showPane('applicationHome');const metadata=menuGraph.pages[page];$('workspaceLabel').textContent=menuTrail.length>1?(menuGraph.pages[menuTrail.at(-2)]?.title||'Applications'):(appMode==='run'?'Applications':'Application studio');$('menuParentButton').hidden=page===menuGraph.root;$('menuParentButton').onclick=()=>showMenu(menuTrail.at(-2)||menuGraph.root);$('homeTitle').textContent=metadata?.title||'Applications';$('homeSubtitle').textContent=metadata?.description||(page===menuGraph.root?'Welcome, '+sessionUser.name+'. Choose an application to begin.':'Choose a task or open a related application.');applicationNav();renderMenuGuidance(metadata);$('crumb').textContent=metadata?.title||'Applications';$('menuSearch').value='';$('menuBreadcrumbs').replaceChildren();for(const id of menuTrail){if($('menuBreadcrumbs').children.length)$('menuBreadcrumbs').append(el('span','','/'));const b=el('button','',menuGraph.pages[id].title);b.onclick=()=>showMenu(id);$('menuBreadcrumbs').append(b);}if(push)history.pushState({menuTrail:[...menuTrail]},'','#menu/'+(page||''));else history.replaceState({...history.state,menuTrail:[...menuTrail]},'',location.href);renderMenuCards();}
function renderMenuCards(){const q=$('menuSearch').value.toLowerCase();$('menuGuidance').hidden=!!q||!$('menuGuidance').children.length;const page=menuGraph.pages[currentPage];let groups=page?.groups||[{id:currentPage,items:page?.items||[]}];if(!q&&Array.isArray(page?.sections)&&page.sections.length){const used=new Set();groups=page.sections.filter(section=>typeof section?.title==='string'&&Array.isArray(section.routes)).map((section,index)=>({id:'section-'+index,title:section.title,items:section.routes.map(id=>page.items.find(item=>item.id===id)).filter(item=>{if(!item||used.has(item.id))return false;used.add(item.id);return true;})}));const rest=page.items.filter(item=>!used.has(item.id));if(rest.length)groups.push({id:'section-other',title:'Other',items:rest});}if(q)groups=[{id:'search',title:'Search results',items:Object.values(menuGraph.pages).flatMap(p=>p.items.map(i=>({...i,parentTitle:p.title}))).filter(i=>(i.title+' '+(i.parentTitle||'')).toLowerCase().includes(q))}];$('menuCards').classList.toggle('menu-vertical',page?.layout==='vertical-groups');$('menuCards').replaceChildren();const seen=new Set();for(const group of groups){const section=el('section','menu-group');section.dataset.groupId=group.id;section.classList.toggle('menu-group-tools',!group.sourcePanel);if(group.title||page?.layout==='vertical-groups')section.append(el('h2','menu-group-title',page?.layout==='vertical-groups'?(q?group.title:group.caption||'Untitled group'):group.title));if(page?.layout==='vertical-groups')section.classList.add('layout-menu-group');const grid=el('div','menu-group-grid'+(page?.layout==='vertical-groups'?' layout-menu-stack':''));for(const item of group.items){if(seen.has(item.id))continue;seen.add(item.id);const displayKind=item.declaredKind||item.kind;const b=sharedMenuCard(item.title,displayKind,item.destinationTitle||item.title,{unavailable:item.kind==='unavailable',reason:item.reason});b.classList.add('menu-card');b.dataset.menuId=item.id;b.onclick=()=>{if(item.kind==='menu')showMenu(item.page);else if(item.kind==='browser'||item.kind==='frame'||item.kind==='caller')openRoute(item.id);else $('homeSubtitle').textContent=item.title+': '+item.reason;};grid.append(b);}if(grid.children.length){section.append(grid);$('menuCards').append(section);}}if(!seen.size)$('menuCards').append(el('p','muted','No applications are available for this user or search.'));}

async function openRoute(id,push=true,browserOrigin=null){menuRequest++;embeddedOrigins.length=0;try{const route=await api('/api/route?id='+encodeURIComponent(id));if(route.reason)throw Error(route.reason);currentRoute=route;$('workspaceLabel').textContent=menuGraph.pages[currentPage]?.title||'Applications';if(route.kind==='caller'&&route.studioOperation==='bridge'){await openBridge();if(push)history.pushState(null,'','#route/'+id);return;}if(route.kind==='caller'&&route.studioOperation==='table-layout'){await openTableLayoutLibrary();return;}if(route.kind==='caller'&&route.studioOperation==='menu-edit'){await openMenuDesigner();return;}resetBrowserSelection();$('nativeNewRecord').hidden=true;if(route.kind==='frame'){const opened=await load(route.containerKey,false,'',false,{mode:route.mode});if(opened){if(push)history.pushState(null,'','#route/'+id);if(route.previewOnly)$('screenNotice').textContent='Screen preview. This action’s processing steps are not available yet; Save writes supported records to the local database.';}else{showPane('applicationHome');$('homeSubtitle').textContent='This screen is unavailable. Choose another task.';}return;}$('runtimeBrowser').dataset.browser='';$('browserRows').replaceChildren();$('browserHead').replaceChildren();browserRecords=[];$('browserStatus').textContent='Loading records…';renderBrowserToolbar();const savedBrowser=!push&&history.state?.browserState;browserOffset=savedBrowser?.offset||0;showPane('runtimeBrowser');$('browserReturn').hidden=!(push?browserOrigin:history.state?.browserOrigin);$('browserReturn').onclick=()=>history.back();$('browserNotice').textContent=route.studioOperation==='screen-catalog'?'Screen layouts are saved in the existing SQL metadata catalogs. Select a container and choose Design screen.':route.native?.affectsMenus?'Manage application definitions. Saving updates the application immediately.':'Open a record to edit it. Save writes changes to the local database.';$('browserTitle').textContent=route.title;$('browserSubtitle').textContent='Select records, then choose a toolbar action. Double-click runs the default action.';$('browserSearch').value=savedBrowser?.query||'';if(savedBrowser)selectedBrowserKeys=new Set(savedBrowser.keys||[]);$('crumb').textContent=route.title;if(push)history.pushState({browserOrigin},'','#route/'+id);await renderBrowser();}catch(e){$('homeSubtitle').textContent=e.message;}}
async function renderBrowser(prepared=null){if(currentRoute?.kind!=='browser')return;const sequence=++browserRenderSequence,route=currentRoute;try{let d=prepared||await browserQueryRows(route);if(currentRoute!==route||sequence!==browserRenderSequence)return;const lastOffset=d.total?Math.floor((d.total-1)/25)*25:0;if(browserOffset>lastOffset){browserOffset=lastOffset;d=await browserQueryRows(route);}renderBrowserQuerySummary(route);if(currentRoute!==route||sequence!==browserRenderSequence)return;$('browserHead').replaceChildren();const h=el('tr');const columns=effectiveColumns(d);h.append(...tableHead(columns));h.append(el('th'));const selectHead=el('th'),selectAll=el('input');selectAll.id='selectBrowserPage';selectAll.type='checkbox';selectAll.setAttribute('aria-label','Select all records on this page');selectAll.onchange=()=>{selectedBrowserKeys=selectAll.checked?new Set(browserRecords.map(r=>r.key)):new Set();renderBrowserSelection();};selectHead.append(selectAll);h.prepend(selectHead);$('browserHead').append(h);applyTableLayout($('browserHead').closest('table'),columns,40,240);$('browserRows').replaceChildren();browserRecords=d.rows;selectedBrowserKeys=new Set([...selectedBrowserKeys].filter(k=>d.rows.some(r=>r.key===k)));selectionAnchor=null;if(d.total===1&&d.rows.length===1&&!selectedBrowserKeys.size)selectedBrowserKeys.add(d.rows[0].key);for(const [index,r] of d.rows.entries()){const tr=el('tr');tr.append(...tableCells(effectiveRecord(r,d),columns));const td=el('td'),b=el('button','',route.frameAction?.label||'Open');b.disabled=!route.defaultAction;b.onclick=()=>openRuntimeRecord(r.key);td.append(b);const preview=el('button','','Preview');preview.type='button';preview.dataset.previewKey=r.key;preview.onclick=e=>{e.stopPropagation();openRecordPreview({route:route.id,key:r.key});};td.append(preview);if(route.frameActions?.length){const more=el('button','record-actions','…');more.setAttribute('aria-label','More actions for '+r.key);more.onclick=()=>showRecordActions(r.key);td.append(more);}tr.append(td);attachBrowserSelection(tr,r,index);$('browserRows').append(tr);}if(!d.rows.length){const tr=el('tr'),td=el('td','empty','No matching records.');td.colSpan=(d.columns?.length||2)+2;tr.append(td);$('browserRows').append(tr);}$('runtimeBrowser').dataset.browser=route.browser;$('browserColumns').hidden=!sessionUser?.studio;renderBrowserToolbar();$('browserCount').textContent=d.total.toLocaleString()+' records';$('browserPrevious').disabled=browserOffset===0;$('browserNext').disabled=browserOffset+25>=d.total;$('browserStatus').textContent='Showing '+(d.total?browserOffset+1:0)+'–'+Math.min(browserOffset+25,d.total)+(d.invalidColumnsSkipped?' · '+d.invalidColumnsSkipped+' unavailable columns omitted':'');return true;}catch(e){if(currentRoute===route&&sequence===browserRenderSequence)$('browserStatus').textContent=e.message;return false;}}
function warnFrameLaunch(message){$('frameLaunchTitle').textContent='Action unavailable';showPane('runtimeBrowser');$('browserStatus').textContent=message;$('frameLaunchMessage').textContent=message+' You can continue browsing.';if(!$('frameLaunchWarning').open)$('frameLaunchWarning').showModal();}
async function openRuntimeRecord(key){const action=currentRoute?.frameActions?.find(a=>a.id===currentRoute.defaultAction);if(!action){warnFrameLaunch('No default action has been defined for this browser. Choose a toolbar action.');return;}await openToolbarAction(action,key);}
function showRecordActions(key){$('recordActionsTitle').textContent='Actions for '+key;$('recordActionsList').replaceChildren();for(const action of currentRoute?.frameActions||[]){const b=el('button','record-action');b.dataset.actionId=action.id;b.append(el('b','',action.label),el('small','',action.reason||action.behaviorNotice||'Open screen'));b.onclick=async()=>{$('recordActions').close();await openToolbarAction(action,key);};$('recordActionsList').append(b);}$('recordActions').showModal();}
async function openToolbarAction(action,key){if(toolbarBusy||!currentRoute)return;const origin=currentRoute,viewer=sessionUser;if(key!==undefined){selectedBrowserKeys=new Set([key]);renderBrowserSelection();}try{toolbarBusy=true;renderBrowserSelection();const keys=key===undefined?[...selectedBrowserKeys]:[key];const launch=await post('/api/toolbar/launch',{route:origin.id,action:action.id,keys});if(sessionUser!==viewer)return;if(launch.action?.kind==='backend-call'){if(launch.backendResult?.value?.interaction==='tableInterface'){await buildInterfaceDialog(launch.backendResult.value,async input=>{const next=await post('/api/toolbar/launch',{route:origin.id,action:action.id,keys,callInput:input});return next.backendResult;},async response=>{const refreshed=await refreshBrowserAfterMutation(response);if(refreshed===origin.id&&sessionUser===viewer)$('browserStatus').textContent=response.value.message;});return;}const refreshed=await refreshBrowserAfterMutation(launch.backendResult||{});if(refreshed===origin.id&&sessionUser===viewer&&launch.backendResult?.value?.message)$('browserStatus').textContent=launch.backendResult.value.message;return;}if(currentRoute!==origin)return;if(launch.route){history.replaceState({...history.state,browserState:{offset:browserOffset,query:$('browserSearch').value,keys:[...selectedBrowserKeys]}},'',location.href);await openRoute(launch.route.id,true,origin.id);return;}const resolved=launch.action;if(resolved.kind==='browser-tool'){await openBrowserTool(resolved.studioOperation,keys);return;}if(resolved.kind==='studio'){await openStudioAction(launch);return;}if(resolved.kind==='designer'){await openScreenDesigner(launch.key);return;}const opened=await load(resolved.containerKey,false,launch.key,true,resolved);if(opened&&resolved.behaviorNotice)$('screenNotice').textContent=resolved.behaviorNotice+' Save writes supported records to the local database.';}catch(e){if(currentRoute===origin)warnFrameLaunch(e.message);}finally{toolbarBusy=false;if(currentRoute?.kind==='browser')renderBrowserSelection();}}
$('closeRecordActions').onclick=()=>$('recordActions').close();
$('dismissFrameLaunchWarning').onclick=()=>$('frameLaunchWarning').close();
async function enterStudio(screen){if(!sessionUser?.studio)return;setMode('studio');if(screen){embeddedOrigins.length=0;currentRoute=null;await load(screen);}}
async function boot(){
 const viewer=sessionUser;if(!viewer)return false;
 showSplash('Opening your workspace','Preparing your applications. The first visit may take a little longer.');
 await loadAppSurfaces();if(sessionUser!==viewer)return false;
 setMode('run');showPane('applicationHome');
 let menus=await api('/api/menu');if(sessionUser!==viewer)return false;
 const [screens,s]=await Promise.all([api('/api/screens'),api('/api/status')]);
 if(sessionUser!==viewer)return false;
 if(s.metadataVersion!==menus.metadataVersion)menus=await api('/api/menu');
 if(sessionUser!==viewer)return false;
 allScreens=screens;menuGraph=menus;$('count').textContent=screens.length.toLocaleString();
 $('userIdentity').textContent=viewer.name+' · '+viewer.company+' / '+viewer.location;
 applicationNav();listScreens();
 const hash=decodeURIComponent(location.hash.slice(1));
 if(hash.startsWith('screen/')&&viewer.studio)await enterStudio(hash.slice(7));
 else if(hash.startsWith('route/'))await openRoute(hash.slice(6),false);
 else renderCurrentMenu(hash.startsWith('menu/')&&menus.pages[hash.slice(5)]?hash.slice(5):menus.root,false);
 if(sessionUser!==viewer)return false;
 document.body.classList.remove('signed-out');document.body.classList.add('signed-in');return true;
}
function revealWorkspace(){hideSplash();const heading=document.querySelector('main>section:not([hidden]) h1');if(heading){heading.tabIndex=-1;heading.focus({preventScroll:true});}}
async function completeLogin(data){
 const generation=++startupGeneration;resetWorkspace();sessionUser=data.user;sessionTemporaryObjects=data.temporaryObjects||{};
 history.replaceState(null,'','#menu/');
 try{if(await boot()&&generation===startupGeneration)revealWorkspace();}
 catch(error){if(generation===startupGeneration)showStartupError(error,()=>start(),!!sessionUser);}
}
$('signinForm').onsubmit=async e=>{
 e.preventDefault();if($('signinButton'))$('signinButton').disabled=true;$('signinError').textContent='';
 try{const payload=loginScreenPayload();showSplash('Signing in','Checking your credentials…');const data=await post('/api/login',payload);await completeLogin(data);}
 catch(error){await showSignin(error.message);}
 finally{if($('signinButton'))$('signinButton').disabled=false;}
};
$('signout').onclick=async()=>{showSplash('Signing out','Closing your workspace…');try{await post('/api/logout',{});}finally{history.replaceState(null,'',location.pathname);await showSignin();}};
$('homeNav').onclick=()=>showMenu(menuGraph.root);$('studioNav').onclick=toggleStudio;$('menuSearch').oninput=renderMenuCards;$('backToMenu').onclick=()=>showMenu(currentPage||menuGraph.root);$('backToBrowser').onclick=async()=>{if(activeFrame?.definition.id==='AZ1033WEBMET'&&editorContext){if(activeFrame.dirty&&!confirm('Discard unsaved Details changes?'))return;const context=editorContext;editorContext=null;if(context.returnTo){await context.returnTo();return;}if(context.origin?.instance){activeFrame=context.origin.instance;currentRoute=context.origin.route;syncFrame();showPane('screenStudio');return;}showPane('runtimeBrowser');renderBrowser();return;}if(embeddedOrigins.length){if(activeFrame?.dirty&&!window.confirm('Discard unsaved changes to this related record?'))return;returnToEmbeddedParent(true);return;}if(currentRoute?.kind==='browser'){showPane('runtimeBrowser');renderBrowser();}else showMenu(currentPage||menuGraph.root);};$('browserSearch').oninput=()=>{clearTimeout(browserTimer);browserOffset=0;resetBrowserSelection();browserTimer=setTimeout(renderBrowser,200);};$('browserNext').onclick=()=>{browserOffset+=25;resetBrowserSelection();renderBrowser();};$('browserPrevious').onclick=()=>{browserOffset=Math.max(0,browserOffset-25);resetBrowserSelection();renderBrowser();};
window.addEventListener('popstate',()=>{if(!sessionUser)return;const hash=decodeURIComponent(location.hash.slice(1));if(hash.startsWith('route/'))openRoute(hash.slice(6),false);else if(hash.startsWith('screen/')&&sessionUser.studio)enterStudio(hash.slice(7));else showMenu(menuGraph.pages[hash.slice(5)]?hash.slice(5):menuGraph.root,false);});
async function start(){
 const generation=++startupGeneration;showSplash('Opening your workspace','Checking your sign-in…');
 try{const data=await api('/api/session');if(generation!==startupGeneration)return;
  if(!data.authenticated){await showSignin();return;}
  resetWorkspace();sessionUser=data.user;
  if(await boot()&&generation===startupGeneration)revealWorkspace();
 }catch(error){if(generation===startupGeneration)showStartupError(error,()=>start(),!!sessionUser);}
}

initBrowserQuery();
initTablePresentation();


let interpretationRequest=0;
async function loadInterpretedTable(){const request=++interpretationRequest;const data=await api('/api/metadata/interpretations?table='+encodeURIComponent($('interpretedTable').value));if(request!==interpretationRequest)return;const table=data.records.find(r=>r.record_kind==='table');$('interpretedEvidence').textContent=table?table.evidence.layoutMode+' · '+table.evidence.source.path+' · '+table.evidence.source.rowCount.toLocaleString()+' records. '+table.evidence.warnings.join(' '):'';$('interpretedFields').replaceChildren();for(const record of data.records.filter(r=>r.record_kind==='field')){const row=el('tr');for(const value of [record.record_id,record.label,record.dataType,record.confidence,record.dictionaryFlag?'Yes · needs review':'No'])row.append(el('td','',value));$('interpretedFields').append(row);}}
$('interpretedNav').onclick=async()=>{try{const data=await api('/api/metadata/interpretations');$('interpretedTable').replaceChildren();for(const record of data.records){const option=el('option','',record.table_id+' · '+record.label);option.value=record.table_id;$('interpretedTable').append(option);}await loadInterpretedTable();$('interpretedReview').showModal();}catch(e){status(e.message);}};
$('interpretedTable').onchange=()=>loadInterpretedTable().catch(e=>$('interpretedEvidence').textContent=e.message);
$('closeInterpretedReview').onclick=()=>$('interpretedReview').close();

initScreenDesigner();
initScreenDesignerTools();
initFrameModes();

initMenuDesigner();
initBrowserToolDialog();

initVisualTableDesigner();

start();
