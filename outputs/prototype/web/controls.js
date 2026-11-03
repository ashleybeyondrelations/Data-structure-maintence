'use strict';
// Portable field controls. Values stay strings: decimal input never passes through Number.
function controlSpec(f){return f.ui||{kind:f.type==='BOOLEAN'?'boolean':'text'};}
function numericText(value,spec){
 let s=String(value??'').trim();if(!s)return '';
 if(spec.currency&&s.startsWith(spec.currency))s=s.slice(spec.currency.length);
 if(s.includes(',')&&!/^[+-]?\d{1,3}(,\d{3})+(\.\d+)?$/.test(s))throw Error('Use groups of three digits.');
 s=s.replaceAll(',','');if(!/^[+-]?\d+(\.\d+)?$/.test(s))throw Error('Enter a valid number.');
 const [whole,fraction='']=s.replace(/^[+-]/,'').split('.');
 if(spec.kind==='integer'&&fraction&&!/^0+$/.test(fraction))throw Error('Enter a whole number.');
 if(spec.kind==='decimal'&&fraction.length>spec.scale)throw Error('Use at most '+spec.scale+' decimal places.');
 if(spec.unsigned&&s.startsWith('-')&&/[1-9]/.test(s))throw Error('Enter a nonnegative number.');
 if(spec.maxDigits>0&&(whole.replace(/^0+/,'').length||1)>spec.maxDigits)throw Error('Too many digits.');
 return s;
}
function formatNumeric(value,spec){
 let s;try{s=numericText(value,spec);}catch{return String(value??'');}if(!s)return '';
 let sign='';if(/^[+-]/.test(s)){sign=s[0];s=s.slice(1);}let [whole,fraction]=s.split('.');whole=whole.replace(/^0+(?=\d)/,'');
 if(spec.grouping)whole=whole.replace(/\B(?=(\d{3})+(?!\d))/g,',');
 if(spec.kind==='decimal'&&spec.scale>0)fraction=(fraction||'').padEnd(spec.scale,'0');
 return (spec.currency||'')+sign+whole+(fraction!==undefined?'.'+fraction:'');
}
function createTypedInput(f,box,owner=activeFrame){
 const spec=controlSpec(f);let input;
 if(['boolean','radio'].includes(spec.kind)){
  const wrap=el('div','check-control');input=el('input');input.type=spec.kind==='radio'?'radio':'checkbox';
  if(spec.kind==='radio')input.dataset.radioGroup=spec.radioGroup||f.id;
  wrap.append(input,el('span','',f.label));box.append(wrap);
 }else if(['static','unsupported'].includes(spec.kind)){
  input=el('output','static-control',spec.kind==='static'?f.label:'Unsupported control');box.append(input);
 }else if(spec.kind==='action'){
  input=el('button','field-action',f.label);input.type='button';input.disabled=true;input.title=spec.reason;box.append(input);
 }else{
  input=el(f.choices?.length||spec.kind==='list'?'select':spec.kind==='textarea'?'textarea':'input');
  if(f.choices?.length)for(const choice of f.choices){const o=el('option','',choice);o.value=choice;input.append(o);}
  if(input.tagName==='INPUT'){
   input.type=f.sensitive?'password':spec.kind==='date'?'date':'text';
   if(spec.kind==='datetime')input.placeholder='YYYY-MM-DD HH:mm:ss';
   if(['integer','decimal'].includes(spec.kind)){input.inputMode=spec.kind==='integer'?'numeric':'decimal';input.classList.add('numeric-control');}
  }
  if(input.tagName==='TEXTAREA'){input.rows=spec.rows||4;input.cols=spec.columns||40;input.wrap='soft';}
  if(f.maxLength>0&&!['integer','decimal','date','datetime','textarea'].includes(spec.kind))input.maxLength=f.maxLength;
  if(spec.kind==='list'&&!f.choices?.length)input.dataset.dynamicList='true';
  if(f.lookup&&!f.sensitive){
   const wrap=el('div','field-control'),b=el('button','','…');b.type='button';b.dataset.lookup='true';b.setAttribute('aria-label','Look up '+f.label);
   b.onclick=()=>openFieldLookup(f,owner).catch(error=>status(error.message));
   wrap.append(input,b);box.append(wrap);
  }else if(spec.kind==='datetime'){
   const wrap=el('div','field-control'),button=el('button','','▦'),picker=el('input','calendar-helper');button.type='button';button.dataset.calendar='true';button.setAttribute('aria-label','Choose date and time for '+f.label);picker.type='datetime-local';picker.step='0.001';picker.tabIndex=-1;picker.setAttribute('aria-hidden','true');button.onclick=()=>{picker.value=input.value.slice(0,23);if(picker.showPicker)picker.showPicker();else picker.focus();};picker.onchange=e=>{e.stopPropagation();input.value=picker.value;input.dispatchEvent(new Event('input',{bubbles:true}));input.dispatchEvent(new Event('change',{bubbles:true}));};wrap.append(input,button,picker);box.append(wrap);
  }else box.append(input);
 }
 input.id=f.domId||f.id;input.dataset.controlId=f.id;input.disabled=f.enabled===false||!!f.readOnly;input.required=!!f.required;input.name=spec.kind==='radio'?'radio:'+owner.definition.id+':'+(spec.radioGroup||f.id):f.id;input.dataset.field=f.key;input.dataset.kind=spec.kind;input.autocomplete=f.autocomplete||(f.sensitive?'new-password':'off');input.setAttribute('aria-label',f.label||f.key);
 if(['integer','decimal'].includes(spec.kind)){
  input.addEventListener('focus',()=>{try{input.value=numericText(input.value,spec);}catch{}});
  input.addEventListener('blur',()=>{if(!input.validationMessage)input.value=formatNumeric(input.value,spec);});
 }
 if(spec.kind==='radio')input.addEventListener('change',()=>{
  if(!input.checked)return;
  const group=spec.radioGroup;if(!group)return;
  for(const screen of Object.values(owner.definition.screens))for(const peer of screen.fields)if(peer.ui?.radioGroup===group&&peer.key!==f.key){owner.values[peer.key]=false;owner.touched.add(peer.key);}
 });
 // Bind to the owning instance so delayed blur cannot affect another frame.

 if(owner&&!['static','unsupported'].includes(spec.kind))for(const [domEvent,type] of [['focus','focus-gained'],['blur','focus-lost']]){
  input.addEventListener(domEvent,event=>{
   const related=event.relatedTarget?.closest?.('[data-field]');
   const detail=owner.notifyFocus(type,f,related?.id||null);
   input.dispatchEvent(new CustomEvent('bdk:'+type,{detail,bubbles:true}));
   if(input.isConnected){if(type==='focus-lost')owner.focusLost(f);else owner.focusGained(f);}
  });
 }
 return input;
}
function writeTypedValue(f,input,value,display){
 const spec=controlSpec(f);input._raw=value;
 if(['boolean','radio'].includes(spec.kind))input.checked=value===true||value===1||value==='1'||value==='true';
 else if(spec.kind==='static')input.value=f.label;
 else if(spec.kind==='action'){input.textContent=value||f.label;input.value=value??'';}
 else if(['date','datetime'].includes(spec.kind)){
  input._dateDisplay=display;
  if(display?.encoding==='raw'){input.type='text';input.readOnly=true;input.title=display.reason;}
  input.value=display?.value??value??'';
 }else if(input.tagName==='SELECT'){
  if(value!==null&&value!==undefined&&![...input.options].some(o=>o.value===String(value))){const o=el('option','',String(value)+' (current)');o.value=String(value);input.append(o);}input.value=value??'';
 }else input.value=['integer','decimal'].includes(spec.kind)?formatNumeric(value,spec):value??'';
 input._rendered=input.value;input._renderedChecked=input.checked;
}
function readTypedValue(f,input){
 const spec=controlSpec(f);if(['static','action','unsupported'].includes(spec.kind)||input.readOnly&&spec.kind!=='text')return undefined;
 input.setCustomValidity?.('');input.removeAttribute('aria-invalid');
 if(['boolean','radio'].includes(spec.kind))return input.checked===input._renderedChecked?input._raw:input.checked;
 if(input.validity?.badInput){input.setCustomValidity('Enter a valid '+spec.kind+'.');input.setAttribute('aria-invalid','true');throw Error(f.label+': '+input.validationMessage);}
 if(input.value===input._rendered)return input._raw;
 try{
  if(input.validity?.badInput)throw Error('Enter a valid '+spec.kind+'.');
  if(['integer','decimal'].includes(spec.kind))return numericText(input.value,spec);
  if(['date','datetime'].includes(spec.kind)){if(input.value&&!/^\d{4}-\d{2}-\d{2}/.test(input.value))throw Error('Enter a valid date.');return input.value;}
  return spec.case==='upper'?input.value.toUpperCase():spec.case==='lower'?input.value.toLowerCase():input.value;
 }catch(e){input.setCustomValidity?.(e.message);input.setAttribute('aria-invalid','true');throw Error(f.label+': '+e.message);}
}
async function loadControlOptions(instance){
 const jobs=(model?.fields||[]).filter(f=>controlSpec(f).kind==='list'&&!f.choices?.length).map(async f=>{
  const input=$(f.id);if(!input)return;
  try{const result=await post('/api/control/options',{screen:instance.definition.id,field:f.id});if(activeFrame!==instance||$(f.id)!==input)return;
   if(result.reason){input.title=result.reason;return;}
   const current=input.value;input.replaceChildren();const blank=el('option','','');blank.value='';input.append(blank);for(const item of result.options){const o=el('option','',item.value+(item.label&&item.label!==item.value?' · '+item.label:''));o.value=item.value;input.append(o);}writeTypedValue(f,input,current);input.title='Choose a value or use … to search.';
  }catch(e){input.title=e.message;}
 });await Promise.allSettled(jobs);
}

function fieldLookupBody(context){const o=context.owner;return {screen:o.definition.id,field:context.fieldId,key:o.key,values:o.values,recordKeys:o.recordKeys,selectedPanel:o.selectedPanel,callContext:o.callContext,temporaryObjects:o.temporaryObjects,embeddedSelections:o.embeddedSelections,metadataToken:o.definition.cacheToken};}
async function openFieldLookup(field,owner){
 if(owner.focusPending)await owner.focusPending;
 if(activeFrame!==owner||!captureFrame(true))return;
 return openLookup(field.lookup.table,field.label,selected=>applyLookupSelection(field,selected,owner),field.lookup.browser,{fieldContext:{owner,fieldId:field.id}});
}
function lookupParentEqual(a,b,field){
 const numeric=/^(?:TINYINT|SMALLINT|MEDIUMINT|INT|INTEGER|BIGINT|NUMBER|DECIMAL|NUMERIC|FLOAT|DOUBLE|BOOLEAN|BOOL)\b/i.test(field?.type||'');
 const normal=value=>{let s=String(value??'').trim();if(!numeric)return s;if(typeof value==='boolean')return value?'1':'0';if(!/^[+-]?\d+(?:\.\d+)?$/.test(s))return s;let sign=s.startsWith('-')?'-':'';s=s.replace(/^[+-]/,'');let [whole,fraction='']=s.split('.');whole=whole.replace(/^0+(?=\d)/,'');fraction=fraction.replace(/0+$/,'');if(whole==='0'&&!fraction)sign='';return sign+whole+(fraction?'.'+fraction:'');};
 return normal(a)===normal(b);
}
function applyLookupSelection(field,selected,owner){
 if(activeFrame!==owner)throw Error('The record context changed. Open the lookup again.');
 const assignments=[];
 if(field.lookup.components){
  for(const part of field.lookup.components){
   if(!Object.hasOwn(selected.keyParts||{},part.targetField))throw Error('The selected record has incomplete key components.');
   const bound=model.fields.find(f=>f.key===part.sourceKey&&$(f.id))||Object.values(owner.definition.screens).flatMap(s=>s.fields).find(f=>f.key===part.sourceKey);
   const value=selected.keyParts[part.targetField];
   if(part.sourceKey!==field.key){
    const snapshot=selected.parentScope?.find(p=>p.sourceKey===part.sourceKey&&p.targetField===part.targetField),current=Object.hasOwn(owner.values,part.sourceKey)?owner.values[part.sourceKey]:snapshot?.value;
    if(current===undefined||current===null||String(current).trim()===''||!lookupParentEqual(current,value,bound||snapshot))throw Error('The selected record is outside the current parent keys. Open the lookup again.');
    continue; // Java returns the final key only; never replace the parents.
   }
   if(!bound){if(String(owner.values[part.sourceKey]??'')!==String(value))throw Error('This lookup requires a bound parent-key field.');continue;}
   if(owner.controls[bound.id]?.enabled===false&&String(owner.values[bound.key]??'')!==String(value))throw Error('The selected record would change a protected parent key.');
   assignments.push({field:bound,value});
  }
 }else assignments.push({field,value:selected.key});
 for(const assignment of assignments){
  const input=$(assignment.field.id);
  if(input)writeTypedValue(assignment.field,input,assignment.value);
  owner.values[assignment.field.key]=assignment.value;owner.touched.add(assignment.field.key);
 }
 const description=$('desc-'+field.id);if(description)description.textContent=selected.description;
 return repaintFrame();
}
