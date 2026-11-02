const fs=require('fs'),vm=require('vm'),assert=require('node:assert/strict');
const app=fs.readFileSync(__dirname+'/web/app.js','utf8');
const controls=fs.readFileSync(__dirname+'/web/controls.js','utf8');
const messages=[],calls=[],nodes={Details:{},backToBrowser:{}};
const original={definition:{id:'AA9001MASTER'}},doc={id:'AA9001MASTER',header:'AA9001TABCTL',screens:{},tabs:[]};
const c={screenDesign:{doc,dirty:true,targetScreen:doc.header},activeFrame:original,currentRoute:'origin',screenDesignerReturn:()=>{},sd:id=>nodes[id],$:id=>nodes[id],sdMessage:s=>messages.push(s),status:s=>messages.push(s),captureFrame:()=>true,updateStudioTools:()=>{},syncFrame:()=>{},sdRender:()=>{},load:async(...args)=>{calls.push(args);c.activeFrame={dirty:false};return true;},openScreenDesigner:async id=>{calls.push(['gui',id]);c.screenDesign={doc,dirty:false};}};
vm.createContext(c);vm.runInContext(app.slice(app.indexOf('let editorContext=null;'),app.indexOf("$('detailsToGui').onclick")),c);vm.runInContext(controls,c);
(async()=>{
 await c.switchToDetailsEditor();assert.equal(calls.length,0);assert.match(messages.pop(),/Save your GUI/);
 c.screenDesign.dirty=false;await c.switchToDetailsEditor();assert.equal(calls[0][0],'AZ1033WEBMET');assert.equal(calls[0][2],doc.header);
 c.activeFrame.dirty=true;await c.switchToGuiEditor();assert.equal(calls.length,1);assert.match(messages.pop(),/Save your Details/);
 c.activeFrame.dirty=false;await c.switchToGuiEditor();assert.equal(c.activeFrame,original);assert.equal(calls[1][1],doc.id);assert.equal(c.screenDesign.targetScreen,doc.header);
 for(const kind of ['boolean','radio'])for(const raw of ['0','1',false,true]){const input={value:'',checked:false,tagName:'INPUT',removeAttribute:()=>{},setCustomValidity:()=>{}};const field={ui:{kind}};c.writeTypedValue(field,input,raw);assert.equal(c.readTypedValue(field,input),raw);input.checked=!input.checked;assert.equal(c.readTypedValue(field,input),input.checked);}
 console.log('PASS: GUI/Details context round trip, unsaved-change guards, and unchanged checkbox/radio encoding preservation.');
})().catch(e=>{console.error(e);process.exit(1)});
