import unittest
from unittest.mock import patch
from erp import column_appearance as c,metadata as m,native
from test_query_adapters import row,field
class VisualColumnTests(unittest.TestCase):
 def test_order_uses_existing_data_column_metadata(self):
  d1=field('AA9001C000','siteId');d2=field('AA9001A001','description');one=row('AA9001MASTER000100');two=row('AA9001MASTER000200')
  for r,code,order in [(one,'C000',2),(two,'A001',1)]:r['strings'][2:5]=['AA','9001',code];r['numbers'][1]=str(order);r['numbers'][17]='12'
  with patch.object(native,'definition',return_value=None),patch.object(m,'records',side_effect=lambda table,**kw:[d1,d2] if table=='AZ1002' else []),patch.object(m,'masked_fields',return_value=set()),patch('erp.browser_columns.validated',return_value=([one,two],{},[])):
   columns,_,_=c.catalog('AA9001','AA9001MASTER');self.assertEqual([x['key'] for x in columns],['AA9001A001','AA9001C000'])
 def test_caption_is_validated_as_metadata_not_executable_markup(self):
  a={'width':12,'precision':0,'align':'left','visible':True,'wrap':False,'mask':'','label':'<sample>'};self.assertEqual(c.validate(a)['label'],'<sample>')
  for value in ['',None,'x'*91]:
   with self.assertRaises(ValueError):c.validate({**a,'label':value})
 def test_reorder_cannot_omit_unknown_or_duplicate_column_id(self):
  column={'id':'one','appearance':{'visible':True},'revision':'token'}
  with patch.object(c,'catalog',return_value=([column],'AZ1318',0)),patch.object(c,'settings',return_value={'availableFields':[]}):
   for order in [[],['other'],['one','one']]:
    with self.assertRaises(ValueError):c.save('AA9001','AA9001MASTER','browser',[],{'studio':True},order=order)
 def test_snapshot_rejects_a_column_added_since_open(self):
  with patch.object(c,'catalog',return_value=([{'id':'one','revision':'new'}],'AZ1318',0)),self.assertRaises(native.Conflict):c.save('AA9001','AA9001MASTER','browser',[],{'studio':True},order=['one'],revisions={'one':'old'})

 def test_short_and_underscore_ids_keep_exact_column_ownership(self):
  from erp.browser_columns import owned
  owner='AA9001A_B';good=row(owner.ljust(12)+'000100');sibling=row('AA9001AXB'.ljust(12)+'000100')
  with patch.object(m,'records',return_value=[good,sibling]):self.assertEqual([r['key_text'] for r in owned('AZ1318',owner)],[good['key_text']])
