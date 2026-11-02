const fs=require('fs'),assert=require('node:assert/strict');
const {chromium}=require('/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{const credentials=JSON.parse(fs.readFileSync(0,'utf8'));const browser=await chromium.launch({executablePath:'/snap/bin/chromium',headless:true,args:['--no-sandbox']});try{
 const page=await browser.newPage({viewport:{width:1365,height:950}}),errors=[];page.on('pageerror',e=>errors.push(e.message));
 await page.goto('http://127.0.0.1:8766/');await page.locator('#username').fill(credentials.username);await page.locator('#password').fill(credentials.password);await page.locator('#signinButton').click();await page.locator('#menuCards button').first().waitFor({timeout:60000});
 await page.locator('#applicationNav button').filter({hasText:'Workflow'}).click();await page.getByRole('heading',{name:'Workflow',exact:true}).waitFor();
 const menus=await page.evaluate(async()=>await(await fetch('/api/menu')).json());const root=menus.pages['JAVA:Workflow3'];assert.ok(root.items.length>=7&&root.items.length<15);assert.ok(root.items.every(i=>i.kind==='menu'));
 await page.screenshot({path:'outputs/branching-workflow-menu.png'});
 const category=root.items.find(i=>i.title==='Sales and customer service');assert.ok(category);await page.locator('[data-menu-id="'+category.id+'"]').click();await page.getByRole('heading',{name:category.title,exact:true}).waitFor();
 assert.equal(await page.locator('#menuBreadcrumbs button').last().innerText(),category.title);assert.ok(await page.locator('#menuCards button').count()>2);await page.screenshot({path:'outputs/branching-workflow-category.png'});
 await page.reload();await page.getByRole('heading',{name:category.title,exact:true}).waitFor();await page.locator('#menuParentButton').click();await page.getByRole('heading',{name:'Workflow',exact:true}).waitFor();await page.goBack();await page.getByRole('heading',{name:category.title,exact:true}).waitFor();
 const task=menus.pages[category.page].items.find(i=>i.kind==='browser');assert.ok(task);await page.locator('[data-menu-id="'+task.id+'"]').click();await page.locator('#runtimeBrowser').waitFor({state:'visible'});await page.locator('#backToMenu').click();await page.getByRole('heading',{name:category.title,exact:true}).waitFor();
 await page.locator('#applicationNav button').filter({hasText:'BDK menus'}).click();assert.ok(await page.locator('#menuCards button').count()>0);
 await page.locator('#signout').click();assert.deepEqual(errors,[]);console.log('PASS: Workflow category pages, child tasks, breadcrumbs, refresh, parent button, browser back, task launch/return, and BDK menu.');
}finally{await browser.close();}})().catch(e=>{console.error(e);process.exit(1)});
