"""Register implemented web editor entry points in AZ1036 and link AZ1312 tools.

No new SQL tables/fields. Creation of native SQL tables is deliberately not
advertised as an implemented action: there is no interactive handler for it yet.
"""
import json,copy
from erp import metadata as m
from erp.db import connect,query,ROOT
from erp.studio_actions import ACTIONS,MODULE
from register_native import Registrar

LABELS={'screenEdit':'Design screen','screenNew':'New container','screenPanel':'New panel','browserLayout':'Design browser','lookupLayout':'Design lookup','menuEdit':'Design menu page'}
LINKS=[('AZ1039VISUAL','WEB:SCREEN:EDIT',1),('AZ1039VISUAL','WEB:SCREEN:NEW',2),('AZ1039VISUAL','WEB:SCREEN:PANEL',3),('AZ1018MASTER','WEB:BROWSER:LAYOUT',80),('AZ1003MASTER','WEB:LOOKUP:LAYOUT',80),('AZ1303MASTER','WEB:LOOKUP:LAYOUT',80),('AZ1790MASTER','WEB:MENU:EDIT',80)]

def install():
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text());classes={r['key_text'].strip():r for r in m.records('AZ1036')};headers={r['key_text']:r for r in m.records('AZ1018')};tools=m.records('AZ1312');toolbar_headers={r['key_text'] for r in m.records('AZ1012')};registered=[];linked=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   registrar=Registrar(q,['AZ1036','AZ1312','AZ1018','AZ1012'])
   # Changes to executable class/toolbar metadata must invalidate live catalogs.
   for table in ['AZ1036','AZ1312','AZ1012']:
    q.execute('UPDATE sources SET metadata_file=TRUE WHERE id=%s',(registrar.sources[table]['id'],))
   for key,spec in ACTIONS.items():
    old=classes.get(key)
    if old:
     if old['strings'][15].strip()!=MODULE or old['strings'][16].strip()!=spec['method']:raise ValueError('Class key is already registered for another implementation: '+key)
    else:
     row=registrar.record('AZ1036',key.ljust(60));row['strings'][0]=row['key_text'];row['strings'][1]=LABELS[spec['method']];row['strings'][12]='Web editor entry point; requires studio access';row['strings'][15]=MODULE;row['strings'][16]=spec['method'];registrar.put('AZ1036',row);registered.append(key)
   header=copy.deepcopy(headers['AZ1039VISUAL'])
   if header['strings'][27].strip()!='VISUAL':header['strings'][27]='VISUAL';registrar.put('AZ1018',header,replace=True);headers[header['key_text']]=header
   for browser,key,position in LINKS:
    header=headers.get(browser)
    if not header:raise ValueError('Missing editor catalog browser: '+browser)
    prefix=browser[:6]+(header['strings'][27].strip() or 'MASTER').ljust(6)
    if key=='WEB:SCREEN:NEW' and any(r['key_text'].startswith(prefix) and float(r['numbers'][8] or 0) and r['strings'][9].strip().startswith('EDIT') for r in tools):continue
    if prefix not in toolbar_headers:
     toolbar=registrar.record('AZ1012',prefix);toolbar['strings'][0]=prefix;toolbar['strings'][1]='Web editor tools';registrar.put('AZ1012',toolbar);toolbar_headers.add(prefix)
    existing=next((r for r in tools if r['key_text'].startswith(prefix) and r['strings'][9].strip()==key),None)
    if existing:linked.append({'browser':browser,'tool':existing['key_text'],'class':key});continue
    used={r['key_text'] for r in tools};number=next((i for i in range(80,99) if prefix+str(i).zfill(2) not in used),None)
    if number is None:raise ValueError('No free studio tool slot: '+prefix)
    row=registrar.record('AZ1312',prefix+str(number).zfill(2));row['strings'][0]=row['key_text'];row['strings'][1]=row['strings'][2]=LABELS[ACTIONS[key]['method']];row['strings'][4]='Z';row['strings'][9]=key;row['numbers'][0]=str(position)
    if ACTIONS[key]['method']=='screenNew':row['numbers'][8]='1';row['numbers'][10]='1'
    if ACTIONS[key]['method'] in ['screenNew','menuEdit']:row['numbers'][9]='1'
    registrar.put('AZ1312',row);tools.append(row);linked.append({'browser':browser,'tool':row['key_text'],'class':key})
   q.execute("INSERT IGNORE INTO app_menu_nodes(node_id,parent_id,node_kind,title,sort_order,browser_module,browser_table,browser_id,required_group,source_system,local_override,active) VALUES('APP:CLASSADMIN','APP:DESIGN','browser','Class actions',4,'AZ',1036,'MASTER','Z','app',TRUE,TRUE)")
   transitions=registrar.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 manifest['tables'].extend(transitions);manifest_path.write_text(json.dumps(manifest,indent=2))
 report_path=ROOT.parent/'studio-action-registration.json'
 previous=json.loads(report_path.read_text()) if report_path.exists() else {}
 report={'registeredClasses':sorted(ACTIONS),'registeredClassesThisRun':registered,'toolbarLinks':linked,'classModule':MODULE,'reviewMenu':'APP:CLASSADMIN','sourceTransitions':previous.get('sourceTransitions',[])+transitions,'cacheTrackedCatalogs':['AZ1036','AZ1312','AZ1012'],'newTables':[],'newFields':[],'unimplementedWorkflowSteps':['Create native SQL table and field definitions through an interactive toolbar action','Create a new browser or lookup definition without an existing same-table template'],'UIEndToEndTestCompleted':False}
 report_path.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(report,indent=2))
 return report
if __name__=='__main__':install()
