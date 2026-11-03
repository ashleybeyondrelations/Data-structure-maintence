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
  from erp.table_interface import generate
  return CallResult(value=generate(str(execution.keys.get('AZ1001') or '').strip()))
