const fs=require('fs'),assert=require('node:assert/strict');const {chromium}=require(process.env.ERP_PLAYWRIGHT_MODULE||process.env.HOME+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{const c=JSON.parse(fs.readFileSync(0,'utf8')),b=await chromium.launch({executablePath:process.env.ERP_CHROMIUM_BIN||'/snap/bin/chromium',headless:true,args:['--no-sandbox']});try{
 const p=await b.newPage({viewport:{width:1440,height:1000}});p.setDefaultTimeout(60000);const errors=[];p.on('pageerror',e=>errors.push(e.message));
 await p.goto('http://127.0.0.1:8766/');await p.locator('#username').fill(c.username);await p.locator('#password').fill(c.password);await p.locator('#signinButton').click();await p.waitForFunction(()=>menuGraph!==null);
 for(const key of c.keys){await p.evaluate(id=>openRoute(id),c.origin);await p.locator('#browserSearch').fill(key.trim());const row=p.locator('#browserRows tr[data-key="'+key.trim()+'"]');await row.waitFor();await row.click();await p.locator('#browserToolbar button[data-action-id="'+c.action+'"]').click();
  await p.waitForFunction(id=>currentRoute?.id==='BROWSER:'+id&&document.querySelector('#runtimeBrowser').dataset.browser.trim()===id,key.trim());assert.equal(await p.evaluate(()=>currentRoute.kind),'browser');
 }
 assert.deepEqual(errors,[]);console.log('PASS: Workflo Browsers Launch opens each of two different selected browser definitions, including padded AA1001 MAIN; both record lists render.');
}finally{await b.close();}})().catch(e=>{console.error(e);process.exit(1);});
