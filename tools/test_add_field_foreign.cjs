'use strict';
const fs=require('fs'),vm=require('vm'),assert=require('assert');
const base=JSON.parse(fs.readFileSync('validation/add-field-dimension-policy.json','utf8')).C0;
class Node{constructor(tag,text=''){this.tag=tag;this.textContent=text;this.children=[];this.value='';this.disabled=false;this.hidden=false;}append(...n){this.children.push(...n);}replaceChildren(...n){this.children=[...n];}setAttribute(){}focus(){}showModal(){}close(){this.onclose?.();}remove(){}}
(async()=>{
 let dialog,missing=false,creates=[];
 const nodes=()=>Object.fromEntries(['Target','Length','Precision','LengthRow','PrecisionRow','Status','Type','TypeInfo','Description','ChooseType','ChooseRelated','RelatedRow','RelatedTable','Prefixes','Form','Cancel','Save'].map(n=>[n,new Node(n==='Form'?'form':n.endsWith('Row')||n==='Prefixes'?'div':n.startsWith('Choose')||['Cancel','Save'].includes(n)?'button':'input')]));
 const context={activeFrame:null,status(){},document:{body:{append(d){dialog=d;}}},el(tag,cls,text){const n=new Node(tag,text);if(tag==='dialog'){n.nodes=nodes();n.querySelector=s=>n.nodes[s.replace('#addField','')];n.querySelectorAll=()=>[...Object.values(n.nodes),...n.nodes.Prefixes.children.flatMap(l=>l.children)];}return n;},openLookup:async(table,label,callback)=>{assert.equal(table,'AZ1001');return callback({key:'TT0002'});}};
 vm.createContext(context);vm.runInContext(fs.readFileSync('outputs/prototype/web/add_field.js','utf8'),context);
 const type={...base,id:'C1',sqlType:'VARCHAR(4)',length:4,inherited:true};
 const descriptor=()=>({table:'TT0002',title:'Child',key:'C002',type,token:'revision',prefixes:[{key:'C000'},{key:'C001'}],immediateParent:{key:'C001',table:'TT0003',description:'Parent',options:missing?[]:[{id:'A002',description:'Parent ID',sqlName:'parentId',parentFields:['A001'],keySegments:['A001','A002'],ancestors:[{id:'A001',description:'Grandparent'}]}]}});
 const instance={dirty:false,discardCalls(){},async runCallAction(a,p,input){if(input.stage==='foreign')return {value:descriptor()};creates.push(input);return {value:{message:'created'}};}};
 const open=()=>context.handleAddFieldInteraction(instance,'action',{table:'TT0001',title:'Source'});
 missing=true;let pending=open();await dialog.nodes.ChooseRelated.onclick();assert.equal(dialog.nodes.Save.disabled,true);await dialog.nodes.Form.onsubmit({preventDefault(){}});assert.equal(creates.length,0);dialog.nodes.Cancel.onclick();await pending;
 missing=false;pending=open();await dialog.nodes.ChooseRelated.onclick();const n=dialog.nodes,select=n.Prefixes.children[0].children[0];assert.equal(n.Prefixes.children.filter(l=>l.tag==='label').length,1);assert.equal(n.Save.disabled,true);assert.equal(n.Length.disabled,true);assert.equal(n.LengthRow.hidden,true);
 select.value='A002';select.onchange();assert.equal(n.Save.disabled,false);assert.ok(n.Prefixes.children[1].textContent.includes('A001 · Grandparent'));
 select.value='A999';select.onchange();assert.equal(n.Save.disabled,true);select.value='A002';select.onchange();assert.equal(n.Save.disabled,false);
 await n.Form.onsubmit({preventDefault(){}});await pending;assert.equal(creates.length,1);assert.equal(creates[0].parentField,'A002');assert.equal(creates[0].keySegments,undefined);assert.equal(creates[0].relatedTable,'TT0002');assert.equal(creates[0].referenceToken,'revision');assert.equal(creates[0].length,null);assert.equal(creates[0].precision,null);
 console.log('PASS: one immediate-parent selector, inferred ancestor preview, missing/invalid parent blocking, Cancel and parent-only payload with inherited dimensions.');
})().catch(e=>{console.error(e);process.exit(1);});
