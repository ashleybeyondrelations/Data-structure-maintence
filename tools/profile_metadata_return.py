"""Read-only cold/warm compilation timings; fresh process for each comparison."""
import sys,time,json,os,hashlib
from pathlib import Path
sys.path.insert(0,os.environ.get('PROFILE_PROTOTYPE',str(Path(__file__).resolve().parents[1]/'outputs/prototype')))
from erp import frames,metadata as m,navigation as nav,native
from erp.db import read_session
user={'username':'PROFILE','group':'Z','studio':True,'menuAccess':True}
result={};starting_version=m.epoch()
for label,fn in [('coldForm',lambda:frames.definition('AZ1001MASTER')),('warmForm',lambda:frames.definition('AZ1001MASTER')),('coldMenu',lambda:nav.public(user)),('warmMenu',lambda:nav.public(user)),('screenCatalog',m.catalog)]:
 started=time.perf_counter()
 with read_session():native.begin_request();fn()
 result[label]=round(time.perf_counter()-started,4)
g=nav.graph(user)
result['menuHash']=hashlib.sha256(json.dumps({'pages':g['pages'],'routes':g['routes'],'screens':sorted(g['screens']),'tables':sorted(g['tables'])},sort_keys=True,default=str).encode()).hexdigest()
result['metadataVersion']=m.epoch()
result['stableMetadata']=starting_version==result['metadataVersion']
print(json.dumps(result,indent=2))
