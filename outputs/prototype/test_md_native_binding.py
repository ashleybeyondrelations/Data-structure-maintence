"""App-only MD fields on record adapters write native columns, never legacy slots."""
import hashlib,json,unittest
from unittest.mock import patch
from erp import beans,sql_storage,metadata as m,dictionary_schema as ds,native
from erp.db import connect,query
from erp.interpretation import field_record
SQL='_test_md_record_binding';SOURCE=999999
class MdNativeBindingTests(unittest.TestCase):
 def test_real_sql_notes_write_read_version_and_legacy_snapshot_preservation(self):
  if query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise RuntimeError('MD binding fixture exists; refusing to overwrite.')
  raw=[field_record('ZZ9999',code,name,name,width,kind,key_width=width if code=='C000' else 0,flag=False) for code,name,width,kind in [('C000','code',12,'VARCHAR'),('A001','description',90,'VARCHAR'),('MD01','notes',90,'TEXT')]]
  fields={}
  for row in raw:
   code=row['key_text'][6:];binding={'kind':'key','start':0,'length':12} if code=='C000' else {'kind':'strings','index':1} if code=='A001' else {'kind':'native','column':'notes'}
   fields[code]={'key':row['key_text'],'binding':binding,'dictionary':row,'label':code,'name':row['strings'][3],'ui':{'kind':'textarea' if code=='MD01' else 'text'},'maxLength':0 if code=='MD01' else 90,'sensitive':False,'keyPolicy':None}
  spec={'source':SOURCE,'table':'ZZ9999','sqlName':SQL,'fields':{c:{'column':f['name'],'binding':f['binding'],'sqlType':'text' if c=='MD01' else 'varchar(90)'} for c,f in fields.items()},'converted':[],'sqlLifecycleInstalled':True,'schemaToken':'fixture'}
  plan={'table':'ZZ9999','sqlName':SQL,'source':{'id':SOURCE,'metadata_file':False},'fields':fields,'keys':['C000'],'auto':None,'migration':None,'schema':{}}
  key='MD-EXAMPLE';digest=hashlib.sha256(key.encode()).digest();original_strings=[key,'Original description','Reserved old slot']
  try:
   with connect() as db,db.cursor() as q:
    q.execute('CREATE TABLE '+native.ident(SQL)+' (__legacy_hash binary(32) PRIMARY KEY,__legacy_key varchar(12),code varchar(12),description varchar(90),notes TEXT,_bdk_strings JSON,_bdk_numbers JSON,_bdk_converted JSON,_bdk_description varchar(512),_bdk_interpreted tinyint DEFAULT 0,_legacy_key varchar(12),_legacy_key_hex TEXT)')
    q.execute('INSERT INTO '+native.ident(SQL)+'(__legacy_hash,__legacy_key,code,description,notes,_bdk_strings,_bdk_numbers,_bdk_converted,_bdk_description) VALUES(%s,%s,%s,%s,%s,%s,%s,%s,%s)',[digest,key,key,'Original description','Before',json.dumps(original_strings),'[]','{}','Original description'])
   with patch.object(sql_storage,'definition',return_value=spec),patch.object(ds,'refresh'),patch.object(ds,'require_current'):
    before=beans.read(plan,key);self.assertEqual(beans.value(before,fields['MD01']),'Before');version=beans.version(before)
    from erp.add_field import ensure_available_slot
    with patch.object(ds,'definition',return_value={'adapter':'record','sqlName':SQL}):
     with self.assertRaisesRegex(ValueError,'undeclared record data'):ensure_available_slot('ZZ9999','A002')
     ensure_available_slot('ZZ9999','N002')
    with connect() as db,db.cursor() as q:
     beans.write(plan,key,{'MD01':'  Notes keep whitespace\nand lines.  '},version,q)
     after=beans.read(plan,key,q);self.assertEqual(beans.value(after,fields['MD01']),'  Notes keep whitespace\nand lines.  ');self.assertNotEqual(version,beans.version(after))
     with self.assertRaises(native.Conflict):beans.write(plan,key,{'MD01':'stale write'},version,q)
    physical=query('SELECT notes,_bdk_strings,_bdk_numbers FROM '+native.ident(SQL))[0];self.assertEqual(physical['notes'],'  Notes keep whitespace\nand lines.  ');self.assertEqual(json.loads(physical['_bdk_strings']),original_strings);self.assertEqual(json.loads(physical['_bdk_numbers']),[])
    from erp import query_adapters
    context={'tables':{SQL:['ZZ9999']},'fields':{'ZZ9999':raw},'sources':{'ZZ9999':{'id':SOURCE}}}
    adapter=query_adapters.Query('ZZ9999',context)
    with patch.object(m,'slot',side_effect=lambda key,d:fields[key[6:]]['binding']):expression=adapter.field('notes')
    with patch.object(m,'slot',return_value={'kind':'native','column':'description'}):
     with self.assertRaises(query_adapters.Unsupported):adapter.field('description')
    self.assertEqual(query('SELECT COUNT(*) n FROM '+adapter.from_sql()+' WHERE '+expression+' LIKE %s',['%keep whitespace%'])[0]['n'],1)
    with connect() as db,db.cursor() as q:q.execute('UPDATE '+native.ident(SQL)+' SET notes=NULL')
    self.assertEqual(query('SELECT COUNT(*) n FROM '+adapter.from_sql()+' WHERE '+expression+' IS NULL')[0]['n'],1)
  finally:
   with connect() as db,db.cursor() as q:q.execute('DROP TABLE IF EXISTS '+native.ident(SQL))
   sql_storage.invalidate()
if __name__=='__main__':unittest.main()
