import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
frames={r['key_text'] for r in m.records('AZ1039')};content={r['key_text'] for r in m.records('AZ1033')};browsers={r['key_text'] for r in m.records('AZ1018')};rows=[]
for r in m.records('AZ1307'):
 s=r['strings'];program=s[4].strip();table=''.join(v.strip() for v in s[5:7]);screen=s[9].strip();target=table+screen if screen else None
 rows.append({'key':r['key_text'],'title':s[1].strip(),'program':program,'table':table,'screen':screen,'target':target,'container':target in frames,'content':target in content,'browser':table+s[10].strip(),'toolbar':s[8].strip()})
d={'programs':dict(collections.Counter(r['program'] for r in rows)),'explicitScreenTargets':[r for r in rows if r['screen']],'rows':rows};Path('work/menu-launch-audit.json').write_text(json.dumps(d,indent=2));print(json.dumps({'programs':d['programs'],'explicitScreenCounts':dict(collections.Counter((r['program'],r['container'],r['content']) for r in rows if r['screen']))},default=str,indent=2))
