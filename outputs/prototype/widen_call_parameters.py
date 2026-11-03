"""Explicit, nonshrinking dictionary/native SQL widening for portable expressions."""
import re
from erp import metadata as m,dictionary_schema as ds,native,sql_storage,native_schema
from erp.db import connect,query
from register_native import Registrar
FIELDS={'AZ1002':['A012'],'AZ1033':['A025','A026','A027','A028','A029'],'AZ1333':['A031','A032','A045'],'AZ1339':['A021'],'AZ1312':['A017']}
def refresh():m.CACHE.clear();ds.invalidate();native.invalidate();sql_storage.refresh()
def install():
 changes=[]
 # Only widen existing non-key VARCHAR fields. Existing data and expressions are preserved.
 for table,codes in FIELDS.items():
  spec=ds.definition(table);columns={c['code']:c for c in spec['columns']}
  for code in codes:
   c=columns[code];actual=query('SELECT COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[spec['sqlName'],c['name']])[0]['COLUMN_TYPE'];match=re.fullmatch(r'varchar\((\d+)\)',actual,re.I)
   if not match:raise ValueError('Expression storage is not VARCHAR: '+table+code)
   row=m.records('AZ1002',keys=[table+code])[0];width=max(1000,int(float(row['numbers'][2] or 0)),int(match[1]))
   if int(float(row['numbers'][2] or 0))!=width or int(match[1])!=width:changes.append((table,code,row,width))
 if changes:
  with connect() as db,db.cursor() as q:
   db.begin();reg=Registrar(q,['AZ1002'])
   for table,code,row,width in changes:
    row['numbers'][2]=str(width);row['strings'][16]='VARCHAR';reg.put('AZ1002',row,replace=True)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  refresh()
  for table,code,row,width in changes:
   spec=ds.definition(table);c=next(c for c in spec['columns'] if c['code']==code)
   with connect() as db,db.cursor() as q:q.execute('ALTER TABLE '+native.ident(spec['sqlName'])+' MODIFY COLUMN '+native_schema.column_sql(c))
  refresh()
 for table in FIELDS:
  plan=ds.plan(table)
  if plan['blocked'] or plan['steps']:raise ValueError('Review SQL reconciliation for '+table+': '+str(plan['blocked']))
 return [{'field':table+code,'maximumLength':width} for table,code,row,width in changes]
if __name__=='__main__':print(install())
