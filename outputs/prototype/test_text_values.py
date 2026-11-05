"""Trim authored text at shared writer boundaries, without changing key codecs."""
import json,unittest,uuid
from unittest.mock import patch,MagicMock
from erp import controls,beans,native,sql_storage,text_values as text
from erp.db import connect,query

class TextValueTests(unittest.TestCase):
 def test_unicode_edges_and_interior_formatting(self):
  self.assertEqual(text.clean('\u2003\t  Customer  name\tpart\nnext line \t\n'),'Customer  name\tpart\nnext line')
  self.assertEqual(text.sql_value('  value  ','VARCHAR(40)'),'value')
  for typ in ['json','varbinary(40)','decimal(9,2)']:
   self.assertEqual(text.sql_value('  value  ',typ),'  value  ')
 def test_trim_precedes_text_length_validation_and_passwords_remain_exact(self):
  field={'key':'AA1001A001','label':'Name','maxLength':3,'ui':{'kind':'text'}}
  self.assertEqual(controls.validate(field,' \tabc\t '),'abc')
  with self.assertRaises(ValueError):controls.validate(field,' abcd ')
  self.assertEqual(controls.validate({**field,'maxLength':30,'sensitive':True},' password '),' password ')
 def test_native_width_nullable_and_notes(self):
  column={'sqlType':'varchar(3)','nullable':True,'label':'Name'}
  self.assertEqual(native.coerce('\tabc  ',column),'abc')
  self.assertIsNone(native.coerce(' \t ',{**column,'blankIsNull':True}))
  self.assertEqual(native.coerce(' \n A\n\tB\n ',{**column,'sqlType':'text'}),'A\n\tB')
 def test_bean_notes_trim_and_packed_keys_keep_geometry(self):
  field={'key':'AA1001MD01','label':'Notes','binding':{'kind':'native','column':'notes'},'ui':{'kind':'textarea'}}
  self.assertEqual(beans.normalize(field,' \t first\n  second\t '),'first\n  second')
  plan={'keys':['C000','C001'],'fields':{c:{'binding':{'start':start,'length':width},'label':c} for c,start,width in [('C000',0,2),('C001',2,4)]}}
  self.assertEqual(beans.pack_key(plan,{'C000':'A','C001':'B'}),'A B   ')
 def test_metadata_writer_trims_named_columns_and_baselines_but_keeps_identity(self):
  spec={'table':'ZZ9998','sqlName':'trim_fixture','converted':[],'fields':{
   'C000':{'column':'code','binding':{'kind':'key','start':0,'length':4},'sqlType':'varchar(4)'},
   'A001':{'column':'name','binding':{'kind':'strings','index':1},'sqlType':'varchar(10)'},
   'MD01':{'column':'notes','binding':{'kind':'native','column':'notes'},'sqlType':'text'}}}
  record={'key_text':'A   ','strings':['A   ',' \t Name \t '],'numbers':[],'native':{'notes':' \n First\n\tSecond \t '},'description':' Name  '}
  cursor=MagicMock();cursor.fetchone.return_value=None
  with patch.object(sql_storage,'definition',return_value=spec),patch('erp.row_writer.persist') as persist:
   sql_storage.put(cursor,1,record)
  values=persist.call_args.args[2]
  self.assertEqual(values['code'],'A');self.assertEqual(values['name'],'Name');self.assertEqual(values['notes'],'First\n\tSecond')
  self.assertEqual(json.loads(values['_bdk_strings'])[1],'Name');self.assertEqual(values['_bdk_description'],'Name')
  self.assertEqual(values['__legacy_key'],'A   ');self.assertEqual(values['_legacy_key'],'A   ')

class NativeTextDatabaseTests(unittest.TestCase):
 def test_real_native_save_does_not_pad_and_preserves_old_identities(self):
  sql='test_text_'+uuid.uuid4().hex[:12];table='ZZ9997';user={'username':'TEXT_TEST','studio':True}
  def column(code,name,typ,nullable=True,**kw):return {'code':code,'name':name,'sqlType':typ,'nullable':nullable,'label':name,**kw}
  spec={'table':table,'sqlName':sql,'role':'application','access':{'read':'studio','write':'studio'},'token':'fixture','allowCreate':True,'allowDelete':True,'primaryKey':['C000'],'columns':[
   column('C000','id','varchar(12)',False),column('A001','name','varchar(3)'),column('MD01','notes','text'),column('A002','payload','json'),column('A003','bytes','varbinary(30)'),column('A004','optional','varchar(5)',blankIsNull=True)]}
  epoch=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']
  try:
   with connect() as db,db.cursor() as q:q.execute('CREATE TABLE '+native.ident(sql)+' (id varchar(12) PRIMARY KEY,name varchar(3),notes text,payload json,bytes varbinary(30),optional varchar(5))')
   with patch.object(native,'definition',return_value=spec),patch.object(native,'invalidate'),patch('erp.dictionary_schema.require_current'),patch('erp.dictionary_schema.REVISION',epoch):
    values={'C000':' \tnew\t ','A001':' \tabc\t ','MD01':' \n First\n\tSecond \t ','A002':'{"value":"  keep  "}','A003':b' \t raw \t ','A004':' \t '}
    saved=native.save(table,'',values,None,'fixture',user);self.assertEqual(saved['key'],'new')
    row=query('SELECT *,OCTET_LENGTH(name) nameBytes FROM '+native.ident(sql)+' WHERE id=%s',['new'])[0]
    self.assertEqual(row['nameBytes'],3);self.assertEqual(row['name'],'abc');self.assertEqual(row['notes'],'First\n\tSecond');self.assertEqual(json.loads(row['payload'])['value'],'  keep  ');self.assertEqual(row['bytes'],b' \t raw \t ');self.assertIsNone(row['optional'])
    with connect() as db,db.cursor() as q:q.execute('INSERT INTO '+native.ident(sql)+'(id,name) VALUES(%s,%s)',[' old ','abc'])
    old=native.get(table,' old ',user)
    native.save(table,' old ',{'C000':' old ','A001':' xy '},old['version'],'fixture',user)
    self.assertEqual(query('SELECT id,name FROM '+native.ident(sql)+' WHERE id=%s',[' old '])[0],{'id':' old ','name':'xy'})
    native.save(table,' old ',{},native.get(table,' old ',user)['version'],'fixture',user,'delete')
    self.assertFalse(query('SELECT id FROM '+native.ident(sql)+' WHERE id=%s',[' old ']))
  finally:
   with connect() as db,db.cursor() as q:q.execute('DROP TABLE IF EXISTS '+native.ident(sql))

if __name__=='__main__':unittest.main(verbosity=2)
