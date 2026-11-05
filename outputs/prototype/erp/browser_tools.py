"""Studio browser operations over native SQL, with reviewed, versioned impact plans."""
import copy,hashlib,json,re
from functools import lru_cache
import pymysql
from . import metadata as m,native,dictionary_schema as ds,beans,sql_storage
from .db import connect
from .row_writer import persist
MODULE='web.browser_tools'
ACTIONS={'WEB:BROWSER:DELETE':{'method':'deleteSelected','operation':'delete'},'WEB:BROWSER:CLONE':{'method':'cloneRecord','operation':'clone'}}
MAX_ROWS=5000

def digest(value):return hashlib.sha256(json.dumps(value,sort_keys=True,default=str,ensure_ascii=True).encode()).hexdigest()
def column(spec,code):return code[1:] if code.startswith('@') else next(c['name'] for c in spec['columns'] if c['code']==code)
def identity(spec,row):
 if spec['adapter']=='record':return {'__legacy_hash':row['__legacy_hash']}
 return {column(spec,c):row[column(spec,c)] for c in spec['primaryKey']}
def key(spec,row):
 if spec['adapter']=='columns':return native.record_key(spec,row)
 if row.get('__legacy_key'):return row['__legacy_key']
 return beans.pack_key(beans.definition(spec['table']),{c:str(row[column(spec,c)]) for c in spec['primaryKey']})
def node_id(spec,row):return spec['table']+':'+digest(identity(spec,row))
def allowed(spec,user,operation=None):
 if not spec or spec['role']=='platform':raise PermissionError('Protected storage is not available to browser record tools.')
 if spec['table'] in ['AZ1001','AZ1002'] and operation=='clone':raise ValueError('Cloning table and field dictionary records requires schema maintenance.')
 if spec['adapter']=='columns':
  native.require_access(spec,user,'write')
  if operation and not spec.get('allowDelete' if operation=='delete' else 'allowCreate'):raise PermissionError('This table does not permit '+operation+' operations.')
 else:
  plan=beans.definition(spec['table'])
  if plan.get('changeReviewRequired'):raise ValueError('This table requires its change-review adapter.')

def capabilities(table,user):
 if not user.get('studio'):return None
 reasons={}
 for operation in ['delete','clone']:
  try:allowed(ds.definition(table),user,operation)
  except (ValueError,PermissionError) as error:reasons[operation]=str(error)
 classes={r['key_text'].strip():r for r in m.records('AZ1036',keys=[k.ljust(60) for k in ACTIONS])}
 result=[]
 from .toolbar_tabs import category,SHARED_TOOLBAR
 from .auth import allowed as group_allowed
 tools=sorted(m.records('AZ1312',prefix=SHARED_TOOLBAR),key=lambda r:float(r['numbers'][0] or 0))
 for tool in tools:
  class_id=tool['strings'][9].strip()
  if category(tool)!='STUDIO' or class_id not in ACTIONS or float(tool['numbers'][19] or 0) or not group_allowed(user['group'],tool['strings'][4].strip()):continue
  spec=ACTIONS[class_id];row=classes.get(class_id);reason=reasons.get(spec['operation'])
  if not row or row['strings'][15].strip()!=MODULE or row['strings'][16].strip()!=spec['method']:reason='This shared browser tool is not registered in AZ1036.'
  result.append({'toolKey':tool['key_text'],'tab':'STUDIO','classId':class_id,'operation':spec['operation'],'label':tool['strings'][2].strip() or tool['strings'][1].strip(),'reason':reason})
 return result

@lru_cache(maxsize=2)
def class_registry(version):
 # Clone recognition only consumes class module/method. Avoid reconstructing
 # every Java class's complete legacy arrays for this two-column check.
 spec=ds.definition('AZ1036');cols={c['code']:c['name'] for c in spec['columns']}
 result={}
 for row in m.query('SELECT __legacy_key,'+native.ident(cols['A015'])+' module_name,'+native.ident(cols['A016'])+' method_name FROM '+native.ident(spec['sqlName'])):
  strings=['']*17;strings[15]=row['module_name'] or '';strings[16]=row['method_name'] or ''
  result[row['__legacy_key'].strip()]={'strings':strings}
 return result

def toolbar_action(browser,tool,user,version=None):
 class_id=tool['strings'][9].strip()
 if class_id not in ACTIONS:
  # Existing Java COPY_DATA CLONE_GLOBAL actions use the same bounded adapter.
  if not class_id:return None
  row=class_registry(version or m.epoch()).get(class_id)
  if not row or row['strings'][15].strip().split('.')[-1]!='COPY_DATA' or row['strings'][16].strip()!='CLONE_GLOBAL':return None
  class_id='WEB:BROWSER:CLONE'
 reason=None if user.get('studio') else 'Application Studio access is required.'
 return {'kind':'browser-tool','studioOperation':ACTIONS[class_id]['operation'],'classId':class_id,'screen':None,'containerKey':None,'tab':None,'create':False,'requiresSelection':True,'selection':'multiple' if ACTIONS[class_id]['operation']=='delete' else 'single','reason':reason}

@lru_cache(maxsize=2)
def catalog(version):
 state=ds.data();specs={t:ds.definition(t) for t in state['tableRows']};by_sql={s['sqlName']:s for s in specs.values()}
 # Physical constraints include protected/unregistered dependents too.
 rows=m.query('SELECT k.TABLE_NAME child,k.REFERENCED_TABLE_NAME parent,k.CONSTRAINT_NAME name,k.COLUMN_NAME local,k.REFERENCED_COLUMN_NAME remote,r.DELETE_RULE rule FROM information_schema.KEY_COLUMN_USAGE k JOIN information_schema.REFERENTIAL_CONSTRAINTS r ON r.CONSTRAINT_SCHEMA=k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME=k.CONSTRAINT_NAME AND r.TABLE_NAME=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() AND k.REFERENCED_TABLE_SCHEMA=DATABASE() ORDER BY k.TABLE_NAME,k.CONSTRAINT_NAME,k.ORDINAL_POSITION')
 grouped={}
 for r in rows:
  fk=grouped.setdefault((r['child'],r['name']),{'childSql':r['child'],'parentSql':r['parent'],'name':r['name'],'local':[],'remote':[],'rule':r['rule'],'physical':True});fk['local'].append(r['local']);fk['remote'].append(r['remote'])
 # Java owns children through dictionary key segments, including relations without SQL FKs.
 from .migration_policy import retired_relationship
 field_spec=specs['AZ1002'];parts=[column(field_spec,'A0'+str(i)) for i in range(20,24)]
 declared=m.query('SELECT fieldKey,relatedModule,relatedTableId,'+','.join(native.ident(c) for c in parts)+' FROM azField WHERE TRIM(relatedModule)<>%s AND TRIM(relatedTableId)<>%s',['',''])
 signatures={(f['childSql'],f['parentSql'],tuple(f['local']),tuple(f['remote'])) for f in grouped.values()}
 for r in declared:
  fid=r['fieldKey'].strip();child=specs.get(fid[:6]);parent=specs.get(str(r['relatedModule']).strip()+str(r['relatedTableId']).strip().zfill(4))
  if not child or not parent or retired_relationship(fid):continue
  codes=[str(r[p] or '').strip() for p in parts if str(r[p] or '').strip()]+[fid[6:]]
  if child is parent and (fid[6:]=='A000' or codes==parent['primaryKey']):continue
  if len(codes)!=len(parent['primaryKey']) or any(c not in {v['code'] for v in child['columns']} for c in codes):continue
  local=[column(child,c) for c in codes];remote=[column(parent,c) for c in parent['primaryKey']];signature=(child['sqlName'],parent['sqlName'],tuple(local),tuple(remote))
  if signature in signatures:continue
  signatures.add(signature);grouped[(child['sqlName'],fid)]={'childSql':child['sqlName'],'parentSql':parent['sqlName'],'name':fid,'local':local,'remote':remote,'rule':'RESTRICT','physical':False}
 inbound={}
 for fk in grouped.values():
  child=by_sql.get(fk['childSql']);parent=by_sql.get(fk['parentSql']);fk['child']=child['table'] if child else None
  cp=[column(child,c) for c in child['primaryKey']] if child else []
  pp=[column(parent,c) for c in parent['primaryKey']] if parent else []
  fk['owned']=bool(child and child['role']!='platform' and (fk['rule']=='CASCADE' or len(cp)>len(fk['local']) and cp[:len(fk['local'])]==fk['local'] and pp==fk['remote']))
  inbound.setdefault(fk['parentSql'],[]).append(fk)
 return specs,inbound

def optional_alternate_reference(parent,child,fk):
 """Only AZ1039's nullable desktop/mobile counterpart is a detachable reference."""
 if parent['table']!='AZ1039' or not child or child['table']!='AZ1039':return False
 c=next((c for c in child['columns'] if c['code']=='A038'),None)
 return bool(c and c['nullable'] and fk['local']==[column(child,k) for k in ['C000','C001','A038']] and fk['remote']==[column(parent,k) for k in parent['primaryKey']])

def reference_clear_value(spec,fk):
 """Clear a writable non-key anchor, retaining SQL identities and constraints."""
 if not spec:return None
 columns={c['name']:c for c in spec['columns']};keys={column(spec,c) for c in spec['primaryKey']}
 for name in reversed(fk['local']):
  c=columns.get(name)
  if not c or name in keys or c['code']=='A000' or c['readOnly'] or c['sensitive']:continue
  if c['nullable']:return c,None
  if not fk.get('physical',True) and re.match(r'^(?:char|varchar|tinytext|text|mediumtext|longtext)\b',c['sqlType']) and (not c.get('choices') or '' in c['choices']):return c,''
 return None

def route_context(user,body):
 from . import navigation,production,browser_query
 if not user.get('studio'):raise PermissionError('Application Studio access is required.')
 route=navigation.graph(user)['routes'].get(body.get('route'))
 if not route or route.get('kind')!='browser':raise PermissionError('This browser is not available.')
 operation=body.get('operation')
 if operation not in ['delete','clone']:raise ValueError('Unknown browser operation.')
 capability=next((a for a in capabilities(route['table'],user) if a['operation']==operation),None)
 if capability is None:raise PermissionError('This Studio browser tool is unavailable.')
 if capability['reason']:raise PermissionError(capability['reason'])
 keys=body.get('keys')
 if not isinstance(keys,list) or not 1<=len(keys)<=250 or any(not isinstance(k,str) or not k or len(k)>4096 for k in keys) or len(set(keys))!=len(keys):raise ValueError('Select between 1 and 250 distinct records.')
 if operation=='clone' and len(keys)!=1:raise ValueError('Select exactly one record to clone.')
 config=body.get('query') or {};base=production.query_plan(route) if route.get('productionKey') or route.get('queryIndex') else None
 plan=browser_query.compose(route,user,config,base)
 if plan.get('cap'):raise ValueError('This capped browser needs a record-operation scope adapter.')
 spec=ds.definition(route['table']);allowed(spec,user,operation)
 search=body.get('q','')
 if not isinstance(search,str) or len(search)>200:raise ValueError('Invalid browser search.')
 if search:
  escaped='%'+search.replace('\\','\\\\').replace('%','\\%').replace('_','\\_')+'%'
  if spec['adapter']=='columns':expressions=['CAST(r.'+native.ident(column(spec,c))+' AS CHAR)' for c in [*spec['primaryKey'],spec['descriptionField']]]
  else:expressions=['r.key_text','r.description']
  plan={**plan,'where':'('+plan['where']+') AND ('+' OR '.join(e+' LIKE %s' for e in expressions)+')','args':plan['args']+[escaped]*len(expressions)}

 # Every selected root must still belong to the authorized filtered browser.
 for record_key in keys:
  if spec['adapter']=='columns':where,args=native.where_key(spec,record_key);where=' AND '.join('r.'+native.ident(column(spec,c))+'=%s' for c in spec['primaryKey'])
  else:where,args='r.key_text=%s',[record_key]
  if not m.query('SELECT 1 FROM '+plan['from']+' WHERE ('+plan['where']+') AND ('+where+') LIMIT 1',plan['args']+args):raise PermissionError('A selected record is outside this browser view or no longer exists.')
 return route,spec,keys,operation

class Impact:
 def __init__(self,user,body,q,lock=False,dictionary_plan=None):
  if not user.get('studio'):raise PermissionError('Application Studio access is required.')
  self.user=user;self.body=body;self.q=q;self.lock=lock;self.version=m.epoch();self.specs,self.inbound=catalog(self.version);self.nodes={};self.roots=[];self.blocked=[];self.links=[];self.detachments=[]
  self.route,self.spec,self.keys,self.operation=route_context(user,body)
  clear=body.get('clearReferences',False)
  if type(clear) is not bool:raise ValueError('Clear references must be a boolean.')
  if clear and self.operation!='delete':raise ValueError('Clearing references is only available for deletion.')
  for record_key in self.keys:
   if self.spec['adapter']=='columns':where,args=native.where_key(self.spec,record_key)
   else:where,args=sql_storage.key_expression(sql_storage.definition(self.spec['source']),'t')+'=%s',[record_key]
   rows=self.select(self.spec['sqlName'],where,args,alias='t' if self.spec['adapter']=='record' else '')
   if len(rows)!=1:raise native.Conflict('A selected record no longer exists.')
   self.roots.append(self.add(self.spec,rows[0]))
  # Owned key-prefix children are copied/deleted, arbitrary references are not.
  queue=list(self.nodes)
  for nid in queue:
   node=self.nodes[nid];spec=node['spec'];row=node['row']
   for fk in self.inbound.get(spec['sqlName'],[]):
    vals=[row[c] for c in fk['remote']]
    if any(v is None for v in vals):continue
    rows=self.select(fk['childSql'],' AND '.join(native.ident(c)+'=%s' for c in fk['local']),vals)
    targets=[]
    for child in rows:
     from .frame_classes import owned_registration
     cs=self.specs.get(fk['child'])
     registration=self.operation=='delete' and node['spec']['table']=='AZ1039' and cs and owned_registration(cs,child,node['key'])
     if fk['owned'] or registration:
      cs=self.specs[fk['child']]
      try:allowed(cs,user,self.operation)
      except (ValueError,PermissionError) as error:self.blocked.append(str(error));continue
      child_id=node_id(cs,child);fresh=child_id not in self.nodes;self.add(cs,child)
      if fresh:queue.append(child_id)
     else:child_id=node_id(self.specs[fk['child']],child) if fk['child'] else None
     targets.append(child_id)
    if rows and fk['rule']=='CASCADE' and not fk['owned']:self.blocked.append('Dependent storage '+fk['childSql']+' requires its metadata adapter; no records will be changed.')
    if rows:self.links.append({'parent':nid,'children':targets,'rows':rows,'fk':fk,'count':len(rows)})
  if self.operation=='delete':
   for link in self.links:
    fk=link['fk'];cs=self.specs.get(fk['child']);parent=self.nodes[link['parent']]
    outside=[(nid,row) for nid,row in zip(link['children'],link['rows']) if nid not in self.nodes]
    optional=optional_alternate_reference(parent['spec'],cs,fk)
    clearing=reference_clear_value(cs,fk) if outside and (optional or clear) else None
    if clearing:
     try:allowed(cs,user)
     except (ValueError,PermissionError) as error:self.blocked.append(str(error));continue
     c,value=clearing
     for nid,row in outside:
      if len(self.nodes)+len(self.detachments)>=MAX_ROWS:raise ValueError('This operation exceeds the 5,000-record review limit.')
      self.detachments.append({'spec':cs,'row':row,'key':key(cs,row),'target':parent['key'],'field':c['code'],'value':value,'label':'Alternate frame' if optional else c['label']})
    elif outside:
     examples=', '.join(key(cs,row) for nid,row in outside[:3]) if cs else ''
     reason=' This link is required, protected, or part of a record key and cannot be blanked.' if clear else ' Enable Clear references to review clearing writable links.'
     self.blocked.append(str(len(outside))+' referencing record(s) in '+fk['childSql']+(' ('+examples+')' if examples else '')+' must be resolved first.'+reason)
  self.fields=[];self.replacements={};self.overrides={}
  if self.operation=='clone':self.clone_inputs()
  from . import dictionary_delete
  self.dictionary_plan=(dictionary_plan if dictionary_plan is not None else dictionary_delete.review(self)) if self.operation=='delete' else {'tables':[],'fields':[],'blocked':[]}
  self.blocked.extend(self.dictionary_plan['blocked'])
  self.token=digest([user['username'],self.version,self.route['id'],self.operation,sorted(self.keys),body.get('query') or {},clear,body.get('q',''),body.get('newKey'),body.get('overrides') or {},[(nid,digest(n['row'])) for nid,n in sorted(self.nodes.items())],[(n['spec']['table'],n['key'],n['target'],n['field'],n['value'],digest(n['row'])) for n in self.detachments],self.blocked,self.dictionary_plan])
 def select(self,table,where,args,alias=''):
  self.q.execute('SELECT '+(alias+'.' if alias else '')+'* FROM '+native.ident(table)+(' '+alias if alias else '')+' WHERE '+where+' LIMIT '+str(MAX_ROWS+1)+(' FOR UPDATE' if self.lock else ''),args);rows=self.q.fetchall()
  if len(rows)>MAX_ROWS:raise ValueError('This operation exceeds the 5,000-record review limit.')
  return rows
 def add(self,spec,row):
  nid=node_id(spec,row)
  if nid not in self.nodes:
   if len(self.nodes)>=MAX_ROWS:raise ValueError('This operation exceeds the 5,000-record review limit.')
   self.nodes[nid]={'spec':spec,'row':row,'key':key(spec,row)}
  return nid
 def clone_inputs(self):
  root=self.nodes[self.roots[0]];spec=root['spec'];row=root['row'];cols={c['code']:c for c in spec['columns']};last=cols[spec['primaryKey'][-1]];automatic='auto_increment' in last.get('extra','')
  self.fields.append({'code':last['code'],'label':last['label'],'key':True,'automatic':automatic,'required':not automatic,'maxLength':int(re.search(r'\((\d+)\)',last['sqlType'])[1]) if re.match(r'(?:var)?char\(',last['sqlType']) else 30,'value':''})
  if not automatic:
   try:
    value=native.coerce(self.body.get('newKey'),last)
    if value in [None,'']:raise ValueError('Enter a new '+last['label']+'.')
    target={c:row[column(spec,c)] for c in spec['primaryKey']};target[last['code']]=value
    where=' AND '.join(native.ident(column(spec,c))+'=%s' for c in spec['primaryKey'])
    if self.select(spec['sqlName'],where,list(target.values())):raise ValueError('The new record ID already exists.')
    self.replacements[last['name']]=value
   except ValueError as error:self.blocked.append(str(error))
  incoming=self.body.get('overrides') or {}
  if not isinstance(incoming,dict):raise ValueError('Invalid clone values.')
  unique={p['field'] for i in spec['indexes'] if i.get('unique') and not any(p['field'] in spec['primaryKey'] for p in i['fields']) for p in i['fields'] if not p['field'].startswith('@')}
  for code in sorted(unique):
   c=cols[code]
   if c['sensitive'] or c['readOnly']:continue
   self.fields.append({'code':code,'label':c['label'],'key':False,'automatic':False,'required':not c['nullable'],'maxLength':int(re.search(r'\((\d+)\)',c['sqlType'])[1]) if re.match(r'(?:var)?char\(',c['sqlType']) else 1000,'value':''})
   try:
    value=native.coerce(incoming.get(code),c)
    if value is None and not c['nullable']:raise ValueError('Enter a unique '+c['label']+'.')
    self.overrides[c['name']]=value
   except ValueError as error:self.blocked.append(str(error))
  if set(incoming)-{f['code'] for f in self.fields if not f['key']}:raise ValueError('Unknown clone override.')
 def public(self):
  counts={}
  for node in self.nodes.values():
   spec=node['spec'];item=counts.setdefault(spec['table'],{'table':spec['table'],'title':spec['title'],'count':0});item['count']+=1
  policy='Owned key-prefix/cascade children are included. '
  policy+=('Listed references are cleared; referring records are kept. ' if self.detachments else '')+'Other references must be resolved before deletion.' if self.operation=='delete' else 'Other references are not copied.'
  if self.dictionary_plan['tables']:policy+=' Selected SQL tables and their data are deleted along with the reviewed metadata.'
  if self.dictionary_plan['fields']:policy+=' Run Update schema after field changes for: '+', '.join(sorted({f['table'] for f in self.dictionary_plan['fields']}))+'. Existing SQL columns and data are retained until then; pending column removals delete their data.'
  return {'sqlTables':[{'table':t['table'],'sqlName':t['sqlName'],'records':t['records'],'exists':t['exists']} for t in self.dictionary_plan['tables']],'pendingFieldRemovals':self.dictionary_plan['fields'],'token':self.token,'operation':self.operation,'selected':len(self.roots),'total':len(self.nodes),'tables':list(counts.values()),'blocked':sorted(set(self.blocked)),'canExecute':not self.blocked,'fields':self.fields,'detachedLinks':[{'table':n['spec']['table'],'key':n['key'],'field':n['field'],'target':n['target'],'label':n['label']} for n in self.detachments],'policy':policy}

def preview(user,body):
 with connect() as db,db.cursor() as q:return Impact(user,body,q).public()

def mirror(spec,row):
 if spec['adapter']!='record':return
 plan=beans.definition(spec['table']);old=row.get('__legacy_key') or '';parts=[];end=0
 for code in plan['keys']:
  f=plan['fields'][code];b=f['binding'];v=str(row[column(spec,code)])
  if len(plan['keys'])==1:parts=[v];break
  if b['start']>end:parts.append(' '*(b['start']-end))
  # Preserve unchanged legacy spellings, including padded child IDs.
  oldpart=old[b['start']:b['start']+b['length']]
  same=bool(oldpart and oldpart.strip()==v)
  if oldpart and not same:
   c=next(c for c in spec['columns'] if c['code']==code)
   try:same=native.coerce(oldpart.strip(),c)==row[c['name']]
   except (ValueError,TypeError):pass
  if same:parts.append(oldpart)
  else:parts.append(v.ljust(b['length']))
  end=b['start']+b['length']
 value=''.join(parts)
 if '_bdk_strings' in row:
  strings=json.loads(row['_bdk_strings']) if isinstance(row['_bdk_strings'],str) else list(row['_bdk_strings'] or [])
  if strings:strings[0]=value
  row['_bdk_strings']=json.dumps(strings)
 row['__legacy_key']=value;row['__legacy_hash']=hashlib.sha256(value.encode('utf-8')).digest()
 if 'A000' in plan['fields']:row[plan['fields']['A000']['name']]=value

def audit(user,node,event,new_key,q):
 # Match Java's operation trace without invoking arbitrary save hooks.
 spec=node['spec']
 if spec['table']=='AA9088':return
 headers=m.records('AZ1001',keys=[spec['table']])
 if headers and float(headers[0]['numbers'][36] or 0):return
 from . import defaults,lifecycle
 trace=beans.definition('AA9088');names={f['name'].lower():code for code,f in trace['fields'].items()};now=defaults.context(user)['now'];values={}
 data={'tablename':spec['sqlName'],'fielddescription':spec['title'],'applicationtracedesc':event+' by '+user['username']+' '+spec['table']+' '+node['key']+((' → '+new_key) if new_key else ''),'eventdate':now.replace(tzinfo=None).isoformat(timespec='microseconds'),'reviseddate':now.date().isoformat(),'revisedby':user['username'],'ishidden':False,'savedpartunitprice':'0','savedpartpominimum':'0'}
 for index,code in enumerate(spec['primaryKey'][:5]):data['key'+str(index+1)]=str(node['row'][column(spec,code)])
 for name,value in data.items():
  if name in names:
   field=trace['fields'][names[name]]
   if isinstance(value,str) and field.get('maxLength') and field.get('ui',{}).get('kind') in ['text','textarea']:value=value[:int(field['maxLength'])]
   if name=='revisedby':value=value[:int(field.get('maxLength') or 64)]
   values[names[name]]=value
 beans.write(trace,'',values,None,q,system_fields=lifecycle.managed(trace))

def execute(user,body):
 from . import navigation,dictionary_delete
 route=navigation.graph(user)['routes'].get(body.get('route'))
 if route and route.get('table')=='AZ1001' and body.get('operation')=='delete':return dictionary_delete.execute(user,body,_execute)
 return _execute(user,body)

def _execute(user,body,dictionary_plan=None):
 from . import dictionary_delete
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   impact=Impact(user,body,q,True,dictionary_plan)
   if body.get('token')!=impact.token:raise native.Conflict('Records or definitions changed after review. Review the operation again.')
   if impact.blocked:raise ValueError('; '.join(sorted(set(impact.blocked))))
   if impact.detachments and body.get('reviewedDetachments')!=impact.public()['detachedLinks']:raise native.Conflict('Refresh the app and review the reference cleanup before deleting.')
   for table in {n['spec']['table'] for n in [*impact.nodes.values(),*impact.detachments]}:ds.require_current(table)
   if impact.operation=='delete':
    dictionary_delete.prepare_fields(impact.dictionary_plan)
    # Clear only reviewed non-key anchors; referring records survive.
    for node in impact.detachments:
     persist(q,node['spec']['sqlName'],{column(node['spec'],node['field']):node['value']},identity(node['spec'],node['row']))
     audit(user,node,'Cleared '+node['field']+' reference to '+node['target'],None,q)
    # Nullable internal references can form cycles; clear only reviewed internal links.
    for link in impact.links:
     fk=link['fk']
     for nid in link['children']:
      if nid not in impact.nodes:continue
      child=impact.nodes[nid];spec=child['spec'];cols={c['name']:c for c in spec['columns']};pk={column(spec,c) for c in spec['primaryKey']}
      anchor=next((c for c in reversed(fk['local']) if c in cols and cols[c]['nullable'] and c not in pk),None)
      if anchor:persist(q,spec['sqlName'],{anchor:None},identity(spec,child['row']))
    order=[];seen=set()
    def visit(nid):
     if nid in seen:return
     seen.add(nid)
     for link in impact.links:
      if link['parent']==nid:
       for child in link['children']:
        if child in impact.nodes:visit(child)
     order.append(nid)
    for nid in impact.nodes:visit(nid)
    for nid in impact.roots:audit(user,impact.nodes[nid],'Deleted',None,q)
    for nid in order:
     node=impact.nodes[nid];persist(q,node['spec']['sqlName'],{},identity(node['spec'],node['row']),operation='delete')
    dictionary_delete.clean_tables(q,impact.dictionary_plan)
    result={'deleted':len(impact.roots),'total':len(order),'detachedLinks':len(impact.detachments)}
    if impact.dictionary_plan['fields']:result['message']='Fields deleted. Run Update schema for '+', '.join(sorted({f['table'] for f in impact.dictionary_plan['fields']}))+(' to remove the pending SQL columns and their data.' if any(f.get('pending') for f in impact.dictionary_plan['fields']) else ' to reconcile its SQL structure.')
   else:
    newrows={};staged=[]
    for nid,node in impact.nodes.items():
     spec=node['spec'];old=node['row'];row=copy.deepcopy(old);cols={c['name']:c for c in spec['columns']}
     for link in impact.links:
      if nid not in link['children'] or link['parent'] not in newrows:continue
      parent=newrows[link['parent']];fk=link['fk']
      for local,remote in zip(fk['local'],fk['remote']):row[local]=parent[remote]
     if nid==impact.roots[0]:row.update(impact.replacements);row.update(impact.overrides)
     from . import defaults
     now=defaults.context(user)['now']
     for c in spec['columns']:
      if c['sensitive']:
       row[c['name']]=None if c['nullable'] else 0 if re.match(r'(tinyint|smallint|int|bigint|decimal|float|double)',c['sqlType']) else ''
       # Native columns are authoritative; discard original serialized payloads too.
       for raw in ['_bdk_raw','_bdk_strings','_bdk_numbers']:
        if raw in row:row[raw]=None
      if spec['adapter']=='record':
       dictionary=beans.definition(spec['table'])['fields'].get(c['code']);dtype=dictionary['dictionary']['strings'][2].strip() if dictionary else ''
       if (dtype,c['name'].lower())==('LA','revisedby'):row[c['name']]=user['username'][:int(dictionary['maxLength'] or 64)]
       if (dtype,c['name'].lower())==('JA','reviseddate'):row[c['name']]=native.coerce(now.date().isoformat(),c) if c['sqlType']=='date' else str(now.date().toordinal()+1721425)
      if 'auto_increment' in c.get('extra',''):row.pop(c['name'],None)
     for phase in ['insertDefaults','onWrite']:
      for code,value in spec.get(phase,{}).items():row[column(spec,code)]=native.coerce(value,next(c for c in spec['columns'] if c['code']==code))
     mirror(spec,row) if not any('auto_increment' in c.get('extra','') for c in spec['columns']) else None
     from .text_values import columns as clean_columns
     column_types={name:c['sqlType'] for name,c in cols.items()}
     row.update(clean_columns({name:row[name] for name in cols if name in row},column_types))
     generated={c['column_name'] for c in spec.get('technicalColumns',[]) if c.get('generation_expression') or 'generated' in c.get('extra','').lower()}
     values={name:value for name,value in row.items() if name not in generated and (name not in cols or not cols[name].get('extra'))}
     restore={}
     for foreign in [fk for links in impact.inbound.values() for fk in links if fk['childSql']==spec['sqlName']]:
      anchor=next((name for name in reversed(foreign['local']) if name in cols and cols[name]['nullable'] and name not in [column(spec,c) for c in spec['primaryKey']]),None)
      if anchor and values.get(anchor) is not None:restore[anchor]=values[anchor];values[anchor]=None
     if spec['adapter']=='record' and '__legacy_hash' not in values:values['__legacy_hash']=hashlib.sha256((nid+impact.token).encode()).digest();values['__legacy_key']=''
     persist(q,spec['sqlName'],values)
     for c in spec['columns']:
      if 'auto_increment' in c.get('extra',''):row[c['name']]=q.lastrowid
     if spec['adapter']=='record':
      old_identity={'__legacy_hash':values['__legacy_hash']};mirror(spec,row);updates={name:row[name] for name in ['__legacy_hash','__legacy_key','_bdk_strings'] if name in row}
      plan=beans.definition(spec['table'])
      if 'A000' in plan['fields']:updates[plan['fields']['A000']['name']]=row[plan['fields']['A000']['name']]
      updates=clean_columns(updates,column_types);row.update(updates)
      persist(q,spec['sqlName'],updates,old_identity)
     newrows[nid]=row
     if restore:staged.append((spec,row,restore))
    for link in impact.links:
     if link['parent'] not in newrows:continue
     parent=newrows[link['parent']];fk=link['fk']
     for child_id in link['children']:
      if child_id not in newrows:continue
      spec=impact.nodes[child_id]['spec'];row=newrows[child_id];pk={column(spec,c) for c in spec['primaryKey']}
      changes={local:parent[remote] for local,remote in zip(fk['local'],fk['remote']) if local not in pk}
      pending=False
      for staged_spec,staged_row,restore in staged:
       if staged_row is row:restore.update(changes);pending=True
      if changes and not pending:persist(q,spec['sqlName'],changes,identity(spec,row))
      row.update(changes)
    for spec,row,restore in staged:persist(q,spec['sqlName'],restore,identity(spec,row))
    # Raw SQL cloning still participates in the frame on-save registration.
    from . import frame_classes
    for nid,row in newrows.items():
     spec=impact.nodes[nid]['spec'];table=spec['table']
     if table=='AZ1039':
      name=column(spec,'A006');old=impact.nodes[nid]['row'];original=key(spec,old)
      if row.get(name)==old.get(name) and str(row.get(name) or '').strip()=='EDIT'+original.strip() and not (nid==impact.roots[0] and name in impact.overrides):
       persist(q,spec['sqlName'],{name:''},identity(spec,row));row[name]=''
      frame_classes.ensure(q,key(spec,row))
     elif table in frame_classes.TABLES:frame_classes.after_save(q,table,{'key_text':key(spec,row)})
    for nid in impact.roots:audit(user,impact.nodes[nid],'Cloned',key(impact.nodes[nid]['spec'],newrows[nid]),q)
    result={'cloned':key(impact.spec,newrows[impact.roots[0]]),'total':len(newrows)}
   metadata_changed=any(n['spec'].get('hooks',{}).get('metadataEpoch') or n['spec'].get('affectsMenus') or (n['spec']['adapter']=='record' and (m.source(n['spec']['table']).get('metadata_file') or n['spec']['table'] in m.RUNTIME_METADATA_TABLES)) for n in [*impact.nodes.values(),*impact.detachments])
   if metadata_changed:q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
   db.commit()
  except pymysql.IntegrityError as error:
   db.rollback();raise ValueError('The operation would violate a unique value or a record relationship. No records were changed.') from None
  except pymysql.OperationalError as error:
   db.rollback()
   if error.args[0]==3819:raise ValueError('A table constraint prevents clearing this reference. No records were changed.') from None
   raise
  except BaseException:db.rollback();raise
 if metadata_changed:
  m.CACHE.clear();beans.CACHE.clear();native.invalidate()
 return {**result,'metadataChanged':metadata_changed}
