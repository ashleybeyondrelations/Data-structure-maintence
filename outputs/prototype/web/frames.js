'use strict';
// A definition is shared metadata; an instance belongs to this browser's signed-in user.
class FrameInstance {
 constructor(definition,key='',temporaryObjects={}) {this.events=new EventTarget();this.focusedField=null;this.definition=definition;this.key=key;this.values={};this.original={};this.temporaryObjects={...temporaryObjects};this.recordKeys={};this.recordVersions={};this.controls={};this.panelAccess={};this.descriptions={};this.defaultsApplied=[];this.embeddedSelections={};this.selectedPanel=null;this.touched=new Set();this.draftId=null;this.warnings=[];this.sequence=0;}
 // Focus notifications remain local; supported after calls are dispatched separately.
 notifyFocus(type,field,relatedField=null) {
  if(!['focus-gained','focus-lost'].includes(type))throw Error('Invalid focus event');
  if(type==='focus-gained')this.focusedField=field.id;
  else if(this.focusedField===field.id)this.focusedField=null;
  const detail=Object.freeze({type,frameId:this.definition.id,recordKey:this.key,panelId:this.selectedPanel,fieldId:field.id,fieldKey:field.key,relatedFieldId:relatedField});
  this.events.dispatchEvent(new CustomEvent('bdk:'+type,{detail}));
  return detail;
 }
 capture(model,read) {for(const field of model.fields){if(field.sensitive&&!field.temporaryBinding||['static','action','unsupported'].includes(field.ui?.kind))continue;let value=read(field);if(field.nativeColumn&&field.nullable&&value===''&&this.values[field.key]===null)value=null;if(value!==undefined&&value!==this.values[field.key]){this.values[field.key]=value;this.touched.add(field.key);}}}
 async evaluate(event='repaint'){if(this.focusPending)await this.focusPending;const task=this._evaluate(event);this.pendingEvaluation=task;try{return await task;}finally{if(this.pendingEvaluation===task)this.pendingEvaluation=null;}}
 async _evaluate(event='repaint') {const sequence=++this.sequence;
 const current=await api('/api/metadata-version');
 if(this.definition.metadataVersion!==current.metadataVersion||this.definition.accessVersion!==current.accessVersion){
  if(this.dirty)throw Error('Screen metadata changed while you were editing. Reopen the screen to review it before saving.');
  this.definition=await fetchFrameDefinition(this.definition.id);
  menuGraph=await api('/api/menu');allScreens=await api('/api/screens');applicationNav();listScreens();
 }
 const data=await post('/api/frame/evaluate',{screen:this.definition.id,key:this.key,values:this.values,temporaryObjects:this.temporaryObjects,recordKeys:this.recordKeys,event,embeddedSelections:this.embeddedSelections,selectedPanel:this.selectedPanel,touched:[...this.touched]});if(sequence!==this.sequence)return false;if(data.missing)throw Error('Record not found');const secrets=Object.fromEntries(Object.values(this.definition.screens).flatMap(s=>s.fields).filter(f=>f.temporaryBinding&&f.sensitive&&f.key in this.values).map(f=>[f.key,this.values[f.key]]));this.values={...data.values,...secrets};this.temporaryObjects=data.temporaryObjects||{};const previousKeys=this.recordKeys||{};this.recordKeys=data.recordKeys;if(event==='open'||event==='new')this.recordVersions=data.recordVersions||{};else{for(const [table,version] of Object.entries(data.recordVersions||{}))if(previousKeys[table]!==data.recordKeys[table]||!Object.hasOwn(this.recordVersions,table))this.recordVersions[table]=version;}this.defaultsApplied=data.defaultsApplied||[];this.defaultTimezone=data.defaultTimezone;this.controls=data.controls;this.panelAccess=data.panelAccess||{};this.descriptions=data.descriptions;this.selectedPanel=data.selectedPanel;this.warnings=data.warnings;if(event==='open'||event==='new'){this.original={...this.values};this.touched.clear();}return true;}
 focusLost(field){
  if(!field.afterCall||activeFrame!==this||!sessionUser)return;
  const prior=this.focusPending||Promise.resolve();
  const task=prior.then(async()=>{
   if(this.pendingEvaluation)await this.pendingEvaluation;
   if(activeFrame!==this||!captureFrame(true))return;
   const snapshot={...this.values};
   const data=await post('/api/frame/focus',{screen:this.definition.id,field:field.id,key:this.key,values:snapshot,recordKeys:this.recordKeys,selectedPanel:this.selectedPanel,embeddedSelections:this.embeddedSelections,temporaryObjects:this.temporaryObjects});
   if(activeFrame!==this)return;
   captureFrame();
   if(this.values[field.key]!==snapshot[field.key])return;
   for(const [key,value] of Object.entries(data.changes||{})){
    if(this.values[key]!==snapshot[key])continue;
    this.values[key]=value;this.touched.add(key);
    for(const sm of Object.values(this.definition.screens))for(const f of sm.fields)if(f.key===key&&$(f.id))writeTypedValue(f,$(f.id),value,this.controls[f.id]?.display);
   }
   if(data.called)status(this.dirty?'Unsaved changes.':'');
  });
  this.focusPending=task.catch(e=>{if(activeFrame===this)status(e.message);});
  return this.focusPending;
 }
 screenModel() {const d=this.definition,p=d.panels.find(p=>p.id===this.selectedPanel),screens=[d.header,p?.screen].filter((id,index,all)=>id&&all.indexOf(id)===index).map(id=>d.screens[id]);return {...d.screens[d.header||p?.screen],id:d.id,title:d.title,table:d.table,fields:screens.flatMap(s=>s.fields),rows:screens.flatMap(s=>s.rows),cacheHit:d.cacheHit,regions:screens,tabs:d.panels.filter(p=>!p.feature&&this.panelAccess[p.id]?.view!==false),cacheToken:d.cacheToken,frame:d,columns:Math.max(1,...screens.map(s=>s.columns))};}
 draftValues() {const result={};for(const s of Object.values(this.definition.screens))for(const f of s.fields)if(!f.temporaryBinding&&!f.sensitive&&!f.ignored&&!['static','action','unsupported'].includes(f.ui?.kind)&&f.key in this.values)result[f.id]=this.values[f.key];return result;}
 temporaryValues(){const keys=new Set(Object.values(this.definition.screens).flatMap(s=>s.fields).filter(f=>f.temporaryBinding).map(f=>f.key));return Object.fromEntries(Object.entries(this.values).filter(([k])=>keys.has(k)));}
 recordValues(){const temporary=new Set(Object.values(this.definition.screens).flatMap(s=>s.fields).filter(f=>f.temporaryBinding).map(f=>f.key));return Object.fromEntries(Object.entries(this.values).filter(([k])=>!temporary.has(k)));}
 get dirty() {return !!this.invalidInput||Object.entries(this.recordValues()).some(([k,v])=>v!==this.original[k]);}
}
