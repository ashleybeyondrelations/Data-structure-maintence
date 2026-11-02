"""Create/start only this prototype's isolated database; never changes other containers."""
import json,secrets,subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parent
state=ROOT.parents[1]/'work/mysql-config.json';state.parent.mkdir(exist_ok=True)
if not state.exists():
 state.write_text(json.dumps({'password':secrets.token_urlsafe(32),'root_password':secrets.token_urlsafe(32),'port':3307}));state.chmod(0o600)
c=json.loads(state.read_text());env=state.with_suffix('.env');env.write_text('MYSQL_ROOT_PASSWORD='+c['root_password']+'\nMYSQL_DATABASE=bdk\nMYSQL_USER=erp\nMYSQL_PASSWORD='+c['password']+'\n');env.chmod(0o600)
r=subprocess.run(['docker','inspect','bdk-mysql-prototype'],capture_output=True)
if r.returncode==0:
 subprocess.run(['docker','start','bdk-mysql-prototype'],check=True)
else:
 subprocess.run(['docker','run','-d','--name','bdk-mysql-prototype','--label','app=bdk-metadata-prototype','--restart','unless-stopped','--env-file',str(env),'-p','127.0.0.1:3307:3306','-v','bdk-mysql-prototype-data:/var/lib/mysql','mysql:8.4','--local-infile=ON','--max-allowed-packet=128M'],check=True)
print('MySQL container ready to initialize on 127.0.0.1:3307; credentials stored in private work config.')
