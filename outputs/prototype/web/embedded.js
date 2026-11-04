'use strict';
const embeddedOrigins=[];
function embeddedBody(instance,object){return {screen:instance.definition.id,object:object.id,key:instance.key,values:instance.values,recordKeys:instance.recordKeys,selectedPanel:instance.selectedPanel};}
function embeddedState(instance,id){if(!instance.embeddedState)instance.embeddedState=new Map();if(!instance.embeddedState.has(id))instance.embeddedState.set(id,{offset:0,query:'',selected:new Set(instance.embeddedSelections?.[id]?[instance.embeddedSelections[id]]:[]),sequence:0,anchor:null});return instance.embeddedState.get(id);}
function createEmbeddedBrowser(object,instance){
 const root=el('section','embedded-browser');root.dataset.embedded=object.id;root.setAttribute('aria-label',object.title);root.addEventListener('input',e=>e.stopPropagation());root.addEventListener('change',e=>e.stopPropagation());
 const title=el('div','embedded-heading');title.append(el('strong','',object.title));const add=el('button','',object.table==='AZ1318'?'Add column':'Add record'),refresh=el('button','','↻ Refresh'),headingActions=el('div','embedded-heading-actions');add.type=refresh.type='button';add.disabled=true;add.title='Loading available actions…';headingActions.append(add,refresh);title.append(headingActions);
 const bar=el('div','embedded-toolbar');bar.setAttribute('role','group');bar.setAttribute('aria-label',object.title+' actions');
 const search=el('input','embedded-search');search.type='search';search.placeholder='Search related records…';search.setAttribute('aria-label','Search '+object.title);
 const body=el('div','embedded-table-wrap'),table=el('table');table.setAttribute('aria-label',object.title);body.append(table);
 const footer=el('div','embedded-footer'),message=el('span','','Loading related records…'),previous=el('button','','←'),next=el('button','','→');previous.type=next.type='button';previous.setAttribute('aria-label','Previous page of '+object.title);next.setAttribute('aria-label','Next page of '+object.title);footer.append(message,previous,next);root.append(title,bar,search,body,footer);
 const state=embeddedState(instance,object.id);clearTimeout(state.selectionTimer);state.selectionTimer=null;search.value=state.query;
 const live=()=>activeFrame===instance&&root.isConnected;
 function selectionUI(){
  add.disabled=state.busy||!state.createAction||!!state.createAction.reason;
  for(const row of table.querySelectorAll('tbody tr[data-key]')){const on=state.selected.has(row.dataset.key);row.classList.toggle('selected-record',on);row.setAttribute('aria-selected',String(on));row.querySelector('input').checked=on;}
  for(const button of table.querySelectorAll('[data-embedded-edit]'))button.disabled=state.busy||button.dataset.editAvailable!=='true';
  for(const button of bar.querySelectorAll('button')){const action=state.route?.frameActions.find(a=>a.id===button.dataset.action);button.disabled=state.busy||!!action?.reason||(action?.create?false:action?.requiresSelection?state.selected.size!==1:state.selected.size>1);}
 }
 state.selectionUI=()=>{if(live())selectionUI();};
 async function selectRow(index,event={},deferRead=false){
  if(state.busy)return;
  const row=state.rows[index];if(!row)return;
  if(event.commitOnly){}
  else if(event.shiftKey&&state.anchor!==null){if(!event.ctrlKey&&!event.metaKey)state.selected.clear();for(let i=Math.min(index,state.anchor);i<=Math.max(index,state.anchor);i++)state.selected.add(state.rows[i].key);}
  else if(event.ctrlKey||event.metaKey){state.selected.has(row.key)?state.selected.delete(row.key):state.selected.add(row.key);state.anchor=index;}
  else{state.selected=new Set([row.key]);state.anchor=index;}
  selectionUI();message.textContent=state.total+' records · '+state.selected.size+' selected';
  clearTimeout(state.selectionTimer);state.selectionTimer=null;
  // Reading the child can rebuild this table. Let a double-click finish first.
  if(deferRead){state.selectionTimer=setTimeout(()=>{state.selectionTimer=null;if(live())selectRow(index,{commitOnly:true}).catch(e=>message.textContent=e.message);},500);return;}
  if(!captureFrame(true))return;
  const key=state.selected.size===1?[...state.selected][0]:null,old=instance.embeddedSelections?.[object.id];if((old||null)===key)return;
  const related=Object.values(instance.definition.screens).flatMap(s=>s.fields).filter(f=>f.table===object.table);
  if(old&&related.some(f=>instance.values[f.key]!==instance.original[f.key])&&!window.confirm('Discard unsaved edits to the selected related record?')){state.selected=new Set([old]);selectionUI();return;}
  const previousValues={...instance.values},previousOriginal={...instance.original},previousTouched=new Set(instance.touched);
  for(const f of related){delete instance.values[f.key];instance.touched.delete(f.key);}
  if(key)instance.embeddedSelections={...instance.embeddedSelections,[object.id]:key};else delete instance.embeddedSelections[object.id];
  state.busy=true;selectionUI();
  try{if(await instance.evaluate('repaint')&&activeFrame===instance){for(const f of related)instance.original[f.key]=instance.values[f.key];syncFrame();}}
  catch(e){instance.values=previousValues;instance.original=previousOriginal;instance.touched=previousTouched;state.selected=new Set(old?[old]:[]);selectionUI();if(old)instance.embeddedSelections[object.id]=old;else delete instance.embeddedSelections[object.id];message.textContent=e.message;}
  finally{state.busy=false;state.selectionUI?.();}
 }
 async function launch(action){
  clearTimeout(state.selectionTimer);state.selectionTimer=null;
  if(state.busy||!captureFrame(true))return;const parentKey=instance.key,panel=instance.selectedPanel,route=currentRoute;state.busy=true;selectionUI();
  try{
   const resolved=await post('/api/embedded/launch',{...embeddedBody(instance,object),keys:[...state.selected],action:action.id,contextToken:state.token});if(activeFrame!==instance||instance.key!==parentKey||instance.selectedPanel!==panel||currentRoute!==route)return;
   const origin={instance,route:currentRoute};embeddedOrigins.push(origin);
   const opened=await load(resolved.action.containerKey,false,resolved.key,true,resolved.action);if(!opened)embeddedOrigins.pop();else $('backToBrowser').textContent='← Back to '+instance.definition.title;
  }catch(e){if(live())message.textContent=e.message;}
  finally{state.busy=false;state.selectionUI?.();}
 }
 async function refreshRows(){
  clearTimeout(state.selectionTimer);state.selectionTimer=null;
  const sequence=++state.sequence;add.disabled=true;add.title='Loading available actions…';message.textContent='Loading related records…';
  try{
   const result=await post('/api/embedded/rows',{...embeddedBody(instance,object),offset:state.offset,query:state.query});if(!live()||sequence!==state.sequence)return;
   state.rows=result.rows;state.total=result.total;state.route=result.route;state.token=result.contextToken;
   if(result.reason){state.createAction=null;add.title=instance.key?result.reason:object.table==='AZ1318'?'Save the Browser record before adding columns.':'Save the parent record before adding related records.';bar.replaceChildren();table.replaceChildren();message.textContent=result.reason;previous.disabled=next.disabled=true;return;}
   const creates=result.route.frameActions.filter(a=>a.create&&a.kind==='frame');state.createAction=creates.find(a=>!a.reason&&a.containerKey?.startsWith(object.table))||creates[0]||null;add.title=state.createAction?.reason||(state.createAction?'Create a related record with this parent’s keys.':'No record creation action is available.');
   state.selected=new Set([...state.selected].filter(k=>state.rows.some(r=>r.key===k)));bar.replaceChildren();
   for(const action of result.route.frameActions){if(action.defaultOnly||action===state.createAction)continue;const button=el('button','',action.label);button.type='button';button.dataset.action=action.id;button.title=action.reason||action.behaviorNotice||action.shortcut||'';button.onclick=()=>launch(action);bar.append(button);}
   if(sessionUser?.studio){const columnsButton=el('button','studio-browser-editor','Edit lookup');columnsButton.type='button';columnsButton.onclick=()=>openColumnAppearance(object.table,object.browser,'lookup',refreshRows);bar.append(columnsButton);}
   table.replaceChildren();const head=el('thead'),heading=el('tr'),columns=effectiveColumns(result);heading.append(el('th','',''));heading.append(...tableHead(columns),el('th','','Actions'));head.append(heading);table.append(head);applyTableLayout(table,columns,40,100);const tbody=el('tbody');
   state.rows.forEach((record,index)=>{
    const row=el('tr');row.dataset.key=record.key;row.tabIndex=0;const td=el('td'),check=el('input');check.type='checkbox';check.setAttribute('aria-label','Select record '+record.key);check.onclick=e=>{e.stopPropagation();selectRow(index,{ctrlKey:true,shiftKey:e.shiftKey}).catch(e=>message.textContent=e.message);};td.append(check);row.append(td);
    row.append(...tableCells(effectiveRecord(record,result),columns));const editCell=el('td'),editButton=el('button','','Edit'),editAction=state.route.frameActions.filter(a=>a.kind==='frame'&&!a.create&&!a.viewOnly&&a.requiresSelection&&!a.reason&&a.containerKey?.startsWith(object.table)).find(a=>object.editScreen?a.containerKey===object.editScreen:true);editButton.type='button';editButton.dataset.embeddedEdit='true';editButton.dataset.editAvailable=String(!!editAction);editButton.disabled=state.busy||!editAction;editButton.title=editAction?'Edit selected record':'No authorized record edit action is available.';editButton.onclick=()=>{if(state.busy)return;state.selected=new Set([record.key]);selectionUI();if(editAction)launch(editAction);};editCell.append(editButton);row.append(editCell);
    row.onclick=e=>{if(e.target.closest('input,button,select,textarea,a'))return;if(e.detail>1){clearTimeout(state.selectionTimer);state.selectionTimer=null;return;}selectRow(index,e,!e.ctrlKey&&!e.metaKey&&!e.shiftKey).catch(e=>message.textContent=e.message);};
    const open=()=>{clearTimeout(state.selectionTimer);state.selectionTimer=null;if(state.busy||!live())return;state.selected=new Set([record.key]);selectionUI();if(editAction)launch(editAction);else message.textContent='No authorized record edit action is available.';};
    row.ondblclick=e=>{if(!e.target.closest('input,button,select,textarea,a'))open();};row.onkeydown=e=>{if(e.target!==row)return;if(e.key==='Enter'){e.preventDefault();open();}else if(e.key===' '){e.preventDefault();selectRow(index,{ctrlKey:true}).catch(e=>message.textContent=e.message);}else if(['ArrowDown','ArrowUp'].includes(e.key)){e.preventDefault();const at=Math.max(0,Math.min(state.rows.length-1,index+(e.key==='ArrowDown'?1:-1)));tbody.children[at]?.focus();selectRow(at).catch(e=>message.textContent=e.message);}};tbody.append(row);
   });if(!state.rows.length){const row=el('tr'),td=el('td','empty','No related records.');td.colSpan=columns.length+2;row.append(td);tbody.append(row);}table.append(head,tbody);
   message.textContent=result.total+' records · '+state.selected.size+' selected'+(result.omittedColumns?' · '+result.omittedColumns+' columns need adapters':'');previous.disabled=state.offset===0;next.disabled=state.offset+25>=result.total;selectionUI();
  }catch(e){if(live()){state.createAction=null;add.disabled=true;add.title=e.message;message.textContent=e.message;}}
 }
 add.onclick=()=>{if(state.createAction)launch(state.createAction);};
 refresh.onclick=()=>refreshRows();previous.onclick=()=>{state.offset=Math.max(0,state.offset-25);state.selected.clear();refreshRows();};next.onclick=()=>{state.offset+=25;state.selected.clear();refreshRows();};search.oninput=()=>{clearTimeout(state.timer);state.query=search.value;state.offset=0;state.selected.clear();state.timer=setTimeout(refreshRows,250);};
 root.addEventListener('keydown',e=>{if(e.target.closest('input,textarea,select'))return;const action=state.route?.frameActions.find(a=>a.shortcut===(e.altKey?'Alt+'+e.key:e.key));if(action){e.preventDefault();launch(action);}});
 queueMicrotask(refreshRows);return root;
}
function returnToEmbeddedParent(discard=false){
 if(!embeddedOrigins.length)return false;const previous=embeddedOrigins.pop();if(discard&&activeFrame)frameInstances.delete(activeFrame.definition.id+'\0'+activeFrame.key);activeFrame=previous.instance;currentRoute=previous.route;if(activeFrame){frameInstances.set(activeFrame.definition.id+'\0'+activeFrame.key,activeFrame);syncFrame();showPane('screenStudio');}else{model=null;currentRecord='';}if(previous.pane){showPane(previous.pane);if(previous.pane==='menuDesigner'){$('crumb').textContent=previous.crumb;$('workspaceLabel').textContent=previous.workspaceLabel;}}if(previous.lookup){if(previous.hash!==undefined)history.replaceState(null,'',previous.hash||location.pathname);restoreLookup(previous.lookup);}return true;
}
