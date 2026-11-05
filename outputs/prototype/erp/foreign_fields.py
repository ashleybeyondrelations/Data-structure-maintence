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

def compatible(local,remote,local_spec=None,remote_spec=None,families=None):
 # Match the effective SQL declaration, including digit count/scale and unsigned.
 # A semantic C5 field can legitimately have native BIGINT storage.
 try:return (families is None or families.get(local['strings'][2].strip())==families.get(remote['strings'][2].strip())) and sql_type(local,local_spec).lower()==sql_type(remote,remote_spec).lower()
 except (ValueError,TypeError):return False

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
 local=m.records('AZ1002',prefix=table);local_spec=ds.definition(table);prefixes=[]
 from .expressions import truth
 families={r['key_text'].strip():(truth(r['numbers'][12]),truth(r['numbers'][13])) for r in m.records('AZ1028')}
 for i,remote in enumerate(keys[:-1]):
  expected=''.join(v.strip() for v in remote['strings'][17:19]);options=[]
  for row in local:
   code=row['key_text'][6:]
   if not CODE.fullmatch(code) or code=='A000' or not compatible(row,remote,local_spec,target_spec,families):continue
   relation=''.join(v.strip() for v in row['strings'][17:19])
   # Do not offer an already-linked field pointing at an unrelated parent.
   if relation not in ['',table] and expected and relation!=expected:continue
   parts=[v.strip() for v in row['strings'][20:24] if v.strip()]
   options.append({'id':code,'description':row['strings'][1].strip(),'sqlName':row['strings'][3].strip(),'parentFields':parts if relation not in ['',table] else None})
  prefixes.append({'key':remote['key_text'][6:],'description':remote['strings'][1].strip(),'sqlType':sql_type(remote,target_spec),'options':options})
 return {'table':target,'title':h['strings'][1].strip(),'key':key['key_text'][6:],'type':info,'prefixes':prefixes,'token':m.epoch()},key,target_spec

def describe(table,target):return inspect(table,target)[0]

def validate_mapping(description,prefixes):
 if not isinstance(prefixes,list) or len(prefixes)!=len(description['prefixes']) or any(not isinstance(c,str) for c in prefixes):raise ValueError('Choose an existing field for every preceding key segment. Cancel and add missing parent fields first.')
 if len(set(prefixes))!=len(prefixes):raise ValueError('Choose a different local field for each preceding key segment.')
 for i,(code,segment) in enumerate(zip(prefixes,description['prefixes'])):
  option=next((o for o in segment['options'] if o['id']==code),None)
  if not option:raise ValueError('Choose a compatible existing field for '+segment['key']+'.')
  if option['parentFields'] is not None and option['parentFields']!=prefixes[:i]:raise ValueError('The parent key mapping for '+code+' disagrees with the preceding selected fields.')
 return prefixes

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
