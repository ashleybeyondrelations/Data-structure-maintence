"""Shared metadata inference. SQL is emitted only from saved, typed dictionary values."""
import re
from decimal import Decimal,InvalidOperation
from .expressions import truth
from . import metadata as m,dictionary_schema as ds,native

def camel(value,prefix='field'):
 from backend_methods.field_metadata import FieldMetadata
 from .backend_calls import RecordObject
 obj=RecordObject({'fieldDesc':value,'sqlName':''},True);FieldMetadata.validateFieldMeta(obj)
 return obj['sqlName'][:60] if obj['sqlName'] else ''

def type_default(type_id):
 state=ds.data();raw=state['sqlTypes'].get(state['fieldTypes'].get(type_id.strip()),'').strip().upper()
 return 'TEXT' if type_id=='CT' else {'BOOL':'BOOLEAN','BIT':'BOOLEAN','NUMERIC':'NUMBER','TIME':'NUMBER'}.get(raw,raw)

def defaults_for_field(obj,state=None):
 state=state if state is not None else {};origins=state.setdefault('inferred',{})
 new=bool(getattr(obj,'is_new',False))
 if new and not state.get('initialized'):
  obj['isJava']=True;obj['deriveSqlDefault']=True
  if not str(obj.get('fieldTypeId') or '').strip():obj['fieldTypeId']='C0'
  origins['controlTypeId']=obj.get('controlTypeId')
  state['initialized']=True
 def infer(name,value):
  current=obj.get(name)
  empty=current in [None,''] or new and name not in origins and current in [0,'0']
  if empty or name in origins and str(current)==str(origins[name]):obj[name]=value;origins[name]=value
 if new and not str(obj.get('sqlName') or '').strip():infer('sqlName',camel(obj.get('fieldDesc','')))
 type_id=str(obj.get('fieldTypeId') or '').strip();kind=type_default(type_id) if type_id else ''
 if kind and not truth(obj.get('sqlTypeOverride')) and str(obj.get('sQLDataType') or '').strip().upper()!=kind:obj['sQLDataType']=kind
 rows=m.records('AZ1028',keys=[type_id.ljust(2)]) if type_id else []
 if rows:infer('dataPrecision',int(float(rows[0]['numbers'][5] or 0)))
 if kind and kind not in ['TEXT','MEDIUMTEXT','LONGTEXT','JSON']:
  width=int(float(rows[0]['numbers'][2] or 0)) if rows else 0
  infer('maximumLength',width or (12 if kind in ['NUMBER','DECIMAL'] else 1 if kind=='BOOLEAN' else 40))
 sql_kind=str(obj.get('sQLDataType') or kind).upper()
 sql_kind=sql_kind.split('(')[0]
 if sql_kind:infer('controlTypeId','INPUTB' if sql_kind.endswith('TEXT') else 'INPUTN' if sql_kind in ['NUMBER','DECIMAL','INT','BIGINT','SMALLINT','FLOAT','DOUBLE'] else 'CHECKB' if sql_kind in ['BOOLEAN','BOOL','TINYINT'] else 'INPUTD' if sql_kind=='DATE' else 'INPUTX' if sql_kind in ['DATETIME','TIMESTAMP'] else 'INPUTE')
 code=str(obj.get('fieldId') or '').strip()
 if code.startswith('C'):
  infer('fieldLength',int(obj.get('maximumLength') or 0));obj['sqlRequired']=True
  table=str(obj.get('moduleId') or '').strip()+str(obj.get('tableId') or '').strip()
  previous=[r for r in m.records('AZ1002',prefix=table) if re.fullmatch('C[0-9]{3}',r['key_text'][6:]) and r['key_text'][6:]<code] if len(table)==6 else []
  infer('beginSubstring',1+sum(int(float(r['numbers'][4] or r['numbers'][2] or 0)) for r in previous))
 return obj

def column_default(field,typ,required=False):
 """DbFixFields-compatible ordinary defaults; expressions never become raw SQL."""
 value=str(field.get('defaultValue') or '').strip();kind=typ.split('(')[0].split()[0].lower()
 if kind.endswith(('text','blob')) or kind=='json':return {'kind':'null' if not required else 'none'}
 if value.startswith('call(') or value.startswith(('=','@')):return {'kind':'null' if not required else 'none'}
 if kind in ['char','varchar','binary','varbinary']:return {'kind':'literal','value':value}
 if kind in ['tinyint','smallint','mediumint','int','bigint','decimal','float','double']:
  if value.lower() in ['true','false']:value='1' if value.lower()=='true' else '0'
  try:number=Decimal(value or '0')
  except InvalidOperation:raise ValueError('Enter a literal numeric default or a call(...) screen default for '+field['fieldKey'])
  if not number.is_finite():raise ValueError('SQL defaults must be finite.')
  if kind in ['tinyint','smallint','mediumint','int','bigint'] and number!=number.to_integral_value():raise ValueError('The SQL default must be a whole number.')
  return {'kind':'literal','value':str(number)}
 # Date expressions need an explicit dialect adapter. NULL is safe for an optional date.
 return {'kind':'null' if not required else 'none'}

def validate_field(obj):
 if not re.fullmatch('(?:[ACN][0-9]{3}|MD[0-9]{2})',str(obj.get('fieldId') or '')) or getattr(obj,'is_new',False) and obj.get('fieldId')=='A000':raise ValueError('Use C000… for keys, A001… for text, N001… for numeric fields, or MD01… for app-only fields; A000 is the full-key mirror.')
 if not str(obj.get('fieldDesc') or '').strip():raise ValueError('Enter a field description.')
 if not getattr(obj,'is_new',False) and not str(obj.get('sqlName') or '').strip():return None
 native.ident(str(obj.get('sqlName') or ''))
 field={'fieldKey':str(obj.get('moduleId',''))+str(obj.get('tableId',''))+str(obj['fieldId']),'fieldTypeId':obj.get('fieldTypeId'),'sQLDataType':obj.get('sQLDataType'),'maximumLength':obj.get('maximumLength'),'dataPrecision':obj.get('dataPrecision')}
 typ=ds.sql_type(field,{})
 if getattr(obj,'is_new',False) and obj.get('fieldTypeId')=='CT' and not typ.endswith('text'):raise ValueError('CT requires TEXT for Java compatibility. Clear Explicit SQL type to infer TEXT.')
 if getattr(obj,'is_new',False) and obj.get('fieldId','').startswith('C') and not typ.startswith(('char(','varchar(')):raise ValueError('New Java-compatible key fields must use CHAR/VARCHAR. Numeric surrogate keys need a separate declaration.')
 if truth(obj.get('deriveSqlDefault')):column_default({**obj,'fieldKey':field['fieldKey']},typ,truth(obj.get('sqlRequired')))
 return typ


def preview_type(values):
 """Read-only SQL declaration from current AZ1002 form values, never saved."""
 try:
  columns=ds.definition('AZ1002')['columns']
  field={c['name']:values.get(c['field']) for c in columns}
  for name in ['maximumLength','dataPrecision']:
   value=Decimal(str(field.get(name) or 0))
   if not value.is_finite() or value!=value.to_integral_value():return 'invalid'
   field[name]=int(value)
  if not truth(field.get('sqlTypeOverride')):
   field['sQLDataType']=type_default(str(field.get('fieldTypeId') or '').strip())
  field['fieldKey']='preview'
  return ds.sql_type(field,{}).upper()
 except (ValueError,TypeError,KeyError,InvalidOperation,OverflowError):return 'invalid'
