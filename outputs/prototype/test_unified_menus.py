import json,subprocess,sys,unittest
from unittest.mock import patch
from pathlib import Path
import pymysql
from erp import menu_generator,navigation as nav,metadata as m
from erp.db import connect,query,ROOT
from generate_menus import panel_groups,panel_pages,frame_link

def fixture():
 def row(key,kind,title,parent,**kw):
  r=dict(node_id=key,node_kind=kind,title=title,parent_id=parent,required_group='',source_system='java',permission_flag=None,feature_id=None,parameters={},disabled_reason=None,target_menu_id=None,browser_key=None,container_key=None,sort_order=0,source_panel=None);r.update(kw);return r
 return [row('ROOT','page','Applications','ROOT',source_system='app'),row('P','group','Sales','ROOT'),row('B','browser','Browse','P',browser_key='AA9001MASTER')]

class UnifiedMenuTests(unittest.TestCase):
 def test_archived_browser_and_frame_are_disabled_without_launch_routes(self):
  for kind in ['browser','frame']:
   rows=fixture();rows[-1].update(node_kind=kind,container_key='AA9001MASTER')
   _,pages,routes=menu_generator.render(rows,{'group':'Z','studio':True,'menuFlags':{}},{},lambda _:self.fail('Archived browser was resolved'),{}, {'AA9001':'Legacy notes have been archived.'})
   item=pages['ROOT']['items'][0]
   self.assertEqual(item['kind'],'unavailable');self.assertEqual(item['declaredKind'],kind)
   self.assertIn('archived',item['reason']);self.assertFalse(routes)
 def test_unavailable_browser_preserves_identity_without_exposing_a_route(self):
  user={'group':'Z','studio':True,'menuAccess':True,'menuFlags':{}}
  for reason in [None,'This browser layout is missing.']:
   rows=fixture();rows[-1]['source_system']='bdk';rows[-1]['disabled_reason']=reason
   _,pages,routes=menu_generator.render(rows,user,{},lambda _:self.fail('Unavailable browser was resolved'),{})
   item=pages['ROOT']['items'][0]
   self.assertEqual(item['kind'],'unavailable');self.assertEqual(item['declaredKind'],'browser')
   self.assertEqual(item['reason'],'This browser layout is missing.');self.assertNotIn('B',routes)
 def test_bdk_toolbar_override_reaches_browser_builder(self):
  rows=fixture();rows[-1]['parameters']={'toolbar':'ALTBAR'};header={'strings':['']*30,'numbers':['0']*150};calls=[]
  def builder(browser,parameters):calls.append((browser,parameters));return {'kind':'browser'}
  menu_generator.render(rows,{'group':'Z','studio':False,'menuAccess':True},{'AA9001MASTER':header},builder,{})
  self.assertEqual(calls,[('AA9001MASTER',{'toolbar':'ALTBAR'})])
 def test_panel_pages_keep_named_hierarchy_and_collapse_layout_wrappers(self):
  groups=[{'id':'WRAP','parent':'JAVA:Test','title':'','sourcePanel':'wrapper','sourceKey':'Test','sourceSha':'sha','order':0}, {'id':'PANEL','parent':'WRAP','title':'Orders','sourcePanel':'orders','sourceKey':'Test','sourceSha':'sha','order':1}]
  rows,owners=panel_pages('Test',groups,{'button':'PANEL'},[])
  page=next(r for r in rows if r['id']=='PANEL');link=next(r for r in rows if r['id']=='PANEL:open')
  self.assertEqual(page['kind'],'page');self.assertEqual(page['parent'],'JAVA:Test');self.assertEqual(link['menu'],'PANEL');self.assertEqual(owners['button'],'PANEL')
 def test_one_renderer_preserves_source_groups(self):
  rows=fixture();user={'group':'Z','studio':False,'menuAccess':True,'menuFlags':{}};header={'strings':['']*30,'numbers':['0']*150}
  root,pages,routes=menu_generator.render(rows,user,{'AA9001MASTER':header},lambda _: {'kind':'browser'},{});self.assertEqual(root,'ROOT');self.assertEqual(pages[root]['groups'][0]['title'],'Sales');self.assertEqual(list(routes),['B'])
 def test_parent_panel_gate_cannot_be_bypassed_by_direct_route(self):
  rows=fixture();rows[1]['permission_flag']='N017';user={'group':'Z','studio':True,'menuFlags':{}}
  _,_,routes=menu_generator.render(rows,user,{},lambda _: {},{});self.assertFalse(routes)
 def test_disabled_parent_and_unknown_actions_fail_closed(self):
  rows=fixture();rows[1]['disabled_reason']='Disabled group';user={'group':'Z','studio':True,'menuFlags':{}}
  _,_,routes=menu_generator.render(rows,user,{},lambda _: {},{});self.assertFalse(routes)
  rows=fixture();rows[-1]['node_kind']='unknown';_,pages,routes=menu_generator.render(rows,user,{},lambda _: {},{});self.assertFalse(routes);self.assertEqual(pages['ROOT']['items'][0]['kind'],'unavailable')
 def test_frame_launch_is_a_native_relation(self):
  rows=fixture();rows[-1].update(node_kind='frame',container_key='AA9001MASTER');user={'group':'Z','studio':True,'menuFlags':{}}
  _,_,routes=menu_generator.render(rows,user,{},lambda _: {},{});self.assertEqual(routes['B']['kind'],'frame');self.assertEqual(routes['B']['containerKey'],'AA9001MASTER')
 def test_legacy_custom_code_is_not_executed(self):
  self.assertEqual(frame_link('editMF4060PPO010 f=new editMF4060PPO010();'),('MF4060PPO010',False))
  self.assertEqual(frame_link('new editMF4050QUOTER(); newOrder.writeData();'),('MF4050QUOTER',True))
 def test_actual_workflow_panel_membership_is_preserved(self):
  rows=query("SELECT node_id,parent_id FROM app_menu_nodes WHERE node_id IN ('JAVA:Workflow3:buttonSales','JAVA:Workflow3:buttonPacking')")
  self.assertEqual(len(rows),2);self.assertNotEqual(rows[0]['parent_id'],rows[1]['parent_id'])
  self.assertTrue(all(':panel:' in r['parent_id'] for r in rows))
 def test_foreign_key_rejects_invented_frame_destination(self):
  row=query('SELECT node_id FROM app_menu_nodes WHERE container_id IS NOT NULL LIMIT 1')[0]
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    with self.assertRaises(pymysql.IntegrityError):q.execute("UPDATE app_menu_nodes SET container_module='ZZ',container_table=9999,container_id='NOPE' WHERE node_id=%s",(row['node_id'],))
   finally:db.rollback()
 def test_local_menu_edit_survives_source_regeneration(self):
  with connect() as db,db.cursor() as q:
   q.execute('SELECT title,local_override FROM app_menu_nodes WHERE node_id=%s',('JAVA:Workflow3:buttonSales',));original=q.fetchone()
   try:
    q.execute('UPDATE app_menu_nodes SET title=%s,local_override=TRUE WHERE node_id=%s',('Temporary menu override','JAVA:Workflow3:buttonSales'))
    subprocess.run([sys.executable,str(ROOT/'generate_menus.py')],capture_output=True,check=True)
    q.execute('SELECT title FROM app_menu_nodes WHERE node_id=%s',('JAVA:Workflow3:buttonSales',));self.assertEqual(q.fetchone()['title'],'Temporary menu override')
   finally:q.execute('UPDATE app_menu_nodes SET title=%s,local_override=%s WHERE node_id=%s',(original['title'],original['local_override'],'JAVA:Workflow3:buttonSales'))
 def test_runtime_reads_the_unified_table_and_live_edits(self):
  from erp.auth import legacy_profile
  user={**legacy_profile('PET010'),'studio':True};before=nav.graph(user);self.assertEqual(before['root'],'APP:ROOT');self.assertGreater(len([i for i in before['pages']['JAVA:Workflow3']['items'] if i['kind']=='menu']),5)
  with connect() as db,db.cursor() as q:
   q.execute('SELECT title FROM app_menu_nodes WHERE node_id=%s',('APP:ROOT',));title=q.fetchone()['title']
   try:
    q.execute('UPDATE app_menu_nodes SET title=%s WHERE node_id=%s',('Temporary root label','APP:ROOT'));after=nav.graph(user);self.assertEqual(after['pages']['APP:ROOT']['title'],'Temporary root label');self.assertNotEqual(before['version'],after['version'])
   finally:q.execute('UPDATE app_menu_nodes SET title=%s WHERE node_id=%s',(title,'APP:ROOT'))
if __name__=='__main__':unittest.main()
