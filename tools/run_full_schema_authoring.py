"""Exercise the complete authoring workflow through Chromium; keep the owned demo on success."""
import json,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,navigation,native,dictionary_schema as ds,sql_storage
from erp.db import query,connect
from test_sessions import SessionTests as S
TABLE='AZ1794';SQL='studioStockDemo';ART=ROOT/'validation/schema-authoring-ui'
if m.records('AZ1001',keys=[TABLE]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[SQL]):raise ValueError('Demo ID or SQL table already exists; refusing to overwrite it.')
if any(m.records(t,prefix=TABLE) for t in ['AZ1033','AZ1039','AZ1018']) or m.records('AZ1036',keys=[('EDIT'+TABLE+'MASTER').ljust(60)]):raise ValueError('Demo metadata already exists; refusing to replace it.')
S.setUpClass();success=False
try:
 user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}}
 graph=navigation.graph(user)
 def route(table):
  candidates=[r for r in graph['routes'].values() if r.get('kind')=='browser' and r['table']==table and r.get('browser')==table+'MASTER' and not r.get('productionKey') and not r.get('queryIndex') and any(a.get('recordOperation')=='new' and not a['reason'] for a in r['frameActions'])]
  return next((r['id'] for r in candidates if r['id']==('AZ2005' if table=='AZ1001' else 'AZ2505')),candidates[0]['id'])
 ART.mkdir(parents=True,exist_ok=True)
 result=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_full_schema_authoring.cjs')],input=json.dumps({'username':S.users['admin'],'password':S.password,'tableRoute':route('AZ1001'),'fieldRoute':route('AZ1002'),'table':TABLE,'sqlName':SQL,'title':'Studio stock demo','artifacts':str(ART)}),text=True,timeout=2400)
 if result.returncode:raise RuntimeError('Full schema authoring browser check failed.')
 rows=query('SELECT stockCode,itemDescription,quantity,notes FROM '+native.ident(SQL)+' ORDER BY stockCode')
 assert len(rows)==2 and str(rows[0]['quantity'])=='5.00' and str(rows[1]['quantity'])=='12.50',rows
 assert ds.plan(TABLE)['matches'];assert m.records('AZ1039',keys=[TABLE+'MASTER']);assert len(m.records('AZ1318',prefix=TABLE+'MASTER'))==4
 qf=query('SELECT fieldId,sQLDataType,maximumLength,dataPrecision,fieldLength,beginSubstring,sqlRequired,sqlTypeOverride,deriveSqlDefault FROM azField WHERE moduleId=%s AND tableId=%s ORDER BY fieldId',[TABLE[:2],TABLE[2:]])
 assert next(f for f in qf if f['fieldId']=='C000')['fieldLength']==12
 report={'table':TABLE,'sqlName':SQL,'source':'UI only: all table/field/schema/interface/record creation used rendered controls','fields':qf,'records':rows,'columns':query('SELECT COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,COLUMN_KEY FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s ORDER BY ORDINAL_POSITION',[SQL]),'metadata':query('SELECT sqlName,keySegments,keyLength FROM azTable WHERE tableKey=%s',[TABLE]),'screen':TABLE+'MASTER'}
 (ROOT/'validation/schema-authoring-result.json').write_text(json.dumps(report,indent=2,default=str)+'\n');success=True
 print('PASS: independent SQL confirms metadata defaults, native columns, four browser columns and two persisted sample records. Demo retained for review.')
finally:
 if not success:
  # Cleanup is limited to this run's initially absent demo IDs. No creation bypasses the UI.
  with connect() as db,db.cursor() as q:
   q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[TABLE+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[TABLE+'%'])
   q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+TABLE])
   for name in ['sql_dictionary_reference_parts','sql_dictionary_choices','sql_dictionary_rules','sql_dictionary_key_parts','sql_dictionary_keys','sql_dictionary_fields','sql_dictionary_technical_columns','sql_dictionary_tables']:
    cols={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
    if 'table_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[TABLE])
    elif 'field_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[TABLE+'%'])
   for t in ['AZ1339','AZ1333','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1002']:
    spec=ds.definition(t);q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE __legacy_key LIKE %s',[TABLE+'%'])
   q.execute('DELETE FROM '+native.ident(ds.definition('AZ1036')['sqlName'])+' WHERE __legacy_key LIKE %s',['EDIT'+TABLE+'%']);q.execute('DELETE FROM '+native.ident(ds.definition('AZ1001')['sqlName'])+' WHERE __legacy_key=%s',[TABLE])
   q.execute('DROP TABLE IF EXISTS '+native.ident(SQL));q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  print('Failed-run demo metadata/table removed; user records were not touched.')
 with connect() as db,db.cursor() as q:q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]])
 S.tearDownClass()
