'use strict';
let startupGeneration=0,startupRetry=null;
function showSplash(title,message){
 document.body.classList.add('app-loading');
 document.getElementById('appSplash').hidden=false;
 document.getElementById('appSplash').setAttribute('aria-busy','true');
 document.getElementById('splashTitle').textContent=title;
 document.getElementById('splashMessage').textContent=message;
 document.getElementById('splashSpinner').hidden=false;
 document.getElementById('splashRetry').hidden=true;
 startupRetry=null;
}
function hideSplash(){
 document.getElementById('appSplash').hidden=true;
 document.getElementById('appSplash').setAttribute('aria-busy','false');
 document.body.classList.remove('app-loading');
}
function showStartupError(error,retry,signedIn=false){
 showSplash(signedIn?"You're signed in":"Unable to open your workspace",signedIn?'Your workspace could not be opened. '+error.message:error.message);
 document.getElementById('splashSpinner').hidden=true;
 document.getElementById('appSplash').setAttribute('aria-busy','false');
 startupRetry=retry;
 const button=document.getElementById('splashRetry');button.hidden=false;button.focus();
}
document.getElementById('splashRetry').onclick=()=>{const retry=startupRetry;if(retry)retry();};
