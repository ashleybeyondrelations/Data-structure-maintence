const fs=require('fs'),vm=require('vm'),assert=require('node:assert/strict');
vm.runInThisContext(fs.readFileSync(__dirname+'/web/layout_metrics.js','utf8'));
const outer={id:'outer',x:0,y:0,width:500,height:400},inner={id:'inner',x:16,y:20,width:300,height:200};
let result=screenRenderPanels([],[outer,inner]);assert(result.every(p=>p.empty&&p.height===0));assert.equal(screenFrameSize([],[outer,inner]).height,0);
result=screenRenderPanels([],[outer,inner],{editor:true});assert(result.every(p=>p.height===24));assert.equal(result[1].parent,'outer');assert.equal(outer.height,400);
const field={x:40,y:60,width:10,label:'Name',panelRefs:{horizontal:'inner'}};
result=screenRenderPanels([field],[outer,inner]);assert(result.every(p=>!p.empty));assert.equal(result[1].height,73);
result=screenRenderPanels([{...field,removed:true}],[outer,inner]);assert(result.every(p=>p.empty));
result=screenRenderPanels([],[outer,inner],{objects:[{geometry:{x:32,y:40,width:200,height:100}}]});assert(result.every(p=>!p.empty));
result=screenRenderPanels([],[outer,inner],{objects:[{hidden:true,geometry:{x:32,y:40,width:200,height:100}}]});assert(result.every(p=>p.empty));
assert.equal(screenFieldGeometry(field).labelAnchor,'right');assert.equal(screenFieldGeometry({...field,unpinned:true}).labelAnchor,'left');
console.log('PASS: empty runtime collapse, editor drag target, parent hierarchy, lookup occupancy, removed/hidden content, pinned default and explicit unpin.');
const designer=fs.readFileSync(__dirname+'/web/screen_designer.js','utf8'),start=designer.indexOf('function sdAdd('),end=designer.indexOf('\nfunction sdMove(',start),context={screenDesign:{doc:{screens:{TEST:{fields:[],panels:[]}}}},designerLibrary:{controls:[{id:'INPUTE'}]},sdChange:f=>f(),sdNew:()=> 'new-field',sdSetFieldPanel:()=>{},sdMessage:()=>{}};vm.createContext(context);vm.runInContext(designer.slice(start,end),context);context.sdAdd({kind:'field',item:{id:'AA1001A001',label:'Test',control:'INPUTE',width:12}},'TEST',160,76);assert.equal(context.screenDesign.doc.screens.TEST.fields[0].unpinned,false);console.log('PASS: dropping a new field creates pinned metadata.');

result=screenRenderPanels([{...field,unpinned:true,labelY:145,descY:160,descHidden:false}],[outer,inner]);assert.equal(result[1].height,171);assert.equal(result[0].height,203);
result=screenRenderPanels([field],[outer,inner],{editor:true});assert.equal(result[1].height,200);
console.log('PASS: populated panels fit content, independent descriptions, nested padding, unchanged populated editor dimensions.');
