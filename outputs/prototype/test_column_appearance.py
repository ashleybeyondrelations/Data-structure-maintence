import unittest
from unittest.mock import patch
from erp import column_appearance as c,record_preview as p,native,metadata as m
from test_query_adapters import row,field
class ColumnAppearanceTests(unittest.TestCase):
 def test_lookup_visibility_matches_java_width_zero_not_legacy_hide_flag(self):
  r=row('AA9001MASTER001000');r['numbers'][4]='12';r['numbers'][22]='1'
  self.assertTrue(c.presentation(r,'AZ1303')['visible']);r['numbers'][4]='0';self.assertFalse(c.presentation(r,'AZ1303')['visible'])
 def test_browser_auto_width_retains_the_stored_zero(self):
  r=row('AA9001MASTER001000');r['numbers'][3]='18';a=c.presentation(r,'AZ1318');self.assertEqual(a['width'],0);self.assertEqual(a['displayWidth'],18)
 def test_browser_visibility_and_alignment_use_browser_metadata(self):
  r=row('AA9001MASTER001000');r['numbers'][17]='24';r['numbers'][24]='1';r['numbers'][68]='1'
  a=c.presentation(r,'AZ1318');self.assertEqual(a['width'],24);self.assertEqual(a['align'],'right');self.assertFalse(a['visible'])
 def test_browser_and_lookup_catalogs_are_independent(self):
  d=field('AA9001C000','siteId');browser=row('AA9001MASTER001000');browser['strings'][2:5]=['AA','9001','C000'];browser['numbers'][17]='22';lookup=row(browser['key_text']);lookup['strings'][2]='C000';lookup['numbers'][4]='15'
  def records(table,**kwargs):return [d] if table=='AZ1002' else [lookup] if table=='AZ1303' else []
  with patch.object(native,'definition',return_value=None),patch.object(m,'records',side_effect=records),patch('erp.browser_columns.validated',return_value=([browser],{d['key_text']:d},[])):
   a,source,_=c.catalog('AA9001','AA9001MASTER');b,lookup_source,_=c.catalog('AA9001','AA9001MASTER','lookup')
  self.assertEqual(source,'AZ1318');self.assertEqual(lookup_source,'AZ1303');self.assertEqual(a[0]['appearance']['width'],22);self.assertEqual(b[0]['appearance']['width'],15)
 def test_invalid_settings_and_unauthorized_writes_are_rejected(self):
  good={'width':10,'precision':2,'align':'left','visible':True,'wrap':False,'mask':'0.00'}
  for change in [{'width':True},{'width':201},{'align':'SQL'},{'mask':'x\n'},{'precision':31}]:
   with self.subTest(change=change),self.assertRaises(ValueError):c.validate({**good,**change})
  with self.assertRaises(PermissionError):c.save('AA9001','AA9001MASTER','browser',[],{'studio':False})
 def test_foreign_column_id_cannot_be_edited(self):
  with patch.object(c,'catalog',return_value=([], 'AZ1318',0)),self.assertRaises(ValueError):c.save('AA9001','AA9001MASTER','browser',[{'id':'HR7020MASTER001000'}],{'studio':True})
class SqlMaskedFieldTests(unittest.TestCase):
 def test_preview_schema_excludes_fields_masked_by_edit_metadata(self):
  from erp import browser_query
  header=row('AA9001');normal=field('AA9001A001','name');masked=field('AA9001A002','mailPass')
  def records(table,**kwargs):return [header] if table=='AZ1001' else [normal,masked]
  with patch.object(m,'records',side_effect=records),patch.object(m,'source',return_value={'id':1}),patch.object(m,'masked_fields',return_value={masked['key_text']}),patch.object(native,'definition',return_value=None):
   schema=browser_query.Schema({'studio':True});self.assertIn(normal['key_text'],schema.table('AA9001')['fields']);self.assertNotIn(masked['key_text'],schema.table('AA9001')['fields'])
class RecordPreviewTests(unittest.TestCase):
 def test_form_preview_target_is_taken_from_sql_field_metadata(self):
  f={'id':'AA9001TAB010001600','key':'AA9001A002','table':'AA9001','keyParts':[],'lookup':{'table':'MF4000'}};frame={'screens':{'tab':{'fields':[f]}}};schema=type('Schema',(),{'table':lambda self,t:{'spec':None,'definitions':{'MF4000C000':{}}}})()
  with patch.object(p.nav,'require_screen'),patch.object(p.nav,'require_table'),patch.object(p.frames,'definition',return_value=frame),patch.object(p,'related',return_value={'key_text':'MASTER'}) as related:
   target,record=p.form_lookup(schema,{}, {'screen':'AA9001MASTER','field':f['id'],'table':'HR7020','values':{'AA9001A002':'MASTER'}})
  self.assertEqual(target,'MF4000');self.assertEqual(related.call_args.args[1:],(target,['MF4000C000'],['MASTER']))
 def test_preview_rejects_fields_without_a_declared_lookup(self):
  with patch.object(p.nav,'require_screen'),patch.object(p.frames,'definition',return_value={'screens':{'s':{'fields':[]}}}),self.assertRaises(PermissionError):p.form_lookup(None,{}, {'screen':'AA9001MASTER','field':'fake'})
 def test_production_record_preview_cannot_escape_production_scope(self):
  route={'kind':'browser','table':'MF4050','productionKey':'test'}
  with patch.object(p.nav,'graph',return_value={'routes':{'test':route}}),patch.object(p.production,'require_members',side_effect=PermissionError('out of scope')),patch.object(p,'row') as read,self.assertRaises(PermissionError):p.preview({}, {'origin':{'route':'test','key':'forged'}})
  read.assert_not_called()
 def test_embedded_preview_preserves_parent_scope(self):
  with patch.object(p.nav,'require_screen'),patch.object(p.frames,'definition',return_value={}),patch.object(p.embedded,'prepare',return_value={}),patch.object(p.embedded,'member',side_effect=PermissionError('outside parent')),patch.object(p,'row') as read,self.assertRaises(PermissionError):p.preview({}, {'origin':{'screen':'AA9001MASTER','object':'scroll','recordKey':'forged'}})
  read.assert_not_called()
if __name__=='__main__':unittest.main()
