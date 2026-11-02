"""Execute normal generators with historical SQL references explicitly denied."""
import ast,json,re,sys,time,hashlib,runpy
from pathlib import Path
from unittest.mock import patch
import pymysql
sys.path.insert(0,'outputs/prototype')
manifest=json.loads(Path('outputs/migration-archive.json').read_text());archived=set(manifest['tables']+manifest['views']);observed=set();denied=[];statements=0
note_archive=Path('outputs/note-log-archive.json')
if note_archive.exists():
 supplement=json.loads(note_archive.read_text())
 if supplement['status']=='verified':archived.update([n for t in supplement['tables'] for n in [t['liveName'],t['archiveName']]]+list(supplement['metadataSnapshots'])+['note_log_archive_manifest'])
original=pymysql.cursors.Cursor.execute
reference=re.compile(r'\b(?:FROM|JOIN|UPDATE|INTO|TABLE)\s+(?:`?([A-Za-z_][A-Za-z0-9_]*)`?\s*\.\s*)?`?([A-Za-z_][A-Za-z0-9_]*)`?',re.I)
def guarded(cursor,sql,args=None):
 global statements
 text=sql.decode() if isinstance(sql,bytes) else sql
 # Ignore quoted data literals; SQL identifiers are backtick-delimited.
 code=re.sub(r"'(?:''|\\.|[^'\\])*'", "''",text)
 for database,table in reference.findall(code):
  if database.casefold()==manifest['archiveDatabase'].casefold() or table in archived:
   denied.append({'database':database,'table':table});raise AssertionError('Generator accessed historical storage: '+table)
  if database.lower() not in ['information_schema','performance_schema']:observed.add(table)
 statements+=1;return original(cursor,sql,args)
with patch.object(pymysql.cursors.Cursor,'execute',guarded):
 runpy.run_path('work/verify_local_generation.py',run_name='__main__')
 from erp import metadata as m,navigation,frames,beans,dictionary_schema as d,relational_links
 from erp.db import query
 from generate_menus import run as regenerate
 from install_frame_variants import install as install_variants
 from install_interface_tests import setup as setup_interface
 from register_runtime_support import run as register_support
 user={'username':'NATIVE_GENERATION_AUDIT','studio':True,'group':'Z','menuFlags':{},'menuAccess':True}
 before=query('SELECT node_id,title,parameters FROM app_menu_nodes WHERE local_override=TRUE ORDER BY node_id')
 install_variants();setup_interface();register_support()
 regenerate() # Verify the actual menu publisher, not only its read-only plan.
 after=query('SELECT node_id,title,parameters FROM app_menu_nodes WHERE local_override=TRUE ORDER BY node_id');assert before==after
 graph=navigation.graph(user);assert graph['root'];assert graph['routes']
 assert query('SELECT COUNT(*) n FROM '+relational_links.toolbar_links())[0]['n']==3436
 assert m.schema_plan('AA9001')['matches'];assert m.schema_plan('AZ1792')['matches']
 # Compile each published record source without an archive fallback.
 from erp import sql_storage
 for sid,spec in sql_storage.catalog().items():assert spec['sqlName'] in sql_storage.source_sql(sid)
 assert not query('SELECT TABLE_NAME FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE()')
# Static references in executable SQL are inspected separately from reserved-name
# security lists and from intentionally retained, fail-closed historical tools.
files=[*Path('outputs/prototype/erp').glob('*.py'),*Path('outputs/prototype').glob('generate*.py'),*Path('outputs/prototype').glob('install*.py'),Path('outputs/prototype/register_runtime_support.py'),Path('outputs/prototype/register_native.py'),Path('outputs/prototype/import_workflow_menus.py')];static=[]
for path in files:
 tree=ast.parse(path.read_text())
 for node in ast.walk(tree):
  if isinstance(node,ast.Constant) and isinstance(node.value,str):
   for database,table in reference.findall(node.value):
    if table in archived:static.append({'file':str(path),'line':node.lineno,'table':table})
assert not static,static
report={'passed':not denied and not static,'archiveDatabase':manifest['archiveDatabase'],'deniedArchiveAttempts':denied,'sqlStatementsObserved':statements,'nativeRecordSourcesCompiled':len(sql_storage.catalog()),'menuPublisherExecuted':True,'nativeSetupGeneratorsExecuted':['mobile metadata','Parent/Child workflow setup','protected support metadata'],'localMenuOverridesPreserved':True,'menuRoutes':len(graph['routes']),'referencedRuntimeTables':sorted(observed),'staticFilesScanned':len(files),'staticArchivedSqlReferences':static,'runtimeCredentials':'bdk-only; archive reads denied by MySQL','historicalBootstrapTools':'Retained as historical source; normal runtime has no legacy fallback. Retired initial toolbar migration tools fail closed.'}
Path('outputs/native-generator-dependency-audit.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
