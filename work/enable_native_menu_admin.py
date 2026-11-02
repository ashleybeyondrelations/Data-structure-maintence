import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import native,native_schema
spec=native.definition('AZ1790');codes={c['name']:c['field'] for c in spec['columns']};values={'node_id':'APP:MENUADMIN','parent_id':'APP:ROOT','node_kind':'browser','title':'Menu administration','sort_order':99,'browser_module':'AZ','browser_table':1790,'browser_id':'MASTER','required_group':'Z'}
result=native.save('AZ1790','',{codes[k]:v for k,v in values.items()},None,spec['token'],{'username':'metadata-registration','studio':True})
print('Created metadata-defined menu administration route:',result['key']);print('Schema matches:',native_schema.plan('AZ1790')['matches'])
