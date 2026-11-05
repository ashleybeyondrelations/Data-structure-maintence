"""Transactional on-save registration for containers and their edited content."""
import hashlib,re
from . import metadata as m,native

MARKER='Frame registration: '
TABLES={'AZ1039','AZ1033','AZ1333','AZ1439','AZ1339','AZ1633'}
IDENT=re.compile(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}')
def read(q,table,key):
 source=m.source(table);width=60 if table=='AZ1036' else 12
 candidates=list(dict.fromkeys([key,key.ljust(width)]))
 digests=[hashlib.sha256(k.encode('latin1')).digest() for k in candidates]
 q.execute('SELECT key_text,strings,numbers FROM '+m.record_sql(source['id'])+' WHERE source_id=%s AND key_hash IN ('+','.join(['%s']*len(digests))+') FOR UPDATE',[source['id'],*digests])
 rows=q.fetchall()
 if len(rows)>1:raise native.Conflict('Duplicate metadata identities for '+table+' '+key+'.')
 if not rows:return None
 row=m.unpack(rows[0]);row['strings']=['' if v is None else str(v) for v in row['strings']];row['numbers']=['0' if v is None else str(v) for v in row['numbers']];return row

def class_target(row):
 s=row['strings']
 return s[2].strip()+s[3].strip().zfill(4)+s[4].strip() if all(s[i].strip() for i in [2,3,4]) else None

def seen(q,name):
 value=getattr(q,name,None)
 if not isinstance(value,set):value=set();setattr(q,name,value)
 return value

def before_save(q,record,changed=None):
 """Called before AZ1039 is persisted; class and frame share one transaction."""
 cid=record['key_text'].strip()
 if not IDENT.fullmatch(cid):raise ValueError('A frame needs a valid module, table and container ID before registering its class.')
 s=record['strings'];canonical='EDIT'+cid;symbol=s[6].strip();old=read(q,'AZ1039',cid)
 # An explicit custom class already pointing at this frame stays authoritative.
 custom=read(q,'AZ1036',symbol) if symbol and symbol!=canonical else None
 if custom and class_target(custom)==cid:
  seen(q,'_frame_classes_seen').add(cid);return False
 row=read(q,'AZ1036',canonical)
 if row:
  for slot,wanted in [(2,cid[:2]),(3,cid[2:6]),(4,cid[6:])]:
   value=row['strings'][slot].strip()
   if slot==3 and value:value=value.zfill(4)
   if value and value!=wanted:raise native.Conflict('Class '+canonical+' already points to another frame. Its registration was preserved.')
 from register_native import Registrar
 reg=Registrar(q,['AZ1036']);existing=bool(row);row=row or reg.record('AZ1036',canonical.ljust(60));dirty=not existing
 def assign(slot,value):
  nonlocal dirty
  if row['strings'][slot]!=value:row['strings'][slot]=value;dirty=True
 assign(0,row['key_text'].strip())
 for slot,value in [(2,cid[:2]),(3,cid[2:6]),(4,cid[6:])]:
  if not row['strings'][slot].strip():assign(slot,value)
 title=s[1].strip() or cid;label=row['strings'][1].strip();old_title=old['strings'][1].strip() if old else None
 if not label or old_title and label==old_title:assign(1,title[:90])
 elif old_title and label=='Create / edit '+old_title:assign(1,('Create / edit '+title)[:90])
 if not row['strings'][15].strip():assign(15,'edit'+cid+'.java')
 if not existing:assign(12,MARKER+cid)
 if dirty:reg.put('AZ1036',row,replace=existing);reg.finish()
 linked=False
 if not symbol:s[6]=canonical;linked=True
 if changed is not None and (linked or dirty):changed.add('A006')
 seen(q,'_frame_classes_seen').add(cid)
 return linked or dirty

def ensure(q,cid):
 cid=cid.strip()
 if cid in seen(q,'_frame_classes_seen'):return
 row=read(q,'AZ1039',cid)
 if not row:return
 previous=row['strings'][6];changed=set();before_save(q,row,changed)
 if row['strings'][6]!=previous:
  # The shared writer is also used here; before_save is idempotent.
  from register_native import Registrar
  reg=Registrar(q,['AZ1039']);reg.put('AZ1039',row,replace=True);reg.finish()

def after_save(q,table,record):
 if table not in TABLES or table=='AZ1039':return
 key=record['key_text'].strip()
 if table in ['AZ1439','AZ1339']:
  ensure(q,key[:12]);return
 content=key if table=='AZ1033' else key[:12]
 visited=seen(q,'_frame_class_contents')
 if content in visited:return
 visited.add(content)
 # Headers and tab content can be shared by several containers. Register each.
 from .dictionary_schema import definition
 frame=definition('AZ1039');tab=definition('AZ1439');fc={c['code']:c['name'] for c in frame['columns']};tc={c['code']:c['name'] for c in tab['columns']}
 q.execute('SELECT __legacy_key FROM '+native.ident(frame['sqlName'])+' WHERE '+native.ident(fc['C000'])+'=%s AND '+native.ident(fc['C001'])+'=%s AND '+native.ident(fc['A015'])+'=%s',[content[:2],int(content[2:6]),content[6:]])
 owners={r['__legacy_key'].strip() for r in q.fetchall()}
 q.execute('SELECT __legacy_key FROM '+native.ident(tab['sqlName'])+' WHERE '+native.ident(tc['A011'])+'=%s AND '+native.ident(tc['A012'])+'=%s AND '+native.ident(tc['A013'])+'=%s',[content[:2],int(content[2:6]),content[6:]])
 owners.update(r['__legacy_key'][:12].strip() for r in q.fetchall())
 for owner in sorted(owners):ensure(q,owner)


def owned_registration(spec,row,parent):
 """Only registrations explicitly created by this hook are owned metadata."""
 if spec['table']!='AZ1036':return False
 columns={c['code']:c['name'] for c in spec['columns']}
 return str(row.get(columns['C000']) or '').strip()=='EDIT'+parent.strip() and str(row.get(columns['A012']) or '').strip()==MARKER+parent.strip()
