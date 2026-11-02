"""Real MySQL auto-increment lifecycle; isolated SQL fixture removed after test."""
import unittest,uuid,json
from unittest.mock import patch
from erp import native,frames
from erp.db import connect,query
from test_frames import field,frame,dictionary

USER={'username':'generated-key-test','studio':True,'group':'Z'}
class GeneratedKeyTests(unittest.TestCase):
 def test_new_save_reopen_and_update_keep_database_generated_id(self):
  name='test_generated_'+uuid.uuid4().hex[:16]
  with connect() as db,db.cursor() as q:
   q.execute('CREATE TABLE `'+name+'` (id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY, title VARCHAR(80) NOT NULL)');db.commit()
  cols=[{'code':'C000','field':'AA9001C000','name':'id','label':'ID','sqlType':'bigint','nullable':False,'extra':'auto_increment','readOnly':False}, {'code':'A001','field':'AA9001A001','name':'title','label':'Title','sqlType':'varchar(80)','nullable':False}]
  spec={'table':'AA9001','sqlName':name,'columns':cols,'primaryKey':['C000'],'token':'fixture','access':{'read':'studio','write':'studio'},'allowCreate':True,'allowDelete':True}
  keyfield=field('AA9001','C000',nativeColumn=True,keyPolicy={'autoIncrement':True},default={'expression':'123','force':True,'legacy':''})
  model=frame([keyfield,field('AA9001','A001',nativeColumn=True)])
  defs=[dictionary('AA9001',c['code']) for c in cols]
  for d,c in zip(defs,cols):
   d['strings'][3]=c['name']
  try:
   with patch.object(native,'definition',return_value=spec),patch.object(frames.m,'records',return_value=defs),patch.object(frames.m,'source',return_value=None):
    fresh=frames.run(model,USER,event='new')
    self.assertIsNone(fresh['values']['AA9001C000']);self.assertFalse(fresh['controls'][keyfield['id']]['enabled']);self.assertEqual(fresh['controls'][keyfield['id']]['valueHint'],'Assigned on save')
    self.assertEqual(query('SELECT COUNT(*) n FROM `'+name+'`')[0]['n'],0)
    # Even a forged explicit ID cannot override database key allocation.
    saved=native.save('AA9001','',{'AA9001C000':9999,'AA9001A001':'First'},None,'fixture',USER)
    self.assertEqual(saved['key'],'1');self.assertEqual(query('SELECT COUNT(*) n FROM `'+name+'`')[0]['n'],1)
    reopened=frames.run(model,USER,key=saved['key'])
    self.assertEqual(str(reopened['values']['AA9001C000']),'1');self.assertFalse(reopened['controls'][keyfield['id']]['enabled']);self.assertNotIn('valueHint',reopened['controls'][keyfield['id']])
    updated=native.save('AA9001',saved['key'],{'AA9001C000':2222,'AA9001A001':'Changed'},saved['record']['version'],'fixture',USER)
    self.assertEqual(updated['key'],'1');self.assertEqual(updated['record']['native']['title'],'Changed')
    # The blank generated value sent by an ordinary new form is accepted.
    second=native.save('AA9001','',{'AA9001C000':None,'AA9001A001':'Second'},None,'fixture',USER)
    self.assertEqual(second['key'],'2')
  finally:
   with connect() as db,db.cursor() as q:q.execute('DROP TABLE `'+name+'`');db.commit()
