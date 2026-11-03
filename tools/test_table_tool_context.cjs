'use strict';
const fs=require('fs'),vm=require('vm'),assert=require('assert');
const source=fs.readFileSync('outputs/prototype/web/frame_commands.js','utf8');
const code=source.slice(source.indexOf('async function dispatchFrameCommand('),source.indexOf("document.addEventListener('keydown'"));
(async()=>{
 for(const [routine,dirty,expectedReset] of [['DATA_MAINTENANCE:ADD_FIELD',false,true],['DATA_MAINTENANCE:SETUP_KEYS',false,true],['DATA_MAINTENANCE:ADD_FIELD',true,false],['OTHER',false,false]]){
  let resets=0,launches=0;const action={id:'button',operation:'backend',extraRoutine:routine};
  const instance={dirty,callContext:'expired',definition:{commands:[action]},discardCalls(){resets++;this.callContext=null;},async runCallAction(){launches++;assert.equal(this.callContext,expectedReset?null:'expired');}};
  const context={frameCommandBusy:false,activeFrame:instance,captureFrame:()=>true,renderFrameCommands(){},post:async()=>({action}),status:s=>{throw Error(s);},model:{fields:[]}};
  vm.createContext(context);vm.runInContext(code,context);await context.dispatchFrameCommand('button');assert.equal(resets,expectedReset?1:0);assert.equal(launches,1);assert.equal(context.frameCommandBusy,false);
 }
 console.log('PASS: clean Add Field/Setup keys start a fresh call context; unsaved state and unrelated callers retain theirs.');
})().catch(e=>{console.error(e);process.exit(1);});
