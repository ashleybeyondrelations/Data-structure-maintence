'use strict';
async function buildInterfaceDialog(value,run,completed){
 const dialog=el('dialog','wide-dialog');dialog.id='tableInterfaceDialog';dialog.setAttribute('aria-labelledby','tableInterfaceTitle');
 dialog.append(el('h2','','Build interface'),el('p','',value.table+' · '+value.title));dialog.firstChild.id='tableInterfaceTitle';
 dialog.append(el('p','','Review the targets before generating. Existing layouts are preserved. Save, Edit and Create are ensured; Clone and Delete belong to Studio tools. No menu entry is added.'));
 const targets=el('dl','interface-targets');for(const [label,target,state] of [['Screen',value.editor,value.existingScreen],['Content frame',value.content,value.existingContent],['Browser',value.browser,value.existingBrowser],['Toolbar',value.toolbar,value.existingToolbar]]){targets.append(el('dt','',label),el('dd','',(target||value.editor)+(state===null?' · reuse or create':state?' · preserve existing':' · create new')));}dialog.append(targets);
 dialog.append(el('p','muted','New screens and browsers include their listed fields. For existing designs, choose whether to append missing fields. Cancel makes no changes.'));
 const choices={};
 for(const [property,exists,fields,title] of [['addScreenFields',value.existingScreen,value.screenFields,'Add missing fields to the existing screen'],['addBrowserFields',value.existingBrowser,value.browserFields,'Add missing columns to the existing browser']]){
  const label=el('label','sd-property'),check=el('input');check.type='checkbox';check.checked=true;check.disabled=!exists||!fields.length;check.dataset.option=property;choices[property]=check;
  label.append(check,document.createTextNode((exists?title:(property==='addScreenFields'?'Include fields on the new screen':'Include columns in the new browser'))+' ('+fields.length+')'));dialog.append(label);
  if(fields.length)dialog.append(el('p','muted',fields.map(f=>f.id+' · '+f.label).join(', ')));
 }
 const message=el('p');message.setAttribute('role','status');dialog.append(message);
 const actions=el('div','dialog-actions'),cancel=el('button','','Cancel'),build=el('button','primary','Build interface');cancel.type=build.type='button';actions.append(cancel,build);dialog.append(actions);document.body.append(dialog);
 let busy=false;
 build.onclick=async()=>{if(busy)return;busy=true;build.disabled=cancel.disabled=true;message.textContent='Building interface…';try{const response=await run({kind:'tableInterface',stage:'build',proposalToken:value.proposalToken,addScreenFields:choices.addScreenFields.checked,addBrowserFields:choices.addBrowserFields.checked});await completed(response);dialog.close();}catch(error){message.textContent=error.message;}finally{busy=false;build.disabled=cancel.disabled=false;}};
 await new Promise(resolve=>{dialog.oncancel=event=>{if(busy)event.preventDefault();};cancel.onclick=()=>dialog.close();dialog.onclose=resolve;dialog.showModal();});dialog.remove();
}
async function handleTableInterfaceInteraction(instance,action,value){
 if(instance.dirty)throw Error('Save the table before building its interface.');
 await buildInterfaceDialog(value,input=>instance.runCallAction(action,null,input),async response=>{instance.discardCalls();if(activeFrame===instance){await load(instance.definition.id,false,instance.key,true,{fresh:true,skipCapture:true});status(response.value.message);}});
}
