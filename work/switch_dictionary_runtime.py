from pathlib import Path
base=Path('outputs/prototype/erp')
p=base/'native.py';s=p.read_text();start=s.index('def _table_definition(table):');end=s.index('\ndef definition(table):',start)
s=s[:start]+'''def _table_definition(table):
 from .dictionary_schema import definition as compile_schema
 spec=compile_schema(table)
 return spec if spec and spec['adapter']=='columns' else None

def column_definition(record):
 from .dictionary_schema import column
 return column(record)
'''+s[end:]
start=s.index('def _definition(table):');end=s.index('\ndef require_access',start)
s=s[:start]+'''def _definition(table):
 spec=table_definition(table)
 if not spec:return None
 if spec.get('unboundFields') or spec.get('removedFields'):raise Conflict('Dictionary fields changed. Review the SQL schema plan.')
 return spec
'''+s[end:]
s=s.replace("def invalidate():\n if", "def invalidate():\n from .dictionary_schema import refresh\n refresh()\n if")
# Extract the transaction/validation API into the common row writer.
start=s.index('def save(table,');end=s.index('\ndef columns_required',start);save=s[start:end]
save=save.replace('def save(table,','def save_columns(table,',1).replace(' import pymysql',' from .native import invalidate,definition,require_access,Conflict,by_code,coerce,where_key,ident,version,key_columns,decode_key,record_key,columns_required,get\n import pymysql\n from .dictionary_schema import require_current',1)
save=save.replace(" if schema_token!=spec['token']", " require_current(table)\n if schema_token!=spec['token']")
save=save.replace("q.execute('DELETE FROM '+ident(spec['sqlName'])+' WHERE '+condition,args)","persist(q,spec['sqlName'],{},dict(zip([c['name'] for c in key_columns(spec)],decode_key(spec,key))),operation='delete')")
save=save.replace("if translated:q.execute('UPDATE '+ident(spec['sqlName'])+' SET '+','.join(ident(n)+'=%s' for n in translated)+' WHERE '+condition,[*translated.values(),*args])", "if translated:persist(q,spec['sqlName'],translated,dict(zip([c['name'] for c in key_columns(spec)],decode_key(spec,key))))")
save=save.replace("q.execute('INSERT INTO '+ident(spec['sqlName'])+' ('+','.join(ident(n) for n in translated)+') VALUES ('+','.join(['%s']*len(translated))+')',list(translated.values()))", "persist(q,spec['sqlName'],translated)")
(base/'row_writer.py').write_text('''"""Shared parameterized SQL mutation engine; adapters prepare column values only."""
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

'''+save+'\n')
s=s[:start]+'''def save(table,key,values,expected_version,schema_token,user,operation='save'):
 # Compatibility entry point; all column mutations use the shared writer.
 from .row_writer import save_columns
 return save_columns(table,key,values,expected_version,schema_token,user,operation)
'''+s[end:]
s=s.replace("'sql_table_migrations'}", "'sql_table_migrations','sql_dictionary_state','sql_dictionary_azfield_backup','sql_dictionary_aztable_backup'}\nfrom .dictionary_schema import TABLES as SQL_DICTIONARY_TABLES\nPLATFORM_TABLES.update(SQL_DICTIONARY_TABLES)")
p.write_text(s)
p=base/'sql_storage.py';s=p.read_text();s=s.replace(" revision=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']\n with _LOCK:"," from .dictionary_schema import refresh as refresh_dictionary\n refresh_dictionary()\n revision=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']\n with _LOCK:",1)
s=s.replace("   exists=query(\"SELECT 1", "   from .dictionary_schema import storage_catalog\n   compiled=storage_catalog()\n   if compiled is not None:_STATE=compiled;return _STATE\n   exists=query(\"SELECT 1",1)
s=s.replace("if exists:q.execute('UPDATE '+ident(spec['sqlName'])+' SET '+','.join(ident(n)+'=%s' for n in values)+' WHERE __legacy_hash=%s',[*values.values(),digest])", "if exists:\n  from .row_writer import persist\n  persist(q,spec['sqlName'],values,{'__legacy_hash':digest})")
s=s.replace("  q.execute('INSERT INTO '+ident(spec['sqlName'])+' ('+','.join(map(ident,values))+') VALUES ('+','.join(['%s']*len(values))+')',list(values.values()))", "  from .row_writer import persist\n  persist(q,spec['sqlName'],values)")
# Replace the obsolete drift matcher with the common reconciliation plan.
start=s.index('def schema_plan(table,source):');s=s[:start]+'''def schema_plan(table,source):
 from . import dictionary_schema as dictionary
 if dictionary.definition(table):
  result=dictionary.plan(table)
  regs=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[source])
  if regs:
   r=regs[0];result['migration']={'identityColumn':r['identity_column'],'ownerField':r['owner_field'],'backingTable':result['view'],'sourceRevision':r['source_revision'],'convertedFields':list(decode(r['column_map'])),'autoIncrement':bool(r['auto_increment_key']),'keyColumns':decode(r['key_columns']),'keyPolicyVersion':r['key_policy_version']}
  from . import metadata as m
  from .keys import policy
  from .interpretation import interpreted
  definitions=m.records('AZ1002',prefix=table);keys=[d for d in definitions if re.fullmatch('C[0-9]{3}',d['key_text'][6:])];by={d['key_text']:d for d in definitions}
  for c in result['columns']:c['interpretedFromData']=interpreted(by.get(c['legacyField'],{}))
  result.update(modernKeys=[{'name':d['strings'][3].strip(),**policy(d,len(keys)),'requiresDataConversion':False} for d in keys],interpretedFromData=any(interpreted(d) for d in definitions),legacyAlias='erp_'+table.lower())
  return result
 return None
'''
p.write_text(s)
p=base/'native_schema.py';s=p.read_text();s=s.replace(" spec=native.definition(table)\n if not spec:\n  from . import metadata as m,sql_storage", " spec=native.definition(table)\n if spec and spec.get('version')==2:\n  from .dictionary_schema import plan as common_plan\n  return common_plan(table,spec)\n if not spec:\n  from . import metadata as m,sql_storage",1);p.write_text(s)
p=base/'beans.py';s=p.read_text().replace('Imported SQL views combine record arrays with converted key/reference columns.\nBoth stores are updated together. Original imported raw_record bytes stay intact.','All named SQL column mutations use the shared row writer. Compatibility codecs\npreserve historical key spellings and undeclared slots without a second store.')
s=s.replace(' current=read(plan,key,q,True) if key else None', " from .dictionary_schema import require_current,refresh\n refresh();require_current(plan['table'])\n current=read(plan,key,q,True) if key else None",1)
p.write_text(s)
