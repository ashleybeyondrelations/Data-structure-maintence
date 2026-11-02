"""Keep production query clauses as TEXT in AZ1002 and derived native SQL."""
import json
from erp import metadata as m,dictionary_schema as ds,native,sql_storage
from erp.db import connect
from register_native import Registrar
from erp.native_schema import column_sql

def install():
 changed=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1002'])
   for code in ['A005','A006','A008']:
    row=m.records('AZ1002',keys=['MF4317'+code])[0]
    if row['strings'][16]=='TEXT' and row['numbers'][2]=='65535':continue
    row['strings'][16]='TEXT';row['numbers'][2]='65535';reg.put('AZ1002',row,replace=True);changed.append(row['key_text'])
   reg.finish();db.commit()
  except BaseException:db.rollback();raise
 ds.invalidate();sql_storage.invalidate();sql_storage.refresh();native.invalidate();m.CACHE.clear()
 spec=ds.definition('MF4317');steps=[]
 with connect() as db,db.cursor() as q:
  q.execute('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[spec['sqlName']]);actual={r['COLUMN_NAME']:r['COLUMN_TYPE'] for r in q.fetchall()}
  for column in spec['columns']:
   if column['code'] not in ['A005','A006','A008'] or actual[column['name']]=='text':continue
   if not actual[column['name']].startswith('varchar('):raise ValueError('Unexpected source type: '+column['name'])
   statement='ALTER TABLE '+native.ident(spec['sqlName'])+' MODIFY COLUMN '+column_sql(column);q.execute(statement);steps.append(statement)
 plan=ds.plan('MF4317')
 if plan['blocked']:raise ValueError(str(plan['blocked']))
 with connect() as db,db.cursor() as q:
  for statement in plan['steps']:q.execute(statement)
 ds.invalidate();sql_storage.invalidate();sql_storage.refresh();native.invalidate();m.CACHE.clear()
 return {'dictionaryFieldsChanged':changed,'schemaSteps':steps+plan['steps']}
if __name__=='__main__':print(json.dumps(install(),indent=2))
