"""Active type flags, numbering, defaults and duplicate-safe field creation."""
import unittest
from concurrent.futures import ThreadPoolExecutor
from erp import metadata as m,native,schema_authoring,add_field as add
from erp.db import connect,query
from erp.interpretation import field_record
from register_native import Registrar
TABLE='AZ1797'
class AddFieldTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  if m.records('AZ1001',keys=[TABLE]):raise RuntimeError('Add Field fixture exists; refusing to overwrite.')
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1001','AZ1002']);row=reg.record('AZ1001',TABLE);row['strings'][0]=TABLE;row['strings'][1]='Add field fixture';row['strings'][3]='_addFieldFixture1797';reg.put('AZ1001',row)
   for code in ['A001','A005','N003']:
    row=field_record(TABLE,code,'existing'+code,'Existing '+code,40,'VARCHAR' if code.startswith('A') else 'NUMBER',flag=False);row['strings'][2]='C0' if code.startswith('A') else 'N0';reg.put('AZ1002',row)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 @classmethod
 def tearDownClass(cls):
  with connect() as db,db.cursor() as q:q.execute('DELETE FROM azField WHERE moduleId=%s AND tableId=%s',[TABLE[:2],TABLE[2:]]);q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[TABLE]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def test_type_flags_match_active_usage_including_c5_dates_and_bool(self):
  for code,prefix in [('C0','A'),('C5','A'),('CT','A'),('B0','N'),('J0','N'),('J2','N'),('N2','N')]:self.assertEqual(add.field_type(code)['prefix'],prefix)
  self.assertEqual(add.field_type('B0')['sqlType'],'BOOLEAN')
 def test_numbering_defaults_duplicate_and_parallel_saves(self):
  a=add.create(TABLE,'Shipping reference',80,'C0')['field'];self.assertEqual((a['id'],a['sqlName'],a['sqlType'],a['isJava']),('A006','shippingReference','varchar(80)',True))
  n=add.create(TABLE,'Planned quantity',9,'N2')['field'];self.assertEqual((n['id'],n['precision'],n['sqlType']),('N004',4,'decimal(10,4)'))
  before=len(m.records('AZ1002',prefix=TABLE))
  for desc in [' Shipping   Reference ','SHIPPING REFERENCE','Shipping-reference']:
   with self.assertRaisesRegex(ValueError,'already has'):add.create(TABLE,desc,80,'C0')
  self.assertEqual(len(m.records('AZ1002',prefix=TABLE)),before)
  for length in [0,-1,1.5,True,'5']:
   with self.assertRaises(ValueError):add.create(TABLE,'Invalid length',length,'C0')
  boolean=add.create(TABLE,'Enabled flag',1,'B0')['field'];self.assertEqual((boolean['id'],boolean['sqlType'],boolean['control']),('N005','tinyint(1)','CHECKB'))
  date=add.create(TABLE,'Promise date',7,'J0')['field'];self.assertEqual((date['id'],date['sqlType']),('N006','date'))
  with ThreadPoolExecutor(max_workers=2) as pool:results=list(pool.map(lambda desc:add.create(TABLE,desc,30,'C0')['field']['id'],['Parallel alpha','Parallel beta']))
  self.assertEqual(set(results),{'A007','A008'})
  records=m.records('AZ1002',prefix=TABLE)
  for r in records:
   if r['key_text'][6:] in ['A006','N004','N005','N006','A007','A008']:self.assertEqual(int(r['numbers'][14]),1);self.assertTrue(r['strings'][16].strip());self.assertTrue(r['strings'][29].strip())
 def test_number_range_and_missing_type(self):
  existing=[field_record(TABLE,'A999','lastField','Last field',10,'VARCHAR',flag=False)]
  with self.assertRaisesRegex(ValueError,'range is full'):add.proposal(TABLE,'Another field',10,'C0',existing)
  with self.assertRaises(ValueError):add.field_type('!')
  with self.assertRaises(ValueError):add.field_type('ZZ')
  _,info=add.proposal(TABLE,'Class',20,'C0',[]);self.assertEqual(info['sqlName'],'fieldClass')
 def test_c5_character_display_and_filter_kind_preserve_leading_zeroes(self):
  from erp.column_appearance import cell_spec
  from erp.browser_query import kind
  row=field_record(TABLE,'A010','referenceCode','Reference code',6,'VARCHAR',flag=False);row['strings'][2]='C5'
  self.assertEqual(cell_spec(row,{'precision':0,'mask':''})['kind'],'text');self.assertEqual(kind(row),'text')
  row['strings'][16]='BIGINT';self.assertEqual(cell_spec(row,{'precision':0,'mask':''})['kind'],'integer');self.assertEqual(kind(row),'number')
 def test_catalog_today_default_is_portable_without_changing_metadata(self):
  import datetime
  from erp.expressions import default_value
  self.assertEqual(default_value({'dictionary':'@TODAY'},{},{},{'now':datetime.datetime(2026,11,3)}),'2026-11-03')
 def test_type_specific_dimensions_and_explicit_precision(self):
  for code in ['J0','J2','B0','CT','I0']:
   info=add.field_type(code);self.assertFalse(info['requiresLength']);self.assertFalse(info['requiresPrecision'])
   row,field=add.proposal(TABLE,'Dimensionless '+code,None,code,[],precision=99)
   self.assertEqual(field['precision'],0);self.assertTrue(field['isJava']);self.assertGreater(field['length'],0)
  self.assertEqual(add.proposal(TABLE,'Promise date',None,'J0',[])[1]['sqlType'],'date')
  self.assertEqual(add.proposal(TABLE,'Notes',None,'CT',[])[1]['sqlType'],'text')
  self.assertEqual(add.proposal(TABLE,'Boolean',None,'B0',[])[1]['sqlType'],'tinyint(1)')
  self.assertTrue(add.field_type('C0')['requiresLength']);self.assertFalse(add.field_type('C0')['requiresPrecision'])
  self.assertTrue(add.field_type('N2')['requiresPrecision'])
  for precision in [0,2]:
   row,field=add.proposal(TABLE,'Quantity '+str(precision),8,'N2',[],precision)
   self.assertEqual(field['sqlType'],'decimal(9,'+str(precision)+')');self.assertEqual(int(row['numbers'][5]),precision)
  for precision in [-1,10,31,True,'2']:
   with self.assertRaises(ValueError):add.proposal(TABLE,'Invalid scale',8,'N2',[],precision)
  with self.assertRaises(ValueError):add.proposal(TABLE,'Too many digits',65,'N2',[],2)
  with self.assertRaises(ValueError):add.proposal(TABLE,'Missing width',None,'C0',[])
if __name__=='__main__':unittest.main()
