"""Normalize reference bindings and register SQL datatype IDs idempotently."""
import sys,json
from erp import dictionary_schema as d,metadata as m,sql_storage,native
from erp.db import query,connect
from register_native import Registrar

def finish():
 state=d.data();by_source=state['sourceTables'];maps={t:{c['name']:c['code'] for c in d.definition(t)['columns']} for t in state['tableRows']}
 parts=query('SELECT * FROM sql_dictionary_reference_parts');migrated=0
 if parts and 'local_column' in parts[0]:
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    for r in parts:
     fid=r['field_id'];a=state['attributes'][fid];target=by_source[a['reverse_source']];local=maps[fid[:6]][r['local_column']];remote=maps[target][r['remote_column']]
     q.execute('UPDATE sql_dictionary_reference_parts SET local_column=%s,remote_column=%s WHERE field_id=%s AND ordinal_position=%s',[local,remote,fid,r['ordinal_position']]);migrated+=1
    db.commit()
   except BaseException:db.rollback();raise
   q.execute('ALTER TABLE sql_dictionary_reference_parts CHANGE local_column local_field VARCHAR(4) NOT NULL,CHANGE remote_column remote_field VARCHAR(4) NOT NULL')
 kinds=[r['kind'] for r in query("SELECT DISTINCT TRIM(f.sQLDataType) kind FROM azField f LEFT JOIN azSqlDataType t ON TRIM(f.sQLDataType)=TRIM(t.sqlDataTypeKey) WHERE f.sQLDataType<>'' AND t.sqlDataTypeKey IS NULL")]
 if not migrated and not kinds:return {'status':'already_complete'}
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   registrar=Registrar(q,['AZ1021']);added=[]
   for kind in kinds:
    key=kind.ljust(12)
    if m.records('AZ1021',keys=[key]):continue
    record=registrar.record('AZ1021',key);record['strings'][0]=key;record['strings'][1]=kind.lower();registrar.put('AZ1021',record);added.append(kind)
   registrar.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 return {'normalizedReferenceComponents':migrated,'addedSqlDataTypeIds':added}

if __name__=='__main__':print(json.dumps(finish()))
