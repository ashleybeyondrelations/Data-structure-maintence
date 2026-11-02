"""Menu and toolbar joins over current metadata-derived native SQL tables."""
from .dictionary_schema import definition
from .native import ident

def target(table):
 spec=definition(table)
 if not spec:raise ValueError('Missing native SQL definition: '+table)
 fields={c['code']:c['name'] for c in spec['columns']}
 return ident(spec['sqlName']),fields

def toolbar_links():
 name,fields=target('AZ1039')
 predicates=' AND '.join('c.'+ident(fields[code])+'=t.'+ident(column) for code,column in [('C000','container_module'),('C001','container_table'),('C002','container_id')])
 return '(SELECT t.*,c.__legacy_key container_key,p.program_id legacy_program FROM toolbar_frame_targets t LEFT JOIN '+name+' c ON '+predicates+' LEFT JOIN toolbar_target_provenance p ON p.toolbar_key=t.toolbar_key) toolbar_links'

def menu_links():
 browser,bf=target('AZ1018');frame,ff=target('AZ1039')
 def join(alias,fields,prefix):return ' AND '.join(alias+'.'+ident(fields[code])+'=n.'+ident(prefix+suffix) for code,suffix in [('C000','module'),('C001','table'),('C002','id')])
 return '(SELECT n.*,b.__legacy_key browser_key,c.__legacy_key container_key FROM app_menu_nodes n LEFT JOIN '+browser+' b ON '+join('b',bf,'browser_')+' LEFT JOIN '+frame+' c ON '+join('c',ff,'container_')+') menu_links'
