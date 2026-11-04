/* Injected into an opaque-origin sandbox. This is the only app connection. */
(()=>{'use strict';const channel=window.__bridgeChannel,waiting=new Map(),listeners=new Set();let snapshot=null,sequence=0;
 const clone=value=>value===undefined?undefined:JSON.parse(JSON.stringify(value));
 const get=(state,path)=>{let value=state;for(const key of path){if(value===null||typeof value!=='object'||Array.isArray(value)||!Object.hasOwn(value,key))return {exists:false,value:null};value=value[key];}return {exists:true,value};};
 function request(type,payload={}){return new Promise((resolve,reject)=>{const id=String(++sequence),timer=setTimeout(()=>{waiting.delete(id);reject(Error('Bridge did not respond. Reopen the workspace.'));},30000);waiting.set(id,{resolve,reject,timer});parent.postMessage({bridge:channel,type,id,payload},'*');});}
 function changed(value){if(snapshot&&value.version<snapshot.version)return;snapshot=value;for(const fn of listeners)try{fn(clone(snapshot.state),{version:snapshot.version,updatedBy:snapshot.updatedBy,updatedAt:snapshot.updatedAt});}catch(error){console.error(error);}}
 window.addEventListener('message',event=>{if(event.source!==parent||event.data?.bridge!==channel)return;const data=event.data;if(data.type==='state')changed(data.snapshot);if(data.type==='reply'){const pending=waiting.get(data.id);if(!pending)return;waiting.delete(data.id);clearTimeout(pending.timer);if(data.error)pending.reject(Error(data.error));else{if(data.snapshot)changed(data.snapshot);pending.resolve(clone(data.snapshot?.state));}}});
 window.Bridge=Object.freeze({
  getState:()=>clone(snapshot?.state||{}),
  get:path=>clone(get(snapshot?.state||{},Array.isArray(path)?path:[path]).value),
  onChange:fn=>{listeners.add(fn);if(snapshot)fn(clone(snapshot.state),{version:snapshot.version,updatedBy:snapshot.updatedBy,updatedAt:snapshot.updatedAt});return ()=>listeners.delete(fn);},
  patch:changes=>{if(!snapshot)return Promise.reject(Error('Wait for Bridge to connect.'));return request('patch',{changes:changes.map(change=>{const path=Array.isArray(change.path)?change.path:[change.path],base=Object.hasOwn(change,'base')?{exists:change.exists??true,value:change.base}:get(snapshot.state,path);return {path,op:change.op||'set',exists:base.exists,base:clone(base.value),...(change.op==='delete'?{}:{value:clone(change.value)})};})});},
  update:(path,value)=>window.Bridge.patch([{path,value}]),
  get clientId(){return snapshot?.clientId||'';},get username(){return snapshot?.owner||'';}
 });
 request('ready').catch(error=>console.error(error));
})();
