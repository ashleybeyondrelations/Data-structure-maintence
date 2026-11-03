'use strict';
async function handleAddFieldInteraction(instance,action,value){
 if(instance.dirty)throw Error('Save the table before adding a field.');
 const dialog=el('dialog','wide-dialog');dialog.id='addFieldDialog';dialog.setAttribute('aria-labelledby','addFieldTitle');
 dialog.innerHTML='<h2 id="addFieldTitle">Add Field</h2><p id="addFieldTarget"></p><form id="addFieldForm"><label class="sd-property">Description<input id="addFieldDescription" maxlength="90" required></label><label class="sd-property">Type<input id="addFieldType" readonly required></label><button id="addFieldChooseType" type="button">Choose type…</button><label id="addFieldLengthRow" class="sd-property" hidden>Length<input id="addFieldLength" type="number" step="1" disabled></label><label id="addFieldPrecisionRow" class="sd-property" hidden>Precision (decimal places)<input id="addFieldPrecision" type="number" min="0" step="1" disabled></label><p id="addFieldTypeInfo" class="muted"></p><p class="muted">The next A/N number is assigned on Save using the type’s string/numeric flags. Is Java is enabled. Duplicate descriptions and SQL names are rejected. Use Update schema afterward, then add the field to a screen or Build interface.</p><p id="addFieldStatus" role="status"></p><div class="dialog-actions"><button id="addFieldCancel" type="button">Cancel</button><button id="addFieldSave" type="submit" class="primary">Save field</button></div></form>';
 document.body.append(dialog);const get=id=>dialog.querySelector('#addField'+id);get('Target').textContent=value.table+' · '+value.title;
 let type=null,busy=false;
 const dimensions=()=>{
  for(const name of ['Length','Precision']){const enabled=!!type?.['requires'+name],input=get(name);get(name+'Row').hidden=!enabled;input.disabled=busy||!enabled;input.required=enabled;}
  if(type){get('Length').min=type.lengthMin;get('Length').max=type.lengthMax;get('Precision').max=Math.min(type.precisionMax,Number(get('Length').value)+1);}
 };
 const lock=state=>{busy=state;for(const input of dialog.querySelectorAll('input,button'))input.disabled=state;dimensions();};
 get('Length').oninput=()=>{dimensions();get('Status').textContent='';};get('Precision').oninput=get('Description').oninput=()=>get('Status').textContent='';
 get('ChooseType').onclick=()=>openLookup('AZ1028','Choose field type',async row=>{lock(true);try{
  const response=await instance.runCallAction(action,null,{kind:'addField',stage:'type',fieldType:row.key.trim()}),changed=type?.id!==response.value.id;type=response.value;
  get('Type').value=type.id+' · '+type.description;
  if(changed){get('Length').value=type.requiresLength?type.length:'';get('Precision').value=type.requiresPrecision?type.precision:'';}
  get('TypeInfo').textContent=type.prefix+' fields · '+type.sqlType+' · '+type.dimensionHelp;get('Status').textContent='';return true;
 }catch(error){get('Status').textContent=error.message;throw error;}finally{lock(false);}},null,{selectOnly:true});
 get('Form').onsubmit=async event=>{event.preventDefault();if(busy)return;if(!type){get('Status').textContent='Choose a field type using the lookup.';return;}lock(true);try{
  const response=await instance.runCallAction(action,null,{kind:'addField',stage:'create',description:get('Description').value,length:type.requiresLength?Number(get('Length').value):null,precision:type.requiresPrecision?Number(get('Precision').value):null,fieldType:type.id});instance.discardCalls();
  if(activeFrame===instance){await load(instance.definition.id,false,instance.key,true,{fresh:true,skipCapture:true});status(response.value.message);}dialog.close();
 }catch(error){get('Status').textContent=error.message;}finally{lock(false);}};
 await new Promise(resolve=>{dialog.oncancel=event=>{if(busy)event.preventDefault();};get('Cancel').onclick=()=>{if(!busy)dialog.close();};dialog.onclose=resolve;dialog.showModal();get('Description').focus();});dialog.remove();
}
