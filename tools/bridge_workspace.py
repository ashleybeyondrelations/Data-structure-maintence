"""Local publisher/readback for the running app's per-login Bridge snapshots.
Set ERP_BRIDGE_DIR to the running application's work/bridge directory.
"""
import argparse,json,sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
from erp.bridge import Store,STORE
p=argparse.ArgumentParser();p.add_argument('--user');p.add_argument('--directory',type=Path);sub=p.add_subparsers(dest='command',required=True)
sub.add_parser('list')
r=sub.add_parser('read');r.add_argument('--state-only',action='store_true')
w=sub.add_parser('publish');w.add_argument('--html',type=Path,required=True);w.add_argument('--title',required=True);w.add_argument('--state',type=Path);w.add_argument('--expected-version',type=int);w.add_argument('--expected-content-version',type=int)
a=p.parse_args();store=Store(a.directory) if a.directory else STORE
if a.command=='list':
 values=[]
 for file in store.directory.glob('*.json'):
  data=json.loads(file.read_text());values.append({k:data.get(k) for k in ['owner','title','version','contentVersion','updatedAt']})
 print(json.dumps(sorted(values,key=lambda v:v.get('updatedAt') or '',reverse=True),indent=2));raise SystemExit(0)
if not a.user:p.error('--user is required for read/publish.')
value=store.read(a.user)
if a.command=='read':print(json.dumps(value['state'] if a.state_only else value,indent=2))
else:
 if a.state and a.expected_version is None:p.error('--state requires --expected-version from a read, to avoid overwriting collaborative work.')
 value=store.publish(a.user,a.title,a.html.read_text(),a.expected_content_version if a.expected_content_version is not None else value['contentVersion'],json.loads(a.state.read_text()) if a.state else None,bool(a.state),a.expected_version,'Assistant publisher')
 print(json.dumps({k:value[k] for k in ['owner','title','version','contentVersion','updatedAt']},indent=2))
