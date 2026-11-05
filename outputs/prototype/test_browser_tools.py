import copy,unittest,uuid
from unittest.mock import patch
from erp import browser_tools as tools,native,metadata as m,screen_designer as sd,sql_storage,frames
from erp.db import query,connect
USER={'username':'BT_TOOL_TEST','studio':True,'group':'Z','menuAccess':True,'menuFlags':{},'company':'TEST','location':'MASTER','fileSystem':'CUBE'}
class BrowserToolTests(unittest.TestCase):
 def setUp(self):self.records=[];self.meta=[]
 def tearDown(self):
  for table,key in reversed(self.records):
   row=native.get(table,key,USER)
   if row:native.save(table,key,{},row['version'],native.definition(table)['token'],USER,'delete')
  with connect() as db,db.cursor() as q:
   tables=list(reversed(sd.TABLES));tables.remove('AZ1333');tables.insert(0,'AZ1333')
   for table in tables:
    spec=sql_storage.definition(m.source(table)['id'])
    for prefix in self.meta:q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[prefix+'%'])
   for prefix in self.meta:q.execute('DELETE FROM azJavaClass WHERE TRIM(__legacy_key) LIKE %s',['EDIT'+prefix+'%'])
   q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[USER['username']])
  m.CACHE.clear();native.invalidate();frames.CACHE.clear()
 def create(self,table,**values):
  spec=native.definition(table);by={c['name']:c['code'] for c in spec['columns']};values.setdefault('sample_code','BT-'+uuid.uuid4().hex[:15]);r=native.save(table,'',{by[k]:v for k,v in values.items()},None,spec['token'],USER);self.records.append((table,r['key']));return r['key']
 def body(self,table,keys,operation='delete',**extra):
  # Scope resolution is tested separately; use a minimal registered route here.
  return {'route':'TEST_ROUTE','operation':operation,'keys':keys,**extra}
 def context(self,table):
  return patch('erp.navigation.graph',return_value={'routes':{'TEST_ROUTE':{'id':'TEST_ROUTE','kind':'browser','table':table,'browser':table+'MASTER'}}})
 def run_tool(self,body):
  preview=tools.preview(USER,body);self.assertFalse(preview['blocked'],preview);return tools.execute(USER,{**body,'token':preview['token'],'reviewedDetachments':preview.get('detachedLinks',[])})
 def test_nonstudio_cannot_preview_or_execute(self):
  body=self.body('AZ1791',['1'])
  for fn in [tools.preview,tools.execute]:
   with self.assertRaises(PermissionError):fn({**USER,'studio':False},body)
  self.assertIsNone(tools.capabilities('AZ1791',{**USER,'studio':False}))
 def test_native_auto_clone_and_delete_without_copying_references(self):
  parent=self.create('AZ1791',name='Browser tool original');child=self.create('AZ1792',parent_id=parent,name='Unowned reference')
  with self.context('AZ1791'):
   body=self.body('AZ1791',[parent],'clone',overrides={'A001':'BT-CLONE-'+uuid.uuid4().hex[:12]});preview=tools.preview(USER,body);self.assertEqual(preview['total'],1)
   result=self.run_tool(body);clone=result['cloned'];self.records.append(('AZ1791',clone));self.assertNotEqual(clone,parent)
   self.assertEqual(native.get('AZ1791',clone,USER)['native']['name'],'Browser tool original')
   blocked=tools.preview(USER,self.body('AZ1791',[parent]));self.assertTrue(any('referencing' in reason for reason in blocked['blocked']))
   self.assertTrue(native.get('AZ1791',parent,USER));self.assertTrue(native.get('AZ1792',child,USER))
   result=self.run_tool(self.body('AZ1791',[clone]));self.assertEqual(result['deleted'],1);self.assertIsNone(native.get('AZ1791',clone,USER))
 def test_selection_filter_rejects_forged_or_missing_keys(self):
  first=self.create('AZ1791',name='Allowed');second=self.create('AZ1791',name='Outside')
  with self.context('AZ1791'):
   body=self.body('AZ1791',[second],query={'rules':[{'field':'AZ1791A002','path':[],'op':'eq','value':'Allowed'}]})
   with self.assertRaises(PermissionError):tools.preview(USER,body)
 def test_clone_trims_legacy_text_without_rewriting_original(self):
  parent=self.create('AZ1791',name='Original');spec=native.definition('AZ1791');old=' \t Legacy name \t '
  condition,args=native.where_key(spec,parent)
  with connect() as db,db.cursor() as q:q.execute('UPDATE '+native.ident(spec['sqlName'])+' SET name=%s WHERE '+condition,[old,*args])
  with self.context('AZ1791'):
   result=self.run_tool(self.body('AZ1791',[parent],'clone',overrides={'A001':'TRIM-'+uuid.uuid4().hex[:12]}))
  self.records.append(('AZ1791',result['cloned']))
  self.assertEqual(native.get('AZ1791',result['cloned'],USER)['native']['name'],'Legacy name')
  self.assertEqual(native.get('AZ1791',parent,USER)['native']['name'],old)
 def test_delete_is_atomic_when_one_root_is_referenced(self):
  first=self.create('AZ1791',name='Free');second=self.create('AZ1791',name='Referenced');self.create('AZ1792',parent_id=second,name='Reference')
  with self.context('AZ1791'):
   body=self.body('AZ1791',[first,second]);preview=tools.preview(USER,body);self.assertFalse(preview['canExecute'])
   with self.assertRaises(ValueError):tools.execute(USER,{**body,'token':preview['token']})
  self.assertTrue(native.get('AZ1791',first,USER));self.assertTrue(native.get('AZ1791',second,USER))
 def test_stale_preview_rejected(self):
  key=self.create('AZ1791',name='Before')
  with self.context('AZ1791'):
   body=self.body('AZ1791',[key]);preview=tools.preview(USER,body);row=native.get('AZ1791',key,USER);spec=native.definition('AZ1791');code=next(c['code'] for c in spec['columns'] if c['name']=='name');native.save('AZ1791',key,{code:'After'},row['version'],spec['token'],USER)
   with self.assertRaises(native.Conflict):tools.execute(USER,{**body,'token':preview['token']})
 def test_metadata_clone_copies_owned_fields_and_objects_then_deletes(self):
  cid='AZ1792BTORIG';clone='AZ1792BTCLON';self.meta.extend([cid,clone]);self.assertFalse(m.records('AZ1039',keys=[cid]))
  field={'id':'new:f','field':'AZ1792A002','label':'Clone me','control':'INPUTE','x':101,'y':93,'labelX':10,'labelY':93,'descX':350,'descY':93,'width':20,'rows':4,'enabled':True,'unpinned':True,'helpContent':'Copied help'}
  panel={'id':'new:p','title':'Copied panel','description':'Copied panel','kind':'horizontal','x':0,'y':0,'width':600,'height':300,'border':'LINE_BORDER'}
  doc={'id':cid,'title':'Browser clone fixture','new':True,'width':1000,'height':760,'header':cid,'tabs':[],'buttons':[],'screens':{cid:{'id':cid,'title':'Clone source','fields':[field],'panels':[panel],'browsers':[]}},'base':{}}
  sd.save(USER,{'document':doc,'base':{}})
  # Exercise a field pointing at another owned row that is inserted later.
  field_row=m.records('AZ1333',prefix=cid)[0];panel_row=m.records('AZ1633',prefix=cid)[0];field_spec=tools.ds.definition('AZ1333')
  with connect() as db,db.cursor() as q:q.execute('UPDATE '+native.ident(field_spec['sqlName'])+' SET '+native.ident(tools.column(field_spec,'A039'))+'=%s WHERE __legacy_key=%s',[int(panel_row['key_text'][12:]),field_row['key_text']])
  with self.context('AZ1033'):
   body=self.body('AZ1033',[cid],'clone',newKey='BTCLON');preview=tools.preview(USER,body);self.assertGreaterEqual(preview['total'],3)
   result=self.run_tool(body);self.assertEqual(result['cloned'],clone);fields=m.records('AZ1333',prefix=clone);self.assertEqual(len(fields),1);self.assertEqual(fields[0]['strings'][90].strip(),'Copied help');self.assertEqual(fields[0]['key_text'][12:],m.records('AZ1333',prefix=cid)[0]['key_text'][12:]);self.assertEqual(len(m.records('AZ1633',prefix=clone)),1);self.assertEqual(int(fields[0]['strings'][39]),int(panel_row['key_text'][12:]))
   self.run_tool(self.body('AZ1033',[clone]));self.assertFalse(m.records('AZ1033',keys=[clone]));self.assertFalse(m.records('AZ1333',prefix=clone));self.assertTrue(m.records('AZ1033',keys=[cid]))
 def test_schema_dictionary_requires_schema_maintenance(self):
  for table in ['AZ1001','AZ1002']:
   actions={a['operation']:a for a in tools.capabilities(table,USER)};self.assertTrue(actions['clone']['reason']);self.assertIsNone(actions['delete']['reason'])

 def test_multi_delete_success_and_trace(self):
  keys=[self.create('AZ1791',name='Delete batch') for i in range(2)]
  with self.context('AZ1791'):
   result=self.run_tool(self.body('AZ1791',keys));self.assertEqual(result['deleted'],2)
  self.assertTrue(all(native.get('AZ1791',key,USER) is None for key in keys))
 def test_clone_unique_conflict_rolls_back(self):
  key=self.create('AZ1791',name='Clone conflict');code=native.get('AZ1791',key,USER)['native']['sample_code']
  with self.context('AZ1791'):
   body=self.body('AZ1791',[key],'clone',overrides={'A001':code});preview=tools.preview(USER,body)
   with self.assertRaises(ValueError):tools.execute(USER,{**body,'token':preview['token']})
  self.assertEqual(query('SELECT COUNT(*) n FROM '+native.ident(native.definition('AZ1791')['sqlName'])+' WHERE sample_code=%s',[code])[0]['n'],1)
 def test_search_scope_and_native_operation_flags(self):
  key=self.create('AZ1791',name='Search target')
  with self.context('AZ1791'):
   with self.assertRaises(PermissionError):tools.preview(USER,self.body('AZ1791',[key],q='no such name'))
  spec=tools.ds.definition('AZ1791')
  with self.assertRaises(PermissionError):tools.allowed({**spec,'allowDelete':False},USER,'delete')
  with self.assertRaises(PermissionError):tools.allowed({**spec,'allowCreate':False},USER,'clone')

 def test_delete_mobile_detaches_counterpart_and_checks_its_version(self):
  desktop='AZ1792BTVDSK';mobile='AZ1792BTVMOB';self.meta.extend([desktop,mobile])
  for cid in [desktop,mobile]:
   self.assertFalse(m.records('AZ1039',keys=[cid]))
   doc={'id':cid,'title':'Variant deletion fixture','new':True,'width':1000,'height':760,'header':cid,'tabs':[],'buttons':[],'screens':{cid:{'id':cid,'title':'Variant fixture','fields':[],'panels':[],'browsers':[]}},'base':{}}
   sd.save(USER,{'document':doc,'base':{}})
  with connect() as db,db.cursor() as q:
   q.execute('UPDATE azJavaFrame SET alternateFrameId=%s WHERE __legacy_key=%s',[mobile[6:],desktop])
   q.execute('UPDATE azJavaFrame SET alternateFrameId=%s WHERE __legacy_key=%s',[desktop[6:],mobile])
  with self.context('AZ1039'):
   together=tools.preview(USER,self.body('AZ1039',[desktop,mobile]));self.assertTrue(together['canExecute']);self.assertFalse(together['detachedLinks'])
   body=self.body('AZ1039',[mobile]);preview=tools.preview(USER,body);self.assertTrue(preview['canExecute']);self.assertEqual(preview['total'],2);self.assertEqual(preview['detachedLinks'][0]['key'],desktop)
   self.assertTrue(m.records('AZ1039',keys=[mobile]))
   with connect() as db,db.cursor() as q:q.execute('UPDATE azJavaFrame SET javaFrameDesc=%s WHERE __legacy_key=%s',['Changed counterpart',desktop])
   with self.assertRaises(native.Conflict):tools.execute(USER,{**body,'token':preview['token']})
   refreshed=tools.preview(USER,body)
   with self.assertRaisesRegex(native.Conflict,'review'):tools.execute(USER,{**body,'token':refreshed['token']})
   original=tools.persist
   def fail_delete(q,table,values,key_values=None,operation='save'):
    if operation=='delete':raise ValueError('Injected deletion failure')
    return original(q,table,values,key_values,operation)
   with patch('erp.browser_tools.persist',side_effect=fail_delete):
    with self.assertRaisesRegex(ValueError,'Injected'):tools.execute(USER,{**body,'token':refreshed['token'],'reviewedDetachments':refreshed['detachedLinks']})
   self.assertEqual(m.records('AZ1039',keys=[desktop])[0]['strings'][38],mobile[6:]);self.assertTrue(m.records('AZ1039',keys=[mobile]))
   result=self.run_tool(body);self.assertEqual(result['detachedLinks'],1)
   survivor=m.records('AZ1039',keys=[desktop])[0];self.assertFalse(survivor['strings'][38].strip());self.assertEqual(survivor['strings'][1].strip(),'Changed counterpart');self.assertFalse(m.records('AZ1039',keys=[mobile]))

 def test_opt_in_reference_clearing_preserves_referring_record(self):
  source='AZ1792BTRSRC';target='AZ1792BTRDST';self.meta.extend([source,target])
  for cid in [source,target]:
   self.assertFalse(m.records('AZ1039',keys=[cid]))
   doc={'id':cid,'title':'Reference clearing fixture','new':True,'width':1000,'height':760,'header':cid,'tabs':[],'buttons':[],'screens':{cid:{'id':cid,'title':'Reference fixture','fields':[],'panels':[],'browsers':[]}},'base':{}}
   sd.save(USER,{'document':doc,'base':{}})
  with connect() as db,db.cursor() as q:q.execute('UPDATE azJavaFrame SET swapFrame=%s WHERE __legacy_key=%s',[target[6:],source])
  with self.context('AZ1039'):
   body=self.body('AZ1039',[target]);blocked=tools.preview(USER,body);self.assertFalse(blocked['canExecute']);self.assertTrue(any(source in reason for reason in blocked['blocked']))
   opted={**body,'clearReferences':True}
   with self.assertRaises(native.Conflict):tools.execute(USER,{**opted,'token':blocked['token']})
   reviewed=tools.preview(USER,opted);self.assertTrue(reviewed['canExecute']);self.assertEqual(reviewed['detachedLinks'][0]['field'],'A037');self.assertEqual(reviewed['detachedLinks'][0]['key'],source)
   result=self.run_tool(opted);self.assertEqual(result['deleted'],1);self.assertEqual(result['detachedLinks'],1);self.assertFalse(m.records('AZ1039',keys=[target]))
   survivor=m.records('AZ1039',keys=[source])[0];self.assertFalse(survivor['strings'][37].strip());self.assertEqual(survivor['strings'][1].strip(),'Reference clearing fixture')
 def test_reference_clearing_does_not_blank_required_sql_links(self):
  parent=self.create('AZ1791',name='Required parent');child=self.create('AZ1792',parent_id=parent,name='Required child')
  with self.context('AZ1791'):
   body=self.body('AZ1791',[parent],clearReferences=True);review=tools.preview(USER,body);self.assertFalse(review['canExecute']);self.assertTrue(any('required' in r for r in review['blocked']))
   with self.assertRaises(ValueError):tools.execute(USER,{**body,'token':review['token']})
  self.assertTrue(native.get('AZ1791',parent,USER));self.assertEqual(str(native.get('AZ1792',child,USER)['native']['parent_id']),parent)
 def test_clear_anchor_respects_identity_and_field_permissions(self):
  spec=tools.ds.definition('AZ1792')
  self.assertIsNone(tools.reference_clear_value(spec,{'local':['child_id'],'physical':True}))
  self.assertIsNone(tools.reference_clear_value(spec,{'local':['parent_id'],'physical':True}))
  c,value=tools.reference_clear_value(spec,{'local':['name'],'physical':False});self.assertEqual(value,'');self.assertEqual(c['code'],'A002')
  mirrored=copy.deepcopy(spec);mirrored['columns'].append({'name':'key_mirror','code':'A000','nullable':True,'readOnly':False,'sensitive':False,'sqlType':'varchar(60)'})
  self.assertIsNone(tools.reference_clear_value(mirrored,{'local':['key_mirror'],'physical':False}))
  protected=copy.deepcopy(spec)
  for c in protected['columns']:
   if c['name']=='name':c['readOnly']=True
  self.assertIsNone(tools.reference_clear_value(protected,{'local':['name'],'physical':False}))
