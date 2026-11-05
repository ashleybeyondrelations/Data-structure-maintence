"""Build interface preserves layouts, asks about additions, and scopes child lookups."""
import unittest,json,os,subprocess
from pathlib import Path
from unittest.mock import patch
from erp import metadata as m,native,dictionary_schema as ds,schema_authoring,table_keys,table_interface as interface,frames,embedded,toolbar,backend_calls,add_field
from erp.db import connect,query
from register_native import Registrar
PARENT='AZ1797';CHILD='AZ1798';USER={'username':'BUILD_TEST','studio':True,'group':'Z'}
class InterfaceScreenFieldPolicyTests(unittest.TestCase):
 def test_missing_notes_are_not_offered_as_screen_additions(self):
  columns=[{'code':'A001','field':'AA1001A001','label':'Description'},{'code':'MD01','field':'AA1001MD01','label':'Notes'}]
  with patch.object(interface,'checked_spec',return_value={'columns':columns,'title':'Test table'}),patch.object(interface.m,'records',side_effect=lambda table,**kwargs:[] if table=='AZ1318' else [{'key_text':'AA1001MASTER','strings':['']*28}]),patch.object(interface,'screen_controls',return_value=[]):
   proposal=interface.prepare('AA1001')
  self.assertEqual(proposal['screenFields'],[{'id':'A001','label':'Description'}])
  self.assertIn({'id':'MD01','label':'Notes'},proposal['browserFields'])
  self.assertEqual(len(columns),2)

class TableInterfaceTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  cls.tables=[PARENT,CHILD]
  if any(m.records('AZ1001',keys=[t]) for t in cls.tables):raise RuntimeError('Build interface fixture IDs occupied; refusing to overwrite.')
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1001'])
   for t in cls.tables:
    r=reg.record('AZ1001',t);r['strings'][0]=t;r['strings'][1]='Build fixture '+t;r['strings'][3]='_buildFixture'+t;reg.put('AZ1001',r)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
  from erp.schema_maintenance import update
  for t,parent in [(PARENT,None),(CHILD,PARENT)]:
   proposal=table_keys.plan(t,6,parent);table_keys.create(t,6,parent,proposal['token']);schema_authoring.synchronize(t);update(t)
 @classmethod
 def tearDownClass(cls):
  catalogs=['AZ1339','AZ1333','AZ1633','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1303','AZ1003','AZ1004','AZ1002']
  with connect() as db,db.cursor() as q:
   # Parent-owned lookup objects refer to the child table: remove all generated
   # UI metadata before dropping either table definition.
   for t in cls.tables:
    for catalog in catalogs[:-1]:q.execute('DELETE FROM '+native.ident(ds.definition(catalog)['sqlName'])+' WHERE __legacy_key LIKE %s',[t+'%'])
   for t in reversed(cls.tables):
    q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[t+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[t+'%']);q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+t])
    for catalog in ds.TABLES:
     columns={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[catalog])}
     if 'table_id' in columns:q.execute('DELETE FROM '+native.ident(catalog)+' WHERE table_id=%s',[t])
     elif 'field_id' in columns:q.execute('DELETE FROM '+native.ident(catalog)+' WHERE field_id LIKE %s',[t+'%'])
    for catalog in catalogs:q.execute('DELETE FROM '+native.ident(ds.definition(catalog)['sqlName'])+' WHERE __legacy_key LIKE %s',[t+'%'])
    q.execute('DELETE FROM azJavaClass WHERE TRIM(__legacy_key)=%s',['EDIT'+t+'MASTER']);q.execute('DELETE FROM azTable WHERE __legacy_key=%s',[t]);q.execute('DROP TABLE IF EXISTS '+native.ident('_buildFixture'+t))
   q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[USER['username']]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def save(self,table,**values):
  spec=native.definition(table);return native.save(table,'',{table+c:v for c,v in values.items()},None,spec['token'],USER)['key']
 def test_build_tools_skip_additions_and_scoped_child_lookup(self):
  self.assertFalse(interface.prepare(PARENT)['existingScreen']);self.assertFalse(interface.prepare(PARENT)['existingBrowser'])
  # An occupied default-action slot is user data, not a place to overwrite.
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1012','AZ1312']);h=reg.record('AZ1012',PARENT+'MASTER');h['strings'][0]=h['key_text'];h['strings'][1]='Custom toolbar';reg.put('AZ1012',h)
   t=reg.record('AZ1312',PARENT+'MASTER99');t['strings'][0]=t['key_text'];t['strings'][1]=t['strings'][2]='Custom default';reg.put('AZ1312',t);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();interface.generate(PARENT);interface.generate(CHILD)
  self.assertEqual(m.records('AZ1312',keys=[PARENT+'MASTER99'])[0]['strings'][2],'Custom default')
  self.assertFalse(query('SELECT 1 FROM app_menu_nodes WHERE node_id IN (%s,%s)',['APP:TABLE:'+PARENT,'APP:TABLE:'+CHILD]))
  buttons=m.records('AZ1339',prefix=PARENT+'MASTER');self.assertIn('SAVE_RECORD',[r['strings'][14].strip() for r in buttons])
  tools=m.records('AZ1312',prefix=PARENT+'MASTER');actions=toolbar.frame_actions(PARENT+'MASTER',USER,tools=tools)
  self.assertTrue(any(a.get('create') and a.get('containerKey')==PARENT+'MASTER' for a in actions));self.assertTrue(any(not a.get('create') and a.get('containerKey')==PARENT+'MASTER' for a in actions))
  self.assertFalse(any(a['kind']=='browser-tool' for a in actions))
  studio=toolbar.frame_actions(PARENT+'MASTER',USER,tools=tools,tool_tab='STUDIO')
  self.assertEqual({a.get('studioOperation') for a in studio if a['kind']=='browser-tool'},{'clone','delete'})
  # Rebuilding repairs an earlier generated default-tab tool in place.
  clone=next(r for r in tools if r['strings'][9].strip()=='WEB:BROWSER:CLONE');clone_id=clone['key_text']
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1312']);clone['strings'][90]='TOOLBAR';reg.put('AZ1312',clone,replace=True);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();interface.generate(PARENT)
  repaired=m.records('AZ1312',prefix=PARENT+'MASTER');self.assertEqual(next(r for r in repaired if r['key_text']==clone_id)['strings'][90],'STUDIO')
  self.assertEqual(sum(r['strings'][9].strip()=='WEB:BROWSER:CLONE' for r in repaired),1)
  self.assertEqual(m.records('AZ1036',keys=[('EDIT'+PARENT+'MASTER').ljust(60)])[0]['strings'][4].strip(),'MASTER')
  parent=self.save(PARENT,C000='ONE',A001='First parent');self.save(PARENT,C000='TWO',A001='Other parent');child=self.save(CHILD,C000='ONE',C001='CHILD1',A001='Included child');self.save(CHILD,C000='TWO',C001='CHILD2',A001='Excluded child')
  frame=frames.definition(PARENT+'MASTER');item=next(b for s in frame['screens'].values() for b in s.get('embeddedBrowsers',[]));result=embedded.rows(frame,USER,{'key':parent,'object':item['id']})
  self.assertEqual([r['key'] for r in result['rows']],[child]);self.assertEqual(result['scope'],{CHILD+'C000':'ONE'})
  # Existing fields, custom placements and Save buttons must not be overwritten.
  before=m.records('AZ1333',prefix=PARENT+'MASTER');original=before[0]
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1333']);original['numbers'][90]='333';reg.put('AZ1333',original,replace=True);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
  field=add_field.create(PARENT,'Extra value',24,'C0')['field']
  from erp.schema_maintenance import update
  schema_authoring.synchronize(PARENT);update(PARENT)
  route={'table':'AZ1001','browser':'AZ1001MASTER'};launch={'key':PARENT,'action':{'callExpression':'call("DATA_MAINTENANCE:GENERATE_INTERFACE", azTable)'}}
  proposal=backend_calls.toolbar_call(route,launch,USER)['value'];self.assertEqual(proposal['interaction'],'tableInterface');self.assertIn(field['id'],[f['id'] for f in proposal['screenFields']])
  backend_calls.toolbar_call(route,launch,USER,{'kind':'tableInterface','stage':'build','addScreenFields':False,'addBrowserFields':False})
  self.assertEqual(len(m.records('AZ1333',prefix=PARENT+'MASTER')),len(before));self.assertTrue(interface.prepare(PARENT)['screenFields'])
  backend_calls.toolbar_call(route,launch,USER,{'kind':'tableInterface','stage':'build','addScreenFields':True,'addBrowserFields':True})
  self.assertEqual(interface.prepare(PARENT)['screenFields'],[]);self.assertEqual(interface.prepare(PARENT)['browserFields'],[])
  self.assertEqual(m.records('AZ1333',keys=[original['key_text']])[0]['numbers'][90],'333')
  counts={t:len(m.records(t,prefix=PARENT)) for t in ['AZ1439','AZ1633','AZ1339','AZ1312']};interface.generate(CHILD);interface.generate(PARENT)
  self.assertEqual(counts,{t:len(m.records(t,prefix=PARENT)) for t in counts})
  # Exercise the actual browser-toolbar request/response path, not just the dialog function.
  ui_field=add_field.create(PARENT,'UI extra value',24,'C0')['field'];schema_authoring.synchronize(PARENT);update(PARENT)
  import test_sessions as sessions
  sessions.SessionTests.setUpClass()
  try:
   node=os.environ.get('ERP_NODE_BIN') or str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
   from erp import navigation
   route=next(r['id'] for r in navigation.graph(USER)['routes'].values() if r['kind']=='browser' and r['table']=='AZ1001' and r['browser']=='AZ1001MASTER' and not r.get('reason'))
   body={'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'table':PARENT,'field':ui_field['id'],'route':route}
   run=subprocess.run([node,str(Path(__file__).with_name('test_table_interface_ui.cjs'))],input=json.dumps(body),capture_output=True,text=True,timeout=300)
   self.assertEqual(run.returncode,0,run.stdout+'\n'+run.stderr)
   self.assertEqual(interface.prepare(PARENT)['screenFields'],[])
   self.assertEqual(len(m.records('AZ1312',prefix=PARENT+'MASTER')),counts['AZ1312'])
  finally:sessions.SessionTests.tearDownClass()
  self.assertFalse(query('SELECT 1 FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+PARENT]))
  with self.assertRaises(ValueError):interface.generate(PARENT,'false',True)
  with self.assertRaises(ValueError):backend_calls.toolbar_call(route,launch,USER,[])
if __name__=='__main__':unittest.main(verbosity=2)
