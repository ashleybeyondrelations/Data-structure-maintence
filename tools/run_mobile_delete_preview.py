"""Check the reported LOGMOB preview without changing either login container."""
import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import navigation
from erp.db import query
from test_sessions import SessionTests as S
sql='SELECT __legacy_key,alternateFrameId FROM azJavaFrame WHERE __legacy_key IN (%s,%s) ORDER BY __legacy_key';args=['HR7020LOGMOB','HR7020LOGTMP'];before=query(sql,args)
S.setUpClass()
try:
 user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
 route=next(r['id'] for r in navigation.graph(user)['routes'].values() if r.get('kind')=='browser' and r['table']=='AZ1039' and not r.get('queryIndex') and not r.get('productionKey'))
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_mobile_delete_preview.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'route':route}),text=True,timeout=600)
 if result.returncode:raise RuntimeError('LOGMOB preview check failed.')
 assert query(sql,args)==before;print('PASS: both login containers and their alternate links remain unchanged in SQL.')
finally:S.tearDownClass()
