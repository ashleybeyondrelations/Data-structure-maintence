const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
class Node{
 constructor(tag,cls='',text=''){this.tagName=tag;this.className=cls;this.textContent=text;this.children=[];this.dataset={};this.style={};this.isConnected=true;this.classList={toggle(){}};}
 append(...nodes){this.children.push(...nodes);}replaceChildren(...nodes){this.children=[...nodes];}setAttribute(){}addEventListener(){}
 querySelectorAll(selector){return selector==='button'?this.children.filter(n=>n.tagName==='button'):[];}
}
async function check(response,key,table='AZ1318'){
 const jobs=[],instance={key,definition:{id:'AZ1018MASTER',title:'Browser'},embeddedSelections:{}};
 const ctx={el:(...args)=>new Node(...args),activeFrame:instance,sessionUser:{studio:false},post:async()=>response,queueMicrotask:f=>jobs.push(f),effectiveColumns:()=>[],tableHead:()=>[],applyTableLayout(){},setTimeout,clearTimeout};
 vm.createContext(ctx);vm.runInContext(fs.readFileSync('outputs/prototype/web/embedded.js','utf8'),ctx);
 const root=ctx.createEmbeddedBrowser({id:'columns',title:'Columns',table,browser:table+'MASTER'},instance);await jobs.shift()();
 const button=root.children[0].children[1].children[0];assert.equal(button.textContent,table==='AZ1318'?'Add column':'Add record');return {root,button};
}
(async()=>{
 let ui=await check({reason:'Open an existing parent record to browse related records.',rows:[]},'');assert.equal(ui.button.disabled,true);assert.match(ui.button.title,/Save the Browser/);
 const action={id:'CREATE','kind':'frame',containerKey:'AZ1318MASTER',create:true,requiresSelection:false,reason:null};
 ui=await check({rows:[],total:0,contextToken:'scope',route:{frameActions:[action]}},'AZ1018MASTER');assert.equal(ui.button.disabled,false);assert.equal(ui.root.children[1].children.length,0,'Do not duplicate Create in the toolbar');
 ui=await check({rows:[],total:0,contextToken:'scope',route:{frameActions:[{...action,reason:'This tab is read-only.'}]}},'AZ1018MASTER');assert.equal(ui.button.disabled,true);assert.match(ui.button.title,/read-only/);
 for(const table of ['AZ1312','AZ1918']){ui=await check({rows:[],total:0,contextToken:'scope',route:{frameActions:[{...action,containerKey:table+'MASTER'}]}},'AZ1018MASTER',table);assert.equal(ui.button.disabled,false);assert.equal(ui.button.textContent,'Add record');}
 console.log('PASS: Add column remains visible for empty lists and unsaved parents, follows permissions, and avoids a duplicate Create tool.');
})().catch(e=>{console.error(e);process.exitCode=1;});
