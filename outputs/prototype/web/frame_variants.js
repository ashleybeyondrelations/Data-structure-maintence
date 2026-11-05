'use strict';
function requestedFrameMode(){const value=document.getElementById('frameMode')?.value||'auto';return value==='auto'?(matchMedia('(max-width: 760px)').matches?'mobile':'desktop'):value;}
function updateMobileOffer(){
 const button=$('generateMobile'),d=activeFrame?.definition;
 button.hidden=!(d?.requestedMode==='mobile'&&!d.isMobile&&d.canGenerateMobile);
 button.disabled=!!activeFrame?.dirty;
}
function initFrameModes(){
 const select=$('frameMode');let previous='auto';
 try{const stored=localStorage.getItem('bdk.frameMode');if(['auto','desktop','mobile'].includes(stored))previous=stored;}catch{}
 select.value=previous;
 select.onchange=async()=>{
  if(activeFrame&&!captureFrame(true)){select.value=previous;return;}
  if(activeFrame?.dirty){select.value=previous;status('Save or discard your changes before switching frame mode.');return;}
  previous=select.value;try{localStorage.setItem('bdk.frameMode',previous);}catch{}
  if(activeFrame){const frame=activeFrame,requested=frame.definition.requestedFrameId||frame.definition.id,pair=new Set([requested,frame.definition.id,frame.definition.alternateFrameId]);for(const [key,instance] of frameInstances)if(instance.key===frame.key&&!instance.dirty&&(pair.has(instance.definition.id)||instance.definition.requestedFrameId===requested))frameInstances.delete(key);await load(requested,true,frame.key,false,{create:!frame.key,temporaryObjects:frame.temporaryObjects,temporaryValues:frame.temporaryValues()});}
 };
 let mobileCopyContext=null;
 $('generateMobile').onclick=async()=>{
  if(!activeFrame||!captureFrame(true)||activeFrame.dirty){status('Save or discard your changes before generating a mobile layout.');return;}
  try{const frame=activeFrame,doc=await api('/api/designer/document?id='+encodeURIComponent(frame.definition.id));if(activeFrame!==frame)return;mobileCopyContext={doc,frame};$('sdMobileId').value='MOBILE';$('sdMobileWidth').value='352';$('sdMobileError').textContent='';$('sdMobileCopy').showModal();}catch(error){status(error.message);}
 };
 const create=el('button','','Create mobile version…');create.id='sdCreateMobile';create.type='button';sd('Properties').after(create);
 create.onclick=()=>{
  if(!screenDesign||screenDesign.doc.new||screenDesign.dirty){sdMessage('Save the desktop design before creating its mobile version.');return;}
  if(screenDesign.doc.isMobile){sdMessage('Open a desktop frame to create a mobile version.');return;}
  if(screenDesign.doc.alternateFrameId){sdMessage('This frame already has an alternate. Open it from Container properties.');return;}
  mobileCopyContext={doc:screenDesign.doc,frame:null};
  $('sdMobileId').value='';$('sdMobileWidth').value='352';$('sdMobileError').textContent='';$('sdMobileCopy').showModal();
 };
 const dialog=el('dialog');dialog.id='sdMobileCopy';dialog.innerHTML=`<form id="sdMobileForm"><h2>Create mobile frame</h2><p>Creates a separate frame and panel layouts, preserving data bindings, defaults and actions. Groups adapt to phone width; suitable short neighboring controls can share a row. Labels and descriptions stay with their fields. The result is editable screen metadata, and an existing alternate is never replaced. The desktop frame stays linked as the alternate.</p><label class="sd-property">New frame ID (1–6 characters)<input id="sdMobileId" required maxlength="6" pattern="[A-Za-z0-9_-]{1,6}"></label><label class="sd-property">Canvas width<select id="sdMobileWidth"><option value="320">320 px · compact</option><option value="352" selected>352 px · phone</option><option value="400">400 px · large phone</option><option value="480">480 px · wide</option></select></label><p id="sdMobileError" role="alert"></p><button type="button" id="sdMobileCancel">Cancel</button><button type="submit" id="sdMobileCreate" class="primary">Create mobile frame</button></form>`;document.body.append(dialog);
 $('sdMobileCancel').onclick=()=>dialog.close();
 $('sdMobileForm').onsubmit=async e=>{e.preventDefault();$('sdMobileError').textContent='';$('sdMobileCreate').disabled=true;try{
  const context=mobileCopyContext;if(!context)throw Error('Open mobile generation again.');
  if(context.frame&&(activeFrame!==context.frame||!captureFrame(true)||context.frame.dirty))throw Error('Save or discard your record changes before generating a mobile layout.');
  const result=await post('/api/designer/mobile',{source:context.doc.id,id:$('sdMobileId').value.toUpperCase(),width:Number($('sdMobileWidth').value),base:context.doc.base});
  dialog.close();designerLibrary=null;frameDefinitions.clear();allScreens=await api('/api/screens');listScreens();
  if(context.frame){const frame=context.frame;for(const [key,instance] of frameInstances)if(instance===frame)frameInstances.delete(key);await load(frame.definition.requestedFrameId||frame.definition.id,true,frame.key,false,{create:!frame.key,temporaryObjects:frame.temporaryObjects,temporaryValues:frame.temporaryValues()});status('Mobile layout generated. You can adjust it in Edit layout.');}
  else{designerLibrary=await api('/api/designer/library');sdOpen(result.document);sdMessage('Mobile frame created and linked. Review the vertical layout, then adjust it here.');}
 }catch(error){$('sdMobileError').textContent=error.message;}finally{$('sdMobileCreate').disabled=false;}};
}
