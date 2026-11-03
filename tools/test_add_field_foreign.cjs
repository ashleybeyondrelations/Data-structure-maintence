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
 const descriptor=()=>({table:'TT0002',title:'Child',key:'C002',type,token:'revision',prefixes:[{key:'C000',description:'Parent',sqlType:'varchar(2)',options:missing?[]:[{id:'A001',description:'Parent ID',sqlName:'parentId',parentFields:[]},{id:'A004',description:'Other parent',sqlName:'otherParent',parentFields:[]}]},{key:'C001',description:'Child',sqlType:'varchar(4)',options:[{id:'A002',description:'Child ID',sqlName:'childId',parentFields:['A001']}]}]});
 const instance={dirty:false,discardCalls(){},async runCallAction(a,p,input){if(input.stage==='foreign')return {value:descriptor()};creates.push(input);return {value:{message:'created'}};}};
 const open=()=>context.handleAddFieldInteraction(instance,'action',{table:'TT0001',title:'Source'});
 missing=true;let pending=open();await dialog.nodes.ChooseRelated.onclick();assert.equal(dialog.nodes.Save.disabled,true);await dialog.nodes.Form.onsubmit({preventDefault(){}});assert.equal(creates.length,0);dialog.nodes.Cancel.onclick();await pending;
 missing=false;pending=open();await dialog.nodes.ChooseRelated.onclick();const n=dialog.nodes,selects=n.Prefixes.children.map(l=>l.children[0]);assert.equal(n.Save.disabled,true);assert.equal(n.Length.disabled,true);assert.equal(n.LengthRow.hidden,true);
 selects[0].value='A001';selects[0].onchange();assert.equal(n.Save.disabled,true);selects[1].value='A002';selects[1].onchange();assert.equal(n.Save.disabled,false);
 selects[0].value='A004';selects[0].onchange();assert.equal(n.Save.disabled,true);selects[0].value='A001';selects[0].onchange();assert.equal(n.Save.disabled,false);
 await n.Form.onsubmit({preventDefault(){}});await pending;assert.equal(creates.length,1);assert.deepEqual(Array.from(creates[0].keySegments),['A001','A002']);assert.equal(creates[0].relatedTable,'TT0002');assert.equal(creates[0].referenceToken,'revision');assert.equal(creates[0].length,null);assert.equal(creates[0].precision,null);
 console.log('PASS: missing/incomplete/inconsistent parent mappings disable Save; Cancel makes no field; complete mapping submits target, all segments and revision with inherited dimensions.');
})().catch(e=>{console.error(e);process.exit(1);});
