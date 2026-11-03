import unittest
from unittest.mock import patch
from erp import schema_defaults as d
from erp.backend_calls import RecordObject
class SchemaAuthoringTests(unittest.TestCase):
 def obj(self,**values):return RecordObject({'moduleId':'AZ','tableId':'1794','fieldId':'A001','fieldDesc':'Item description','fieldTypeId':'C0','sqlName':'','sQLDataType':'','maximumLength':0,'dataPrecision':0,'sqlTypeOverride':False,**values},True)
 def defaults(self,obj,state=None):
  with patch.object(d,'type_default',side_effect=lambda t:{'C0':'VARCHAR','CT':'TEXT','N2':'NUMBER'}[t]),patch.object(d.m,'records',return_value=[]):return d.defaults_for_field(obj,state)
 def test_new_defaults_and_explicit_values_are_preserved(self):
  obj=self.obj();self.defaults(obj);self.assertEqual(obj['sqlName'],'itemDescription');self.assertEqual(obj['sQLDataType'],'VARCHAR');self.assertEqual(obj['maximumLength'],40);self.assertTrue(obj['deriveSqlDefault']);self.assertTrue(obj['isJava'])
  obj=self.obj(sqlName='manual',maximumLength=80,sQLDataType='CHAR',sqlTypeOverride=True);self.defaults(obj);self.assertEqual((obj['sqlName'],obj['maximumLength'],obj['sQLDataType']),('manual',80,'CHAR'))
 def test_semantic_type_changes_keep_an_inferred_type_synchronized(self):
  obj=self.obj();state={};self.defaults(obj,state);obj['fieldTypeId']='CT';self.defaults(obj,state);self.assertEqual(obj['sQLDataType'],'TEXT')
  obj.update(fieldTypeId='N2',sqlTypeOverride=True,sQLDataType='BIGINT');self.defaults(obj,state);self.assertEqual(obj['sQLDataType'],'BIGINT')
 def test_key_width_and_position_default_but_explicit_width_survives(self):
  obj=self.obj(fieldId='C000',maximumLength=12);self.defaults(obj);self.assertEqual((obj['fieldLength'],obj['beginSubstring'],obj['sqlRequired']),(12,1,True))
  obj=self.obj(fieldId='C000',maximumLength=12,fieldLength=9,beginSubstring=3);self.defaults(obj);self.assertEqual((obj['fieldLength'],obj['beginSubstring']),(9,3))
 def test_existing_flags_and_sql_name_do_not_change_on_open(self):
  obj=self.obj(sqlName='existing',isJava=False,deriveSqlDefault=False,maximumLength=80);obj.is_new=False;self.defaults(obj);self.assertEqual(obj['sqlName'],'existing');self.assertFalse(obj['isJava']);self.assertFalse(obj['deriveSqlDefault'])
 def test_literal_defaults_and_expression_boundary(self):
  for typ,value,wanted in [('varchar(40)',"O'Brien",{'kind':'literal','value':"O'Brien"}),('decimal(10,2)','2.5',{'kind':'literal','value':'2.5'}),('text','text',{'kind':'null'}),('int','',{'kind':'literal','value':'0'}),('varchar(40)','call("X")',{'kind':'null'})]:self.assertEqual(d.column_default({'fieldKey':'AZ1794A001','defaultValue':value},typ),wanted)
  with self.assertRaises(ValueError):d.column_default({'fieldKey':'AZ1794N001','defaultValue':'1.5'},'int')
 def test_shared_decimal_convention(self):
  obj=self.obj(fieldId='N001',fieldTypeId='N2',sQLDataType='NUMBER',maximumLength=9,dataPrecision=2,sqlName='quantity');self.assertEqual(d.validate_field(obj),'decimal(10,2)')
 def test_catalog_precision_is_inferred_and_explicit_zero_survives(self):
  row={'numbers':['0']*10};row['numbers'][2]='16';row['numbers'][5]='4'
  obj=self.obj(fieldTypeId='N2',fieldId='N001');state={}
  with patch.object(d,'type_default',return_value='NUMBER'),patch.object(d.m,'records',return_value=[row]):
   d.defaults_for_field(obj,state);self.assertEqual(obj['dataPrecision'],4)
   obj['dataPrecision']=0;d.defaults_for_field(obj,state);self.assertEqual(obj['dataPrecision'],0)
   obj.is_new=False;d.defaults_for_field(obj,{});self.assertEqual(obj['dataPrecision'],0)
 def test_ct_conflict_and_reserved_full_key_rejected(self):
  for values in [dict(fieldTypeId='CT',sQLDataType='VARCHAR',maximumLength=80),dict(fieldId='A000',sQLDataType='VARCHAR',maximumLength=80)]:
   with self.assertRaises(ValueError):d.validate_field(self.obj(sqlName='test',**values))
if __name__=='__main__':unittest.main()

class SchemaBoundaryTests(unittest.TestCase):
 def test_numeric_default_semantics_are_exact(self):
  from erp.dictionary_schema import canonical_default as value
  self.assertEqual(value('decimal(10,2)','5.00','literal'),value('decimal(10,2)','5','literal'))
  self.assertNotEqual(value('varchar(40)','005','literal'),value('varchar(40)','5','literal'))
  self.assertNotEqual(value('decimal(65,0)','1234567890123456789012345678901','literal'),value('decimal(65,0)','1234567890123456789012345678902','literal'))
 def test_backend_hook_is_not_processed_as_an_unported_java_hook(self):
  from erp import lifecycle as l,backend_calls as calls
  row={'strings':['']*82};row['strings'][79]='SCHEMA:TABLE_VALIDATE';row['strings'][27]='call("SCHEMA:TABLE_VALIDATE", azTable)'
  frame={'id':'SCHEMA_BOUNDARY','screens':{'HEADER':{'table':'AZ1001'}}}
  with patch.object(l,'CACHE',{}),patch.object(l.m,'epoch',return_value='fixture'),patch.object(l.m,'records',return_value=[row]),patch.object(calls,'registered',return_value=True):self.assertEqual(l.definition(frame)['unsupported'],[])
  row['strings'][79]='UNPORTED_JAVA';row['strings'][27]='AZ1001'
  with patch.object(l,'CACHE',{}),patch.object(l.m,'epoch',return_value='fixture'),patch.object(l.m,'records',return_value=[row]),patch.object(calls,'registered',return_value=False):self.assertEqual(len(l.definition(frame)['unsupported']),1)
