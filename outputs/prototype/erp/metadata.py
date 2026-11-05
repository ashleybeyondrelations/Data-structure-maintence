"""Metadata interpreter shared by HTTP renderer and SQL projection generator."""
import hashlib,json,re,threading
from .db import query,connect
from .keys import policy as key_policy
from .interpretation import interpreted
LOCK=threading.RLock();CACHE={};SIGNATURE=None
RUNTIME_METADATA_TABLES={'MF4317','MF4017','MF4500','AA9086','HR7315','MF4000'}

def record_sql(source_id,alias=''):
 from .sql_storage import source_sql
 return source_sql(source_id,alias)

def source(table):
 rows=query('SELECT s.* FROM sources s JOIN sql_dictionary_tables d ON d.source_id=s.id WHERE s.table_id IN (%s,%s) AND status="complete" ORDER BY (row_count>0) DESC, FIELD(SUBSTRING_INDEX(path,"/",1),"data","appdata","dataJ","appdataJ"),id',(table,table+'J'))
 result=rows[0] if rows else None
 from .definition_cache import observe_source
 observe_source(table,result)
 return result

def unpack(r,source_id=None):
 for k in ['strings','numbers']:
  if isinstance(r.get(k),str):r[k]=json.loads(r[k])
 if 'native_values' in r:r['native']=json.loads(r['native_values']) if isinstance(r['native_values'],str) else (r['native_values'] or {})
 return r

def records(table,prefix=None,keys=None):
 from .definition_cache import observe
 s=source(table)
 if not s:observe(table,prefix,keys,[]);return []
 from .sql_storage import definition as stored_definition
 sql='SELECT key_hash,key_text,strings,numbers,native_values'+(',interpretedRecordLayout' if stored_definition(s['id']) else '')+' FROM '+record_sql(s['id'])+' WHERE source_id=%s';args=[s['id']]
 if prefix is not None:sql+=' AND key_text LIKE %s';args.append(prefix.replace('\\','\\\\').replace('%','\\%').replace('_','\\_')+'%')
 if keys is not None:
  if not keys:observe(table,prefix,keys,[]);return []
  sql+=' AND key_text IN ('+','.join(['%s']*len(keys))+')';args.extend(keys)
 rows=query(sql+' ORDER BY key_text',args)
 result=[unpack(r) for r in rows]
 if stored_definition(s['id']):
  for r in result:
   r['strings']=['' if v is None else v for v in r['strings']]
   r['numbers']=['0' if v is None else v for v in r['numbers']]
 observe(table,prefix,keys,result)
 return result

def epoch():
 e=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']
 # Production-browser and feature definitions live in business namespaces but
 # also change compiled menus/screens. Ordinary business edits do not.
 runtime=sorted(RUNTIME_METADATA_TABLES|{t+'J' for t in RUNTIME_METADATA_TABLES})
 r=query('SELECT id,revision FROM sources WHERE (metadata_file=1 OR table_id IN ('+','.join(['%s']*len(runtime))+')) AND status="complete" ORDER BY id',runtime)
 return hashlib.sha256(json.dumps([e,r],sort_keys=True).encode()).hexdigest()

def catalog():
 entries={}
 for r in records('AZ1039'):entries[r['key_text']]={'id':r['key_text'],'title':r['strings'][1].strip() or r['key_text'],'table':r['key_text'][:6],'kind':'java_container'}
 return sorted(entries.values(),key=lambda r:r['id'])

def slot(key,d=None):
 if d:
  from .native import column_definition
  column=column_definition(d)
  if column:return {'kind':'native','column':column['name']}
 code=key[6:]
 if re.fullmatch('[AN][0-9]{3}',code):return {'kind':'strings' if code[0]=='A' else 'numbers','index':int(code[1:])}
 if re.fullmatch('C[0-9]{3}',code):
  n=d['numbers'] if d else []
  return {'kind':'key','start':int(float(n[3]))-1 if len(n)>4 else 0,'length':int(float(n[4])) if len(n)>4 else 0}
 return None

def lookup_components(table,code,prefix,keys):
 parts=list(prefix)+[code]
 if len(parts)!=len(keys) or not all(re.fullmatch(r'[ACN]\d{3}',p) for p in parts):return None
 return [{'sourceKey':table+part,'targetField':key['key_text'][6:]} for part,key in zip(parts,keys)]

from functools import lru_cache
@lru_cache(maxsize=3)
def _masked_fields(version,source_id):
 result={}
 for record in query("SELECT strings FROM "+record_sql(source_id)+" WHERE source_id=%s AND CAST(JSON_UNQUOTE(JSON_EXTRACT(numbers,'$[66]')) AS UNSIGNED)=1",[source_id]):
  values=json.loads(record['strings']) if isinstance(record['strings'],str) else record['strings']
  if not values:continue
  table=values[2].strip()+values[3].strip();result.setdefault(table,set()).add(table+values[4].strip())
 return result

def masked_fields(table):
 source_record=source('AZ1333')
 return _masked_fields(epoch(),source_record['id']).get(table,set()) if source_record else set()

def sensitive(f):return bool(f.get('password') or re.search(r'password|secret|token|private.?key',f.get('name','')+' '+f.get('label',''),re.I))

def definition(screen):
 from . import definition_cache as dc
 value,hit=dc.get('screen',('content',screen),lambda:_definition(screen)[0])
 return dc.rebase(value),hit

def _definition(screen):
 if not re.fullmatch('[A-Z0-9_-]{6,128}',screen):raise ValueError('Invalid screen id')
 global SIGNATURE
 version=epoch();ov=query('SELECT definition,revision FROM layout_overrides WHERE screen_id=%s',(screen,))
 override=json.loads(ov[0]['definition']) if ov else {};ovrev=ov[0]['revision'] if ov else 0
 cachekey=(screen,version,ovrev)
 screens=records('AZ1033',keys=[screen])
 if not screens:raise KeyError('Screen not found')
 raw=records('AZ1333',prefix=screen);keys=list({r['strings'][2].strip()+r['strings'][3].strip()+r['strings'][4].strip() for r in raw})
 defs={r['key_text']:r for r in records('AZ1002',keys=keys)};fields=[]
 from . import controls
 datatypes={r['key_text'].strip():r for r in records('AZ1028')}
 radio_keys={d['key_text'][:6]+d['strings'][34].strip() for d in defs.values() if d['strings'][34].strip()}
 radios={r['key_text'].strip():r for r in records('AZ1601',keys=list(radio_keys))} if radio_keys else {}
 related_tables={''.join(v.strip() for v in d['strings'][17:19]) for d in defs.values()}
 relation_keys={t:sorted((d for d in records('AZ1002',prefix=t) if re.fullmatch(r'C\d{3}',d['key_text'][6:])),key=lambda d:d['key_text']) for t in ({k[:6] for k in keys}|related_tables) if re.fullmatch('[A-Z][A-Z0-9][0-9]{4}',t)}
 key_counts={t:len(v) for t,v in relation_keys.items()}
 from .temporary_objects import binding_catalog
 temporary_bindings=binding_catalog()
 for r in raw:
  s,n=r['strings'],r['numbers'];key=s[2].strip()+s[3].strip()+s[4].strip();d=defs.get(key);ds=d['strings'] if d else ['']*63;dn=d['numbers'] if d else ['0']*32
  target=s[40].strip()+s[41].strip() if len(s)>42 and s[41].strip() not in ['','0000'] else ds[17].strip()+ds[18].strip() if ds[18].strip() not in ['','0000'] else None
  if target and not re.fullmatch('[A-Z]{2}[0-9]{4}',target):target=None
  f={'id':r['key_text'],'key':key,'table':key[:6],'label':s[8].strip() or s[1].strip() or ds[1].strip(),'name':ds[3].strip(),'type':ds[16].strip(),'hint':s[30].strip() or ds[29].strip(),'maxLength':int(float(dn[2] or 0)),'mask':s[7].strip() or ds[7].strip(),'x':float(n[1]),'y':float(n[2]),'displayLength':float(n[3]),'password':len(n)>66 and n[66]!='0','binding':slot(key,d),'resolved':bool(d),'interpretedFromData':interpreted(d) if d else False,'definitionOrigin':'interpreted_from_table_data' if d and interpreted(d) else 'explicit','lookup':{'table':target,'browser':target+(s[42].strip() or 'MASTER'),'provenance':'AZ1333[40:42]' if s[41].strip() not in ['','0000'] else 'AZ1002[17:18]'} if target else None,'hooksPresent':any(s[i].strip() for i in [43,44,45]),'span':1,'group':''}
  f['beforeCall']={'classId':s[43].strip(),'parameters':s[31].strip()} if s[43].strip() or s[31].strip().startswith('call(') else None
  f['afterCall']={'classId':s[44].strip(),'parameters':s[32].strip()} if s[44].strip() or s[32].strip().startswith('call(') else None
  if d and key[6:7]=='C':f['keyPolicy']=key_policy(d,key_counts.get(key[:6]),key_counts.get(''.join(v.strip() for v in ds[17:19])))
  from .migration_policy import related_read_binding
  f.update({'control':s[30].strip() or ds[29].strip(),'enabled':float(n[52])!=0,'ignored':float(n[55])!=0,'disableLookup':len(n)>67 and float(n[67])!=0,'default':{'expression':s[45].strip(),'legacy':s[25].strip(),'dictionary':ds[12].strip() if not float(dn[9] or 0) else '','force':float(n[57])!=0},'visibility':{'expression':s[48].strip(),'feature':s[64].strip()},'relatedRead':related_read_binding(screen,s[5],s[68] if len(s)>68 else '',s[69] if len(s)>69 else ''),'panelRefs':{'vertical':s[13].strip(),'horizontal':s[14].strip()},'keyParts':[v.strip() for v in ds[20:24] if v.strip()]})
  if f['lookup']:
   components=lookup_components(f['table'],key[6:],f['keyParts'],relation_keys.get(target,[]))
   if components:f['lookup']['components']=components
  if sensitive(f):f['default']={'expression':'','legacy':'','force':False}
  from .migration_policy import field_overrides
  f.update(field_overrides(key))
  f.update({k:v for k,v in override.get('fields',{}).get(f['id'],{}).items() if k in ['label','row','column','span','group']})
  from . import layout
  if f.get('keyPolicy',{}).get('autoIncrement'):f['default']['dictionary']=''
  f['helpContent']=s[90].strip() if len(s)>90 else ''
  f['placement']=layout.field(r)
  f['ui']=controls.definition(r,d or {},datatypes.get(ds[2].strip(),{}),radios.get(key[:6]+ds[34].strip()))
  f['sensitive']=sensitive(f)
  if r['key_text'] in temporary_bindings:
   from .temporary_objects import validate_dictionary
   b=validate_dictionary(temporary_bindings[r['key_text']],d);kind={'string':'text','integer':'integer','number':'decimal','boolean':'boolean','object':'textarea','array':'textarea','null':'text'}[b['type']]
   f.update(dictionaryField=key or None,dictionaryName=ds[3].strip() or None,storage='temporary',key='@'+b['object']+':'+b['property'],table=screen[:6],name=b['property'],type=b['type'].upper(),temporaryBinding=b,binding={'kind':'temporary',**b},resolved=True,definitionOrigin='runtime_object_property',lookup=None,sensitive=b['sensitive'],password=b['sensitive'],maxLength=4096,keyParts=[],relatedRead={'field':'','sourceTable':screen[:6],'active':False})
   f['ui'].update(kind=kind,scale=30,maxDigits=30,storage='temporary',case=None,radioGroup=None)
   f['default']={'expression':'','legacy':'','dictionary':'','force':False}
  fields.append(f)
 from . import layout
 layout.styles(fields,raw,{table:{r["key_text"].strip():r for r in records(table)} for table in ["AZ1048","AZ1070","AZ1066"]})
 fields.sort(key=lambda f:(float(f.get('row',f['y'])),float(f.get('column',f['x'])),f['id']))
 rows=[]
 for f in fields:
  y=f.get('row',f['y'])
  if not rows or rows[-1]['legacyY']!=y or len(rows[-1]['fields'])>=override.get('columns',2):rows.append({'legacyY':y,'fields':[]})
  rows[-1]['fields'].append(f)
 # Empty horizontal space is not treated as a fixed column; singleton rows can flow together.
 if override.get('compact',True):
  packed=[]
  for row in rows:
   if len(row['fields'])==1 and packed and len(packed[-1]['fields'])==1 and not any(f.get('group') for f in row['fields']+packed[-1]['fields']):packed[-1]['fields'].extend(row['fields'])
   else:packed.append(row)
  rows=packed
 tabs=[]
 for r in records('AZ1439',prefix=screen):
  s=r['strings'];target=''.join(x.strip() for x in s[11:14]);tabs.append({'id':r['key_text'],'label':s[2].strip() or s[1].strip(),'screen':target})
 objects=records('AZ1633',prefix=screen)
 containers=[{'id':r['key_text'],'label':r['strings'][1].strip(),'geometry':r['numbers'][:4]} for r in objects]
 value={'id':screen,'kind':'bdk_content_frame','definitionTable':'AZ1033','title':override.get('title') or screens[0]['strings'][1].strip(),'table':screen[:6],'fields':fields,'rows':rows,'tabs':tabs,'legacyContainers':containers,'columns':override.get('columns',2),'overrideRevision':ovrev,'metadataVersion':version,'cacheToken':hashlib.sha256(json.dumps([version,screen,override],sort_keys=True).encode()).hexdigest(),'provenance':{'screen':'AZ1033','fields':'AZ1333','semantics':'AZ1002','tabs':'AZ1439','containers':'AZ1633'},'limitations':['Legacy hook expressions are never executed.','Cross-table fields require a verified relationship binding before record hydration.','Legacy dates remain unconverted; numeric values preserve decimal strings.']}
 ss=screens[0]['strings']
 from .backend_calls import registered
 value['callHooks']={name:{'classId':ss[c].strip() if len(ss)>c else '', 'parameters':ss[p].strip() if len(ss)>p else '', 'backendAvailable':registered(ss[c].strip(),version) if len(ss)>c else False} for name,c,p in [('initial',77,25),('before-check',78,26),('before-write',79,27),('after-write',80,28),('close',81,29)]}
 from .native import decorate_model
 from .embedded import definitions as scroll_definitions
 value['embeddedBrowsers']=scroll_definitions(objects)
 value=decorate_model(value)
 for f in value['fields']:
  if f.get('nativeColumn'):
   f['ui']['storage']='iso'
   if f.get('choices'):f['ui']['kind']='list'
 if value["embeddedBrowsers"] or (not value.get("native") and not any(f.get("nativeColumn") for f in fields)) or any((layout.number(obj,15) or layout.number(obj,16)) and not layout.number(obj,20) for obj in objects) or any(f.get('placement',{}).get('unpinned') for f in fields):
  from . import layout
  value["layout"]=layout.screen(objects,fields)
 with LOCK:
  if SIGNATURE!=version:CACHE.clear();SIGNATURE=version
  CACHE[cachekey]=value
 return value,False

def lookup(table,search='',offset=0,limit=25,browser=None,query_plan=None,context='browser',user=None):
 from . import native
 if native.table_definition(table):
  return native.lookup(table,search,offset,limit,query_plan=query_plan,browser=browser,context=context,user=user)
 if not re.fullmatch('[A-Z][A-Z0-9][0-9]{4}',table):raise ValueError('Invalid table')
 s=source(table)
 if not s:return {'rows':[],'total':0,'offset':offset,'unavailable':True}
 condition=query_plan['where'] if query_plan else 'r.source_id=%s';args=list(query_plan['args']) if query_plan else [s['id']]
 from_sql=query_plan['from'] if query_plan else record_sql(s['id'],'r')
 order=query_plan['order'] if query_plan else 'r.key_text'
 cap=query_plan.get('cap') if query_plan else None
 if search:
  from .search import contains,pattern
  text=pattern(search);condition='('+condition+') AND ('+contains('r.key_text')+' OR '+contains('r.description')+')';args.extend([text,text])
 browser=browser or table+'MASTER'
 from . import column_appearance
 configured,column_source,omitted=column_appearance.catalog(table,browser,context,user)
 from .related_columns import Plan
 display=[c for c in configured if c['appearance']['visible']]
 related=Plan(table,configured,user) if any(c.get('relation') for c in display) else None
 if related:from_sql=related.source(from_sql)
 selection=related.selection(display) if related else ''
 total=query('SELECT COUNT(*) n FROM '+from_sql+' WHERE '+condition,args)[0]['n']
 if cap is not None:total=min(total,cap)
 page_limit=min(limit,max(0,total-offset))
 rs=query('SELECT r.key_hash,r.key_text AS `key`,r.description,r.strings,r.numbers,r.native_values'+selection+' FROM '+from_sql+' WHERE '+condition+' ORDER BY '+order+' LIMIT %s OFFSET %s',args+(list(query_plan['orderArgs']) if query_plan else [])+[page_limit,offset])
 cols=[column_appearance.public(c) for c in configured if c['appearance']['visible']]
 invalid_columns=[None]*omitted
 key_definitions=sorted((d for d in records('AZ1002',prefix=table) if re.fullmatch(table+r'C[0-9]{3}',d['key_text'])),key=lambda d:d['key_text'])
 result=[]
 for r in rs:
  related_values={c['id']:r.get('display_'+str(i)) for i,c in enumerate(display)} if related else {}
  r=unpack(r,source_id=s['id']);cells=[]
  for col in cols:
   b=col['binding'];v=''
   if col.get('relation'):v=related_values[col['id']]
   elif b:
    if b['kind']=='native':v=r.get('native',{}).get(b['column'])
    elif b['kind']=='key':v=r['key'][b['start']:b['start']+b['length']] if b['length'] else r['key']
    else:
     array=r[b['kind']] or [];v=array[b['index']] if b['index']<len(array) else ''
   cells.append(v.strip() if isinstance(v,str) else v)
  result.append({'key':r['key'].strip(),'description':r['description'],'cells':cells,'keyParts':{d['key_text'][6:]:r['key'][slot(d['key_text'],d)['start']:slot(d['key_text'],d)['start']+slot(d['key_text'],d)['length']].strip() for d in key_definitions}})
 from .sql_storage import definition as stored_definition
 stored=stored_definition(s['id'])
 return {'rows':result,'columns':cols,'invalidColumnsSkipped':len(invalid_columns),'columnsDefined':bool(configured) or bool(records(column_source,prefix=browser)),'columnContext':context,'browser':browser,'total':total,'offset':offset,'limit':limit,'source':stored['sqlName'] if stored else s['path'],**({'storage':'native','importSource':s['path']} if stored else {})}


def values(screen,key):
 model,_=definition(screen)
 from . import native
 if native.table_definition(model['table']):
  row=native.get(model['table'],key)
  if not row:return {'values':{},'missing':True}
  return {'values':{f['id']:row['native'].get(f['binding']['column']) for f in model['fields'] if f.get('binding',{}).get('kind')=='native' and not f['sensitive']},'recordKey':row['key_text'],'recordVersion':row['version'],'storage':'native'}
 s=source(model['table'])
 if not s:return {'values':{},'unavailable':True}
 rs=query('SELECT key_hash,key_text,strings,numbers,native_values FROM '+record_sql(s['id'])+' WHERE source_id=%s AND key_text=%s LIMIT 1',(s['id'],key))
 if not rs:return {'values':{},'missing':True}
 r=unpack(rs[0],source_id=s['id']);result={}
 for f in model['fields']:
  if f['sensitive'] or f['table']!=model['table'] or not f['binding']:continue
  b=f['binding']
  if b['kind']=='native':v=r.get('native',{}).get(b['column'])
  elif b['kind']=='key':v=r['key_text'][b['start']:b['start']+b['length']] if b['length'] else r['key_text']
  else:
   arr=r[b['kind']] or [];v=arr[b['index']] if b['index']<len(arr) else ''
  result[f['id']]=v if b['kind']=='native' else v.strip() if isinstance(v,str) else v
 return {'values':result,'source':s['path'],'recordKey':r['key_text']}

def sql_table_name(table):
 definitions=records('AZ1001');by_id={r['key_text']:r for r in definitions}
 if table not in by_id:raise ValueError(f'{table}: table definition is missing from AZ1001')
 name=by_id[table]['strings'][3].strip()
 if not re.fullmatch('[A-Za-z_][A-Za-z0-9_]{0,63}',name):raise ValueError(f'{table}: AZ1001 SQL Name must be a nonempty SQL identifier of at most 64 characters')
 reserved={'direct_screen_links','metadata_interpretations','interpreted_record_arrays','c5_inferred_view_backups','retired_toolbar_frame_targets','toolbar_frame_targets','toolbar_container_links','toolbar_target_provenance','workflow_menu_entries','app_menu_nodes','app_menu_links','cleared_legacy_records','c5_retired_screen_projections','c5_retired_constraints','c5_numeric_issues','c5_migration_sources','c5_migration_issues','c5_view_backups','sources','legacy_records','preserved_text_files','metadata_epoch','layout_overrides','prototype_drafts','web_accounts','web_sessions'}
 from .native import table_definition
 native_binding=table_definition(table)
 reserved.add('sql_table_migrations')
 from .dictionary_schema import TABLES
 reserved.update(TABLES);reserved.update({'sql_dictionary_state','sql_dictionary_azfield_backup','sql_dictionary_aztable_backup'})
 if (name.casefold() in reserved or name.casefold().startswith(('c5_data_','c5_numeric_'))) and not (native_binding and native_binding.get('sqlName')==name and native_binding.get('adapter')=='columns'):raise ValueError(f'{table}: SQL Name conflicts with a runtime storage table')
 conflicts=[key for key,r in by_id.items() if key!=table and r['strings'][3].strip().casefold()==name.casefold()]
 if conflicts:raise ValueError(f'{table}: SQL Name {name} is also assigned to '+', '.join(conflicts))
 return name

def schema_plan(table):
 from . import native,native_schema
 if native.table_definition(table):return native_schema.plan(table)
 if not re.fullmatch('[A-Z][A-Z0-9][0-9]{4}',table):raise ValueError('Invalid table')
 from .migration_policy import retired_kind
 table_definition=records('AZ1001',keys=[table])
 if table_definition and retired_kind(table_definition[0]):raise ValueError('This legacy note/log table is archival; use inline notes or application-wide trace.')
 s=source(table)
 if not s:raise KeyError('No imported source')
 from .sql_storage import schema_plan as physical_schema_plan
 physical=physical_schema_plan(table,s['id'])
 if physical:return physical
 raise ValueError('No metadata-derived native SQL schema exists for '+table+'. Archival projections cannot be generated.')
