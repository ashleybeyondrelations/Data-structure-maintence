import sqlite3,unittest
from unittest.mock import patch
from erp.related_columns import Plan,reference
from test_query_adapters import row

ROOT='AA7000';CUSTOMER='AA7001'
def dictionary(key,parents=(),target=''):
 d=row(key);d['strings'][17:19]=[target[:2],target[2:]]
 for i,p in enumerate(parents):d['strings'][20+i]=p
 return d
class Schema:
 def __init__(self,user):
  self.user=user
  self.tables={}
  for table,names,keys in [(ROOT,{'C000':'id','A001':'customer1','A002':'customer2'},['C000']),(CUSTOMER,{'C000':'customerId','A001':'description'},['C000'])]:
   fields={table+code:{'id':table+code,'kind':'text','definition':dictionary(table+code,target=CUSTOMER if table==ROOT and code.startswith('A') else '')} for code in names}
   self.tables[table]={'id':table,'fields':fields,'definitions':{k:v['definition'] for k,v in fields.items()},'spec':{'primaryKey':keys},'names':names}
 def table(self,t):
  if t==CUSTOMER and self.user.get('deny'):raise PermissionError('Denied target')
  return self.tables[t]
 def expression(self,t,k,a):return a+'.'+self.table(t)['names'][k[6:]]
 def source(self,t,a):return ('orders' if t==ROOT else 'customer')+' '+a

def column(cid,key,source=None,alias='',lookup=True):
 return {'id':cid,'key':key,**({'relation':{'sourceTable':ROOT,'table':CUSTOMER,'field':key[6:],'key':source,'from':0,'to':alias,'lookup':lookup}} if source is not None else {})}
class RelatedColumnsTests(unittest.TestCase):
 def setUp(self):
  self.mock=patch('erp.browser_query.Schema',Schema);self.mock.start();self.addCleanup(self.mock.stop)
  self.db=sqlite3.connect(':memory:');self.db.row_factory=sqlite3.Row;self.addCleanup(self.db.close)
  self.db.executescript("CREATE TABLE orders(id TEXT PRIMARY KEY,customer1 TEXT,customer2 TEXT); CREATE TABLE customer(customerId TEXT PRIMARY KEY,description TEXT); INSERT INTO customer VALUES('C1','Magnetic Inspection Lab'),('C2','ABC Services'); INSERT INTO orders VALUES('1','C1','C2'),('2','MISSING','C1'),('3','C2','C2');")
  self.cols=[column('id1',ROOT+'A001'),column('id2',ROOT+'A002'),column('desc1',CUSTOMER+'A001','A001','one'),column('desc2',CUSTOMER+'A001','A002','two')]
 def read(self,cols,order='r.id',offset=0):
  p=Plan(ROOT,cols,{});self.assertFalse(p.errors)
  sql='SELECT r.id'+p.selection(cols)+' FROM '+p.source('orders r')+' ORDER BY '+order+' LIMIT 2 OFFSET '+str(offset)
  return p,[dict(r) for r in self.db.execute(sql)]
 def test_out_of_order_two_customers_missing_and_paging(self):
  p,rows=self.read(self.cols)
  self.assertEqual(len(p.joins),2);self.assertEqual(rows[0]['display_2'],'Magnetic Inspection Lab');self.assertEqual(rows[0]['display_3'],'ABC Services')
  self.assertIsNone(rows[1]['display_2']);self.assertEqual(rows[1]['display_3'],'Magnetic Inspection Lab')
  _,nextpage=self.read(self.cols,offset=2);self.assertEqual(nextpage[0]['id'],'3')
  self.assertEqual(self.db.execute('SELECT COUNT(*) FROM '+p.source('orders r')).fetchone()[0],3)
 def test_reordering_does_not_rebind_descriptions(self):
  cols=[self.cols[i] for i in [3,1,2,0]];_,rows=self.read(cols)
  self.assertEqual(rows[0]['display_0'],'ABC Services');self.assertEqual(rows[0]['display_2'],'Magnetic Inspection Lab')
 def test_browser_aliases_and_related_sort(self):
  cols=[column('desc2',CUSTOMER+'A001','A002',2,False),column('desc1',CUSTOMER+'A001','A001',1,False)]
  p=Plan(ROOT,cols,{});self.assertFalse(p.errors)
  rows=list(self.db.execute('SELECT r.id FROM '+p.source('orders r')+' ORDER BY '+p.expressions['desc1']+' DESC,r.id'))
  self.assertEqual(rows[0]['id'],'1');self.assertEqual(len(rows),3)
  self.assertEqual(p.source(p.source('orders r')),p.source('orders r'))
 def test_conflicting_browser_alias_and_permission_rejected(self):
  cols=[column('a',CUSTOMER+'A001','A001',1,False),column('b',CUSTOMER+'A001','A002',1,False)]
  self.assertIn('b',Plan(ROOT,cols,{}).errors)
  p=Plan(ROOT,self.cols,{'deny':True});self.assertIn('desc1',p.errors);self.assertFalse(p.joins)
 def test_incomplete_composite_mapping_rejected(self):
  class Composite(Schema):
   def __init__(self,u):
    super().__init__(u);self.tables[CUSTOMER]['spec']['primaryKey']=['C000','C001']
  with patch('erp.browser_query.Schema',Composite):self.assertIn('desc1',Plan(ROOT,self.cols,{}).errors)
 def test_lookup_metadata_has_explicit_source_and_alias(self):
  r=row(ROOT+'MAIN  001000');r['strings'][2]='A001';r['strings'][8:11]=['AA','7001','A002'];r['strings'][33]='two'
  ref=reference(r,'AZ1303',ROOT);self.assertEqual((ref['key'],ref['to']),('A002','two'))

 def test_complete_composite_key_uses_every_segment(self):
  class Composite(Schema):
   def __init__(self,u):
    super().__init__(u)
    a=self.tables[ROOT];b=self.tables[CUSTOMER]
    a['names']['A003']='region';a['fields'][ROOT+'A003']={'id':ROOT+'A003','kind':'text','definition':dictionary(ROOT+'A003')}
    a['fields'][ROOT+'A001']['definition']['strings'][20]='A003'
    b['names']['C001']='customerId';b['names']['C000']='region';b['spec']['primaryKey']=['C000','C001']
    b['fields'][CUSTOMER+'C001']={'id':CUSTOMER+'C001','kind':'text','definition':dictionary(CUSTOMER+'C001')}
  with patch('erp.browser_query.Schema',Composite):
   p=Plan(ROOT,[self.cols[2]],{})
  self.assertFalse(p.errors);self.assertIn('r.region = dc1.region AND r.customer1 = dc1.customerId',p.joins[0])
 def test_browser_chained_alias_resolves_even_when_listed_first(self):
  class Chain(Schema):
   def __init__(self,u):
    super().__init__(u);self.tables[CUSTOMER]['names']['A002']='alternate'
    self.tables[CUSTOMER]['fields'][CUSTOMER+'A002']={'id':CUSTOMER+'A002','kind':'text','definition':dictionary(CUSTOMER+'A002',target=CUSTOMER)}
  first=column('first',CUSTOMER+'A001','A001',1,False)
  second=column('second',CUSTOMER+'A001','A002',2,False);second['relation'].update(sourceTable=CUSTOMER,**{'from':1})
  with patch('erp.browser_query.Schema',Chain):p=Plan(ROOT,[second,first],{})
  self.assertFalse(p.errors);self.assertEqual(len(p.joins),2);self.assertIn('dc1.alternate = dc2.customerId',p.joins[1])
 def test_filter_and_sort_use_specific_column_identity(self):
  from erp import browser_query
  cols=[column(ROOT+'MAIN  001000',CUSTOMER+'A001','A001',1,False),column(ROOT+'MAIN  002000',CUSTOMER+'A001','A002',2,False)]
  base={'from':'orders r','where':'1=1','args':[],'order':'r.id','orderArgs':[],'cap':None}
  with patch('erp.column_appearance.catalog',return_value=(cols,'AZ1318',0)),patch('erp.native.key_columns',return_value=[{'name':'id'}]):
   p=browser_query.compose({'table':ROOT,'browser':ROOT+'MAIN'},{},{'rules':[{'field':cols[0]['id'],'op':'eq','value':'Magnetic Inspection Lab'}],'sort':[{'field':cols[1]['id'],'direction':'asc'}]},base)
  rows=list(self.db.execute('SELECT r.id FROM '+p['from']+' WHERE '+p['where'].replace('%s','?')+' ORDER BY '+p['order'],p['args']))
  self.assertEqual([r['id'] for r in rows],['1']);self.assertEqual(p['from'].count('LEFT JOIN'),2)
