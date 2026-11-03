'use strict';
let frameCommandBusy=false;
const frameButtonNodes=Object.fromEntries(['saveRecord','deleteNativeRecord','clear'].map(id=>[id,document.getElementById(id)]));
function createFrameCommandButton(action,instance,onCommand,node=null,busy=false){
 const button=node||el('button');button.type='button';button.textContent=action.label;button.hidden=false;
 button.dataset.frameCommand=action.id;button.dataset.operation=action.operation;
 button.title=action.reason||action.routine||'';button.classList.toggle('primary',['save','login'].includes(action.operation));
 button.disabled=busy||!!action.reason||(action.operation==='delete'&&!instance.key)||(action.operation==='cancel'&&!instance.dirty);
 if(['DATA_MAINTENANCE:SETUP_KEYS','DATA_MAINTENANCE:ADD_FIELD'].includes(action.extraRoutine)&&(!instance.key||!String(instance.values.AZ1001A003||'').trim()||instance.dirty)){button.disabled=true;button.title='Set and save the table SQL name before using this table tool.';}
 button.onclick=()=>onCommand(action.id);
 if(action.position){const p=action.position;Object.assign(button.style,{left:p.x+'px',top:p.y+'px',width:p.width+'px',height:p.height+'px'});}
 return button;
}
function renderFrameCommands(){
 const form=$('generatedForm');if(form)form.inert=!!frameCommandBusy;
 if(typeof updateStudioTools==='function')updateStudioTools();
 const area=$('frameCommands');area.replaceChildren();$('fields').querySelector('.positioned-frame-commands')?.remove();$('formWrap').querySelector(':scope > .positioned-frame-commands')?.remove();const positioned=el('div','positioned-frame-commands');($('fields').classList.contains('layout-container')?$('fields'):$('formWrap')).append(positioned);
 for(const action of activeFrame?.definition.commands||[]){
  const id=({save:'saveRecord',delete:'deleteNativeRecord',new:'clear'})[action.operation];
  const button=createFrameCommandButton(action,activeFrame,dispatchFrameCommand,!action.position&&id&&frameButtonNodes[id],frameCommandBusy);
  (action.position?positioned:area).append(button);
 }
 const blocked=(activeFrame?.definition.commands||[]).filter(a=>a.reason);
 $('frameCommandNotice').textContent=blocked.length?blocked.length+' extra routines unavailable; hover over their buttons for details.':'';
}
function closeCurrentFrame(discard=false){
 const closing=activeFrame;
 if(returnToEmbeddedParent(discard)){if(activeFrame!==closing)closing?.discardCalls();return;}
 closing?.discardCalls();
 if(activeFrame&&discard)frameInstances.delete(activeFrame.definition.id+'\0'+activeFrame.key);
 activeFrame=null;model=null;
 if(currentRoute?.kind==='browser'){showPane('runtimeBrowser');renderBrowser();}
 else if(appMode==='studio'){showPane('applicationHome');showMenu(currentPage||menuGraph.root);}
 else showMenu(currentPage||menuGraph.root);
}
async function dispatchFrameCommand(id){
 if(frameCommandBusy||!activeFrame)return;const pendingOwner=activeFrame;if(pendingOwner.focusPending)await pendingOwner.focusPending;if(frameCommandBusy||activeFrame!==pendingOwner)return;const requested=activeFrame.definition.commands?.find(a=>a.id===id);if(['save','open','lookup','login'].includes(requested?.operation)){if(!captureFrame(true))return;}else captureFrame();const instance=activeFrame;
 try{
  if(requested?.operation==='save'&&instance.focusFailures?.size)throw Error([...instance.focusFailures.values()][0]);
  frameCommandBusy=true;renderFrameCommands();
  const {action}=await post('/api/frame/command',{screen:instance.definition.id,action:id});
  if(activeFrame!==instance)return;
  if(action.callExpression&&action.operation!=='backend'){await instance.runCallAction(action.id);if(activeFrame!==instance)return;}
  if(['new','close'].includes(action.operation)&&instance.dirty&&!window.confirm('Discard unsaved changes?'))return;
  if(action.operation==='login'){await loginFromFrame(instance);}
  else if(action.operation==='backend'){
   // These dialogs start from a saved Table record, with no pending patch to
   // preserve. A restart/expiry must not strand their old in-memory context.
   if(['DATA_MAINTENANCE:SETUP_KEYS','DATA_MAINTENANCE:ADD_FIELD'].includes(action.extraRoutine)&&!instance.dirty)instance.discardCalls();
   await instance.runCallAction(action.id);
  }
  else if(action.operation==='save'){
   if(instance.definition.commandPolicy?.confirmSave&&!window.confirm('Save this record?'))return;
   const saved=await saveFrameRecord(action.id);if(instance.definition.commandPolicy?.closeOnSave&&!instance.backendDirty&&!saved?.postSaveErrors?.length){await instance.runLifecycle('close');closeCurrentFrame(instance.dirty);}
  }else if(action.operation==='new'){
   if(instance.dirty)frameInstances.delete(instance.definition.id+'\0'+instance.key);
   instance.discardCalls();activeFrame=new FrameInstance(instance.definition);frameInstances.set(instance.definition.id+'\0',activeFrame);await activeFrame.evaluate('new');syncFrame();
  }else if(action.operation==='cancel'){
   if(!window.confirm('Abandon this record edit and close the screen?'))return;
   await instance.runLifecycle('close');closeCurrentFrame(true);
  }else if(action.operation==='close'){await instance.runLifecycle('close');closeCurrentFrame(instance.dirty);}
  else if(action.operation==='delete'){
   if(window.confirm('Delete this record?'))await saveNativeRecord('delete',action.id);
  }else if(action.operation==='lookup')openLookup(instance.definition.table,'Open '+instance.definition.title,r=>load(instance.definition.id,false,r.key));
  else if(action.operation==='open')await load(action.target.id,false,instance.key,true,{tab:action.target.tabId});
 }catch(e){
  status(e.message);
  for(const field of model?.fields||[]){const message=e.fieldErrors?.[field.key],input=$(field.id);if(message&&input&&!input.disabled){input.setCustomValidity(message);input.setAttribute('aria-invalid','true');input.reportValidity();break;}}
 }
 finally{frameCommandBusy=false;if(activeFrame)renderFrameCommands();}
}
document.addEventListener('keydown',e=>{
 if(!activeFrame||$('screenStudio').hidden||document.querySelector('dialog[open]'))return;
 if((e.ctrlKey||e.metaKey)&&e.key.toLowerCase()==='s'){
  const save=activeFrame.definition.commands?.find(a=>a.operation==='save'&&!a.reason);
  if(save){e.preventDefault();dispatchFrameCommand(save.id);}
 }
});
