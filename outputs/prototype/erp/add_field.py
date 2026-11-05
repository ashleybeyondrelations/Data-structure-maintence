"""Create ordinary A/N fields from the active type dictionary; metadata only."""
import re,unicodedata
from . import metadata as m,native,schema_defaults as defaults,dictionary_schema as ds
from .db import connect,query
from .expressions import truth
from .interpretation import field_record
from .backend_calls import RecordObject

JAVA_RESERVED=set('abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null'.split())

def normalized(value):return ' '.join(unicodedata.normalize('NFKC',value).split()).casefold()

def prepare(table):
 from .table_keys import header
 row=header(table,tool='Add Field')
 source=m.source(table)
 if source and source['metadata_file']:raise PermissionError('System metadata tables require their explicit schema migrations.')
 return {'interaction':'addField','table':table,'title':row['strings'][1].strip(),'sqlName':row['strings'][3].strip()}

def field_type(code):
 if not isinstance(code,str) or not re.fullmatch('[A-Z0-9]{1,2}',code.strip()):raise ValueError('Choose a field type using the lookup.')
 code=code.strip();rows=m.records('AZ1028',keys=[code.ljust(2)])
 if not rows:raise ValueError('The selected field type no longer exists.')
 row=rows[0];n=row['numbers'];s=row['strings'];string=truth(n[12]);numeric=truth(n[13])
 if truth(n[20]):raise ValueError('Choose an active field type.')
 if string==numeric:raise ValueError('The type must declare exactly one of String data / Numeric data.')
 prefix='A' if string else 'N'
 usage=query("SELECT LEFT(fieldId,1) prefix,COUNT(*) n FROM azField WHERE TRIM(fieldTypeId)=%s AND fieldId REGEXP '^[AN][0-9]{3}$' GROUP BY LEFT(fieldId,1)",[code])
 if any(r['prefix']!=prefix for r in usage):raise ValueError('The field type flags conflict with existing A/N field metadata. Correct the type before adding fields.')
 kind=defaults.type_default(code)
 if not kind:raise ValueError('The type has no SQL data type.')
 return {'id':code,'description':s[1].strip(),'prefix':prefix,'sqlType':kind,'length':int(float(n[2] or 0)) or (1 if kind=='BOOLEAN' else 12 if numeric else 40),'precision':int(float(n[5] or 0)),**dimensions(kind,int(float(n[1] or 0))),'row':row}

def dimensions(kind,minimum=0):
 kind=kind.upper()
 decimal=kind in {'NUMBER','NUMERIC','DECIMAL'}
 character=kind in {'CHAR','VARCHAR','BINARY','VARBINARY'}
 return {'requiresLength':decimal or character,'requiresPrecision':decimal,
         'lengthMin':max(1,minimum) if decimal or character else 0,
         'lengthMax':64 if decimal else 255 if kind in {'CHAR','BINARY'} else 65535,
         'precisionMin':0,'precisionMax':30,
         'dimensionHelp':'Length follows DbFixFields: SQL digit count is length + 1; precision is decimal places (0 allowed).' if decimal else 'Length is the maximum character/byte count.' if character else 'SQL length and precision are not needed for this type; Java display defaults come from the type metadata.'}

def resolve_dimensions(info,length,precision):
 if info['requiresLength']:
  if type(length) is not int or not info['lengthMin']<=length<=info['lengthMax']:raise ValueError('Length must be a whole number from '+str(info['lengthMin'])+' to '+str(info['lengthMax'])+'.')
 else:length=1 if info['sqlType']=='BOOLEAN' else info['length']
 if info['requiresPrecision']:
  precision=info['precision'] if precision is None else precision
  if type(precision) is not int or not 0<=precision<=min(length+1,30):raise ValueError('Precision must be a whole number from 0 to '+str(min(length+1,30))+' decimal places.')
 else:precision=0
 return length,precision

def ensure_available_slot(table,code):
 spec=ds.definition(table)
 if not spec or spec['adapter']!='record':return
 snapshot='_bdk_strings' if code.startswith('A') else '_bdk_numbers'
 occupied=query('SELECT 1 FROM '+native.ident(spec['sqlName'])+' WHERE JSON_UNQUOTE(JSON_EXTRACT('+native.ident(snapshot)+',%s)) NOT IN (%s,%s,%s) LIMIT 1',['$['+str(int(code[1:]))+']','','0','null'])
 if occupied:raise ValueError(code+' contains undeclared record data. Review an explicit migration before assigning this field.')

def proposal(table,description,length,type_id,existing,precision=None):
 if not isinstance(description,str) or not description.strip() or len(description.strip())>90:raise ValueError('Enter a description of 1 to 90 characters.')
 description=description.strip()
 info=field_type(type_id);length,precision=resolve_dimensions(info,length,precision);prefix=info['prefix'];catalog=info['row'];name=defaults.camel(description)
 if name in JAVA_RESERVED:name='field'+name[:1].upper()+name[1:]
 native.ident(name)
 for row in existing:
  if normalized(row['strings'][1])==normalized(description) or row['strings'][3].strip().casefold()==name.casefold():raise ValueError('This table already has that description or SQL name ('+row['key_text'][6:]+').')
 last=max([int(r['key_text'][7:]) for r in existing if re.fullmatch(prefix+'[0-9]{3}',r['key_text'][6:])]+[0])
 if last>=999:raise ValueError('The '+prefix+' field number range is full (999).')
 code=prefix+str(last+1).zfill(3)
 ensure_available_slot(table,code)
 obj=RecordObject({'moduleId':table[:2],'tableId':table[2:],'fieldId':code,'fieldDesc':description,'fieldTypeId':info['id'],'sqlName':name,'maximumLength':length,'dataPrecision':precision,'sqlTypeOverride':False},True)
 defaults.defaults_for_field(obj)
 # Dimensionless SQL types retain inferred display width, never stale dialog input.
 obj['dataPrecision']=precision
 typ=defaults.validate_field(obj)
 if typ.startswith('char(') and length>255:raise ValueError('CHAR fields allow at most 255 characters.')
 row=field_record(table,code,name,description,length,obj['sQLDataType'],flag=False);s=row['strings'];n=row['numbers'];n.extend(['0']*max(0,37-len(n)))
 s[2]=info['id'];s[9]=description[:30];s[10]=description[:30];s[29]=obj['controlTypeId'];s[12]=catalog['strings'][12].strip()
 # Copy semantic defaults, never system revisions, related table guesses or Java business hooks.
 for target,source in [(4,4),(6,6),(7,7),(25,9),(26,10),(28,16),(31,18),(32,19),(35,21),(43,5)]:s[target]=catalog['strings'][source].strip()
 for target,source in [(1,1),(6,6),(9,9),(10,10),(11,11)]:n[target]=catalog['numbers'][source]
 n[5]=str(obj.get('dataPrecision',0));n[14]='1';n[34]='0';n[35]='0';n[36]='1'
 # Validate the type's literal/expression default with the same SQL policy as Field forms.
 defaults.column_default({'fieldKey':row['key_text'],'defaultValue':s[12]},typ,False)
 return row,{'id':code,'sqlName':name,'description':description,'fieldType':info['id'],'sqlType':typ,'length':length,'precision':int(n[5]),'isJava':True,'control':s[29]}

def create(table,description,length,type_id,precision=None,related_table=None,key_segments=None,reference_token=None,parent_field=None):
 prepare(table)
 from register_native import Registrar
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   # The epoch lock serializes allocation and duplicate checks with metadata publication.
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   existing=m.records('AZ1002',prefix=table)
   related=None
   if related_table is not None:
    from . import foreign_fields as foreign
    if reference_token!=m.epoch():raise native.Conflict('Related key definitions changed. Refresh the related table and parent choices before saving; keep your entered values.')
    related,key,target_spec=foreign.inspect(table,related_table)
    segments=foreign.validate_mapping(related,key_segments,parent_field)
    type_id=key['strings'][2].strip();length=int(float(key['numbers'][2] or 0));precision=int(float(key['numbers'][5] or 0))
   elif key_segments is not None or reference_token is not None or parent_field is not None:raise ValueError('Choose a related table before mapping key segments.')
   record,info=proposal(table,description,length,type_id,existing,precision)
   if related:
    foreign.apply(record,key,related_table,segments,target_spec)
    info.update(sqlType=foreign.sql_type(key,target_spec),length=int(record['numbers'][2]),precision=int(record['numbers'][5]),control=record['strings'][29],relatedTable=related_table,relatedKey=related['key'],keySegments=segments)
   reg=Registrar(q,['AZ1002']);reg.put('AZ1002',record)
   if related:foreign.attributes(q,record,target_spec,key)
   reg.finish()
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 from .schema_authoring import invalidate
 invalidate()
 return {'interaction':'addFieldCreated','table':table,'field':info,'message':'Created '+info['id']+' · '+info['sqlName']+'. Use Update schema, then add the field to a screen or Build interface.'}
