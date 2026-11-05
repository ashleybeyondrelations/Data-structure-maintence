"""Translate declarative production queries to bound SQL over imported records.

No stored SQL or Java is executed. Only parsed operators, dictionary fields and
explicitly supported SQL functions can enter a generated query.
"""
import re
from functools import lru_cache
from . import metadata as m,dictionary_schema as ds
from .controls import text
from .embedded import expression,rule_predicate

class Unsupported(ValueError):pass
TOKEN=re.compile(r"\s*(?:('(?:''|[^'\\])*')|(`?[A-Za-z_][A-Za-z_0-9]*`?)|(\d+(?:\.\d+)?)|(<=|>=|<>|!=|[=<>+*/(),.\-]))")

def tokens(value):
 if len(value)>16000:raise Unsupported('Query clause is too long.')
 result=[];position=0
 while value[position:].strip():
  match=TOKEN.match(value,position)
  if not match:raise Unsupported('Query syntax needs an adapter (dynamic expressions and SQL statements are not supported).')
  result.append(next(g for g in match.groups() if g is not None));position=match.end()
  if len(result)>2000:raise Unsupported('Query clause is too complex.')
 return result

@lru_cache(maxsize=3)
def catalog(version):
 tables={}
 for table,row in ds.data()['headers'].items():
  name=row['sqlName'].strip()
  if name:
   for alias in [name,'ap'+name]:tables.setdefault(alias.casefold(),[]).append(table)
 indexes={row['key_text'].strip():row for row in m.records('AZ1004')};rules={}
 for row in m.records('AZ1504'):rules.setdefault(row['key_text'][:12].strip(),[]).append(row)
 return {'tables':tables,'fields':{},'sources':{},'indexes':indexes,'rules':rules}

class Query:
 def __init__(self,table,context=None):
  self.table=table;self.context=context if context is not None else catalog(m.epoch());self.aliases={};self.args=[];self.joins=[];self.parts=[];self.i=0;self.depth=0
  self.add_table(table,'r')
  if 'tableAliases' not in self.context:
   aliases={}
   for name,ids in self.context['tables'].items():
    if len(ids)==1:aliases.setdefault(ids[0],[]).append(name)
   self.context['tableAliases']=aliases
  for name in self.context['tableAliases'].get(table,[]):
   self.aliases[name]=(table,'r');self.aliases[name+'_0']=(table,'r')
 def add_table(self,table,alias):
  from . import definition_cache as dc
  dc.table(table)
  if table not in self.context['fields']:
   # Query compilation consumes only field identity, SQL name/type and key
   # geometry. These native dictionary columns are already loaded for this
   # revision; reconstructing every other AZ1002 slot per table is unnecessary.
   fields=[]
   for fid,row in ds.data()['fieldsByTable'].get(table,{}).items():
    strings=['']*17;strings[0]=fid;strings[2]=row['fieldTypeId'];strings[3]=row['sqlName'];strings[16]=row['sQLDataType']
    numbers=['0']*6
    for i,name in [(2,'maximumLength'),(3,'beginSubstring'),(4,'fieldLength'),(5,'dataPrecision')]:numbers[i]=str(row[name] or 0)
    fields.append({'key_text':fid,'strings':strings,'numbers':numbers})
   self.context['fields'][table]=fields
  if table not in self.context['sources']:self.context['sources'][table]=m.source(table)
  if not self.context['sources'][table]:raise Unsupported('No imported source is available for '+table+'.')
  # A source with missing decoded arrays requires a verified layout overlay.
  return table,alias
 def bind(self,value):self.args.append(value);return '%s'
 def field(self,name,qualifier=None):
  candidates=[self.aliases.get(qualifier.casefold())] if qualifier else [(self.table,'r')]
  if candidates==[None]:raise Unsupported('Unknown query table or alias: '+qualifier)
  table,alias=candidates[0]
  fields=[d for d in self.context['fields'][table] if text(d,3).casefold()==name.casefold() or d['key_text'][6:].casefold()==name.casefold()]
  if len(fields)!=1:raise Unsupported('Unknown or ambiguous query field: '+table+'.'+name)
  dictionary=fields[0];binding=m.slot(dictionary['key_text'],dictionary)
  if not binding:raise Unsupported('This query field needs a storage adapter.')
  if binding['kind']=='native':
   if not re.fullmatch(r'MD[0-9]{2}',dictionary['key_text'][6:]):raise Unsupported('This query field needs a storage adapter.')
   from .sql_storage import native_alias,ident
   return alias+'.'+ident(native_alias(dictionary['key_text'][6:]))
  # Dates in imported numeric slots are ISO strings; preserve their SQL meaning.
  datatype=text(dictionary,16).upper()
  raw=None;original=None
  if binding['kind'] in ['strings','numbers']:
   path=f"JSON_EXTRACT({alias}.{binding['kind']},'$[{binding['index']}]')"
   original=f'JSON_UNQUOTE({path})'
   raw=f"JSON_UNQUOTE(NULLIF({path},CAST('null' AS JSON)))"
  if ('DATE' in datatype or 'TIME' in datatype) and raw:return f"NULLIF(NULLIF(TRIM({raw}),''),'0')"
  sql=expression(dictionary).replace('r.',alias+'.')
  return sql.replace(original,raw) if original else sql
 def load(self,value):self.parts=tokens(value);self.i=0
 def peek(self):return self.parts[self.i].upper() if self.i<len(self.parts) else None
 def pop(self,want=None):
  if self.i>=len(self.parts) or want and self.peek()!=want:raise Unsupported('Incomplete query clause: expected '+str(want or 'expression'))
  value=self.parts[self.i];self.i+=1;return value
 def end(self):
  if self.peek() is not None:raise Unsupported('Unsupported query suffix: '+self.parts[self.i])
 def atom(self):
  self.depth+=1
  if self.depth>40:raise Unsupported('Query nesting is too deep.')
  token=self.pop();upper=token.upper()
  if token=='(':
   result='('+self.expr()+')';self.pop(')')
  elif token in ['+','-']:result=token+self.atom()
  elif upper=='NOT':result='NOT ('+self.expr(3)+')'
  elif token.startswith("'"):result=self.bind(token[1:-1].replace("''","'"))
  elif re.fullmatch(r'\d+(?:\.\d+)?',token):result=self.bind(token)
  elif upper in ['NULL','TRUE','FALSE']:result={'NULL':'NULL','TRUE':'1','FALSE':'0'}[upper]
  elif upper=='INTERVAL':
   amount=self.pop()
   if not amount.isdigit() or int(amount)>100000:raise Unsupported('Invalid date interval.')
   unit=self.pop().upper()
   if unit not in ['DAY','MONTH','YEAR','HOUR','MINUTE','SECOND','WEEK']:raise Unsupported('Unsupported date interval.')
   result='INTERVAL '+self.bind(int(amount))+' '+unit
  elif self.peek()=='(':
   arities={'CURDATE':(0,0),'CURRENT_DATE':(0,0),'NOW':(0,0),'DATE_SUB':(2,2),'DATE_ADD':(2,2),'COALESCE':(2,10),'IFNULL':(2,2),'NULLIF':(2,2),'TRIM':(1,1),'UPPER':(1,1),'LOWER':(1,1),'LENGTH':(1,1),'DATE':(1,1),'ABS':(1,1),'ROUND':(1,2),'CONCAT':(1,10)}
   if upper not in arities:raise Unsupported('Query function needs an adapter: '+upper)
   self.pop('(');arguments=[]
   if self.peek()!=')':
    while True:
     arguments.append(self.expr())
     if self.peek()!=',':break
     self.pop(',')
   self.pop(')');low,high=arities[upper]
   if not low<=len(arguments)<=high:raise Unsupported('Invalid query function arguments.')
   result=upper+'('+','.join(arguments)+')'
  elif self.peek()=='.':self.pop('.');result=self.field(self.pop().strip('`'),token.strip('`'))
  else:result=self.field(token.strip('`'))
  self.depth-=1;return result
 def expr(self,level=0):
  left=self.atom();precedence={'OR':1,'AND':2,'=':3,'!=':3,'<>':3,'<':3,'>':3,'<=':3,'>=':3,'IS':3,'IN':3,'LIKE':3,'NOT':3,'BETWEEN':3,'+':4,'-':4,'*':5,'/':5}
  while self.peek() in precedence and precedence[self.peek()]>=level:
   op=self.pop().upper();rank=precedence[op];neg=''
   if op=='NOT':
    op=self.pop().upper();neg='NOT '
    if op not in ['IN','LIKE','BETWEEN']:raise Unsupported('Unsupported NOT operator.')
   if op=='IS':
    if self.peek()=='NOT':self.pop();neg='NOT '
    self.pop('NULL');left='('+left+' IS '+neg+'NULL)'
   elif op=='IN':
    self.pop('(');items=[self.expr(4)]
    while self.peek()==',':self.pop();items.append(self.expr(4))
    self.pop(')');left='('+left+' '+neg+'IN ('+','.join(items)+'))'
   elif op=='BETWEEN':
    low=self.expr(4);self.pop('AND');high=self.expr(4);left='('+left+' '+neg+'BETWEEN '+low+' AND '+high+')'
   else:left='('+left+' '+neg+op+' '+self.expr(rank+1)+')'
  return left
 def condition(self,value):
  self.load(value)
  if self.peek()=='WHERE':self.pop()
  # Legacy SqlStr appends trueExpression() after a dangling conjunction.
  if self.parts and self.parts[-1].upper()=='AND':self.parts.pop()
  result=self.expr();self.end();return result
 def join(self,value):
  self.load(value)
  while self.peek():
   kind='INNER'
   if self.peek() in ['LEFT','INNER']:kind=self.pop().upper()
   if self.peek()=='OUTER' and kind=='LEFT':self.pop()
   self.pop('JOIN');name=self.pop().strip('`');ids=self.context['tables'].get(name.casefold(),[])
   if len(ids)!=1:raise Unsupported('Unknown or ambiguous joined table: '+name)
   alias=name
   if self.peek()=='AS':self.pop();alias=self.pop().strip('`')
   elif self.peek()!='ON':alias=self.pop().strip('`')
   if alias.casefold() in self.aliases:raise Unsupported('Duplicate query alias: '+alias)
   target=self.add_table(ids[0],'j'+str(len(self.joins)));self.aliases[alias.casefold()]=target
   if alias==name:self.aliases.setdefault(name.casefold()+'_0',target)
   self.pop('ON');predicate=self.expr();self.joins.append((kind,target,predicate))
 def order(self,value):
  self.load(value);terms=[]
  if self.peek()=='ORDER':self.pop();self.pop('BY')
  if self.peek()!='LIMIT':
   while self.peek():
    term=self.expr()
    if self.peek() in ['ASC','DESC']:term+=' '+self.pop().upper()
    terms.append(term)
    if self.peek()!=',':break
    self.pop(',')
  cap=None
  if self.peek()=='LIMIT':
   self.pop();n=self.pop()
   if not n.isdigit() or not 0<int(n)<=100000:raise Unsupported('Invalid production row limit.')
   cap=int(n)
  self.end();return terms,cap
 def from_sql(self):
  # Overlay only layouts whose raw-record fingerprint still matches the source.
  def source(table,alias):
   sid=int(self.context['sources'][table]['id'])
   from .sql_storage import definition
   if definition(sid):return m.record_sql(sid,alias)
   raise Unsupported('No metadata-derived native SQL storage is available for '+table+'.')
  sql=source(self.table,'r')
  for kind,(table,alias),predicate in self.joins:sql+=' '+kind+' JOIN '+source(table,alias)+' ON '+predicate
  return sql

@lru_cache(maxsize=4096)
def index_records(version,table,index):
 context=catalog(version);key=table+index;row=context['indexes'].get(key)
 return ([row] if row else []),context['rules'].get(key,[])

@lru_cache(maxsize=2048)
def _compiled_plan(version,browser,join,where,order,index):
 # Unsupported legacy expressions recur across menu entries too. Cache their
 # diagnostic, never an exception/traceback, and retry on a metadata revision.
 from . import definition_cache as dc
 dependencies={};token=dc.CAPTURE.set(dependencies)
 try:
  try:value,error=_build_plan(version,browser,join,where,order,index),None
  except (ValueError,KeyError,IndexError) as exc:value,error=None,str(exc)
 finally:dc.CAPTURE.reset(token)
 return value,error,dependencies

def _build_plan(version,browser,join,where,order,index):
 table=browser[:6];q=Query(table,catalog(version));indexes,rules=index_records(version,table,index)
 if join:q.join(join)
 # Bind arguments occur in SQL order: JOIN, WHERE, ORDER BY.
 predicate=q.condition(where) if where.strip() else ''
 where_args=list(q.args);q.args=[]
 terms,cap=q.order(order) if order.strip() else ([],None)
 order_args=list(q.args)
 if not predicate:
  fields={d['key_text']:d for d in q.context['fields'][table]}
  for rule in rules:
   if float(rule['numbers'][4] or 0):continue
   value=text(rule,4)
   if re.fullmatch(r'[A-Za-z0-9_. -]+',value) and text(rule,3) in ['','I','E'] and text(rule,9) in ['','AND'] and not any(text(rule,i) for i in [5,6,10,11]):
    target=(text(rule,7) or table[:2])+(text(rule,8) or table[2:])
    if target!=table:raise Unsupported('This index rule needs a related-table adapter.')
    sql=q.field(text(rule,2))+(' <> %s' if text(rule,3)=='E' else ' = %s');args=[value]
   else:sql,args=rule_predicate(rule,table,fields)
   predicate+=(' AND ' if predicate else '')+'('+sql+')';where_args.extend(args)
 if not terms:
  if indexes:
   row=indexes[0]
   for i in range(2,10):
    code=text(row,i)
    if not code:continue
    target=(text(row,i+11) or table[:2])+(text(row,i+15) or table[2:]) if i<6 else table
    if target!=table:raise Unsupported('Related index ordering needs an explicit join adapter.')
    terms.append(q.field(code))
 return {'from':q.from_sql(),'where':predicate or '1=1','args':where_args,'order':','.join(terms+['r.key_text']),'orderArgs':order_args,'cap':cap,'source':q.context['sources'][table],'securityGroup':text(indexes[0],11) if indexes else ''}

def _plan(version,key,browser,join,where,order,index):
 # Production item identity does not affect SQL. Share compilation for identical
 # resolved clauses, retaining revision, browser and index in the cache key.
 value,error,dependencies=_compiled_plan(version,browser,join,where,order,index)
 from .definition_cache import CAPTURE
 parent=CAPTURE.get()
 if parent is not None:parent.update(dependencies)
 if error is not None:raise Unsupported(error)
 return value

def plan(row,header,version=None):
 s=row['strings'];h=header['strings'];browser=''.join(v.strip() for v in s[2:5])
 try:return _plan(version or m.epoch(),row['key_text'],browser,s[5].strip() or h[49].strip(),s[6].strip() or h[48].strip(),s[8].strip() or h[47].strip(),s[7].strip() or 'MASTER')
 except (ValueError,KeyError,IndexError) as e:raise Unsupported(str(e)) from e
