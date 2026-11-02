"""Delete a disposable referenced container through the real browser UI."""
import json,os,subprocess,sys,uuid
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,native,screen_designer as sd,sql_storage,navigation,frames
from erp.db import query,connect
from test_sessions import SessionTests as S
suffix=uuid.uuid4().hex[:4].upper();source='AZ1792RC'+suffix;target='AZ1792RD'+suffix
assert not any(m.records('AZ1039',keys=[cid]) for cid in [source,target])
S.setUpClass();user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
try:
 for cid in [source,target]:
  doc={'id':cid,'title':'Reference clearing browser fixture','new':True,'width':1000,'height':760,'header':cid,'tabs':[],'buttons':[],'screens':{cid:{'id':cid,'title':'Fixture','fields':[],'panels':[],'browsers':[]}},'base':{}}
  sd.save(user,{'document':doc,'base':{}})
 with connect() as db,db.cursor() as q:q.execute('UPDATE azJavaFrame SET swapFrame=%s WHERE __legacy_key=%s',[target[6:],source])
 route=next(r['id'] for r in navigation.graph(user)['routes'].values() if r.get('kind')=='browser' and r['table']=='AZ1039' and not r.get('queryIndex') and not r.get('productionKey'))
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_reference_clearing.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'route':route,'source':source,'target':target}),text=True,timeout=900)
 if result.returncode:raise RuntimeError('Reference clearing browser check failed.')
 assert not m.records('AZ1039',keys=[target]);survivor=m.records('AZ1039',keys=[source])[0];assert not survivor['strings'][37].strip();print('PASS: native SQL confirms target deleted, source preserved and reference cleared.')
finally:
 with connect() as db,db.cursor() as q:
  tables=list(reversed(sd.TABLES));tables.remove('AZ1333');tables.insert(0,'AZ1333')
  for table in tables:
   spec=sql_storage.definition(m.source(table)['id'])
   for cid in [source,target]:q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[cid+'%'])
  q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]])
 S.tearDownClass();m.CACHE.clear();frames.CACHE.clear();native.invalidate()
