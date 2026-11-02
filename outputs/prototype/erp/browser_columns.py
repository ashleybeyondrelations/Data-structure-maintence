"""Validate explicit browser-column table/field references before SQL generation."""
def _value(values,index):return values[index].strip() if index<len(values) else ''
def references(column):
 s=column['strings'];owner=column['key_text'][:6];module,table=owner[:2],owner[2:6]
 # X-prefixed columns are deliberately excluded by Java browserAll's selector.
 if _value(s,2).startswith('X'):return []
 result=[{'role':'browser table','table':owner,'field':None}]
 target=(_value(s,2) or module)+(_value(s,3) or table);field=_value(s,4)
 if field or _value(s,3) not in ('','0000'):result.append({'role':'display column','table':target,'field':field or None})
 join_field=_value(s,5);join_table=_value(s,14);join_module=_value(s,13)
 # Validate stored table pointers too, even when the optional join is inactive.
 if join_field or join_table not in ('','0000'):
  result.append({'role':'join source' if join_field else 'stored join source','table':(join_module or module)+(join_table if join_table not in ('','0000') else table),'field':join_field or None})
 return result

def problems(column,tables,fields):
 result=[]
 for ref in references(column):
  table=ref['table'];field=ref['field']
  if table not in tables:result.append({'reason':'missing table',**ref});continue
  if field and table+field not in fields:result.append({'reason':'missing field',**ref});continue
  # Java getJoin uses the field dictionary's parent-prefix components.
  if ref['role']=='join source' and field:
   d=fields[table+field]
   for part in (v.strip() for v in d['strings'][20:24] if v.strip()):
    if table+part not in fields:result.append({'reason':'missing join key component','role':'join source','table':table,'field':part})
 return result

def owned(table,browser):
 from . import metadata as m
 owner=browser.ljust(12)
 return [r for r in m.records(table,prefix=owner) if r['key_text'][:12]==owner]

def validated(browser):
 """Batch only the metadata referenced by this browser; never emit unknown fields."""
 from . import metadata as m
 columns=owned('AZ1318',browser);refs=[ref for column in columns for ref in references(column)]
 tables={r['key_text'] for r in m.records('AZ1001',keys=sorted({r['table'] for r in refs}))}
 wanted={r['table']+r['field'] for r in refs if r['field']};fields={r['key_text']:r for r in m.records('AZ1002',keys=sorted(wanted))}
 extra=set()
 for ref in refs:
  d=fields.get(ref['table']+(ref['field'] or ''))
  if ref['role']=='join source' and d:extra.update(ref['table']+v.strip() for v in d['strings'][20:24] if v.strip())
 fields.update({r['key_text']:r for r in m.records('AZ1002',keys=sorted(extra-wanted))})
 valid=[];invalid=[]
 for column in columns:
  bad=problems(column,tables,fields)
  if bad:invalid.append({'id':column['key_text'],'problems':bad})
  else:valid.append(column)
 return valid,fields,invalid
