"""Java-compatible scoped child IDs and atomic native SQL allocation."""
import unittest,uuid
from concurrent.futures import ThreadPoolExecutor
from unittest.mock import patch
from erp import child_keys as ck,metadata as m,native,dictionary_schema as ds,row_writer
from erp.db import connect,query
TABLE='ZZ9901';USER={'username':'CHILD_KEY_TEST','group':'Z','studio':True}
def dictionary(code,kind,width):
 r={'key_text':TABLE+code,'strings':['']*100,'numbers':['0']*100};r['strings'][2]=kind;r['numbers'][2]=str(width);return r
class ChildKeyTests(unittest.TestCase):
 def setUp(self):
  self.name='test_child_key_'+uuid.uuid4().hex[:12]
  self.keys=[dictionary('C000','C1',6),dictionary('C001','C5',3)];self.header={'strings':['']*100,'numbers':['0']*100};self.header['numbers'][39]='10'
  cols=[{'code':code,'field':TABLE+code,'name':name,'label':name,'sqlType':typ,'nullable':False} for code,name,typ in [('C000','parent','varchar(6)'),('C001','item','bigint'),('A001','title','varchar(80)')]]
  self.spec={'table':TABLE,'sqlName':self.name,'columns':cols,'primaryKey':['C000','C001'],'token':'fixture','role':'application','access':{'read':'studio','write':'studio'},'allowCreate':True,'allowDelete':True}
  with connect() as db,db.cursor() as q:
   q.execute('CREATE TABLE '+native.ident(self.name)+' (parent VARCHAR(6) NOT NULL,item BIGINT NOT NULL,title VARCHAR(80) NOT NULL,PRIMARY KEY(parent,item))')
   q.execute('INSERT INTO '+native.ident(self.name)+' VALUES(%s,%s,%s),(%s,%s,%s)',['P1',5,'Existing','P2',900,'Other parent'])
  self.patches=[patch.object(m,'records',side_effect=lambda t,**kw:self.keys if t=='AZ1002' else [self.header]),patch.object(ds,'definition',return_value=self.spec),patch.object(native,'definition',return_value=self.spec),patch.object(ds,'require_current'),patch.object(ds,'REVISION',query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision'])]
  for p in self.patches:p.start()
 def tearDown(self):
  for p in reversed(self.patches):p.stop()
  with connect() as db,db.cursor() as q:q.execute('DROP TABLE '+native.ident(self.name))
 def test_java_interval_is_parent_scoped_without_rounding(self):
  a=ck.prepare(TABLE,{TABLE+'C000':'P1'});self.assertEqual(a['suggested'],'15')
  self.assertEqual(ck.prepare(TABLE,{TABLE+'C000':'EMPTY'})['suggested'],'10')
  for interval in ['0','-3']:
   self.header['numbers'][39]=interval;self.assertEqual(ck.prepare(TABLE,{TABLE+'C000':'P1'})['suggested'],'6')
 def test_only_complete_composite_c5_keys_are_eligible(self):
  self.assertIsNone(ck.prepare(TABLE,{}));self.assertIsNone(ck.prepare(TABLE,{TABLE+'A001':'P1'}))
  self.keys[-1]['strings'][2]='C1';self.assertIsNone(ck.prepare(TABLE,{TABLE+'C000':'P1'}))
  self.keys=[dictionary('C000','C5',3)];self.assertIsNone(ck.prepare(TABLE,{}))
 def test_concurrent_saves_recheck_suggestions_without_overwriting(self):
  scope={TABLE+'C000':'P1'};a=ck.prepare(TABLE,scope);b=ck.prepare(TABLE,scope);self.assertEqual(a['suggested'],b['suggested'])
  def save(allocation,title):return row_writer.save_columns(TABLE,'',{'C000':'P1','C001':allocation['suggested'],'A001':title},None,'fixture',USER,_child_key=allocation)
  with ThreadPoolExecutor(max_workers=2) as pool:results=list(pool.map(lambda args:save(*args),[(a,'One'),(b,'Two')]))
  self.assertEqual(len({r['key'] for r in results}),2)
  self.assertEqual([r['item'] for r in query('SELECT item FROM '+native.ident(self.name)+" WHERE parent='P1' ORDER BY item")],[5,15,25])
  # Java permits hand-edited IDs; keep them rather than replacing the user's value.
  result=row_writer.save_columns(TABLE,'',{'C000':'P1','C001':'7','A001':'Manual'},None,'fixture',USER,_child_key=a)
  self.assertEqual(result['record']['native']['item'],7)
 def test_parent_sql_identity_translation_is_used_for_the_scope(self):
  from erp import beans
  self.spec['adapter']='record';self.spec['columns'][0]['converted']=True
  plan={'keys':['C000','C001']}
  with patch.object(beans,'definition',return_value=plan),patch.object(beans,'blank',return_value={}),patch.object(beans,'pack_key',return_value='original parent key'),patch.object(beans,'physical_values',return_value={'parent':'P1'}) as convert:
   self.assertEqual(ck.prepare(TABLE,{TABLE+'C000':'OLD'})['suggested'],'15')
   self.assertEqual(convert.call_args.args[2],{'C000'})
 def test_overflow_is_reported_without_inserting_a_row(self):
  self.header['numbers'][39]='100'
  with self.assertRaisesRegex(ValueError,'fits'):ck.prepare(TABLE,{TABLE+'C000':'P2'})
  self.assertEqual(query('SELECT COUNT(*) n FROM '+native.ident(self.name))[0]['n'],2)
if __name__=='__main__':unittest.main()
