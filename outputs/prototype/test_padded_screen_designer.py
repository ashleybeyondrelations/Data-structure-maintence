"""Short fixed-width frame IDs work in GUI attachment, save and Details switching."""
import json,os,subprocess,unittest
from pathlib import Path
from erp import screen_designer as designer,metadata as m,native,dictionary_schema as ds,schema_authoring
from erp.db import connect
from register_native import Registrar
CID='AZ1791FXPAD';CONTENT='AZ1791PADFX';USER={'username':'PADDED_TEST','studio':True,'group':'Z'}
class PaddedScreenDesignerTests(unittest.TestCase):
 def setUp(self):
  if m.records('AZ1039',keys=[CID]) or m.records('AZ1033',keys=[CONTENT]) or m.records('AZ1036',keys=[('EDIT'+CID).ljust(60)]):raise RuntimeError('Padded frame fixture already exists.')
  self.addCleanup(self.cleanup)
  with connect() as db,db.cursor() as q:
   reg=Registrar(q,['AZ1033','AZ1039']);r=reg.record('AZ1033',CONTENT.ljust(12));r['strings'][0]=r['key_text'];r['strings'][1]='Padded content fixture';reg.put('AZ1033',r)
   r=reg.record('AZ1039',CID.ljust(12));r['strings'][0]=r['key_text'];r['strings'][1]='Padded container fixture';r['strings'][15]=CONTENT[6:];r['strings'][39]='Z';reg.put('AZ1039',r);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def cleanup(self):
  with connect() as db,db.cursor() as q:
   for table,prefix in [('AZ1439',CID.ljust(12)),('AZ1339',CID.ljust(12)),('AZ1039',CID),('AZ1333',CONTENT.ljust(12)),('AZ1633',CONTENT.ljust(12)),('AZ1033',CONTENT)]:q.execute('DELETE FROM '+native.ident(ds.definition(table)['sqlName'])+' WHERE __legacy_key LIKE %s',[prefix+'%'])
   q.execute('DELETE FROM azJavaClass WHERE TRIM(__legacy_key)=%s',['EDIT'+CID]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  schema_authoring.invalidate()
 def test_short_frame_drag_save_and_details_round_trip(self):
  originals={t:m.records(t,keys=[key])[0] for t,key in [('AZ1033',CONTENT),('AZ1039',CID)]}
  doc=designer.document(CID.ljust(12));self.assertEqual(doc['id'],CID);self.assertEqual(doc['screens'][CONTENT]['id'],CONTENT)
  designer.save(USER,{'document':doc,'base':doc['base']})
  for t,key in [('AZ1033',CONTENT),('AZ1039',CID)]:
   actual=m.records(t,keys=[key])[0];self.assertEqual(actual['key_text'],originals[t]['key_text']);self.assertEqual(actual['strings'],originals[t]['strings']);self.assertEqual(actual['numbers'],originals[t]['numbers'])
  drag='AA1001MAIN' if m.records('AZ1033',keys=['AA1001MAIN']) else CONTENT
  snapshot={table:[(r['key_text'],r['strings'],r['numbers']) for r in m.records(table,prefix=drag.ljust(12))] for table in ['AZ1033','AZ1333','AZ1633']}
  import test_sessions as sessions
  sessions.SessionTests.setUpClass()
  try:
   node=os.environ.get('ERP_NODE_BIN') or str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
   body={'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'container':CID,'content':CONTENT,'drag':drag}
   result=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps(body),capture_output=True,text=True,timeout=240)
   self.assertEqual(result.returncode,0,result.stdout+'\n'+result.stderr)
  finally:sessions.SessionTests.tearDownClass()
  self.assertEqual(snapshot,{table:[(r['key_text'],r['strings'],r['numbers']) for r in m.records(table,prefix=drag.ljust(12))] for table in snapshot})
  self.assertEqual(designer.document(CID)['tabs'][0]['screen'],drag)
if __name__=='__main__':unittest.main(verbosity=2)
