"""Frame/child saves register Java-compatible classes, without a second Edit map."""
import unittest
from erp import metadata as m,native,frames,beans,screen_designer as designer,schema_authoring,record_creation,toolbar,screen_links,frame_classes,dictionary_schema as ds
from erp.db import connect,query
from register_native import Registrar
USER={'username':'FRAME_CLASS_TEST','studio':True,'group':'Z'}
CID='AZ1791CLTEST';MOBILE='AZ1791CLMOB1';CLONE='AZ1791CLCOPY';CLASS='EDIT'+CID;CUSTOM='CUSTOM_FRAME_CLASS_TEST'
class FrameClassRegistrationTests(unittest.TestCase):
 def setUp(self):
  if m.records('AZ1039',keys=[CID,MOBILE,CLONE]) or m.records('AZ1036',keys=[('EDIT'+c).ljust(60) for c in [CID,MOBILE,CLONE]]+[CUSTOM.ljust(60)]):raise RuntimeError('Frame class fixture occupied.')
  doc={'id':CID,'new':True,'title':'Frame registration fixture','header':CID,'tabs':[],'screens':{CID:{'id':CID,'title':'Content fixture','fields':[],'panels':[],'browsers':[]}},'buttons':[],'width':1100,'height':700}
  self.doc=designer.save(USER,{'document':doc,'base':{}})['document']
 def tearDown(self):
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[CID+'%'])
   for table in ['AZ1312','AZ1012','AZ1339','AZ1439','AZ1333','AZ1633','AZ1039','AZ1033']:
    source=m.source(table)
    if source:
     for cid in [CID,MOBILE,CLONE]:q.execute('DELETE FROM '+native.ident(ds.definition(table)['sqlName'])+' WHERE __legacy_key LIKE %s',[cid+'%'])
   q.execute('DELETE FROM azJavaClass WHERE TRIM(__legacy_key) IN (%s,%s,%s,%s)',[CLASS,'EDIT'+MOBILE,'EDIT'+CLONE,CUSTOM]);q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[USER['username'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def class_row(self):return m.records('AZ1036',keys=[CLASS.ljust(60)])[0]
 def remove_class(self):
  with connect() as db,db.cursor() as q:q.execute('DELETE FROM azJavaClass WHERE TRIM(__legacy_key)=%s',[CLASS]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def test_gui_creation_and_noop_save_register_class(self):
  r=self.class_row();self.assertEqual([s.strip() for s in r['strings'][2:5]],['AZ','1791','CLTEST']);self.assertEqual(r['strings'][15].strip(),'edit'+CID+'.java');self.assertEqual(m.records('AZ1039',keys=[CID])[0]['strings'][6].strip(),CLASS)
  self.remove_class();result=designer.save(USER,{'document':self.doc,'base':self.doc['base']})
  self.assertTrue(result['saved']);self.assertEqual(self.class_row()['strings'][1].strip(),'Frame registration fixture')
 def test_noop_save_does_not_rewrite_trimmed_class_key(self):
  before=m.source('AZ1036')['revision']
  designer.save(USER,{'document':self.doc,'base':self.doc['base']})
  self.assertEqual(m.source('AZ1036')['revision'],before)
 def test_generic_frame_save_updates_registration_description(self):
  f=frames.definition('AZ1039MASTER');v=frames.run(f,USER,CID);values={**v['values'],'AZ1039A001':'Updated frame title'}
  saved=beans.save_frame(f,USER,{'key':CID,'values':values,'recordKeys':v['recordKeys'],'recordVersions':v['recordVersions'],'metadataToken':f['cacheToken'],'selectedPanel':v['selectedPanel']})
  self.assertTrue(saved['saved']);self.assertEqual(self.class_row()['strings'][1].strip(),'Updated frame title')
 def test_content_child_save_repairs_missing_registration(self):
  self.remove_class()
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1333']);r=reg.record('AZ1333',CID+'000100');r['strings'][0]=r['key_text'];r['strings'][1]='Name';r['strings'][2:5]=['AZ','1791','A001'];r['strings'][30]='INPUTE';reg.put('AZ1333',r);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();self.assertEqual(frame_classes.class_target(self.class_row()),CID)
 def test_custom_class_and_implementation_are_preserved(self):
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1036','AZ1039']);r=reg.record('AZ1036',CUSTOM.ljust(60));r['strings'][0]=r['key_text'];r['strings'][1]='Custom label';r['strings'][2:5]=['AZ','1791','CLTEST'];r['strings'][15]='custom.Frame.java';reg.put('AZ1036',r)
   f=m.records('AZ1039',keys=[CID])[0];f['strings'][6]=CUSTOM;reg.put('AZ1039',f,replace=True);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();doc=designer.document(CID);doc['title']='Changed title';designer.save(USER,{'document':doc,'base':doc['base']})
  r=m.records('AZ1036',keys=[CUSTOM.ljust(60)])[0];self.assertEqual(r['strings'][1],'Custom label');self.assertEqual(r['strings'][15],'custom.Frame.java');self.assertEqual(m.records('AZ1039',keys=[CID])[0]['strings'][6],CUSTOM)
 def test_conflicting_canonical_class_rolls_back_frame_save(self):
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1036']);r=self.class_row();r['strings'][4]='MASTER';reg.put('AZ1036',r,replace=True);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();doc=designer.document(CID);doc['title']='Must not persist'
  with self.assertRaises(native.Conflict):designer.save(USER,{'document':doc,'base':doc['base']})
  self.assertEqual(m.records('AZ1039',keys=[CID])[0]['strings'][1],'Frame registration fixture');self.assertEqual(self.class_row()['strings'][4],'MASTER')
 def test_mobile_generation_uses_its_own_frame_class(self):
  from erp import frame_variants
  doc=designer.document(CID)
  result=frame_variants.create(USER,{'source':CID,'base':doc['base'],'id':MOBILE})
  row=m.records('AZ1039',keys=[MOBILE])[0];self.assertEqual(row['strings'][6],'EDIT'+MOBILE)
  cls=m.records('AZ1036',keys=[('EDIT'+MOBILE).ljust(60)])[0];self.assertEqual(frame_classes.class_target(cls),MOBILE)
 def test_browser_clone_registers_the_new_container(self):
  from erp import browser_tools
  from unittest.mock import patch
  route={'id':'CLASS_TEST','kind':'browser','table':'AZ1039','browser':'AZ1039MASTER'}
  body={'route':'CLASS_TEST','operation':'clone','keys':[CID],'newKey':CLONE[6:]}
  with patch('erp.navigation.graph',return_value={'routes':{'CLASS_TEST':route}}):
   preview=browser_tools.preview(USER,body);self.assertFalse(preview['blocked'],preview)
   result=browser_tools.execute(USER,{**body,'token':preview['token']});self.assertEqual(result['cloned'],CLONE)
  row=m.records('AZ1039',keys=[CLONE])[0];self.assertEqual(row['strings'][6],'EDIT'+CLONE)
  cls=m.records('AZ1036',keys=[('EDIT'+CLONE).ljust(60)])[0];self.assertEqual(frame_classes.class_target(cls),CLONE)
 def test_edit_and_field_link_resolve_from_class_without_legacy_map(self):
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1012','AZ1312']);h=reg.record('AZ1012',CID);h['strings'][0]=CID;h['strings'][1]='Class test tools';reg.put('AZ1012',h)
   t=reg.record('AZ1312',CID+'01');t['strings'][0]=t['key_text'];t['strings'][1]=t['strings'][2]='Edit';t['strings'][9]=CLASS;reg.put('AZ1312',t);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate();header={'strings':['']*150,'numbers':['0']*150};header['strings'][27]='CLTEST';t=m.records('AZ1312',keys=[CID+'01'])[0]
  a=toolbar.frame_actions(CID,USER,targets={},header=header,tools=[t])[0]
  self.assertEqual(a['containerKey'],CID);self.assertIsNone(a['reason']);self.assertTrue(a['requiresSelection']);self.assertEqual(screen_links.resolve('AZ1312A009',t['key_text'])['id'],CID)
  # A stale compatibility target cannot override the live class registration.
  a=toolbar.frame_actions(CID,USER,targets={t['key_text']:{'frame_id':'AZ1791MASTER','container_key':'AZ1791MASTER','tab_id':None}},header=header,tools=[t])[0]
  self.assertEqual(a['containerKey'],CID)
if __name__=='__main__':unittest.main()
