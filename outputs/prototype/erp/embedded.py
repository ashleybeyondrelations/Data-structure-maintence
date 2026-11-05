"""AZ1633 scroll browsers: scoped queries and toolbar capabilities from existing metadata."""
import hashlib,json,re
from decimal import Decimal,InvalidOperation
from . import metadata as m,menu_permissions,toolbar
from .auth import allowed
from .layout import number
from .controls import text
from .positioning import object_position

class Unavailable(ValueError):pass
TABLE=re.compile(r'[A-Z][A-Z0-9][0-9]{4}')
FIELD=re.compile(r'(?:[ACN][0-9]{3}|MD[0-9]{2})')

def definitions(objects):
 return [{'id':r['key_text'],'screen':r['key_text'][:12],'table':text(r,10)+text(r,11),'browser':text(r,10)+text(r,11)+(text(r,12) or 'MASTER'),'title':text(r,3) or text(r,1) or 'Related records','defaultCommand':text(r,13),'editScreen':((text(r,10)+text(r,11)+text(r,14)) if text(r,14) and len(text(r,14))<=6 else text(r,14)),'hidden':bool(number(r,20)),'geometry':{**object_position(r),'width':max(320,number(r,1)*8),'height':max(240,number(r,3)*19)},'provenance':'AZ1633'} for r in objects if number(r,5)]

def keys(table):return sorted((d for d in m.records('AZ1002',prefix=table) if re.fullmatch(r'C[0-9]{3}',d['key_text'][6:])),key=lambda d:d['key_text'])

def identity(value,dictionary):
 code=text(dictionary,2)
 if code=='C5' or text(dictionary,16) in ['NUMBER','INT','INTEGER','DECIMAL','FLOAT','DOUBLE','BOOLEAN']:
  try:
   n=Decimal(str(value))
   if not n.is_finite():raise InvalidOperation
   canonical=format(n,'f')
   if '.' in canonical:canonical=canonical.rstrip('0').rstrip('.')
   return '0' if canonical in ['-0','+0'] else canonical
  except (InvalidOperation,ValueError):raise Unavailable('A parent key is not numeric.')
 return str(value or '').strip()

def expression(dictionary):
 binding=m.slot(dictionary['key_text'],dictionary)
 if not binding:raise Unavailable('A query field has no verified storage binding.')
 if binding['kind']=='key':raw=f"TRIM(SUBSTRING(r.key_text,{binding['start']+1},{binding['length']}))" if binding['length'] else 'TRIM(r.key_text)'
 elif binding['kind'] in ['strings','numbers']:raw=f"JSON_UNQUOTE(JSON_EXTRACT(r.{binding['kind']},'$[{binding['index']}]'))"
 elif binding['kind']=='native':
  from .native import ident
  return 'r.'+ident(binding['column'])
 else:raise Unavailable('The child storage binding is unsupported.')
 if text(dictionary,2)=='C5' or text(dictionary,16) in ['NUMBER','INT','INTEGER','DECIMAL','FLOAT','DOUBLE','BOOLEAN']:
  return f"(CASE WHEN {raw} REGEXP '^[+-]?[0-9]+([.][0-9]+)?$' THEN CAST({raw} AS DECIMAL(65,16)) ELSE NULL END)"
 return 'TRIM('+raw+')'

def rule_predicate(rule,table,fields):
 """Only declarative local comparisons; Java/SQL strings are never interpolated."""
 target=(text(rule,7) or table[:2])+(text(rule,8) or table[2:]);code=text(rule,2)
 if target!=table or not FIELD.fullmatch(code) or table+code not in fields:raise Unavailable('This index rule needs a related-table adapter.')
 if any(text(rule,i) for i in [5,6,10,11]):raise Unavailable('This index rule needs a range or expression adapter.')
 if text(rule,3) not in ['','I','E'] or text(rule,9) not in ['','AND']:raise Unavailable('This index rule uses an unsupported logical operation.')
 match=re.fullmatch(r'\s*(<=|>=|<>|!=|=|<|>)\s*(.*?)\s*',text(rule,4))
 if not match:raise Unavailable('This index rule needs an expression adapter.')
 op,value=match.groups();upper=value.upper()
 if upper in ['TRUE','FALSE']:value='1' if upper=='TRUE' else '0'
 elif re.fullmatch(r'[+-]?\d+(?:\.\d+)?',value):pass
 elif len(value)>=2 and value[0]==value[-1] and value[0] in ['"',"'"]:
  value=value[1:-1]
  if any(c in value for c in ['\\',"'",'"']):raise Unavailable('This index literal needs an escape adapter.')
 else:raise Unavailable('This index rule needs a dynamic expression adapter.')
 dictionary=fields[table+code];numeric=text(dictionary,2)=='C5' or text(dictionary,16) in ['NUMBER','INT','INTEGER','DECIMAL','FLOAT','DOUBLE','BOOLEAN']
 if numeric:value=identity(value,dictionary)
 predicate=expression(dictionary)+' '+op+(' CAST(%s AS DECIMAL(65,16))' if numeric else ' %s')
 return ('NOT ('+predicate+')' if text(rule,3)=='E' else predicate),[value]

def parent_bindings(child_keys,parent_table,parent_keys):
 """A child prefix must explicitly reference the complete parent key in AZ1002."""
 prefix=child_keys[:-1]
 for index,d in enumerate(prefix):
  if text(d,17)+text(d,18)==parent_table and index+1==len(parent_keys):
   if [v.strip() for v in (d.get('strings') or [])[20:24] if v.strip()]!=[p['key_text'][6:] for p in prefix[:index]]:continue
   return list(zip(prefix[:index+1],parent_keys))
 raise Unavailable('No verified parent-key relation scopes this child browser.')

def find(frame,object_id,user):
 if not allowed(user['group'],frame.get('securityGroup','')):raise PermissionError('Your group cannot use this frame.')
 item=next((x for s in frame['screens'].values() for x in s.get('embeddedBrowsers',[]) if x['id']==object_id),None)
 if not item or item['hidden']:raise PermissionError('This embedded browser is not available in the frame.')
 panel=next((p for p in frame['panels'] if p['screen']==item['screen']),None)
 if panel:
  from .security import tabs
  if not tabs(frame,user)[panel['id']]['view']:raise PermissionError('This tab is not available to your user.')
 if panel and panel.get('feature'):raise PermissionError('This panel feature is not available.')
 if panel and panel.get('skipParentRead'):raise Unavailable('This pivot browser needs its explicit parent context adapter.')
 if not TABLE.fullmatch(item['table']):raise Unavailable('The child table reference is invalid.')
 headers=m.records('AZ1018',keys=[item['browser']]);lookups=m.records('AZ1003',keys=[item['browser']])
 if not lookups:raise Unavailable('This scroll is missing its lookup definition.')
 if not headers:headers=m.records('AZ1018',keys=[item['table']+'MASTER'])
 header=headers[0] if headers else {'key_text':item['browser'],'strings':['']*150,'numbers':[0]*150}
 lookup=lookups[0]
 if number(header,146) or not allowed(user['group'],text(header,22)):raise PermissionError('Your group cannot use this child browser.')
 if header['key_text']==item['browser'] and any(text(header,i) for i in [47,48,49]):raise Unavailable('This child browser needs its custom SQL query adapter.')
 if text(lookup,13)+text(lookup,14) not in ['',item['table']]:raise Unavailable('This lookup redirects to another table and needs an adapter.')
 return item,header,lookup

def index_scope(table,header,lookup,fields,user):
 conditions=[];args=[]
 index_id=table+(text(lookup,4) or text(header,4) or 'MASTER');indexes=m.records('AZ1004',keys=[index_id])
 if not indexes:raise Unavailable('The child lookup index is missing.')
 index=indexes[0]
 if not allowed(user['group'],text(index,11)):raise PermissionError('Your group cannot use this lookup index.')
 for rule in m.records('AZ1504',prefix=index_id):
  if number(rule,4):continue
  sql,params=rule_predicate(rule,table,fields);conditions.append('('+sql+')');args.extend(params)
 filter_id=text(lookup,5) or text(header,5)
 if filter_id and m.records('AZ1505',prefix=table+filter_id):raise Unavailable('This child browser needs its legacy filter-rule adapter.')
 order=[]
 for i in range(2,10):
  code=text(index,i)
  if not code:continue
  # The first four index fields can carry explicit related-table pointers.
  if i<6 and ((text(index,i+11) or table[:2])+(text(index,i+15) or table[2:]))!=table:raise Unavailable('This index requires a related-table ordering adapter.')
  if table+code not in fields:raise Unavailable('An index field is missing from the dictionary.')
  order.append(expression(fields[table+code]))
 return conditions,args,order


def prepare(frame,user,body):
 from . import frames,native
 item,header,lookup=find(frame,body.get('object'),user);table=item['table']
 if native.table_definition(table):return prepare_native(frame,user,body,item,header,lookup)
 source=m.source(table)
 if not source:raise Unavailable('No SQL storage binding is available for this child table.')
 fields={d['key_text']:d for d in m.records('AZ1002',prefix=table)};child_keys=sorted((d for k,d in fields.items() if k[6:7]=='C' and FIELD.fullmatch(k[6:])),key=lambda d:d['key_text'])
 if len(child_keys)<2:raise Unavailable('This scroll needs an explicit query scope; it has no child-key prefix.')
 parent_key=body.get('key','')
 if not isinstance(parent_key,str) or not parent_key:raise Unavailable('Open an existing parent record to browse related records.')
 runtime=frames.run(frame,user,parent_key,body.get('values'),event='repaint',selected=body.get('selectedPanel'),previous_keys=body.get('recordKeys'))
 if runtime.get('missing'):raise Unavailable('The parent record no longer exists.')
 parent_table=frame['table'];bindings=None;record=None
 # Prefer this frame; a verified related bean may supply a different parent.
 candidates=[parent_table]+[t for t,k in runtime['recordKeys'].items() if t!=parent_table and k]
 for candidate in candidates:
  try:proposal=parent_bindings(child_keys,candidate,keys(candidate))
  except Unavailable:continue
  rkey=runtime['recordKeys'].get(candidate)
  if not rkey:continue
  rows=m.records(candidate,keys=[rkey])
  if not rows:continue
  bindings=proposal;record=rows[0];parent_table=candidate;break
 if not bindings:raise Unavailable('No loaded record supplies this browser’s parent-key context.')
 conditions=['r.source_id=%s'];args=[source['id']];scope={};bound=set()
 for child,parent in bindings:
  value=frames.field_value(record,m.slot(parent['key_text'],parent));submitted=runtime['values'].get(parent['key_text'],value)
  if identity(value,parent)!=identity(submitted,parent):raise Unavailable('Reload the parent record after changing its key before browsing children.')
  if value in [None,'']:raise Unavailable('A required parent-key component is blank.')
  numeric=text(child,2)=='C5' or text(child,16) in ['NUMBER','INT','INTEGER','DECIMAL','FLOAT','DOUBLE','BOOLEAN']
  conditions.append(expression(child)+(' = CAST(%s AS DECIMAL(65,16))' if numeric else ' = %s'));args.append(identity(value,child));scope[child['key_text']]=str(value).strip();bound.add(child['key_text'])
 # Java adds nonblank later prefix components; do not invent those values.
 if len(bound)!=len(child_keys)-1:raise Unavailable('This nested child browser needs additional verified parent-key context.')
 extra,params,order=index_scope(table,header,lookup,fields,user);conditions.extend(extra);args.extend(params)
 features=menu_permissions.state(user)[0];actions=toolbar.frame_actions(item['browser'],user,header=header,features=features)
 editable=all(runtime.get('panelAccess',{}).get(p['id'],{}).get('edit',True) for p in frame['panels'] if p['screen']==item['screen'])
 for action in actions:
  if not editable:action['reason']=action.get('reason') or 'This tab is read-only.'
  if action.get('create') and not str(action.get('containerKey') or '').startswith(table):action['reason']=action.get('reason') or 'This Create action targets another table.'
  if action.get('kind')=='browser':action['reason']=action.get('reason') or 'Opening another browser from this child needs a context adapter.'
 if item.get('editScreen'):
  from . import navigation,frame_commands,native
  screen=item['editScreen'];reason=None
  try:
   if not screen.startswith(table):raise ValueError('The child editor must edit the child table.')
   navigation.require_screen(user,screen)
   containers=m.records('AZ1039',keys=[screen])
   if not containers:raise ValueError('The declared child editor does not exist.')
   if number(containers[0],92) or not allowed(user['group'],text(containers[0],39)):raise PermissionError('Your group cannot edit this child record.')
   target=frames.definition(screen)
   for member_screen in target['screens']:navigation.require_screen(user,member_screen)
   problem=frames.launch_problem(target)
   if problem:raise ValueError(problem)
   native.require_access(table,user,'write');frame_commands.require_operation(target,user,'save')
  except (PermissionError,ValueError,KeyError) as error:reason=str(error)
  declared={'id':item['id']+':edit','kind':'frame','label':'Edit','screen':screen,'containerKey':screen,'tab':None,'create':False,'requiresSelection':True,'selection':'single','reason':reason or (None if editable else 'This tab is read-only.')}
  actions.insert(0,declared)
 add_create_action(actions,item,user,editable)
 default=declared if item.get('editScreen') else toolbar.default_action(actions)
 route={'id':'EMBEDDED:'+frame['id']+':'+item['id'],'table':table,'browser':item['browser'],'kind':'browser','frameActions':actions,'defaultAction':default['id'] if default else None}
 token=hashlib.sha256(json.dumps([frame['cacheToken'],item['id'],parent_key,scope,conditions,args,source.get('revision')],sort_keys=True,default=str).encode()).hexdigest()
 return {'item':item,'source':source,'fields':fields,'keys':child_keys,'where':' AND '.join(conditions),'args':args,'order':','.join(order+['r.key_text']),'scope':scope,'route':route,'token':token,'runtime':runtime,'features':features}

def prepare_native(frame,user,body,item,header,lookup):
 from . import frames,native
 table=item['table'];spec=native.definition(table);native.require_access(spec,user)
 parent_table=frame['table'];parent_spec=native.definition(parent_table)
 if not parent_spec:raise Unavailable('This native child needs a declared native parent relation.')
 parent_key=body.get('key','')
 if not isinstance(parent_key,str) or not parent_key:raise Unavailable('Open an existing parent record to browse related records.')
 parent=native.get(parent_table,parent_key,user)
 if not parent:raise Unavailable('The parent record no longer exists.')
 matches=[fk for fk in spec.get('foreignKeys',[]) if fk['targetTable']==parent_table and len(fk['targetFields'])==len(parent_spec['primaryKey']) and set(fk['targetFields'])==set(parent_spec['primaryKey'])]
 if not matches:
  # New application tables carry Java's complete C-key relationship in AZ1002
  # without needing a physical SQL foreign-key constraint.
  child_keys=keys(table);parent_keys=keys(parent_table)
  bindings=parent_bindings(child_keys,parent_table,parent_keys)
  if len(bindings)!=len(child_keys)-1 or [r['key_text'][6:] for r in child_keys]!=spec['primaryKey'] or [r['key_text'][6:] for r in parent_keys]!=parent_spec['primaryKey']:raise Unavailable('The child key prefix does not match the complete parent key.')
  from .foreign_fields import compatible
  if not all(compatible(local,remote,spec,parent_spec) for local,remote in bindings):raise Unavailable('The child and parent key types do not match.')
  matches=[{'fields':[r['key_text'][6:] for r,p in bindings],'targetFields':[p['key_text'][6:] for r,p in bindings]}]
 if len(matches)!=1:raise Unavailable('This child browser needs one unambiguous, complete parent foreign key.')
 relation=matches[0];runtime=frames.run(frame,user,parent_key,body.get('values'),event='repaint',selected=body.get('selectedPanel'),previous_keys=body.get('recordKeys'))
 children=native.by_code(spec);parents=native.by_code(parent_spec);conditions=[];args=[];scope={}
 for local,remote in zip(relation['fields'],relation['targetFields']):
  column=children[local];parent_column=parents[remote];value=parent['native'][parent_column['name']]
  submitted=runtime['values'].get(parent_table+remote,value)
  if native.coerce(submitted,parent_column)!=native.coerce(value,parent_column):raise Unavailable('Reload the parent record after changing its key before browsing children.')
  conditions.append('r.'+native.ident(column['name'])+'=%s');args.append(native.coerce(value,column));scope[table+local]=str(value)
 fields={d['key_text']:d for d in m.records('AZ1002',prefix=table)}
 extra,params,order=index_scope(table,header,lookup,fields,user);conditions.extend(extra);args.extend(params)
 if item.get('editScreen') and item['editScreen']!=spec['editor']:raise Unavailable('This native child editor does not match its declared editor.')
 reason=None
 try:native.require_access(spec,user,'write')
 except PermissionError:reason='This child table is read-only.'
 if any(p['screen']==item['screen'] and not runtime.get('panelAccess',{}).get(p['id'],{}).get('edit',True) for p in frame['panels']):reason='This tab is read-only.'
 action={'id':table+':edit','kind':'frame','label':'Edit','screen':spec['editor'],'containerKey':spec['editor'],'tab':None,'create':False,'requiresSelection':True,'selection':'single','reason':reason}
 actions=[action];add_create_action(actions,item,user,reason is None)
 route={'id':'EMBEDDED:'+frame['id']+':'+item['id'],'table':table,'browser':item['browser'],'kind':'browser','frameActions':actions,'defaultAction':action['id']}
 token=hashlib.sha256(json.dumps([frame['cacheToken'],item['id'],parent_key,parent['version'],spec['token'],scope,conditions,args],sort_keys=True,default=str).encode()).hexdigest()
 return {'item':item,'native':spec,'fields':fields,'keys':keys(table),'where':' AND '.join(conditions),'args':args,'order':','.join(order+['r.'+native.ident(c['name']) for c in native.key_columns(spec)]),'scope':scope,'route':route,'token':token,'runtime':runtime,'features':menu_permissions.state(user)[0]}

def member(plan,key):
 if not isinstance(key,str) or len(key)>4096:raise ValueError('Invalid child selection.')
 if plan.get('native'):
  from . import native
  condition,args=native.where_key(plan['native'],key)
  rows=m.query('SELECT r.* FROM '+native.ident(plan['native']['sqlName'])+' r WHERE '+plan['where']+' AND '+condition,plan['args']+args)
  if not rows:raise PermissionError('The selected record is outside this parent browser.')
  return native.record_key(plan['native'],rows[0])
 rows=m.query('SELECT r.key_text FROM '+m.record_sql(plan['source']['id'],'r')+' WHERE '+plan['where']+' AND r.key_text=%s',plan['args']+[key])
 if not rows:raise PermissionError('The selected record is outside this parent browser.')
 return rows[0]['key_text']

def rows(frame,user,body):
 plan=prepare(frame,user,body);offset=body.get('offset',0);search=body.get('query','')
 if not isinstance(offset,int) or isinstance(offset,bool) or not 0<=offset<=1000000 or not isinstance(search,str) or len(search)>200:raise ValueError('Invalid browser page or search.')
 from . import native
 spec=plan.get('native');source=native.ident(spec['sqlName'])+' r' if spec else m.record_sql(plan['source']['id'],'r')
 where=plan['where'];args=list(plan['args'])
 if search:
  pattern='%'+search.replace('\\','\\\\').replace('%','\\%').replace('_','\\_')+'%'
  columns=[*native.key_columns(spec),native.by_code(spec)[spec['descriptionField']]] if spec else None
  where+=' AND ('+' OR '.join('CAST(r.'+native.ident(c['name'])+' AS CHAR) LIKE %s' for c in columns)+')' if spec else ' AND (r.key_text LIKE %s OR r.description LIKE %s)'
  args.extend([pattern]*(len(columns) if spec else 2))
 from .column_appearance import catalog
 from .related_columns import Plan
 configured,_,omitted=catalog(plan['item']['table'],plan['item']['browser'],'lookup',user)
 columns=[c for c in configured if c['appearance']['visible']]
 related=Plan(plan['item']['table'],configured,user) if any(c.get('relation') for c in columns) else None
 if related:source=related.source(source)
 selection=related.selection(columns) if related else ''
 total=m.query('SELECT COUNT(*) n FROM '+source+' WHERE '+where,args)[0]['n']
 records=m.query('SELECT '+('r.*' if spec else 'r.key_text,r.key_hash,r.strings,r.numbers,r.description')+selection+' FROM '+source+' WHERE '+where+' ORDER BY '+plan['order']+' LIMIT 25 OFFSET %s',args+[offset])
 column_records=m.records('AZ1303',prefix=plan['item']['browser'])
 # Shared catalog keeps embedded and selection lookups on the same binding path.
 result=[]
 for record in records:
  related_values={c['id']:record.get('display_'+str(i)) for i,c in enumerate(columns)} if related else {}
  if spec:
   key=native.record_key(spec,record);description=record[native.by_code(spec)[spec['descriptionField']]['name']];record={'key_text':key,'description':description,'native':{k:native.normal(v) for k,v in record.items()}}
  else:record=m.unpack(record,source_id=plan['source']['id'])
  result.append({'key':record['key_text'],'description':record['description'],'cells':[native.normal(related_values[c['id']]) if c.get('relation') else display_cell(record,c) for c in columns]})
 return {'rows':result,'columns':[{k:c[k] for k in ['id','key','label','appearance','format']} for c in columns],'columnsDefined':bool(column_records),'total':total,'offset':offset,'limit':25,'scope':plan['scope'],'contextToken':plan['token'],'route':plan['route'],'omittedColumns':omitted}

def selections(frame,user,body):
 selection=body.get('embeddedSelections') or {}
 if not isinstance(selection,dict) or len(selection)>20:raise ValueError('Invalid child-browser selection state.')
 result={}
 for object_id,key in selection.items():
  plan=prepare(frame,user,{**body,'object':object_id});table=plan['item']['table'];key=member(plan,key)
  if table==frame['table'] or table in result and result[table]!=key:raise Unavailable('Multiple instances of one child bean need aliases.')
  result[table]=key
 return result


def lookup_columns(records,table,fields,features):
 columns=[];omitted=0
 for col in records:
  code=text(col,2);target=(text(col,8) or table[:2])+(text(col,9) or table[2:])
  if code.startswith('X'):continue
  if text(col,15) and not features.get(text(col,15),False):continue
  if target!=table or table+code not in fields or any(text(col,i) for i in [10,24,25,33]):omitted+=1;continue
  dictionary=fields[table+code];label=text(col,3) or text(col,1) or text(dictionary,1)
  if m.sensitive({'name':text(dictionary,3),'label':label}):continue
  from .column_appearance import presentation,cell_spec
  a=presentation(col,'AZ1303',dictionary)
  if not a['visible']:continue
  format=cell_spec(dictionary,a)
  if m.slot(dictionary['key_text'],dictionary).get('kind')=='native':format['storage']='iso'
  columns.append({'id':col['key_text'],'key':dictionary['key_text'],'label':label,'binding':m.slot(dictionary['key_text'],dictionary),'dictionary':dictionary,'appearance':a,'format':format})
 return columns,omitted


def display_cell(record,column):
 from .frames import field_value
 value=field_value(record,column['binding'])
 if text(column['dictionary'],2)=='C5' and value not in [None,'']:
  try:return identity(value,column['dictionary'])
  except Unavailable:pass
 return value


def add_create_action(actions,item,user,editable):
 from . import lookup_edit
 table=item['table'];target=lookup_edit.create_target(user,table,item.get('editScreen') or None)
 # Keep an already declared Java Create action; supply the generic lookup
 # action when the lookup has no usable Create tool of its own.
 if any(a.get('create') and a.get('kind')=='frame' and not a.get('reason') and str(a.get('containerKey','')).startswith(table) for a in actions):return
 reason=target['reason'] or (None if editable else 'This tab is read-only.')
 actions.append({**toolbar.new_record_action({'id':item['id']+':create','label':'Create record','reason':reason},target['containerKey'])})
