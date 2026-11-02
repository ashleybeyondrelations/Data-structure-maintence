"""Wire the prepared parent/child test workflow through shared SQL metadata.

Safe to rerun: existing sample records and user edits are preserved. No custom
browser, form renderer or record writer is introduced.
"""
import json
from pathlib import Path
from erp import metadata as m,native,frames,navigation as nav
from erp.db import connect,query
from register_native import snapshot,register

USER={'username':'INTERFACE_TEST_SETUP','studio':True,'group':'Z','menuFlags':{},'menuAccess':True}
TABLES=[('AZ1791','interface_test_parents','Parent test records'),('AZ1792','interface_test_children','Child test records')]
SCHEMAS=['''CREATE TABLE IF NOT EXISTS interface_test_parents (
 parent_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 sample_code VARCHAR(24) NOT NULL UNIQUE,
 name VARCHAR(90) NOT NULL,
 description VARCHAR(255) NOT NULL DEFAULT '',
 active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB''','''CREATE TABLE IF NOT EXISTS interface_test_children (
 child_id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 parent_id BIGINT NOT NULL,
 sample_code VARCHAR(24) NOT NULL UNIQUE,
 name VARCHAR(90) NOT NULL,
 quantity DECIMAL(12,2) NOT NULL DEFAULT 1,
 notes VARCHAR(255) NOT NULL DEFAULT '',
 active BOOLEAN NOT NULL DEFAULT TRUE,
 CONSTRAINT interface_test_child_parent FOREIGN KEY (parent_id)
 REFERENCES interface_test_parents(parent_id) ON UPDATE RESTRICT ON DELETE RESTRICT,
 CONSTRAINT interface_test_quantity CHECK (quantity >= 0)
) ENGINE=InnoDB''']

def clear():
 m.CACHE.clear();frames.CACHE.clear();native.invalidate();nav.CACHE.clear()

def setup():
 # IDs and SQL ownership are checked before issuing any DDL.
 for table,name,_ in TABLES:
  existing=m.records('AZ1001',keys=[table])
  if existing and (not native.definition(table) or native.definition(table)['sqlName']!=name):raise ValueError('Metadata ID is already owned: '+table)
  if existing and not m.schema_plan(table)['matches']:raise native.Conflict('The declared SQL schema changed; review it before reinstalling '+table)
 with connect() as db,db.cursor() as q:
  for sql in SCHEMAS:q.execute(sql)
 reports=[]
 for table,name,title in TABLES:
  plan=snapshot(table,name,title)
  codes={f['name']:f['code'] for f in plan['fields']}
  plan['spec']['descriptionField']=codes['name']
  for f in plan['fields']:
   f['descriptor']['browse']=f['name'] not in ['notes','description']
   f['record']['strings'][34]='Details'
   if f['name'] in ['parent_id','child_id','sample_code']:f['record']['strings'][34]='Identity'
  reports.append(register(plan));clear()
 def seed(table,code,values):
  spec=native.definition(table)
  existing=query('SELECT * FROM '+native.ident(spec['sqlName'])+' WHERE sample_code=%s',[code])
  if existing:return native.record_key(spec,existing[0])
  fields={c['name']:c['field'] for c in spec['columns']}
  result=native.save(table,'',{fields[k]:v for k,v in {'sample_code':code,**values}.items()},None,spec['token'],USER)
  return result['key']
 parents={}
 for code,name,description in [('SAMPLE-ALPHA','Sample Alpha','Parent with two linked child records.'),('SAMPLE-BETA','Sample Beta','Parent with two linked child records.'),('SAMPLE-GAMMA','Sample Gamma','Parent available for creating another child.')]:
  parents[code]=seed('AZ1791',code,{'name':name,'description':description,'active':True})
 for code,parent,name,qty in [('SAMPLE-A1','SAMPLE-ALPHA','Sample Alpha item one','2.50'),('SAMPLE-A2','SAMPLE-ALPHA','Sample Alpha item two','1.00'),('SAMPLE-B1','SAMPLE-BETA','Sample Beta item one','3.00'),('SAMPLE-B2','SAMPLE-BETA','Sample Beta item two','0.00')]:
  seed('AZ1792',code,{'parent_id':parents[parent],'name':name,'quantity':qty,'notes':'Editable sample record for the interface test workflow.','active':True})
 spec=native.definition('AZ1790');fields={c['name']:c['field'] for c in spec['columns']}
 for node,values in [
  ('APP:INTERFACE_TESTS',{'parent_id':'APP:DESIGN','node_kind':'page','title':'Interface tests','sort_order':0,'required_group':'Z','parameters':{'layout':'vertical-groups'}}),
  ('APP:INTERFACE_TESTS_OPEN',{'parent_id':'APP:DESIGN','node_kind':'menu','title':'Interface tests','sort_order':5,'target_menu_id':'APP:INTERFACE_TESTS','required_group':'Z'})]:
  if not native.get('AZ1790',node,USER):native.save('AZ1790','',{fields[k]:v for k,v in {'node_id':node,**values}.items()},None,spec['token'],USER)

 for node,table,title in [('APP:INTERFACE_TESTS_PARENT','AZ1791','Parent test records'),('APP:INTERFACE_TESTS_CHILD','AZ1792','Child test records')]:
  old=native.get('AZ1790',node,USER)
  if not old:
   native.save('AZ1790','',{fields[k]:v for k,v in {'node_id':node,'parent_id':'APP:INTERFACE_TESTS','node_kind':'unavailable','title':title,'sort_order':0 if table=='AZ1791' else 1,'required_group':'Z'}.items()},None,spec['token'],USER);old=native.get('AZ1790',node,USER)
  values={'node_kind':'browser','title':title,'browser_module':table[:2],'browser_table':int(table[2:]),'browser_id':'MASTER','disabled_reason':None}
  if all(old['native'].get(k)==v for k,v in values.items()):continue
  native.save('AZ1790',node,{fields[k]:v for k,v in values.items()},old['version'],spec['token'],USER)
 from install_interface_children import install as install_children
 child_tab=install_children()
 clear()
 report={'childTab':child_tab,'path':['Applications','Design and administration','Interface tests'],'tables':[{'table':t,'sqlName':n,'browser':t+'MASTER','editor':t+'MASTER','rows':query('SELECT COUNT(*) n FROM '+native.ident(n))[0]['n']} for t,n,_ in TABLES],'relationship':{'child':'AZ1792','parent':'AZ1791','field':'parent_id','onDelete':'RESTRICT'},'samplePolicy':'Insert missing sample codes only; preserve existing sample edits.','storage':'native SQL declared in AZ1001/AZ1002','generation':'Shared metadata browser and form renderer, native SQL writer, cached definitions.','registrations':reports}
 Path('outputs/interface-tests-implementation.json').write_text(json.dumps(report,indent=2,default=str)+'\n')
 return report

if __name__=='__main__':
 report=setup();print(json.dumps({k:v for k,v in report.items() if k!='registrations'},indent=2))
