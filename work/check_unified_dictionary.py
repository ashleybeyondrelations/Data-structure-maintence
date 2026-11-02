import sys,json,time
sys.path.insert(0,'outputs/prototype')
from erp import dictionary_schema as d
start=time.monotonic();state=d.data();failures=[]
for index,table in enumerate(sorted(state['tableRows']),1):
 try:
  plan=d.plan(table)
  if not plan['matches']:failures.append({'table':table,'blocked':plan['blocked'],'steps':plan['steps']})
 except Exception as e:failures.append({'table':table,'error':str(e)})
 if index%250==0:print('Reviewed',index,'tables;',len(failures),'failures',flush=True)
report={'tables':len(state['tableRows']),'fields':len(state['sql_dictionary_fields']),'failures':failures,'seconds':round(time.monotonic()-start,1)}
open('outputs/dictionary-schema-validation.json','w').write(json.dumps(report,indent=2));print(json.dumps(report),flush=True)
