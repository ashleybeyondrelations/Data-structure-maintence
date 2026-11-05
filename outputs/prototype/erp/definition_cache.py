"""Bounded definition caches with observed record dependencies, never user data.

The existing SQL epoch remains the publication/concurrency authority. Source
revisions avoid rereading unchanged dependencies; changed selectors are compared
by content, including empty selections (insert/delete/rename dependencies).
"""
import hashlib,json,threading
from collections import OrderedDict,Counter
from contextvars import ContextVar
from contextlib import contextmanager

LOCK=threading.RLock();BUILD_LOCK=threading.RLock();ENTRIES=OrderedDict();LIMIT=1024
CAPTURE=ContextVar('definition_dependencies',default=None)
PUBLICATION=ContextVar('definition_publication',default=None)
LAST_PUBLICATION=ContextVar('last_definition_publication',default=None)
CHECKED_PUBLICATION=ContextVar('checked_definition_publication',default=None)
STATE=None;FALLBACK=0;FINGERPRINTS={};STATS=Counter()
GROUPS={
 'table':{'AZ1001'},'field':{'AZ1002'},
 'screen':{'AZ1033','AZ1333','AZ1633','AZ1039','AZ1439'},
 'browser':{'AZ1018','AZ1318'},'lookup':{'AZ1003','AZ1303'},
 'toolbar':{'AZ1012','AZ1312'},'class':{'AZ1036'},
 'index':{'AZ1004','AZ1504'},
 'menu':{'AZ1007','AZ1307','MF4017','MF4317','MF4500','AA9086','HR7315','MF4000'},
 'type':{'AZ1028','AZ1048','AZ1070','AZ1066','AZ1601'}}

def digest(value):return hashlib.sha256(json.dumps(value,sort_keys=True,default=str,ensure_ascii=True).encode()).hexdigest()
def group(table):return next((g for g,tables in GROUPS.items() if table in tables),'other')

def infrastructure():
 # Native record tables publish through sources. Everything else with an epoch
 # trigger (plus older manually-published structures) is a conservative fallback.
 from .db import query
 bound={r['sqlName'].strip().casefold() for r in query('SELECT a.sqlName FROM sql_dictionary_tables d JOIN azTable a ON a.tableKey=d.table_id WHERE d.source_id IS NOT NULL')}
 tables={r['EVENT_OBJECT_TABLE'] for r in query('SELECT DISTINCT EVENT_OBJECT_TABLE FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() AND ACTION_STATEMENT LIKE %s',['%metadata_epoch%']) if r['EVENT_OBJECT_TABLE'].casefold() not in bound}
 tables.update({'layout_overrides','direct_screen_links','toolbar_frame_targets','toolbar_target_provenance','app_menu_nodes','temporary_control_bindings'})
 columns={}
 for row in query('SELECT TABLE_NAME,COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME,ORDINAL_POSITION'):
  if row['TABLE_NAME'] in tables:columns.setdefault(row['TABLE_NAME'],[]).append(row['COLUMN_NAME'])
 result={}
 from .native import ident
 for name,fields in columns.items():
  rows=query('SELECT SHA2(CAST(JSON_ARRAY('+','.join(ident(c) for c in fields)+') AS CHAR),256) fingerprint FROM '+ident(name))
  result[name]=digest(sorted(r['fingerprint'] for r in rows))
 return result

@contextmanager
def paused():
 token=CAPTURE.set(None)
 try:yield
 finally:CAPTURE.reset(token)

def publication():
 global STATE,FALLBACK,FINGERPRINTS
 from . import metadata as m
 version=m.epoch()
 if CHECKED_PUBLICATION.get()!=version:
  from .native import reset_request_definitions
  reset_request_definitions();CHECKED_PUBLICATION.set(version)
 with LOCK:
  if STATE is not None and STATE['version']==version:return STATE
  from .sql_storage import refresh
  refresh()
  from .db import query
  rows=query('SELECT id,table_id,revision,status,path,metadata_file FROM sources ORDER BY id')
  stamps={}
  for row in rows:
   table_id=row['table_id'].strip().removesuffix('J')
   if row['metadata_file'] or table_id in m.RUNTIME_METADATA_TABLES:stamps.setdefault(table_id,[]).append(row)
  identity=[{k:v for k,v in r.items() if k!='revision'} for r in rows];raw=infrastructure()
  if STATE is not None:
   changed={t for t in set(stamps)|set(STATE['sources']) if stamps.get(t)!=STATE['sources'].get(t)}
   # Epoch-only infrastructure/schema changes and unclassified metadata keep
   # conservative invalidation. A new/removed/rebound source is also global.
   if not changed or identity!=STATE['identity'] or raw!=STATE['infrastructure'] or any(group(t)=='other' for t in changed):FALLBACK+=1
  if m.epoch()!=version:
   from .native import Conflict
   raise Conflict('Metadata changed while checking cache dependencies. Retry opening it.')
  STATE={'version':version,'sources':stamps,'identity':identity,'fallback':FALLBACK,'infrastructure':raw}
  FINGERPRINTS={}
  return STATE

def observe(table,prefix,keys,rows):
 target=CAPTURE.get()
 if target is None:return
 selector=('records',table,prefix,None if keys is None else tuple(sorted(set(keys))))
 target[selector]=digest(rows)

def source_digest(row):return digest({k:v for k,v in row.items() if k not in {'revision','row_count'}} if row else None)
def observe_source(table,row):
 target=CAPTURE.get()
 if target is not None:target[('source',table)]=source_digest(row)

def revision(table):
 """For narrow SQL projections / revision-cached helpers outside records()."""
 target=CAPTURE.get();selector=('revision',table)
 if target is not None and selector not in target:
  pub=PUBLICATION.get() or publication();target[selector]=digest(pub['sources'].get(table))

def table(table_id,full=True):
 """Schema consumers include native SQL attributes, not just visible fields."""
 target=CAPTURE.get()
 selector=('schema',table_id,full)
 if target is not None and selector not in target:target[selector]=current(selector,PUBLICATION.get() or publication())

def schema_digest(table_id,full=True):
 from . import dictionary_schema as ds
 state=ds.data()
 if not state:return digest(None)
 if not full:return digest(state['tableRows'].get(table_id))
 return digest([state['headers'].get(table_id),state['fieldsByTable'].get(table_id,{}),
  state['fieldTypes'],state['sqlTypes'],*[state[name+'ByTable'].get(table_id,[]) for name in ds.TABLES]])

def current(selector,pub):
 key=(pub['version'],selector)
 with LOCK:
  if key in FINGERPRINTS:return FINGERPRINTS[key]
 with paused():
  if selector[0]=='revision':value=digest(pub['sources'].get(selector[1]))
  elif selector[0]=='schema':value=schema_digest(selector[1],selector[2])
  elif selector[0]=='source':
   from . import metadata as m
   value=source_digest(m.source(selector[1]))
  else:
   from . import metadata as m
   _,table_id,prefix,keys=selector;value=digest(m.records(table_id,prefix=prefix,keys=keys))
 with LOCK:
  if len(FINGERPRINTS)>4096:FINGERPRINTS.clear()
  FINGERPRINTS[key]=value
 return value

def valid(entry,pub):
 if entry['fallback']!=pub['fallback']:return False
 if entry['version']==pub['version']:return True
 if not entry['dependencies']:return False
 for selector,value in entry['dependencies'].items():
  if selector[0] in {'records','source'} and entry['sources'].get(selector[1])==pub['sources'].get(selector[1]):continue
  if current(selector,pub)!=value:return False
 return True

def get(kind,identity,load,_locked=False):
 from . import metadata as m,native
 key=(kind,identity);pub=publication();parent=CAPTURE.get()
 with LOCK:entry=ENTRIES.get(key)
 if entry and valid(entry,pub):
  if m.epoch()!=pub['version']:raise native.Conflict('Metadata changed while validating this definition. Retry opening it.')
  with LOCK:
   if key in ENTRIES:ENTRIES.move_to_end(key)
   STATS[(kind,'hit')]+=1
  if parent is not None:parent.update(entry['dependencies'])
  LAST_PUBLICATION.set(pub['version'])
  return entry['value'],True
 if not _locked:
  # Recheck after waiting so a login during warm-up shares its compilation.
  with BUILD_LOCK:return get(kind,identity,load,_locked=True)
 dependencies={};token=CAPTURE.set(dependencies);pub_token=PUBLICATION.set(pub)
 try:value=load()
 finally:CAPTURE.reset(token);PUBLICATION.reset(pub_token)
 # Never publish a definition assembled across two metadata publications.
 if m.epoch()!=pub['version']:raise native.Conflict('Metadata changed while compiling this definition. Retry opening it.')
 entry={'value':value,'dependencies':dependencies,'version':pub['version'],'fallback':pub['fallback'],'sources':{s[1]:pub['sources'].get(s[1]) for s in dependencies if s[0] in {'records','source'}}}
 with LOCK:
  ENTRIES[key]=entry;ENTRIES.move_to_end(key);STATS[(kind,'build')]+=1
  while len(ENTRIES)>LIMIT:
   victim=next((k for k in ENTRIES if k[0]!='menu'),next(iter(ENTRIES)))
   del ENTRIES[victim]
 if parent is not None:parent.update(dependencies)
 LAST_PUBLICATION.set(pub['version'])
 return value,False

def rebase(value):
 # Keep the content token stable while allowing existing transaction checks to
 # compare the current global publication, including after unrelated edits.
 from . import metadata as m
 version=LAST_PUBLICATION.get() or m.epoch()
 return value if value.get('metadataVersion')==version else {**value,'metadataVersion':version}

def version():
 from . import metadata as m
 return LAST_PUBLICATION.get() or m.epoch()

def clear():
 global STATE,FALLBACK,FINGERPRINTS
 with LOCK:ENTRIES.clear();STATS.clear();STATE=None;FALLBACK=0;FINGERPRINTS={}
 LAST_PUBLICATION.set(None)
 CHECKED_PUBLICATION.set(None)

def statistics():
 with LOCK:return {'entries':len(ENTRIES),'groups':{g:{k:STATS[(g,k)] for k in ['hit','build']} for g in {key[0] for key in STATS}}}

def contains(kind,identity):
 pub=publication()
 with LOCK:entry=ENTRIES.get((kind,identity))
 return bool(entry and valid(entry,pub))
