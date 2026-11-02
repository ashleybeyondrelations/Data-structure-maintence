"""Save/switch/coordinate regression on an isolated two-screen metadata fixture."""
import json,os,shutil,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
import test_sessions as sessions
from erp import screen_designer as sd,metadata as m,native,sql_storage,frames
from erp.db import connect
CID='AZ1792EDTEST';TAB='AZ1792EDTAB';USER={'username':'EDITOR_SAVE_FIXTURE','studio':True,'group':'Z'}
if any(m.records('AZ1039',keys=[CID]) or m.records('AZ1033',keys=[key]) for key in [CID,TAB]):raise ValueError('Editor fixture exists; refusing to overwrite.')
sessions.SessionTests.setUpClass()
try:
 def field(code,x,y):return {'id':'new:'+code,'field':'AZ1792'+code,'label':code,'control':'INPUTN' if code.startswith('N') else 'INPUTE','x':x,'y':y,'labelX':24,'labelY':y,'descX':300,'descY':y,'width':15,'rows':4,'enabled':True,'unpinned':True}
 doc={'id':CID,'title':'Editor save regression','new':True,'width':1000,'height':760,'header':CID,'tabs':[{'id':'new:tab','title':'Second screen','screen':TAB,'order':0}],'buttons':[],'screens':{CID:{'id':CID,'title':'Fixture header','fields':[field('N001',83,76)],'panels':[],'browsers':[]},TAB:{'id':TAB,'title':'Fixture tab','fields':[field('A002',101,114)],'panels':[],'browsers':[]}},'base':{}}
 saved=sd.save(USER,{'document':doc,'base':{}})['document'];fid=saved['screens'][CID]['fields'][0]['id'];tid=saved['screens'][TAB]['fields'][0]['id']
 run=subprocess.run([os.environ.get('NODE') or shutil.which('node') or 'node',str(ROOT/'tools/check_editor_save.cjs')],input=json.dumps({'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'container':CID,'tab':TAB,'field':fid,'tabField':tid}),text=True,timeout=900)
 if run.returncode:raise RuntimeError('Editor save browser regression failed.')
 for key,expected in [(fid,[17,7,136,133]),(tid,[16,8,129,153])]:
  row=m.records('AZ1333',keys=[key])[0];assert [int(row['numbers'][i]) for i in [1,2,90,91]]==expected
 print('PASS: native SQL confirms both axes, integer Java grid values and exact web pixels after browser refresh.')
finally:
 with connect() as db,db.cursor() as q:
  for table in reversed(sd.TABLES):
   spec=sql_storage.definition(m.source(table)['id'])
   for prefix in [CID,TAB]:q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[prefix+'%'])
 sessions.SessionTests.tearDownClass();m.CACHE.clear();frames.CACHE.clear();native.invalidate()
