import json,subprocess,sys,os,shutil
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
sys.path.insert(0,str(ROOT/'outputs/prototype'))
from test_sessions import SessionTests
from erp import screen_designer as sd,metadata as m,native,sql_storage,frames
from erp.db import connect
USER={'username':'POSITION_FIXTURE','studio':True,'group':'Z'};CID='AZ1792PXTEST'
if m.records('AZ1039',keys=[CID]) or m.records('AZ1033',keys=[CID]):raise ValueError('Position fixture already exists; refusing to overwrite.')
SessionTests.setUpClass()
try:
 f={'id':'new:field','field':'AZ1792N001','label':'Parent','control':'INPUTN','x':83,'y':76,'labelX':24,'labelY':76,'descX':300,'descY':76,'width':12,'rows':4,'enabled':True,'unpinned':True,'panelRefs':{'horizontal':'new:panel','vertical':''}}
 panel={'id':'new:panel','title':'Position fixture','description':'Position fixture','kind':'horizontal','x':8,'y':19,'width':700,'height':250,'border':'LINE_BORDER'}
 doc={'id':CID,'title':'Position fixture','new':True,'width':1000,'height':760,'header':CID,'tabs':[],'buttons':[],'screens':{CID:{'id':CID,'title':'Position fixture','fields':[],'panels':[panel],'browsers':[]}},'base':{}}
 result=sd.save(USER,{'document':doc,'base':{}});doc=result['document'];f['panelRefs']['horizontal']=doc['screens'][CID]['panels'][0]['id'];doc['screens'][CID]['fields'].append(f);result=sd.save(USER,{'document':doc,'base':doc['base']});field=result['document']['screens'][CID]['fields'][0]['id']
 run=subprocess.run([os.environ.get('NODE') or shutil.which('node') or 'node',str(ROOT/'tools/check_absolute_positions.cjs')],input=json.dumps({'username':SessionTests.users['admin'],'password':SessionTests.password,'field':field}),text=True)
 if run.returncode:raise RuntimeError('Browser regression failed')
 r=m.records('AZ1333',keys=[field])[0];n=r['numbers'];assert float(n[22])==0 and float(n[23])==0 and float(n[61])==0
 assert float(n[1])==int(float(n[90])/8+.5) and float(n[2])==int(float(n[91])/19+.5)
 print('Native SQL confirms exact web positions, nearest Java grid, zero offsets, and preserved pinning.')
finally:
 with connect() as db,db.cursor() as q:
  for table in reversed(sd.TABLES):
   spec=sql_storage.definition(m.source(table)['id']);q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[CID+'%'])
 SessionTests.tearDownClass()
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
