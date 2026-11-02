const fs=require('fs'),vm=require('vm'),assert=require('node:assert/strict');
const src=fs.readFileSync(__dirname+'/web/app.js','utf8');
const load=src.slice(src.indexOf('async function load('),src.indexOf('async function repaintFrame('));
const warning=src.slice(src.indexOf('function warnFrameLaunch('),src.indexOf('async function enterStudio('));
async function scenario(screen,fail,tab=null){
 const elements=new Map();const get=id=>{if(!elements.has(id))elements.set(id,{value:'search stays',textContent:'',classList:{add(){},remove(){}},open:false,showModal(){this.open=true},close(){this.open=false}});return elements.get(id)};
 const original={definition:{id:'OLD'},key:'old',evaluate:async()=>true};
 const context={currentRoute:{screen,frameAction:tab?{tab}:null},activeFrame:original,browserOffset:25,$:get,captureFrame(){},api:async()=>{if(fail)throw Error('Missing reference data');return {id:screen,panels:[{id:screen+"001000"}]}},frameInstances:new Map(),FrameInstance:class{constructor(d,k){this.definition=d;this.key=k}async evaluate(){return true}},syncFrame(){},showPane(id){context.pane=id},appMode:'run',listScreens(){},status(){},encodeURIComponent};
 vm.createContext(context);vm.runInContext(load+warning,context);await context.openRuntimeRecord('selected');
 if(fail||!screen||tab==="999999"){assert.equal(context.activeFrame,original);assert.equal(context.pane,'runtimeBrowser');assert.equal(get('frameLaunchWarning').open,true);assert.equal(get('browserSearch').value,'search stays');assert.equal(context.browserOffset,25);}
 else {assert.equal(context.pane,'screenStudio');assert.equal(context.activeFrame.key,'selected');if(tab&&Number(tab)!==0)assert.equal(context.activeFrame.selectedPanel,screen+tab);assert.equal(get('frameLaunchWarning').open,false)}
}
(async()=>{await scenario(null,false);await scenario('AA9001MASTER',true);await scenario('AA9001MASTER',false);await scenario('AA9001MASTER',false,'001000');await scenario('AA9001MASTER',false,'999999');await scenario('AA9001MASTER',false,'000000');console.log('Launch UI: missing target, missing references, valid launch and preserved browser state passed')})().catch(e=>{console.error(e);process.exit(1)});
