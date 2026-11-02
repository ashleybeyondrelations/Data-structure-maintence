import sys,json,subprocess
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,native
from erp.db import connect
credentials={'username':'PET010','password':m.records('HR7020',keys=['PET010'])[0]['strings'][2].strip()}
try:
 result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_frame_commands.cjs'],input=json.dumps(credentials),text=True)
 raise SystemExit(result.returncode)
finally:
 p=Path('work/frame-command-test-key.json')
 if p.exists():
  key=json.loads(p.read_text());record=native.get('AZ1790',key)
  if record:native.save('AZ1790',key,{},record['version'],native.definition('AZ1790')['token'],{'studio':True,'group':'Z','username':'PET010'},'delete')
  p.unlink()
 p=Path('work/frame-command-draft-id.json')
 if p.exists():
  with connect() as db,db.cursor() as q:q.execute('DELETE FROM prototype_drafts WHERE id=%s AND owner_user=%s',(json.loads(p.read_text()),'PET010'))
  p.unlink()
