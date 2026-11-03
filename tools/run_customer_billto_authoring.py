"""Two UI-only schema creation checks, using the original ERP read-only schema as baseline.
Also records differences from the current app's migrated versions; no source data is copied.
"""
import json,re,os,subprocess,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,navigation,native,dictionary_schema as ds
from erp.db import query,connect
from test_sessions import SessionTests as S
REFERENCE='beycube_reference_20261102'
CASES=[('AZ1795','AR2010','aparCustomer','Validation customer',['C000','A001','A002','A003','A007','A011'],{'C000':'90000001','A001':'Validation customer','A002':'DEMO','A003':'100 Test Lane','A007':'Austin','A011':'78701'}),('AZ1796','AR2011','aparCustomerBillto','Validation customer billto',['C000','C001','A001','A002','A003','A007','A011'],{'C000':'90000001','C001':'000001','A001':'Validation billing office','A002':'MAIN','A003':'200 Billing Road','A007':'Austin','A011':'78702'})]
def columns(database,table):return query('SELECT COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,EXTRA,CHARACTER_SET_NAME,COLLATION_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=%s AND TABLE_NAME=%s ORDER BY ORDINAL_POSITION',[database,table])
def indexes(database,table):return query('SELECT INDEX_NAME,NON_UNIQUE,COLUMN_NAME,SEQ_IN_INDEX,SUB_PART FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=%s AND TABLE_NAME=%s ORDER BY INDEX_NAME,SEQ_IN_INDEX',[database,table])
plans=[]
for table,source,reference,title,codes,sample in CASES:
 sql='validationCustomer' if source=='AR2010' else 'validationCustomerBillto'
 if m.records('AZ1001',keys=[table]) or query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[sql]):raise ValueError('Validation ID or SQL table already exists; refusing to replace it.')
 spec=ds.definition(source);by={c['code']:c for c in spec['columns']};physical=columns(REFERENCE,reference);original={c['COLUMN_NAME']:c for c in physical};dictionary={r['key_text'][6:]:r for r in m.records('AZ1002',prefix=source)}
 profile=query('SELECT ENGINE,TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=%s AND TABLE_NAME=%s',[REFERENCE,reference])[0];fields=[]
 for code in codes:
  meta=by[code];old=original[meta['name']];dimension=re.fullmatch(r'varchar\((\d+)\)',old['COLUMN_TYPE']);assert dimension,'Choose a supported representative field, not a converted technical key.'
  fields.append({'code':code,'name':meta['name'],'label':dictionary[code]['strings'][1].strip(),'fieldType':dictionary[code]['strings'][2].strip(),'sqlType':old['COLUMN_TYPE'],'width':int(dimension[1]),'scale':0,'required':old['IS_NULLABLE']=='NO','expected':old})
 plans.append({'id':table,'source':source,'sourceAppSql':spec['sqlName'],'reference':reference,'sqlName':sql,'title':title,'charset':fields[0]['expected']['CHARACTER_SET_NAME'],'collation':profile['TABLE_COLLATION'],'engine':profile['ENGINE'],'fields':fields,'sample':sample,'originalColumns':physical,'originalIndexes':indexes(REFERENCE,reference)})
S.setUpClass();success=False
try:
 user={'username':S.users['admin'],'studio':True,'group':'Z','menuAccess':True,'menuFlags':{}};graph=navigation.graph(user)
 route=lambda table:next(r['id'] for r in graph['routes'].values() if r['id']==('AZ2005' if table=='AZ1001' else 'AZ2505'))
 payload={'username':S.users['admin'],'password':S.password,'tableRoute':route('AZ1001'),'fieldRoute':route('AZ1002'),'tables':plans,'failureScreenshot':str(ROOT/'validation/customer-billto-failure.png')}
 child=subprocess.run([os.environ['NODE'],str(ROOT/'tools/check_customer_billto_authoring.cjs')],input=json.dumps(payload),text=True,timeout=3600)
 if child.returncode:raise RuntimeError('Customer/Bill-to UI authoring failed.')
 reports=[]
 for plan in plans:
  actual=columns('bdk',plan['sqlName']);by={c['COLUMN_NAME']:c for c in actual};pairs=[]
  for field in plan['fields']:
   old=field['expected'];new=by[field['name']];assert old==new,(plan['id'],old,new);pairs.append({'field':field['code'],'name':field['name'],'old':old,'new':new,'matches':True})
  expected_names={f['name'] for f in plan['fields']};assert set(by)==expected_names
  old_indexes=[index for index in plan['originalIndexes'] if index['COLUMN_NAME'] in expected_names];assert indexes('bdk',plan['sqlName'])==old_indexes
  profile=query('SELECT ENGINE,TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[plan['sqlName']])[0];assert profile=={'ENGINE':plan['engine'],'TABLE_COLLATION':plan['collation']}
  rows=query('SELECT * FROM '+native.ident(plan['sqlName']));count=len(rows);assert count==1;assert ds.plan(plan['id'])['matches']
  expected_row={field['name']:plan['sample'][field['code']] for field in plan['fields']};assert rows[0]==expected_row,(plan['id'],rows[0],expected_row)
  current={c['COLUMN_NAME']:c for c in columns('bdk',plan['sourceAppSql'])};app_diff=[{'column':name,'property':key,'new':by[name][key],'currentApp':current[name][key]} for name in expected_names for key in by[name] if name in current and by[name][key]!=current[name][key]]
  skipped=[c for c in plan['originalColumns'] if c['COLUMN_NAME'] not in expected_names]
  key_meta=query('SELECT keySegments,keyLength FROM azTable WHERE tableKey=%s',[plan['id']])[0];assert int(key_meta['keySegments'])==sum(f['code'].startswith('C') for f in plan['fields']);assert int(key_meta['keyLength'])==sum(f['width'] for f in plan['fields'] if f['code'].startswith('C'))
  reports.append({'table':plan['id'],'sqlName':plan['sqlName'],'baseline':REFERENCE+'.'+plan['reference'],'sourceMetadata':plan['source'],'columnComparisons':pairs,'primaryKeyAndSelectedIndexesMatch':True,'tableProfileMatches':True,'keyMetadata':key_meta,'rowCount':count,'sampleValuesMatch':True,'skippedColumns':skipped,'comparisonToCurrentApp':{'table':plan['sourceAppSql'],'differences':app_diff,'note':'The migrated app copies have technical hash primary keys and nullable business-key columns. Those are reported, not treated as matching the original Java ERP schema.'}})
 (ROOT/'validation/customer-billto-schema-comparison.json').write_text(json.dumps({'baseline':'Original Java ERP read-only reference','dataPolicy':'All new table/field/schema/interface/record creation used UI controls. Original customer/bill-to business data was not read or copied.','tables':reports},indent=2,default=str)+'\n');success=True
 print('PASS: both new SQL tables exactly match every selected original column property, charset/collation, table engine and primary key. Skipped fields are enumerated; current-app migration differences are reported separately.')
finally:
 if not success:
  # Only the initially absent, fixture-owned IDs are eligible for cleanup.
  with connect() as db,db.cursor() as q:
   for table,source,reference,title,codes,sample in reversed(CASES):
    q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key LIKE %s',[table+'%']);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key LIKE %s',[table+'%'])
    q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',['APP:TABLE:'+table])
    for name in ds.TABLES:
     cols={r['COLUMN_NAME'] for r in query('SELECT COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
     if 'table_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE table_id=%s',[table])
     elif 'field_id' in cols:q.execute('DELETE FROM '+native.ident(name)+' WHERE field_id LIKE %s',[table+'%'])
    for catalog in ['AZ1339','AZ1333','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018','AZ1312','AZ1012','AZ1002']:
     q.execute('DELETE FROM '+native.ident(ds.definition(catalog)['sqlName'])+' WHERE __legacy_key LIKE %s',[table+'%'])
    q.execute('DELETE FROM azJavaClass WHERE __legacy_key LIKE %s',['EDIT'+table+'%']);q.execute('DELETE FROM azTable WHERE tableKey=%s',[table]);q.execute('DROP TABLE IF EXISTS '+native.ident('validationCustomer' if source=='AR2010' else 'validationCustomerBillto'))
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 with connect() as db,db.cursor() as q:q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[S.users['admin'][:12]])
 S.tearDownClass()
