'use strict';
const fs=require('fs'),vm=require('vm'),assert=require('assert');
const source=fs.readFileSync('outputs/prototype/web/frame_commands.js','utf8');
const code=source.slice(source.indexOf('async function dispatchFrameCommand('),source.indexOf("document.addEventListener('keydown'"));
(async()=>{
 for(const [closeOnSave,backendDirty,postSaveErrors,expected] of [[false,false,[],false],[true,false,[],true],[true,true,[],false],[true,false,['failed hook'],false]]){
  const action={id:'save',operation:'save'};let saves=0,closes=0;
  const instance={dirty:false,backendDirty,definition:{commands:[action],commandPolicy:{closeOnSave}},async runLifecycle(phase){assert.equal(phase,'close');}};
  const context={frameCommandBusy:false,activeFrame:instance,captureFrame:()=>true,renderFrameCommands(){},post:async()=>({action}),status:s=>{throw Error(s);},model:{fields:[]},saveFrameRecord:async()=>{saves++;return {postSaveErrors};},closeCurrentFrame(){closes++;}};
  vm.createContext(context);vm.runInContext(code,context);await context.dispatchFrameCommand('save');assert.equal(saves,1);assert.equal(closes,expected?1:0);assert.equal(context.frameCommandBusy,false);
 }
 console.log('PASS: closeOnSave=false saves without closing; true closes normally; pending changes/post-save errors keep the frame open.');
})().catch(e=>{console.error(e);process.exit(1);});
