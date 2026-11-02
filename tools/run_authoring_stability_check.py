"""Disposable native table: UI dictionary creation → SQL → GUI/Details → record saves.

Registration is fixture setup only. All field creation and subsequent writes use
ordinary application controls. Refuses to replace any existing table or screen.
"""
import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,native,sql_storage,dictionary_schema as ds,frames,screen_designer as sd
from erp.db import connect,query
from erp.dictionary_registration import prepare,install
from register_native import Registrar,snapshot
from test_sessions import SessionTests as S
TABLE='AZ1793';SQL='_stability_authoring_1793';SCREEN=TABLE+'MASTER';MAINT='AZ1002STBFIX';USER={'username':'AUTHORING_STABILITY','studio':True,'group':'Z'}
if m.records('AZ1001',keys=[TABLE]) or m.records('AZ1039',keys=[MAINT]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise ValueError('Stability fixture already exists; refusing to overwrite it.')
started=False;registered=False
try:
 with connect() as db,db.cursor() as q:q.execute('CREATE TABLE '+native.ident(SQL)+' (id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,name VARCHAR(80) NOT NULL) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci')
 started=True;plan=prepare(snapshot(TABLE,SQL,'Disposable authoring stability'))
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1001','AZ1002']);reg.put('AZ1001',plan['header'])
  for field in plan['fields']:reg.put('AZ1002',field['record'])
  install(q,plan);reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 registered=True;ds.invalidate();sql_storage.invalidate();native.invalidate();m.CACHE.clear()
 def control(fid,label,i,enabled=True):return {'id':'new:'+fid,'field':fid,'label':label,'control':'INPUTN' if fid[-4:] in ['C001','N002','N005'] else 'INPUTE','x':240,'y':38+i*57,'labelX':16,'labelY':38+i*57,'descX':600,'descY':38+i*57,'width':30,'rows':4,'enabled':enabled,'unpinned':True}
 def screen(cid,title,fields):
  doc={'id':cid,'title':title,'new':True,'width':1000,'height':850,'header':cid,'tabs':[],'buttons':[],'screens':{cid:{'id':cid,'title':title,'fields':fields,'panels':[],'browsers':[]}},'base':{}}
  return sd.save(USER,{'document':doc,'base':{}})['document']
 screen(SCREEN,'Disposable authoring record',[control(TABLE+'C000','ID',0,False),control(TABLE+'A001','Name',1)])
 codes=[('C000','Module'),('C001','Table'),('C002','Field'),('A001','Description'),('A003','SQL name'),('A016','SQL type'),('N002','Maximum length'),('N005','Precision')]
 screen(MAINT,'Disposable dictionary authoring',[control('AZ1002'+code,label,i) for i,(code,label) in enumerate(codes)])
 S.setUpClass()
 try:
  body={'username':S.users['admin'],'password':S.password,'table':TABLE,'screen':SCREEN,'maintenance':MAINT,'sqlName':SQL,'artifactDir':str(ROOT/'validation/authoring-stability')}
  (ROOT/'validation/authoring-stability').mkdir(exist_ok=True)
  result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_authoring_stability.cjs')],input=json.dumps(body),text=True,timeout=1800)
  if result.returncode:raise RuntimeError('Authoring stability browser regression failed.')
  column=query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[SQL,'stability_note']);assert column
  rows=query('SELECT name,stability_note FROM '+native.ident(SQL)+' ORDER BY id');assert rows and rows[-1]['stability_note']=='Persisted after editor cycle 3',rows
  assert m.records('AZ1002',keys=[TABLE+'A098'])
  print('PASS: SQL independently confirms the UI-created dictionary field, native column and saved record value.')
 finally:S.tearDownClass()
finally:
 if started:
  # Remove only fixture-owned metadata and its isolated physical table.
  with connect() as db,db.cursor() as q:
   for table in reversed(sd.TABLES):
    spec=sql_storage.definition(m.source(table)['id'])
    q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s OR __legacy_key LIKE %s',[SCREEN+'%',MAINT+'%'])
   for name in ['sql_dictionary_reference_parts','sql_dictionary_choices','sql_dictionary_rules','sql_dictionary_key_parts','sql_dictionary_keys','sql_dictionary_fields','sql_dictionary_technical_columns','sql_dictionary_tables']:
    columns={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
    if 'table_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[TABLE])
    elif 'field_id' in columns:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[TABLE+'%'])
   for table in ['AZ1002','AZ1001']:
    spec=sql_storage.definition(m.source(table)['id']);q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[TABLE+'%'])
   q.execute('DROP TABLE '+native.ident(SQL));q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  ds.invalidate();sql_storage.invalidate();native.invalidate();m.CACHE.clear();frames.CACHE.clear()
  print('Fixture cleanup complete: temporary native table, dictionary records and screens removed.')
