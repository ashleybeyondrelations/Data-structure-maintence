import unittest
from unittest.mock import patch
from types import SimpleNamespace
from erp import schema_maintenance as sm,backend_calls as calls,call_context
from backend_methods.data_maintenance import dataMaintenance
class SchemaMaintenanceTests(unittest.TestCase):
 def test_only_lossless_type_changes_are_automatic(self):
  for old,new in [('varchar(20)','varchar(80)'),('decimal(8,2)','decimal(10,3)'),('varchar(80)','text'),('text','mediumtext')]:self.assertTrue(sm.widening(old,new),(old,new))
  for old,new in [('varchar(80)','varchar(20)'),('decimal(8,2)','decimal(8,3)'),('varchar(80)','int'),('text','varchar(800)'),('decimal(8,2) unsigned','decimal(10,3)')]:self.assertFalse(sm.widening(old,new),(old,new))
 def test_requires_server_context_and_studio_saved_selection(self):
  obj=calls.RecordObject({'sqlName':'test'},False);obj.table='AZ1001'
  with self.assertRaises(PermissionError):dataMaintenance.updateTableSchema(obj)
  for studio,new in [(False,False),(True,True)]:
   obj.is_new=new;token=call_context.ACTIVE.set(SimpleNamespace(user={'studio':studio},keys={'AZ1001':'AZ1793'}))
   try:
    with self.assertRaises((PermissionError,ValueError)):dataMaintenance.updateTableSchema(obj)
   finally:call_context.ACTIVE.reset(token)
 def test_dispatches_server_selected_table_and_returns_report(self):
  obj=calls.RecordObject({'sqlName':'test','tableKey':'FORGED'},False);obj.table='AZ1001'
  token=call_context.ACTIVE.set(SimpleNamespace(user={'studio':True},keys={'AZ1001':'AZ1793'}))
  try:
   with patch('erp.schema_authoring.synchronize',return_value={'keySegments':1,'keyLength':12}),patch('backend_methods.data_maintenance.ds.definition',return_value={'sqlName':'test'}),patch('backend_methods.data_maintenance.update',return_value={'message':'verified'}) as update:
    self.assertEqual(dataMaintenance.updateTableSchema(obj).value,{'message':'verified'});update.assert_called_once_with('AZ1793')
  finally:call_context.ACTIVE.reset(token)
 def test_ct_metadata_conflict_is_reported_without_overriding_dictionary(self):
  spec={'table':'AZ1793','role':'business','sqlName':'test','adapter':'record','columns':[{'field':'AZ1793A001','sqlType':'varchar(80)'}]}
  with patch.object(sm.ds,'definition',return_value=spec),patch.object(sm.ds,'plan',return_value={'steps':[],'blocked':[]}),patch.object(sm.ds,'data',return_value={'fieldsByTable':{'AZ1793':{'AZ1793A001':{'fieldTypeId':'CT'}}}}),patch.object(sm.ddl,'inspect',return_value=None):
   result=sm.plan('AZ1793');self.assertTrue(any('DbFixFields requires TEXT' in b for b in result['blocked']));self.assertFalse(result['steps'])
 def test_key_widening_is_not_automatically_applied(self):
  spec={'table':'AZ1793','role':'business','sqlName':'test','columns':[{'field':'AZ1793A001','name':'name','sqlType':'varchar(80)'}]}
  message='SQL column definition changed: name. Review a data-preserving migration.'
  actual={'columns':[{'COLUMN_NAME':'name','COLUMN_TYPE':'varchar(20)'}],'indexes':[{'COLUMN_NAME':'name'}],'constraints':[]}
  with patch.object(sm.ds,'definition',return_value=spec),patch.object(sm.ds,'plan',return_value={'steps':[],'blocked':[message]}),patch.object(sm.ds,'data',return_value={'fieldsByTable':{'AZ1793':{}}}),patch.object(sm.ddl,'inspect',return_value=actual),patch.object(sm,'query',return_value=[]):
   result=sm.plan('AZ1793');self.assertEqual(result['blocked'],[message]);self.assertFalse(result['steps'])
 def test_blocked_plan_never_runs_ddl(self):
  with patch.object(sm,'plan',return_value={'blocked':['narrowing'],'view':'test'}),patch.object(sm,'connect',side_effect=AssertionError('must not execute')):
   self.assertFalse(sm.update('AZ1793')['updated'])
if __name__=='__main__':unittest.main()
