import sys,json,time
sys.path.insert(0,'outputs/prototype')
from erp import frames
from erp.db import ROOT
user={'username':'PET010','company':'JDX','location':'MASTER','group':'Z'}
for sid,key in [('AA9001MASTER','MASTER'),('HR7020TABSEC',''),('AA9011TAB000','')]:
 t=time.time();f=frames.definition(sid);r=frames.run(f,user,key);print(sid,'synthetic',f['synthetic'],'header',f['header'],'panels',[(p['label'],p['screen']) for p in f['panels']],'fields',len(r['values']),'warnings',r['warnings'][:3], 'seconds',round(time.time()-t,2));print({k:v for k,v in r['values'].items() if v not in ['',False,'0']});
(ROOT.parents[1]/'work/frame-check.json').write_text(json.dumps({'frame':f,'runtime':r},default=str,indent=2))
