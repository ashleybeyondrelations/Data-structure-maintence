import unittest
from unittest.mock import patch
from erp import query_adapters as q,metadata as m,production

def field(key,name,kind='CHAR'):
 s=['']*75;n=['0']*151;s[3]=name;s[16]=kind
 if key[6]=='C':n[3]='1';n[4]='8'
 return {'key_text':key,'strings':s,'numbers':n}
def row(key):return {'key_text':key,'strings':['']*75,'numbers':['0']*151}
def context():return {'tables':{'apmfworkorder':['MF4050'],'mfworkorder':['MF4050'],'apmfworkorderstops':['MF4051']},'sources':{'MF4050':{'id':1},'MF4051':{'id':2}},'fields':{'MF4050':[field('MF4050C000','workOrderId'),field('MF4050A012','workOrderStatus'),field('MF4050N001','quantity','DECIMAL')],'MF4051':[field('MF4051C000','workOrderId'),field('MF4051A001','status')]}}
class QueryAdapterTests(unittest.TestCase):
 def test_filter_literals_are_bound_and_legacy_trailing_and_is_supported(self):
  p=q.Query('MF4050',context());sql=p.condition("1=1 AND apmfWorkOrder.workOrderStatus IN ('R','S') AND")
  self.assertEqual(p.args,['1','1','R','S']);self.assertNotIn("'R'",sql);self.assertIn(' IN (%s,%s)',sql)
 def test_grouped_boolean_precedence(self):
  p=q.Query('MF4050',context());sql=p.condition("(workOrderStatus='R' OR workOrderStatus='S') AND quantity >= 10")
  self.assertIn(' OR ',sql);self.assertIn(' AND ',sql);self.assertIn('CAST(',sql);self.assertEqual(p.args,['R','S','10'])
 def test_join_aliases_and_qualified_names(self):
  p=q.Query('MF4050',context());p.join('LEFT JOIN apmfWorkOrderStops AS stops ON stops.workOrderId=apmfWorkOrder.workOrderId')
  self.assertIn('LEFT JOIN',p.from_sql());self.assertIn('j0.key_text',p.joins[0][2]);p.condition("stops.status <> 'VOID'");self.assertEqual(p.args,['VOID'])
 def test_null_not_in_order_and_limit(self):
  p=q.Query('MF4050',context());sql=p.condition("workOrderStatus IS NOT NULL AND workOrderStatus NOT IN ('Q')")
  self.assertIn('IS NOT NULL',sql);self.assertIn('NOT IN',sql)
  terms,cap=p.order('ORDER BY quantity DESC, workOrderStatus ASC LIMIT 1500');self.assertEqual(cap,1500);self.assertTrue(terms[0].endswith(' DESC'));self.assertTrue(terms[1].endswith(' ASC'))
 def test_sql_statements_functions_and_unknown_fields_rejected(self):
  for clause in ["1=1; DROP TABLE legacy_records",'SLEEP(1)=0','unknown=1','apmfWorkOrder.password=1','1=1 -- comment','quantity IN (SELECT 1)','1=1 OR','1=1 UNION SELECT 1']:
   with self.subTest(clause=clause),self.assertRaises(ValueError):q.Query('MF4050',context()).condition(clause)
 def test_join_binds_come_before_where_and_order_binds(self):
  p=q.Query('MF4050',context());p.join("INNER JOIN apmfWorkOrderStops s ON s.status='ready' AND s.workOrderId=apmfWorkOrder.workOrderId");p.condition("workOrderStatus='R'");p.order('ORDER BY COALESCE(quantity,0)');self.assertEqual(p.args,['ready','R','0'])
 def test_lookup_uses_same_scope_for_count_search_and_paging(self):
  plan={'where':'r.description=%s','args':['restricted'],'from':'legacy_records r','order':'r.key_text DESC','orderArgs':[],'cap':26}
  calls=[]
  def query(sql,args):calls.append((sql,args));return [{'n':100}] if 'COUNT(*)' in sql else []
  with patch('erp.definition_cache.get',side_effect=lambda kind,key,load:(load(),False)),patch('erp.native.table_definition',return_value=None),patch.object(m,'source',return_value={'id':1,'path':'test'}),patch.object(m,'query',side_effect=query),patch('erp.browser_columns.validated',return_value=([],{},[])),patch.object(m,'records',return_value=[]):
   data=m.lookup('MF4050',search='a%',offset=25,query_plan=plan)
  self.assertEqual(data['total'],26);self.assertEqual(calls[1][1][-2:],[1,25]);self.assertEqual(calls[0][1][0],'restricted');self.assertIn('r.description=%s',calls[1][0]);self.assertEqual(calls[0][1][1],'%a\\%%')
 def test_mysql_json_null_and_zero_dates_are_null_but_iso_dates_are_preserved(self):
  c=context();c['fields']['MF4050'].append(field('MF4050N000','due','DATETIME'));p=q.Query('MF4050',c);predicate=p.condition('due IS NULL')
  for value,expected in [('JSON_ARRAY(NULL)',1),("JSON_ARRAY('2026-10-31 12:00:00')",0),("JSON_ARRAY('0')",1)]:
   with self.subTest(value=value):self.assertEqual(m.query('SELECT '+predicate+' AS matched FROM (SELECT '+value+' numbers) r',p.args)[0]['matched'],expected)
 def test_forged_selection_cannot_escape_production_scope(self):
  plan={'from':'legacy_records r','where':'r.description=%s','args':['allowed'],'order':'r.key_text','orderArgs':[],'cap':None}
  with patch.object(production,'query_plan',return_value=plan),patch.object(m,'query',return_value=[]) as query,self.assertRaises(PermissionError):production.require_members({},['forged'])
  self.assertEqual(query.call_args.args[1],['allowed','forged'])
 def test_index_inclusion_and_exclusion_literals(self):
  index=row('MF4050MASTER');index['strings'][2]='C000'
  rule=row('MF4050MASTER001000');rule['strings'][2]='A012';rule['strings'][3]='E';rule['strings'][4]='Q'
  with patch.object(q,'catalog',return_value=context()),patch.object(q,'index_records',return_value=([index],[rule])):
   plan=q._plan('index-test','test','MF4050MASTER','','','','MASTER')
  self.assertIn('<> %s',plan['where']);self.assertEqual(plan['args'],['Q'])
 def test_unknown_route_definition_is_not_silently_unfiltered(self):
  with patch.object(m,'records',return_value=[]),self.assertRaises(ValueError):production.query_plan({'productionKey':'missing','browser':'MF4050MASTER'})
if __name__=='__main__':unittest.main()
