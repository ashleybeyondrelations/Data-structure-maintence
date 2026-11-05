'use strict';
// Runtime-only mobile pinning: never write these derived positions to metadata.
function mobilePinnedFields(fields,panels,descriptions={}){
 const result=fields.map(f=>({...f})),groups=new Map();
 for(const f of result){const g=screenFieldGeometry(f);if(f.ignored||f.removed||(f.unpinned??f.placement?.unpinned??false)||g.kind==='static'||(g.labelHidden&&g.dataHidden&&g.descHidden))continue;
  const owner=screenFieldPanel(f,panels);f.runtimePanel=owner;const group=groups.get(owner)||[];group.push(f);groups.set(owner,group);
 }
 for(const group of groups.values()){
  const rows=new Map();for(const f of group){const y=screenFieldGeometry(f).y;const row=rows.get(y)||[];row.push(f);rows.set(y,row);}let bottom=-Infinity;
  for(const [originalY,row] of [...rows].sort((a,b)=>a[0]-b[0])){const top=Math.max(originalY,bottom+12);let rowBottom=top;
   for(const f of row){const g=screenFieldGeometry(f),p=f.placement||{},line=style=>Math.ceil(Math.max(19,(style?.fontSize||13)*1.4)),wrap=(text,style)=>Math.max(1,Math.ceil(String(text||'').length*(style?.fontSize||13)*.6/Math.max(48,g.width)))*line(style),labelHeight=g.labelHidden?0:wrap(f.label,p.label),inputHeight=g.dataHidden?0:(g.kind==='textarea'?g.height:Math.max(32,g.height)),inputTop=labelHeight+(labelHeight&&inputHeight?4:0),descTop=inputTop+inputHeight+(!g.descHidden&&(labelHeight||inputHeight)?4:0),descHeight=g.descHidden?0:wrap(descriptions[f.id],p.description),height=Math.max(1,descTop+descHeight);
    f.runtimeGeometry={...g,y:top,height,labelX:g.x,labelY:top,labelAnchor:'left',descX:g.x,descY:top+descTop,inputTop,inputHeight,mobilePinned:true};rowBottom=Math.max(rowBottom,top+height);
   }bottom=rowBottom;
  }
 }
 return result;
}
// Reparent controls to retain their values, identities, hooks, and runtime state.
function renderJavaLayout(model,host=$('fields'),tabs=$('tabs'),instance=activeFrame){
 const boxes=new Map([...host.querySelectorAll('.field-box')].map(box=>[box.querySelector('[data-field]')?.dataset.controlId||box.querySelector('[data-field]')?.id,box]));host.classList.add('layout-container');host.dataset.frameMode=model.frame.isMobile?'mobile':'desktop';host.style.width=(model.frame.desktopLayout?.preferredWidth||1000)+'px';host.style.minHeight=(model.frame.desktopLayout?.preferredHeight||760)+'px';const fragment=document.createDocumentFragment();tabs.classList.add('layout-tabs');let insertedTabs=false;
 for(const originalRegion of model.regions){
  const region=model.frame.isMobile?{...originalRegion,fields:mobilePinnedFields(originalRegion.fields,originalRegion.layout?.panels||[],instance?.descriptions)}:originalRegion;
  if(region.id!==model.frame.header&&!insertedTabs){if(model.tabs.length)fragment.append(tabs);insertedTabs=true;}
  const section=el('section','java-region layout-region'+(region.id===model.frame.header?' layout-header':' layout-tab-area'));section.dataset.screen=region.id;section.setAttribute('aria-label',region.title||region.id);const layout=region.layout;
  if(!layout){for(const f of region.fields){const box=boxes.get(f.id);if(box)section.append(box);}for(const object of region.embeddedBrowsers||[]){if(object.hidden)continue;const grid=createEmbeddedBrowser(object,instance);grid.classList.add('flow-embedded-browser');grid.style.height=object.geometry.height+'px';section.append(grid);}fragment.append(section);continue;}
  const size=screenFrameSize(region.fields,layout.panels,{objects:region.embeddedBrowsers,minWidth:model.frame.isMobile?0:320}),canvas=el('div','java-canvas layout-frame');section.hidden=size.height===0&&!(region.embeddedBrowsers||[]).some(b=>!b.hidden);Object.assign(canvas.style,{width:size.width+'px',height:size.height+'px'});
  const renderedPanels=screenRenderPanels(region.fields,layout.panels,{objects:region.embeddedBrowsers}).filter(p=>!p.hidden&&!p.empty),parents=new Map(renderedPanels.map(p=>[p.id,p.parent])),panelHosts=new Map();
  for(const panel of renderedPanels){const host=screenPanelNode(panel);panelHosts.set(panel.id,host);Object.assign(host.box.style,{width:panel.width+'px',height:panel.height+'px'});}
  for(const panel of renderedPanels){const host=panelHosts.get(panel.id);screenPlaceInPanel(host.box,panel.x,panel.y,parents.get(panel.id),renderedPanels,panelHosts,canvas);}

  for(const f of region.fields){const box=boxes.get(f.id);if(!box||!f.placement)continue;const p=f.placement,g=screenFieldGeometry(f);box.classList.add('java-field');box.classList.toggle('mobile-pinned',!!g.mobilePinned);box.title=f.key;const input=box.querySelector('[data-field]'),label=box.querySelector('label'),control=box.querySelector('.field-control,.check-control')||input,help=box.querySelector('.field-help'),desc=box.querySelector('.relation-desc');Object.assign(box.style,{left:g.x+'px',top:g.y+'px',width:g.width+'px',height:g.height+'px'});screenFont(control,p.data);screenFont(label,p.label);if(model.frame.isMobile&&!g.mobilePinned)label.style.maxWidth=Math.max(80,p.label.length*8)+'px';
   if(g.kind==='textarea'){input.style.height=(g.inputHeight??g.height)+'px';input.style.minHeight=(g.inputHeight??g.height)+'px';}if(g.kind==='static'){box.style.left=g.labelX+'px';box.style.top=g.labelY+'px';screenFont(input,p.label);}label.hidden=g.labelHidden||g.kind==='static';control.hidden=g.kind==='static'?g.labelHidden:g.dataHidden;input.setAttribute('aria-label',f.label||f.key);Object.assign(label.style,{left:(g.labelX-g.x)+'px',right:'auto',top:(g.labelY-g.y)+'px',transform:g.labelAnchor==='right'?'translateX(-100%)':'none'});
   if(g.mobilePinned){Object.assign(control.style,{position:'absolute',left:'0px',top:g.inputTop+'px',width:'100%',height:g.inputHeight+'px'});Object.assign(label.style,{width:g.width+'px',maxWidth:g.width+'px',lineHeight:Math.ceil(Math.max(19,(p.label?.fontSize||13)*1.4))+'px'});}
   if(help){help.firstChild.hidden=true;help.classList.add('java-help');}if(desc){desc.hidden=g.descHidden;screenFont(desc,p.description);Object.assign(desc.style,{left:(g.descX-g.x)+'px',top:(g.descY-g.y)+'px'});if(g.mobilePinned)Object.assign(desc.style,{width:g.width+'px',lineHeight:Math.ceil(Math.max(19,(p.description?.fontSize||13)*1.4))+'px'});}if(input.type==='checkbox'||input.type==='radio'){const duplicate=control.querySelector('span');if(duplicate)duplicate.hidden=true;}screenPlaceInPanel(box,g.kind==='static'?g.labelX:g.x,g.kind==='static'?g.labelY:g.y,screenFieldPanel(f,renderedPanels),renderedPanels,panelHosts,canvas);
  }
  for(const object of region.embeddedBrowsers||[]){if(object.hidden)continue;const grid=createEmbeddedBrowser(object,instance);Object.assign(grid.style,{left:object.geometry.x+'px',top:object.geometry.y+'px',width:object.geometry.width+'px',height:object.geometry.height+'px'});const owner=renderedPanels.filter(p=>p.x<=object.geometry.x&&p.y<=object.geometry.y&&p.x+p.width>=object.geometry.x+object.geometry.width&&p.y+p.height>=object.geometry.y+object.geometry.height).sort((a,b)=>a.width*a.height-b.width*b.height)[0];screenPlaceInPanel(grid,object.geometry.x,object.geometry.y,owner?.id,renderedPanels,panelHosts,canvas);canvas.style.width=Math.max(parseFloat(canvas.style.width),object.geometry.x+object.geometry.width+16)+'px';canvas.style.height=Math.max(parseFloat(canvas.style.height),object.geometry.y+object.geometry.height+16)+'px';}
  section.append(canvas);fragment.append(section);
 }
 host.replaceChildren(fragment);if(!insertedTabs&&model.tabs.length)host.append(tabs);if(!tabs.isConnected)host.append(tabs);tabs.hidden=!model.tabs.length;
}
