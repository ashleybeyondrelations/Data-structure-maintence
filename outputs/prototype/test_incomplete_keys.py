"""Regressions for optional references sharing owning keys and opaque browser IDs."""
import unittest
from erp import beans,metadata as m,sql_storage as storage,dictionary_schema as d
from erp.db import connect,query
from register_native import Registrar

class IncompleteKeyTests(unittest.TestCase):
 def test_registrar_keeps_screen_identity_on_blank_optional_reference(self):
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    registrar=Registrar(q,tables=['AZ1033','AZ1333'])
    for table,key in [('AZ1033','AR2011MOBILE'),('AZ1333','AR2011MOBILE001000')]:
     record=m.records(table,keys=[key])[0]
     registrar.put(table,record,replace=True)
     name=d.definition(table)['sqlName']
     q.execute('SELECT screenFormId FROM `'+name+'` WHERE __legacy_key=%s',[key])
     self.assertEqual(q.fetchone()['screenFormId'],'MOBILE')
   finally:db.rollback()

 def test_bean_keeps_identity_when_scrollbox_is_absent(self):
  plan=beans.definition('AZ1333');row=m.records('AZ1333',keys=['AR2011MOBILE001000'])[0]
  # A039 is an optional scrollbox reference whose prefix includes C002.
  row['strings'][39]='123';row['strings'][2]=''
  with connect() as db,db.cursor() as q:
   values=beans.physical_values(plan,row,{'C002','A039'},q)
  self.assertEqual(values['screenFormId'],'MOBILE')
  self.assertIsNone(values['scrollBoxId'])

 def test_storage_rejects_explicit_null_identity_before_writing(self):
  source=m.source('AZ1033');row=m.records('AZ1033',keys=['AR2011MOBILE'])[0]
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    with self.assertRaisesRegex(ValueError,'complete record key'):
     storage.put(q,source['id'],row,{'screenFormId':None})
   finally:db.rollback()
  self.assertEqual(query("SELECT screenFormId FROM azScreenForm WHERE __legacy_key='AR2011MOBILE'")[0]['screenFormId'],'MOBILE')

 def test_opaque_id_and_dictionary_are_restored(self):
  plan=beans.definition('MF4317')
  self.assertEqual(plan['fields']['C001']['keyPolicy']['kind'],'string')
  self.assertEqual(query("SELECT proBrowserItemsId FROM mfProBrowserItems WHERE __legacy_key='SCRIPTS     D-07'")[0]['proBrowserItemsId'],'D-07')
  self.assertEqual(query("SELECT proBrowserItemsId FROM mfProBrowserItems WHERE productionBrowserId='SCRIPTS' AND proBrowserItemsId='1000'")[0]['proBrowserItemsId'],'1000')
  for table in ['MF4317','AZ1312','M24009','HR7020']:
   self.assertTrue(d.plan(table)['matches'],table)

 def test_direct_sql_insert_derives_opaque_key_and_rolls_back(self):
  before=query('SELECT row_count FROM sources WHERE table_id=%s',['MF4317'])[0]['row_count']
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    q.execute("INSERT INTO mfProBrowserItems(productionBrowserId,proBrowserItemsId) VALUES ('SCRIPTS','T-01')")
    q.execute("SELECT __legacy_key FROM mfProBrowserItems WHERE productionBrowserId='SCRIPTS' AND proBrowserItemsId='T-01'")
    self.assertEqual(q.fetchone()['__legacy_key'],'SCRIPTS     T-01')
   finally:db.rollback()
  self.assertEqual(query('SELECT row_count FROM sources WHERE table_id=%s',['MF4317'])[0]['row_count'],before)
  self.assertFalse(query("SELECT 1 FROM mfProBrowserItems WHERE productionBrowserId='SCRIPTS' AND proBrowserItemsId='T-01'"))

if __name__=='__main__':unittest.main()
