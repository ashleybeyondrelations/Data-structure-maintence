"""Each foreign-key field gets its own related record's description."""
import unittest
from unittest.mock import patch
from erp import frames as f,native

def dictionary(key,width=0):
 s=['']*63;n=['0']*34;s[0]=key;s[2]='C0';n[2]=str(width or 20);n[3]='1';n[4]=str(width)
 return {'key_text':key,'strings':s,'numbers':n}
class RelatedDescriptionTests(unittest.TestCase):
 def test_two_fields_to_same_table_do_not_reuse_last_loaded_record(self):
  fields=[{'id':'first','table':'AA9001','key':'AA9001A010','lookup':{'table':'AA9002'}},{'id':'second','table':'AA9001','key':'AA9001A011','lookup':{'table':'AA9002'}}]
  definitions={'AA9001':[dictionary('AA9001A010'),dictionary('AA9001A011')],'AA9002':[dictionary('AA9002C000',3)]}
  beans={'AA9001':{'A010':'USA','A011':'CAN'},'AA9002':{'A001':'Canada'}}
  def records(table,keys):return [{'strings':['',{'USA':'United States','CAN':'Canada'}[keys[0]]]}]
  with patch.object(f.native,'definition',return_value=None),patch.object(f.m,'records',side_effect=records):
   self.assertEqual(f.related_description(fields[0],beans,{},definitions),'United States');self.assertEqual(f.related_description(fields[1],beans,{},definitions),'Canada')
   beans['AA9001']['A010']='';self.assertEqual(f.related_description(fields[0],beans,{},definitions),'')
 def test_composite_key_is_built_from_this_fields_source_values(self):
  d=dictionary('AA9001A011');d['strings'][20]='A010'
  first=dictionary('AA9002C000',2);second=dictionary('AA9002C001',3);second['numbers'][3]='3'
  definitions={'AA9001':[d],'AA9002':[first,second]};field={'id':'related','table':'AA9001','key':d['key_text'],'lookup':{'table':'AA9002'}}
  with patch.object(f.native,'definition',return_value=None),patch.object(f.m,'records',return_value=[{'strings':['','Composite description']}]) as read:
   self.assertEqual(f.related_description(field,{'AA9001':{'A010':'US','A011':'001'}},{},definitions),'Composite description');self.assertEqual(read.call_args.kwargs['keys'],['US001'])
 def test_missing_related_record_clears_description(self):
  definitions={'AA9001':[dictionary('AA9001A010')],'AA9002':[dictionary('AA9002C000',3)]};field={'id':'missing','table':'AA9001','key':'AA9001A010','lookup':{'table':'AA9002'}}
  with patch.object(f.native,'definition',return_value=None),patch.object(f.m,'records',return_value=[]):self.assertEqual(f.related_description(field,{'AA9001':{'A010':'BAD'}},{},definitions),'')
 def test_live_billto_country_description_reads_related_A001(self):
  from erp import metadata as m
  native.begin_request();source=m.source('AR2011')
  rows=m.query("SELECT key_text,strings,numbers FROM "+m.record_sql(source['id'])+" WHERE JSON_UNQUOTE(JSON_EXTRACT(strings,'$[8]')) NOT IN ('','0') LIMIT 1")
  if not rows:self.skipTest('No Bill-to country reference is populated.')
  row=m.unpack(rows[0]);code=str(row['strings'][8]).strip();d=m.records('AZ1002',keys=['AR2011A008'])[0];target=''.join(v.strip() for v in d['strings'][17:19]);keys=[d for d in m.records('AZ1002',prefix=target) if d['key_text'][6:7]=='C'];expected=m.records(target,keys=[f.legacy_lookup_key(keys,[code])])
  if not expected:self.skipTest('The sampled country reference is missing.')
  controls=[r for r in m.records('AZ1333',prefix='AR2011') if ''.join(v.strip() for v in r['strings'][2:5])=='AR2011A008' and 'MOB' not in r['key_text'][:12]]
  if not controls:self.skipTest('No Bill-to country control is defined.')
  model=m.definition(controls[0]['key_text'][:12].strip())[0];field=next(x for x in model['fields'] if x['key']=='AR2011A008')
  frame={'id':'AR2011MASTER','cacheToken':model['cacheToken'],'table':'AR2011','header':model['id'],'panels':[],'screens':{model['id']:{**model,'fields':[field]}},'warnings':[],'enforceSecurity':False}
  user={'username':'DESCRIPTION_TEST','studio':True,'group':'Z','company':'TEST','location':'MASTER','fileSystem':'CUBE'}
  result=f.run(frame,user,row['key_text'])
  self.assertEqual(result['descriptions'][field['id']],str(expected[0]['strings'][1]).strip())
