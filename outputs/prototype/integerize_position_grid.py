"""Normalize legacy row/column metadata to integers; retain independent web pixels."""
import hashlib,json
from erp import metadata as m,dictionary_schema as ds,sql_storage,native,beans
from erp.db import connect
from erp.native_schema import column_sql
from register_native import Registrar
CODES={'AZ1333':[1,2,4,5,7,8],'AZ1633':[0,2]}
def install():
 reports={}
 for table,indices in CODES.items():
  spec=ds.definition(table);by={c['code']:c for c in spec['columns']};name=native.ident(spec['sqlName']);cols=[native.ident(by[f'N{i:03}']['name']) for i in indices]
  absolute=[native.ident(by[f'N{i:03}']['name']) for i in ([90,91,92,93,94,95] if table=='AZ1333' else [90,91])]
  def pixels(q):
   q.execute('SELECT __legacy_hash,'+','.join(absolute)+' FROM '+name+' ORDER BY __legacy_hash');return hashlib.sha256(json.dumps(q.fetchall(),default=str,sort_keys=True).encode()).hexdigest()
  with connect() as db,db.cursor() as q:
   before=pixels(q)
   q.execute('UPDATE '+name+' SET '+','.join(c+'=FLOOR('+c+'+0.5)' for c in cols)+' WHERE '+' OR '.join(c+'<>FLOOR('+c+'+0.5)' for c in cols));changed=q.rowcount
   db.begin()
   try:
    reg=Registrar(q,['AZ1002'])
    for index in indices:
     r=m.records('AZ1002',keys=[table+f'N{index:03}'])[0]
     if (r['strings'][16].strip(),r['numbers'][2],r['numbers'][5])==('BIGINT','20','0'):continue
     r['strings'][16]='BIGINT';r['numbers'][2]='20';r['numbers'][5]='0';reg.put('AZ1002',r,replace=True)
    reg.finish();db.commit()
   except BaseException:db.rollback();raise
  ds.invalidate();sql_storage.invalidate();native.invalidate();spec=ds.definition(table);by={c['code']:c for c in spec['columns']}
  with connect() as db,db.cursor() as q:
   q.execute('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[spec['sqlName']]);actual={r['COLUMN_NAME']:r['COLUMN_TYPE'] for r in q.fetchall()}
   steps=[]
   for index in indices:
    c=by[f'N{index:03}']
    if actual[c['name']]=='bigint':continue
    if not actual[c['name']].startswith('decimal('):raise ValueError('Unexpected coordinate type: '+c['name'])
    steps.append('MODIFY COLUMN '+column_sql(c))
   if steps:q.execute('ALTER TABLE '+name+' '+','.join(steps))
  ds.invalidate();sql_storage.invalidate();native.invalidate();beans.CACHE.clear()
  if not ds.plan(table)['matches']:raise ValueError('Coordinate schema does not match metadata.')
  with connect() as db,db.cursor() as q:after=pixels(q)
  if before!=after:raise ValueError('Integerizing Java grid changed web pixels.')
  reports[table]={'absoluteSHA256':after,'roundedLegacyRecords':changed,'integerColumns':len(indices),'absolutePixelsUnchanged':True}
 return reports
if __name__=='__main__':
 import json
 print(json.dumps(install(),indent=2))
