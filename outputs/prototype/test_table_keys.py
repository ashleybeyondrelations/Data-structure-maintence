"""Setup keys creates metadata atomically, preserves existing fields and uses native MD binding."""
import copy,unittest
from erp import metadata as m,native,dictionary_schema as ds,table_keys as keys,sql_storage,schema_authoring
from erp.db import connect,query
from register_native import Registrar
from erp.interpretation import field_record
PARENT='AZ1797';CHILD='AZ1798'
class SetupKeysTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  if any(m.records('AZ1001',keys=[t]) for t in [PARENT,CHILD]):raise RuntimeError('Setup keys fixture IDs are occupied; refusing to overwrite.')
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1001'])
   for t,name in [(PARENT,'_setupKeysParent1797'),(CHILD,'_setupKeysChild1798')]:
    row=reg.record('AZ1001',t);row['strings'][0]=t;row['strings'][1]='Setup key fixture';row['strings'][3]=name;reg.put('AZ1001',row)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 @classmethod
 def tearDownClass(cls):
  with connect() as db,db.cursor() as q:
   for t in [CHILD,PARENT]:
    for catalog in ds.TABLES:
     columns={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[catalog])}
     if 'table_id' in columns:q.execute('DELETE FROM '+native.ident(catalog)+' WHERE table_id=%s',[t])
     elif 'field_id' in columns:q.execute('DELETE FROM '+native.ident(catalog)+' WHERE field_id LIKE %s',[t+'%'])
    q.execute('DELETE FROM azField WHERE moduleId=%s AND tableId=%s',[t[:2],t[2:]]);q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[t]);q.execute('DROP TABLE IF EXISTS '+native.ident('_setupKeysParent1797' if t==PARENT else '_setupKeysChild1798'))
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def test_setup_review_parent_child_preservation_and_native_notes(self):
  for value in [0,256,1.5,True,'6',None]:
   with self.assertRaises(ValueError):keys.plan(PARENT,value)
  with self.assertRaises(ValueError):keys.plan(CHILD,4,CHILD)
  with self.assertRaises(ValueError):keys.plan(CHILD,4,PARENT)
  proposal=keys.plan(PARENT,6);self.assertEqual([r['id'] for r in proposal['fields']],['C000','A001','MD01']);self.assertFalse(m.records('AZ1002',prefix=PARENT))
  with self.assertRaises(native.Conflict):keys.create(PARENT,7,None,proposal['token'])
  keys.create(PARENT,6,None,proposal['token']);original=copy.deepcopy(m.records('AZ1002',prefix=PARENT));self.assertEqual(keys.plan(PARENT,9)['fields'],[]);noop=keys.plan(PARENT,None);epoch=m.epoch();keys.create(PARENT,None,None,noop['token']);self.assertEqual(m.epoch(),epoch)
  # Existing keys and standard fields are preserved; no additional key is appended.
  child=keys.plan(CHILD,4,PARENT);self.assertEqual([(r['id'],r['width'],r['start']) for r in child['fields'][:2]],[('C000',6,1),('C001',4,7)])
  keys.create(CHILD,4,PARENT,child['token']);self.assertEqual(m.records('AZ1002',prefix=PARENT),original)
  with self.assertRaises(ValueError):keys.create(CHILD,4,PARENT,child['token'])
  schema_authoring.synchronize(CHILD);spec=ds.definition(CHILD);notes=next(c for c in spec['columns'] if c['code']=='MD01');self.assertEqual((notes['name'],notes['sqlType'],notes['binding']),('notes','text',{'kind':'native','column':'notes'}))
  from erp.schema_maintenance import update
  update(CHILD);self.assertTrue(ds.plan(CHILD)['matches']);self.assertEqual(query('SELECT keySegments,keyLength FROM azTable WHERE tableKey=%s',[CHILD])[0],{'keySegments':2,'keyLength':10})
  parent_key=copy.deepcopy(m.records('AZ1002',keys=[PARENT+'C000'])[0])
  with connect() as db,db.cursor() as q:q.execute('DELETE FROM azField WHERE __legacy_key=%s',[PARENT+'MD01']);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();repair=keys.plan(PARENT,None);self.assertEqual([f['id'] for f in repair['fields']],['MD01']);keys.create(PARENT,None,None,repair['token']);self.assertEqual(m.records('AZ1002',keys=[PARENT+'C000'])[0],parent_key)
 def test_sql_name_must_be_saved_and_nonblank(self):
  from unittest.mock import patch
  row=copy.deepcopy(m.records('AZ1001',keys=[PARENT])[0]);row['strings'][3]=''
  with patch.object(m,'records',return_value=[row]):
   with self.assertRaisesRegex(ValueError,'SQL name'):keys.header(PARENT)
if __name__=='__main__':unittest.main()
