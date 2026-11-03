"""Disposable native screen exercising defaults, focus hooks, actions and hidden Save."""
import json,os,subprocess,sys,uuid
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,native,dictionary_schema as ds,sql_storage
from erp.db import connect,query
from register_native import Registrar
from test_sessions import SessionTests as S
LIVE=Path('/home/devuser/Documents/Codex/2026-10-30/erp-web-migration/outputs/prototype')
S.setUpClass();suffix='C'+uuid.uuid4().hex[:5].upper();screen='AZ1791'+suffix;prefix='TC'+uuid.uuid4().hex[:6].upper();module='validation_probe_'+uuid.uuid4().hex;tag='CALL-UI-'+uuid.uuid4().hex[:8];ids={kind:prefix+kind for kind in ['D','B','A','T','I','W','R','X']};files=[ROOT/'outputs/prototype/backend_methods'/(module+'.py'),LIVE/'backend_methods'/(module+'.py')]
source='''from erp.backend_calls import CallResult
class Probe:
 @staticmethod
 def initial(parent):parent['description']='Initial lifecycle'
 @staticmethod
 def beforeWrite(parent):parent['description']='Before-save result'
 @staticmethod
 def afterWrite(parent):parent['guide_note']='After-save hidden'
 @staticmethod
 def exit(parent):parent['description']='Close lifecycle'
 @staticmethod
 def defaultName(parent,count):return "Default "+str(int(count))
 @staticmethod
 def before(parent):parent['description']='Before focus'
 @staticmethod
 def after(parent):
  parent['guide_note']='Hidden '+str(parent['name'])
  return CallResult(objects={'interface_test_parents':{'description':'After focus'}})
 @staticmethod
 def button(parent):
  parent['guide_note']='Button hidden'
  return CallResult(objects={'interface_test_parents':{'description':'Button result'}})
'''
def refresh():m.CACHE.clear();ds.invalidate();native.invalidate();sql_storage.refresh()
try:
 for path in files:path.write_text(source)
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1033','AZ1039','AZ1333','AZ1339','AZ1036'])
  row=reg.record('AZ1033',screen);row['strings'][0]=screen;row['strings'][1]='Call notation validation'
  for kind,c,p in [('I',77,25),('W',79,27),('R',80,28),('X',81,29)]:row['strings'][c]=ids[kind];row['strings'][p]='call("'+ids[kind]+'", interface_test_parents)'
  reg.put('AZ1033',row)
  row=reg.record('AZ1039',screen);row['strings'][0]=screen;row['strings'][1]='Call notation validation';row['strings'][15]=suffix;row['strings'][39]='Z';row['numbers'][3]='1';reg.put('AZ1039',row)
  for kind,method in [('D','defaultName'),('B','before'),('A','after'),('T','button'),('I','initial'),('W','beforeWrite'),('R','afterWrite'),('X','exit')]:
   key=ids[kind].ljust(60);row=reg.record('AZ1036',key);row['strings'][0]=key;row['strings'][1]='Disposable call validation';row['strings'][90:92]=['backend_methods.'+module+'.Probe',method];reg.put('AZ1036',row)
  for i,code in enumerate(['C000','A001','A002','A003']):
   key=screen+str(1000+i*100).zfill(6);row=reg.record('AZ1333',key);row['strings'][0]=key;row['strings'][1]=code;row['strings'][2:5]=['AZ','1791',code];row['strings'][8]=code;row['strings'][30]='INPUTE';row['numbers'][1]='2';row['numbers'][2]=str(2+i*2);row['numbers'][3]='35';row['numbers'][52]='1'
   if code=='A002':
    row['strings'][45]='call("'+ids['D']+'", interface_test_parents, 4)';row['strings'][31]='call("'+ids['B']+'", interface_test_parents)';row['strings'][32]='call("'+ids['A']+'", interface_test_parents)'
   reg.put('AZ1333',row)
  for i,(label,routine) in enumerate([('Save','SAVE_RECORD'),('Call action','call("'+ids['T']+'", interface_test_parents)')]):
   key=screen+str(990000+i*100).zfill(6);row=reg.record('AZ1339',key);row['strings'][0]=key;row['strings'][1]=label;row['strings'][2]=label;row['strings'][11]='TOOLBN';row['strings'][14]='BACKEND_CALL' if routine.startswith('call(') else routine
   if routine.startswith('call('):row['strings'][20]=ids['T'];row['strings'][21]=routine
   reg.put('AZ1339',row)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 refresh();payload={'username':S.users['admin'],'password':S.password,'screen':screen,'tag':tag}
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_call_notation.cjs')],input=json.dumps(payload),text=True,timeout=900)
 if result.returncode:raise RuntimeError('Call notation browser check failed.')
 row=query('SELECT name,description,guide_note FROM interface_test_parents WHERE sample_code=%s',[tag])[0];assert row=={'name':'Typed name','description':'Before-save result','guide_note':'After-save hidden'},row;print('PASS: SQL confirms hidden and visible values saved together; cancelled later changes were discarded.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM interface_test_parents WHERE sample_code=%s',[tag])
  for table in ['azToolButton','azScreenField','azJavaFrame','azScreenForm']:q.execute('DELETE FROM `'+table+'` WHERE __legacy_key LIKE %s',[screen+'%'])
  for key in ids.values():q.execute('DELETE FROM azJavaClass WHERE __legacy_key=%s',[key.ljust(60)])
  q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 for path in files:path.unlink(missing_ok=True)
 refresh();S.tearDownClass()
