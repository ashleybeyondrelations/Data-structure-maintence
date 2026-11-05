"""Real SQL bean transactions against disposable sources/backing tables."""
import copy,hashlib,json,unittest,uuid
from unittest.mock import patch
from erp import beans,metadata as m,native,frames,lifecycle,sql_storage
from erp.db import connect,query

def dictionary(table,code,name,dtype='C0',start=1,width=12):
 s=['']*90;n=['0']*100;s[1]=name;s[2]=dtype;s[3]=name;s[16]='CHAR';s[29]='INPUTE';n[2]=str(width);n[3]=str(start);n[4]=str(width)
 if dtype=='C5':s[29]='INPUTN';s[16]='INTEGER'
 return {'key_text':table+code,'strings':s,'numbers':n}

class SQLBeanTests(unittest.TestCase):
 def setUp(self):
  from erp import definition_cache
  definition_cache.clear()
  self.name='test_bean_'+uuid.uuid4().hex[:12];self.sid=None;self.table='ZZ9901';self.epoch='fixture-v1';beans.CACHE.clear();lifecycle.CACHE.clear()
  self.header={'key_text':self.table,'strings':['']*90,'numbers':['0']*100};self.header['strings'][3]=self.name;self.header['numbers'][36]='1'
  self.fields=[dictionary(self.table,'C000','id'),dictionary(self.table,'A001','title',width=80),dictionary(self.table,'A002','hidden',width=80)]
  self.source={'id':None,'table_id':self.table,'path':'test/'+self.name,'schema_json':json.dumps({'string_upper':5,'numeric_upper':3}),'metadata_file':False}
  with connect() as db,db.cursor() as q:
   q.execute('SELECT MAX(id)+1 id FROM sources');self.sid=q.fetchone()['id'];self.source['id']=self.sid
   q.execute('INSERT INTO sources(id,path,table_id,schema_json,revision,row_count,metadata_file,status) VALUES (%s,%s,%s,%s,0,0,0,%s)',(self.sid,self.source['path'],self.table,self.source['schema_json'],'complete'))
  self.storage_signature=None;self.original_storage=sql_storage.definition
  records=lambda t,prefix=None,keys=None: self.fields if t=='AZ1002' else [self.header] if t=='AZ1001' else []
  self.patches=[patch.object(m,'records',side_effect=records),patch.object(m,'source',return_value=self.source),patch.object(m,'epoch',side_effect=lambda:self.epoch),patch('erp.dictionary_schema.require_current'),patch.object(sql_storage,'definition',side_effect=self.storage)] # Synthetic archival-codec fixture; live schema guards have separate tests.
  for p in self.patches:p.start()
 def tearDown(self):
  for p in reversed(self.patches):p.stop()
  with connect() as db,db.cursor() as q:
   q.execute('DROP TABLE IF EXISTS '+native.ident(self.name))
   q.execute('DELETE FROM sources WHERE id=%s',(self.sid,))
  beans.CACHE.clear()
 def storage(self,sid):
  if int(sid)!=self.sid:return self.original_storage(sid)
  signature=[(d['key_text'],d['strings'][2],d['strings'][3],d['strings'][17:19],d['numbers'][2:5]) for d in self.fields]
  keys=[d for d in self.fields if d['key_text'][6]=='C'];auto=len(keys)==1 and keys[0]['strings'][2]=='C5';columns={};converted=[]
  for d in self.fields:
   code=d['key_text'][6:];binding=m.slot(d['key_text'],d);related=''.join(d['strings'][17:19])==self.table
   if related:d['strings'][3]='parentId'
   typ='bigint unsigned' if auto and code.startswith('C') or related else 'bigint' if d['strings'][2]=='C5' else 'varchar('+str(int(d['numbers'][2]))+')'
   columns[code]={'column':d['strings'][3],'binding':binding,'sqlType':typ}
   if d['strings'][2]=='C5' or related:converted.append(code)
  if self.storage_signature!=signature:
   with connect() as db,db.cursor() as q:
    q.execute('DROP TABLE IF EXISTS '+native.ident(self.name))
    definitions=['__legacy_hash BINARY(32) PRIMARY KEY',"__legacy_key TEXT NOT NULL DEFAULT ('')",'_legacy_key TEXT','_legacy_key_hex TEXT','_bdk_strings JSON','_bdk_numbers JSON','_bdk_converted JSON','_bdk_description VARCHAR(512)','_bdk_interpreted BOOLEAN DEFAULT FALSE']
    for code,c in columns.items():definitions.append(native.ident(c['column'])+' '+c['sqlType']+(' NOT NULL AUTO_INCREMENT UNIQUE' if auto and code==keys[0]['key_text'][6:] else ' NULL'))
    if any(''.join(d['strings'][17:19])==self.table for d in self.fields):definitions.append('FOREIGN KEY(parentId) REFERENCES '+native.ident(self.name)+'('+native.ident(columns[keys[0]['key_text'][6:]]['column'])+')')
    q.execute('CREATE TABLE '+native.ident(self.name)+' ('+','.join(definitions)+')')
   # The related column rename is part of the fixture's declared physical schema.
   self.storage_signature=[(d['key_text'],d['strings'][2],d['strings'][3],d['strings'][17:19],d['numbers'][2:5]) for d in self.fields]
  return {'source':self.sid,'table':self.table,'sqlName':self.name,'fields':columns,'converted':converted,'nativeAutoKey':auto,'sqlLifecycleInstalled':False}
 def save(self,key,values,version=None,child_key=None):
  plan=beans.definition(self.table)
  with connect() as db,db.cursor() as q:
   db.begin()
   try:r=beans.write(plan,key,values,version,q,child_key=child_key);db.commit();return r
   except BaseException:db.rollback();raise
 def test_create_update_conflict_and_untouched_slots(self):
  p=beans.definition(self.table);r=self.save('',{'C000':'NEW','A001':'First','A002':'Keep'})
  row=beans.read(p,'NEW');self.assertEqual(beans.value(row,p['fields']['A001']),'First')
  with connect() as db,db.cursor() as q:q.execute('UPDATE '+native.ident(self.name)+" SET _bdk_strings=JSON_SET(_bdk_strings,'$[5]',%s) WHERE __legacy_key=%s",('undeclared payload','NEW'))
  r['version']=beans.version(beans.read(p,'NEW'))
  r2=self.save('NEW',{'A001':'Changed'},r['version']);row=beans.read(p,'NEW');self.assertEqual(row['strings'][2],'Keep');self.assertEqual(row['strings'][5],'undeclared payload')
  with self.assertRaises(native.Conflict):self.save('NEW',{'A001':'stale'},r['version'])
  self.assertEqual(beans.read(p,'NEW')['strings'][1],'Changed')
  with self.assertRaises(ValueError):self.save('NEW',{'C000':'OTHER'},r2['version'])
  with self.assertRaises(native.Conflict):self.save('',{'C000':'NEW','A001':'duplicate'})
  self.assertEqual(query('SELECT COUNT(*) n FROM '+native.ident(self.name))[0]['n'],1)
 def test_invalid_value_and_transaction_failure_preserve_row(self):
  r=self.save('',{'C000':'ONE','A001':'First'})
  with self.assertRaises(ValueError):self.save('ONE',{'A001':'x'*81},r['version'])
  plan=beans.definition(self.table)
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    beans.write(plan,'ONE',{'A001':'must roll back'},r['version'],q)
    beans.write(plan,'MISSING',{},'bad',q)
   except native.Conflict:db.rollback()
  self.assertEqual(beans.read(plan,'ONE')['strings'][1],'First')
 def test_cached_plan_rebuilds_only_on_metadata_change(self):
  p=beans.definition(self.table)
  with patch.object(m,'records',side_effect=AssertionError('Recompiled unchanged metadata')):self.assertIs(beans.definition(self.table),p)
  self.epoch='fixture-v2';self.fields[1]['strings'][1]='Updated label';new=beans.definition(self.table)
  self.assertIsNot(new,p);self.assertEqual(new['fields']['A001']['label'],'Updated label');self.assertNotEqual(p['token'],new['token'])
 def test_auto_increment_allocates_only_at_save_and_syncs_projection(self):
  self.fields[0]=dictionary(self.table,'C000','id','C5',width=20)

  p=beans.definition(self.table);self.assertEqual(p['auto'],'C000');self.assertEqual(query('SELECT COUNT(*) n FROM '+native.ident(self.name))[0]['n'],0)
  a=self.save('',{'C000':'999','A001':'First'});self.assertEqual(a['key'],'1')
  b=self.save('',{'A001':'Second'});self.assertEqual(b['key'],'2')
  self.save('1',{'A001':'Updated'},a['version'])
  self.assertEqual(query('SELECT id,__legacy_key FROM '+native.ident(self.name)+' ORDER BY id'),[{'id':1,'__legacy_key':'1'},{'id':2,'__legacy_key':'2'}])
 def test_multipart_numeric_component_is_not_an_allocator(self):
  self.fields=[dictionary(self.table,'C000','parent',start=1,width=6),dictionary(self.table,'C001','item','C5',start=7,width=4),dictionary(self.table,'A001','title',width=80)]
  p=beans.definition(self.table);self.assertIsNone(p['auto'])
  a=self.save('',{'C000':'P1','C001':'1','A001':'Child one'});b=self.save('',{'C000':'P2','C001':'1','A001':'Other parent'})
  self.assertNotEqual(a['key'],b['key']);self.assertEqual(beans.value(beans.read(p,a['key']),p['fields']['C001']),'1')
 def test_self_reference_maps_identity_and_keeps_physical_constraint(self):
  self.fields[0]=dictionary(self.table,'C000','id','C5',width=20)
  self.fields[2]['strings'][17:19]=['ZZ','9901']

  parent=self.save('',{'A001':'Parent'});self.assertEqual(parent['key'],'1')
  # Model an imported legacy key whose migrated SQL identity differs.
  digest=hashlib.sha256(b'0000010').digest()
  with connect() as db,db.cursor() as q:
   q.execute('UPDATE '+native.ident(self.name)+' SET __legacy_hash=%s,__legacy_key=%s',(digest,'0000010'))
  child=self.save('',{'A001':'Child','A002':'0000010'})
  self.assertEqual(query('SELECT parentId FROM '+native.ident(self.name)+' WHERE id=%s',(child['key'],))[0]['parentId'],1)
  before=query('SELECT COUNT(*) n FROM '+native.ident(self.name))[0]['n']
  with self.assertRaises(beans.pymysql.IntegrityError):self.save('',{'A001':'Unresolved parent','A002':'999999'})
  self.assertEqual(query('SELECT COUNT(*) n FROM '+native.ident(self.name))[0]['n'],before)
 def test_unresolved_text_reference_is_saved_without_global_validation(self):
  self.fields[2]['strings'][17:19]=['ZZ','9902']
  with patch.object(beans,'find_reference',side_effect=AssertionError('Shared writer must not validate text references.')):
   saved=self.save('',{'C000':'ORPHAN','A001':'Unresolved reference','A002':'MASTER'})
  row=beans.read(beans.definition(self.table),saved['key'])
  self.assertEqual(beans.value(row,beans.definition(self.table)['fields']['A002']),'MASTER')
 def test_unresolved_numeric_reference_preserves_sql_value_without_constraint(self):
  self.fields[2]=dictionary(self.table,'A002','referenceId','C5',width=20)
  self.fields[2]['strings'][17:19]=['ZZ','9902']
  with patch.object(beans,'find_reference',side_effect=ValueError('No matching parent')):
   saved=self.save('',{'C000':'NUMERIC','A001':'Unresolved numeric reference','A002':'999999'})
  self.assertEqual(query('SELECT referenceId FROM '+native.ident(self.name)+' WHERE __legacy_key=%s',[saved['key']])[0]['referenceId'],999999)
 def test_scoped_child_key_suggestion_is_rechecked_in_bean_transaction(self):
  from erp import child_keys
  self.fields=[dictionary(self.table,'C000','parent',start=1,width=6),dictionary(self.table,'C001','item','C5',start=7,width=3),dictionary(self.table,'A001','title',width=80)]
  self.header['numbers'][39]='10'
  plan=beans.definition(self.table);stored=self.storage(self.sid)
  spec={'sqlName':self.name,'columns':[{'code':code,'name':c['column'],'sqlType':c['sqlType'],'nullable':True,'label':code} for code,c in stored['fields'].items()]}
  self.save('',{'C000':'P1','C001':'5','A001':'Existing'})
  self.save('',{'C000':'P2','C001':'900','A001':'Other parent'})
  with patch.object(child_keys.ds,'definition',return_value=spec):
   a=child_keys.prepare(self.table,{self.table+'C000':'P1'});b=child_keys.prepare(self.table,{self.table+'C000':'P1'})
   self.assertEqual(a['suggested'],'15')
   first=self.save('',{'C000':'P1','C001':'15','A001':'First'},child_key=a)
   second=self.save('',{'C000':'P1','C001':'15','A001':'Second'},child_key=b)
  self.assertNotEqual(first['key'],second['key'])
  self.assertEqual(beans.value(beans.read(plan,second['key']),plan['fields']['C001']),'25')
 def frame_fixture(self):
  from test_frames import field
  plan=beans.definition(self.table);fields=[]
  for code,f in plan['fields'].items():
   fields.append(field(self.table,code,id=self.table+'MASTER'+code,label=f['label'],ui=f['ui'],maxLength=f['maxLength'],binding=f['binding'],keyPolicy=f['keyPolicy'] or {}))
  return {'id':self.table+'MASTER','table':self.table,'header':self.table+'MASTER','screens':{self.table+'MASTER':{'id':self.table+'MASTER','table':self.table,'fields':fields}},'panels':[],'warnings':[],'cacheToken':'token','metadataVersion':self.epoch,'securityGroup':''}
 def test_frame_save_is_live_and_rejects_forged_disabled_and_stale_metadata(self):
  model=self.frame_fixture();model['screens'][model['header']]['fields'][-1]['enabled']=False
  body={'values':{self.table+'C000':'FORM',self.table+'A001':'Saved through form'},'key':'','metadataToken':'token'}
  user={'username':'fixture','studio':True,'group':'Z'}
  with patch('erp.frame_commands.require_operation'),patch('erp.navigation.require_table'):
   saved=beans.save_frame(model,user,body);self.assertEqual(saved['key'],'FORM');self.assertEqual(saved['storage'],'sql')
   state=frames.run(model,user,'FORM');self.assertIn(self.table,state['recordVersions'])
   forged={**body,'key':'FORM','recordVersions':state['recordVersions'],'values':{self.table+'A002':'forged'}}
   with self.assertRaises(PermissionError):beans.save_frame(model,user,forged)
   with self.assertRaises(native.Conflict):beans.save_frame(model,user,{**body,'metadataToken':'obsolete'})
   self.assertEqual(beans.read(beans.definition(self.table),'FORM')['strings'][2],'')
 def test_missing_java_save_hook_warns_and_saves(self):
  model=self.frame_fixture();original=m.records.side_effect
  hook={'strings':['']*90};hook['strings'][79]='REQUIRES_JAVA_SAVE_ADAPTER'
  def records(table,prefix=None,keys=None):return [hook] if table=='AZ1033' else original(table,prefix=prefix,keys=keys)
  with patch.object(m,'records',side_effect=records),patch('erp.frame_commands.require_operation'),patch('erp.navigation.require_table'):
   result=beans.save_frame(model,{'username':'fixture','studio':True,'group':'Z'},{'key':'','values':{self.table+'C000':'HOOK',self.table+'A001':'Saved with a missing-hook warning'},'metadataToken':'token'})
  self.assertTrue(result['saved']);self.assertTrue(any(w['code']=='missing-save-hook' for w in result['warnings']))
  self.assertEqual(query('SELECT title FROM '+native.ident(self.name)+' WHERE __legacy_key=%s',['HOOK'])[0]['title'],'Saved with a missing-hook warning')

class CompiledFrameTests(unittest.TestCase):
 def test_unchanged_metadata_skips_container_assembly(self):
  from erp import definition_cache
  definition_cache.clear()
  frames.COMPILED.clear();result={'metadataVersion':'v1'}
  with patch.object(frames.m,'epoch',return_value='v1'),patch.object(frames,'_definition',return_value=result) as compile:
   self.assertIs(frames.definition('ZZ9901MASTER'),result);self.assertIs(frames.definition('ZZ9901MASTER'),result);self.assertEqual(compile.call_count,1)
  with patch.object(frames.m,'epoch',return_value='v2'),patch.object(frames,'_definition',return_value={'metadataVersion':'v2'}) as compile:self.assertEqual(frames.definition('ZZ9901MASTER')['metadataVersion'],'v2');self.assertEqual(compile.call_count,1)
  frames.COMPILED.clear()
 def test_native_beans_are_cached_across_requests_and_invalidated_by_metadata(self):
  native.COMPILED.clear();native.begin_request()
  with patch.object(native,'table_definition',return_value={'storage':'native'}),patch.object(m,'epoch',return_value='native-v1'),patch.object(native,'_definition',return_value={'table':'ZZ9901'}) as compile:
   first=native.definition('ZZ9901');native.begin_request();self.assertIs(native.definition('ZZ9901'),first);self.assertEqual(compile.call_count,1)
  native.begin_request()
  with patch.object(native,'table_definition',return_value={'storage':'native'}),patch.object(m,'epoch',return_value='native-v2'),patch.object(native,'_definition',return_value={'table':'ZZ9901','changed':True}) as compile:
   self.assertTrue(native.definition('ZZ9901')['changed']);self.assertEqual(compile.call_count,1)
  native.COMPILED.clear();native.invalidate()
