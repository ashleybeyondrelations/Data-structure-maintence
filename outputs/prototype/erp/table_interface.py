"""Local, additive generation of ordinary BDK screens, browser columns and tools."""
from . import metadata as m,native,dictionary_schema as ds,schema_authoring
from .db import connect
from register_native import Registrar
TABLES=['AZ1033','AZ1039','AZ1333','AZ1339','AZ1018','AZ1318','AZ1012','AZ1312','AZ1036']

def generate(table):
 spec=ds.definition(table)
 if not spec or spec['adapter']!='columns' or spec['role']=='platform':raise ValueError('Apply a native table schema before building its interface.')
 plan=ds.plan(table)
 if not plan['matches']:raise ValueError('Update and verify the SQL schema before generating the interface. '+' '.join(plan['blocked']))
 cid=table+'MASTER';title=spec['title'];added=[]
 fields={r['key_text'][6:]:r for r in m.records('AZ1002',prefix=table)}
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   reg=Registrar(q,TABLES)
   def put(t,key,s=None,n=None):
    rows=m.records(t,keys=[key])
    if rows:return rows[0]
    row=reg.record(t,key);row['strings'][0]=key
    for i,v in (s or {}).items():row['strings'][i]=v
    for i,v in (n or {}).items():row['numbers'][i]=str(v)
    reg.put(t,row);added.append(t+':'+key);return row
   put('AZ1033',cid,{1:title});put('AZ1039',cid,{1:title,15:'MASTER',39:'Z'},{22:1100,23:780})
   put('AZ1018',cid,{1:title,22:'Z',27:'MASTER'})
   put('AZ1012',cid,{1:title+' tools'})
   # Existing designs/columns are preserved; append newly declared fields only.
   controls=m.records('AZ1333',prefix=cid);bound={''.join(v.strip() for v in r['strings'][2:5]) for r in controls};next_control=max([int(r['key_text'][12:]) for r in controls]+[0])+1000
   columns=m.records('AZ1318',prefix=cid);shown={''.join(v.strip() for v in r['strings'][2:5]) for r in columns};next_column=max([int(r['key_text'][12:]) for r in columns]+[0])+1000
   y=max([float(r['numbers'][2] or 0)*19+76 for r in controls]+[38])
   for c in spec['columns']:
    code=c['code'];row=fields.get(code)
    if not row or code=='A000':continue
    s=row['strings'];n=row['numbers'];typ=c['sqlType'];label=s[10].strip() or s[1].strip();kind='CHECKB' if typ=='tinyint(1)' else 'INPUTN' if typ.startswith(('decimal','int','bigint','smallint','float','double')) else 'INPUTB' if typ.endswith('text') else 'INPUTD' if typ=='date' else 'INPUTX' if typ.startswith(('datetime','timestamp')) else 'INPUTE'
    if s[29].strip() in ['INPUTE','INPUTN','INPUTB','INPUTD','INPUTX','CHECKB','RADIOB','LISTBN']:kind=s[29].strip()
    fallback=16 if kind in ['INPUTN','CHECKB'] else min(42,max(8,int(float(n[2] or 42)))) if kind!='INPUTB' else 42
    width=int(float(n[25] or 0) or float(n[22] or 0) or fallback);font=int(float(n[23] or 0) or 13)
    if c['field'] not in bound:
     put('AZ1333',cid+str(next_control).zfill(6),{1:label,8:label,2:table[:2],3:table[2:],4:code,30:kind,7:s[6].strip(),50:s[44].strip(),51:s[41].strip(),55:s[44].strip(),56:s[41].strip(),90:s[48].strip() or s[46].strip()},{1:30,2:int(y/19),3:width,7:2,8:int(y/19),9:28,17:font,27:font,15:0,25:0,35:1,52:1,61:1,90:240,91:y,92:16,93:y,96:1})
     next_control+=1000;y+=114 if kind=='INPUTB' else 57
    if c['field'] not in shown:
     put('AZ1318',cid+str(next_column).zfill(6),{1:s[1].strip(),8:s[9].strip() or s[1].strip(),2:table[:2],3:table[2:],4:code},{1:next_column,3:16 if kind in ['INPUTN','CHECKB'] else 32,17:16 if kind in ['INPUTN','CHECKB'] else 32,31:int(n[5] or 0)})
     next_column+=1000
   # Java-compatible frame class and shared Create/Edit toolbar metadata.
   cls='EDIT'+cid
   put('AZ1036',cls.ljust(60),{1:'Create / edit '+title,2:table[:2],3:table[2:],4:'MASTER',15:'edit'+cid+'.java'})
   for number,label,create in [(1,'Edit record',False),(2,'Create record',True),(99,'Edit record',False)]:
    tool=put('AZ1312',cid+str(number).zfill(2),{1:label,2:label,9:cls,90:'TOOLBAR'},{0:number,8:int(create),9:int(create),10:1})
    if not create and tool['strings'][9].strip()==cls and not any(tool['strings'][i].strip() for i in [3,16,17]) and not float(tool['numbers'][8] or 0):
     q.execute('INSERT IGNORE INTO toolbar_frame_targets(toolbar_key,frame_id,tab_id,legacy_class,origin,container_module,container_table,container_id) VALUES(%s,%s,NULL,%s,%s,%s,%s,%s)',[tool['key_text'],cid,cls,'native_generator',table[:2],int(table[2:]),'MASTER'])
   standards={r['strings'][13].strip():r['key_text'].strip() for r in m.records('AZ1063')}
   for i,(label,routine) in enumerate([('New','ADD_RECORD'),('Save','SAVE_RECORD'),('Abandon changes','ABORT_EDIT')],1):put('AZ1339',cid+str(i*1000).zfill(6),{1:label,2:label,11:'TOOLBN',13:standards.get(routine,''),14:routine},{0:(i-1)*130,2:120,3:28})
   q.execute('UPDATE sql_dictionary_tables SET editor=%s WHERE table_id=%s',[cid,table])
   node='APP:TABLE:'+table
   q.execute("INSERT IGNORE INTO app_menu_nodes(node_id,parent_id,node_kind,title,sort_order,browser_module,browser_table,browser_id,required_group,parameters,source_system,local_override,active) VALUES(%s,'APP:DESIGN','browser',%s,20,%s,%s,'MASTER','Z','{}','app',TRUE,TRUE)",[node,title,table[:2],int(table[2:])])
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 schema_authoring.invalidate()
 return {'table':table,'browser':cid,'editor':cid,'added':len(added),'message':title+': browser and editor ready under Design and administration. Existing layout edits were preserved.'}
