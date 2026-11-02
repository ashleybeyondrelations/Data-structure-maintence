const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const text=fs.readFileSync('outputs/prototype/web/app.js','utf8');
const source=text.slice(text.indexOf('async function load('),text.indexOf('async function repaintFrame('));
let created=0;
const definition={id:'TESTMASTER',panels:[]},instances=new Map(),existing={dirty:false,definition,evaluate:async()=>{throw Error('Reused blank instance');}};
instances.set('TESTMASTER\0',existing);
const context={currentRoute:{id:'test'},frameInstances:instances,activeFrame:null,appMode:'run',captureFrame:()=>true,requestedFrameMode:()=> 'desktop',api:async()=>definition,$:()=>({classList:{add(){},remove(){}}}),window:{confirm:()=>true},syncFrame(){},showPane(){},listScreens(){},warnFrameLaunch(s){throw Error(s)},status(s){throw Error(s)},FrameInstance:class{constructor(d,k){created++;this.definition=d;this.key=k;}async evaluate(event){assert.equal(event,'new');}}};
vm.createContext(context);vm.runInContext(source,context);
(async()=>{assert.equal(await context.load('TESTMASTER',false,'',true,{create:true}),true);assert.equal(created,1);assert.notEqual(context.activeFrame,existing);const first=context.activeFrame;first.dirty=true;context.window.confirm=()=>false;assert.equal(await context.load('TESTMASTER',false,'',true,{create:true}),false);assert.equal(context.activeFrame,first);assert.equal(created,1);context.window.confirm=()=>true;assert.equal(await context.load('TESTMASTER',false,'',true,{create:true}),true);assert.equal(created,2);assert.equal(context.activeFrame.key,'');console.log('PASS: fresh blank form, discard cancellation, and fresh retry.');})();
