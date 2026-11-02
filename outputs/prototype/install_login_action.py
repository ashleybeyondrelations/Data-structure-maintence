"""Bind the existing Java USER_SEC.LOGIN class to the login frame button."""
import copy,json
from erp import metadata as m,dictionary_schema as d
from erp.db import connect,ROOT
from erp.login_actions import CLASS,MODULE,METHOD,LEGACY_FRAME as FRAME
from erp.frame_variants import select
from register_native import Registrar

def install():
 registered=m.records('AZ1036',keys=[CLASS])
 if len(registered)!=1 or [v.strip() for v in registered[0]['strings'][15:17]]!=[MODULE,METHOD]:raise ValueError('The Java USER_SEC.LOGIN registration is missing or differs.')
 arguments=json.dumps({'objects':[d.definition(t)['sqlName'] for t in ['HR7020','AZ1030']]},separators=(',',':'))
 original=[];changed=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1339'])
   for frame in sorted({FRAME,select(FRAME,'mobile')}):
    buttons=[r for r in m.records('AZ1339',prefix=frame) if r['strings'][14].strip()=='LOGIN']
    if len(buttons)!=1:raise ValueError('Expected one LOGIN button in '+frame)
    row=copy.deepcopy(buttons[0]);original.append({k:copy.deepcopy(row[k]) for k in ['key_text','strings','numbers']})
    caption=row['strings'][2].strip()
    if row['strings'][20].strip()==CLASS and row['strings'][21].strip()==arguments and caption not in {'','Submit','&Submit'}:continue
    if caption in {'','Submit','&Submit'}:row['strings'][2]='Log in'
    row['strings'][20:22]=[CLASS,arguments];reg.put('AZ1339',row,replace=True);changed.append(row['key_text'])
   reg.finish();db.commit()
  except BaseException:db.rollback();raise
 path=ROOT.parent/'login-action-registration.json'
 if not path.exists():path.write_text(json.dumps({'class':CLASS,'module':MODULE,'method':METHOD,'arguments':json.loads(arguments),'recordedButtons':original,'registeredButtons':changed},indent=2))
 print(json.dumps({'class':CLASS,'arguments':json.loads(arguments),'changedButtons':changed}))
if __name__=='__main__':install()
