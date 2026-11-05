const vm=require('vm'),fs=require('fs'),assert=require('assert/strict');
function harness(key='EXISTING'){
 const definition={id:'AZ1001MAIN',metadataVersion:1,accessVersion:1,panels:[],screens:{h:{fields:[]}}},calls=[];let message='';
 const c={menuGraph:null,allScreens:null,EventTarget,CustomEvent:globalThis.CustomEvent,api:async path=>path==='/api/metadata-version'?{metadataVersion:2,accessVersion:1}:{},fetchFrameDefinition:async()=>({...definition,metadataVersion:2}),post:async(path,body)=>{calls.push([path,body]);if(path==='/api/frame/evaluate')return {values:{},recordKeys:{AZ1001:'EXISTING'},recordVersions:{AZ1001:'new'},controls:{},descriptions:{},callContext:'renewed'};if(path==='/api/frame/call-action')return {metadataChanged:true,value:{message:'Schema verified.'},changes:{},backendDirty:false,callContext:'old'};return {};},applicationNav(){},listScreens(){},captureFrame:()=>true,syncFrame(){},status:s=>message=s};
 vm.createContext(c);vm.runInContext(fs.readFileSync('outputs/prototype/web/frames.js','utf8')+'\nthis.Frame=FrameInstance;',c);const frame=new c.Frame(definition,key);frame.callContext='old';c.activeFrame=frame;return {frame,calls,message:()=>message};
}
(async()=>{
 let h=harness();await h.frame._evaluate('repaint');assert.equal(h.calls.find(x=>x[0]==='/api/frame/evaluate')[1].callContext,null);assert.equal(h.frame.callContext,'renewed');
 h=harness();h.frame.values={field:'unsaved'};h.frame.original={field:'original'};await assert.rejects(h.frame._evaluate('repaint'),/while you were editing/);assert.equal(h.frame.callContext,'old');assert.equal(h.calls.length,0);
 h=harness('');await h.frame._evaluate('repaint');assert.equal(h.calls.find(x=>x[0]==='/api/frame/evaluate')[1].callContext,'old','new child scope must not be discarded automatically');
 h=harness();await h.frame.runCallAction('update-schema');assert.equal(h.frame.callContext,'renewed');assert.equal(h.message(),'Schema verified.');assert.ok(h.calls.some(x=>x[0]==='/api/frame/evaluate'));
 console.log('PASS: clean saved forms renew metadata contexts; dirty edits and new child contexts are preserved; schema calls renew before the next action and show returned status.');
})().catch(e=>{console.error(e);process.exitCode=1;});
