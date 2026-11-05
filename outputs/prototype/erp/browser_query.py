"""User browser rules over dictionary fields and verified, outward foreign keys."""
import json,re
from datetime import date,datetime
from decimal import Decimal,InvalidOperation
from functools import lru_cache
from . import metadata as m,native,query_adapters
from .auth import allowed
from .controls import text
TABLE=re.compile(r'[A-Z][A-Z0-9][0-9]{4}')
CODE=re.compile(r'(?:[ACN][0-9]{3}|MD[0-9]{2})')
OPS={'eq':'Equals','ne':'Not equal','gt':'Greater than','ge':'At least','lt':'Less than','le':'At most','contains':'Contains','starts':'Starts with','ends':'Ends with','between':'Between','empty':'Is empty','not_empty':'Is not empty'}

def kind(dictionary,column=None):
 datatype=(column.get('sqlType','') if column else text(dictionary,16)).upper()
 if 'DATE' in datatype or 'TIME' in datatype:return 'datetime' if 'TIME' in datatype else 'date'
 if datatype in ['BOOLEAN','BOOL','TINYINT(1)'] or text(dictionary,29)=='CHECKB':return 'boolean'
 if any(x in datatype for x in ['INT','DECIMAL','NUMERIC','NUMBER','DOUBLE','FLOAT']):return 'number'
 return 'text'

class Schema:
 def __init__(self,user):self.user=user;self.tables={}
 def table(self,table):
  if table in self.tables:return self.tables[table]
  if not TABLE.fullmatch(table):raise ValueError('Invalid table reference.')
  headers=m.records('AZ1001',keys=[table])
  if not headers:raise ValueError('The related table definition is missing.')
  spec=native.definition(table)
  if spec:native.require_access(spec,self.user)
  elif not self.user.get('studio'):
   browsers=m.records('AZ1018',prefix=table)
   if not any(allowed(self.user['group'],text(h,22)) and not float(h['numbers'][146] or 0) for h in browsers):raise PermissionError('This related table is not available to your user.')
  source=None if spec else m.source(table)
  if not spec and not source:raise ValueError('This related table has no imported source.')
  definitions={d['key_text']:d for d in m.records('AZ1002',prefix=table) if CODE.fullmatch(d['key_text'][6:])}
  columns={c['field']:c for c in spec['columns']} if spec else {}
  fields={};masked=m.masked_fields(table)
  for key,d in definitions.items():
   if key in masked or text(d,2)=='C9':continue
   c=columns.get(key)
   if spec and not c:continue
   label=(c['label'] if c else text(d,1)) or text(d,3) or key[6:]
   if m.sensitive({'name':text(d,3),'label':label}) or c and c.get('sensitive'):continue
   binding=m.slot(key,d)
   if not binding:continue
   fields[key]={'id':key,'label':label,'name':text(d,3) or key[6:],'kind':kind(d,c),'definition':d,'column':c}
  result={'id':table,'label':text(headers[0],1) or table,'spec':spec,'source':source,'fields':fields,'definitions':definitions}
  self.tables[table]=result;return result
 def relations(self,table):
  current=self.table(table);result=[]
  candidates=[(table+k['fields'][-1],k['targetTable'],[table+c for c in k['fields']],[k['targetTable']+c for c in k['targetFields']]) for k in (current['spec'] or {}).get('foreignKeys',[]) if k.get('fields') and k.get('targetTable')]
  physical_ids={c[0] for c in candidates}
  # Java-style AZ1002 links are application relationships even when no physical
  # SQL FOREIGN KEY exists. Use the same declarations for native and imported rows.
  for key,f in current['fields'].items():
   d=f['definition'];target=text(d,17)+text(d,18)
   if key in physical_ids or not TABLE.fullmatch(target) or target==table and (key[6]=='C' or key[6:]=='A000'):continue
   candidates.append((key,target,[table+c.strip() for c in d['strings'][20:24] if c.strip()]+[key],None))
  seen=set()
  for rid,target,local,remote in candidates:
   if rid not in current['fields'] or any(k not in current['fields'] for k in local):continue
   try:other=self.table(target)
   except (ValueError,PermissionError):continue
   remote=remote or sorted(k for k in other['definitions'] if k[6]=='C')
   target_keys=[target+c for c in other['spec']['primaryKey']] if other['spec'] else sorted(k for k in other['definitions'] if k[6]=='C')
   if not remote or len(local)!=len(remote) or set(remote)!=set(target_keys) or any(k not in other['fields'] for k in remote):continue
   # Only complete target primary keys are traversable; reverse one-to-many links are excluded.
   if any(current['fields'][a]['kind']!=other['fields'][b]['kind'] for a,b in zip(local,remote)):continue
   signature=(rid,target,tuple(local),tuple(remote))
   if signature in seen:continue
   seen.add(signature)
   result.append({'id':rid,'label':current['fields'][rid]['label'],'table':target,'tableLabel':other['label'],'local':local,'remote':remote})
  return result
 def resolve(self,root,path):
  if not isinstance(path,list) or any(not isinstance(p,str) or not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}(?:[ACN][0-9]{3}|MD[0-9]{2})',p) for p in path):raise ValueError('Choose a valid relationship path.')
  if len(json.dumps(path))>8192:raise ValueError('This relationship path is too large.')
  table=root;links=[]
  for rid in path:
   link=next((r for r in self.relations(table) if r['id']==rid),None)
   if not link:raise ValueError('This relationship is unavailable or its complete foreign key is not defined.')
   links.append(link);table=link['table']
  return self.table(table),links
 def expression(self,table,key,alias):
  record=self.table(table);f=record['fields'].get(key)
  if not f:raise ValueError('This field is unavailable for filtering or sorting.')
  if f['column']:return alias+'.'+native.ident(f['column']['name'])
  # Reuse the production adapter's typed expressions, including JSON-null handling.
  q=object.__new__(query_adapters.Query);q.table=table;q.aliases={alias:(table,alias)};q.context={'fields':{table:list(record['definitions'].values())}}
  sql=q.field(key[6:],alias)
  if f['kind'] in ['date','datetime']:
   datatype='DATETIME(6)' if f['kind']=='datetime' else 'DATE'
   julian=f"DATE_ADD('0001-01-01',INTERVAL (CAST({sql} AS SIGNED)-1721426) DAY)"
   iso=f"CAST(REPLACE({sql},'T',' ') AS {datatype})"
   return f"(CASE WHEN {sql} REGEXP '^[0-9]+$' AND CAST({sql} AS UNSIGNED) BETWEEN 1721426 AND 5373484 THEN {julian} WHEN {sql} REGEXP '^[0-9]{{4}}-[0-9]{{2}}-[0-9]{{2}}([ T].*)?$' THEN {iso} ELSE NULL END)"
  return sql
 def source(self,table,alias):
  record=self.table(table)
  if record['spec']:return native.ident(record['spec']['sqlName'])+' '+alias
  q=object.__new__(query_adapters.Query);q.table=table;q.joins=[];q.context={'sources':{table:record['source']}}
  return q.from_sql().removesuffix(' r')+' '+alias

@lru_cache(maxsize=128)
def _columns(version,browser):
 from .browser_columns import validated,references
 spec=native.definition(browser[:6])
 if spec:
  by=native.by_code(spec);cols=[c for c in spec['columns'] if c.get('browse') and not c.get('sensitive')] or [*native.key_columns(spec),by[spec['descriptionField']]]
  return [(c['field'],c['label']) for c in cols if not c.get('sensitive')]
 columns,_,_=validated(browser);result=[]
 for column in columns:
  if float(column['numbers'][68] or 0):continue
  ref=next((r for r in references(column) if r['role']=='display column' and r['field'] and r['table']==browser[:6]),None)
  if ref:result.append((ref['table']+ref['field'],text(column,8) or text(column,1)))
 return result

def fields(route,user,path):
 schema=Schema(user);table,links=schema.resolve(route['table'],path);columns=dict(_columns(m.epoch(),route['browser'])) if not path else {}
 result=[]
 for f in table['fields'].values():
  operators=list(OPS) if f['kind']=='text' else ['eq','ne','gt','ge','lt','le','between','empty','not_empty'] if f['kind']!='boolean' else ['eq','ne','empty','not_empty']
  result.append({'id':f['id'],'label':columns.get(f['id']) or f['label'],'name':f['name'],'kind':f['kind'],'column':f['id'] in columns,'operators':[{'id':o,'label':OPS[o]} for o in operators]})
 result.sort(key=lambda f:(not f['column'],list(columns).index(f['id']) if f['column'] else 0,f['label'].casefold()))
 if not path:
  from .column_appearance import catalog
  for c in catalog(route['table'],route['browser'],user=user)[0]:
   if not c.get('relation') or not c['appearance']['visible']:continue
   target=schema.table(c['key'][:6]);f=target['fields'].get(c['key'])
   if not f:continue
   operators=list(OPS) if f['kind']=='text' else ['eq','ne','empty','not_empty'] if f['kind']=='boolean' else ['eq','ne','gt','ge','lt','le','between','empty','not_empty']
   result.append({'id':c['id'],'label':c['label'],'name':f['name'],'kind':f['kind'],'column':True,'operators':[{'id':o,'label':OPS[o]} for o in operators]})
 relationships=schema.relations(table['id'])
 by_field={r['id']:r for r in relationships}
 for field in result:
  relation=by_field.get(field['id'])
  if relation:field['relation']={k:relation[k] for k in ['id','label','table','tableLabel']}
 return {'table':table['id'],'label':table['label'],'path':path,'breadcrumbs':[{'label':schema.table(route['table'])['label'],'path':[]}]+[{'label':r['label']+' → '+r['tableLabel'],'path':path[:i+1]} for i,r in enumerate(links)],'fields':result,'relationships':[{k:r[k] for k in ['id','label','table','tableLabel']} for r in relationships]}

def value(raw,field):
 if not isinstance(raw,str) or len(raw)>1000:raise ValueError('Enter a value of at most 1,000 characters.')
 k=field['kind']
 if k=='number':
  try:
   n=Decimal(raw)
   if not re.fullmatch(r'[+-]?\d+(?:\.\d+)?',raw) or not n.is_finite() or len(n.as_tuple().digits)>65:raise InvalidOperation
  except (InvalidOperation,ValueError):raise ValueError('Enter a valid number for '+field['label']+'.') from None
  return n # Decimal binds as an exact SQL numeric literal, never a quoted float comparison.
 if k=='boolean':
  if raw.lower() not in ['true','false','1','0']:raise ValueError('Choose Yes or No for '+field['label']+'.')
  return int(raw.lower() in ['true','1'])
 if k in ['date','datetime']:
  try:
   if k=='date':return date.fromisoformat(raw).isoformat()
   parsed=datetime.fromisoformat(raw)
   if parsed.tzinfo is not None:raise ValueError('A local datetime is required.')
   return parsed.isoformat(sep=' ')
  except ValueError:raise ValueError('Enter a valid '+k+' for '+field['label']+'.') from None
 return raw

def compose(route,user,config,base=None):
 if not isinstance(config,dict):raise ValueError('Invalid browser rules.')
 rules=config.get('rules',[]);sort=config.get('sort',[]);match=config.get('match','all')
 if not isinstance(rules,list) or len(rules)>20 or not isinstance(sort,list) or len(sort)>5 or match not in ['all','any']:raise ValueError('Use at most 20 filters and five sort fields.')
 schema=Schema(user);root=schema.table(route['table']);joins=[];aliases={():('r',root['id'])}
 if base:plan={**base,'args':list(base['args']),'orderArgs':list(base['orderArgs'])}
 else:plan={'from':schema.source(root['id'],'r'),'where':'1=1','args':[],'order':','.join('r.'+native.ident(c['name']) for c in native.key_columns(root['spec'])) if root['spec'] else 'r.key_text','orderArgs':[],'cap':None}
 related_state=[]
 def resolve(item):
  if not isinstance(item,dict) or not isinstance(item.get('field'),str):raise ValueError('Choose a valid field.')
  path=item.get('path',[])
  if not path and len(item['field'])>10:
   from .column_appearance import catalog
   from .related_columns import Plan
   configured=catalog(root['id'],route['browser'],user=user)[0]
   selected=next((c for c in configured if c['id']==item['field'] and c.get('relation')),None)
   if not selected:raise ValueError('Related column is unavailable.')
   if not related_state:
    related_state.append(Plan(root['id'],configured,user));plan['from']=related_state[0].source(plan['from'])
   resolved=related_state[0]
   return resolved.expressions[selected['id']],resolved.fields[selected['id']]
  record,links=schema.resolve(root['id'],path)
  for i,link in enumerate(links):
   prefix=tuple(path[:i+1])
   if prefix in aliases:continue
   # Bound total SQL complexity rather than the depth of any one field path.
   if len(aliases)-1+len(re.findall(r'\bJOIN\b',plan['from'],re.I))>=48:raise ValueError('This view uses too many relationships. Remove some rules or sort fields.')
   parent=aliases[tuple(path[:i])];alias='uq'+str(len(aliases))
   terms=[schema.expression(parent[1],a,parent[0])+' = '+schema.expression(link['table'],b,alias) for a,b in zip(link['local'],link['remote'])]
   joins.append(' LEFT JOIN '+schema.source(link['table'],alias)+' ON '+' AND '.join(terms));aliases[prefix]=(alias,link['table'])
  field=record['fields'].get(item['field'])
  if not field:raise ValueError('The selected field is unavailable.')
  return schema.expression(record['id'],field['id'],aliases[tuple(path)][0]),field
 predicates=[];params=[]
 for rule in rules:
  expression,f=resolve(rule);op=rule.get('op');k=f['kind']
  if op not in OPS or k!='text' and op in ['contains','starts','ends'] or k=='boolean' and op not in ['eq','ne','empty','not_empty']:raise ValueError('This operator is unavailable for '+f['label']+'.')
  if op in ['empty','not_empty']:
   sql='('+expression+' IS NULL'+(' OR '+expression+" = ''" if k=='text' else '')+')'
   if op=='not_empty':sql='NOT '+sql
  elif op=='between':sql=expression+' BETWEEN %s AND %s';params.extend([value(rule.get('value'),f),value(rule.get('upper'),f)])
  elif op in ['contains','starts','ends']:
   v=value(rule.get('value'),f).replace('\\','\\\\').replace('%','\\%').replace('_','\\_');params.append(('%' if op!='starts' else '')+v+('%' if op!='ends' else ''));sql=expression+' LIKE %s'
  else:params.append(value(rule.get('value'),f));sql=expression+' '+{'eq':'=','ne':'<>','gt':'>','ge':'>=','lt':'<','le':'<='}[op]+' %s'
  predicates.append('('+sql+')')
 terms=[]
 for item in sort:
  expression,f=resolve(item);direction=item.get('direction','asc')
  if direction not in ['asc','desc']:raise ValueError('Choose ascending or descending sorting.')
  terms.append(expression+' '+direction.upper())
 plan['from']+=''.join(joins)
 if predicates:plan['where']='('+plan['where']+') AND ('+(' AND ' if match=='all' else ' OR ').join(predicates)+')';plan['args'].extend(params)
 if terms:
  tie=','.join('r.'+native.ident(c['name']) for c in native.key_columns(root['spec'])) if root['spec'] else 'r.key_text'
  plan['order']=','.join(terms+[tie]);plan['orderArgs']=[]
 return plan
