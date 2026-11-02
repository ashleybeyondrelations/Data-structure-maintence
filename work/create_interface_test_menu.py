"""Prepare the requested test-data menu through the existing native menu writer."""
import sys,json
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import native,navigation as nav
USER={'username':'INTERFACE_MENU_SETUP','studio':True,'group':'Z','menuFlags':{},'menuAccess':True}
nodes=[
 {'node_id':'APP:INTERFACE_TESTS','parent_id':'APP:DESIGN','node_kind':'page','title':'Interface tests','sort_order':0,'required_group':'Z','parameters':{'layout':'vertical-groups'}},
 {'node_id':'APP:INTERFACE_TESTS_OPEN','parent_id':'APP:DESIGN','node_kind':'menu','title':'Interface tests','sort_order':5,'target_menu_id':'APP:INTERFACE_TESTS','required_group':'Z'},
 {'node_id':'APP:INTERFACE_TESTS_PARENT','parent_id':'APP:INTERFACE_TESTS','node_kind':'unavailable','title':'Parent test records — pending creation','sort_order':0,'required_group':'Z','disabled_reason':'The parent test table, browser and records have not been created through the interface yet.'},
 {'node_id':'APP:INTERFACE_TESTS_CHILD','parent_id':'APP:INTERFACE_TESTS','node_kind':'unavailable','title':'Child test records — pending creation','sort_order':1,'required_group':'Z','disabled_reason':'The child test table, parent lookup, browser and records have not been created through the interface yet.'}
]
created=[]
for values in nodes:
 spec=native.definition('AZ1790');byname={c['name']:c['field'] for c in spec['columns']};old=native.get('AZ1790',values['node_id'],USER)
 if old:
  if values['node_id'] in ['APP:INTERFACE_TESTS_PARENT','APP:INTERFACE_TESTS_CHILD'] and old['native']['node_kind']=='browser':continue
  for key,value in values.items():assert (native.decode(old['native'][key]) if isinstance(value,dict) else old['native'][key])==value,(values['node_id'],key)
  continue
 result=native.save('AZ1790','',{byname[k]:v for k,v in values.items()},None,spec['token'],USER);created.append(result['record']['key_text'])
graph=nav.graph(USER);root=graph['pages']['APP:ROOT'];root_buttons=[x for x in root['items'] if x['kind']=='menu'];assert [x['page'] for x in root_buttons][:3]==['!!05','JAVA:Workflow3','APP:DESIGN']
link=next(x for x in graph['pages']['APP:DESIGN']['items'] if x['id']=='APP:INTERFACE_TESTS_OPEN');assert link['kind']=='menu' and link['page']=='APP:INTERFACE_TESTS'
page=graph['pages']['APP:INTERFACE_TESTS'];assert len(page['items'])==2 and all(x['kind'] in ['unavailable','browser'] for x in page['items'])
assert page['parent']=='APP:DESIGN';assert {x['id'] for x in page['items']}=={'APP:INTERFACE_TESTS_PARENT','APP:INTERFACE_TESTS_CHILD'}
report={'page':'APP:INTERFACE_TESTS','path':['Applications','Design and administration','Interface tests'],'createdNodes':created,'thirdMenuLocationVerified':True,'renderedItems':page['items'],'parentChildTablesCreated':all(x['kind']=='browser' for x in page['items']),'status':'Browser links installed.' if all(x['kind']=='browser' for x in page['items']) else 'Menu page prepared; waiting for table and browser registration.','newTables':[],'newFields':[]}
Path('outputs/interface-test-menu.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(report,indent=2))
