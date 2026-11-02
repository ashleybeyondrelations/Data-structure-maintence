"""Real native metadata, menu designer, HTTP filtering and selection-scope regression."""
import copy,json,unittest,urllib.error
from erp import metadata as m,navigation as nav,menu_designer as designer,production,native
from erp.db import connect,query
from register_native import Registrar
import test_sessions as sessions
PAGE='APP:PRODUCTION_REGRESSION'
PREFIX='SYSTEM      '
class MenuProductionTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  sessions.SessionTests.setUpClass()
  cls.client=sessions.Client();cls.user=cls.client.login(sessions.SessionTests.users['admin'],sessions.SessionTests.password)[0]['user']
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    template=m.records('MF4317')[0];reg=Registrar(q,['MF4317'])
    for item,group in [('TST1','SYSTEM'),('TST2','BROW BUTTONS')]:
     row={'strings':['']*len(template['strings']),'numbers':['0']*len(template['numbers'])};row['key_text']=PREFIX+item;row['strings'][0]=row['key_text'];row['strings'][1]='Production filter regression';row['strings'][2:11]=['MF','4317','MASTER','',"productionBrowserId='"+group+"' AND",'MASTER','','',''];row['numbers'][28]='0';reg.put('MF4317',row)
    reg.finish()
    q.execute("INSERT INTO app_menu_nodes(node_id,node_kind,title,parent_id,source_system,active) VALUES(%s,'page','Production regression',NULL,'app',TRUE)",[PAGE])
    q.execute("INSERT INTO app_menu_nodes(node_id,node_kind,title,parent_id,target_menu_id,source_system,active) VALUES(%s,'menu','Production regression','APP:ROOT',%s,'app',TRUE)",[PAGE+':open',PAGE])
    for item in ['TST1','TST2']:
     q.execute("INSERT INTO app_menu_nodes(node_id,node_kind,title,parent_id,browser_module,browser_table,browser_id,parameters,source_system,active) VALUES(%s,'browser',%s,%s,'MF',4317,'MASTER',%s,'app',TRUE)",[PAGE+':'+item,item,PAGE,json.dumps({'productionReference':{'group':'SYSTEM','item':item},'toolbar':'MASTER'})])
    db.commit()
   except BaseException:db.rollback();sessions.SessionTests.tearDownClass();raise
  m.CACHE.clear();native.invalidate()
 @classmethod
 def tearDownClass(cls):
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM app_menu_nodes WHERE node_id IN (%s,%s,%s)',[PAGE+':TST1',PAGE+':TST2',PAGE+':open']);q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',[PAGE]);q.execute('DELETE FROM mfProBrowserItems WHERE productionBrowserId=%s AND proBrowserItemsId IN (%s,%s)',['SYSTEM','TST1','TST2'])
  m.CACHE.clear();native.invalidate();sessions.SessionTests.tearDownClass()
 def route(self,item):return nav.graph(self.user)['routes'][PAGE+':'+item]
 def test_same_layout_menu_routes_keep_distinct_production_filters(self):
  first,second=self.route('TST1'),self.route('TST2');self.assertEqual(first['browser'],second['browser']);self.assertNotEqual(first['productionKey'],second['productionKey'])
  for item,group in [('TST1','SYSTEM'),('TST2','BROW BUTTONS')]:
   data=self.client.request('/api/browser/query',{'route':PAGE+':'+item})[0]
   self.assertGreater(data['total'],0)
   self.assertTrue(all(r['key'][:12].strip()==group for r in data['rows']))
 def test_toolbar_scope_rejects_record_outside_filter(self):
  with self.assertRaises(PermissionError):production.require_members(self.route('TST1'),['BROW BUTTONS0100'])
 def test_designer_updates_reference_and_preserves_other_launch_options(self):
  before=designer.document(PAGE);body=copy.deepcopy(before);button=body['groups'][0]['buttons'][0];button['parameters']['productionReference']={'group':'SYSTEM','item':'TST2'}
  try:
   saved=designer.save(self.user,{'pages':[body]})['pages'][0];updated=next(b for b in saved['groups'][0]['buttons'] if b['id']==button['id']);self.assertEqual(updated['parameters']['toolbar'],'MASTER');self.assertEqual(updated['parameters']['productionReference']['item'],'TST2')
  finally:
   restored=designer.document(PAGE);original={b['id']:b for b in before['groups'][0]['buttons']}
   for b in restored['groups'][0]['buttons']:b['parameters']=original[b['id']]['parameters']
   designer.save(self.user,{'pages':[restored]})
 def test_omitted_options_preserve_saved_reference(self):
  before=designer.document(PAGE);doc=copy.deepcopy(before);button=doc['groups'][0]['buttons'][0];button.pop('parameters');button['title']='Caption only edit'
  try:
   saved=designer.save(self.user,{'pages':[doc]})['pages'][0];updated=next(b for b in saved['groups'][0]['buttons'] if b['id']==button['id']);original=next(b for b in before['groups'][0]['buttons'] if b['id']==button['id']);self.assertEqual(updated['parameters'],original['parameters'])
  finally:
   restore=designer.document(PAGE)
   for b in restore['groups'][0]['buttons']:b['title']=next(o for o in before['groups'][0]['buttons'] if o['id']==b['id'])['title']
   designer.save(self.user,{'pages':[restore]})
 def test_wrong_browser_reference_cannot_be_saved(self):
  doc=designer.document(PAGE);doc['groups'][0]['buttons'][0]['parameters']['productionReference']={'group':'SYSTEM','item':'0030'}
  with self.assertRaisesRegex(ValueError,'for this browser'):designer.save(self.user,{'pages':[doc]})
 def test_missing_item_is_disabled_not_unfiltered(self):
  with connect() as db,db.cursor() as q:q.execute('UPDATE app_menu_nodes SET parameters=%s WHERE node_id=%s',[json.dumps({'productionReference':{'group':'SYSTEM','item':'ZZZZ'}}),PAGE+':TST1'])
  try:
   graph=nav.graph(self.user);self.assertNotIn(PAGE+':TST1',graph['routes']);item=next(i for i in graph['pages'][PAGE]['items'] if i['id']==PAGE+':TST1');self.assertEqual(item['kind'],'unavailable')
  finally:
   with connect() as db,db.cursor() as q:q.execute('UPDATE app_menu_nodes SET parameters=%s WHERE node_id=%s',[json.dumps({'productionReference':{'group':'SYSTEM','item':'TST1'},'toolbar':'MASTER'}),PAGE+':TST1'])
 def test_reference_is_a_literal_composite_identity(self):
  for ref in [{}, {'selected':True},{'group':'SYSTEM','item':'x'*5},'SYSTEM:0030']:
   with self.assertRaises(ValueError):production.validate_reference(ref)
if __name__=='__main__':unittest.main(verbosity=2)
