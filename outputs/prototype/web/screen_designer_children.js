'use strict';
// Child browsers are AZ1633 objects, authored alongside the existing fields/panels.
function sdSelectBrowser(sid,id){screenDesign.selected={kind:'browser',screen:sid,id};screenDesign.targetScreen=sid;sdRender();}
function sdBrowserOwner(frame,b){return frame.panels.filter(p=>!p.removed&&p.x<=b.x&&p.y<=b.y&&p.x+p.width>=b.x+b.width&&p.y+p.height>=b.y+b.height).sort((a,c)=>a.width*a.height-c.width*c.height)[0]?.id||null;}
function sdBrowserNodes(frame,node,sid,panels,hosts){
 for(const b of (frame.browsers||[]).filter(b=>!b.removed)){
  const box=el('section','sd-child-browser');box.dataset.childBrowser=b.id;box.classList.toggle('sd-selected',screenDesign.selected?.id===b.id);box.classList.toggle('sd-child-hidden',!!b.hidden);
  Object.assign(box.style,{left:b.x+'px',top:b.y+'px',width:b.width+'px',height:b.height+'px'});
  box.append(el('strong','sd-child-heading',b.title+(b.hidden?' · hidden':'')),el('small','sd-child-source',b.browser));
  const table=el('div','sd-child-placeholder');const headers=el('div','sd-child-columns');for(const column of b.columnsPreview||[]){const cell=el('span','',column.label);cell.style.width=Math.max(48,column.width*8)+'px';headers.append(cell);}if(!headers.children.length)headers.textContent='Configure columns in the inspector';table.append(headers,el('p','muted','Rows are filtered to the current parent when this screen runs.'));
  box.append(table);sdMove(box,b,'browser',sid);sdPanelResizeHandle(box,b,sid,'browser');
  box.onclick=e=>{e.stopPropagation();sdSelectBrowser(sid,b.id);};screenPlaceInPanel(box,b.x,b.y,sdBrowserOwner(frame,b),panels,hosts,node);node.style.minWidth=Math.max(parseFloat(node.style.minWidth)||0,b.x+b.width+16)+'px';
 }
}
function sdBrowserInspector(root,b,selected,input){
 root.append(el('h3','','Child list'),el('small','sd-object-id',b.id));
 input('Title',b.title,v=>b.title=v);
 input('Lookup definition',b.browser,v=>{const item=designerLibrary.lookups.find(x=>x.id===v);b.browser=v;b.table=v.slice(0,6);b.editScreen=item?.editor||'';b.resolvedEditor=b.editScreen;},'text',designerLibrary.lookups.map(x=>({id:x.id,title:x.title+' · '+x.id})));
 for(const name of ['x','y','width','height'])input(name,b[name],v=>b[name]=v,'number');
 input('Visibility',b.hidden?'hidden':'visible',v=>b.hidden=v==='hidden','text',[{id:'visible',title:'Visible'},{id:'hidden',title:'Hidden'}]);
 const parent=screenDesign.doc.id.slice(0,6),relations=(b.relationships||[]).filter(r=>r.parent===parent);
 root.append(el('p','muted',relations.length===1?'Parent relationship: '+relations[0].fields.join(', ')+' → '+parent+'.'+relations[0].targetFields.join(', '):'Parent relationship is validated from SQL metadata when the screen runs. New native child lists require one complete parent relationship.'));
 root.append(el('p','muted','Child editor: '+(b.resolvedEditor||b.editScreen||'Defined by the child workflow')));
 const columns=el('button','','Edit child-list columns');columns.type='button';columns.onclick=()=>{
  if(b.id.startsWith('new:')||b.browser!==b.savedBrowser){sdMessage('Save the child-list lookup selection before editing its shared columns.');return;}
  openColumnAppearance(b.table,b.browser,'lookup',async()=>{const content=await api('/api/designer/content?id='+encodeURIComponent(selected.screen));const fresh=content.browsers.find(x=>x.id===b.id);if(fresh)b.columnsPreview=fresh.columnsPreview;sdRender();sdMessage('Shared child-list columns saved.');});
 };root.append(columns);
 const editor=b.resolvedEditor||b.editScreen;
 if(editor){const open=el('button','','Edit child container');open.type='button';open.onclick=async()=>{if(screenDesign.dirty){sdMessage('Save this design before opening the child container.');return;}const parent=screenDesign.doc.id,back=screenDesignerReturn,tab=screenDesign.active;await openScreenDesigner(editor,async()=>{await openScreenDesigner(parent,back);screenDesign.active=tab;sdRender();});sd('Back').textContent='← Back to parent container';};root.append(open);}
 const remove=el('button','danger','Remove child list');remove.type='button';remove.onclick=()=>sdChange(()=>{b.removed=true;screenDesign.selected=null;});root.append(remove);
 root.append(el('p','muted','Column changes affect every screen using this lookup definition. Drag or resize this object to change its placement.'));
}
function sdChildTabTools(root,tab){
 const sid=tab.screen,frame=screenDesign.doc.screens[sid];root.append(el('p','muted','Content frame: '+sid));
 for(const b of (frame?.browsers||[]).filter(b=>!b.removed)){
  const edit=el('button','','Edit child list: '+b.title);edit.type='button';edit.onclick=()=>sdSelectBrowser(sid,b.id);root.append(edit);
 }
 const source=el('select');source.setAttribute('aria-label','New child-list lookup');source.append(new Option('Choose an existing child lookup…',''));
 for(const item of designerLibrary.lookups||[])source.append(new Option(item.title+' · '+item.id,item.id));root.append(source);
 const add=el('button','','Add child list');add.type='button';add.onclick=()=>{const item=designerLibrary.lookups.find(x=>x.id===source.value);if(!item){sdMessage('Choose a child lookup first.');return;}sdChange(()=>{const browser={id:sdNew(),title:item.title,browser:item.id,table:item.table,x:16,y:38,width:640,height:304,hidden:false,editScreen:item.editor||'',resolvedEditor:item.editor||'',defaultCommand:'',relationships:[]};(frame.browsers??=[]).push(browser);screenDesign.selected={kind:'browser',screen:sid,id:browser.id};screenDesign.targetScreen=sid;});};root.append(add);
}
const sdOutlineWithoutBrowsers=sdOutline;
sdOutline=function(){sdOutlineWithoutBrowsers();const sid=screenDesign?.targetScreen,frame=screenDesign?.doc.screens[sid];sd('Outline').querySelector('h3').textContent='Objects & fields';if((frame?.browsers||[]).some(b=>!b.removed))for(const hint of sd('Outline').querySelectorAll(':scope > small'))hint.remove();for(const b of (frame?.browsers||[]).filter(b=>!b.removed)){const select=el('button',screenDesign.selected?.id===b.id?'active':'','Child list · '+b.title);select.type='button';select.dataset.selectBrowser=b.id;select.onclick=()=>sdSelectBrowser(sid,b.id);sd('Outline').append(select);}};
