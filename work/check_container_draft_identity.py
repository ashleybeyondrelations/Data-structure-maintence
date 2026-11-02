import sys,json
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
import test_runtime as runtime
from urllib.parse import quote
from erp.db import connect
runtime.RuntimeTests.setUpClass();draft=None
try:
 candidates=json.loads(Path('outputs/java-screen-gap-inventory.json').read_text())['sameNamedContentScreenExamples']
 for screen in candidates:
  frame,_=runtime.request('/api/frame?screen='+quote(screen))
  save=next((a for a in frame['commands'] if a['operation']=='save' and not a['reason']),None)
  if not save:continue
  result,_=runtime.request('/api/draft',{'screen':screen,'frame':True,'command':save['id'],'values':{}});draft=result['id']
  assert result['saved'] and result['scope']=='prototype_draft'
  print('PASS: container '+screen+' saves its own frame draft without a same-named content screen.');break
 else:raise AssertionError('No enabled Save command found in identity-gap fixtures')
finally:
 if draft:
  with connect() as db,db.cursor() as q:q.execute('DELETE FROM prototype_drafts WHERE id=%s AND owner_user=%s',(draft,'PET010'))
 runtime.RuntimeTests.tearDownClass()
