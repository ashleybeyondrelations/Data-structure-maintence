"""Local, additive generation of ordinary BDK screens, browser columns and tools."""
from . import metadata as m,native,dictionary_schema as ds,schema_authoring
from .db import connect
from pymysql.err import IntegrityError
from register_native import Registrar
TABLES=['AZ1033','AZ1039','AZ1333','AZ1339','AZ1018','AZ1318','AZ1012','AZ1312','AZ1036','AZ1003','AZ1004','AZ1303','AZ1439','AZ1633']

def tool_number(row):
 suffix=row['key_text'][12:].strip()
 return int(suffix) if suffix.isdecimal() else None

def tool_allocator(toolbar,tools):
 """Java-padded output, native numeric uniqueness (1, 01 and '1 ' are one ID)."""
 used={tool_number(r) for r in tools}
 def allocate(preferred):
  value=preferred if preferred not in used else next((i for i in range(1,99) if i not in used),None)
  if value is None:raise ValueError('The toolbar has no free numeric tool IDs. Existing tools were preserved.')
  used.add(value);return toolbar.ljust(12)+str(value).zfill(2)
 return allocate

def checked_spec(table):
 spec=ds.definition(table)
 if not spec or spec['adapter']!='columns' or spec['role']=='platform':raise ValueError('Apply a native table schema before building its interface.')
 plan=ds.plan(table)
 if not plan['matches']:raise ValueError('Update and verify the SQL schema before generating the interface. '+' '.join(plan['blocked']))
 return spec

def prepare(table):
 spec=checked_spec(table);cid=table+'MASTER'
 frame=m.records('AZ1039',keys=[cid]);browser=m.records('AZ1018',keys=[cid])
 content=table+(frame[0]['strings'][15].strip() or 'MASTER') if frame else cid
 toolbar=table+(browser[0]['strings'][27].strip() or 'MASTER') if browser else cid
 controls=screen_controls(cid)
 bound={''.join(v.strip() for v in r['strings'][2:5]) for r in controls}
 shown={''.join(v.strip() for v in r['strings'][2:5]) for r in m.records('AZ1318',prefix=cid)}
 fields=[c for c in spec['columns'] if c['code']!='A000']
 return {'interaction':'tableInterface','table':table,'title':spec['title'],'editor':cid,'content':content,'browser':cid,'toolbar':toolbar,
         'existingScreen':bool(frame),'existingBrowser':bool(browser),'existingContent':bool(m.records('AZ1033',keys=[content])),'existingToolbar':bool(m.records('AZ1012',keys=[toolbar])),
         'proposalToken':m.epoch(),'screenFields':[{'id':c['code'],'label':c['label']} for c in fields if c['code']!='MD01' and c['field'] not in bound],
         'browserFields':[{'id':c['code'],'label':c['label']} for c in fields if c['field'] not in shown]}

def screen_controls(cid):
 frames=m.records('AZ1039',keys=[cid]);contents={cid}
 if frames and frames[0]['strings'][15].strip():contents.add(cid[:6]+frames[0]['strings'][15].strip())
 for tab in m.records('AZ1439',prefix=cid):
  target=''.join(v.strip() for v in tab['strings'][11:14])
  if target:contents.add(target)
 return [r for content in sorted(contents) for r in m.records('AZ1333',prefix=content)]

def generate(table,add_screen_fields=True,add_browser_fields=True,proposal_token=None):
 if type(add_screen_fields) is not bool or type(add_browser_fields) is not bool:raise ValueError('Choose whether to add new screen fields and browser columns.')
 spec=checked_spec(table)
 cid=table+'MASTER';title=spec['title'];added=[];notices=[]
 existing_frame=m.records('AZ1039',keys=[cid]);existing_browser=m.records('AZ1018',keys=[cid])
 content=table+(existing_frame[0]['strings'][15].strip() or 'MASTER') if existing_frame else cid
 toolbar_id=table+(existing_browser[0]['strings'][27].strip() or 'MASTER') if existing_browser else cid

 fields={r['key_text'][6:]:r for r in m.records('AZ1002',prefix=table)}
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   if proposal_token is not None and proposal_token!=m.epoch():raise native.Conflict('Definitions changed after this preview. Reopen Build interface to review the current plan.')
   reg=Registrar(q,TABLES)
   def put(t,key,s=None,n=None):
    rows=m.records(t,keys=[key])
    if rows:return rows[0]
    row=reg.record(t,key);row['strings'][0]=key
    for i,v in (s or {}).items():row['strings'][i]=v
    for i,v in (n or {}).items():row['numbers'][i]=str(v)
    reg.put(t,row);added.append(t+':'+key);return row
   put('AZ1033',content,{1:title});frame=put('AZ1039',cid,{1:title,15:'MASTER',39:'Z'},{22:1100,23:780})
   if not frame['strings'][15].strip():
    frame['strings'][15]=content[6:];reg.put('AZ1039',frame,replace=True)
   from .frame_classes import ensure
   ensure(q,cid)
   put('AZ1018',cid,{1:title,22:'Z',27:'MASTER'})
   put('AZ1012',toolbar_id,{1:title+' tools'})
   # Existing designs/columns are preserved; append newly declared fields only.
   controls=screen_controls(cid);bound={''.join(v.strip() for v in r['strings'][2:5]) for r in controls};next_control=max([int(r['key_text'][12:]) for r in controls if r['key_text'][:12]==content]+[0])+1000
   columns=m.records('AZ1318',prefix=cid);shown={''.join(v.strip() for v in r['strings'][2:5]) for r in columns};next_column=max([int(r['key_text'][12:]) for r in columns]+[0])+1000
   y=max([(float(r['numbers'][91] or 0) if float(r['numbers'][96] or 0) else float(r['numbers'][2] or 0)*19)+(114 if r['strings'][30].strip()=='INPUTB' else 57) for r in controls if r['key_text'][:12]==content]+[38])
   for c in spec['columns']:
    code=c['code'];row=fields.get(code)
    if not row or code=='A000':continue
    s=row['strings'];n=row['numbers'];typ=c['sqlType'];label=s[10].strip() or s[1].strip();kind='CHECKB' if typ=='tinyint(1)' else 'INPUTN' if typ.startswith(('decimal','int','bigint','smallint','float','double')) else 'INPUTB' if typ.endswith('text') else 'INPUTD' if typ=='date' else 'INPUTX' if typ.startswith(('datetime','timestamp')) else 'INPUTE'
    if s[29].strip() in ['INPUTE','INPUTN','INPUTB','INPUTD','INPUTX','CHECKB','RADIOB','LISTBN']:kind=s[29].strip()
    fallback=16 if kind in ['INPUTN','CHECKB'] else min(42,max(8,int(float(n[2] or 42)))) if kind!='INPUTB' else 42
    width=int(float(n[25] or 0) or float(n[22] or 0) or fallback);font=int(float(n[23] or 0) or 13)
    if code!='MD01' and c['field'] not in bound and (not existing_frame or add_screen_fields):
     put('AZ1333',content+str(next_control).zfill(6),{1:label,8:label,2:table[:2],3:table[2:],4:code,30:kind,7:s[6].strip(),50:s[44].strip(),51:s[41].strip(),55:s[44].strip(),56:s[41].strip(),90:s[48].strip() or s[46].strip()},{1:30,2:int(y/19),3:width,7:2,8:int(y/19),9:28,17:font,27:font,15:0,25:0,35:1,52:1,61:1,90:240,91:y,92:16,93:y,96:1})
     next_control+=1000;y+=114 if kind=='INPUTB' else 57
    if c['field'] not in shown and (not existing_browser or add_browser_fields):
     put('AZ1318',cid+str(next_column).zfill(6),{1:s[1].strip(),8:s[9].strip() or s[1].strip(),2:table[:2],3:table[2:],4:code},{1:next_column,3:16 if kind in ['INPUTN','CHECKB'] else 32,17:16 if kind in ['INPUTN','CHECKB'] else 32,31:int(n[5] or 0)})
     next_column+=1000
   # Java-compatible frame class and shared Create/Edit toolbar metadata.
   from .frame_classes import read,class_target
   custom=read(q,'AZ1036',frame['strings'][6].strip()) if frame['strings'][6].strip() else None
   cls=custom['key_text'].strip() if custom and class_target(custom)==cid else 'EDIT'+cid
   # The shared AZ1039 on-save hook registers this class transactionally.
   tools=[r for r in m.records('AZ1312',prefix=toolbar_id) if r['key_text'][:12].rstrip()==toolbar_id.rstrip()]
   tool_key=tool_allocator(toolbar_id,tools)
   used={tool_number(r) for r in tools}
   for number,label,create in [(1,'Edit record',False),(2,'Create record',True),(99,'Edit record',False)]:
    if number==99 and 99 in used:continue
    found=any(r['strings'][9].strip()==cls and bool(float(r['numbers'][8] or 0))==create and (number!=99 or tool_number(r)==99) for r in tools)
    if not found:put('AZ1312',tool_key(number),{1:label,2:label,9:cls,90:'TOOLBAR'},{0:number,8:int(create),9:int(create),10:1})
   # Keep the established Studio authorization and reviewed delete/clone flow.
   from .browser_tools import toolbar_action
   from .toolbar_tabs import category
   # Repair earlier Build interface output without reclassifying custom Java tools.
   for row in tools:
    if row['strings'][9].strip() in ['WEB:BROWSER:CLONE','WEB:BROWSER:DELETE'] and category(row)!='STUDIO':
     row['strings'][90]='STUDIO';reg.put('AZ1312',row,replace=True)
   operations={a['studioOperation'] for r in tools if category(r)=='STUDIO' and (a:=toolbar_action(cid,r,{'studio':True}))}
   for number,label,class_id in [(3,'Clone record','WEB:BROWSER:CLONE'),(4,'Delete selected','WEB:BROWSER:DELETE')]:
    if ('clone' if number==3 else 'delete') not in operations:put('AZ1312',tool_key(number),{1:label,2:label,4:'Z',9:class_id,90:'STUDIO'},{0:number,10:1})
   standards={r['strings'][13].strip():r['key_text'].strip() for r in m.records('AZ1063')}
   buttons=m.records('AZ1339',prefix=cid);next_button=max([int(r['key_text'][12:]) for r in buttons]+[0])+1000
   for i,(label,routine) in enumerate([('New','ADD_RECORD'),('Save','SAVE_RECORD'),('Abandon changes','ABORT_EDIT')],1):
    if any(r['strings'][14].strip()==routine or standards.get(routine) and r['strings'][13].strip()==standards[routine] for r in buttons):continue
    put('AZ1339',cid+str(next_button).zfill(6),{1:label,2:label,11:'TOOLBN',13:standards.get(routine,''),14:routine},{0:(i-1)*130,2:120,3:28});next_button+=1000
   child_lookup(q,reg,put,table,spec,title,notices,add_browser_fields)
   q.execute('UPDATE sql_dictionary_tables SET editor=%s WHERE table_id=%s',[cid,table])
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except IntegrityError as error:
   db.rollback()
   if error.args and error.args[0]==1062:raise ValueError('Interface generation conflicted with an existing metadata ID. No changes were saved. Refresh the plan and retry.') from error
   raise
  except BaseException:db.rollback();raise
 schema_authoring.invalidate()
 return {'table':table,'browser':cid,'editor':cid,'added':len(added),'message':title+': browser and editor ready. Existing layout edits were preserved. No menu entry was added.'+(' '+' '.join(notices) if notices else ''),'notices':notices}

def child_lookup(q,reg,put,table,spec,title,notices,add_columns=True):
 """Use ordinary lookup/tab records, never an unscoped custom query."""
 from .embedded import keys,parent_bindings,Unavailable
 child_keys=keys(table)
 if len(child_keys)<2:return
 parent=''.join(v.strip() for v in child_keys[-2]['strings'][17:19])
 if not parent or parent==table:return
 try:parent_bindings(child_keys,parent,keys(parent))
 except Unavailable:
  notices.append('Child lookup skipped: the complete parent-key relationship is not defined.');return
 cid=table+'MASTER'
 # A dedicated index avoids changing an existing browser's custom ordering/filter.
 lookup_id=table+'CHILDS'
 put('AZ1004',lookup_id,{1:title+' by parent',**{i+2:r['key_text'][6:] for i,r in enumerate(child_keys[:8])},11:'Z'})
 put('AZ1003',lookup_id,{1:title,4:'CHILDS'})
 columns=m.records('AZ1303',prefix=lookup_id);shown={r['strings'][2].strip() for r in columns};suffix=max([int(r['key_text'][12:]) for r in columns]+[0])+1000
 for c in spec['columns']:
  if c['code']=='A000' or c['code'] in shown or columns and not add_columns:continue
  put('AZ1303',lookup_id+str(suffix).zfill(6),{1:c['label'],2:c['code'],3:c['label'],8:table[:2],9:table[2:]},{4:24,7:24});suffix+=1000
 parent_spec=ds.definition(parent);parent_editor=(parent_spec or {}).get('editor') or parent+'MASTER'
 if not m.records('AZ1039',keys=[parent_editor]):
  notices.append('Child lookup created. Build the parent interface, then rebuild this child to attach its lookup tab.');return
 tabs=m.records('AZ1439',prefix=parent_editor)
 # Respect an existing lookup for this child, including a hand-authored tab.
 contents={parent+'MASTER'}
 parent_frame=m.records('AZ1039',keys=[parent_editor])[0]
 if parent_frame['strings'][15].strip():contents.add(parent+parent_frame['strings'][15].strip())
 contents.update(''.join(v.strip() for v in t['strings'][11:14]) for t in tabs)
 if any(''.join(v.strip() for v in o['strings'][10:12])==table and float(o['numbers'][5] or 0) for content in contents if content for o in m.records('AZ1633',prefix=content)):
  notices.append('Existing parent child-lookup layout preserved.');return
 content=parent+table
 if m.records('AZ1033',keys=[content]):
  content=next((parent+'L'+str(i).zfill(5) for i in range(1,100000) if not m.records('AZ1033',keys=[parent+'L'+str(i).zfill(5)])),None)
  if not content:raise ValueError('No content frame IDs remain for the child lookup.')
 put('AZ1033',content,{1:title})
 put('AZ1633',content+'001000',{1:title,3:title,10:table[:2],11:table[2:],12:'CHILDS',14:cid},{0:0,1:105,2:0,3:18,5:1})
 suffix=max([int(t['key_text'][12:]) for t in tabs]+[0])+1000
 position=max([float(t['numbers'][0] or 0) for t in tabs]+[0])+1
 put('AZ1439',parent_editor+str(suffix).zfill(6),{1:title,2:title,11:parent[:2],12:parent[2:],13:content[6:]},{0:position,7:13})
 notices.append('Added a parent-scoped '+title+' lookup tab to '+parent_editor+'.')
