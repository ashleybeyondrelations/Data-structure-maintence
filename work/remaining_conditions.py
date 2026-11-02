import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
fields=['AZ1036A003','AZ1009A011','AZ1018A024','AZ1301A003','M24005A010','M24016A021','MF4470A004','MF4470A005','MF4470A006','MF4609A003']
result={}
for f in fields:
 source=m.source(f[:6]);rows=query('SELECT r.key_text,r.strings,r.numbers FROM c5_numeric_issues i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash WHERE i.field_id=%s AND i.ignored_reason IS NULL',(f,));data=[]
 for r in rows:
  r=m.unpack(r);s,n=r['strings'],r['numbers'];x={'key':r['key_text'].strip()}
  if f[:6]=='AZ1036':x.update(frame=s[4].strip(),browser=s[7].strip(),javaClass=s[15].strip(),javaMethod=s[16].strip())
  elif f[:6]=='AZ1009':x.update(programType=s[7].strip() if len(s)>7 else '',module=s[10].strip(),table=s[11].strip())
  data.append(x)
 result[f]={'count':len(data),'examples':data[:3]}
 if f[:6]=='AZ1036':result[f]['launchKinds']=dict(collections.Counter('frame' if x['frame'] else 'browser' if x['browser'] else 'code' for x in data))
print(json.dumps(result,indent=2));open('work/remaining-conditions.json','w').write(json.dumps(result,indent=2))
