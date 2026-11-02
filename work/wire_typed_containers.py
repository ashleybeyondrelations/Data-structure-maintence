from pathlib import Path
p=Path('outputs/prototype/erp/toolbar.py');s=p.read_text().replace('from .db import query','from .db import query\nfrom .screen_links import container_target,from_id,tab_number')
s=s.replace("'tab':s[5].strip()", "'tab':tab_number(s[5])")
s=s.replace("'tab':ref['tab_id'],'create'", "'tab':tab_number(ref['tab_id']),'target':from_id(ref['frame_id'],ref['tab_id']),'create'")
p.write_text(s)
p=Path('outputs/prototype/convert_toolbar_frames.py');s=p.read_text().replace("tab_id VARCHAR(64) NOT NULL DEFAULT ''","tab_id BIGINT UNSIGNED NULL");p.write_text(s)
p=Path('outputs/prototype/erp/frames.py');s=p.read_text().replace('from .keys import legacy_lookup_key','from .keys import legacy_lookup_key\nfrom .screen_links import content_target,implementation_target,from_id')
a=s.index('def definition(screen):');b=s.index('\ndef field_value',a)
s=s[:a]+'''def definition(screen):
 rows=m.records('AZ1039',keys=[screen]);frame=rows[0] if rows else None
 # Java containers and BDK content frames have separate identities and lookups.
 panels=[];warnings=[];version=m.epoch()
 if frame:
  st=frame['strings'];header=screen[:6]+st[15].strip() if st[15].strip() else None
  title=st[1].strip();implementation=implementation_target(screen,st[6])
  for row in m.records('AZ1439',prefix=screen):
   s=row['strings'];target=''.join(v.strip() for v in s[11:14]);part=row['key_text'][12:].strip()
   panels.append({'id':row['key_text'],'kind':'java_tab','tabId':int(part) if part.isdigit() else None,'label':s[2].strip() or s[1].strip(),'screen':target,'contentTarget':content_target(target),'feature':s[20].strip()})
 else:
  base,_=m.definition(screen);header=screen;title=base['title'];implementation=None
 members={}
 for target in dict.fromkeys(([header] if header else [])+[p['screen'] for p in panels]):
  try:members[target]=m.definition(target)[0]
  except KeyError:warnings.append({'code':'missing-screen','screen':target})
 panels=[p for p in panels if p['screen'] in members]
 if header not in members:header=None
 if not members:raise KeyError('Container has no available BDK content frames')
 result={'id':screen,'kind':'java_container' if frame else 'synthetic_java_container','containerTarget':from_id(screen),'implementationTarget':implementation,'title':title,'table':screen[:6],'synthetic':not bool(frame),'header':header,'headerContent':content_target(header) if header else None,'panels':panels,'screens':members,'warnings':warnings,'metadataVersion':version}
 result['cacheToken']=hashlib.sha256(json.dumps(result,sort_keys=True).encode()).hexdigest()
 with LOCK:
  if len(CACHE)>128:CACHE.clear()
  return CACHE.setdefault(result['cacheToken'],result)
''' +s[b:];p.write_text(s)
p=Path('outputs/prototype/erp/metadata.py');s=p.read_text();a=s.index('def catalog():');b=s.index('\ndef slot(',a)
s=s[:a]+'''def catalog():
 entries={r['key_text']:{'id':r['key_text'],'title':r['strings'][1].strip() or r['key_text'],'table':r['key_text'][:6],'kind':'bdk_content_frame'} for r in records('AZ1033')}
 for r in records('AZ1039'):entries[r['key_text']]={'id':r['key_text'],'title':r['strings'][1].strip() or r['key_text'],'table':r['key_text'][:6],'kind':'java_container'}
 return sorted(entries.values(),key=lambda r:r['id'])
''' +s[b:]
s=s.replace("value={'id':screen,'title':", "value={'id':screen,'kind':'bdk_content_frame','definitionTable':'AZ1033','title':")
s=s.replace("reserved={'metadata_interpretations'","reserved={'direct_screen_links','metadata_interpretations'");p.write_text(s)
p=Path('outputs/prototype/erp/navigation.py');s=p.read_text().replace("allowed_screens=set(screens)|allowed_screens","allowed_screens=set(screens)|set(frames)|allowed_screens");p.write_text(s)
p=Path('outputs/prototype/web/app.js');s=p.read_text().replace("el('small','',s.id)","el('small','',s.id+' · '+(s.kind==='java_container'?'Container':'BDK content'))")
s=s.replace("const launchTab=fromBrowser?originRoute?.frameAction?.tab:null;const panel=launchTab?definition.panels.find(p=>p.id.trim()===(definition.id.padEnd(12)+launchTab).trim()):null;", "const tabValue=fromBrowser?originRoute?.frameAction?.tab:null;const launchTab=tabValue===null||tabValue===undefined||Number(tabValue)===0?null:Number(tabValue);const panel=launchTab?definition.panels.find(p=>(p.tabId??Number(p.id.slice(12).trim()))===launchTab):null;")
s=s.replace("model.id+' · same AZ1033 / AZ1333 definitions'", "model.id+' · '+(activeFrame?.definition.synthetic?'Standalone container':'Java container')+' → BDK content'")
p.write_text(s)
p=Path('outputs/prototype/erp/migration_policy.py');s=p.read_text().replace("'label':'Container implementation'","'label':'Implementation container'");p.write_text(s)
p=Path('outputs/prototype/server.py');s=p.read_text().replace('frames,interpretation','frames,interpretation,screen_links');needle="   if path.path=='/api/metadata/interpretations':";i=s.index(needle);s=s[:i]+'''   if path.path=='/api/metadata/screen-link':
    nav.require_studio(user);return self.reply({'target':screen_links.resolve(arg('field'),arg('record'))})
'''+s[i:];p.write_text(s)
