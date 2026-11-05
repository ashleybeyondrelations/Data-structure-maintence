"""Shared parameterized SQL mutation engine; adapters prepare column values only."""
from .db import connect

def persist(q,table,values,key_values=None,operation='save'):
 from .native import ident
 if operation not in ['save','delete']:raise ValueError('Unknown row operation')
 if key_values is not None:
  if not key_values:raise ValueError('A row mutation requires a complete identity')
  where=' AND '.join(ident(k)+'=%s' for k in key_values)
  if operation=='delete':q.execute('DELETE FROM '+ident(table)+' WHERE '+where,list(key_values.values()))
  elif values:q.execute('UPDATE '+ident(table)+' SET '+','.join(ident(n)+'=%s' for n in values)+' WHERE '+where,[*values.values(),*key_values.values()])
 elif operation=='delete':raise ValueError('Deletion requires an identity')
 else:q.execute('INSERT INTO '+ident(table)+' ('+','.join(ident(n) for n in values)+') VALUES ('+','.join(['%s']*len(values))+')',list(values.values()))
 return q.lastrowid

def save_columns(table,key,values,expected_version,schema_token,user,operation='save',_transaction=None,_child_key=None):
 from contextlib import nullcontext
 from .native import invalidate,definition,require_access,Conflict,by_code,coerce,where_key,ident,version,key_columns,decode_key,record_key,columns_required,get
 import pymysql
 from .dictionary_schema import require_current
 from . import dictionary_schema
 invalidate();spec=definition(table);require_access(spec,user,'write')
 require_current(table);schema_revision=dictionary_schema.REVISION
 if schema_token!=spec['token']:raise Conflict('Table definitions changed. Reload before saving.')
 if operation not in ['save','delete']:raise ValueError('Unknown native operation')
 cols=by_code(spec);translated={}
 if not isinstance(values,dict):raise ValueError('Native values must be an object')
 for field,value in values.items():
  code=field[6:] if field.startswith(table) else field
  if code not in cols:raise ValueError('Unknown native field')
  column=cols[code]
  if column.get('readOnly') or column.get('sensitive') or 'auto_increment' in column.get('extra','').lower():continue
  translated[column['name']]=coerce(value,column)
 with (nullcontext(_transaction[0]) if _transaction else connect()) as db,(nullcontext(_transaction[1]) if _transaction else db.cursor()) as q:
  if not _transaction:db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE')
   if q.fetchone()['revision']!=schema_revision:raise Conflict('Metadata changed before Save. Reload the screen.')
   old=None
   if key:
    condition,args=where_key(spec,key);q.execute('SELECT * FROM '+ident(spec['sqlName'])+' WHERE '+condition+' FOR UPDATE',args);old=q.fetchone()
    if not old:raise Conflict('This record no longer exists. Reload the browser.')
    if not expected_version or version(old)!=expected_version:raise Conflict('This record changed in another session. Reload before saving.')
   if operation=='delete':
    if not key or not spec.get('allowDelete'):raise PermissionError('Deletion is not available for this table.')
    persist(q,spec['sqlName'],{},dict(zip([c['name'] for c in key_columns(spec)],decode_key(spec,key))),operation='delete');(db.commit() if not _transaction else None);return {'deleted':True,'key':key}
   if old:
    for c,v in zip(key_columns(spec),decode_key(spec,key)):
     if c['name'] in translated:
      if translated[c['name']]!=coerce(v,c):raise ValueError('An existing record key cannot be changed.')
      translated.pop(c['name'])
    translated.update({cols[c]['name']:coerce(v,cols[c]) for c,v in spec.get('onWrite',{}).items()})
    if translated:persist(q,spec['sqlName'],translated,dict(zip([c['name'] for c in key_columns(spec)],decode_key(spec,key))))
    newkey=key
   else:
    if _child_key:
     from .child_keys import allocate
     values_by_code={c:translated[col['name']] for c,col in cols.items() if col['name'] in translated}
     assigned=allocate(table,values_by_code,_child_key,q)
     for code,value in assigned.items():translated[cols[code]['name']]=coerce(value,cols[code])
    if not spec.get('allowCreate'):raise PermissionError('Creation is not available for this table.')
    translated.update({cols[c]['name']:coerce(v,cols[c]) for c,v in spec.get('insertDefaults',{}).items()})
    translated.update({cols[c]['name']:coerce(v,cols[c]) for c,v in spec.get('onWrite',{}).items()})
    for c in columns_required(spec):
     if c['name'] not in translated:raise ValueError(c['label']+' is required.')
    for c in key_columns(spec):
     if translated.get(c['name']) in [None,'']:
      if 'auto_increment' in c.get('extra',''):translated.pop(c['name'],None)
      else:raise ValueError(c['label']+' is required.')
    persist(q,spec['sqlName'],translated)
    for c in key_columns(spec):
     if 'auto_increment' in c.get('extra','') and c['name'] not in translated:translated[c['name']]=q.lastrowid
    newkey=record_key(spec,translated)
   if not _transaction:db.commit()
  except pymysql.IntegrityError as e:
   if not _transaction:db.rollback()
   if e.args[0]==1062:raise Conflict('A record with this key already exists.') from None
   raise ValueError('A related record is missing, this record is still referenced, or a table constraint was violated.') from None
  except BaseException:
   if not _transaction:db.rollback()
   raise
 return {'saved':True,'key':newkey,'record':get(table,newkey,user),'storage':'native'}

