'use strict';
const fs=require('fs'),vm=require('vm'),assert=require('assert');
const types=JSON.parse(fs.readFileSync(process.argv[2],'utf8'));
(async()=>{
 let dialog,choice,requests=[];
 const node=()=>({value:'',hidden:false,disabled:false,required:false,textContent:'',focus(){},replaceChildren(){},append(){}});
 const context={activeFrame:null,status(){},load:async()=>{},document:{body:{append(d){dialog=d;}}},
  el(){const nodes={};for(const name of ['Target','Length','Precision','LengthRow','PrecisionRow','Status','Type','TypeInfo','Description','ChooseRelated','RelatedRow','RelatedTable','Prefixes','ChooseType','Form','Cancel','Save'])nodes[name]=node();return {nodes,setAttribute(){},querySelector(s){return nodes[s.replace('#addField','')];},querySelectorAll(){return ['Length','Precision','Type','Description','ChooseType','Cancel','Save'].map(k=>nodes[k]);},showModal(){},close(){this.onclose?.();},remove(){}};},
  openLookup:async(table,label,callback)=>{assert.equal(table,'AZ1028');return callback({key:choice});}};
 vm.createContext(context);vm.runInContext(fs.readFileSync('outputs/prototype/web/add_field.js','utf8'),context);
 const instance={dirty:false,discardCalls(){},async runCallAction(action,phase,input){requests.push(input);return {value:input.stage==='type'?types[input.fieldType]:{message:'Created'}};}};
 for(const code of ['J0','B0','CT','I0','N2']){
  const pending=context.handleAddFieldInteraction(instance,'action',{table:'AZ1797',title:'Fixture'});const n=dialog.nodes;
  choice='C0';await n.ChooseType.onclick();assert.equal(n.LengthRow.hidden,false);assert.equal(n.PrecisionRow.hidden,true);
  choice='N2';await n.ChooseType.onclick();assert.equal(n.LengthRow.hidden,false);assert.equal(n.PrecisionRow.hidden,false);assert.equal(n.Precision.required,true);
  choice=code;await n.ChooseType.onclick();
  const numeric=code==='N2';assert.equal(n.LengthRow.hidden,!numeric);assert.equal(n.Length.disabled,!numeric);assert.equal(n.PrecisionRow.hidden,!numeric);assert.equal(n.Precision.disabled,!numeric);
  n.Description.value='Field '+code;if(numeric){n.Length.value='8';n.Length.oninput();n.Precision.value='0';assert.equal(n.Precision.max,9);}
  await n.Form.onsubmit({preventDefault(){}});await pending;
  const request=requests.at(-1);assert.equal(request.length,numeric?8:null);assert.equal(request.precision,numeric?0:null);
 }
 console.log('PASS: type switching shows/requires only relevant dimensions; date, Boolean, TEXT and integer omit dimensions; decimal preserves zero precision and SQL limit.');
})().catch(e=>{console.error(e);process.exit(1);});
