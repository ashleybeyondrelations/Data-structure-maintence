const fs=require('fs'),assert=require('node:assert/strict');
const {chromium}=require('/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{
 const credentials=JSON.parse(fs.readFileSync(0,'utf8'));
 const browser=await chromium.launch({executablePath:'/snap/bin/chromium',headless:true,args:['--no-sandbox']});
 try {
  const page=await browser.newPage({viewport:{width:1365,height:900}}),errors=[];
  page.on('pageerror',e=>errors.push(e.message));
  const shell=await page.goto('http://127.0.0.1:8766/');
  assert.equal(shell.headers()['cache-control'],'no-cache');
  await page.locator('#username').fill(credentials.username);
  await page.locator('#password').fill(credentials.password);
  await page.locator('#signinButton').click();
  await page.locator('#menuCards button').first().waitFor({timeout:60000});
  console.log('After login:',await page.locator('#homeTitle').innerText(),'cards:',await page.locator('#menuCards button').allTextContents());
  const menus=await page.evaluate(async()=>await(await fetch('/api/menu')).json());
  console.log('Menu root:',menus.root,'pages:',Object.keys(menus.pages).length);
  assert.ok(menus.pages['JAVA:Workflow3']);
  await page.locator('#applicationNav button').filter({hasText:'BDK menus'}).click();
  assert.ok(await page.locator('#menuCards button').count()>0);
  await page.locator('#applicationNav button').filter({hasText:'Workflow'}).click();
  await page.getByRole('heading',{name:'Workflow',exact:true}).waitFor();
  assert.ok(await page.locator('#menuCards button').count()>5);
  await page.screenshot({path:'outputs/login-generated-menu-preview.png'});
  await page.reload();await page.getByRole('heading',{name:'Workflow',exact:true}).waitFor();
  const route=Object.values(menus.pages).flatMap(p=>p.items).find(i=>i.kind==='browser'&&i.table==='AA9001');
  assert.ok(route,'Generated record-browser route exists');
  await page.locator('#menuSearch').fill(route.title);
  await page.locator('[data-menu-id="'+route.id+'"]').click();
  await page.locator('#runtimeBrowser').waitFor({state:'visible'});
  await page.locator('#browserRows tr').first().waitFor();
  await page.locator('#signout').click();await page.locator('#signinView').waitFor({state:'visible'});
  assert.deepEqual(errors,[]);console.log('PASS: actual form login, BDK menus, generated Workflow groups, refresh revalidation, record browser, logout.');
 } finally {await browser.close();}
})().catch(e=>{console.error(e.message);process.exit(1)});
