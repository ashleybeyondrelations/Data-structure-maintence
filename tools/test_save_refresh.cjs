'use strict';
const fs=require('fs'),vm=require('vm'),assert=require('assert');
const source=fs.readFileSync('outputs/prototype/web/app.js','utf8');
const code=source.slice(source.indexOf('async function saveFrameRecord('),source.indexOf('async function saveNativeRecord('));
(async()=>{
 const events=[],requests=[],releases=[];
 const instance={definition:{id:'AZ1001MASTER'},key:'AA1001',values:{},touched:new Set(),recordValues:()=>({}),evaluate:async e=>{events.push(e);},backendDirty:false};
 const context={activeFrame:instance,captureFrame:()=>true,status:s=>events.push(s),syncFrame:()=>{},post:async()=>({key:'AA1001',metadataChanged:true}),frameInstances:new Map(),inDetailsEditor:()=>false,
  fetchFrameDefinition:()=>{requests.push('definition');return new Promise(r=>releases.push(()=>r({id:'AZ1001MASTER'})));},
  api:url=>{requests.push(url);return new Promise(r=>releases.push(()=>r({})));},applicationNav:()=>{},listScreens:()=>{}};
 vm.createContext(context);vm.runInContext(code,context);
 const saving=context.saveFrameRecord('save');await new Promise(setImmediate);
 assert.deepEqual(requests,['definition','/api/menu','/api/screens']);assert(events.includes('Saving record…'));assert(events.includes('Record saved. Refreshing the screen and browser…'));
 releases.forEach(r=>r());const result=await saving;assert.equal(result.key,'AA1001');assert(events.includes('saved'));
 assert.equal(events.at(-1),'Record saved to the database.');
 console.log('PASS: metadata refresh requests start together, saved evaluation waits for refresh, progress reports persistence separately.');
})().catch(e=>{console.error(e);process.exit(1);});
