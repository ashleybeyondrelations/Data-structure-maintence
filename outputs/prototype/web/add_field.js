'use strict';
let addFieldDialogSequence=0;
async function handleAddFieldInteraction(instance,action,value,options={}){
 if(instance.dirty)throw Error('Save the table before adding a field.');
 const prefix=options.parent?'addParentField'+(++addFieldDialogSequence):'addField';
 const dialog=el('dialog','wide-dialog');dialog.id=prefix+'Dialog';dialog.setAttribute('aria-labelledby',prefix+'Title');
 dialog.innerHTML=('<h2 id="addFieldTitle">'+(options.parent?'Add parent field':'Add Field')+'</h2><p id="addFieldTarget"></p><form id="addFieldForm"><label class="sd-property">Description<input id="addFieldDescription" maxlength="90" required></label><label class="sd-property">Type<input id="addFieldType" readonly required></label><button id="addFieldChooseType" type="button">Choose type…</button><button id="addFieldChooseRelated" type="button">Choose related table…</button><section id="addFieldRelatedRow" hidden><label class="sd-property">Foreign table / key<input id="addFieldRelatedTable" readonly></label><div id="addFieldPrefixes"></div><p class="muted">Choose the field linked to the immediate parent table. Earlier ancestors are inferred from its saved chain. Add a missing parent here without losing this draft. Parent fields save separately; cancelling this child does not remove a saved parent. Choosing a type switches back to an ordinary field.</p></section><label id="addFieldLengthRow" class="sd-property" hidden>Length<input id="addFieldLength" type="number" step="1" disabled></label><label id="addFieldPrecisionRow" class="sd-property" hidden>Precision (decimal places)<input id="addFieldPrecision" type="number" min="0" step="1" disabled></label><p id="addFieldTypeInfo" class="muted"></p><p class="muted">The next A/N number is assigned on Save using the type’s string/numeric flags. Is Java is enabled. Duplicate descriptions and SQL names are rejected. Use Update schema afterward, then add the field to a screen or Build interface.</p><p id="addFieldStatus" role="status"></p><div class="dialog-actions"><button id="addFieldCancel" type="button">Cancel</button><button id="addFieldSave" type="submit" class="primary">Save field</button></div></form>').replaceAll('id="addField','id="'+prefix);
 document.body.append(dialog);const get=id=>dialog.querySelector('#'+prefix+id);get('Target').textContent=value.table+' · '+value.title;
 if(options.parent){get('ChooseType').hidden=get('ChooseRelated').hidden=true;get('Target').after(el('p','muted','This field links to the required parent table. Its key type and dimensions are inherited.'));}
 let type=null,busy=false,foreign=null,parentField='',created=null,modified=false;
 const validMapping=()=>!foreign?.immediateParent||foreign.immediateParent.options.some(o=>o.id===parentField);
 const dimensions=()=>{
  for(const name of ['Length','Precision']){const enabled=!!type?.['requires'+name],input=get(name);get(name+'Row').hidden=!enabled||!!foreign;input.disabled=busy||!enabled||!!foreign;input.required=enabled&&!foreign;}
  get('Save').disabled=busy||!type||!validMapping();
  if(type){get('Length').min=type.lengthMin;get('Length').max=type.lengthMax;get('Precision').max=Math.min(type.precisionMax,Number(get('Length').value)+1);}
  for(const button of dialog.querySelectorAll('[data-parent-cycle]'))button.disabled=busy||button.dataset.parentCycle==='true';
 };
 const lock=state=>{busy=state;for(const input of dialog.querySelectorAll('input,button,select'))input.disabled=state;dimensions();};
 const call=input=>instance.runCallAction(action,null,{kind:'addField',...input});
 get('Length').oninput=()=>{dimensions();get('Status').textContent='';};get('Precision').oninput=get('Description').oninput=()=>get('Status').textContent='';
 async function selectForeign(target,preferred=''){
  const previous=foreign?.table===target?parentField:'';
  const response=await call({stage:'foreign',relatedTable:target});foreign=response.value;type=foreign.type;parentField='';
  get('Type').value=type.id+' · '+type.description+' (inherited)';get('RelatedRow').hidden=false;get('RelatedTable').value=foreign.table+' · '+foreign.title+' / '+foreign.key;
  get('Length').value=type.length;get('Precision').value=type.precision;get('TypeInfo').textContent=type.prefix+' fields · inherited '+type.sqlType+' · metadata length '+type.length+' · precision '+type.precision;
  if(!get('Description').value.trim())get('Description').value=(foreign.title+' ID').slice(0,90);
  get('Prefixes').replaceChildren();const parent=foreign.immediateParent;
  if(parent){
   const label=el('label','sd-property','Immediate parent · '+parent.description+' · '+parent.table),select=el('select');select.id=prefix+'Parent';select.required=true;select.setAttribute('aria-label','Immediate parent field');
   const blank=el('option','',parent.options.length?'Choose an existing parent field…':'No complete parent field — add one below');blank.value='';select.append(blank);
   for(const field of parent.options){const option=el('option','',field.id+' · '+field.description+' · '+field.sqlName);option.value=field.id;select.append(option);}
   const inferred=el('p','muted');inferred.id=prefix+'Ancestors';
   const update=()=>{parentField=select.value;const selected=parent.options.find(o=>o.id===parentField);inferred.textContent=selected?'Saved key chain: '+[...selected.ancestors,{id:selected.id,description:selected.description}].map(f=>f.id+' · '+f.description).join(' → '):'';dimensions();get('Status').textContent=validMapping()?'':'Choose an immediate parent with a complete saved chain.';};
   select.onchange=update;
   const add=el('button','','Add parent field…'),refresh=el('button','','Refresh parent fields');add.type=refresh.type='button';
   const trail=[...(options.trail||[]),foreign.table],cycle=trail.includes(parent.table)||trail.length>=5;add.dataset.parentCycle=String(cycle);if(cycle)add.title='The parent chain repeats a table or exceeds the supported key depth. Repair its metadata first.';
   add.onclick=async()=>{if(busy||cycle)return;lock(true);try{
    let changed=false;
    const field=await handleAddFieldInteraction(instance,action,value,{parent:true,skipReload:true,relatedTable:parent.table,trail,onMetadataSaved:()=>{changed=modified=true;options.onMetadataSaved?.();}});
    if(changed){await selectForeign(target,field?.id);get('Status').textContent=field?'Parent '+field.id+' saved. Your child draft is preserved; review the refreshed mapping before saving.':'Parent creation cancelled. Saved ancestor fields remain available; your child draft is preserved.';}
   }catch(error){get('Status').textContent=error.message;}finally{lock(false);}};
   refresh.onclick=async()=>{if(busy)return;lock(true);try{await selectForeign(target);}catch(error){get('Status').textContent=error.message;}finally{lock(false);}};
   label.append(select);get('Prefixes').append(label,inferred,add,refresh);
   select.value=[preferred,previous].find(id=>parent.options.some(o=>o.id===id))||'';update();
  }else get('Status').textContent='';
  dimensions();return true;
 }
 get('ChooseType').onclick=()=>openLookup('AZ1028','Choose field type',async row=>{lock(true);try{
  const response=await call({stage:'type',fieldType:row.key.trim()}),changed=type?.id!==response.value.id;type=response.value;
  foreign=null;parentField='';get('RelatedRow').hidden=true;get('Prefixes').replaceChildren();get('Type').value=type.id+' · '+type.description;
  if(changed){get('Length').value=type.requiresLength?type.length:'';get('Precision').value=type.requiresPrecision?type.precision:'';}
  get('TypeInfo').textContent=type.prefix+' fields · '+type.sqlType+' · '+type.dimensionHelp;get('Status').textContent='';return true;
 }catch(error){get('Status').textContent=error.message;throw error;}finally{lock(false);}},null,{selectOnly:true});
 get('ChooseRelated').onclick=()=>openLookup('AZ1001','Choose related table',async row=>{lock(true);try{return await selectForeign(row.key.trim());}catch(error){get('Status').textContent=error.message;throw error;}finally{lock(false);}},null,{selectOnly:true});
 dimensions();
 get('Form').onsubmit=async event=>{event.preventDefault();if(busy)return;if(!type){get('Status').textContent='Choose a field type or related table using the lookup.';return;}if(!validMapping()){get('Status').textContent='Choose the immediate parent field or add a missing parent first.';return;}lock(true);try{
  const response=await call({stage:'create',description:get('Description').value,length:!foreign&&type.requiresLength?Number(get('Length').value):null,precision:!foreign&&type.requiresPrecision?Number(get('Precision').value):null,fieldType:type.id,...(foreign?{relatedTable:foreign.table,parentField:parentField||null,referenceToken:foreign.token}:{})});instance.discardCalls();created=response.value.field;options.onMetadataSaved?.();
  if(!options.skipReload&&activeFrame===instance){await load(instance.definition.id,false,instance.key,true,{fresh:true,skipCapture:true});status(response.value.message);}dialog.close();
 }catch(error){get('Status').textContent=error.message;}finally{lock(false);}};
 await new Promise(resolve=>{dialog.oncancel=event=>{if(busy)event.preventDefault();};get('Cancel').onclick=()=>{if(!busy)dialog.close();};dialog.onclose=resolve;dialog.showModal();get('Description').focus();
  if(options.relatedTable){lock(true);selectForeign(options.relatedTable).catch(error=>get('Status').textContent=error.message).finally(()=>lock(false));}
 });dialog.remove();
 if(!created&&modified&&!options.skipReload&&activeFrame===instance){instance.discardCalls();await load(instance.definition.id,false,instance.key,true,{fresh:true,skipCapture:true});status('Parent fields were saved; the child field was cancelled. Use Update schema when ready.');}
 return created;
}
