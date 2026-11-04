"""Reviewed dictionary deletion, staged table DDL, and deferred field-column removal."""
import hashlib,json,os,tempfile,uuid
from pathlib import Path
from . import metadata as m,dictionary_schema as ds,native,native_schema as ddl
from .db import CONFIG,connect,query
LOCK='dataMaintenance.updateTableSchema'
def directory():
 p=Path(os.environ.get('ERP_SCHEMA_JOURNAL_DIR',CONFIG.parent/'schema-deletions'));p.mkdir(mode=0o700,parents=True,exist_ok=True);os.chmod(p,0o700);return p
def store(name,value):
 path=directory()/name;fd,tmp=tempfile.mkstemp(dir=path.parent,prefix='.pending-')
 try:
  with os.fdopen(fd,'w') as f:json.dump(value,f,default=str);f.flush();os.fsync(f.fileno())
  os.replace(tmp,path)
  d=os.open(path.parent,os.O_RDONLY|os.O_DIRECTORY)
  try:os.fsync(d)
  finally:os.close(d)
 finally:
  if os.path.exists(tmp):os.unlink(tmp)
 return path
def field_file(fid):return 'field-'+hashlib.sha256(fid.encode()).hexdigest()+'.json'
def protected(spec):return spec and (spec['role']=='platform' or spec['table'] in m.RUNTIME_METADATA_TABLES or spec['sqlName'] in native.PLATFORM_TABLES or spec.get('affectsMenus') or spec.get('hooks',{}).get('metadataEpoch') or spec.get('source') is not None and (m.source(spec['table']) or {}).get('metadata_file'))
def indexed(sql,column):
 return bool(query('SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s LIMIT 1',[sql,column]) or query('SELECT 1 FROM information_schema.KEY_COLUMN_USAGE WHERE REFERENCED_TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s AND REFERENCED_COLUMN_NAME=%s LIMIT 1',[sql,column]))

def review(impact):
 from .browser_tools import column
 result={'tables':[],'fields':[],'blocked':[]};table_ids={n['key'].strip() for n in impact.nodes.values() if n['spec']['table']=='AZ1001'}
 state=ds.data()
 for table in sorted(table_ids):
  headers=m.records('AZ1001',keys=[table]);name=headers[0]['strings'][3].strip();spec=ds.definition(table);physical=ddl.inspect(name) if name else None
  source=m.source(table) if spec and spec.get('source') is not None else None
  if spec and (protected(spec) or source and source.get('metadata_file')):result['blocked'].append(table+': runtime storage requires its dedicated migration adapter.');continue
  if spec and spec.get('source') is not None and (not source or query('SELECT 1 FROM sql_dictionary_tables WHERE source_id=%s AND table_id<>%s',[spec['source'],table])):result['blocked'].append(table+': its source registration is missing or shared with another table.');continue
  if physical and (not spec or state['sqlOwners'].get(name.casefold())!=[table]):result['blocked'].append(table+': SQL storage is not exclusively owned by this table definition.');continue
  if physical:native.ident(name)
  count=query('SELECT COUNT(*) n FROM '+native.ident(name))[0]['n'] if physical else 0
  result['tables'].append({'table':table,'sqlName':name,'exists':bool(physical),'records':count,'schema':physical,'source':spec.get('source') if spec else None})
 names={t['sqlName'] for t in result['tables']}
 for target in result['tables']:
  for ref in query('SELECT TABLE_NAME,CONSTRAINT_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE REFERENCED_TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME=%s',[target['sqlName']]):
   if ref['TABLE_NAME'] not in names:result['blocked'].append(target['table']+': SQL reference '+ref['TABLE_NAME']+'.'+ref['CONSTRAINT_NAME']+' must be resolved first.')
 for node in impact.nodes.values():
  if node['spec']['table']!='AZ1002':continue
  fid=node['key'].strip();table=fid[:6]
  if table in table_ids:continue
  code=fid[6:];spec=ds.definition(table)
  if code.startswith('C') or code=='A000':result['blocked'].append(fid+': key fields cannot be deleted through record tools.');continue
  if protected(spec):result['blocked'].append(fid+': runtime storage fields require an explicit migration.');continue
  c=next((c for c in spec['columns'] if c['field']==fid),None) if spec else None
  if c:
   if c.get('extra') or c.get('generation') or indexed(spec['sqlName'],c['name']):result['blocked'].append(fid+': indexed, referenced, or generated SQL columns require an explicit migration.');continue
   result['fields'].append({'field':fid,'table':table,'sqlName':spec['sqlName'],'column':c['name'],'pending':True})
  else:result['fields'].append({'field':fid,'table':table,'sqlName':state['headers'].get(table,{}).get('sqlName','').strip(),'column':str(node['row'].get(column(node['spec'],'A003')) or '').strip(),'pending':False})
 if result['tables']:
  try:drop_order([t['sqlName'] for t in result['tables'] if t['exists']])
  except ValueError as error:result['blocked'].append(str(error))
 return result

def prepare_fields(plan):
 for entry in plan['fields']:
  if entry.get('pending',True):store(field_file(entry['field']),entry)
def pending(table):
 result=[]
 for path in directory().glob('field-*.json'):
  entry=json.loads(path.read_text())
  if entry['table']==table and not m.records('AZ1002',keys=[entry['field']]):result.append(entry)
 return sorted(result,key=lambda e:e['field'])
def clean_field(q,entry):
 fid=entry['field'];table=entry['table'];code=fid[6:]
 q.execute('DELETE FROM sql_dictionary_choices WHERE field_id=%s',[fid])
 q.execute('DELETE FROM sql_dictionary_reference_parts WHERE field_id=%s',[fid])
 q.execute('DELETE FROM sql_dictionary_rules WHERE table_id=%s AND field_code=%s',[table,code])
 q.execute('DELETE FROM sql_dictionary_fields WHERE field_id=%s',[fid])
 spec=ds.definition(table)
 if spec and spec['descriptionField']==code:q.execute('UPDATE sql_dictionary_tables SET description_field=%s WHERE table_id=%s',[spec['primaryKey'][0],table])
def clean_tables(q,plan):
 for entry in plan['tables']:
  table=entry['table']
  for name in ['sql_dictionary_choices','sql_dictionary_reference_parts','sql_dictionary_fields']:
   q.execute('DELETE FROM '+native.ident(name)+' WHERE LEFT(field_id,6)=%s',[table])
  for name in ['sql_dictionary_key_parts','sql_dictionary_keys','sql_dictionary_rules','sql_dictionary_technical_columns','sql_dictionary_tables']:
   q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[table])
  if entry.get('source') is not None:
   q.execute('DELETE FROM direct_screen_links WHERE source_id=%s',[entry['source']]);q.execute('DELETE FROM sources WHERE id=%s',[entry['source']])

def execute(user,body,run):
 """Rename SQL storage first; restore it if metadata deletion cannot commit."""
 from .browser_tools import Impact
 with connect() as db,db.cursor() as q:
  q.execute('SELECT GET_LOCK(%s,10) acquired',[LOCK])
  if q.fetchone()['acquired']!=1:raise native.Conflict('Another schema operation is in progress.')
  journal=None;renamed=False
  try:
   impact=Impact(user,body,q)
   if body.get('token')!=impact.token:raise native.Conflict('Records or schema changed after review. Review again.')
   if impact.blocked:raise ValueError('; '.join(impact.blocked))
   pairs=[{'table':e['table'],'original':e['sqlName'],'staged':'_delete_'+uuid.uuid4().hex} for e in impact.dictionary_plan['tables'] if e['exists']]
   if pairs:
    journal=store('table-'+uuid.uuid4().hex+'.json',{'tables':pairs})
    q.execute('RENAME TABLE '+','.join(native.ident(p['original'])+' TO '+native.ident(p['staged']) for p in pairs));renamed=True
   try:result=run(user,body,impact.dictionary_plan)
   except BaseException:
    if renamed:q.execute('RENAME TABLE '+','.join(native.ident(p['staged'])+' TO '+native.ident(p['original']) for p in pairs));renamed=False
    if journal:journal.unlink(missing_ok=True)
    raise
   if pairs:
    # A committed deletion is recoverable from the durable journal until DDL completes.
    try:
     for name in drop_order([p['staged'] for p in pairs]):q.execute('DROP TABLE '+native.ident(name))
    except Exception as error:return {**result,'message':'Table metadata deleted. SQL cleanup remains in the recovery journal: '+str(error),'sqlCleanupPending':True}
   if journal:journal.unlink(missing_ok=True)
   return {**result,'sqlTablesDeleted':[p['original'] for p in pairs]}
  finally:q.execute('SELECT RELEASE_LOCK(%s) released',[LOCK])

def recover():
 with connect() as db,db.cursor() as q:
  q.execute('SELECT GET_LOCK(%s,10) acquired',[LOCK])
  if q.fetchone()['acquired']!=1:raise native.Conflict('Schema journal recovery is waiting for another schema operation.')
  try:
    for path in directory().glob('table-*.json'):
     pairs=json.loads(path.read_text())['tables'];present=[bool(m.records('AZ1001',keys=[p['table']])) for p in pairs]
     if any(present) and not all(present):raise RuntimeError('Mixed table deletion journal needs review: '+str(path))
     with connect() as recovery_db,recovery_db.cursor() as recovery_q:
      staged=[p for p in pairs if query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[p['staged']])]
      if all(present) and staged:recovery_q.execute('RENAME TABLE '+','.join(native.ident(p['staged'])+' TO '+native.ident(p['original']) for p in staged))
      elif staged:
       for name in drop_order([p['staged'] for p in staged]):recovery_q.execute('DROP TABLE '+native.ident(name))
     path.unlink(missing_ok=True)
  finally:q.execute('SELECT RELEASE_LOCK(%s) released',[LOCK])

def reconcile_fields(result,spec,actual):
 """Plan only deletions captured by the reviewed dictionary tool, never guessed columns."""
 entries=pending(spec['table']);removed=set(spec.get('removedFields',[]));accepted=[];drop_names=set()
 actual_columns={c['COLUMN_NAME'] for c in actual['columns']} if actual else set()
 for entry in entries:
  if entry['sqlName']!=spec['sqlName'] or entry['column'] in {c['name'] for c in spec['columns']}:
   result['blocked'].append(entry['field']+': pending deletion no longer matches the table SQL definition.');continue
  if indexed(spec['sqlName'],entry['column']):result['blocked'].append(entry['field']+': resolve SQL keys/references before removing its column.');continue
  accepted.append(entry);drop_names.add(entry['column'])
  if entry['column'] in actual_columns:result['steps'].append('ALTER TABLE '+native.ident(spec['sqlName'])+' DROP COLUMN '+native.ident(entry['column']))
 if not accepted:return
 blocked=[]
 for reason in result['blocked']:
  if reason.startswith('SQL fields removed from dictionary: '):
   left=removed-{e['field'] for e in accepted}
   if left:blocked.append('SQL fields removed from dictionary: '+', '.join(sorted(left)))
  elif reason.startswith('Live columns missing from dictionary: '):
   left=set(reason.split(': ',1)[1].split(', '))-drop_names
   if left:blocked.append('Live columns missing from dictionary: '+', '.join(sorted(left)))
  else:blocked.append(reason)
 result['blocked']=blocked;result['pendingDrops']=accepted

def finish_fields(q,entries):
 for entry in entries:
  if query('SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[entry['sqlName'],entry['column']]):raise native.Conflict('A pending SQL column still exists; its metadata was retained.')
  clean_field(q,entry)
def complete_fields(entries):
 for entry in entries:(directory()/field_file(entry['field'])).unlink(missing_ok=True)

def drop_order(names):
 names=set(names);edges={n:set() for n in names}
 for row in query('SELECT TABLE_NAME child,REFERENCED_TABLE_NAME parent FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_SCHEMA=DATABASE()'):
  if row['child'] in names and row['parent'] in names and row['child']!=row['parent']:edges[row['parent']].add(row['child'])
 ordered=[];active=set();done=set()
 def visit(n):
  if n in active:raise ValueError('Cyclic SQL table references require an explicit migration.')
  if n in done:return
  active.add(n)
  for child in sorted(edges[n]):visit(child)
  active.remove(n);done.add(n);ordered.append(n)
 for name in sorted(names):visit(name)
 return ordered
