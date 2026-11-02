const fs=require('fs'),assert=require('node:assert/strict');
const {chromium}=require('/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{
 const credentials=JSON.parse(fs.readFileSync(0,'utf8'));
 const browser=await chromium.launch({executablePath:'/snap/bin/chromium',headless:true,args:['--no-sandbox']});
 try{
 const page=await browser.newPage({viewport:{width:1440,height:1000}}),errors=[];page.on('pageerror',e=>errors.push(e.message));
 await page.goto('http://127.0.0.1:8766/');await page.locator('#username').fill(credentials.username);await page.locator('#password').fill(credentials.password);await page.locator('#signinButton').click();await page.locator('#menuCards button').first().waitFor({timeout:60000});
 const menus=await page.evaluate(async()=>await(await fetch('/api/menu')).json());
 const route=Object.values(menus.pages).flatMap(p=>p.items).find(i=>i.kind==='browser'&&i.table==='AZ1790');assert.ok(route);
 await page.locator('#menuSearch').fill(route.title);await page.locator('[data-menu-id="'+route.id+'"]').click();await page.locator('#browserRows tr[data-key]').first().waitFor();
 assert.match(await page.locator('#browserSelectionCount').innerText(),/^0 selected/);
 const buttons=page.locator('#browserToolbar button[data-action-id]');assert.ok(await buttons.count()>1);
 const action=route.frameActions.find(a=>a.requiresSelection&&!a.reason&&!a.defaultOnly);assert.ok(action);
 const tool=page.locator('#browserToolbar [data-action-id="'+action.id+'"]');assert.equal(await tool.isDisabled(),true);
 const rows=page.locator('#browserRows tr[data-key]');assert.ok(await rows.count()>1);
 await rows.nth(0).click();assert.equal(await tool.isEnabled(),true);const key=await rows.nth(0).getAttribute('data-key');
 await rows.nth(1).click({modifiers:['Control']});assert.match(await page.locator('#browserSelectionCount').innerText(),/^2 selected/);assert.equal(await tool.isDisabled(),true);
 await rows.nth(2).click({modifiers:['Shift']});assert.match(await page.locator('#browserSelectionCount').innerText(),/^2 selected/);
 await rows.nth(0).click();await page.evaluate(()=>renderBrowser());assert.ok(await page.locator('tr.selected-record').count()===1);
 await page.screenshot({path:'outputs/browser-toolbar-preview.png'});await page.setViewportSize({width:390,height:844});assert.ok(await page.evaluate(()=>document.documentElement.scrollWidth<=window.innerWidth),'No page-level horizontal overflow');await page.screenshot({path:'outputs/browser-toolbar-narrow-preview.png'});await page.setViewportSize({width:1440,height:1000});
 await tool.click();await page.locator('#screenStudio').waitFor({state:'visible'});assert.equal(await page.evaluate(()=>activeFrame.key),key);
 await page.locator('#backToBrowser').click();await page.locator('#runtimeBrowser').waitFor({state:'visible'});await page.waitForFunction(()=>document.querySelectorAll('#browserRows tr.selected-record').length===1);
 await page.locator('#browserRows tr[data-key]').first().dblclick();await page.locator('#screenStudio').waitFor({state:'visible'});await page.locator('#backToBrowser').click();await page.locator('#browserRows tr[data-key]').first().focus();await page.keyboard.press('Enter');await page.locator('#screenStudio').waitFor({state:'visible'});await page.locator('#backToBrowser').click();await page.locator('#runtimeBrowser').waitFor({state:'visible'});
 // The server, not client metadata, resolves the action target and selection rules.
 const denied=await page.evaluate(async()=>{const r=await fetch('/api/toolbar/launch',{method:'POST',headers:{'Content-Type':'application/json','X-CSRF-Token':sessionUser.csrf},body:JSON.stringify({route:currentRoute.id,action:'FORGED',keys:[]})});return r.status;});assert.equal(denied,403);
 const ambiguous=await page.evaluate(async(id)=>{const r=await fetch('/api/toolbar/launch',{method:'POST',headers:{'Content-Type':'application/json','X-CSRF-Token':sessionUser.csrf},body:JSON.stringify({route:currentRoute.id,action:id,keys:[]})});return r.status;},action.id);assert.equal(ambiguous,400);
 await page.locator('#browserSearch').fill('no-such-record-toolbar-check');await page.waitForFunction(()=>document.querySelectorAll('#browserRows tr[data-key]').length===0);assert.match(await page.locator('#browserSelectionCount').innerText(),/^0 selected/);
 const nativeRoute=Object.values(menus.pages).flatMap(p=>p.items).find(i=>i.table==='AZ1790'&&i.kind==='browser');assert.ok(nativeRoute);
 await page.locator('#homeNav').click();await page.locator('#menuSearch').fill(nativeRoute.title);await page.locator('[data-menu-id="'+nativeRoute.id+'"]').click();await page.locator('#browserRows tr[data-key]').first().waitFor();
 const newAction=nativeRoute.frameActions.find(a=>a.create&&!a.reason);assert.ok(newAction);await page.locator('#browserToolbar [data-action-id="'+newAction.id+'"]').click();await page.locator('#screenStudio').waitFor({state:'visible'});assert.equal(await page.evaluate(()=>activeFrame.key),'');
 await page.locator('#signout').click();assert.deepEqual(errors,[]);
 console.log('PASS: shared toolbar, click/Ctrl/Shift selection, disabled states, refresh/return selection, frame launch, forged/empty selection rejection, search reset, native blank creation; no browser errors.');
 }finally{await browser.close();}
})().catch(e=>{console.error(e);process.exit(1)});
