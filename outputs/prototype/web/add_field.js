'use strict';
async function handleAddFieldInteraction(instance,action,value){
 if(instance.dirty)throw Error('Save the table before adding a field.');
 const dialog=el('dialog','wide-dialog');dialog.id='addFieldDialog';dialog.setAttribute('aria-labelledby','addFieldTitle');
 dialog.innerHTML='<h2 id="addFieldTitle">Add Field</h2><p id="addFieldTarget"></p><form id="addFieldForm"><label class="sd-property">Description<input id="addFieldDescription" maxlength="90" required></label><label class="sd-property">Type<input id="addFieldType" readonly required></label><button id="addFieldChooseType" type="button">Choose type…</button><button id="addFieldChooseRelated" type="button">Choose related table…</button><section id="addFieldRelatedRow" hidden><label class="sd-property">Foreign table / key<input id="addFieldRelatedTable" readonly></label><div id="addFieldPrefixes"></div><p class="muted">Map every preceding key segment to an existing compatible field on this table. If a parent field is missing, Cancel, add it first, then return here. Choosing a type switches back to an ordinary field.</p></section><label id="addFieldLengthRow" class="sd-property" hidden>Length<input id="addFieldLength" type="number" step="1" disabled></label><label id="addFieldPrecisionRow" class="sd-property" hidden>Precision (decimal places)<input id="addFieldPrecision" type="number" min="0" step="1" disabled></label><p id="addFieldTypeInfo" class="muted"></p><p class="muted">The next A/N number is assigned on Save using the type’s string/numeric flags. Is Java is enabled. Duplicate descriptions and SQL names are rejected. Use Update schema afterward, then add the field to a screen or Build interface.</p><p id="addFieldStatus" role="status"></p><div class="dialog-actions"><button id="addFieldCancel" type="button">Cancel</button><button id="addFieldSave" type="submit" class="primary">Save field</button></div></form>';
 document.body.append(dialog);const get=id=>dialog.querySelector('#addField'+id);get('Target').textContent=value.table+' · '+value.title;
 let type=null,busy=false,foreign=null,mapping=[];
 const validMapping=()=>!foreign||new Set(mapping).size===mapping.length&&foreign.prefixes.every((segment,i)=>{
  const option=segment.options.find(o=>o.id===mapping[i]);return option&&(option.parentFields===null||JSON.stringify(option.parentFields)===JSON.stringify(mapping.slice(0,i)));
 });
 const dimensions=()=>{
  for(const name of ['Length','Precision']){const enabled=!!type?.['requires'+name],input=get(name);get(name+'Row').hidden=!enabled||!!foreign;input.disabled=busy||!enabled||!!foreign;input.required=enabled&&!foreign;}
  get('Save').disabled=busy||!type||!validMapping();
  if(type){get('Length').min=type.lengthMin;get('Length').max=type.lengthMax;get('Precision').max=Math.min(type.precisionMax,Number(get('Length').value)+1);}
 };
 const lock=state=>{busy=state;for(const input of dialog.querySelectorAll('input,button,select'))input.disabled=state;dimensions();};
 get('Length').oninput=()=>{dimensions();get('Status').textContent='';};get('Precision').oninput=get('Description').oninput=()=>get('Status').textContent='';
 get('ChooseType').onclick=()=>openLookup('AZ1028','Choose field type',async row=>{lock(true);try{
  const response=await instance.runCallAction(action,null,{kind:'addField',stage:'type',fieldType:row.key.trim()}),changed=type?.id!==response.value.id;type=response.value;
  foreign=null;mapping=[];get('RelatedRow').hidden=true;get('Prefixes').replaceChildren();get('Type').value=type.id+' · '+type.description;
  if(changed){get('Length').value=type.requiresLength?type.length:'';get('Precision').value=type.requiresPrecision?type.precision:'';}
  get('TypeInfo').textContent=type.prefix+' fields · '+type.sqlType+' · '+type.dimensionHelp;get('Status').textContent='';return true;
 }catch(error){get('Status').textContent=error.message;throw error;}finally{lock(false);}},null,{selectOnly:true});
 get('ChooseRelated').onclick=()=>openLookup('AZ1001','Choose related table',async row=>{lock(true);try{
  const response=await instance.runCallAction(action,null,{kind:'addField',stage:'foreign',relatedTable:row.key.trim()});foreign=response.value;type=foreign.type;mapping=foreign.prefixes.map(()=> '');
  get('Type').value=type.id+' · '+type.description+' (inherited)';get('RelatedRow').hidden=false;get('RelatedTable').value=foreign.table+' · '+foreign.title+' / '+foreign.key;
  get('Length').value=type.length;get('Precision').value=type.precision;get('TypeInfo').textContent=type.prefix+' fields · inherited '+type.sqlType+' · metadata length '+type.length+' · precision '+type.precision;
  if(!get('Description').value.trim())get('Description').value=(foreign.title+' ID').slice(0,90);
  get('Prefixes').replaceChildren();
  foreign.prefixes.forEach((segment,i)=>{
   const label=el('label','sd-property',segment.key+' · '+segment.description+' · '+segment.sqlType),select=el('select');select.required=true;select.setAttribute('aria-label','Existing field for '+segment.key);
   const blank=el('option','',segment.options.length?'Choose an existing field…':'No compatible existing field — Cancel and add it first');blank.value='';select.append(blank);
   for(const field of segment.options){const option=el('option','',field.id+' · '+field.description+' · '+field.sqlName);option.value=field.id;select.append(option);}
   select.onchange=()=>{mapping[i]=select.value;dimensions();get('Status').textContent=validMapping()?'':'Choose all parent segments with a consistent key chain.';};label.append(select);get('Prefixes').append(label);
  });
  get('Status').textContent=foreign.prefixes.length?'Choose an existing field for every parent key segment.':'';return true;
 }catch(error){get('Status').textContent=error.message;throw error;}finally{lock(false);}},null,{selectOnly:true});
 dimensions();
 get('Form').onsubmit=async event=>{event.preventDefault();if(busy)return;if(!type){get('Status').textContent='Choose a field type or related table using the lookup.';return;}if(!validMapping()){get('Status').textContent='Map every parent key segment to a compatible existing field, or Cancel and add the missing fields first.';return;}lock(true);try{
  const response=await instance.runCallAction(action,null,{kind:'addField',stage:'create',description:get('Description').value,length:!foreign&&type.requiresLength?Number(get('Length').value):null,precision:!foreign&&type.requiresPrecision?Number(get('Precision').value):null,fieldType:type.id,...(foreign?{relatedTable:foreign.table,keySegments:[...mapping],referenceToken:foreign.token}:{})});instance.discardCalls();
  if(activeFrame===instance){await load(instance.definition.id,false,instance.key,true,{fresh:true,skipCapture:true});status(response.value.message);}dialog.close();
 }catch(error){get('Status').textContent=error.message;}finally{lock(false);}};
 await new Promise(resolve=>{dialog.oncancel=event=>{if(busy)event.preventDefault();};get('Cancel').onclick=()=>{if(!busy)dialog.close();};dialog.onclose=resolve;dialog.showModal();get('Description').focus();});dialog.remove();
}
