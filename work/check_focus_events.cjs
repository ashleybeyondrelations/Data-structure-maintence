const assert=require('node:assert/strict');
const {chromium}=require('/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
(async()=>{const browser=await chromium.launch({executablePath:'/snap/bin/chromium',headless:true,args:['--no-sandbox']});try{
 const page=await browser.newPage();await page.goto('http://127.0.0.1:8766/');await page.waitForFunction(()=>typeof createTypedInput==='function');await page.locator('#appSplash').waitFor({state:'hidden'});
 await page.evaluate(()=>{
  window.focusTest={events:[],instanceEvents:[]};
  activeFrame=new FrameInstance({id:'FOCUS_TEST',screens:{}},'record-1');
  activeFrame.events.addEventListener('bdk:focus-gained',e=>focusTest.instanceEvents.push(e.detail));
  activeFrame.events.addEventListener('bdk:focus-lost',e=>focusTest.instanceEvents.push(e.detail));
  const host=document.createElement('div');host.id='focus-test';document.body.append(host);
  for(const type of ['focus-gained','focus-lost'])host.addEventListener('bdk:'+type,e=>focusTest.events.push(e.detail));
  for(const [id,kind] of [['one','text'],['two','decimal'],['three','boolean'],['four','list'],['five','textarea']]){
   const box=document.createElement('div');host.append(box);
   createTypedInput({id,key:id,label:id,ui:{kind,scale:2},choices:kind==='list'?['A','B']:undefined},box);
  }
  document.querySelector('#two').value='1234.50';
 });
 await page.locator('#one').focus();
 for(let n=0;n<4;n++)await page.keyboard.press('Tab');
 await page.locator('#five').blur();
 const result=await page.evaluate(()=>({events:focusTest.events,instanceEvents:focusTest.instanceEvents,focused:activeFrame.focusedField,dirty:activeFrame.dirty,number:document.querySelector('#two').value}));
 assert.deepEqual(result.events.map(e=>[e.type,e.fieldId]),['one','two','three','four','five'].flatMap(id=>[['focus-gained',id],['focus-lost',id]]));
 assert.deepEqual(result.instanceEvents,result.events);assert.equal(result.focused,null);assert.equal(result.dirty,false);assert.equal(result.number,'1234.50');
 assert.equal(result.events[1].relatedFieldId,'two');assert.ok(result.events.every(e=>e.frameId==='FOCUS_TEST'&&e.recordKey==='record-1'&&!('value' in e)));
 console.log('PASS: keyboard focus gained/lost across text, decimal, checkbox, select, textarea; matching frame and DOM hooks; related field; no dirty changes; numeric formatting preserved; no field values in events.');
}finally{await browser.close();}})().catch(e=>{console.error(e);process.exit(1)});
