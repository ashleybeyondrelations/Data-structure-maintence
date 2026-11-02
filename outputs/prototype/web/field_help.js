'use strict';
let fieldHelpEnabled=false;
try{fieldHelpEnabled=localStorage.getItem('bdk.fieldHelp')==='on';}catch{}
const fieldHelpPopup=document.createElement('div');fieldHelpPopup.id='fieldHelpPopup';fieldHelpPopup.role='tooltip';fieldHelpPopup.hidden=true;document.body.append(fieldHelpPopup);
let fieldHelpOwner=null;
function hideFieldHelp(){fieldHelpPopup.hidden=true;if(fieldHelpOwner){const input=fieldHelpOwner.querySelector('[data-field]');if(input){const ids=(input.getAttribute('aria-describedby')||'').split(/\s+/).filter(id=>id&&id!==fieldHelpPopup.id);if(ids.length)input.setAttribute('aria-describedby',ids.join(' '));else input.removeAttribute('aria-describedby');}}fieldHelpOwner=null;}
function showFieldHelp(box){hideFieldHelp();if(!fieldHelpEnabled||!box?.dataset.helpContent||document.getElementById('screenStudio')?.hidden)return;fieldHelpOwner=box;fieldHelpPopup.textContent=box.dataset.helpContent;fieldHelpPopup.hidden=false;const input=box.querySelector('[data-field]');if(input)input.setAttribute('aria-describedby',((input.getAttribute('aria-describedby')||'')+' '+fieldHelpPopup.id).trim());const rect=box.getBoundingClientRect(),popup=fieldHelpPopup.getBoundingClientRect();fieldHelpPopup.style.left=Math.max(8,Math.min(rect.left,innerWidth-popup.width-8))+'px';fieldHelpPopup.style.top=Math.max(8,Math.min(rect.bottom+6,innerHeight-popup.height-8))+'px';}
function updateFieldHelpToggle(){const button=document.getElementById('fieldHelpToggle');button.textContent='Field help: '+(fieldHelpEnabled?'On':'Off');button.setAttribute('aria-pressed',String(fieldHelpEnabled));}
document.getElementById('fieldHelpToggle').onclick=()=>{fieldHelpEnabled=!fieldHelpEnabled;try{localStorage.setItem('bdk.fieldHelp',fieldHelpEnabled?'on':'off');}catch{}hideFieldHelp();updateFieldHelpToggle();};updateFieldHelpToggle();
function bindFieldHelp(model,host){hideFieldHelp();for(const field of model.fields){const input=document.getElementById(field.domId||field.id),box=input?.closest('.field-box');if(box&&host.contains(box))box.dataset.helpContent=field.helpContent||'';}}
document.addEventListener('pointerover',event=>{const box=event.target.closest?.('.field-box');if(box&&!box.contains(event.relatedTarget))showFieldHelp(box);});
document.addEventListener('pointerout',event=>{if(fieldHelpOwner?.contains(event.target)&&!fieldHelpOwner.contains(event.relatedTarget))hideFieldHelp();});
document.addEventListener('focusin',event=>showFieldHelp(event.target.closest?.('.field-box')));
document.addEventListener('focusout',hideFieldHelp);document.addEventListener('keydown',event=>{if(event.key==='Escape')hideFieldHelp();});window.addEventListener('scroll',hideFieldHelp,true);
