/* Run in the head so a stored theme is applied before the first paint. */
(()=>{
 const key='bdk.theme';let theme='light';
 try{if(localStorage.getItem(key)==='dark')theme='dark';}catch{}
 function apply(value){
  theme=value==='dark'?'dark':'light';document.documentElement.dataset.theme=theme;
  const button=document.getElementById('darkModeToggle');
  if(button){button.textContent='Dark mode: '+(theme==='dark'?'On':'Off');button.setAttribute('aria-pressed',String(theme==='dark'));}
 }
 apply(theme);
 document.addEventListener('DOMContentLoaded',()=>{
  const button=document.getElementById('darkModeToggle');
  button.onclick=()=>{apply(theme==='dark'?'light':'dark');try{localStorage.setItem(key,theme);}catch{}};
  apply(theme);
 });
 window.addEventListener('storage',event=>{if(event.key===key||event.key===null)apply(event.newValue);});
})();
