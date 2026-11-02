const fs=require('fs'),assert=require('node:assert/strict');const {chromium}=require('/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{const c=JSON.parse(fs.readFileSync(0,'utf8')),b=await chromium.launch({executablePath:'/snap/bin/chromium',headless:true,args:['--no-sandbox']});try{
 const p=await b.newPage({viewport:{width:1440,height:1000},hasTouch:true});p.setDefaultTimeout(90000);const errors=[];p.on('pageerror',e=>errors.push(e.message));
 await p.goto('http://127.0.0.1:8766/');await p.locator('#username').fill(c.username);await p.locator('#password').fill(c.password);await p.locator('#signinButton').click();await p.waitForFunction(()=>menuGraph!==null);
 await p.evaluate(k=>load('AZ1791MASTER',false,k),c.parent);await p.evaluate(()=>selectPanel(activeFrame.definition.panels[0].id));
 const grid=p.locator('[data-embedded="AZ1791CHILDS001000"]');await grid.locator('tbody tr[data-key]').first().waitFor();
 assert.deepEqual((await grid.locator('tbody tr[data-key]').evaluateAll(rows=>rows.map(r=>r.dataset.key))).sort(),c.children.sort());
 assert.ok(await p.evaluate(()=>!!activeFrame.definition.screens.AZ1791CHILDS.layout));
 await p.screenshot({path:'outputs/parent-children-fixed.png',fullPage:true});console.log('PASS: Parent Children tab displays '+c.children.length+' correctly scoped SQL children.');
 // Also exercise the renderer's fallback for a browser-only region without layout.
 await p.evaluate(()=>{delete activeFrame.definition.screens.AZ1791CHILDS.layout;syncFrame();});await grid.locator('tbody tr[data-key]').first().waitFor();assert.equal(await grid.locator('tbody tr[data-key]').count(),c.children.length);
 await p.evaluate(()=>setMode('studio'));await p.locator('#editContainer').click();await p.locator('#screenDesigner:not([hidden])').waitFor();await p.evaluate(()=>sdZoomTo(1,true));
 const info=await p.evaluate(()=>{const sid=screenDesign.doc.header,f=screenDesign.doc.screens[sid].fields.find(f=>f.label==='Name');return {sid,id:f.id,x:f.x,y:f.y};});
 const field=p.locator('#sdCanvas [data-control="'+info.id+'"]');await field.scrollIntoViewIfNeeded();const target=field.locator('.sd-fake-input'),rect=await target.boundingBox();assert.ok(rect);const point={x:rect.x+Math.min(20,rect.width/2),y:rect.y+rect.height/2};
 const beforeScroll=await p.evaluate(()=>({page:scrollY,view:document.querySelector('.sd-viewport').scrollTop}));const session=await p.context().newCDPSession(p);
 await session.send('Input.dispatchTouchEvent',{type:'touchStart',touchPoints:[{...point,id:1}]});
 for(let i=1;i<=8;i++)await session.send('Input.dispatchTouchEvent',{type:'touchMove',touchPoints:[{x:point.x+i*6,y:point.y+i*5,id:1}]});
 await session.send('Input.dispatchTouchEvent',{type:'touchEnd',touchPoints:[]});
 const after=await p.evaluate(({sid,id})=>{const f=screenDesign.doc.screens[sid].fields.find(f=>f.id===id);return {x:f.x,y:f.y,page:scrollY,view:document.querySelector('.sd-viewport').scrollTop,dirty:screenDesign.dirty};},info);
 assert.ok(after.x>info.x&&after.y>info.y,'Touch did not move the field');assert.equal(after.page,beforeScroll.page);assert.equal(after.view,beforeScroll.view);assert.ok(after.dirty);assert.equal(await p.locator('.sd-ghost').count(),0);
 await p.locator('#sdUndo').click();assert.deepEqual(await p.evaluate(({sid,id})=>{const f=screenDesign.doc.screens[sid].fields.find(f=>f.id===id);return [f.x,f.y];},info),[info.x,info.y]);
 // An interrupted touch must discard its ghost and leave saved geometry alone.
 await session.send('Input.dispatchTouchEvent',{type:'touchStart',touchPoints:[{...point,id:2}]});
 await session.send('Input.dispatchTouchEvent',{type:'touchMove',touchPoints:[{x:point.x+35,y:point.y+30,id:2}]});
 await session.send('Input.dispatchTouchEvent',{type:'touchCancel',touchPoints:[]});
 assert.equal(await p.locator('.sd-ghost').count(),0);
 assert.deepEqual(await p.evaluate(({sid,id})=>{const f=screenDesign.doc.screens[sid].fields.find(f=>f.id===id);return [f.x,f.y];},info),[info.x,info.y]);
 // Mouse dragging still uses the same path.
 const box=await field.boundingBox();await p.mouse.move(box.x+8,box.y+8);await p.mouse.down();await p.mouse.move(box.x+40,box.y+32,{steps:5});await p.mouse.up();assert.ok(await p.evaluate(({sid,id,x,y})=>{const f=screenDesign.doc.screens[sid].fields.find(f=>f.id===id);return f.x!==x||f.y!==y;},info));
 await p.screenshot({path:'outputs/touch-designer-fixed.png',fullPage:true});assert.deepEqual(errors,[]);
 fs.writeFileSync('outputs/parent-touch-validation.json',JSON.stringify({passed:true,scopedChildren:c.children.length,browserOnlyTabRendered:true,noLayoutFallbackRendered:true,realTouchDragPassed:true,touchScrollUnchanged:true,undoPassed:true,touchCancelPassed:true,mouseDragPassed:true,noDesignOrBusinessSaves:true,javascriptErrors:errors},null,2));console.log('PASS: real touch drag moves field without scrolling, undo restores it, and mouse drag still works. No saves performed.');
 }finally{await b.close();}})().catch(e=>{console.error(e);process.exit(1)});
