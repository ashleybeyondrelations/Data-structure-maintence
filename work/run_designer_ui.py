import sys,json,subprocess
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
r=m.records('HR7020',keys=['PET010'])[0]
p=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_screen_designer_ui.cjs'],input=json.dumps({'username':'PET010','password':r['strings'][2].strip()}),text=True)
raise SystemExit(p.returncode)
