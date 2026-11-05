"""Disposable SQL fixtures prove selective refresh across real trigger writes."""
import json,time,unittest
from pathlib import Path
from erp import definition_cache as dc,metadata as m,native,frames,navigation as nav,beans,dictionary_schema as ds,column_appearance
from erp.db import connect,read_session
from register_native import Registrar
CID='AZ1791CACH01';FIELD=CID+'001100';USER={'username':'CACHE_TEST','group':'Z','studio':True,'menuAccess':True}

class DefinitionCacheDatabaseTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  if any(m.records(t,prefix=CID) for t in ['AZ1039','AZ1033','AZ1333','AZ1018','AZ1003','AZ1318','AZ1303']):raise RuntimeError('Cache fixture is occupied.')
  with connect() as db,db.cursor() as q:
   db.begin();reg=Registrar(q,['AZ1039','AZ1033','AZ1333','AZ1018','AZ1003','AZ1318','AZ1303'])
   for table in ['AZ1039','AZ1033','AZ1018','AZ1003']:
    row=reg.record(table,CID);row['strings'][0]=CID;row['strings'][1]='Disposable cache fixture'
    if table=='AZ1039':row['strings'][15]='CACH01';row['strings'][39]='Z';row['numbers'][22:24]=['900','500']
    reg.put(table,row)
   row=reg.record('AZ1333',FIELD);row['strings'][0]=FIELD;row['strings'][1]='Name';row['strings'][2:5]=['AZ','1791','A001'];row['strings'][30]='INPUTE';row['numbers'][3]='20';reg.put('AZ1333',row)
   row=reg.record('AZ1318',CID+'0010');row['strings'][0]=row['key_text'];row['strings'][2:5]=['AZ','1791','A001'];row['strings'][8]='Browser cache label';row['numbers'][3]='20';reg.put('AZ1318',row)
   row=reg.record('AZ1303',CID+'0010');row['strings'][0]=row['key_text'];row['strings'][2]='A001';row['strings'][3]='Lookup cache label';row['numbers'][4]='20';reg.put('AZ1303',row)
   reg.finish();db.commit()
  native.invalidate();dc.clear()
 @classmethod
 def tearDownClass(cls):
  with connect() as db,db.cursor() as q:
   for table in ['AZ1318','AZ1303','AZ1018','AZ1003','AZ1339','AZ1439','AZ1333','AZ1633','AZ1039','AZ1033']:
    spec=ds.definition(table)
    q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[CID+'%'])
   q.execute('DELETE FROM azJavaClass WHERE TRIM(__legacy_key)=%s',['EDIT'+CID])
  native.invalidate();dc.clear()
 def test_direct_sql_help_change_refreshes_owning_frame_without_menu_rebuild(self):
  with read_session():
   native.begin_request();before=frames.definition(CID);unrelated=frames.definition('AZ1001MASTER');nav.graph(USER)
  builds=dc.statistics()['groups']['menu']['build']
  old_publication=dc.publication();entry=next(v for (kind,key),v in dc.ENTRIES.items() if kind=='menu')
  with connect() as db,db.cursor() as q:q.execute('UPDATE azScreenField SET webHelpContent=%s WHERE __legacy_key=%s',['Changed through direct SQL',FIELD])
  with read_session():
   native.begin_request();t=time.perf_counter();nav.graph(USER);elapsed=time.perf_counter()-t;pub=dc.publication()
   if dc.statistics()['groups']['menu']['build']!=builds:
    print('CACHE_DIAGNOSTIC',{'fallback':(old_publication['fallback'],pub['fallback']),'infrastructure':[k for k in pub['infrastructure'] if pub['infrastructure'][k]!=old_publication['infrastructure'].get(k)],'sources':[k for k in pub['sources'] if pub['sources'][k]!=old_publication['sources'].get(k)],'dependencies':[str(s)[:120] for s,v in entry['dependencies'].items() if dc.current(s,pub)!=v]},flush=True)
   after=frames.definition(CID);other=frames.definition('AZ1001MASTER')
  self.assertEqual(dc.statistics()['groups']['menu']['build'],builds)
  self.assertEqual(unrelated['cacheToken'],other['cacheToken']);self.assertNotEqual(before['cacheToken'],after['cacheToken'])
  self.assertTrue(any(f['helpContent']=='Changed through direct SQL' for screen in after['screens'].values() for f in screen['fields']))
  with self.assertRaises(native.Conflict):beans.save_frame(after,USER,{'metadataToken':before['cacheToken']})
  print('SELECTIVE_CACHE_RESULT '+json.dumps({'menuAfterFieldEditSeconds':round(elapsed,4),'menuRebuilt':False,'unrelatedScreenTokenUnchanged':True,'owningScreenRefreshed':True}),flush=True)
 def test_browser_and_lookup_columns_refresh_independently(self):
  with read_session():
   native.begin_request();before=column_appearance.catalog('AZ1791',CID,'browser',USER);lookup=column_appearance.catalog('AZ1791',CID,'lookup',USER)
  self.assertTrue(before[0]);self.assertTrue(lookup[0]);lookup_builds=dc.statistics()['groups']['lookup']['build']
  spec=ds.definition('AZ1318');column=next(c['name'] for c in spec['columns'] if c['code']=='A008')
  with connect() as db,db.cursor() as q:q.execute('UPDATE '+native.ident(spec['sqlName'])+' SET '+native.ident(column)+'=%s WHERE __legacy_key=%s',['Changed browser heading',CID+'0010'])
  with read_session():
   native.begin_request();after=column_appearance.catalog('AZ1791',CID,'browser',USER);other=column_appearance.catalog('AZ1791',CID,'lookup',USER)
  self.assertEqual(dc.statistics()['groups']['lookup']['build'],lookup_builds);self.assertEqual(other,lookup);self.assertNotEqual(before,after)
 def test_gui_help_save_preserves_menu(self):
  from erp import screen_designer as designer
  with read_session():
   native.begin_request();nav.graph(USER);doc=designer.document(CID)
  builds=dc.statistics()['groups']['menu']['build']
  doc['screens'][CID]['fields'][0]['helpContent']='Help saved by the GUI designer'
  with read_session():
   native.begin_request();designer.save(USER,{'document':doc,'base':doc['base']})
  with read_session():
   native.begin_request();nav.graph(USER);after=frames.definition(CID)
  self.assertEqual(dc.statistics()['groups']['menu']['build'],builds)
  self.assertTrue(any(f['helpContent']=='Help saved by the GUI designer' for screen in after['screens'].values() for f in screen['fields']))

if __name__=='__main__':unittest.main(verbosity=2)
