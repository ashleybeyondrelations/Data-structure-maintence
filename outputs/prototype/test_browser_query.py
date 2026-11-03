import unittest
from decimal import Decimal
from unittest.mock import patch
from erp import browser_query as b,metadata as m,native
from test_query_adapters import field
USER={'username':'test','studio':True,'group':'Z'}
ROUTE={'table':'AA9001','browser':'AA9001MASTER'}
def fixture():
 records={}
 for tid,items in {'AA9001':[('C000','id','CHAR'),('A001','name','CHAR'),('A002','country','CHAR'),('N001','amount','DECIMAL')],'AA9016':[('C000','id','CHAR'),('A001','name','CHAR'),('A002','region','CHAR')],'AA9020':[('C000','id','CHAR'),('A001','name','CHAR')]}.items():
  defs=[field(tid+c,n,k) for c,n,k in items]
  for d in defs:d['strings'][1]=d['strings'][3].title()
  fields={d['key_text']:{'id':d['key_text'],'label':d['strings'][1],'name':d['strings'][3],'kind':'number' if d['strings'][16]=='DECIMAL' else 'text','definition':d,'column':None} for d in defs}
  records[tid]={'id':tid,'label':tid,'fields':fields,'definitions':{d['key_text']:d for d in defs},'spec':None,'source':{'id':len(records)+1}}
 for tid,target in [('AA9001','AA9016'),('AA9016','AA9020')]:records[tid]['definitions'][tid+'A002']['strings'][17:19]=[target[:2],target[2:]]
 return records
class BrowserQueryTests(unittest.TestCase):
 def setUp(self):self.patcher=patch.object(b.Schema,'table',lambda self,table:fixture()[table]);self.patcher.start();self.addCleanup(self.patcher.stop)
 def test_physical_reference_takes_precedence_over_conflicting_metadata(self):
  data=fixture();data['AA9001']['spec']={'foreignKeys':[{'fields':['A002'],'targetTable':'AA9020','targetFields':['C000']}]}
  with patch.object(b.Schema,'table',lambda self,table:data[table]):
   links=b.Schema(USER).relations('AA9001');self.assertEqual(len(links),1);self.assertEqual(links[0]['table'],'AA9020')
 def test_user_any_rules_are_grouped_beneath_production_scope(self):
  base={'from':'legacy_records r','where':'r.description=%s','args':['production'],'order':'r.key_text','orderArgs':[],'cap':1500}
  p=b.compose(ROUTE,USER,{'match':'any','rules':[{'field':'AA9001A001','op':'eq','value':"x' OR 1=1"},{'field':'AA9001N001','op':'gt','value':'999999999999999999.01'}]},base)
  self.assertTrue(p['where'].startswith('(r.description=%s) AND ('));self.assertIn(' OR ',p['where']);self.assertNotIn("x'",p['where']);self.assertEqual(p['args'],['production',"x' OR 1=1",Decimal('999999999999999999.01')]);self.assertEqual(p['cap'],1500);self.assertEqual(base['args'],['production'])
 def test_two_hop_foreign_key_sort_uses_left_joins_and_stable_order(self):
  p=b.compose(ROUTE,USER,{'sort':[{'path':['AA9001A002','AA9016A002'],'field':'AA9020A001','direction':'desc'}]})
  self.assertEqual(p['from'].count(' LEFT JOIN (SELECT'),2);self.assertIn('uq2.strings',p['order']);self.assertTrue(p['order'].endswith(',r.key_text'));self.assertEqual(p['args'],[])
 def test_three_hop_path_and_relationship_choices_remain_available(self):
  data=fixture();d=field('AA9020A002','country','CHAR');d['strings'][17:19]=['AA','9016'];key=d['key_text'];data['AA9020']['definitions'][key]=d;data['AA9020']['fields'][key]={'id':key,'label':'Country','name':'country','kind':'text','definition':d,'column':None}
  with patch.object(b.Schema,'table',lambda self,table:data[table]):
   catalog=b.fields(ROUTE,USER,['AA9001A002','AA9016A002']);choice=next(f for f in catalog['fields'] if f['id']==key);self.assertEqual(choice['relation']['table'],'AA9016')
   p=b.compose(ROUTE,USER,{'rules':[{'path':['AA9001A002','AA9016A002','AA9020A002'],'field':'AA9016A001','op':'eq','value':'Name'}]})
  self.assertEqual(p['from'].count(' LEFT JOIN (SELECT'),3);self.assertIn('uq3.strings',p['where']);self.assertEqual(p['args'],['Name'])
 def test_query_complexity_guard_counts_total_joins_not_path_depth(self):
  data=fixture();d=data['AA9016']['definitions']['AA9016A002'];d['strings'][17:19]=['AA','9016']
  with patch.object(b.Schema,'table',lambda self,table:data[table]):
   p=b.compose(ROUTE,USER,{'sort':[{'path':['AA9001A002']+['AA9016A002']*4,'field':'AA9016A001'}]});self.assertEqual(p['from'].count(' LEFT JOIN (SELECT'),5)
   with self.assertRaisesRegex(ValueError,'too many relationships'):b.compose(ROUTE,USER,{'sort':[{'path':['AA9001A002']+['AA9016A002']*49,'field':'AA9016A001'}]})
 def test_repeated_path_reuses_join(self):
  p=b.compose(ROUTE,USER,{'rules':[{'path':['AA9001A002'],'field':'AA9016A001','op':'eq','value':'A'}],'sort':[{'path':['AA9001A002'],'field':'AA9016A001','direction':'asc'}]})
  self.assertEqual(p['from'].count(' LEFT JOIN (SELECT'),1)
 def test_like_treats_wildcards_literally(self):
  p=b.compose(ROUTE,USER,{'rules':[{'field':'AA9001A001','op':'contains','value':'a%_'}]});self.assertEqual(p['args'],['%a\\%\\_%'])
 def test_rejects_unknown_fields_unverified_paths_and_invalid_operators(self):
  for rule in [{'field':'AA9001A999','op':'eq','value':'x'},{'field':'AA9016A001','path':['AA9001A999'],'op':'eq','value':'x'},{'field':'AA9001N001','op':'contains','value':'1'},{'field':'AA9001N001','op':'gt','value':'nan'},{'field':'AA9001A001','op':'sql','value':'x'},{'field':'AA9001A001','path':['x']*3,'op':'eq','value':'x'}]:
   with self.subTest(rule=rule),self.assertRaises(ValueError):b.compose(ROUTE,USER,{'rules':[rule]})
 def test_missing_composite_key_part_is_not_traversable(self):
  data=fixture();extra=field('AA9016C001','second');data['AA9016']['definitions'][extra['key_text']]=extra
  with patch.object(b.Schema,'table',lambda self,table:data[table]):self.assertEqual(b.Schema(USER).relations('AA9001'),[])
 def test_type_validation_and_between(self):
  p=b.compose(ROUTE,USER,{'rules':[{'field':'AA9001N001','op':'between','value':'1.25','upper':'5.50'}]});self.assertEqual(p['args'],[Decimal('1.25'),Decimal('5.50')]);self.assertIn(' BETWEEN %s AND %s',p['where'])
  for raw,k in [('not a date','date'),('12','boolean')]:
   with self.assertRaises(ValueError):b.value(raw,{'kind':k,'label':'test'})
 def test_legacy_julian_date_rules_use_calendar_dates(self):
  from datetime import date
  data=fixture();d=field('AA9001N002','revised','DATE');key=d['key_text'];data['AA9001']['definitions'][key]=d;data['AA9001']['fields'][key]={'id':key,'label':'Revised','name':'revised','kind':'date','definition':d,'column':None}
  with patch.object(b.Schema,'table',lambda self,table:data[table]):p=b.compose(ROUTE,USER,{'rules':[{'field':key,'op':'eq','value':'2026-10-31'}]})
  julian=date(2026,10,31).toordinal()+1721425
  self.assertEqual(m.query('SELECT '+p['where']+' AS matched FROM (SELECT JSON_ARRAY(0,0,%s) numbers) r',p['args']+[str(julian)])[0]['matched'],1)
 def test_mysql_numeric_comparison_remains_exact_above_float_integer_precision(self):
  p=b.compose(ROUTE,USER,{'rules':[{'field':'AA9001N001','op':'eq','value':'9007199254740993'}]})
  sql='SELECT '+p['where']+" AS matched FROM (SELECT JSON_ARRAY('0','9007199254740992') numbers) r"
  self.assertEqual(m.query(sql,p['args'])[0]['matched'],0)
 def test_rules_and_sort_are_bounded(self):
  for config in [{'rules':[{}]*21},{'sort':[{}]*6},{'match':'injected'},{'rules':'not a list'}]:
   with self.subTest(config=config),self.assertRaises(ValueError):b.compose(ROUTE,USER,config)
class NativeBrowserQueryTests(unittest.TestCase):
 def test_native_search_preserves_rules_and_sort(self):
  key={'code':'C000','field':'AZ1790C000','name':'id','label':'ID','sqlType':'varchar(64)'};desc={'code':'A001','field':'AZ1790A001','name':'title','label':'Title','sqlType':'varchar(64)','browse':True}
  spec={'sqlName':'app_menu_nodes','columns':[key,desc],'primaryKey':['C000'],'descriptionField':'A001'};plan={'from':'app_menu_nodes r','where':'r.title=%s','args':['restricted'],'order':'r.title DESC,r.id','orderArgs':[],'cap':None};calls=[]
  def query(sql,args):calls.append((sql,args));return [{'n':0}] if 'COUNT(*)' in sql else []
  with patch.object(native,'definition',return_value=spec),patch.object(native,'query',side_effect=query):native.lookup('AZ1790',search='x%',query_plan=plan)
  self.assertIn('(r.title=%s) AND (',calls[0][0]);self.assertEqual(calls[0][1],['restricted','%x\\%%','%x\\%%']);self.assertIn('ORDER BY r.title DESC,r.id',calls[1][0])

class FieldSecurityTests(unittest.TestCase):
 def test_related_table_security_is_enforced(self):
  header={'key_text':'AA9001','strings':['']*75,'numbers':['0']*151};browser={'key_text':'AA9001MASTER','strings':['']*75,'numbers':['0']*151};browser['strings'][22]='Z'
  def records(table,**kwargs):return [header] if table=='AZ1001' else [browser]
  with patch.object(m,'records',side_effect=records),patch.object(native,'definition',return_value=None),self.assertRaises(PermissionError):b.Schema({'username':'low','group':'A','studio':False}).table('AA9001')
 def test_platform_tables_are_not_exposed_even_to_studio(self):
  header={'key_text':'AA9001','strings':['']*75,'numbers':['0']*151}
  with patch.object(m,'records',return_value=[header]),patch.object(native,'definition',return_value={'role':'platform'}),self.assertRaises(PermissionError):b.Schema(USER).table('AA9001')
 def test_sensitive_fields_are_excluded(self):
  header={'key_text':'AA9001','strings':['']*75,'numbers':['0']*151};normal=field('AA9001A001','name');secret=field('AA9001A002','password')
  def records(table,**kwargs):return [header] if table=='AZ1001' else [normal,secret]
  with patch.object(m,'records',side_effect=records),patch.object(m,'source',return_value={'id':1}),patch.object(native,'definition',return_value=None):
   table=b.Schema(USER).table('AA9001');self.assertIn(normal['key_text'],table['fields']);self.assertNotIn(secret['key_text'],table['fields'])
if __name__=='__main__':unittest.main()
