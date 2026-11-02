from pathlib import Path
root=Path('outputs/prototype')
(root/'erp/layout.py').write_text('''"""Pure translation of legacy Java desktop layout metadata (8 × 19 grid)."""
def number(record, index, default=0):
 values=record.get('numbers') or []
 try:return float(values[index] or 0) if index<len(values) else default
 except (ValueError,TypeError):return default

def field(record):
 strings=record.get('strings') or []
 def text(i):return strings[i].strip() if i<len(strings) else ''
 result={'unpinned':bool(number(record,61))}
 for name,start,size,font in [('label',7,10,50),('data',1,20,55),('description',4,30,60)]:
  result[name]={'x':number(record,start)*8+number(record,size+2),'y':number(record,start+1)*19+number(record,size+3),'length':number(record,start+2),'hidden':bool(number(record,size+5)),'fontSize':number(record,size+7) or 13,'fontFace':text(font),'fontStyle':text(font+1)}
 return result

def screen(objects, fields):
 panels=[]
 for record in objects:
  s=record.get('strings') or []
  if not number(record,16):continue
  panels.append({'id':record['key_text'],'title':s[3].strip() if len(s)>3 else '', 'x':number(record,0)*8,'y':number(record,2)*19,'width':max(8,number(record,1)*8),'height':max(19,number(record,3)*19),'hidden':bool(number(record,20))})
 width=max([320]+[p['x']+p['width'] for p in panels]+[f['placement']['data']['x']+max(80,f['displayLength']*8)+210 for f in fields if not f['ignored']])
 height=max([80]+[p['y']+p['height'] for p in panels]+[f['placement']['data']['y']+36 for f in fields if not f['ignored']])
 return {'mode':'java-desktop','grid':{'width':8,'height':19},'width':width+16,'height':height+16,'panels':panels,'provenance':'AZ1333 / AZ1633'}
''')
p=root/'erp/metadata.py';s=p.read_text();s=s.replace("f['sensitive']=sensitive(f);fields.append(f)","from . import layout\n  f['placement']=layout.field(r)\n  f['sensitive']=sensitive(f);fields.append(f)")
s=s.replace("containers=[{'id':", "objects=records('AZ1633',prefix=screen)\n containers=[{'id':").replace("for r in records('AZ1633',prefix=screen)]","for r in objects]")
s=s.replace('value=decorate_model(value)','value=decorate_model(value)\n if not value.get("native") and not any(f.get("nativeColumn") for f in fields):\n  from . import layout\n  value["layout"]=layout.screen(objects,fields)')
p.write_text(s)
p=root/'web/frames.js';s=p.read_text().replace('rows:screens.flatMap(s=>s.rows),','rows:screens.flatMap(s=>s.rows),regions:screens,');p.write_text(s)
p=root/'web/app.js';s=p.read_text().replace(" const lookups=model.fields.filter", " if(model.regions?.some(s=>s.layout?.mode==='java-desktop'))renderJavaLayout(model);else{const tabs=$('tabs');document.querySelector('.frame-command-area').before(tabs);}\n const lookups=model.fields.filter");p.write_text(s)
p=root/'web/index.html';s=p.read_text().replace('<link rel="stylesheet" href="style.css">','<link rel="stylesheet" href="style.css"><link rel="stylesheet" href="java_layout.css">').replace('<script src="app.js"','<script src="java_layout.js"></script><script src="app.js"');p.write_text(s)
