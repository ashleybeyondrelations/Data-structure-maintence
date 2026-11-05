"""AZ1002 foreign-key authoring using existing local parent-segment fields."""
import re
from . import metadata as m,dictionary_schema as ds,native
from .table_keys import header,record_type

CODE=re.compile(r'(?:[ACN][0-9]{3}|MD[0-9]{2})')

def column(row,spec=None):
 code=row['key_text'][6:]
 return next((c for c in (spec or {}).get('columns',[]) if c['code']==code),None)

def sql_type(row,spec=None):
 c=column(row,spec)
 if c:return c['sqlType']
 # Add Field works before the owning table has SQL storage. Its saved field
 # attributes (notably UNSIGNED) already participate in the schema compiler.
 state=ds.data();attributes=state['attributes'].get(row['key_text'].strip(),{}) if state else {}
 return record_type(row,attributes)

def compatible(local,remote):
 # Parent identity is a dictionary relationship, not a SQL storage-type test.
 expected=''.join(v.strip() for v in remote['strings'][17:19])
 return bool(expected) and ''.join(v.strip() for v in local['strings'][17:19])==expected

def resolve_parent(code,expected,local,trail=()):
 """Return the complete local ancestor chain, oldest first, from one parent."""
 if code in trail:raise ValueError('The parent field chain contains a cycle.')
 row=local.get(code)
 if not row or not CODE.fullmatch(code) or code=='A000':raise ValueError('A parent field is missing from this table.')
 relation=''.join(v.strip() for v in row['strings'][17:19])
 if not expected or not expected[-1] or relation!=expected[-1]:raise ValueError('The parent field points to a different table than the child key segment.')
 parts=[v.strip() for v in row['strings'][20:24] if v.strip()]
 if len(expected)==1:
  if parts:raise ValueError('The parent field has unexpected ancestor segments.')
  return [code]
 if not parts:raise ValueError('The parent field is missing its ancestor mapping.')
 chain=resolve_parent(parts[-1],expected[:-1],local,trail+(code,))
 # Accept an immediate-parent pointer or the standard expanded AZ1002 slots.
 if parts not in [[chain[-1]],chain]:raise ValueError('The parent field has an inconsistent ancestor mapping.')
 if code in chain:raise ValueError('The parent field chain contains a cycle.')
 return chain+[code]

def inspect(table,target):
 from .add_field import field_type
 if not isinstance(target,str) or not re.fullmatch('[A-Z0-9]{2}[0-9]{4}',target):raise ValueError('Choose a related table from the lookup.')
 from .migration_policy import archived_note_log_tables
 if target in archived_note_log_tables():raise ValueError('Choose an active table; these legacy notes/logs have been archived.')
 h=header(target,tool='a foreign field');target_spec=ds.definition(target)
 if target_spec and target_spec['role']=='platform':raise PermissionError('Protected platform tables cannot be foreign-field targets.')
 rows=m.records('AZ1002',prefix=target);keys=sorted((r for r in rows if re.fullmatch('C[0-9]{3}',r['key_text'][6:])),key=lambda r:r['key_text'])
 if not keys or [r['key_text'][6:] for r in keys]!=['C'+str(i).zfill(3) for i in range(len(keys))]:raise ValueError('Set up the related table’s complete C-key sequence first.')
 if len(keys)>5:raise ValueError('This reference exceeds the four preceding key-segment slots available in AZ1002.')
 if target_spec and target_spec['primaryKey']!=[r['key_text'][6:] for r in keys]:raise ValueError('The related SQL primary key and AZ1002 key definitions disagree. Repair the declaration first.')
 key=keys[-1];typ=sql_type(key,target_spec)
 if not re.fullmatch(r'(?:var)?char\(\d+\)|(?:tinyint(?:\(1\))?|smallint|mediumint|int|bigint|decimal\(\d+,\d+\)|float|double)(?: unsigned)?|date|datetime(?:\([0-6]\))?|timestamp(?:\([0-6]\))?',typ):raise ValueError('This key type needs an explicit foreign-field adapter.')
 info={k:v for k,v in field_type(key['strings'][2].strip()).items() if k!='row'}
 info.update(length=int(float(key['numbers'][2] or 0)),precision=int(float(key['numbers'][5] or 0)),sqlType=typ.upper(),inherited=True)
 local={r['key_text'][6:]:r for r in m.records('AZ1002',prefix=table)};prefixes=[]
 expected_tables=[''.join(v.strip() for v in r['strings'][17:19]) for r in keys[:-1]]
 for i,remote in enumerate(keys[:-1]):
  expected=''.join(v.strip() for v in remote['strings'][17:19]);options=[]
  for row in local.values():
   code=row['key_text'][6:]
   if not CODE.fullmatch(code) or code=='A000' or not compatible(row,remote):continue
   try:chain=resolve_parent(code,expected_tables[:i+1],local)
   except ValueError:continue
   options.append({'id':code,'description':row['strings'][1].strip(),'sqlName':row['strings'][3].strip(),'parentFields':chain[:-1],'keySegments':chain,'ancestors':[{'id':p,'description':local[p]['strings'][1].strip()} for p in chain[:-1]]})
  prefixes.append({'key':remote['key_text'][6:],'table':expected,'description':remote['strings'][1].strip(),'sqlType':sql_type(remote,target_spec),'options':options})
 return {'table':target,'title':h['strings'][1].strip(),'key':key['key_text'][6:],'type':info,'prefixes':prefixes,'immediateParent':prefixes[-1] if prefixes else None,'token':m.epoch()},key,target_spec

def describe(table,target):return inspect(table,target)[0]

def validate_mapping(description,prefixes=None,parent_field=None):
 parent=description['immediateParent']
 if not parent:
  if parent_field not in [None,''] or prefixes not in [None,[]]:raise ValueError('This table has no parent key segments.')
  return []
 if parent_field is None:
  if not isinstance(prefixes,list) or len(prefixes)!=len(description['prefixes']) or any(not isinstance(c,str) for c in prefixes):raise ValueError('Choose the immediate parent field, or Cancel and add it first.')
  parent_field=prefixes[-1]
 option=next((o for o in parent['options'] if o['id']==parent_field),None)
 if not option:raise ValueError('Choose an immediate parent field with a complete, consistent parent key mapping.')
 chain=option['keySegments']
 if prefixes is not None and prefixes!=chain:raise ValueError('The parent key mapping disagrees with the selected parent field’s saved ancestors.')
 return chain

def apply(row,key,target,prefixes,target_spec):
 s=row['strings'];n=row['numbers']
 typ=sql_type(key,target_spec);base=typ.split('(')[0].split()[0].upper()
 width=int(float(key['numbers'][2] or 0));precision=int(float(key['numbers'][5] or 0))
 dims=re.search(r'\((\d+)(?:,(\d+))?\)',typ)
 if base in ['CHAR','VARCHAR']:width=int(dims[1]);precision=0
 elif base=='DECIMAL':width=int(dims[1])-1;precision=int(dims[2])
 s[2]=key['strings'][2].strip();s[16]=base;n[2]=str(width);n[5]=str(precision)
 from .schema_defaults import defaults_for_field
 from .backend_calls import RecordObject
 obj=RecordObject({'fieldTypeId':s[2],'sQLDataType':base,'maximumLength':width,'dataPrecision':precision,'sqlTypeOverride':True},True)
 defaults_for_field(obj);s[29]=obj['controlTypeId']
 s[4]='COMPLT';s[15]='MASTER';s[17]=target[:2];s[18]=target[2:];s[20:24]=prefixes+['']*(4-len(prefixes))
 # The reference is optional until a value is supplied. Do not inherit key
 # generators, required-key flags or a default that creates a new target ID.
 s[12]='';n[34]='1';n[35]='0';n[36]='0';n[14]='1'
 return row

def attributes(q,row,target_spec,key):
 """Retain effective SQL attributes that do not fit AZ1002 scalar slots."""
 c=column(key,target_spec);typ=sql_type(key,target_spec);text=typ.startswith(('char','varchar'))
 q.execute('SELECT COALESCE(MAX(ordinal_position),0)+1 next_position FROM sql_dictionary_fields WHERE field_id LIKE %s',[row['key_text'][:6]+'%']);position=q.fetchone()['next_position']
 if text and not c:
  h=m.records('AZ1001',keys=[key['key_text'][:6]])[0];charset=h['strings'][90].strip() or 'utf8mb4';collation=h['strings'][91].strip() or 'utf8mb4_0900_ai_ci'
 else:charset=c.get('charset') if c else None;collation=c.get('collation') if c else None
 q.execute('INSERT INTO sql_dictionary_fields VALUES ('+','.join(['%s']*19)+')',[row['key_text'],position,1,'null',None,'',charset,collation,0,0,1,1,'unsigned' in typ,None,0,None,None,None,None])
