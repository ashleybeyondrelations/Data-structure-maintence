"""Cached dictionary beans and transactional SQL writes; no generated class files.

All named SQL column mutations use the shared row writer. Compatibility codecs
preserve historical key spellings and undeclared slots without a second store.
"""
import copy,hashlib,json,re,uuid
from decimal import Decimal
from threading import RLock
import pymysql
from . import metadata as m,native,controls,sql_storage
from .db import connect,query
from .keys import policy
from .migration_policy import retired_kind,TRANSIENT_OBJECTS,retired_relationship

CACHE={};LOCK=RLock()
def version(row):
 parts=[row['key_text'],native.decode(row['strings']),native.decode(row['numbers'])]
 if row.get('native'):parts.append(row['native'])
 return hashlib.sha256(json.dumps(parts,ensure_ascii=True,sort_keys=True,default=str).encode()).hexdigest()

def definition(table):
 epoch=m.epoch();key=(table,epoch)
 with LOCK:
  if key in CACHE:return CACHE[key]
 sql_storage.refresh()
 rows=m.records('AZ1001',keys=[table]);source=m.source(table)
 if not rows or not source:raise ValueError('No persistent dictionary/source is defined for '+table)
 if table in TRANSIENT_OBJECTS or retired_kind(rows[0]):raise ValueError('This table is transient or archival and cannot be written.')
 if native.table_definition(table):raise ValueError('This table uses direct column bindings in the shared record service.')
 dictionaries=m.records('AZ1002',prefix=table);keys=sorted([d for d in dictionaries if re.fullmatch(r'C\d{3}',d['key_text'][6:])],key=lambda d:d['key_text'])
 if not keys:raise ValueError('The table has no verified key definition.')
 types={r['key_text'].strip():r for r in m.records('AZ1028')};fields={}
 raw={'strings':['']*90,'numbers':['0']*100}
 for d in dictionaries:
  code=d['key_text'][6:];binding=m.slot(d['key_text'],d)
  if not re.fullmatch(r'(?:[ACN]\d{3}|MD[0-9]{2})',code) or not binding:continue
  ds=d['strings'];ui=controls.definition(raw,d,types.get(ds[2].strip(),{}))
  fields[code]={'key':d['key_text'],'label':ds[1].strip() or code,'name':ds[3].strip() or code,'binding':binding,'dictionary':d,'ui':ui,'maxLength':int(float(d['numbers'][2] or 0)),'sensitive':m.sensitive({'name':ds[3],'label':ds[1]}),'keyPolicy':policy(d,len(keys)) if code.startswith('C') else None}
 if any(d['key_text'][6:] not in fields for d in keys):raise ValueError('Unresolved key fields.')
 stored=sql_storage.definition(source['id'])
 if stored and (set(stored['fields'])!=set(fields) or any(f['binding']!=stored['fields'][code]['binding'] for code,f in fields.items()) or stored['sqlName']!=m.sql_table_name(table)):
  raise native.Conflict('Dictionary storage changed. Review and apply an explicit SQL schema migration before saving.')
 if stored:
  # Converted identities are codecs on the shared dictionary, not a second C5 schema.
  migration={'backing_table':stored['sqlName'],'column_map':{c:stored['fields'][c]['column'] for c in stored['converted']},'auto_increment_key':stored.get('nativeAutoKey',False)} if stored['converted'] else None
 else:raise ValueError('No metadata-derived native SQL storage exists for '+table)
 if migration:
  migration['columns']={r['COLUMN_NAME']:r for r in query('SELECT COLUMN_NAME,DATA_TYPE,COLUMN_TYPE,EXTRA FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(migration['backing_table'],))}
 schema=native.decode(source['schema_json']) or {}
 auto=next((d['key_text'][6:] for d in keys if fields[d['key_text'][6:]]['keyPolicy'].get('autoIncrement')),None)
 if auto and not (migration and migration.get('auto_increment_key')):raise ValueError('The generated key has no migrated SQL allocator.')
 result={'table':table,'sqlName':m.sql_table_name(table),'source':source,'fields':fields,'keys':[d['key_text'][6:] for d in keys],'auto':auto,'migration':migration,'schema':schema,'metadataVersion':epoch,'traceDisabled':bool(len(rows[0]['numbers'])>36 and float(rows[0]['numbers'][36] or 0))}
 result['token']=hashlib.sha256(json.dumps([table,epoch,source['id'],rows[0]['strings'],[(d['key_text'],d['strings'],d['numbers']) for d in dictionaries]],sort_keys=True).encode()).hexdigest()
 result['changeReviewRequired']=bool(len(rows[0]['numbers'])>42 and float(rows[0]['numbers'][42] or 0))
 if m.epoch()!=epoch:raise native.Conflict('Metadata changed while compiling this table. Retry opening it.')
 with LOCK:
  if len(CACHE)>256:CACHE.clear()
  CACHE[key]=result
 return result

def value(record,field):
 b=field['binding']
 if b['kind']=='native':
  value=record.get('native',{}).get(b['column']);return '' if value is None else value
 if b['kind']=='key':return record['key_text'][b['start']:b['start']+b['length']].strip() if b['length'] else record['key_text'].strip()
 arr=record.get(b['kind']) or [];v=arr[b['index']] if b['index']<len(arr) else ''
 return v.strip() if isinstance(v,str) else v

def read(plan,key,q=None,lock=False):
 if q and lock and sql_storage.definition(plan['source']['id']):
  q.execute('SELECT __legacy_hash FROM '+native.ident(plan['sqlName'])+' WHERE __legacy_key=%s FOR UPDATE',[key]);locked=q.fetchone()
  if not locked:
   q.execute('SELECT __legacy_hash FROM '+native.ident(plan['sqlName'])+" WHERE __legacy_key='' AND "+sql_storage.key_expression(sql_storage.definition(plan['source']['id']),'')+'=%s FOR UPDATE',[key]);q.fetchone()
 sql='SELECT key_hash,key_text,strings,numbers,native_values,raw_record,description FROM '+m.record_sql(plan['source']['id'])+' WHERE source_id=%s AND key_text=%s'+(' FOR UPDATE' if lock else '')
 if q:q.execute(sql,(plan['source']['id'],key));row=q.fetchone()
 else:
  rows=query(sql,(plan['source']['id'],key));row=rows[0] if rows else None
 return m.unpack(row,source_id=plan['source']['id']) if row else None

def blank(plan):
 sizes={a:max([int(plan['schema'].get('string_upper' if a=='strings' else 'numeric_upper',0))]+[f['binding']['index'] for f in plan['fields'].values() if f['binding']['kind']==a])+1 for a in ['strings','numbers']}
 return {'key_text':'','strings':['']*sizes['strings'],'numbers':['0']*sizes['numbers'],'native':{f['binding']['column']:None for f in plan['fields'].values() if f['binding']['kind']=='native'}}

def normalize(field,v):
 v=controls.validate(field,v)
 if v is None:return '' if field['binding']['kind'] in ['strings','native'] else '0'
 if v=='' and field['binding']['kind']=='numbers':return '0'
 if isinstance(v,bool):return '1' if v else '0'
 if field['ui']['kind'] in ['date','datetime'] and v!='':
  # Keep dates numeric in the imported numeric-array representation; string
  # timestamp fields retain ISO microseconds. Fractional legacy timestamps need
  # a separate encoding adapter and are rejected rather than guessed.
  if field['binding']['kind']=='numbers':
   from datetime import date
   display=controls.date_display(v,field['ui'])['value']
   if field['ui']['kind']=='datetime' and field['ui'].get('dataType')=='J2':return display
   if field['ui']['kind']=='datetime' and display[10:] not in ['', 'T00:00:00']:raise ValueError(field['label']+' needs a numeric timestamp storage adapter.')
   return str(date.fromisoformat(display[:10]).toordinal()+1721425)
 return str(v).strip() if field['ui']['kind']!='textarea' else str(v)

def pack_key(plan,values):
 if len(plan['keys'])==1:
  v=values.get(plan['keys'][0],'')
  if not str(v).strip():raise ValueError('Enter the record key.')
  return str(v).strip()
 parts=[];end=0
 for code in plan['keys']:
  f=plan['fields'][code];b=f['binding'];v=str(values.get(code,'')).strip()
  if not v or len(v)>b['length']:raise ValueError(f['label']+' is required and must fit its key width.')
  if b['start']<end:raise ValueError('Overlapping key component definitions.')
  parts.append(' '*(b['start']-end)+v.ljust(b['length']));end=b['start']+b['length']
 return ''.join(parts)

def find_reference(table,parts,q):
 """Resolve legacy or newly written key components without inventing an ID."""
 plan=definition(table)
 if len(parts)!=len(plan['keys']):raise ValueError('Incomplete composite reference to '+table)
 clauses=[];args=[plan['source']['id']]
 for code,v in zip(plan['keys'],parts):
  f=plan['fields'][code];b=f['binding'];expr='TRIM(SUBSTRING(key_text,%s,%s))';args.extend([b['start']+1,b['length']])
  if f['keyPolicy']['kind']=='integer':
   if not re.fullmatch(r'[+-]?\d+',str(v)):raise ValueError('Invalid numeric reference to '+table)
   expr='CAST('+expr+' AS DECIMAL(65,0))';v=str(int(v))
  clauses.append(expr+'=%s');args.append(v)
 q.execute('SELECT key_hash,key_text FROM '+m.record_sql(plan['source']['id'])+' WHERE source_id=%s AND '+' AND '.join(clauses)+' LIMIT 2',args);rows=q.fetchall()
 if len(rows)!=1:raise ValueError('Reference does not identify one '+table+' record.')
 return plan,rows[0]

def physical_values(plan,record,changed,q):
 migration=plan['migration']
 if not migration:return {}
 result={};fields=plan['fields'];mapping=migration['column_map']
 affected=set(changed)
 for code,f in fields.items():
  parts=[s.strip() for s in f['dictionary']['strings'][20:24] if s.strip()]
  if set(parts)&changed:affected.add(code)
 for code,name in mapping.items():
  if code not in fields or code not in affected:continue
  f=fields[code];v=value(record,f);typ=migration['columns'][name]['DATA_TYPE']
  if v=='':result[name]=None;continue
  ds=f['dictionary']['strings'];target=''.join(s.strip() for s in ds[17:19])
  if target and not (target==plan['table'] and code in plan['keys']) and not retired_relationship(f['key']):
   codes=[s.strip() for s in ds[20:24] if s.strip()]+[code]
   vals=[value(record,fields[c]) for c in codes]
   if any(v=='' for v in vals):
    if code in mapping and code not in plan['keys']:result[mapping[code]]=None
    continue
   target_plan,target_row=find_reference(target,vals,q)
   tm=target_plan['migration']
   if tm:
    q.execute('SELECT * FROM '+native.ident(tm['backing_table'])+' WHERE __legacy_hash=%s',(target_row['key_hash'],));converted=q.fetchone()
    if not converted:raise ValueError('The referenced SQL key mapping is missing.')
    for src,keycode in zip(codes,target_plan['keys']):
     if src in mapping:result[mapping[src]]=converted[tm['column_map'][keycode]]
    continue
  if name not in result:result[name]=int(v) if typ in ['bigint','int','smallint','tinyint','mediumint'] else v
 return result

def validate_references(plan,record,changed,q,system_fields=()):
 for code,f in plan['fields'].items():
  if code in system_fields:continue
  ds=f['dictionary']['strings'];target=''.join(s.strip() for s in ds[17:19])
  if not re.fullmatch(r'[A-Z][A-Z0-9]\d{4}',target) or target==plan['table'] and code in plan['keys'] or retired_relationship(f['key']):continue
  codes=[s.strip() for s in ds[20:24] if s.strip()]+[code]
  if not set(codes)&changed:continue
  if any(c not in plan['fields'] for c in codes):raise ValueError('Reference key metadata is incomplete for '+f['label'])
  vals=[value(record,plan['fields'][c]) for c in codes]
  if any(v=='' for v in vals):continue
  if native.table_definition(target):
   rkey=vals[0] if len(vals)==1 else json.dumps(vals,separators=(',',':'))
   if not native.get(target,rkey):raise ValueError('The referenced '+target+' record does not exist.')
  else:find_reference(target,vals,q)

def write(plan,key,values,expected,q,context=None,system_fields=()):
 """Write a bean inside the caller's transaction; changed columns only."""
 from .dictionary_schema import require_current,refresh
 refresh();require_current(plan['table'])
 current=read(plan,key,q,True) if key else None
 if key and not current:raise native.Conflict('The record no longer exists.')
 if current and (not expected or expected!=version(current)):raise native.Conflict('This record changed in another session. Reload before saving.')
 if not key and expected:raise native.Conflict('A new record cannot carry an existing version.')
 if set(values)-set(plan['fields']):raise ValueError('Unknown dictionary field.')
 if context:
  values,trusted=context.before(plan,key,current,values,q);system_fields=set(system_fields)|trusted
 record=copy.deepcopy(current) if current else blank(plan);changed=set();keyvalues={}
 for code,v in values.items():
  field=plan['fields'][code]
  if code==plan['auto'] and not current:continue
  old=value(record,field)
  if code=='A000' and field['binding']=={'kind':'strings','index':0}:
   if current and str(v).strip()!=record['key_text'].strip():raise ValueError('The full record key mirror cannot be changed.')
   continue
  if field['binding']['kind']=='key':
   v=normalize(field,v)
   if current and v!=old:raise ValueError('Existing record keys cannot be changed.')
   keyvalues[code]=v;continue
  if v==old or isinstance(v,bool) and field['ui']['kind'] in ['boolean','radio'] and v==(old=='1'):continue
  if field['sensitive']:raise PermissionError('Sensitive fields need their dedicated editor.')
  try:v=normalize(field,v)
  except ValueError as e:
   from .lifecycle import ValidationError
   raise ValidationError(str(e),{field['key']:str(e)}) from e
  b=field['binding']
  if b['kind']=='native':record.setdefault('native',{})[b['column']]=v;changed.add(code);continue
  arr=record[b['kind']]
  if len(arr)<=b['index']:arr.extend(['' if b['kind']=='strings' else '0']*(b['index']+1-len(arr)))
  arr[b['index']]=v;changed.add(code)
 from .positioning import reconcile
 reconcile(plan['table'],record,changed,current)
 if not current:
  for code in plan['keys']:
   if code!=plan['auto'] and code not in keyvalues:raise ValueError('Enter '+plan['fields'][code]['label']+'.')
  if plan['auto']:
   reg=plan['migration'];temporary=uuid.uuid4().bytes+uuid.uuid4().bytes
   from .row_writer import persist
   persist(q,reg['backing_table'],{'__legacy_hash':temporary,'__legacy_key':''});keyvalues[plan['auto']]=str(q.lastrowid)
  record['key_text']=pack_key(plan,keyvalues);key=record['key_text'];record['strings'][0]=key;record['key_hash']=hashlib.sha256(key.encode('utf-8')).digest()
  changed.update(plan['keys'])
  own_allocation=bool(plan['auto'] and sql_storage.definition(plan['source']['id']))
  q.execute('SELECT key_hash FROM '+m.record_sql(plan['source']['id'])+' WHERE source_id=%s AND key_text=%s'+(' AND key_hash<>%s' if own_allocation else '')+' FOR UPDATE',[plan['source']['id'],key]+([temporary] if own_allocation else []))
  if q.fetchone():raise native.Conflict('A record with this key already exists.')
 # Keep A000's full-key mirror coherent if the dictionary declares one.
 if 'A000' in plan['fields'] and not current:record['strings'][0]=key
 validate_references(plan,record,changed,q,system_fields)
 physical=physical_values(plan,record,changed,q);reg=plan['migration']
 if reg:
  if not current:
   if plan['auto']:
    from .row_writer import persist
    persist(q,reg['backing_table'],{'__legacy_hash':record['key_hash'],'__legacy_key':key},{'__legacy_hash':temporary})
   else:
    names=['__legacy_hash','__legacy_key']+list(physical)
    from .row_writer import persist
    persist(q,reg['backing_table'],dict(zip(names,[record['key_hash'],key]+list(physical.values()))));physical={}
  if physical:
   from .row_writer import persist
   persist(q,reg['backing_table'],physical,{'__legacy_hash':record['key_hash']})
 description=record['strings'][1][:512] if len(record['strings'])>1 else key
 if current and 'A001' not in changed:description=current.get('description',description)
 if sql_storage.definition(plan['source']['id']):
  if changed or not current:sql_storage.put(q,plan['source']['id'],{**record,'description':description},changed=changed if current else None)
 else:raise ValueError('No native SQL record storage is configured.')
 result={'key':key,'version':version(record),'created':not bool(current),'changed':bool(changed),'metadataChanged':bool((changed or not current) and (plan['source']['metadata_file'] or plan['table'] in m.RUNTIME_METADATA_TABLES))}
 if context:
  context.traceKeys[plan['table']]=context.trace(plan,key,q)
  result=context.after(plan,key,result,q)
 return result

def save_frame(frame,user,body,selected_records=None,_backend_changes=None):
 backend_changes=_backend_changes or {}
 from . import frames,frame_commands,navigation as nav
 from . import lifecycle
 from .auth import allowed
 if not allowed(user['group'],frame.get('securityGroup','')):raise PermissionError('Your group cannot edit this frame.')
 operation=body.get('operation','save')
 frame_commands.require_operation(frame,user,'delete' if operation=='delete' else 'save',body.get('command'))
 if body.get('metadataToken')!=frame['cacheToken']:raise native.Conflict('Screen metadata changed. Reload the screen before saving.')
 submitted=body.get('values');versions=body.get('recordVersions') or {}
 if not isinstance(submitted,dict) or not isinstance(versions,dict):raise ValueError('Invalid record values or versions.')
 key=body.get('key','');fields=[f for sm in frame['screens'].values() for f in sm['fields'] if not f.get('temporaryBinding')];bykey={f['key']:f for f in fields if not f['ignored'] and not f['sensitive']}
 if set(submitted)-set(bykey):raise ValueError('Unknown or unavailable frame field.')
 baseline=frames.run(frame,user,key,event='open',selected=body.get('selectedPanel'),_selected_records=selected_records,_temporary_objects=body.get('temporaryObjects'))
 if baseline['missing']:raise native.Conflict('The record no longer exists.')
 for fk,v in submitted.items():
  if v!=baseline['values'].get(fk):
   try:controls.validate(bykey[fk],v)
   except ValueError as e:raise lifecycle.ValidationError(str(e),{fk:str(e)}) from e
 evaluated=frames.run(frame,user,key,submitted,event='change',selected=body.get('selectedPanel'),previous_keys=body.get('recordKeys'),_selected_records=selected_records,_temporary_objects=body.get('temporaryObjects'))
 column_spec=native.definition(frame['table'])
 if column_spec:
  for fk,v in submitted.items():
   f=bykey[fk]
   if f['table']!=frame['table']:
    if v!=baseline['values'].get(fk):raise ValueError('Save the related record in its own editor.')
    continue
   if v!=baseline['values'].get(fk) and not f.get('readOnly') and not f.get('keyPolicy',{}).get('autoIncrement'):
    states=[evaluated['controls'][ff['id']] for sm in frame['screens'].values() for ff in sm['fields'] if ff['key']==fk]
    if not any(s['visible'] and s['enabled'] for s in states) and not (fk in backend_changes and v==backend_changes[fk]):raise PermissionError(f['label']+' is not editable.')
  from .row_writer import save_columns
  result=save_columns(frame['table'],key,{**backend_changes,**{k:v for k,v in submitted.items() if bykey[k]['table']==frame['table'] and (k not in backend_changes or any(evaluated['controls'].get(f['id'],{}).get('visible') and evaluated['controls'].get(f['id'],{}).get('enabled') for f in fields if f['key']==k))}},versions.get(frame['table']),column_spec['token'],user,operation)
  result.update(storage='sql',metadataChanged=column_spec.get('affectsMenus',False),records={frame['table']:{'key':result['key'],'version':result.get('record',{}).get('version')}})
  return result
 if operation!='save':raise ValueError('This table needs a configured delete lifecycle adapter.')
 grouped={frame['table']:{}} if not key else {}
 for fk,v in submitted.items():
  f=bykey[fk];old=baseline['values'].get(fk)
  if (f.get('ui',{}).get('dataType'),f.get('name','').casefold()) in [('LA','revisedby'),('JA','reviseddate'),('TA','revisedtime')]:continue
  if not key and f.get('keyPolicy',{}).get('autoIncrement'):continue
  if v==old:continue
  states=[evaluated['controls'][ff['id']] for sm in frame['screens'].values() for ff in sm['fields'] if ff['key']==fk and not any(p['screen']==sm['id'] and p.get('feature') for p in frame['panels'])]
  if not any(s['visible'] and s['enabled'] for s in states) and not (fk in backend_changes and v==backend_changes[fk]):raise PermissionError(f['label']+' is not editable.')
  if f['table']!=frame['table'] and evaluated['recordKeys'].get(f['table'])!=(body.get('recordKeys') or {}).get(f['table']):raise native.Conflict('Related record context changed. Refresh before saving.')
  if f['table']!=frame['table'] and not evaluated['recordKeys'].get(f['table']):raise ValueError('No verified related record is selected.')
  grouped.setdefault(f['table'],{})[fk[6:]]=v
 # New keys/defaults are taken from the server-evaluated bean, not allocated by
 # New. Include only declared controls; untouched dictionary slots stay intact.
 if not key:
  for f in fields:
   if f['table']==frame['table'] and not f['ignored'] and not f['sensitive'] and f.get('ui',{}).get('kind') not in ['static','action','unsupported']:
    grouped[frame['table']].setdefault(f['key'][6:],evaluated['values'].get(f['key'],''))
 # Always compare the owning bean's version, including no-op saves. This also
 # detects a concurrent update when a form only changed a related bean.
 grouped.setdefault(frame['table'],{})
 for fk,value in backend_changes.items():
  if fk[:6]!=frame['table']:raise ValueError('Only current-record changes can be deferred.')
  if fk not in submitted or not any(evaluated['controls'].get(f['id'],{}).get('visible') and evaluated['controls'].get(f['id'],{}).get('enabled') for f in fields if f['key']==fk):grouped[frame['table']][fk[6:]]=value
 plans={}
 for table in grouped:
  nav.require_table(user,table);plans[table]=definition(table)
  if plans[table]['source']['metadata_file'] and not user.get('studio'):raise PermissionError('Metadata writes require Application Studio access.')
 context=lifecycle.SaveContext(frame,user,plans)
 results={}
 try:
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    # Lock/check metadata epoch before records, matching the metadata editors.
    q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
    if m.epoch()!=frame['metadataVersion']:raise native.Conflict('Metadata changed before Save. Reload the screen.')
    for table in sorted(grouped):
     plan=plans[table];rkey=key if table==frame['table'] else evaluated['recordKeys'][table]
     results[table]=write(plan,rkey,grouped[table],versions.get(table),q,context=context)
    trace_keys=context.traceKeys
    if any(r['metadataChanged'] for r in results.values()):q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
    db.commit()
   except BaseException:db.rollback();raise
 except (pymysql.IntegrityError,pymysql.DataError) as e:raise ValueError('The record violates a database type, key or relationship constraint.') from e
 primary=results.get(frame['table'])
 return {'saved':True,'key':primary['key'] if primary else key,'records':results,'storage':'sql','traceKeys':trace_keys,'lifecycle':context.events,'metadataChanged':any(r['metadataChanged'] for r in results.values())}
