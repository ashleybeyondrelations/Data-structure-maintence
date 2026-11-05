"""Physical SQL tables with a lossless BDK record serialization boundary.

Named field columns are authoritative. The retained serialization baselines keep
undeclared slots, old key spellings and number formatting; they are never a
second record store. A SQL column change is reflected on the next record read.
Physical bindings are compiled from the standard SQL dictionary and relational
SQL attributes. Migration journals and original records are offline archive evidence only.
"""
import hashlib,json,re,threading
from collections import OrderedDict
from .db import query

_STATE=None
_DEFINITIONS={}
_REVISION=None
_LOCK=threading.RLock()
_SQL_CACHE=OrderedDict()
def ident(name):
 if not re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]{0,63}',name):raise ValueError('Invalid SQL storage identifier')
 return '`'+name+'`'
def decode(value):return json.loads(value) if isinstance(value,str) else value
def invalidate():
 global _STATE
 with _LOCK:_STATE=None;_DEFINITIONS.clear();_SQL_CACHE.clear()
def refresh():
 """Check publication once per HTTP request without recursive metadata reads."""
 global _REVISION,_STATE
 from .dictionary_schema import refresh as refresh_dictionary
 refresh_dictionary()
 revision=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']
 with _LOCK:
  if revision!=_REVISION:_STATE=None;_REVISION=revision;_DEFINITIONS.clear();_SQL_CACHE.clear()
def catalog():
 global _STATE
 with _LOCK:
  if _STATE is None:
   from .dictionary_schema import storage_catalog
   compiled=storage_catalog()
   if compiled is not None:_STATE=compiled;return _STATE
   raise ValueError('The native SQL dictionary is not initialized; archival storage is never a runtime fallback.')
  return _STATE
def definition(source):
 source=int(source)
 with _LOCK:
  if _STATE is not None:return _STATE.get(source)
  if source not in _DEFINITIONS:
   from .dictionary_schema import storage_definition
   _DEFINITIONS[source]=storage_definition(source)
  return _DEFINITIONS[source]

def key_expression(spec,alias,derive=False):
 prefix=alias+'.' if alias else ''
 if spec.get('sqlLifecycleInstalled') and not spec.get('nativeAutoKey') and not derive:return prefix+'__legacy_key'
 keys=[spec['fields'][c] for c in sorted(spec['fields']) if c.startswith('C')]
 parts=[];end=0
 for f in keys:
  b=f['binding'];value='CAST('+prefix+ident(f['column'])+' AS CHAR)'
  if len(keys)==1:parts=[value];break
  if b['start']>end:parts.append("'"+' '*(b['start']-end)+"'")
  if f['sqlType'].startswith(('bigint','int','smallint','mediumint')):
   parts.append('IF('+prefix+ident(f['column'])+'<0,RPAD('+value+','+str(b['length'])+",' '),LPAD("+value+','+str(b['length'])+",'0'))")
  else:parts.append('RPAD('+value+','+str(b['length'])+",' ')")
  end=b['start']+b['length']
 modern=parts[0] if len(parts)==1 else 'CONCAT('+','.join(parts)+')' if parts else prefix+'__legacy_key'
 return "COALESCE(NULLIF("+prefix+"__legacy_key,''),"+modern+')'
def string_value(value):
 if value is None:return None
 if isinstance(value,bool):return '1' if value else '0'
 return str(value)

def temporal_value(value,kind='datetime',precision=6):
 from .controls import date_display
 result=date_display(value,{'kind':kind})
 if result['encoding']=='empty':return None
 if result['encoding']=='raw' or result['value'][:4]<'1000':raise ValueError('This timestamp has an unverified legacy encoding.')
 formatted=result['value'].replace('T',' ')
 return formatted.split('.',1)[0] if precision==0 else formatted

def _field_expression(spec,code,field,alias):
 column=alias+'.'+ident(field['column']);binding=field['binding']
 if field['sqlType']=='bit(1)':column='('+column+'+0)'
 if binding['kind']=='key':
  key=key_expression(spec,alias)
  return 'TRIM(SUBSTRING('+key+','+str(binding['start']+1)+','+str(binding['length'])+'))' if binding['length'] else key
 baseline="JSON_EXTRACT("+alias+'._bdk_'+binding['kind']+",'$["+str(binding['index'])+"]')"
 original='JSON_UNQUOTE('+baseline+')'
 if field.get('codec',{}).get('kind')=='datetime':
  number="("+original+" REGEXP '^[+-]?[0-9]+([.]0+)?$')"
  parsed="(CASE WHEN "+original+" IS NULL OR "+original+" IN ('','0','-1') THEN NULL WHEN "+number+' AND CAST('+original+' AS DECIMAL(65,0)) BETWEEN 1721426 AND 5373484 THEN DATE_ADD(\'0001-01-01\',INTERVAL (CAST('+original+' AS SIGNED)-1721426) DAY) WHEN '+original+" REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}([ T].*)?$' THEN CAST(REPLACE("+original+",'T',' ') AS DATETIME(6)) ELSE NULL END)"
  formatted="DATE_FORMAT("+column+",'%%Y-%%m-%%dT%%H:%%i:%%s.%%f')"
  return 'IF(('+parsed+' <=> '+column+'),'+baseline+',JSON_EXTRACT(JSON_ARRAY('+formatted+"),'$[0]'))"
 if code=='A000' and binding['kind']=='strings' and binding['index']==0 and code not in spec['converted']:
  return 'COALESCE(CAST('+column+' AS CHAR),'+key_expression(spec,alias)+')'
 if code in spec['converted']:
  # Converted identities can differ from their original key spelling. Keep the
  # spelling only while it still denotes the current SQL value.
  snapshot="NULLIF(JSON_EXTRACT("+alias+"._bdk_converted,'$."+code+"'),CAST('null' AS JSON))"
  same='('+column+' <=> CAST(JSON_UNQUOTE('+snapshot+') AS '+('UNSIGNED' if 'unsigned' in field['sqlType'] else 'SIGNED')+'))' if field['sqlType'].startswith(('bigint','int','smallint','tinyint','mediumint')) else '('+column+' <=> JSON_UNQUOTE('+snapshot+'))'
  reverse=field.get('reverse')
  if reverse:
   target=definition(reverse['source'])
   if target:
    clauses=['p.'+ident(remote)+' <=> '+alias+'.'+ident(local) for local,remote in reverse['columns']]
    key=key_expression(target,'p');b=reverse['binding']
    raw='TRIM(SUBSTRING('+key+','+str(b['start']+1)+','+str(b['length'])+'))' if b['length'] else key
    fallback='(SELECT '+raw+' FROM '+ident(target['sqlName'])+' p WHERE '+' AND '.join(clauses)+' LIMIT 1)'
   else:fallback='CAST('+column+' AS CHAR)'
  else:fallback='CAST('+column+' AS CHAR)'
  return 'IF('+same+','+baseline+',JSON_EXTRACT(JSON_ARRAY('+fallback+"),'$[0]'))"
 if field['sqlType'].startswith(('decimal','bigint','int','smallint','mediumint','tinyint','bit','float','double')) or field.get('preserveNumericEncoding'):
  # Formatting is retained only when it is numerically equal to SQL storage.
  formatted='CAST('+column+' AS CHAR)'
  if field['sqlType'].startswith('decimal') and not field['sqlType'].endswith(',0)'):formatted="TRIM(TRAILING '.' FROM TRIM(TRAILING '0' FROM "+formatted+'))'
  numeric=column if not field.get('preserveNumericEncoding') else "(CASE WHEN "+column+" REGEXP '^[+-]?([0-9]+([.][0-9]*)?|[.][0-9]+)([Ee][+-]?[0-9]+)?$' THEN CAST("+column+' AS DECIMAL(65,30)) ELSE NULL END)'
  return "IF(("+column+" IS NULL AND ("+original+" IS NULL OR "+original+"='')) OR ("+original+" REGEXP '^[+-]?([0-9]+([.][0-9]*)?|[.][0-9]+)([Ee][+-]?[0-9]+)?$' AND (CAST("+original+' AS DECIMAL(65,30)) <=> '+numeric+')),'+baseline+',JSON_EXTRACT(JSON_ARRAY('+formatted+"),'$[0]'))"
 return 'CAST('+column+' AS CHAR)'

def native_alias(code):
 if not re.fullmatch(r'MD[0-9]{2}',code):raise ValueError('Invalid app-only field ID.')
 return '_native_'+code

def source_sql(source,alias=''):
 spec=definition(source)
 if not spec:raise ValueError('No metadata-derived native SQL table is mapped to source '+str(source))
 cache_key=(int(source),alias,spec['sqlName'],bool(spec.get('sqlLifecycleInstalled')),bool(spec.get('nativeAutoKey')))
 with _LOCK:
  if cache_key in _SQL_CACHE:
   _SQL_CACHE.move_to_end(cache_key);return _SQL_CACHE[cache_key]
 arrays={}
 for kind in ['strings','numbers']:
  base='t._bdk_'+kind;size=max([f['binding']['index']+1 for f in spec['fields'].values() if f['binding']['kind']==kind] or [0])
  padded='JSON_ARRAY('+','.join("JSON_EXTRACT("+base+",'$["+str(i)+"]')" for i in range(size))+')'
  arrays[kind]='IF(JSON_LENGTH('+base+')>='+str(size)+','+base+','+padded+')' if size else 'COALESCE('+base+',JSON_ARRAY())'
 for kind in arrays:
  parts=[]
  for code,f in spec['fields'].items():
   b=f['binding']
   if b['kind']==kind:parts.extend(["'$["+str(b['index'])+"]'",_field_expression(spec,code,f,'t')])
  if parts:arrays[kind]='JSON_SET('+arrays[kind]+','+','.join(parts)+')'
 desc='t._bdk_description'
 if 'A001' in spec['fields'] and 'A001' not in spec['converted']:
  column='t.'+ident(spec['fields']['A001']['column'])
  desc="IF(JSON_UNQUOTE(JSON_EXTRACT(t._bdk_strings,'$[1]')) <=> "+column+',t._bdk_description,LEFT(COALESCE('+column+",''),512))"
 native_parts=[];native_columns=[]
 for code,field in spec['fields'].items():
  if field['binding']['kind']=='native':
   native_parts.extend(["'"+field['column']+"'",'t.'+ident(field['column'])]);native_columns.append('t.'+ident(field['column'])+' '+ident(native_alias(code)))
 native_values='JSON_OBJECT('+','.join(native_parts)+')'
 key=key_expression(spec,'t')
 result='(SELECT '+str(int(source))+' source_id,t.__legacy_hash key_hash,'+key+' key_text,COALESCE(UNHEX(t._legacy_key_hex),CONVERT('+key+' USING binary)) key_bytes,'+arrays['strings']+' strings,'+arrays['numbers']+' numbers,'+native_values+' native_values,'+desc+" description,CAST('' AS BINARY) raw_record,t._bdk_interpreted interpretedRecordLayout"+(','+','.join(native_columns) if native_columns else '')+" FROM "+ident(spec['sqlName'])+' t)'
 result+=' '+(alias or 'stored_records')
 with _LOCK:
  _SQL_CACHE[cache_key]=result
  if len(_SQL_CACHE)>512:_SQL_CACHE.popitem(last=False)
 return result

def put(q,source,record,physical=None,changed=None):
 from .text_values import sql_value,clean
 spec=definition(source)
 if not spec:raise ValueError('SQL table has not been published')
 if spec.get('table')=='AZ1039':
  from .frame_classes import before_save
  before_save(q,record,changed)
 key=record['key_text'];digest=record.get('key_hash') or hashlib.sha256(key.encode('latin1')).digest()
 values={};snap={}
 for code,f in spec['fields'].items():
  b=f['binding']
  if code in spec['converted']:continue
  if changed is not None and code not in changed:continue
  if b['kind']=='key':value=key[b['start']:b['start']+b['length']].strip() if b['length'] else key
  elif b['kind']=='native':value=record.get('native',{}).get(b['column'])
  else:
   arr=record[b['kind']];value=arr[b['index']] if b['index']<len(arr) else None
  value=sql_value(value,f['sqlType'])
  # Keep the compatibility baseline consistent with each authored named column.
  # The packed key itself retains its required fixed-width identity geometry.
  if b['kind']=='native':record.setdefault('native',{})[b['column']]=value
  elif b['kind'] in {'strings','numbers'} and b['index']<len(record[b['kind']]):record[b['kind']][b['index']]=value
  if f.get('codec',{}).get('kind')=='datetime':
   precision=f['codec'].get('precision',6);original=value;value=temporal_value(value,precision=precision)
   if precision==0 and isinstance(original,str) and '.' in original and '-' in original and value is not None:record[b['kind']][b['index']]=value.replace(' ','T')
  if f['sqlType']=='bit(1)' and value not in ['',None]:value=int(value)
  values[f['column']]=value if value not in ['',None] or not f['sqlType'].startswith(('decimal','bigint','int','smallint','mediumint','tinyint','bit','float','double')) else None
 for name,value in (physical or {}).items():
  if name in {'__legacy_hash','__legacy_key'}:continue
  field=next((f for f in spec['fields'].values() if f['column']==name),None)
  values[name]=sql_value(value,field['sqlType']) if field else value
 for f in spec['fields'].values():
  if f['binding']['kind']=='key' and f['column'] in values and values[f['column']] in (None,''):
   raise ValueError('A complete record key is required: '+f['column'])
 q.execute('SELECT '+','.join(ident(spec['fields'][c]['column']) for c in spec['converted'])+' FROM '+ident(spec['sqlName'])+' WHERE __legacy_hash=%s',[digest]) if spec['converted'] else None
 old=q.fetchone() if spec['converted'] else {}
 for code in spec['converted']:
  name=spec['fields'][code]['column'];snap[code]=values.get(name,old.get(name) if old else None)
 values.update(_bdk_strings=json.dumps(record['strings']),_bdk_numbers=json.dumps(record['numbers']),_bdk_converted=json.dumps(snap,default=str),_bdk_description=clean(record.get('description',str(record['strings'][1] or '')[:512] if len(record['strings'])>1 else key)),_legacy_key=key,_legacy_key_hex=key.encode('latin1').hex().upper())
 # The allocator/backing insert may already own this identity.
 q.execute('SELECT __legacy_hash FROM '+ident(spec['sqlName'])+' WHERE __legacy_hash=%s FOR UPDATE',[digest]);exists=q.fetchone()
 if exists:
  from .row_writer import persist
  persist(q,spec['sqlName'],values,{'__legacy_hash':digest})
 else:
  values.update(__legacy_hash=digest,__legacy_key=key)
  from .row_writer import persist
  persist(q,spec['sqlName'],values)
 if spec.get('table') in {'AZ1033','AZ1333','AZ1439','AZ1339','AZ1633'}:
  from .frame_classes import after_save
  after_save(q,spec['table'],record)

def schema_plan(table,source):
 from . import dictionary_schema as dictionary
 if dictionary.definition(table):
  result=dictionary.plan(table)
  spec=dictionary.definition(table);columns={c['code']:c for c in spec['columns']};owner=next((c for c in spec['primaryKey'] if 'auto_increment' in columns[c].get('extra','')),None)
  automatic=bool(owner)
  if not owner:owner=next((c for c in reversed(spec['primaryKey']) if columns[c]['sqlType'].startswith(('bigint','int','smallint','mediumint'))),None)
  if owner:result['migration']={'identityColumn':columns[owner]['name'],'ownerField':owner,'backingTable':result['view'],'convertedFields':[c['code'] for c in spec['columns'] if c['converted']],'autoIncrement':automatic,'keyColumns':[columns[c]['name'] for c in spec['primaryKey']],'keyPolicyVersion':2}
  from . import metadata as m
  from .keys import policy
  from .interpretation import interpreted
  definitions=m.records('AZ1002',prefix=table);keys=[d for d in definitions if re.fullmatch('C[0-9]{3}',d['key_text'][6:])];by={d['key_text']:d for d in definitions}
  for c in result['columns']:c['interpretedFromData']=interpreted(by.get(c['legacyField'],{}))
  result.update(modernKeys=[{'name':d['strings'][3].strip(),**policy(d,len(keys)),'requiresDataConversion':False} for d in keys],interpretedFromData=any(interpreted(d) for d in definitions))
  return result
 return None
