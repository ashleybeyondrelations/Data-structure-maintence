import unittest
from erp import controls as c
class ControlTests(unittest.TestCase):
 def test_lookup_components_preserve_parent_and_selected_field(self):
  from erp.metadata import lookup_components
  target=[{'key_text':'AA9316C000'},{'key_text':'AA9316C001'}]
  self.assertEqual(lookup_components('AR2011','A009',['A008'],target),[{'sourceKey':'AR2011A008','targetField':'C000'},{'sourceKey':'AR2011A009','targetField':'C001'}])
  self.assertIsNone(lookup_components('AR2011','A009',[],target))
 def record(self,strings=None,numbers=None,key='AA9001N001'):
  s=['']*70;n=[0]*80
  for i,v in (strings or {}).items():s[i]=v
  for i,v in (numbers or {}).items():n[i]=v
  return {'key_text':key,'strings':s,'numbers':n}
 def field(self,kind,**options):return {'key':'AA9001N001','label':'Amount','maxLength':60,'ui':{'kind':kind,'scale':2,**options}}
 def test_numeric_metadata_precedence(self):
  spec=c.definition(self.record({30:'INPUTN',67:'f$%,.4f'}),self.record({2:'M2',35:'f%,.2f'}),self.record(numbers={5:2,7:8}))
  self.assertEqual(spec['scale'],4);self.assertEqual(spec['currency'],'$');self.assertEqual(spec['maxDigits'],8)
 def test_decimal_exactness_and_rejection(self):
  f=self.field('decimal',maxDigits=30)
  self.assertEqual(c.validate(f,'9007199254740993.25'),'9007199254740993.25')
  for v in ['1.234','NaN','Infinity','1e3','1,234',True]:
   with self.assertRaises(ValueError,msg=str(v)):c.validate(f,v)
 def test_unsigned_integer_and_no_padding(self):
  f=self.field('integer',unsigned=True,maxDigits=4)
  self.assertEqual(c.validate(f,'12'),'12')
  for v in ['-1','1.5','12345']:
   with self.assertRaises(ValueError):c.validate(f,v)
 def test_julian_date_and_iso_timestamp(self):
  self.assertEqual(c.date_display('2440588',{'kind':'date'})['value'],'1970-01-01')
  self.assertEqual(c.date_display('2451604',{'kind':'date'})['value'],'2000-02-29')
  self.assertEqual(c.date_display('2026-10-31 15:24:12.123456',{'kind':'datetime'})['value'],'2026-10-31T15:24:12.123456')
  for v in ['0','-1',None,'']:self.assertEqual(c.date_display(v,{'kind':'date'})['value'],'')
  self.assertEqual(c.date_display('2451604.123',{'kind':'datetime'})['encoding'],'raw')
 def test_invalid_calendar_values(self):
  for v in ['2026-02-30','2026-13-01','bad','NaN']:
   with self.assertRaises(ValueError):c.validate(self.field('date'),v)
 def test_radios_use_dictionary_group_and_default(self):
  spec=c.definition(self.record({30:'RADIOB'}),self.record({2:'B1',34:'KIND'}),{},self.record({2:'N001'}))
  self.assertEqual(spec['radioGroup'],'AA9001:KIND');self.assertEqual(spec['radioDefault'],'AA9001N001')
 def test_static_action_and_unknown_controls_are_not_inputs(self):
  for kind in ['static','action','unsupported']:
   with self.assertRaises(ValueError):c.validate(self.field(kind),'new')
 def test_case_and_text_length(self):
  self.assertEqual(c.validate(self.field('text',case='upper'),'abc'),'ABC')
  with self.assertRaises(ValueError):c.validate({**self.field('text'),'maxLength':2},'abc')

 def test_radio_group_exclusivity_is_enforced_without_client_touched_flags(self):
  a=self.field('radio',radioGroup='AA9001:KIND');b={**a,'key':'AA9001N002'}
  with self.assertRaises(ValueError):c.validate_groups([a,b],{a['key']:True,b['key']:True},{a['key']})
  c.validate_groups([a,b],{a['key']:False,b['key']:True},{b['key']})
 def test_textarea_uses_rows_not_string_display_width_as_maximum(self):
  self.assertEqual(c.validate({**self.field('textarea'),'maxLength':2},'paragraph\n'*20),'\n'.join(['paragraph']*20))

 def test_explicit_list_or_static_control_takes_precedence_over_c5_text_storage(self):
  dictionary=self.record({2:'C5',29:'INPUTE'},key='AA9001C000')
  for control,kind in [('LISTBN','list'),('STATIC','static'),('ACTION','action')]:
   self.assertEqual(c.definition(self.record({30:control}),dictionary,{})['kind'],kind)
  self.assertEqual(c.definition(self.record(),dictionary,{})['kind'],'integer')

class NativeSqlControlTests(unittest.TestCase):
 def test_sql_decimal_precision_applies_to_edit_controls(self):
  from unittest.mock import patch
  from erp import native,metadata as m
  column={'field':'ZZ9999N001','code':'N001','name':'quantity','sqlType':'decimal(12,2)','nullable':False,'readOnly':False}
  spec={'table':'ZZ9999','columns':[column],'primaryKey':[],'token':'test','access':{}}
  f={'key':column['field'],'ui':{'kind':'decimal','scale':0},'sensitive':False}
  dictionary={'strings':['']*70};dictionary['strings'][34]='Details'
  with patch.object(native,'definition',return_value=spec),patch.object(m,'records',return_value=[dictionary]):native.decorate_model({'table':'ZZ9999','fields':[f]})
  self.assertEqual(c.validate(f,'2.50'),'2.50')
  self.assertEqual(f['ui']['maxDigits'],10)
  with self.assertRaises(ValueError):c.validate(f,'2.501')
