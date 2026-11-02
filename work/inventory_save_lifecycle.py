import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,lifecycle
hooks=[]
for r in m.records('AZ1033'):
 s=r['strings']
 for phase,slot,arg in [('before',79,27),('after',80,28)]:
  if len(s)>slot and s[slot].strip():hooks.append({'screen':r['key_text'],'phase':phase,'routine':s[slot].strip(),'arguments':s[arg].strip(),'adapter':lifecycle.adapter(s[slot].strip(),s[arg].strip(),r['key_text'][:6])})
summary=collections.Counter((r['phase'],r['routine']) for r in hooks)
report={'supportedAssignments':sum(bool(h['adapter']) for h in hooks),'unsupportedAssignments':sum(not bool(h['adapter']) for h in hooks),'source':'AZ1033 A079/A080 with A027/A028 arguments','hooks':hooks,'summary':[{'phase':p,'routine':r,'count':n} for (p,r),n in summary.most_common()]}
Path('outputs/save-lifecycle-inventory.json').write_text(json.dumps(report,indent=2)+'\n')
print('Hook assignments:',len(hooks),'Distinct phase/routine pairs:',len(summary))
