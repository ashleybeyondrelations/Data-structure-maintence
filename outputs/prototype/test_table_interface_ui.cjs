const fs=require('fs'),assert=require('node:assert/strict');
const {chromium}=require(process.env.ERP_PLAYWRIGHT_MODULE||process.env.HOME+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{const c=JSON.parse(fs.readFileSync(0,'utf8')),b=await chromium.launch({executablePath:process.env.ERP_CHROMIUM_BIN||'/snap/bin/chromium',headless:true,args:['--no-sandbox']});try{
 const p=await b.newPage({viewport:{width:1440,height:1000}});p.setDefaultTimeout(60000);const errors=[];p.on('pageerror',e=>errors.push(e.message));p.on('dialog',d=>d.accept());
 await p.goto('http://127.0.0.1:8766/');await p.locator('#username').fill(c.username);await p.locator('#password').fill(c.password);await p.locator('#signinButton').click();await p.waitForFunction(()=>menuGraph!==null);
 const route=c.route;assert.ok(route,'Tables browser route');
 await p.evaluate(id=>openRoute(id),route);await p.locator('#browserSearch').fill(c.table);const row=p.locator('#browserRows tr[data-key="'+c.table+'"]');await row.waitFor();await row.click();
 const build=p.locator('#browserToolbar button').filter({hasText:'Build interface'});await build.click();const dialog=p.locator('#tableInterfaceDialog');await dialog.waitFor();assert.ok((await dialog.textContent()).includes(c.field));
 await dialog.getByRole('button',{name:'Cancel',exact:true}).click();await dialog.waitFor({state:'detached'});
 await build.click();await dialog.waitFor();await dialog.locator('[data-option="addScreenFields"]').uncheck();await dialog.locator('[data-option="addBrowserFields"]').uncheck();await dialog.getByRole('button',{name:'Build interface',exact:true}).click();await dialog.waitFor({state:'detached'});
 assert.ok((await p.locator('#browserStatus').textContent()).includes('No menu entry was added'));
 await build.click();await dialog.waitFor();assert.ok((await dialog.textContent()).includes(c.field),'Skip leaves field available for a later build');await dialog.getByRole('button',{name:'Build interface',exact:true}).click();await dialog.waitFor({state:'detached'});
 await build.click();await dialog.waitFor();assert.equal(await dialog.locator('[data-option="addScreenFields"]').isDisabled(),true);assert.equal(await dialog.locator('[data-option="addBrowserFields"]').isDisabled(),true);await dialog.getByRole('button',{name:'Cancel',exact:true}).click();
 assert.ok(await p.evaluate(id=>load(id,false,'',true,{create:true}),c.table+'MASTER'));
 for(const [code,value] of [['C000','THREE'],['A001','Saved from generated screen']]){
  const id=await p.evaluate(key=>Object.values(activeFrame.definition.screens).flatMap(s=>s.fields).find(f=>f.key===key).id,c.table+code);await p.locator('#'+id).fill(value);
 }
 const saved=p.waitForResponse(r=>r.url().endsWith('/api/records/save')&&r.request().method()==='POST');await p.locator('[data-operation="save"]').click();assert.equal((await saved).status(),200);await p.waitForFunction(()=>!frameCommandBusy);
 assert.deepEqual(errors,[]);console.log('PASS: real Tables toolbar opens rebuild choices; Cancel, skip, later add and repeat all work without JavaScript errors; generated Save persists a new record.');
}finally{await b.close();}})().catch(e=>{console.error(e);process.exit(1);});
