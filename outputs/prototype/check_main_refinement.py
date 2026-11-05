"""Read-only semantic checks for the MAIN metadata refinement."""
import json,hashlib,gzip
from pathlib import Path
from collections import Counter
from erp import metadata as m,frames,column_appearance,embedded
from erp.db import read_session
from install_main_workspace import TITLES

def digest(r):return hashlib.sha256(json.dumps(r,sort_keys=True,default=str).encode()).hexdigest()
def owned(key):return key[:6] in TITLES and key[6:10]=='MAIN'
def on(row):return not float(row['numbers'][55] or 0)
def binding(row):return ''.join(v.strip() for v in row['strings'][2:5])

snapshot=Path('validation/main-refinement/forms-before.json')
before=json.loads(snapshot.read_text() if snapshot.exists() else gzip.decompress(Path(str(snapshot)+'.gz').read_bytes()))['records']
report={'forms':{},'legacyRecordsChecked':0,'legacyChanges':[],'failures':[]}
with read_session():
 for table,old in before.items():
  current={r['key_text']:r for r in m.records(table)}
  for row in old:
   if owned(row['key_text']):continue
   report['legacyRecordsChecked']+=1
   if digest(row)!=digest(current.get(row['key_text'])):report['legacyChanges'].append(table+':'+row['key_text'])
 for table,title in TITLES.items():
  try:
   frame=frames.definition(table+'MAIN');problem=frames.launch_problem(frame)
   if problem:raise AssertionError(problem)
   old_fields=[r for r in before['AZ1333'] if r['key_text'][:6]==table and owned(r['key_text']) and on(r) and r['strings'][30]!='STATIC']
   # Active controls in the compiled frame include ordinary data plus guidance.
   actual=[f for s in frame['screens'].values() for f in s['fields'] if not f['ignored'] and f['ui']['kind']!='static' and f.get('storage')!='temporary']
   derived=[f for s in frame['screens'].values() for f in s['fields'] if not f['ignored'] and f.get('storage')=='temporary']
   if table=='AZ1002':assert len(derived)==1 and derived[0]['temporaryBinding']['object']=='fieldSchemaPreview'
   assert Counter(binding(r) for r in old_fields)==Counter(f['key'] for f in actual),'Binding coverage changed'
   current={r['key_text']:r for r in m.records('AZ1333',prefix=table)}
   originals={binding(r):r for r in old_fields}
   for f in actual:
    old=originals[f['key']];new=current[f['id']]
    for slot in [25,31,32,43,44,45,46,47,48,54,59,64]:assert old['strings'][slot]==new['strings'][slot],(f['key'],'hook/default',slot)
    for slot in [52,57,66,67]:assert old['numbers'][slot]==new['numbers'][slot],(f['key'],'behavior',slot)
    assert f['helpContent'],(f['key'],'missing help')
    assert f['placement']['data']['x']+f['displayLength']*8+(32 if f['lookup'] else 0)<=880,(f['key'],'input overflow')
   for context,name in [('browser','MAIN'),('lookup','MAIN'),('lookup','MAINEM')]:
    cols,_,omitted=column_appearance.catalog(table,table+name,context)
    assert cols and not omitted,(context,name,'omitted columns',omitted)
    assert len({c['key'] for c in cols})==len(cols),(context,name,'duplicate column bindings')
   for obj in [o for s in frame['screens'].values() for o in s.get('embeddedBrowsers',[])]:
    if obj['browser'].endswith('MAINEM'):embedded.parent_bindings(embedded.keys(obj['table']),table,embedded.keys(table))
   report['forms'][table]={'title':title,'activeFields':len(actual),'tabs':[p.get('label',p.get('id')) for p in frame['panels'] if not p.get('hidden')],'launchable':True,'hooksAndDefaultsPreserved':True}
  except Exception as error:report['failures'].append({'table':table,'error':str(error),'type':type(error).__name__})
Path('validation/main-refinement/forms-check.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(report,indent=2))
assert not report['legacyChanges'],report['legacyChanges'][:10]
assert not report['failures'],report['failures']
