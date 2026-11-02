"""Copy HR7020LOGINS, retaining Java AZ1030 identities alongside web runtime properties."""
import copy,json,hashlib
from erp import metadata as m,temporary_objects as temp
from erp.db import connect,ROOT
from register_native import Registrar

SOURCE='HR7020LOGINS';TARGET='HR7020LOGTMP';PANEL='HR7020TMPSEC'
def install():
 source=m.records('AZ1039',keys=[SOURCE])[0];old_panel=SOURCE[:6]+source['strings'][15].strip()
 mapping={SOURCE:TARGET,old_panel:PANEL};tables=['AZ1033','AZ1039','AZ1633','AZ1333','AZ1339','AZ1439'];before={};changed=[]
 rows={t:m.records(t,prefix=old_panel if t in ['AZ1033','AZ1333','AZ1633'] else SOURCE) for t in tables}
 for t,items in rows.items():before[t]={r['key_text']:hashlib.sha256(json.dumps([r['strings'],r['numbers']]).encode()).hexdigest() for r in items}
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,tables)
   for table in tables:
    for original in rows[table]:
     row=copy.deepcopy(original);oldkey=row['key_text'];owner=old_panel if table in ['AZ1033','AZ1333','AZ1633'] else SOURCE
     key=mapping[owner]+oldkey[len(owner):];row['key_text']=key;row['strings'][0]=key;s=row['strings'];binding=None
     if table=='AZ1039':s[15]=PANEL[6:];s[38]='';row['numbers'][38]='0'
     if table=='AZ1439':
      target=''.join(v.strip() for v in s[11:14]);target=mapping.get(target,target);s[11:14]=[target[:2],target[2:6],target[6:]]
     if table=='AZ1333':
      from erp.frame_variants import normalize_object_refs
      normalize_object_refs(row)
      field=''.join(v.strip() for v in s[2:5])
      if field in ['AZ1030A002','AZ1030N001']:
       binding={'object':'login','property':'password' if field.endswith('A002') else 'rememberMe','type':'string' if field.endswith('A002') else 'boolean','sensitive':field.endswith('A002')}
       # Retain the original dictionary, lookup and Java hook metadata.
     if table=='AZ1339' and s[14].strip()=='LOGIN':s[20]='USER_SEC LOGIN';s[21]=json.dumps({'objects':['hrPerson'],'temporary':['login']},separators=(',',':'))
     existing=m.records(table,keys=[key])
     if not existing:reg.put(table,row);changed.append(key)
     if binding:
      q.execute('SELECT 1 FROM temporary_control_bindings WHERE control_id=%s',[key])
      if not q.fetchone():temp.bind(q,key,binding)
   reg.finish();db.commit()
  except BaseException:db.rollback();raise
 for table,items in rows.items():
  fresh={r['key_text']:hashlib.sha256(json.dumps([r['strings'],r['numbers']]).encode()).hexdigest() for r in m.records(table,keys=[r['key_text'] for r in items])}
  if fresh!=before[table]:raise ValueError('The source login screen changed during copying.')
 result={'source':SOURCE,'container':TARGET,'panel':PANEL,'newRecords':len(changed),'sourceUnchanged':True,'temporaryProperties':['login.password','login.rememberMe'],'az1030ReferencesRetained':True}
 (ROOT.parent/'temporary-login-copy.json').write_text(json.dumps(result,indent=2));print(json.dumps(result))
if __name__=='__main__':install()
