'use strict';
// Selection is temporary browser state; definitions remain in AZ1018/AZ1312.
let selectedBrowserKeys=new Set(),browserRecords=[],selectionAnchor=null,toolbarBusy=false;
function resetBrowserSelection(){selectedBrowserKeys.clear();selectionAnchor=null;}
function selectBrowserRow(index,event={}){
 const row=browserRecords[index];if(!row)return;
 if(event.shiftKey&&selectionAnchor!==null){if(!event.ctrlKey&&!event.metaKey)selectedBrowserKeys.clear();for(let i=Math.min(index,selectionAnchor);i<=Math.max(index,selectionAnchor);i++)selectedBrowserKeys.add(browserRecords[i].key);}
 else if(event.ctrlKey||event.metaKey){if(selectedBrowserKeys.has(row.key))selectedBrowserKeys.delete(row.key);else selectedBrowserKeys.add(row.key);selectionAnchor=index;}
 else{selectedBrowserKeys=new Set([row.key]);selectionAnchor=index;}
 renderBrowserSelection();
}
function renderBrowserSelection(){
 document.querySelectorAll('#browserRows tr[data-key]').forEach(tr=>{const on=selectedBrowserKeys.has(tr.dataset.key);tr.classList.toggle('selected-record',on);tr.setAttribute('aria-selected',String(on));tr.querySelector('input[type=checkbox]').checked=on;});
 if(typeof sharedToolSelection==='function')sharedToolSelection();
 $('browserSelectionCount').textContent=selectedBrowserKeys.size+' selected · current page';
 const all=$('selectBrowserPage');if(all){all.checked=browserRecords.length>0&&selectedBrowserKeys.size===browserRecords.length;all.indeterminate=selectedBrowserKeys.size>0&&!all.checked;}
 for(const b of document.querySelectorAll('#browserToolbar button[data-action-id]')){const a=[...(currentRoute?.frameActions||[]),...(currentRoute?.studioActions||[])].find(a=>a.id===b.dataset.actionId);b.disabled=!a||toolbarBusy||!!a.reason||(!a.create&&(a.selection==='multiple'?selectedBrowserKeys.size===0:a.requiresSelection?selectedBrowserKeys.size!==1:selectedBrowserKeys.size>1));}
}
function renderBrowserToolbar(){
 const bar=$('browserToolbar');bar.replaceChildren();bar.setAttribute('aria-label','Record actions');
 if(browserToolsRoute!==currentRoute.id){browserToolsRoute=currentRoute.id;browserToolsTab='default';}
 if(sessionUser?.studio){const tabs=el('div','browser-tool-tabs');tabs.setAttribute('role','tablist');for(const [id,title] of [['default','Record actions'],['studio','Studio tools']]){const tab=el('button','',title);tab.type='button';tab.setAttribute('role','tab');tab.setAttribute('aria-selected',String(browserToolsTab===id));tab.onclick=()=>{browserToolsTab=id;renderBrowserToolbar();};tabs.append(tab);}bar.append(tabs);}
 if(sessionUser?.studio&&browserToolsTab==='studio'){for(const action of currentRoute.studioTools||[]){const b=el('button','toolbar-action',action.label);b.type='button';b.dataset.browserTool=action.operation;b.title=action.reason||'';b.onclick=()=>{if(!toolbarBusy)openBrowserTool(action.operation);};bar.append(b);}for(const action of currentRoute.studioActions||[]){if((currentRoute.studioTools||[]).some(t=>t.toolKey===action.id||(action.kind==='browser-tool'&&t.operation===action.studioOperation)))continue;const b=el('button','toolbar-action',action.label);b.type='button';b.dataset.actionId=action.id;b.title=action.reason||'';b.onclick=()=>openToolbarAction(action);bar.append(b);}$('browserToolbarNotice').textContent='Shared Studio browser actions';renderBrowserSelection();return;}

 for(const action of currentRoute.frameActions||[]){if(action.defaultOnly)continue;const b=el('button','toolbar-action',action.label);b.type='button';b.dataset.actionId=action.id;b.title=action.reason||action.behaviorNotice||((action.requiresSelection?'Select one record. ':'')+(action.shortcut||''));if(action.shortcut)b.append(el('small','toolbar-shortcut',action.shortcut));b.onclick=()=>openToolbarAction(action);bar.append(b);}
 if(!bar.children.length)bar.append(el('span','muted','No toolbar actions defined.'));
 const unavailable=(currentRoute.frameActions||[]).filter(a=>a.reason&&!a.defaultOnly).length;
 $('browserToolbarNotice').textContent=unavailable?unavailable+' actions unavailable; hover over a button for details.':'';
 renderBrowserSelection();
}
function attachBrowserSelection(tr,record,index){
 tr.dataset.key=record.key;tr.tabIndex=0;tr.setAttribute('aria-selected','false');
 const td=el('td'),check=el('input');check.type='checkbox';check.setAttribute('aria-label','Select record '+record.key);check.onclick=e=>{e.stopPropagation();selectBrowserRow(index,{ctrlKey:true,shiftKey:e.shiftKey});};td.append(check);tr.prepend(td);
 tr.onclick=e=>{if(!e.target.closest('button,input'))selectBrowserRow(index,e);};
 tr.ondblclick=e=>{if(!e.target.closest('button,input')){selectBrowserRow(index);openRuntimeRecord(record.key);}};
 tr.onkeydown=e=>{if(e.target!==tr)return;if(e.key===' '){e.preventDefault();selectBrowserRow(index,{...e,ctrlKey:true,shiftKey:e.shiftKey});}else if(e.key==='Enter'){e.preventDefault();openRuntimeRecord(record.key);}else if(e.key==='ArrowDown'||e.key==='ArrowUp'){e.preventDefault();const next=Math.max(0,Math.min(browserRecords.length-1,index+(e.key==='ArrowDown'?1:-1)));selectBrowserRow(next,e);$('browserRows').children[next]?.focus();}};
}
document.addEventListener('keydown',e=>{
 if(!currentRoute||currentRoute.kind!=='browser'||$('runtimeBrowser').hidden||document.querySelector('dialog[open]')||e.target.closest('input,textarea,select,[contenteditable=true]'))return;
 const shortcut=e.altKey?'Alt+'+e.key:e.key;
 const action=[...(currentRoute?.frameActions||[]),...(sessionUser?.studio&&browserToolsTab==='studio'?(currentRoute.studioActions||[]):[])].find(a=>a.shortcut===shortcut);
 if(action){e.preventDefault();if(!toolbarBusy)openToolbarAction(action);}
});
