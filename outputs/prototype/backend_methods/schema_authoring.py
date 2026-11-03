"""Metadata-bound table/field defaults and before-save checks."""
import re
from erp import schema_defaults as defaults,metadata as m,native
from erp.call_context import ACTIVE
from erp.db import query
class SchemaAuthoring:
 @staticmethod
 def fieldDefaults(azField):
  execution=ACTIVE.get();state=execution.state.setdefault('schemaInference',{}).setdefault('field',{}) if execution else {}
  defaults.defaults_for_field(azField,state)
 @staticmethod
 def fieldTypeOverride(azField):
  expected=defaults.type_default(str(azField.get('fieldTypeId') or '').strip())
  azField['sqlTypeOverride']=bool(str(azField.get('sQLDataType') or '').strip() and str(azField.get('sQLDataType')).upper()!=expected)
 @staticmethod
 def validateField(azField):
  SchemaAuthoring.fieldDefaults(azField);defaults.validate_field(azField)
  table=str(azField.get('moduleId','')).strip()+str(azField.get('tableId','')).strip()
  if not m.records('AZ1001',keys=[table]):raise ValueError('Save the parent Table definition before adding fields.')
 @staticmethod
 def tableDefaults(azTable):
  execution=ACTIVE.get();state=execution.state.setdefault('schemaInference',{}).setdefault('table',{}) if execution else {}
  if azTable.is_new and not state.get('initialized'):azTable['isJava']=True;state['initialized']=True
  if azTable.is_new:
   charset=str(azTable.get('sqlCharacterSet') or '').strip() or 'utf8mb4'
   catalog=query('SELECT CHARACTER_SET_NAME,DEFAULT_COLLATE_NAME FROM information_schema.CHARACTER_SETS WHERE CHARACTER_SET_NAME=%s',[charset])
   if catalog:
    azTable['sqlCharacterSet']=catalog[0]['CHARACTER_SET_NAME'];collation=str(azTable.get('sqlCollation') or '').strip()
    if not collation or collation==state.get('inferredCollation'):
     azTable['sqlCollation']=catalog[0]['DEFAULT_COLLATE_NAME'];state['inferredCollation']=azTable['sqlCollation']
  if azTable.is_new and not str(azTable.get('sqlName') or '').strip():azTable['sqlName']=defaults.camel(azTable.get('tableDesc',''))
 @staticmethod
 def validateTable(azTable):
  SchemaAuthoring.tableDefaults(azTable)
  if not re.fullmatch('[A-Z0-9]{2}',str(azTable.get('moduleId') or '')) or not re.fullmatch('[0-9]{4}',str(azTable.get('tableId') or '')):raise ValueError('Enter a two-character module and four-digit table ID.')
  if not str(azTable.get('tableDesc') or '').strip():raise ValueError('Enter a table description.')
  name=str(azTable.get('sqlName') or '').strip()
  if not azTable.is_new and not name:return
  native.ident(name)
  charset=str(azTable.get('sqlCharacterSet') or '').strip();collation=str(azTable.get('sqlCollation') or '').strip()
  if charset or collation:
   rows=query('SELECT CHARACTER_SET_NAME,COLLATION_NAME FROM information_schema.COLLATIONS WHERE CHARACTER_SET_NAME=%s AND COLLATION_NAME=%s',[charset,collation])
   if not rows:raise ValueError('Choose a SQL collation that belongs to the selected character set.')
   azTable['sqlCharacterSet']=rows[0]['CHARACTER_SET_NAME'];azTable['sqlCollation']=rows[0]['COLLATION_NAME']
  table=str(azTable['moduleId'])+str(azTable['tableId'])
  if any(r['key_text']!=table and r['strings'][3].strip().casefold()==name.casefold() for r in m.records('AZ1001')):raise ValueError('This SQL name already belongs to another table.')
