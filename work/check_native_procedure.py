import sys,json,subprocess
sys.path.insert(0,'outputs/prototype')
from erp import native,native_schema,metadata as m
from erp.db import ROOT,query
before=[(r['id'],r['revision'],r['row_count']) for r in query('SELECT id,revision,row_count FROM sources ORDER BY id')]
run=subprocess.run([sys.executable,'outputs/prototype/register_native.py','--table-id','AZ1790','--sql-table','app_menu_nodes','--title','Menu definitions','--apply'],check=True,capture_output=True,text=True);assert json.loads(run.stdout)['alreadyRegistered']
after=[(r['id'],r['revision'],r['row_count']) for r in query('SELECT id,revision,row_count FROM sources ORDER BY id')];assert before==after
plan=native_schema.plan('AZ1790');assert plan['matches'] and not plan['steps'];run=subprocess.run([sys.executable,'outputs/prototype/native_schema_tool.py','--table','AZ1790','--apply','--token',plan['nativePlanToken']],check=True,capture_output=True,text=True);assert json.loads(run.stdout)['changes']==0
sample={'sqlType':'binary(2)','label':'Opaque key','nullable':False};assert native.coerce('00ff',sample)==b'\x00\xff'
try:native.coerce(1000000000,sample);raise AssertionError('integer byte allocation accepted')
except ValueError:pass
print('Adoption is idempotent; reviewed native schema apply is a no-op; binary validation passed.')
