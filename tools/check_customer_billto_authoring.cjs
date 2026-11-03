const fs=require('fs'),assert=require('node:assert/strict'),{chromium}=require(process.env.PLAYWRIGHT_MODULE);
(async()=>{const c=JSON.parse(fs.readFileSync(0,'utf8')),browser=await chromium.launch({executablePath:'/snap/bin/chromium',headless:true,args:['--no-sandbox']});const p=await browser.newPage({viewport:{width:1600,height:1050}});p.setDefaultTimeout(180000);p.on('dialog',d=>d.accept());const errors=[];p.on('pageerror',e=>errors.push(e.message));
const input=key=>p.locator('#fields [data-field="'+key+'"]');async function settle(){await p.evaluate(async()=>{if(activeFrame?.focusPending)await activeFrame.focusPending;if(activeFrame?.pendingEvaluation)await activeFrame.pendingEvaluation;});await p.waitForTimeout(150);}
async function fill(key,value){await input(key).fill(String(value));await input(key).press('Tab');await settle();}
async function check(key,value){await input(key).setChecked(value);await input(key).press('Tab');await settle();}
async function open(route){await p.evaluate(id=>openRoute(id),route);await p.locator('#runtimeBrowser:not([hidden])').waitFor();}
async function create(route,table){await open(route);const a=await p.evaluate(()=>currentRoute.frameActions.find(a=>a.recordOperation==='new'&&!a.reason));await p.locator('#browserToolbar [data-action-id="'+a.id+'"]').click();await p.waitForFunction(table=>activeFrame?.definition.table===table&&!frameCommandBusy,table);await p.locator('#tabs').getByRole('button',{name:'Definition',exact:true}).click();await settle();}
async function save(){const response=p.waitForResponse(r=>r.url().endsWith('/api/records/save'));await p.locator('[data-operation="save"]').first().click();const r=await response;assert.equal(r.status(),200,await r.text());await p.waitForFunction(()=>!frameCommandBusy);}
async function select(table){await open(c.tableRoute);await p.locator('#browserSearch').fill(table);await p.waitForFunction(table=>browserRecords.some(r=>r.key===table),table);await p.locator('#browserRows tr[data-key="'+table+'"]').click();}
async function tool(label){const a=await p.evaluate(label=>currentRoute.frameActions.find(a=>a.label===label),label);const response=p.waitForResponse(r=>r.url().endsWith('/api/toolbar/launch'));await p.locator('#browserToolbar [data-action-id="'+a.id+'"]').click();const r=await response;assert.equal(r.status(),200,await r.text());const value=await r.json();await p.waitForFunction(()=>!toolbarBusy);return value.backendResult.value;}
try{
await p.goto('http://127.0.0.1:8766/');await p.locator('#username').fill(c.username);await p.locator('#password').fill(c.password);await p.locator('#signinButton').click();await p.locator('#appSplash').waitFor({state:'hidden'});
for(const table of c.tables){
 console.log('UI: create',table.id,table.sqlName,'from',table.reference);
 await create(c.tableRoute,'AZ1001');for(const [key,value] of [['C000',table.id.slice(0,2)],['C001',table.id.slice(2)],['A001',table.title],['A090',table.charset],['A091',table.collation]])await fill('AZ1001'+key,value);assert.equal(await input('AZ1001A003').inputValue(),table.sqlName);await save();
 for(const field of table.fields){
  console.log('UI: add',table.id+field.code,field.name,field.sqlType);
  await create(c.fieldRoute,'AZ1002');for(const [key,value] of [['C000',table.id.slice(0,2)],['C001',table.id.slice(2)],['C002',field.code],['A001',field.label],['A002',field.fieldType],['A003',field.name],['N002',field.width],['N005',field.scale]])await fill('AZ1002'+key,value);
  await check('AZ1002N036',false);await check('AZ1002N035',field.required);await save();
 }
 await select(table.id);console.log('UI: update schema',table.id);let result=await tool('Update schema');assert.equal(result.updated,true);assert.equal(result.changes,1);console.log('UI: build interface',table.id);result=await tool('Build interface');assert.equal(result.editor,table.id+'MASTER');
 const route=await p.evaluate(id=>Object.values(menuGraph.pages).flatMap(p=>p.items).find(item=>item.kind==='browser'&&item.table===id)?.id,table.id);assert.ok(route);await open(route);const action=await p.evaluate(()=>currentRoute.frameActions.find(a=>a.recordOperation==='new'&&!a.reason));await p.locator('#browserToolbar [data-action-id="'+action.id+'"]').click();await p.waitForFunction(id=>activeFrame?.definition.id===id&&!frameCommandBusy,table.id+'MASTER');
 for(const [code,value] of Object.entries(table.sample))await fill(table.id+code,value);await save();await open(route);assert.match(await p.locator('#browserCount').innerText(),/1 records/);console.log('PASS: visible UI created table/fields/schema/browser/editor and saved one sample for',table.id);
}
assert.deepEqual(errors,[]);
} catch(e){console.error('STATE',await p.evaluate(()=>({status:document.getElementById('status')?.textContent,browser:document.getElementById('browserStatus')?.textContent,frame:activeFrame?.definition.id,values:activeFrame?.values})));await p.screenshot({path:c.failureScreenshot,fullPage:true});throw e;}finally{await browser.close();}})().catch(e=>{console.error(e);process.exit(1)});
