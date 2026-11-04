const fs=require('fs'),assert=require('node:assert/strict');const {chromium}=require(process.env.ERP_PLAYWRIGHT_MODULE||process.env.HOME+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{const c=JSON.parse(fs.readFileSync(0,'utf8')),b=await chromium.launch({executablePath:process.env.ERP_CHROMIUM_BIN||'/snap/bin/chromium',headless:true,args:['--no-sandbox']});try{
 const p=await b.newPage({viewport:{width:1500,height:1000}});p.setDefaultTimeout(60000);const errors=[];p.on('pageerror',e=>errors.push(e.message));p.on('dialog',d=>d.accept());
 await p.goto('http://127.0.0.1:8766/');await p.locator('#username').fill(c.username);await p.locator('#password').fill(c.password);await p.locator('#signinButton').click();await p.waitForFunction(()=>menuGraph!==null);
 await p.evaluate(id=>openScreenDesigner(id.padEnd(12,' ')),c.container);assert.equal(await p.evaluate(()=>screenDesign.doc.id),c.container);
 await p.locator('#sdSearch').fill(c.drag);const source=p.locator('#sdPalette .sd-palette-card').filter({hasText:c.drag});await source.waitFor();await source.dragTo(p.locator('#sdCanvas .sd-tab-strip'));
 await p.waitForFunction(id=>screenDesign.doc.tabs.some(t=>t.screen===id),c.drag);assert.equal(await p.evaluate(()=>screenDesign.targetScreen),c.drag);
 const saved=p.waitForResponse(r=>r.url().includes('/api/designer/save')&&r.request().method()==='POST');await p.locator('#sdSave').click();assert.equal((await saved).status(),200);await p.waitForFunction(()=>!screenDesign.dirty&&!screenDesign.saving);
 await p.locator('#sdDetails').click();await p.locator('#screenStudio:not([hidden])').waitFor();assert.equal(await p.evaluate(()=>activeFrame.definition.id),'AZ1033WEBMET');assert.equal(await p.evaluate(()=>activeFrame.key.trim()),c.drag);
 await p.locator('#detailsFrame').selectOption(c.content);await p.waitForFunction(id=>activeFrame.key.trim()===id,c.content);await p.locator('#detailsFrame').selectOption(c.drag);await p.waitForFunction(id=>activeFrame.key.trim()===id,c.drag);
 await p.locator('#detailsToGui').click();await p.locator('#screenDesigner:not([hidden])').waitFor();assert.equal(await p.evaluate(()=>screenDesign.targetScreen),c.drag);
 await p.locator('#sdDetails').click();await p.locator('#screenStudio:not([hidden])').waitFor();assert.equal(await p.evaluate(()=>activeFrame.key.trim()),c.drag);assert.deepEqual(errors,[]);
 console.log('PASS: real AA1001 frame drag, padded container open, save/reload, Details content selection and repeated GUI/Details switching.');
}finally{await b.close();}})().catch(e=>{console.error(e);process.exit(1);});
