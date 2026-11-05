"""Studio-only schema maintenance for a selected saved table definition."""
from erp.backend_calls import CallResult,RecordObject
from erp.call_context import ACTIVE
from erp import navigation as nav,dictionary_schema as ds
from erp.schema_maintenance import update
class dataMaintenance:
 @staticmethod
 def updateTableSchema(azTable):
  execution=ACTIVE.get()
  if execution is None:raise PermissionError('A server-authorized call context is required.')
  nav.require_studio(execution.user)
  if not isinstance(azTable,RecordObject) or azTable.table!='AZ1001' or azTable.is_new:raise ValueError('Select a saved table definition first.')
  table=str(execution.keys.get('AZ1001') or '').strip();spec=ds.definition(table)
  if spec and str(azTable.get('sqlName') or '').strip()!=spec['sqlName']:raise ValueError('Save the table SQL-name metadata before updating its schema.')
  from erp.schema_authoring import synchronize
  synchronize(table)
  result=update(table)
  return CallResult(value=result)

 @staticmethod
 def generateTableInterface(azTable):
  execution=ACTIVE.get()
  if execution is None:raise PermissionError('A server-authorized call context is required.')
  nav.require_studio(execution.user)
  if not isinstance(azTable,RecordObject) or azTable.table!='AZ1001' or azTable.is_new:raise ValueError('Select a saved table definition first.')
  from erp.table_interface import generate,prepare
  table=str(execution.keys.get('AZ1001') or '').strip()
  request=getattr(execution,'input',{})
  if not request:
   proposal=prepare(table)
   return CallResult(value=proposal if proposal else generate(table))
  if request.get('kind')!='tableInterface' or request.get('stage')!='build':raise ValueError('Invalid Build interface request.')
  return CallResult(value=generate(table,request.get('addScreenFields'),request.get('addBrowserFields')))


 @staticmethod
 def setupKeys(azTable):
  execution=ACTIVE.get()
  if execution is None:raise PermissionError('A server-authorized call context is required.')
  nav.require_studio(execution.user)
  if not isinstance(azTable,RecordObject) or azTable.table!='AZ1001' or azTable.is_new:raise ValueError('Set and save the table SQL name before running Setup keys.')
  from erp import table_keys
  table=str(execution.keys.get('AZ1001') or '').strip();saved=table_keys.header(table)
  if str(azTable.get('sqlName') or '').strip()!=saved['strings'][3].strip():raise ValueError('Save the SQL name before running Setup keys.')
  request=getattr(execution,'input',{})
  if not request:return CallResult(value=table_keys.prepare(table))
  if request.get('kind')!='tableKeys' or request.get('stage') not in ['preview','create']:raise ValueError('Invalid Setup keys request.')
  if request['stage']=='preview':
   result=table_keys.plan(table,request.get('size'),request.get('parent'));result={k:v for k,v in result.items() if k not in ['records','revision']}
  else:result=table_keys.create(table,request.get('size'),request.get('parent'),request.get('token'))
  return CallResult(value=result)


 @staticmethod
 def addField(azTable):
  execution=ACTIVE.get()
  if execution is None:raise PermissionError('A server-authorized call context is required.')
  nav.require_studio(execution.user)
  if not isinstance(azTable,RecordObject) or azTable.table!='AZ1001' or azTable.is_new:raise ValueError('Save the table and its SQL name before adding a field.')
  from erp import add_field
  table=str(execution.keys.get('AZ1001') or '').strip();info=add_field.prepare(table)
  if str(azTable.get('sqlName') or '').strip()!=info['sqlName']:raise ValueError('Save the SQL name before adding a field.')
  request=getattr(execution,'input',{})
  if not request:return CallResult(value=info)
  if request.get('kind')!='addField':raise ValueError('Invalid Add Field request.')
  if request.get('stage')=='foreign':
   from erp.foreign_fields import describe
   return CallResult(value=describe(table,request.get('relatedTable')))
  if request.get('stage')=='type':return CallResult(value={k:v for k,v in add_field.field_type(request.get('fieldType')).items() if k!='row'})
  if request.get('stage')!='create':raise ValueError('Invalid Add Field stage.')
  return CallResult(value=add_field.create(table,request.get('description'),request.get('length'),request.get('fieldType'),request.get('precision'),request.get('relatedTable'),request.get('keySegments'),request.get('referenceToken'),request.get('parentField')))
