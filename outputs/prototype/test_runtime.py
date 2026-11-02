import hashlib,json,unittest,urllib.error,urllib.request,uuid,http.cookiejar
from erp.db import query,connect,ROOT
from erp import metadata as m,sql_storage
BASE='http://127.0.0.1:8766'
OPENER=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
CSRF=None
def request(path,body=None,headers=None):
 h={**({'X-CSRF-Token':CSRF} if CSRF else {}),**(headers or {})}
 if body is not None:h={**h,'Content-Type':'application/json'}
 r=OPENER.open(urllib.request.Request(BASE+path,data=json.dumps(body).encode() if body is not None else None,headers=h));return json.load(r),r.headers
class RuntimeTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  global CSRF
  user=m.records('HR7020',keys=['PET010'])[0]
  data,_=request('/api/login',{'username':'PET010','password':user['strings'][2].strip()});CSRF=data['user']['csrf']
 @classmethod
 def tearDownClass(cls):request('/api/logout',{})

 def test_one_renderer_multiple_screens_and_cache(self):
  site,headers=request('/api/screen?id=AA9001MASTER');login,_=request('/api/screen?id=HR7020TABSEC');tab,_=request('/api/screen?id=AA9001TAB010')
  self.assertEqual(len(site['fields']),14);self.assertEqual(len(login['fields']),6);self.assertEqual(len(tab['fields']),11);self.assertEqual(len(site['tabs']),2)
  with self.assertRaises(urllib.error.HTTPError) as err:request('/api/screen?id=AA9001MASTER',headers={'If-None-Match':headers['ETag']})
  self.assertEqual(err.exception.code,304)
 def test_lookup_search_pagination_and_value_binding(self):
  a,_=request('/api/lookup?table=AZ1002');b,_=request('/api/lookup?table=AZ1002&offset=25');self.assertEqual(len(a['rows']),25);self.assertFalse({r['key'] for r in a['rows']}&{r['key'] for r in b['rows']})
  mf,_=request('/api/lookup?table=MF4000&q=Master');self.assertTrue(any(r['key']=='MASTER' for r in mf['rows']))
  site=m.lookup('AA9001')['rows'][0];v=m.values('AA9001MASTER',site['key']);self.assertEqual(v['values']['AA9001MASTER001000'].strip(),site['key']);self.assertNotIn('AA9001MASTER001200',v['values'])
 def test_layout_change_invalidates_cache_and_reverts(self):
  screen='AA9001MASTER';original,_=request('/api/layout?screen='+screen);before,_=request('/api/screen?id='+screen)
  changed=json.loads(json.dumps(original['definition']));changed.setdefault('fields',{})[before['fields'][0]['id']]={'label':'Runtime label test'}
  try:
   result,_=request('/api/layout',{'screen':screen,'definition':changed,'revision':original['revision']});self.assertNotEqual(result['definition']['cacheToken'],before['cacheToken']);self.assertEqual(result['definition']['fields'][0]['label'],'Runtime label test')
   with self.assertRaises(urllib.error.HTTPError) as err:request('/api/layout',{'screen':screen,'definition':changed,'revision':original['revision']})
   self.assertEqual(err.exception.code,409)
  finally:
   now,_=request('/api/layout?screen='+screen);request('/api/layout',{'screen':screen,'definition':original['definition'],'revision':now['revision']})
 def test_direct_metadata_update_invalidates_definition(self):
  s=m.source('AZ1033');stored=sql_storage.definition(s['id'])
  if stored:
   key='AA9001TESTER';name=sql_storage.ident(stored['sqlName']);column=sql_storage.ident(stored['fields']['A001']['column'])
   old=query('SELECT '+column+' value FROM '+name+' WHERE __legacy_key=%s',[key])[0]['value'];before,_=request('/api/screen?id='+key)
   try:
    with connect() as c,c.cursor() as q:q.execute('UPDATE '+name+' SET '+column+'=%s WHERE __legacy_key=%s',['Temporary cache test',key])
    after,_=request('/api/screen?id='+key);self.assertEqual(after['title'],'Temporary cache test');self.assertNotEqual(before['cacheToken'],after['cacheToken'])
   finally:
    with connect() as c,c.cursor() as q:q.execute('UPDATE '+name+' SET '+column+'=%s WHERE __legacy_key=%s',[old,key])
   return
  s=m.source('AZ1033');key='AA9001TESTER';row=query('SELECT strings FROM legacy_records WHERE source_id=%s AND key_text=%s',(s['id'],key))[0];old=row['strings'];before,_=request('/api/screen?id='+key)
  try:
   with connect() as c,c.cursor() as q:q.execute('UPDATE legacy_records SET strings=JSON_SET(strings,"$[1]",%s) WHERE source_id=%s AND key_text=%s',('Temporary cache test',s['id'],key))
   after,_=request('/api/screen?id='+key);self.assertEqual(after['title'],'Temporary cache test');self.assertNotEqual(before['cacheToken'],after['cacheToken'])
  finally:
   with connect() as c,c.cursor() as q:q.execute('UPDATE legacy_records SET strings=%s WHERE source_id=%s AND key_text=%s',(old,s['id'],key))
 def test_physical_sql_table_compatibility_alias_and_draft_secrets(self):
  plan=m.schema_plan('AA9001');d,_=request('/api/schema/apply',{'table':'AA9001','digest':hashlib.sha256(plan['sql'].encode()).hexdigest(),'nativePlanToken':plan.get('nativePlanToken')});self.assertTrue(d['applied']);self.assertEqual(plan['view'],'aaSite');self.assertEqual(plan['sqlNameSource'],'AZ1001 string[3] (SQL Name)');self.assertIn('siteId',query('SELECT * FROM `aaSite` LIMIT 1')[0]);self.assertEqual(query("SELECT TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='aaSite'")[0]['TABLE_TYPE'],'BASE TABLE')
  self.assertFalse(query("SELECT 1 FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE()"))
  screen='HR7020TABSEC';model,_=m.definition(screen);password=next(f for f in model['fields'] if f['password']);draft,_=request('/api/draft',{'screen':screen,'values':{password['id']:'test-only-value','HR7020TABSEC001000':'TEST'}})
  try:
   row=query('SELECT values_json FROM prototype_drafts WHERE id=%s',(draft['id'],))[0];self.assertNotIn(password['id'],json.loads(row['values_json']))
  finally:
   with connect() as c,c.cursor() as q:q.execute('DELETE FROM prototype_drafts WHERE id=%s',(draft['id'],))
 def test_native_frame_requires_metadata_and_whole_frame_draft(self):
  frame,_=request('/api/frame?screen=AA9001MASTER');self.assertEqual(frame['kind'],'java_container');self.assertEqual(frame['header'],'AA9001TABCTL');self.assertEqual(len(frame['panels']),2)
  with self.assertRaises(urllib.error.HTTPError) as err:request('/api/frame?screen=HR7020TABSEC')
  self.assertEqual(err.exception.code,404)
  catalog,_=request('/api/screens');self.assertNotIn('HR7020TABSEC',{r['id'] for r in catalog});self.assertTrue(all(r['kind']=='java_container' for r in catalog))
  runtime,_=request('/api/frame/evaluate',{'screen':'AA9001MASTER','key':'MASTER','event':'open'});self.assertEqual(runtime['values']['AA9001C000'],'MASTER')
  runtime['values']['AA9001A001']='Frame header test';runtime['values']['AA9001A003']='Panel test'
  changed,_=request('/api/frame/evaluate',{'screen':'AA9001MASTER','key':'MASTER','values':runtime['values'],'recordKeys':runtime['recordKeys'],'selectedPanel':frame['panels'][1]['id'],'event':'change'})
  self.assertEqual(changed['values']['AA9001A003'],'Panel test');self.assertEqual(changed['values']['AA9001A001'],'Frame header test')
  fields={f['id']:changed['values'].get(f['key'],'') for sm in frame['screens'].values() for f in sm['fields'] if not f['sensitive']}
  draft,_=request('/api/draft',{'screen':'AA9001MASTER','frame':True,'key':'MASTER','values':fields})
  try:
   saved=json.loads(query('SELECT values_json FROM prototype_drafts WHERE id=%s',(draft['id'],))[0]['values_json']);self.assertEqual(saved['AA9001TABCTL001100'],'Frame header test');self.assertEqual(saved['AA9001TAB010001000'],'Panel test')
  finally:
   with connect() as c,c.cursor() as q:q.execute('DELETE FROM prototype_drafts WHERE id=%s',(draft['id'],))
 def test_imported_metadata_defaults(self):
  runtime,_=request('/api/frame/evaluate',{'screen':'AA9011MASTER','event':'new'})
  for code in ['N001','N002','N003']:self.assertTrue(runtime['values']['AA9011'+code])

 def test_migrated_sql_projection_keeps_integer_keys(self):
  plan=m.schema_plan('AA9002');self.assertTrue('migration' in plan,'Expected a migrated populated C5 fixture');self.assertIn(plan['migration']['backingTable'],plan['sql']);column=next(c for c in plan['columns'] if c['name']==plan['migration']['identityColumn']);self.assertEqual(column['type'],'bigint')
  result,_=request('/api/schema/apply',{'table':'AA9002','digest':hashlib.sha256(plan['sql'].encode()).hexdigest(),'nativePlanToken':plan.get('nativePlanToken')});self.assertTrue(result['applied'])
  current=query('SELECT DATA_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',(plan['view'],plan['migration']['identityColumn']))[0];self.assertEqual(current['DATA_TYPE'],'bigint')
  sample=query(f"SELECT `{plan['migration']['identityColumn']}` id FROM `{plan['view']}` LIMIT 1")[0];self.assertIsInstance(sample['id'],int)

 def test_child_projection_uses_numeric_compound_key(self):
  plan=m.schema_plan('MF4051');migration=plan['migration'];self.assertEqual(migration['keyPolicyVersion'],2);self.assertFalse(migration['autoIncrement']);self.assertEqual(migration['keyColumns'],['workOrderId','workOrderStopsId'])
  actual={c['name']:c for c in plan['columns']}
  for name in migration['keyColumns']:self.assertEqual(actual[name]['type'],'bigint')
  self.assertTrue(all(not key.get('autoIncrement') for key in plan['modernKeys']))
  columns=query('SELECT COLUMN_NAME,EXTRA FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(migration['backingTable'],));self.assertFalse(any('auto_increment' in c['EXTRA'] for c in columns))
  unique=query('SELECT COLUMN_NAME FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND INDEX_NAME="business_key" ORDER BY SEQ_IN_INDEX',(migration['backingTable'],));self.assertEqual([c['COLUMN_NAME'] for c in unique],migration['keyColumns'])

 def test_retired_notes_trace_are_archival(self):
  from erp.migration_policy import retired_kind
  self.assertEqual(retired_kind(m.records('AZ1001',keys=['AZ1101'])[0]),'inline_notes')
  self.assertFalse(retired_kind(m.records('AZ1001',keys=['AA9088'])[0]))
  with self.assertRaises(urllib.error.HTTPError) as err:request('/api/schema?table=AZ1101')
  self.assertEqual(err.exception.code,400)
  names=[r['strings'][3].strip() for r in m.records('AZ1001') if retired_kind(r) and r['strings'][3].strip()]
  placeholders=','.join(['%s']*len(names));obsolete=query('SELECT COUNT(*) n FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND REFERENCED_TABLE_NAME IS NOT NULL AND (TABLE_NAME IN ('+placeholders+') OR REFERENCED_TABLE_NAME IN ('+placeholders+'))',[*names,*names])[0]['n'];self.assertEqual(obsolete,0)

 def test_screen_table3_is_preserved_without_fk(self):
  plan=m.schema_plan('AZ1033');column_types={c['name']:c['type'] for c in plan['columns']};self.assertNotEqual(column_types['tableId3'],'bigint')
  sample=query(f"SELECT moduleId3,tableId3 FROM `{plan['view']}` WHERE _legacy_key=%s",('M24041ADMINS',))[0];self.assertEqual(sample['moduleId3'].strip(),'');self.assertEqual(sample['tableId3'].strip(),'9011')
  rule=query('SELECT COUNT(*) n FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME=%s AND CONSTRAINT_NAME=%s',(plan['view'],'c5n_fk_'+str(m.source('AZ1033')['id'])+'_A036'))[0]['n'];self.assertEqual(rule,0)

 def test_related_source_override_uses_java_activation(self):
  from erp.dictionary_schema import definition
  spec=definition('AZ1333');fields={c['code']:c['name'] for c in spec['columns']};module,table=fields['A068'],fields['A069'];registry={'backing_table':spec['sqlName'],'source_id':spec['source']}
  # Inactive source references may be preserved by copied/designed controls.
  # The runtime must ignore them; nulling metadata is not the activation contract.
  from erp.migration_policy import related_read_binding
  preserved=query(f"SELECT __legacy_key owner, `{fields['A005']}` key_field, `{module}` source_module, `{table}` source_table FROM `{spec['sqlName']}` WHERE COALESCE(TRIM(`{fields['A005']}`),'')='' AND (`{module}` IS NOT NULL OR `{table}` IS NOT NULL)")
  for row in preserved:
   binding=related_read_binding(row['owner'][:12],row['key_field'],row['source_module'],row['source_table'])
   self.assertFalse(binding['active']);self.assertFalse(binding['sourceOverrideActive']);self.assertEqual(binding['sourceTable'],row['owner'][:6])
  self.assertGreater(query(f"SELECT COUNT(*) n FROM `{registry['backing_table']}` WHERE `{module}` IS NOT NULL AND `{table}` IS NOT NULL")[0]['n'],0)
  rules=query('SELECT COUNT(*) n FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s AND REFERENCED_TABLE_NAME IS NOT NULL',(registry['backing_table'],table))[0]['n'];self.assertEqual(rules,1)

 def test_write_origin_and_table_identifier_validation(self):
  with self.assertRaises(urllib.error.HTTPError) as err:request('/api/layout',{},headers={'Origin':'https://example.invalid'})
  self.assertEqual(err.exception.code,403)
  with self.assertRaises(urllib.error.HTTPError) as err:request('/api/lookup?table=AA9001%3BDROP')
  self.assertEqual(err.exception.code,400)
if __name__=='__main__':unittest.main(verbosity=2)
