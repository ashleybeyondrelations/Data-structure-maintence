"""Parent-scoped C5 child IDs, following Java handcode/getKey.get()."""
from decimal import Decimal,InvalidOperation
from . import metadata as m,native,dictionary_schema as ds
from .db import connect

def integer(value):
 try:
  n=Decimal(str(value))
  if not n.is_finite() or n!=n.to_integral_value():raise ValueError('A child key must be an integer.')
  return int(n)
 except (InvalidOperation,TypeError):raise ValueError('A child key must be an integer.')

def next_id(table,scope,code,width,interval,q=None):
 if q is None:
  with connect() as db,db.cursor() as cursor:return next_id(table,scope,code,width,interval,cursor)
 spec=ds.definition(table);columns={c['code']:c for c in spec['columns']}
 physical={}
 if spec.get('adapter')=='record' and any(columns[k[6:]].get('converted') for k in scope):
  from . import beans
  plan=beans.definition(table);record=beans.blank(plan)
  record['key_text']=beans.pack_key(plan,{k:scope.get(table+k,'0') for k in plan['keys']})
  physical=beans.physical_values(plan,record,{k[6:] for k in scope},q)
 clauses=[];args=[]
 for key,value in scope.items():
  c=columns[key[6:]];clauses.append(native.ident(c['name'])+'=%s');args.append(native.coerce(physical.get(c['name'],value),c))
 column=columns[code];name=native.ident(column['name']);typ=column['sqlType'].lower()
 # Real numeric columns use their native index/type; textual historical keys
 # need numeric ordering rather than lexical MAX ('9' > '100').
 expr=name if typ.startswith(('bigint','int','smallint','mediumint','tinyint','decimal','numeric')) else "CASE WHEN TRIM("+name+") REGEXP '^[+-]?[0-9]+$' THEN CAST("+name+' AS DECIMAL(65,0)) END'
 sql='SELECT MAX('+expr+') last_id FROM '+native.ident(spec['sqlName'])+' WHERE '+' AND '.join(clauses)
 q.execute(sql,args);row=q.fetchone()
 candidate=(integer(row['last_id']) if row['last_id'] is not None else 0)+interval
 if len(str(candidate))>width:raise ValueError('No new child ID fits the '+str(width)+'-character key for '+table+'.')
 native.coerce(str(candidate),column)
 return str(candidate)

def prepare(table,scope):
 keys=sorted((r for r in m.records('AZ1002',prefix=table) if r['key_text'][6:7]=='C' and r['key_text'][7:].isdigit()),key=lambda r:r['key_text'])
 if len(keys)<2 or keys[-1]['strings'][2].strip()!='C5':return None
 prefix=[r['key_text'] for r in keys[:-1]]
 if any(k not in scope or scope[k] is None or not str(scope[k]).strip() for k in prefix):return None
 # A lookup of some other relation is not enough to allocate an owning key.
 if set(scope)!=set(prefix):return None
 width=int(float(keys[-1]['numbers'][2] or 0))
 if width<1:raise ValueError('Set the maximum length of the final child key before creating a record.')
 rows=m.records('AZ1001',keys=[table])
 interval=max(1,integer(rows[0]['numbers'][39] or 0)) # Java getSequenceInterval; sequenceBegin is not used here.
 allocation={'table':table,'code':keys[-1]['key_text'][6:],'scope':dict(scope),'width':width,'interval':interval}
 allocation['suggested']=next_id(**allocation)
 return allocation

def allocate(table,values,allocation,q):
 """Recheck untouched suggestions under the writer's transaction lock."""
 if not allocation or allocation['table']!=table:return values
 code=allocation['code']
 if code not in values or integer(values[code])!=integer(allocation['suggested']):return values
 actual=next_id(table,allocation['scope'],code,allocation['width'],allocation['interval'],q)
 return {**values,code:actual}
