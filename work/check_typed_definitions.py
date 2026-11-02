import sys
sys.path.insert(0,'outputs/prototype')
from erp import frames
for sid in ['AA9001MASTER','AA9002MASTER','AA9006MASTER','AA9011MASTER','MF4033MASTER']:
 try:
  frame=frames.definition(sid)
  print(sid,'HEADER',frame['header'],'TABS',[(p['id'],p['label'],p['feature']) for p in frame['panels']])
  for screen in frame['screens'].values():
   print(screen['id'],[(f['id'],f['label'],f['ui']['kind'],f['ui'].get('radioGroup'),f['lookup']['table'] if f['lookup'] else None) for f in screen['fields'] if f['ui']['kind'] not in ['text','boolean']][:16])
 except Exception as e:print(sid,type(e).__name__,str(e))
