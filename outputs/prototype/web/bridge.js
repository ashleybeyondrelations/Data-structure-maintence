'use strict';
let bridgeView=null,bridgeTimer=null,bridgeSDK=null;
function bridgeSnapshot(){return bridgeView&&{...bridgeView.snapshot,clientId:bridgeView.clientId};}
function pauseBridge(){clearTimeout(bridgeTimer);bridgeTimer=null;const frame=$('bridgeCanvas');if(frame)frame.srcdoc='';if(bridgeView)bridgeView.channel=null;}
function resetBridge(){pauseBridge();bridgeView=null;const editor=$('bridgeEditor');if(editor?.open)editor.close();editor?.remove();}
function bridgeSend(data){if(bridgeView?.channel&&$('bridgeCanvas')?.contentWindow)$('bridgeCanvas').contentWindow.postMessage({bridge:bridgeView.channel,...data},'*');}
function bridgeApply(snapshot){
 if(!bridgeView||sessionUser!==bridgeView.user||snapshot.owner!==sessionUser.username||$('bridgeWorkspace').hidden||bridgeView.snapshot&&snapshot.version<bridgeView.snapshot.version)return;const changed=bridgeView.snapshot?.contentVersion!==snapshot.contentVersion;bridgeView.snapshot=snapshot;
 $('bridgeTitle').textContent=snapshot.title;$('bridgeStatus').textContent='Shared with browsers signed in as '+snapshot.owner+' · revision '+snapshot.version+' · '+snapshot.updatedBy;
 if(changed||!bridgeView.channel){
  bridgeView.channel=crypto.randomUUID();const doc=new DOMParser().parseFromString(snapshot.html,'text/html');const policy=doc.createElement('meta');policy.httpEquiv='Content-Security-Policy';policy.content="default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data: blob:; font-src data:; connect-src 'none'; base-uri 'none'; form-action 'none'; frame-src 'none'; object-src 'none'";
  const sdk=doc.createElement('script');sdk.textContent='window.__bridgeChannel='+JSON.stringify(bridgeView.channel)+';\n'+bridgeSDK;doc.head.prepend(policy,sdk);$('bridgeCanvas').srcdoc='<!doctype html>'+doc.documentElement.outerHTML;
 }else bridgeSend({type:'state',snapshot:bridgeSnapshot()});
}
async function bridgePoll(){
 if(!bridgeView||$('bridgeWorkspace').hidden||sessionUser!==bridgeView.user)return;
 const current=bridgeView;clearTimeout(bridgeTimer);bridgeTimer=null;if(current.polling)return;current.polling=true;
 try{const data=await api('/api/bridge?since='+(current.snapshot?.version||0));if(bridgeView===current&&!data.unchanged)bridgeApply(data);}
 catch(error){if(bridgeView===current)$('bridgeStatus').textContent=error.message;}
 finally{current.polling=false;if(bridgeView===current&&!$('bridgeWorkspace').hidden)bridgeTimer=setTimeout(bridgePoll,1000);}
}
async function openBridge(){
 if(!sessionUser?.studio)throw Error('Application Studio access is required.');
 if(!$('bridgeWorkspace')){
  const root=el('section');root.id='bridgeWorkspace';root.hidden=true;root.innerHTML='<div class="home-heading"><div><div class="eyebrow">SHARED BRIDGE</div><h1 id="bridgeTitle">Bridge</h1><p id="bridgeStatus" role="status"></p></div><div><button id="bridgeBack" type="button">← Design and administration</button><button id="bridgeEdit" type="button">Edit canvas</button><button id="bridgeExport" type="button">Download snapshot</button></div></div><label class="bridge-label">Your collaborator label <input id="bridgeLabel" maxlength="80"></label><iframe id="bridgeCanvas" title="Shared Bridge canvas" sandbox="allow-scripts" referrerpolicy="no-referrer"></iframe>';
  document.querySelector('main').append(root);$('bridgeBack').onclick=()=>showMenu('APP:DESIGN');$('bridgeEdit').onclick=bridgeEditCanvas;$('bridgeExport').onclick=()=>{const blob=new Blob([JSON.stringify(bridgeView.snapshot,null,2)],{type:'application/json'}),url=URL.createObjectURL(blob),a=el('a');a.href=url;a.download='bridge-'+bridgeView.snapshot.owner+'.json';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);};
 }
 pauseBridge();bridgeView={user:sessionUser,clientId:crypto.randomUUID(),channel:null,snapshot:null};$('bridgeLabel').value=sessionUser.name||sessionUser.username;showPane('bridgeWorkspace');
 const view=bridgeView;
 if(!bridgeSDK){const response=await fetch('bridge_sdk.js');if(!response.ok)throw Error('Bridge support could not load.');bridgeSDK=await response.text();}
 const data=await api('/api/bridge');if(bridgeView===view&&sessionUser===view.user&&!$('bridgeWorkspace').hidden){bridgeApply(data);bridgePoll();}
}
window.addEventListener('message',async event=>{
 if(!bridgeView||!bridgeView.channel||event.source!==$('bridgeCanvas')?.contentWindow||event.data?.bridge!==bridgeView.channel||sessionUser!==bridgeView.user)return;
 const current=bridgeView,data=event.data,id=String(data.id||'').slice(0,80),channel=current.channel;
 if(data.type==='ready'){bridgeSend({type:'reply',id,snapshot:bridgeSnapshot()});return;}
 if(data.type!=='patch')return;
 try{const snapshot=await post('/api/bridge',{operation:'patch',contentVersion:current.snapshot.contentVersion,changes:data.payload?.changes,client:$('bridgeLabel').value||sessionUser.username});if(bridgeView===current&&current.channel===channel){bridgeApply(snapshot);bridgeSend({type:'reply',id,snapshot:bridgeSnapshot()});}}
 catch(error){if(bridgeView===current&&current.channel===channel){bridgeSend({type:'reply',id,error:error.message});bridgePoll();}}
});
async function bridgeEditCanvas(){
 const view=bridgeView,snapshot=view.snapshot,dialog=el('dialog','wide-dialog');dialog.id='bridgeEditor';dialog.innerHTML='<h2>Edit Bridge canvas</h2><p>HTML, CSS and JavaScript run inside the isolated shared canvas. Existing shared data is preserved unless you provide replacement state. This does not edit application metadata.</p><label class="sd-property">Title<input id="bridgeEditTitle" maxlength="160"></label><label class="sd-property">HTML / JavaScript<textarea id="bridgeEditHTML" rows="16" spellcheck="false"></textarea></label><label class="sd-property">Replacement shared state (JSON; leave blank to preserve)<textarea id="bridgeEditState" rows="4" spellcheck="false"></textarea></label><label class="sd-property">Or restore a downloaded snapshot<input id="bridgeImport" type="file" accept="application/json,.json"></label><p id="bridgeEditError" role="status"></p><div class="dialog-actions"><button id="bridgeEditCancel" type="button">Cancel</button><button id="bridgePublish" type="button" class="primary">Publish to this login</button></div>';
 document.body.append(dialog);$('bridgeEditTitle').value=snapshot.title;$('bridgeEditHTML').value=snapshot.html;
 $('bridgeImport').onchange=async event=>{try{const file=event.target.files[0];if(!file)return;const data=JSON.parse(await file.text());$('bridgeEditTitle').value=data.title;$('bridgeEditHTML').value=data.html;$('bridgeEditState').value=JSON.stringify(data.state,null,2);}catch(error){$('bridgeEditError').textContent=error.message;}};
 const publish=$('bridgePublish');let busy=false;publish.onclick=async()=>{if(busy||bridgeView!==view||sessionUser!==view.user)return;busy=true;publish.disabled=true;try{const body={operation:'publish',title:$('bridgeEditTitle').value,html:$('bridgeEditHTML').value,contentVersion:snapshot.contentVersion,client:$('bridgeLabel').value};if($('bridgeEditState').value.trim()){body.state=JSON.parse($('bridgeEditState').value);body.version=snapshot.version;}const value=await post('/api/bridge',body);if(bridgeView===view&&sessionUser===view.user)bridgeApply(value);dialog.close();}catch(error){$('bridgeEditError').textContent=error.message;}finally{busy=false;publish.disabled=false;}};
 await new Promise(resolve=>{dialog.oncancel=event=>{if(busy)event.preventDefault();};$('bridgeEditCancel').onclick=()=>{if(!busy)dialog.close();};dialog.onclose=resolve;dialog.showModal();});dialog.remove();
}
