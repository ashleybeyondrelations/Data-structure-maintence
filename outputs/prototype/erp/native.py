"""Native SQL storage declared in AZ1001/AZ1002; no separate schema registry."""
import base64,datetime,decimal,hashlib,json,re
from contextvars import ContextVar
from threading import RLock
_REQUEST_CACHE=ContextVar('native_request_cache',default=None)
COMPILED={};COMPILED_LOCK=RLock()
def begin_request():
 _REQUEST_CACHE.set({})
 from .sql_storage import refresh
 refresh()
def reset_request_definitions():
 if _REQUEST_CACHE.get() is not None:_REQUEST_CACHE.set({})
def invalidate():
 from .dictionary_schema import refresh
 refresh()
 if _REQUEST_CACHE.get() is not None:begin_request()
def _cached(group,key,load):
 cache=_REQUEST_CACHE.get()
 if cache is None:return load()
 bucket=cache.setdefault(group,{})
 if key not in bucket:bucket[key]=load()
 return bucket[key]
from .db import query,connect
TABLE_SLOT=8
COLUMN_SLOT=58
PLATFORM_TABLES={'web_accounts','web_sessions','sources','legacy_records','metadata_epoch','interpreted_record_arrays','c5_migration_sources','sql_table_migrations','sql_dictionary_state','sql_dictionary_azfield_backup','sql_dictionary_aztable_backup'}
from .dictionary_schema import TABLES as SQL_DICTIONARY_TABLES
PLATFORM_TABLES.update(SQL_DICTIONARY_TABLES)
PLATFORM_TABLES.update({'temporary_objects','temporary_object_values','temporary_control_bindings'})
class Conflict(ValueError):pass

def ident(value):
 if not isinstance(value,str) or not re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]{0,63}',value):raise ValueError('Invalid SQL metadata identifier')
 return '`'+value+'`'
def decode(value):return json.loads(value) if isinstance(value,str) else value

def table_definition(table):
 from . import definition_cache as dc
 value=_cached('tables',table,lambda:_table_definition(table))
 dc.table(table,full=bool(value))
 return value
def _table_definition(table):
 from . import dictionary_schema as dictionary
 # Most ERP tables use the record adapter. Reading their full schema merely to
 # discover that they are not column-backed rebuilt hundreds of unused schemas.
 # begin_request()/invalidate() already refresh publication for request callers.
 if _REQUEST_CACHE.get() is None:dictionary.refresh()
 state=dictionary.data();row=state['tableRows'].get(table) if state else None
 if not row or row['adapter']!='columns':return None
 return dictionary.definition(table,_refresh=False)

def column_definition(record):
 from .dictionary_schema import column
 return column(record)

def definition(table):
 if not table_definition(table):return None
 return _cached('definitions',table,lambda:_compiled_definition(table))
def _compiled_definition(table):
 from . import metadata as m
 epoch=m.epoch();key=(table,epoch)
 with COMPILED_LOCK:
  if key in COMPILED:return COMPILED[key]
 spec=_definition(table)
 if m.epoch()!=epoch:raise Conflict('Metadata changed while compiling this table. Retry opening it.')
 with COMPILED_LOCK:
  if len(COMPILED)>512:COMPILED.clear()
  COMPILED[key]=spec
 return spec
def _definition(table):
 spec=table_definition(table)
 if not spec:return None
 if spec.get('unboundFields') or spec.get('removedFields'):raise Conflict('Dictionary fields changed. Review the SQL schema plan.')
 return spec

def require_access(spec,user,operation='read'):
 if isinstance(spec,str):spec=definition(spec)
 if not spec:return
 if spec.get('role')=='platform':raise PermissionError('This is protected platform storage.')
 policy=spec.get('access',{}).get(operation,'protected')
 if policy=='studio' and user.get('studio'):return
 if policy=='authenticated' and user.get('username'):return
 raise PermissionError('This table is not available for '+operation+' access.')

def sql_type(value):
 text=str(value).lower()
 if not re.fullmatch(r'(?:varchar\(\d+\)|char\(\d+\)|(?:var)?binary\(\d+\)|tinyint(?:\(1\))?|smallint|mediumint|int|bigint|decimal\(\d+,\d+\)|float|double|json|text|mediumtext|longtext|(?:tiny|medium|long)?blob|date|datetime(?:\([0-6]\))?|timestamp(?:\([0-6]\))?)(?: unsigned)?',text):raise ValueError('Unsupported native SQL type: '+text)
 return text

def normal(value):
 if isinstance(value,(datetime.datetime,datetime.date)):return value.isoformat(sep=' ') if isinstance(value,datetime.datetime) else value.isoformat()
 if isinstance(value,decimal.Decimal):return str(value)
 if isinstance(value,bytes):return value.hex()
 return value

def version(row):return hashlib.sha256(json.dumps({k:normal(v) for k,v in row.items()},sort_keys=True,separators=(',',':')).encode()).hexdigest()
def by_code(spec):return {c['code']:c for c in spec['columns']}
def key_columns(spec):return [by_code(spec)[k] for k in spec['primaryKey']]

def coerce(value,column,*,trim_text=True):
 typ=sql_type(column['sqlType']);nullable=column['nullable'];name=column['label'];base=typ.split('(')[0].split()[0]
 from .text_values import sql_value
 if trim_text:value=sql_value(value,typ)
 if value is None or value=='' and (column.get('blankIsNull') or base in ['bigint','int','smallint','mediumint','tinyint','decimal','float','double','json','date','datetime','timestamp']):
  if nullable:return None
  if value is None:raise ValueError(name+' is required.')
 if base in ['varchar','char','text','mediumtext','longtext']:
  if not isinstance(value,str):raise ValueError(name+' must be text.')
  width=re.search(r'\((\d+)\)',typ)
  if width and len(value)>int(width[1]):raise ValueError(name+' exceeds its maximum length.')
 elif base in ['tinyint','smallint','mediumint','int','bigint']:
  if isinstance(value,bool):value=int(value)
  elif isinstance(value,int):pass
  elif isinstance(value,str) and re.fullmatch(r'-?[0-9]+',value):value=int(value)
  else:raise ValueError(name+' must be an integer.')
  bits={'tinyint':8,'smallint':16,'mediumint':24,'int':32,'bigint':64}[base];unsigned='unsigned' in typ
  if not (0 if unsigned else -(2**(bits-1)))<=value<=(2**bits-1 if unsigned else 2**(bits-1)-1):raise ValueError(name+' is outside its integer range.')
 elif base=='json':
  try:
   parsed=json.loads(value) if isinstance(value,str) else value
   if column.get('jsonType')=='object' and not isinstance(parsed,dict):raise ValueError('JSON object required')
   value=json.dumps(parsed,ensure_ascii=True,allow_nan=False,separators=(',',':'))
  except (ValueError,TypeError):raise ValueError(name+' must contain valid JSON.')
 elif base in ['decimal','float','double']:
  try:n=decimal.Decimal(str(value))
  except decimal.InvalidOperation:raise ValueError(name+' must be numeric.')
  if not n.is_finite():raise ValueError(name+' must be finite.')
  if base=='decimal':
   precision,scale=map(int,re.search(r'\((\d+),(\d+)\)',typ).groups())
   if n!=n.quantize(decimal.Decimal(1).scaleb(-scale)) or abs(n)>=10**(precision-scale):raise ValueError(name+' exceeds its decimal precision.')
  value=str(n)
 elif base in ['binary','varbinary','blob','tinyblob','mediumblob','longblob']:
  try:
   if not isinstance(value,(str,bytes,bytearray)):raise ValueError('Expected hexadecimal text or bytes')
   value=bytes.fromhex(value) if isinstance(value,str) else bytes(value)
  except (ValueError,TypeError):raise ValueError(name+' must be hexadecimal bytes.')
  maximum=int(re.search(r'\((\d+)\)',typ)[1]) if base in ['binary','varbinary'] else {'tinyblob':255,'blob':65535,'mediumblob':16777215,'longblob':4294967295}[base]
  if len(value)>maximum or base=='binary' and len(value)!=maximum:raise ValueError(name+' has an invalid byte length.')
 elif base in ['date','datetime','timestamp']:
  try:value=(datetime.date.fromisoformat(str(value)) if base=='date' else datetime.datetime.fromisoformat(str(value)))
  except ValueError:raise ValueError(name+' must be an ISO date/time.')
 if column.get('choices') and value not in column['choices']:raise ValueError('Choose a valid '+name+'.')
 return value

def decode_key(spec,key):
 cols=key_columns(spec)
 if len(cols)==1:values=[key]
 else:
  try:values=json.loads(key) if isinstance(key,str) else key
  except ValueError:raise ValueError('Invalid composite record key.')
  if not isinstance(values,list) or len(values)!=len(cols):raise ValueError('Incomplete composite record key.')
 # Address existing identities exactly; normalization applies to authored values,
 # not to WHERE clauses for historical keys that may contain whitespace.
 return [coerce(v,c,trim_text=False) for v,c in zip(values,cols)]
def record_key(spec,row):
 values=[normal(row[c['name']]) for c in key_columns(spec)]
 return str(values[0]) if len(values)==1 else json.dumps(values,separators=(',',':'))
def where_key(spec,key):return ' AND '.join(ident(c['name'])+'=%s' for c in key_columns(spec)),decode_key(spec,key)

def get(table,key,user=None):
 spec=definition(table)
 if not spec:raise ValueError('No native table definition')
 if user is not None:require_access(spec,user)
 condition,args=where_key(spec,key);rows=query('SELECT * FROM '+ident(spec['sqlName'])+' WHERE '+condition,args)
 if not rows:return None
 row=rows[0]
 return {'key_text':record_key(spec,row),'native':{k:normal(v) for k,v in row.items()},'version':version(row)}

def lookup(table,search='',offset=0,limit=25,query_plan=None,browser=None,context='browser',user=None):
 if user is not None:require_access(table,user)
 spec=definition(table);columns=spec['columns'];by=by_code(spec);description=by[spec['descriptionField']]
 from . import column_appearance
 configured,_,_=column_appearance.catalog(table,browser or table+'MASTER',context,user)
 display=[c for c in configured if c['appearance']['visible']]
 condition=query_plan['where'] if query_plan else '1=1';args=list(query_plan['args']) if query_plan else []
 source=query_plan['from'] if query_plan else ident(spec['sqlName'])+' r'
 order=query_plan['order'] if query_plan else ','.join('r.'+ident(c['name']) for c in key_columns(spec))
 if search:
  from .search import contains,pattern
  escaped=pattern(search);condition='('+condition+') AND ('+' OR '.join(contains('r.'+ident(c['name'])) for c in [*key_columns(spec),description])+')';args.extend([escaped]*(len(key_columns(spec))+1))
 from .related_columns import Plan
 related=Plan(table,configured,user) if any(c.get('relation') for c in display) else None
 if related:source=related.source(source)
 selection=related.selection(display) if related else ''
 total=query('SELECT COUNT(*) n FROM '+source+' WHERE '+condition,args)[0]['n']
 if query_plan and query_plan.get('cap') is not None:total=min(total,query_plan['cap'])
 rows=query('SELECT r.*'+selection+' FROM '+source+' WHERE '+condition+' ORDER BY '+order+' LIMIT %s OFFSET %s',[*args,*(query_plan.get('orderArgs',[]) if query_plan else []),min(limit,max(0,total-offset)),offset])
 return {'rows':[{'key':record_key(spec,r),'description':r[description['name']] or '', 'cells':[normal(r['display_'+str(i)] if c.get('relation') else r[c['binding']['column']]) for i,c in enumerate(display)],'keyParts':{c['code']:normal(r[c['name']]) for c in key_columns(spec)}} for r in rows],'columns':[column_appearance.public(c) for c in display],'columnsDefined':True,'total':total,'offset':offset,'limit':limit,'source':spec['sqlName'],'storage':'native'}

def initial_values(spec):
 result={}
 for c in spec['columns']:
  default=c.get('default',{'kind':'none'})
  result[c['code']]=default.get('value') if default['kind']=='literal' else None if c['nullable'] or 'auto_increment' in c.get('extra','') else False if c['sqlType']=='tinyint(1)' else ''
 for code,value in spec.get('insertDefaults',{}).items():result[code]=value
 return result

def capabilities(spec):return {'table':spec['table'],'schemaToken':spec['token'],'access':spec['access'],'editor':spec.get('editor'),'allowCreate':spec.get('allowCreate',False),'allowDelete':spec.get('allowDelete',False),'affectsMenus':spec.get('affectsMenus',False)}

def save(table,key,values,expected_version,schema_token,user,operation='save'):
 # Compatibility entry point; all column mutations use the shared writer.
 from .row_writer import save_columns
 return save_columns(table,key,values,expected_version,schema_token,user,operation)

def columns_required(spec):return [c for c in spec['columns'] if not c['nullable'] and c.get('default',{}).get('kind','none')=='none' and 'auto_increment' not in c.get('extra','')]

def decorate_model(model):
 spec=definition(model['table'])
 if not spec:return model
 columns={c['field']:c for c in spec['columns']}
 for f in model['fields']:
  c=columns.get(f['key'])
  if not c:continue
  f.update(binding={'kind':'native','column':c['name']},nativeColumn=True,nullable=c['nullable'],readOnly=c.get('readOnly',False),choices=c.get('choices',[]),sensitive=f['sensitive'] or c.get('sensitive',False))
  # SQL precision is authoritative for adopted columns, including edit controls.
  typ=c['sqlType'].lower();decimal_type=re.fullmatch(r'decimal\((\d+),(\d+)\)(?: unsigned)?',typ)
  if decimal_type:
   precision,scale=map(int,decimal_type.groups());f['ui'].update(kind='decimal',scale=scale,maxDigits=precision-scale,unsigned='unsigned' in typ)
  elif re.match(r'(?:tinyint|smallint|mediumint|int|bigint)\b',typ) and typ!='tinyint(1)':f['ui'].update(kind='integer',scale=0,unsigned='unsigned' in typ)
  from . import metadata as m
  d=m.records('AZ1002',keys=[f['key']])[0];f['group']=d['strings'][34].strip()
  for fk in spec.get('foreignKeys',[]):
   if f['key'][6:]!=fk['fields'][-1]:continue
   f['lookup']={'table':fk['targetTable'],'browser':fk['targetTable']+'MASTER','provenance':'AZ1001 native foreign-key definition','components':[{'sourceKey':spec['table']+a,'targetField':b} for a,b in zip(fk['fields'],fk['targetFields'])]}
 model['native']=capabilities(spec)
 groups=list(dict.fromkeys(f.get('group','') for f in model['fields']))
 model['fields'].sort(key=lambda f:groups.index(f.get('group','')))
 for f in model['fields']:
  if f['key'][6:] in spec['primaryKey']:
   c=columns[f['key']];integer=bool(re.match(r'(?:tinyint|smallint|int|bigint)',c['sqlType']));f['keyPolicy']={'kind':'integer' if integer else 'string','autoIncrement':'auto_increment' in c.get('extra',''),'padding':False,'maxLength':f['maxLength'],'requiresDataConversion':False}
 # Re-pack declared groups into paired rows. No hardcoded screen markup.
 rows=[]
 for f in model['fields']:
  if not rows or rows[-1]['fields'][0].get('group')!=f.get('group') or len(rows[-1]['fields'])>=2 or f.get('type')=='JSON' or rows[-1]['fields'][0].get('type')=='JSON':rows.append({'legacyY':len(rows),'fields':[]})
  rows[-1]['fields'].append(f)
 model['rows']=rows
 return model

def reference_description(table,field,bean,user):
 from . import metadata as m
 spec=definition(table);fk=next((k for k in spec.get('foreignKeys',[]) if k['fields'][-1]==field),None)
 if not fk:return ''
 values=[bean.get(f) for f in fk['fields']]
 if any(v in [None,''] for v in values):return ''
 target=definition(fk['targetTable'])
 if target:
  require_access(target,user);key=str(values[0]) if len(values)==1 else json.dumps(values,separators=(',',':'));record=get(fk['targetTable'],key,user)
  return str(record['native'][by_code(target)[target['descriptionField']]['name']] or '') if record else ''
 defs=[m.records('AZ1002',keys=[fk['targetTable']+f])[0] for f in fk['targetFields']]
 from .keys import legacy_lookup_key
 try:key=legacy_lookup_key(defs,values)
 except ValueError:return ''
 rows=m.records(fk['targetTable'],keys=[key]);return rows[0]['strings'][1].strip() if rows else ''
