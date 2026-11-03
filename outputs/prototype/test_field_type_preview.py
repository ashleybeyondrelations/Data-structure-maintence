import unittest
from unittest.mock import patch
from erp.schema_defaults import preview_type
from erp import temporary_objects as t
class PreviewTests(unittest.TestCase):
 def test_declarations(self):
  from erp import dictionary_schema as ds
  names={c['name']:c['field'] for c in ds.definition('AZ1002')['columns']}
  def preview(**kw):return preview_type({names[k]:v for k,v in kw.items()})
  self.assertEqual(preview(fieldTypeId='N2',maximumLength=8,dataPrecision=2),'DECIMAL(9,2)')
  self.assertEqual(preview(fieldTypeId='C0',maximumLength=40),'VARCHAR(40)')
  self.assertEqual(preview(fieldTypeId='CT',maximumLength=500),'TEXT')
  self.assertEqual(preview(fieldTypeId='N2',maximumLength=8,dataPrecision=12),'invalid')
  self.assertEqual(preview(fieldTypeId='C0',maximumLength=0),'invalid')
  self.assertEqual(preview(fieldTypeId='N2',maximumLength=8.5,dataPrecision=2),'invalid')
  self.assertEqual(preview(fieldTypeId='ZZ',maximumLength=8),'invalid')
  self.assertEqual(preview(fieldTypeId='C0',sqlTypeOverride=True,sQLDataType='DATE'),'DATE')
 def test_readonly_server_value_overrides_submission(self):
  field={'id':'control','key':'@fieldSchemaPreview:sqlType','ignored':False,'enabled':False,'visibility':{'feature':''},'temporaryBinding':{'object':'fieldSchemaPreview','property':'sqlType','type':'string','sensitive':False,'default':'invalid'}}
  frame={'id':'AZ1002MASTER','header':'header','screens':{'header':{'fields':[field]}},'panels':[]}
  with patch('erp.menu_permissions.state',return_value=({},{})),patch.object(t,'create',return_value={'id':'temp','properties':{},'version':0}),patch.object(t,'write') as write,patch('erp.schema_defaults.preview_type',return_value='VARCHAR(40)'):
   values,states,refs=t.evaluate_fields(frame,{}, {field['key']:'forged'}, {},set(),{}, {})
   self.assertEqual(values[field['key']],'VARCHAR(40)');self.assertFalse(states['control']['enabled']);self.assertEqual(write.call_args.args[2]['sqlType']['data'],'VARCHAR(40)')
