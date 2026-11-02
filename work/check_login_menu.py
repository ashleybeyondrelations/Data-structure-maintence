import sys,subprocess,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
profile=m.records('HR7020',keys=['PET010'])[0]
result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node',sys.argv[1] if len(sys.argv)>1 else 'work/check_login_menu.cjs'],input=json.dumps({'username':'PET010','password':profile['strings'][2].strip()}),text=True)
raise SystemExit(result.returncode)
