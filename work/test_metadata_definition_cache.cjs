const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict');
const app=fs.readFileSync('outputs/prototype/web/app.js','utf8');
const source=app.slice(app.indexOf('async function fetchFrameDefinition('),app.indexOf('\nfunction syncFrame('));
let metadataVersion='v1',accessVersion='a1',reads=0;
const ctx={frameDefinitions:new Map(),requestedFrameMode:()=> 'desktop',api:async path=>path==='/api/metadata-version'?{metadataVersion,accessVersion}:(reads++,{id:'TEST',metadataVersion})};
vm.createContext(ctx);vm.runInContext(source,ctx);
(async()=>{const first=await ctx.fetchFrameDefinition('TEST');assert.equal(await ctx.fetchFrameDefinition('TEST'),first);assert.equal(reads,1);metadataVersion='v2';assert.notEqual(await ctx.fetchFrameDefinition('TEST'),first);assert.equal(reads,2);accessVersion='a2';await ctx.fetchFrameDefinition('TEST');assert.equal(reads,3);console.log('PASS: browser definitions reused until metadata/access change; no repeated definition reload for unchanged versions.');})();
const menuSource=app.slice(app.indexOf('async function showMenu('),app.indexOf('function renderCurrentMenu('));
let menuVersion='m1',menuReads=0,rendered=0;
const menuCtx={sessionUser:{username:'test'},menuRequest:0,menuAccessVersion:'access',menuGraph:{metadataVersion:'m1',root:'ROOT',pages:{ROOT:{}}},
 api:async path=>path==='/api/metadata-version'?{metadataVersion:menuVersion,accessVersion:'access'}:(menuReads++,{metadataVersion:menuVersion,root:'ROOT',pages:{ROOT:{}}}),
 applicationNav(){},renderCurrentMenu(){rendered++;},$:()=>({textContent:''})};
vm.createContext(menuCtx);vm.runInContext(menuSource,menuCtx);
(async()=>{await menuCtx.showMenu('ROOT');await menuCtx.showMenu('ROOT');assert.equal(menuReads,0);menuVersion='m2';await menuCtx.showMenu('ROOT');assert.equal(menuReads,1);assert.equal(rendered,3);console.log('PASS: menu navigation reuses unchanged graph and reloads after detected metadata change.');})();
