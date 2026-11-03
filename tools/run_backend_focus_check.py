"""Disposable metadata field: real focus-lost dispatch and normal Save."""
import json,os,subprocess,sys,uuid
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m
from erp.db import connect,query
from test_sessions import SessionTests as S
S.setUpClass();code=next('A'+str(i) for i in range(700,800) if not m.records('AZ1002',keys=['AZ1792A'+str(i)]));key='AZ1792'+code;desc='Backend focus test '+code[1:];sql='backendFocusTest'+code[1:]
try:
 payload={'username':S.users['admin'],'password':S.password,'code':code,'key':key,'description':desc,'sqlName':sql}
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_backend_focus.cjs')],input=json.dumps(payload),text=True,timeout=900)
 if result.returncode:raise RuntimeError('Focus browser test failed.')
 row=query('SELECT sqlName FROM azField WHERE fieldKey=%s',[key]);assert row and row[0]['sqlName']==sql;print('PASS: native SQL independently confirms the returned object field was saved.')
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM azField WHERE fieldKey=%s',[key]);q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]]);q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 S.tearDownClass()
