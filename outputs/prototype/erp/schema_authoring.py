"""Declare native SQL attributes from saved BDK records; never adopt unrelated storage."""
import re
from . import dictionary_schema as ds,native,sql_storage,metadata as m,schema_defaults as defaults
from .db import query,connect

def invalidate():ds.invalidate();native.invalidate();sql_storage.refresh();m.CACHE.clear()

def synchronize(table):
 if not re.fullmatch('[A-Z0-9]{2}[0-9]{4}',table):raise ValueError('Choose a saved table definition.')
 headers=m.records('AZ1001',keys=[table])
 if not headers:raise ValueError('Save the Table definition first.')
 name=headers[0]['strings'][3].strip();native.ident(name)
 if name in native.PLATFORM_TABLES:raise PermissionError('Platform storage cannot be declared from this editor.')
 before=ds.definition(table);version=m.epoch()
 charset=headers[0]['strings'][90].strip() if len(headers[0]['strings'])>90 else ''
 collation=headers[0]['strings'][91].strip() if len(headers[0]['strings'])>91 else ''
 charset=charset or (before['charset'] if before else 'utf8mb4');collation=collation or (before['collation'] if before else 'utf8mb4_0900_ai_ci')
 profile=query('SELECT CHARACTER_SET_NAME,COLLATION_NAME FROM information_schema.COLLATIONS WHERE CHARACTER_SET_NAME=%s AND COLLATION_NAME=%s',[charset,collation])
 if not profile:raise ValueError('The SQL character set/collation profile is invalid.')
 charset=profile[0]['CHARACTER_SET_NAME'];collation=profile[0]['COLLATION_NAME']
 if before and (charset,collation)!=(before['charset'],before['collation']):raise ValueError('Changing an existing table character profile requires an explicit migration.')
 if before and before['role']=='platform':raise PermissionError('Platform storage requires a bootstrap migration.')
 if not before and query('SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name]):raise ValueError('That SQL table already exists without a declaration. Adopt it explicitly; it will not be attached automatically.')
 fields=query("SELECT * FROM azField WHERE moduleId=%s AND tableId=%s AND fieldId<>'A000' ORDER BY fieldId",[table[:2],table[2:]])
 fields=[f for f in fields if re.fullmatch('(?:[ACN][0-9]{3}|MD[0-9]{2})',f['fieldId'].strip())]
 if not fields:raise ValueError('Add and save fields before updating the schema.')
 keys=[f for f in fields if f['fieldId'].startswith('C')]
 if not keys:raise ValueError('Add a C000 key field before updating the schema.')
 if [f['fieldId'] for f in keys]!=['C'+str(i).zfill(3) for i in range(len(keys))]:raise ValueError('Key fields must be consecutive: C000, C001, …')
 if before and before['adapter']=='columns' and sorted(c for c in before['primaryKey'] if not c.startswith('@'))!=[f['fieldId'] for f in keys]:raise ValueError('Changing a declared primary key requires an explicit migration.')
 fields.sort(key=lambda f:(not f['fieldId'].startswith('C'),f['fieldId']))
 names=[f['sqlName'].strip().casefold() for f in fields]
 if len(set(names))!=len(names):raise ValueError('Each field must have a unique SQL name.')
 if not before:
  for f in fields:
   if f['fieldId'].startswith('C') and not ds.sql_type(f,{}).startswith(('char(','varchar(')):raise ValueError('Java-compatible new keys must be character fields.')
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   if m.epoch()!=version:raise native.Conflict('Metadata changed before schema declaration. Retry.')
   if not before:
    q.execute('INSERT INTO sql_dictionary_tables VALUES ('+','.join(['%s']*15)+')',[table,None,'columns','application','InnoDB',charset,collation,next((f['fieldId'] for f in fields if f['fieldId']=='A001'),keys[0]['fieldId']),'studio','studio',1,1,0,table+'MASTER',0])
    q.execute('INSERT INTO sql_dictionary_keys VALUES(%s,%s,%s,NULL,NULL,NULL,NULL,NULL)',[table,'PRIMARY','PRIMARY'])
    for i,f in enumerate(keys,1):q.execute('INSERT INTO sql_dictionary_key_parts VALUES(%s,%s,%s,%s,NULL,NULL)',[table,'PRIMARY',i,f['fieldId']])
   q.execute('SELECT * FROM sql_dictionary_fields WHERE field_id LIKE %s FOR UPDATE',[table+'%']);attributes={r['field_id']:r for r in q.fetchall()}
   ordinal=max([a['ordinal_position'] for a in attributes.values()]+[0])
   for f in fields:
    fid=f['fieldKey'];current=attributes.get(fid);typ=ds.sql_type(f,{'encoding':current.get('encoding') if current else None,'unsigned':current.get('unsigned') if current else False});required=f['fieldId'].startswith('C') or bool(f.get('sqlRequired'))
    if current and before and before['adapter']=='record' and f['fieldId'].startswith('C'):
     # Imported codecs keep their exact physical key/nullability semantics.
     required=not bool(current['nullable'])
    default=defaults.column_default(f,typ,required) if f.get('deriveSqlDefault') else ({'kind':current['default_kind'],'value':current['default_value']} if current else {'kind':'none' if required else 'null'})
    if not current:
     ordinal+=1;is_text=typ.startswith(('char','varchar','text','mediumtext','longtext'))
     q.execute('INSERT INTO sql_dictionary_fields VALUES ('+','.join(['%s']*19)+')',[fid,ordinal,not required,default['kind'],default.get('value'),'',charset if is_text else None,collation if is_text else None,0,0,1,0,0,None,0,None,None,None,None])
    else:
     q.execute('UPDATE sql_dictionary_fields SET nullable=%s,default_kind=%s,default_value=%s WHERE field_id=%s',[not required,default['kind'],default.get('value'),fid])
   # These are derived metadata, persisted inside this explicit schema action.
   # Do not return them as a stale screen patch after DDL changes the metadata epoch.
   key_length=sum(int(f['fieldLength'] or f['maximumLength'] or 0) for f in keys)
   header=headers[0]
   if int(float(header['numbers'][52] or 0))!=len(keys) or int(float(header['numbers'][2] or 0))!=key_length:
    from register_native import Registrar
    reg=Registrar(q,['AZ1001']);header['numbers'][52]=str(len(keys));header['numbers'][2]=str(key_length);reg.put('AZ1001',header,replace=True);reg.finish()
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 invalidate();return {'newDeclaration':before is None,'keySegments':len(keys),'keyLength':sum(int(f['fieldLength'] or f['maximumLength'] or 0) for f in keys)}
