from pathlib import Path
p=Path('outputs/prototype/web/app.js');s=p.read_text();s=s.replace('const definitions=new Map();','const definitions=new Map(),frameInstances=new Map();\nlet activeFrame=null,frameChangeTimer;')
a=s.index('async function load(');b=s.index('function render()',a)
s=s[:a]+'''function captureFrame(){if(activeFrame&&model)activeFrame.capture(model,f=>{const input=$(f.id);return input?(input.type==='checkbox'?input.checked:input.value):undefined;});}
function syncFrame(){model=activeFrame.screenModel();currentRecord=activeFrame.key;draftId=activeFrame.draftId;render();restore(Object.fromEntries(model.fields.map(f=>[f.id,activeFrame.values[f.key]])));for(const f of model.fields){const input=$(f.id),control=activeFrame.controls[f.id];if(!input)continue;if(control){input.closest('.field-box').hidden=!control.visible;input.disabled=!control.enabled;const button=input.closest('.field-box').querySelector('button');if(button)button.disabled=!control.lookupEnabled;}const desc=$('desc-'+f.id);if(desc)desc.textContent=activeFrame.descriptions[f.id]||'';}const count=activeFrame.warnings.length;status(count?`${count} metadata behavior${count===1?'':'s'} need an adapter. See metadata details.`:activeFrame.dirty?'Unsaved changes.':'');$('metadata').textContent=JSON.stringify({definition:activeFrame.definition,runtime:{recordKeys:activeFrame.recordKeys,warnings:activeFrame.warnings,dirty:activeFrame.dirty}},null,2);}
async function load(id,keep=false,key=undefined){try{$('generatedForm').classList.add('loading');captureFrame();const definition=await api('/api/frame?screen='+encodeURIComponent(id));const instanceKey=id+'\\0'+(key??'');let instance=frameInstances.get(instanceKey);if(!instance||key!==undefined){instance=new FrameInstance(definition,key??'');await instance.evaluate('open');frameInstances.set(instanceKey,instance);}else{instance.definition=definition;await instance.evaluate('repaint');}activeFrame=instance;syncFrame();showPane('screenStudio');if(appMode==='studio')history.replaceState(null,'','#screen/'+id);listScreens();return true;}catch(e){status(e.message);return false;}finally{$('generatedForm').classList.remove('loading');}}
async function repaintFrame(){const instance=activeFrame;if(!instance)return;captureFrame();try{if(await instance.evaluate('change')&&activeFrame===instance)syncFrame();}catch(e){status(e.message);}}
async function selectPanel(id){captureFrame();activeFrame.selectedPanel=id;await activeFrame.evaluate('repaint');syncFrame();}
'''+s[b:]
s=s.replace("for(const f of row.fields){const box", "for(const f of row.fields){if(f.ignored)continue;const box")
s=s.replace("input.value=selected.key;$('desc-'+f.id).textContent=selected.description;", "input.value=selected.key;$('desc-'+f.id).textContent=selected.description;repaintFrame();")
s=s.replace("if(f.table!==model.table&&!f.sensitive){help.firstChild.textContent+=' · related table';input.title='Related-table field: snapshot hydration requires a verified join.';}","if(f.table!==model.table&&!f.sensitive){help.firstChild.textContent+=' · related table';}")
s=s.replace("b.onclick=()=>load(t.screen);", "b.classList.toggle('active',t.id===activeFrame?.selectedPanel);b.setAttribute('aria-selected',String(t.id===activeFrame?.selectedPanel));b.onclick=()=>selectPanel(t.id).catch(e=>status(e.message));")
s=s.replace("const input=$(f.id);values[f.id]", "const input=$(f.id);if(!input)continue;values[f.id]")
s=s.replace("const input=$(f.id);if(f.sensitive)continue;", "const input=$(f.id);if(!input||f.sensitive)continue;")
a=s.index("$('record').onclick=");b=s.index("$('refresh').onclick=",a)
s=s[:a]+'''$('record').onclick=()=>openLookup(model.table,'Open '+model.title,async r=>load(activeFrame.definition.id,false,r.key));
$('generatedForm').addEventListener('change',()=>{clearTimeout(frameChangeTimer);repaintFrame();});
$('generatedForm').addEventListener('input',()=>{captureFrame();status(activeFrame?.dirty?'Unsaved changes.':'');});
$('generatedForm').onsubmit=async e=>{e.preventDefault();try{captureFrame();await activeFrame.evaluate('repaint');syncFrame();const d=await post('/api/draft',{screen:activeFrame.definition.id,frame:true,key:activeFrame.key,id:activeFrame.draftId,values:activeFrame.draftValues()});activeFrame.draftId=d.id;activeFrame.original={...activeFrame.values};activeFrame.touched.clear();status('Frame test draft saved, including all panels. Imported records were not changed.');}catch(e){status(e.message);}};
$('clear').onclick=async()=>{try{const definition=activeFrame.definition;activeFrame=new FrameInstance(definition);frameInstances.set(definition.id+'\\0',activeFrame);await activeFrame.evaluate('new');syncFrame();}catch(e){status(e.message);}};
'''+s[b:]
s=s.replace("function showSignin(){sessionUser=null;definitions.clear();", "function showSignin(){sessionUser=null;activeFrame=null;frameInstances.clear();definitions.clear();")
a=s.index('async function openRuntimeRecord(');b=s.index('async function enterStudio(',a)
s=s[:a]+"async function openRuntimeRecord(key){await load(currentRoute.screen,false,key);}\n"+s[b:]
s=s.replace("async function enterStudio(screen='AA9001MASTER'){if(!sessionUser.studio)return;", "async function enterStudio(screen='AA9001MASTER'){if(!sessionUser?.studio)return;")
p.write_text(s)
