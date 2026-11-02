'use strict';
// Entry points correspond to the AZ1036 web.studio_actions class/method records.
const studioHandlers=Object.freeze({
 screenEdit:async launch=>openScreenDesigner(launch.key),
 screenNew:async()=>openScreenDesigner(''),
 screenPanel:async launch=>{await openScreenDesigner(launch.key);if(!$('screenDesigner').hidden&&screenDesign?.doc.id===launch.key)$('sdFrameNew').click();},
 browserLayout:async launch=>{const id=launch.key.slice(0,12);await openVisualTableDesigner(id.slice(0,6),id,'browser',()=>renderBrowser());},
 lookupLayout:async launch=>{const id=launch.key.slice(0,12);await openVisualTableDesigner(id.slice(0,6),id,'lookup',()=>renderBrowser());},
 menuEdit:async()=>openMenuDesigner()
});
async function openStudioAction(launch){
 const action=launch.action;
 if(action.classModule!=='web.studio_actions'||!Object.hasOwn(studioHandlers,action.classMethod))throw Error('The registered class/method has no web implementation.');
 await studioHandlers[action.classMethod](launch);
}
