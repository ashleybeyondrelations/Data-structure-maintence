"""Add web-only absolute coordinates without rewriting existing Java offsets."""
from erp import metadata as m,dictionary_schema as ds,sql_storage,native,beans,frames
from erp.db import connect
from erp.native_schema import column_sql
from erp.interpretation import field_record
from register_native import Registrar
FIELDS={'AZ1333':[(90,'webDataX','Web absolute data X'),(91,'webDataY','Web absolute data Y'),(92,'webLabelX','Web absolute label X'),(93,'webLabelY','Web absolute label Y'),(94,'webDescriptionX','Web absolute description X'),(95,'webDescriptionY','Web absolute description Y'),(96,'webAbsolutePosition','Use web absolute positions')], 'AZ1633':[(90,'webObjectX','Web absolute object X'),(91,'webObjectY','Web absolute object Y'),(96,'webAbsolutePosition','Use web absolute positions')]}
def install():
 added=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1002'])
   for table,fields in FIELDS.items():
    for index,name,label in fields:
     code=f'N{index:03}';existing=m.records('AZ1002',keys=[table+code])
     if existing:
      if existing[0]['strings'][3].strip()!=name:raise ValueError('Dictionary slot already owned: '+table+code)
      if index!=96 and (existing[0]['strings'][16].strip(),existing[0]['numbers'][2],existing[0]['numbers'][5])!=('BIGINT','20','0'):
       row=existing[0];row['strings'][16]='BIGINT';row['numbers'][2]='20';row['numbers'][5]='0';reg.put('AZ1002',row,replace=True)
      continue
     r=field_record(table,code,name,label,20,'BOOLEAN' if index==96 else 'NUMBER',flag=False)
     r['strings'][16]='BOOLEAN' if index==96 else 'BIGINT';r['numbers'][5]='0'
     reg.put('AZ1002',r);added.append(table+code)
   reg.finish();db.commit()
  except BaseException:db.rollback();raise
 ds.invalidate();sql_storage.refresh();native.invalidate()
 plans={}
 for table in FIELDS:
  spec=ds.definition(table)
  with connect() as db,db.cursor() as q:
   q.execute('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[spec['sqlName']]);actual={r['COLUMN_NAME']:r['COLUMN_TYPE'] for r in q.fetchall()}
   widening=[];by={c['name']:c for c in spec['columns']}
   for index,name,label in FIELDS[table]:
    if index!=96 and actual.get(name) in ['decimal(13,3)','decimal(65,30)']:
     q.execute('UPDATE '+native.ident(spec['sqlName'])+' SET '+native.ident(name)+'=FLOOR('+native.ident(name)+'+0.5) WHERE '+native.ident(name)+' IS NOT NULL AND '+native.ident(name)+'<>FLOOR('+native.ident(name)+'+0.5)')
     widening.append('MODIFY COLUMN '+column_sql(by[name]))
   if widening:q.execute('ALTER TABLE '+native.ident(spec['sqlName'])+' '+','.join(widening))
  plan=ds.plan(table)
  if plan['blocked']:raise ValueError(str(plan['blocked']))
  with connect() as db,db.cursor() as q:
   for statement in plan['steps']:q.execute(statement)
  plans[table]=len(plan['steps'])
 ds.invalidate();sql_storage.invalidate();sql_storage.refresh();native.invalidate();beans.CACHE.clear();m.CACHE.clear();frames.CACHE.clear()
 return {'added':added,'schemaChanges':plans,'policy':'Existing records fall back to legacy placement. Existing Java tweaks are unchanged.'}
if __name__=='__main__':
 import json
 print(json.dumps(install(),indent=2))
