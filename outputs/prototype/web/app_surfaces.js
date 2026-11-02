/* Bind app adapters to SQL-owned frames without changing their application handlers. */
let appSurfaceDefinitions={},appSurfaceObserver=null;
const appSurfaceApplied=new WeakMap();
function applyAppSurfaces(){
 for(const [id,spec] of Object.entries(appSurfaceDefinitions)){
  const root=document.getElementById(id);if(!root)continue;
  if(id!=='screenStudio'||!activeFrame){root.dataset.frame=spec.frame;root.dataset.panel=spec.panel;}
  if(appSurfaceApplied.get(root)!==spec){
   root.setAttribute('aria-label',spec.title);
   const heading=root.querySelector(root.tagName==='DIALOG'?'h2:not([id])':':scope > .home-heading h1:not([id])');if(heading&&heading.textContent!==spec.title)heading.textContent=spec.title;
   appSurfaceApplied.set(root,spec);
  }
  for(const [target,control] of Object.entries(spec.buttons)){
   const node=document.getElementById(target);if(!node||!root.contains(node)||appSurfaceApplied.get(node)===control)continue;
   node.dataset.control=control.id;
   if(!node.children.length&&node.textContent!==control.label)node.textContent=control.label;
   // Metadata can suppress a utility action, but cannot grant access to one.
   if(control.hidden)node.hidden=true;
   appSurfaceApplied.set(node,control);
  }
 }
}
async function loadAppSurfaces(){
 appSurfaceDefinitions=await api('/api/app-surfaces');applyAppSurfaces();
 if(!appSurfaceObserver){appSurfaceObserver=new MutationObserver(applyAppSurfaces);appSurfaceObserver.observe(document.body,{childList:true,subtree:true});}
}
let loginScreenDefinition=null;
const loginControlIds={username:'username',password:'password',site:'loginSite',location:'loginLocation',remember:'loginRemember',group:'loginGroup'};
let publicLoginInstance=null;
async function loadLoginScreen(){
 const preview=new URLSearchParams(location.search).get('login-frame');
 const d=await api('/api/login-screen?mode='+requestedFrameMode()+(preview?'&frame='+encodeURIComponent(preview):'')),root=$('signinView'),form=$('signinForm');
 const username=$('username')?.value||'';
 loginScreenDefinition=d;root.dataset.frame=d.frame;root.dataset.panel=d.panel;root.querySelector('h1').textContent=d.title;
 const error=$('signinError')||el('p');error.id='signinError';error.setAttribute('role','alert');form.after(error);
 form.replaceChildren();const host=el('div');host.id='loginMetadataFields';const tabs=el('nav','tabs');tabs.id='loginTabs';form.append(tabs,host);
 publicLoginInstance=new FrameInstance(d.rendererDefinition);
 for(const screen of Object.values(publicLoginInstance.definition.screens))for(const f of screen.fields){f.domId=loginControlIds[f.role];f.autocomplete=f.role==='username'?'username':f.role==='password'?'current-password':'off';}
 const model=publicLoginInstance.screenModel();renderFrameFields(model,host,tabs,publicLoginInstance);
 host.dataset.renderer='shared';host.dataset.context='prelogin';
 for(const f of model.fields){const input=$(f.domId);input.dataset.control=f.id;input.dataset.object=d.fields.find(p=>p.id===f.id).object;input.dataset.column=f.name;writeTypedValue(f,input,f.role==='username'?username:f.ui.kind==='boolean'?false:'');}
 const commands=el('div','positioned-frame-commands');host.append(commands);
 const action=publicLoginInstance.definition.commands[0],button=createFrameCommandButton(action,publicLoginInstance,()=>form.requestSubmit());button.id='signinButton';button.type='submit';button.onclick=null;
 button.dataset.control=d.submit.id;button.dataset.classId=d.submit.classId;button.dataset.classModule=d.submit.classModule;button.dataset.classMethod=d.submit.classMethod;commands.append(button);

 root.querySelector('.signin-card').style.width='min(100%, '+((d.rendererDefinition.desktopLayout.preferredWidth||600)+72)+'px)';
}
function loginScreenPayload(){
 const d=loginScreenDefinition;if(!d)throw Error('The login screen has not loaded.');
 const objects=Object.fromEntries(d.objects.map(name=>[name,{}])),temporaryObjects=Object.fromEntries((d.temporaryObjects||[]).map(name=>[name,{properties:{}}]));
 for(const f of d.fields){
  const input=$(loginControlIds[f.role]),value=f.kind==='checkbox'?!!input?.checked:input?.value||'';
  if(f.temporaryBinding)temporaryObjects[f.object].properties[f.column]={type:f.temporaryBinding.type,data:value,sensitive:f.temporaryBinding.sensitive};
  else objects[f.object][f.column]=value;
 }
 return {frame:d.frame,action:d.submit.id,objects,...(d.temporaryObjects?.length?{temporaryObjects}:{})};
}
async function loginFromFrame(instance){
 clearTimeout(frameChangeTimer);
 if(!captureFrame(true))throw Error('Correct the login inputs first.');
 await instance.evaluate('change');
 const d=await api('/api/login-screen?frame='+encodeURIComponent(instance.definition.id)),objects=Object.fromEntries(d.objects.map(name=>[name,{}]));
 for(const f of d.fields)if(!f.temporaryBinding)objects[f.object][f.column]=instance.values[f.field]??'';
 try{const result=await post('/api/login',{frame:d.frame,action:d.submit.id,objects,temporaryObjects:instance.temporaryObjects});await completeLogin(result);}
 finally{for(const f of Object.values(instance.definition.screens).flatMap(s=>s.fields).filter(f=>f.temporaryBinding&&f.sensitive)){delete instance.values[f.key];if(activeFrame===instance&&$(f.id))$(f.id).value='';}}
}
