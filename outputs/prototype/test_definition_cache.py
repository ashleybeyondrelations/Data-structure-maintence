"""Dependency scopes, fallback publication, isolation and concurrent warming."""
import copy,threading,unittest
from unittest.mock import patch
from erp import definition_cache as dc,metadata as m,native

class DefinitionCacheTests(unittest.TestCase):
 def setUp(self):
  dc.clear();self.pub={'version':'1','fallback':0,'sources':{'AZ1333':1,'AZ1002':1,'AZ1018':1}};self.rows={};self.reads=0
  self.patches=[patch.object(dc,'publication',side_effect=lambda:self.pub),patch.object(m,'epoch',side_effect=lambda:self.pub['version']),patch.object(m,'records',side_effect=self.records)]
  for p in self.patches:p.start()
 def tearDown(self):
  for p in reversed(self.patches):p.stop()
  dc.clear()
 def records(self,table,prefix=None,keys=None):
  self.reads+=1;rows=[copy.deepcopy(r) for r in self.rows.get(table,[]) if (prefix is None or r['key_text'].startswith(prefix)) and (keys is None or r['key_text'] in keys)]
  dc.observe(table,prefix,keys,rows);return rows
 def change(self,table=None,fallback=False):
  sources=dict(self.pub['sources'])
  if table:sources[table]=sources.get(table,0)+1
  self.pub={'version':str(int(self.pub['version'])+1),'fallback':self.pub['fallback']+int(fallback),'sources':sources}
 def test_same_source_different_screen_does_not_recompile(self):
  self.rows['AZ1333']=[{'key_text':'SCREEN1FIELD','value':1},{'key_text':'SCREEN2FIELD','value':1}]
  load=lambda:m.records('AZ1333',prefix='SCREEN1')
  original,_=dc.get('screen','one',load)
  self.rows['AZ1333'][1]['value']=2;self.change('AZ1333')
  self.assertIs(dc.get('screen','one',load)[0],original)
  self.rows['AZ1333'][0]['value']=2;self.change('AZ1333')
  value,hit=dc.get('screen','one',load);self.assertFalse(hit);self.assertEqual(value[0]['value'],2)
 def test_field_change_only_invalidates_consumers(self):
  self.rows['AZ1002']=[{'key_text':'AA1001A001','value':1},{'key_text':'AA1001A002','value':1}]
  a=lambda:m.records('AZ1002',keys=['AA1001A001']);b=lambda:m.records('AZ1002',keys=['AA1001A002'])
  dc.get('screen','a',a);dc.get('lookup','b',b)
  self.rows['AZ1002'][0]['value']=2;self.change('AZ1002')
  self.assertFalse(dc.get('screen','a',a)[1]);self.assertTrue(dc.get('lookup','b',b)[1])
 def test_insert_delete_and_rename_match_empty_selectors(self):
  load=lambda:m.records('AZ1333',prefix='NEW')
  dc.get('screen','new',load)
  self.rows['AZ1333']=[{'key_text':'NEWFIELD'}];self.change('AZ1333');self.assertFalse(dc.get('screen','new',load)[1])
  self.rows['AZ1333'][0]['key_text']='OTHER';self.change('AZ1333');self.assertEqual(dc.get('screen','new',load),( [],False))
  self.rows['AZ1333']=[];self.change('AZ1333');self.assertTrue(dc.get('screen','new',load)[1])
 def test_nested_cached_dependency_propagates_to_container(self):
  self.rows['AZ1333']=[{'key_text':'CONTENTFIELD','value':1}]
  content=lambda:dc.get('screen','content',lambda:m.records('AZ1333',prefix='CONTENT'))[0]
  content();dc.get('screen','container',content)
  self.rows['AZ1333'][0]['value']=2;self.change('AZ1333')
  self.assertEqual(dc.get('screen','container',content)[0][0]['value'],2)
 def test_unknown_publication_forces_rebuild(self):
  load=lambda:m.records('AZ1333',prefix='SAME')
  dc.get('screen','same',load);self.change(fallback=True);self.assertFalse(dc.get('screen','same',load)[1])
 def test_failed_or_mixed_publication_does_not_enter_cache(self):
  def load():self.change('AZ1333');return []
  with self.assertRaises(native.Conflict):dc.get('screen','mixed',load)
  self.assertEqual(len(dc.ENTRIES),0)
  with self.assertRaises(RuntimeError):dc.get('screen','bad',lambda:(_ for _ in ()).throw(RuntimeError('failed')))
  self.assertEqual(len(dc.ENTRIES),0)
 def test_concurrent_requests_share_one_build(self):
  started=threading.Event();release=threading.Event();calls=[];results=[]
  def load():calls.append(1);started.set();release.wait(3);return m.records('AZ1333')
  def run():results.append(dc.get('screen','one',load))
  first=threading.Thread(target=run);second=threading.Thread(target=run)
  first.start();self.assertTrue(started.wait(3));second.start();release.set();first.join(3);second.join(3)
  self.assertEqual(len(calls),1);self.assertEqual(sorted(hit for _,hit in results),[False,True])
 def test_scopes_and_access_identities_do_not_share_values(self):
  self.assertEqual(dc.get('browser',('b','admin'),lambda:['admin'])[0],['admin'])
  self.assertEqual(dc.get('browser',('b','operator'),lambda:['operator'])[0],['operator'])
  self.assertEqual(dc.get('lookup',('b','admin'),lambda:['lookup'])[0],['lookup'])
 def test_rebase_retains_validated_publication_if_another_change_arrives(self):
  value,_=dc.get('screen','one',lambda:{'metadataVersion':'old','cacheToken':'stable'})
  self.change('AZ1333')
  self.assertEqual(dc.rebase(value)['metadataVersion'],'1')
 def test_a_change_during_hit_validation_is_rejected(self):
  load=lambda:m.records('AZ1333')
  dc.get('screen','one',load)
  def validate(*args):self.change('AZ1333');return True
  with patch.object(dc,'valid',side_effect=validate),self.assertRaises(native.Conflict):dc.get('screen','one',load)

class PublicationTests(unittest.TestCase):
 def test_empty_schema_groups_have_stable_fingerprints_after_compilation(self):
  from collections import defaultdict
  from erp import dictionary_schema as ds
  state={'headers':{},'fieldsByTable':{},'fieldTypes':{},'sqlTypes':{},'tableRows':{}}
  for name in ds.TABLES:state[name+'ByTable']=defaultdict(list)
  with patch.object(ds,'data',return_value=state):
   before=dc.schema_digest('AA1001')
   for name in ds.TABLES:state[name+'ByTable']['AA1001']
   self.assertEqual(before,dc.schema_digest('AA1001'))
 def test_known_changes_are_scoped_but_infrastructure_and_unknown_changes_fall_back(self):
  dc.clear();version=['1'];rows=[{'id':1,'table_id':'AZ1333','revision':1,'status':'complete','path':'data','metadata_file':1}];raw=[{}]
  with patch.object(m,'epoch',side_effect=lambda:version[0]),patch('erp.sql_storage.refresh'),patch('erp.db.query',side_effect=lambda *args:copy.deepcopy(rows)),patch.object(dc,'infrastructure',side_effect=lambda:raw[0]):
   first=dc.publication();version[0]='2';rows[0]['revision']+=1;second=dc.publication();self.assertEqual(first['fallback'],second['fallback'])
   version[0]='3';raw[0]={'new':'value'};third=dc.publication();self.assertGreater(third['fallback'],second['fallback'])
   version[0]='4';fourth=dc.publication();self.assertGreater(fourth['fallback'],third['fallback'])
  dc.clear()

if __name__=='__main__':unittest.main()
