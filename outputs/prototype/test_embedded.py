import unittest
from unittest.mock import patch
from erp import embedded as e

def record(key,strings=None,numbers=None):
 s=['']*80;n=['0']*160
 for i,v in (strings or {}).items():s[i]=v
 for i,v in (numbers or {}).items():n[i]=v
 return {'key_text':key,'strings':s,'numbers':n}

def field(table,code,kind='C1',parent=None,parts=(),start=1,length=6):
 return record(table+code,{2:kind,16:'INT' if kind=='C5' else 'CHAR',17:parent[:2] if parent else '',18:parent[2:] if parent else '',**{20+i:p for i,p in enumerate(parts)}},{3:start,4:length})
class EmbeddedTests(unittest.TestCase):
 def test_scroll_definition_uses_existing_metadata(self):
  r=record('AA9501TABMEN001300',{3:'Options',10:'AA',11:'9501',12:'MASTER'},{0:2,1:96,2:11,3:16,5:1})
  result=e.definitions([r])[0];self.assertEqual(result['table'],'AA9501');self.assertEqual(result['geometry']['y'],209);self.assertEqual(result['browser'],'AA9501MASTER')
  self.assertEqual(e.definitions([record('not-a-scroll')]),[])
 def test_declared_child_editor_expands_legacy_suffix(self):
  r=record('AZ1033WFLDS 001000',{10:'AZ',11:'1333',14:'WEBMET'},{5:1})
  self.assertEqual(e.definitions([r])[0]['editScreen'],'AZ1333WEBMET')
  r['strings'][14]='AZ1333WEBMET'
  self.assertEqual(e.definitions([r])[0]['editScreen'],'AZ1333WEBMET')
 def test_parent_prefix_requires_declared_relation_and_complete_key(self):
  parent=[field('AA9001','C000')];children=[field('AA9501','C000',parent='AA9001'),field('AA9501','C001','C5',parent='AA9501',parts=['C000'])]
  self.assertEqual(e.parent_bindings(children,'AA9001',parent),[(children[0],parent[0])])
  with self.assertRaises(e.Unavailable):e.parent_bindings(children,'MF4050',parent)
 def test_metadata_child_preserves_all_parent_components(self):
  parents=[field('AZ1039','C000'),field('AZ1039','C001','C5'),field('AZ1039','C002')]
  children=[field('AZ1439','C000'),field('AZ1439','C001','C5'),field('AZ1439','C002',parent='AZ1039',parts=['C000','C001']),field('AZ1439','C003','C5')]
  self.assertEqual(len(e.parent_bindings(children,'AZ1039',parents)),3)
  children[2]['strings'][20]='A001'
  with self.assertRaises(e.Unavailable):e.parent_bindings(children,'AZ1039',parents)
 def test_numeric_keys_compare_semantically_without_padding(self):
  f=field('MF4051','C000','C5');self.assertEqual(e.identity('000012',f),e.identity('12',f))
  self.assertIn('CASE WHEN',e.expression(f));self.assertEqual(e.identity('1234567890123456789012345678901234567890',f),'1234567890123456789012345678901234567890')
  with self.assertRaises(e.Unavailable):e.identity('bad',f)
 def test_index_predicate_is_bound_and_scope_safe(self):
  d=field('AA9501','N014','B0');d['strings'][16]='BOOLEAN';rules=record('AA9501MASTER001000',{2:'N014',3:'I',4:'=FALSE',7:'AA',8:'9501',9:'AND'})
  sql,args=e.rule_predicate(rules,'AA9501',{'AA9501N014':d});self.assertIn(' = CAST(%s AS DECIMAL(65,16))',sql);self.assertEqual(args,['0'])
  for idx,value in [(4,'=Runtime.exec()'),(9,'OR'),(8,'9001'),(10,'; DROP TABLE x')]:
   bad=record('AA9501MASTER001000',{2:'N014',3:'I',4:'=FALSE',7:'AA',8:'9501',idx:value})
   with self.assertRaises(e.Unavailable):e.rule_predicate(bad,'AA9501',{'AA9501N014':d})
 def test_selection_is_rechecked_against_scoped_query(self):
  plan={'source':{'id':1},'where':'r.source_id=%s AND parent=%s','args':[1,'A']}
  with patch.object(e.m,'record_sql',return_value='fixture_native_rows r'),patch.object(e.m,'query',return_value=[]) as query:
   with self.assertRaises(PermissionError):e.member(plan,'OTHER')
   self.assertEqual(query.call_args.args[1],[1,'A','OTHER'])
 def test_forged_object_is_denied_before_query(self):
  frame={'securityGroup':'','screens':{},'panels':[]}
  with self.assertRaises(PermissionError):e.find(frame,'FORGED',{'group':'Z'})

 def test_java_lookup_columns_use_az1303_not_standalone_browser_columns(self):
  d=field('AZ1002','A001');col=record('AZ1002SCROLL001000',{2:'A001',3:'Field description',8:'AZ',9:'1002'});col['numbers'][4]='20'
  columns,omitted=e.lookup_columns([col],'AZ1002',{'AZ1002A001':d},{})
  self.assertEqual(columns[0]['key'],'AZ1002A001');self.assertEqual(columns[0]['label'],'Field description');self.assertEqual(omitted,0)
  col['strings'][24]='customSQL'
  self.assertEqual(e.lookup_columns([col],'AZ1002',{'AZ1002A001':d},{}),([],1))
