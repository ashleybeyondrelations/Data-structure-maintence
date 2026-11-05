"""Existing-dialog recovery and Java-compatible numeric toolbar allocation."""
import unittest
from unittest.mock import patch
from erp import table_interface as interface,metadata as m,native,schema_authoring,add_field,foreign_fields,table_keys
from erp.db import connect
from register_native import Registrar
import test_table_interface as fixtures
PARENT=fixtures.PARENT;CHILD=fixtures.CHILD;DEST='AZ1799'

def tool(suffix):return {'key_text':'AA1001MASTER'+suffix}
class AllocationTests(unittest.TestCase):
 def test_numeric_aliases_are_one_identity_and_output_is_java_padded(self):
  allocate=interface.tool_allocator('AA1001MASTER',[tool('1 '),tool('21')])
  self.assertEqual(allocate(1),'AA1001MASTER02');self.assertEqual(allocate(2),'AA1001MASTER03');self.assertEqual(allocate(99),'AA1001MASTER99')
  self.assertEqual(interface.tool_allocator('AA1001MAIN',[{'key_text':'AA1001MAIN  01'}])(1),'AA1001MAIN  02')
 def test_full_toolbar_does_not_allocate_duplicate(self):
  with self.assertRaisesRegex(ValueError,'no free numeric'):interface.tool_allocator('AA1001MASTER',[tool(str(i)) for i in range(1,100)])(1)

class RecoverySqlTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  if m.records('AZ1001',keys=[DEST]):raise RuntimeError('Recovery fixture exists; refusing to overwrite.')
  fixtures.TableInterfaceTests.setUpClass();fixtures.TableInterfaceTests.tables.append(DEST)
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1001']);r=reg.record('AZ1001',DEST);r['strings'][0]=DEST;r['strings'][1]='Recovery destination';r['strings'][3]='_buildFixture'+DEST;reg.put('AZ1001',r);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();p=table_keys.plan(DEST,6);table_keys.create(DEST,6,None,p['token'])
 @classmethod
 def tearDownClass(cls):fixtures.TableInterfaceTests.tearDownClass()
 def test_01_preview_is_read_only_and_numeric_ids_do_not_collide(self):
  proposal=interface.prepare(PARENT);self.assertFalse(proposal['existingScreen']);self.assertEqual(proposal['editor'],PARENT+'MASTER')
  self.assertFalse(m.records('AZ1039',keys=[PARENT+'MASTER']))
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1012','AZ1312']);r=reg.record('AZ1012',PARENT+'MASTER');r['strings'][0]=r['key_text'];r['strings'][1]='Existing toolbar';reg.put('AZ1012',r)
   for suffix in ['1 ','21']:
    r=reg.record('AZ1312',PARENT+'MASTER'+suffix);r['strings'][0]=r['key_text'];r['strings'][1]=r['strings'][2]='Preserved '+suffix.strip();reg.put('AZ1312',r)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
  with self.assertRaises(native.Conflict):interface.generate(PARENT,True,True,proposal['proposalToken'])
  self.assertFalse(m.records('AZ1039',keys=[PARENT+'MASTER']))
  proposal=interface.prepare(PARENT);self.assertTrue(proposal['existingToolbar']);before=m.records('AZ1312',prefix=PARENT+'MASTER')
  interface.generate(PARENT,True,True,proposal['proposalToken']);tools=m.records('AZ1312',prefix=PARENT+'MASTER')
  self.assertEqual(len(tools),len({interface.tool_number(r) for r in tools}))
  for old in before:
   fresh=m.records('AZ1312',keys=[old['key_text']])[0];self.assertEqual((old['strings'],old['numbers']),(fresh['strings'],fresh['numbers']))
  counts={t:len(m.records(t,prefix=PARENT)) for t in ['AZ1333','AZ1318','AZ1312','AZ1339']};interface.generate(PARENT)
  self.assertEqual(counts,{t:len(m.records(t,prefix=PARENT)) for t in counts})
  self.assertTrue(any(r['strings'][14].strip()=='SAVE_RECORD' for r in m.records('AZ1339',prefix=PARENT+'MASTER')))
 def test_02_add_missing_parent_then_refresh_and_create_child(self):
  child=foreign_fields.describe(DEST,CHILD);self.assertEqual(child['immediateParent']['options'],[])
  with self.assertRaises(ValueError):add_field.create(DEST,'Child relation',None,None,None,CHILD,None,child['token'])
  parent=foreign_fields.describe(DEST,PARENT);created=add_field.create(DEST,'Parent relation',None,None,None,PARENT,None,parent['token'])['field']
  with self.assertRaises(native.Conflict):add_field.create(DEST,'Child relation',None,None,None,CHILD,None,child['token'],created['id'])
  refreshed=foreign_fields.describe(DEST,CHILD);self.assertIn(created['id'],[o['id'] for o in refreshed['immediateParent']['options']])
  saved=add_field.create(DEST,'Child relation',None,None,None,CHILD,None,refreshed['token'],created['id'])['field']
  row=m.records('AZ1002',keys=[DEST+saved['id']])[0];self.assertEqual(row['strings'][20].strip(),created['id']);self.assertEqual(''.join(v.strip() for v in row['strings'][17:19]),CHILD)
  self.assertIsNone(native.definition(DEST),'Parent recovery must work before applying SQL schema.')

 def test_03_existing_review_can_skip_or_append_without_moving_controls(self):
  controls=m.records('AZ1333',prefix=PARENT+'MASTER');original=controls[0]
  with connect() as db,db.cursor() as q:
   original['numbers'][90]='333';reg=Registrar(q,['AZ1333']);reg.put('AZ1333',original,replace=True);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  field=add_field.create(PARENT,'Optional addition',20,'C0')['field'];schema_authoring.synchronize(PARENT)
  from erp.schema_maintenance import update
  update(PARENT);proposal=interface.prepare(PARENT)
  self.assertTrue(proposal['existingScreen']);self.assertIn(field['id'],[f['id'] for f in proposal['screenFields']])
  count=len(controls);interface.generate(PARENT,False,False,proposal['proposalToken'])
  self.assertEqual(len(m.records('AZ1333',prefix=PARENT+'MASTER')),count);self.assertTrue(interface.prepare(PARENT)['screenFields'])
  proposal=interface.prepare(PARENT);interface.generate(PARENT,True,True,proposal['proposalToken'])
  self.assertEqual(interface.prepare(PARENT)['screenFields'],[]);self.assertEqual(m.records('AZ1333',keys=[original['key_text']])[0]['numbers'][90],'333')

class PreviewDispatchTests(unittest.TestCase):
 def test_first_call_returns_review_without_running_generator(self):
  from backend_methods.data_maintenance import dataMaintenance
  from erp.backend_calls import RecordObject
  execution=type('Execution',(),{'user':{'studio':True},'keys':{'AZ1001':'AA1001'},'input':{}})()
  obj=RecordObject({},False);obj.table='AZ1001'
  with patch('backend_methods.data_maintenance.ACTIVE') as active,patch('backend_methods.data_maintenance.nav.require_studio'),patch.object(interface,'prepare',return_value={'interaction':'tableInterface'}) as prepare,patch.object(interface,'generate') as generate:
   active.get.return_value=execution
   result=dataMaintenance.generateTableInterface(obj)
  generate.assert_not_called();prepare.assert_called_once_with('AA1001')
