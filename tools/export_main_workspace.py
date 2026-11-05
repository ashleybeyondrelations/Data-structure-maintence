"""Export only new MAIN metadata and menu data; no business/session data."""
import json,sys
from collections import defaultdict
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m
from erp.db import query
from install_main_workspace import TITLES
keys=defaultdict(set)
for name in ['main-workspace-installed.json','main-workspace-extension.json','main-workspace-browserall.json']:
 for identity in json.loads((ROOT/'validation'/name).read_text())['added']:
  table,key=identity.split(':',1);keys[table].add(key)
for t in TITLES:keys['AZ1036'].add(('EDIT'+t+'MAIN').ljust(60))
rows={t:m.records(t,keys=sorted(ids)) for t,ids in keys.items()}
for t,ids in keys.items():
 if {r['key_text'] for r in rows[t]}!=ids:raise RuntimeError('Missing owned metadata: '+t)
menus=query('SELECT * FROM app_menu_nodes WHERE node_id IN (%s,%s) OR node_id LIKE %s ORDER BY sort_order,node_id',['APP:MAIN','APP:MAINOPEN','APP:MAIN:%'])
output={'scope':'New MAIN authoring metadata only; original catalogs, business records and sessions excluded.','records':rows,'menus':menus}
lines=['{','  \"scope\": '+json.dumps(output['scope'])+',','  \"records\": {']
for index,(table,records) in enumerate(rows.items()):
 lines.append('    '+json.dumps(table)+': [')
 lines.extend('      '+json.dumps(row,separators=(',',':'),default=str)+(',' if i<len(records)-1 else '') for i,row in enumerate(records))
 lines.append('    ]'+(',' if index<len(rows)-1 else ''))
lines.extend(['  },','  \"menus\": '+json.dumps(menus,separators=(',',':'),default=str),'}'])
(ROOT/'outputs/main-workspace-data.json').write_text('\n'.join(lines)+'\n');print(json.dumps({'records':sum(map(len,rows.values())),'menus':len(menus),'file':'outputs/main-workspace-data.json'}))
