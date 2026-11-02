const fs=require('fs'),assert=require('node:assert/strict');
const {chromium}=require('/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{
 const credentials=JSON.parse(fs.readFileSync(0,'utf8'));
 const browser=await chromium.launch({executablePath:'/snap/bin/chromium',headless:true,args:['--no-sandbox']});
 const errors=[],writes=[],checks=[];
 try{
  const page=await browser.newPage({viewport:{width:1500,height:1000}});page.setDefaultTimeout(90000);page.on('pageerror',e=>errors.push(e.message));
  page.on('request',r=>{if(r.method()==='POST'&&/\/api\/(?:frame\/save|frame\/command|designer\/save|draft|native\/save)/.test(r.url()))writes.push(new URL(r.url()).pathname);});
  async function login(target,username){
   await target.goto('http://127.0.0.1:8766/');await target.waitForFunction(()=>!document.getElementById('signinButton').disabled);
   await target.locator('#username').fill(username);await target.locator('#password').fill(credentials.password);await target.locator('#signinButton').click();
   await target.waitForFunction(()=>document.body.classList.contains('signed-in')&&menuGraph!==null,{},{timeout:180000});
  }
  await login(page,credentials.admin);
  await page.evaluate(()=>{window.modeHome={page:currentPage,url:location.href,history:JSON.stringify(history.state)};});
  await page.locator('#studioNav').click();
  assert.equal(await page.locator('#studioNav').getAttribute('aria-pressed'),'true');
  assert.ok(await page.evaluate(()=>$('applicationHome').hidden===false&&currentPage===window.modeHome.page&&location.href===window.modeHome.url&&JSON.stringify(history.state)===window.modeHome.history));
  await page.locator('#studioNav').click();assert.equal(await page.locator('#studioNav').getAttribute('aria-pressed'),'false');checks.push('Menu position/history preserved when toggling either direction.');

  const route=await page.evaluate(()=>Object.values(menuGraph.pages).flatMap(p=>p.items).find(r=>r.kind==='browser'&&r.table==='AZ1791')?.id);assert.ok(route,'Parent browser route is missing');
  await page.evaluate(id=>openRoute(id),route);await page.locator('#browserRows tr[data-key]').first().waitFor();
  const key=await page.locator('#browserRows tr[data-key]').first().getAttribute('data-key');
  await page.evaluate(async key=>{$('browserSearch').value=key;await renderBrowser();selectedBrowserKeys=new Set([key]);renderBrowserSelection();},key);
  await page.evaluate(()=>{window.modeBrowser={route:currentRoute,offset:browserOffset,query:$('browserSearch').value,keys:JSON.stringify([...selectedBrowserKeys]),rows:$('browserRows').firstChild,url:location.href};});
  await page.locator('#studioNav').click();await page.locator('#studioNav').click();
  assert.ok(await page.evaluate(()=>currentRoute===window.modeBrowser.route&&browserOffset===window.modeBrowser.offset&&$('browserSearch').value===window.modeBrowser.query&&JSON.stringify([...selectedBrowserKeys])===window.modeBrowser.keys&&$('browserRows').firstChild===window.modeBrowser.rows&&location.href===window.modeBrowser.url));checks.push('Browser route, search, selection and DOM preserved.');
  await page.evaluate(key=>openRuntimeRecord(key),key);await page.locator('#screenStudio:not([hidden])').waitFor();
  const nameId=await page.evaluate(()=>activeFrame.screenModel().fields.find(f=>f.name==='name').id);
  await page.locator('#'+nameId).fill('Unsaved studio mode check');await page.locator('#title').click();
  await page.waitForFunction(()=>activeFrame.dirty);
  const panel=await page.evaluate(()=>activeFrame.definition.panels[0]?.id);
  if(panel)await page.evaluate(id=>selectPanel(id),panel);
  await page.evaluate(id=>{window.modeRecord={frame:activeFrame,route:currentRoute,panel:activeFrame.selectedPanel,key:activeFrame.key,url:location.href,field:$(id),orig:JSON.stringify(activeFrame.original),origins:[...embeddedOrigins]};},nameId);
  await page.locator('#studioNav').click();
  assert.equal(await page.locator('#editContainer').isVisible(),true);assert.equal(await page.locator('#backToBrowser').isVisible(),true);
  assert.equal(await page.locator('#editContainer').innerText(),'Edit container');
  assert.ok(await page.evaluate(id=>activeFrame===window.modeRecord.frame&&currentRoute===window.modeRecord.route&&activeFrame.selectedPanel===window.modeRecord.panel&&activeFrame.key===window.modeRecord.key&&$(id)===window.modeRecord.field&&$(id).value==='Unsaved studio mode check'&&JSON.stringify(activeFrame.original)===window.modeRecord.orig&&location.href===window.modeRecord.url,nameId));
  await page.locator('#studioNav').click();assert.equal(await page.locator('#editContainer').isVisible(),false);
  await page.locator('#studioNav').click();checks.push('Unsaved record, tab, route, field DOM and record versions survive mode changes.');

  await page.locator('#editContainer').click();await page.locator('#screenDesigner:not([hidden])').waitFor();
  assert.equal(await page.locator('#sdIdentity').innerText(),'AZ1791MASTER');assert.equal(await page.evaluate(()=>appMode),'studio');assert.match(await page.locator('#sdBack').innerText(),/Back to record/);
  await page.locator('#studioNav').click();assert.equal(await page.locator('#screenDesigner').isVisible(),true);await page.locator('#studioNav').click();
  await page.locator('#sdBack').click();await page.locator('#screenStudio:not([hidden])').waitFor();
  assert.ok(await page.evaluate(id=>activeFrame===window.modeRecord.frame&&activeFrame.dirty&&currentRoute===window.modeRecord.route&&activeFrame.selectedPanel===window.modeRecord.panel&&$(id).value==='Unsaved studio mode check'&&JSON.stringify(activeFrame.original)===window.modeRecord.orig,nameId));
  checks.push('Current container opens in the designer and returns to the same unsaved record.');
  await page.screenshot({path:'outputs/studio-mode-current-record.png',fullPage:true});
  await page.locator('#backToBrowser').click();await page.locator('#runtimeBrowser:not([hidden])').waitFor();assert.equal(await page.evaluate(()=>appMode),'studio');
  await page.evaluate(()=>showMenu(menuGraph.root));assert.equal(await page.evaluate(()=>appMode),'studio');
  await page.evaluate(id=>openRoute(id),route);assert.equal(await page.evaluate(()=>appMode),'studio');checks.push('Studio remains enabled through normal menu and browser navigation.');

  await page.evaluate(()=>{$('frameMode').value='mobile';return enterStudio('AR2011ADMINS');});
  assert.equal(await page.evaluate(()=>activeFrame.definition.id),'AR2011MOBILE');
  await page.locator('#studioNav').click();assert.equal(await page.evaluate(()=>activeFrame.definition.id),'AR2011MOBILE');await page.locator('#studioNav').click();
  await page.locator('#editContainer').click();await page.locator('#screenDesigner:not([hidden])').waitFor();assert.equal(await page.locator('#sdIdentity').innerText(),'AR2011MOBILE');
  await page.locator('#sdBack').click();await page.locator('#screenStudio:not([hidden])').waitFor();assert.equal(await page.evaluate(()=>activeFrame.definition.id),'AR2011MOBILE');
  await page.setViewportSize({width:390,height:844});assert.equal(await page.locator('#editContainer').isVisible(),true);assert.equal(await page.locator('#studioNav').isVisible(),true);
  await page.locator('#studioNav').click();assert.equal(await page.evaluate(()=>appMode),'run');assert.equal(await page.locator('#editContainer').isVisible(),false);
  await page.locator('#studioNav').click();assert.equal(await page.evaluate(()=>appMode),'studio');assert.equal(await page.locator('#editContainer').innerText(),'Edit container');
  await page.screenshot({path:'outputs/studio-mode-mobile.png',fullPage:true});checks.push('Mobile screen links to its actual mobile container; editor tools and toggle work at phone width.');

  const low=await browser.newPage();low.setDefaultTimeout(90000);low.on('pageerror',e=>errors.push(e.message));await login(low,credentials.operator);
  assert.equal(await low.locator('#studioNav').isVisible(),false);
  const permission=await low.evaluate(async()=>{setMode('studio');await editCurrentContainer();const response=await fetch('/api/designer/document?id=AZ1791MASTER');return {mode:appMode,status:response.status};});
  assert.equal(permission.mode,'run');assert.equal(permission.status,403);checks.push('Users without Studio permission cannot enable the mode or open the designer.');
  assert.deepEqual(errors,[]);assert.deepEqual(writes,[]);
  fs.writeFileSync('outputs/studio-mode-validation.json',JSON.stringify({passed:true,checks,businessOrDesignSaveRequests:writes,javascriptErrors:errors},null,2));
  console.log('PASS:',checks.length,'real-browser Studio checks; no business/design saves or JavaScript errors.');
 }finally{await browser.close();}
})().catch(error=>{console.error(error);process.exit(1);});
