"""Bounded, lazy interpreter for an explicit portable subset of Java metadata expressions."""
import json,re
from decimal import Decimal,InvalidOperation,localcontext
from datetime import datetime,timedelta
class Unsupported(ValueError):pass
TOKEN=re.compile(r'\s*(?:("(?:\\.|[^"\\])*")|(\d+(?:\.\d+)?(?:[dDfFlL])?)|([A-Za-z_][A-Za-z_0-9]*)|(&&|\|\||==|!=|<=|>=|[.!(),<>+*/%?:\[\]-]))')
TABLE=re.compile(r'[A-Z][A-Z0-9][0-9]{4}')

def decimal(value):
 if isinstance(value,bool) or value is None:raise Unsupported('A numeric value is required')
 try:
  n=Decimal(str(value))
  if not n.is_finite():raise InvalidOperation
  return n
 except (InvalidOperation,ValueError):raise Unsupported('A numeric value is required')

def rendered(value):
 if isinstance(value,Decimal):
  result=format(value,'f')
  if '.' in result:result=result.rstrip('0').rstrip('.')
  return '0' if result=='-0' else result
 if value is None:return 'null'
 if isinstance(value,bool):return 'true' if value else 'false'
 return str(value)

def parse(text):
 if len(text)>8000:raise Unsupported('Expression is too long')
 tokens=[];position=0
 while position<len(text):
  if not text[position:].strip():break
  match=TOKEN.match(text,position)
  if not match:raise Unsupported('Unsupported expression syntax')
  tokens.append(next(g for g in match.groups() if g is not None));position=match.end()
  if len(tokens)>1000:raise Unsupported('Expression is too complex')
 i=0;depth=0;call_depth=0
 def take(value=None):
  nonlocal i
  if i>=len(tokens) or value is not None and tokens[i]!=value:raise Unsupported('Incomplete expression')
  token=tokens[i];i+=1;return token
 def peek():return tokens[i] if i<len(tokens) else None
 def args():
  take('(');items=[]
  if peek()!=')':
   while True:
    items.append(expr())
    if peek()!=',':break
    take(',')
  take(')');return items
 def atom():
  nonlocal depth,call_depth
  depth+=1
  if depth>50:raise Unsupported('Expression nesting is too deep')
  token=take()
  if token in ['!','-','+']:node=('unary',token,atom())
  elif token=='(':
   if peek() in ['double','int','long','float'] and i+1<len(tokens) and tokens[i+1]==')':name=take();take(')');node=('cast',name,atom())
   else:node=expr();take(')')
  elif token.startswith('"'):node=('literal',json.loads(token))
  elif re.fullmatch(r'\d+(?:\.\d+)?[dDfFlL]?',token):node=('literal',Decimal(token.rstrip('dDfFlL')))
  elif token in ['true','false','null']:node=('literal',{'true':True,'false':False,'null':None}[token])
  elif token=='[' and call_depth:
   items=[]
   if peek()!=']':
    while True:
     items.append(expr())
     if peek()!=',':break
     take(',')
   take(']');node=('array',items)
  elif token=='call':
   call_depth+=1
   try:node=('backend-call',args())
   finally:call_depth-=1
  elif token=='Global' or token in ['Math','String','Integer','Long','Double']:
   take('.');name=take()
   if token=='Global' and name=='settings':take('.');node=('settings',take())
   elif peek()=='(':node=('call',token+'.'+name,args())
   else:node=('session',token+'.'+name)
  elif TABLE.fullmatch(token):
   if peek()=='.':take('.');node=('field',token,take())
   elif call_depth:node=('backend-object',token)
   else:raise Unsupported('Java symbol needs an adapter')
  elif call_depth and re.fullmatch('[A-Za-z_][A-Za-z_0-9]*',token):
   if peek()=='.':take('.');node=('backend-property',token,take())
   else:node=('backend-object',token)
  else:raise Unsupported('Java symbol needs an adapter')
  while peek()=='.':take('.');method=take();node=('method',node,method,args())
  depth-=1;return node
 precedence={'||':1,'&&':2,'==':3,'!=':3,'<':4,'>':4,'<=':4,'>=':4,'+':5,'-':5,'*':6,'/':6,'%':6}
 def expr(level=0):
  left=atom()
  while peek() in precedence and precedence[peek()]>=level:
   op=take();left=('binary',op,left,expr(precedence[op]+1))
  if level==0 and peek()=='?':take('?');yes=expr();take(':');left=('conditional',left,yes,expr())
  return left
 if not tokens:raise Unsupported('Empty expression')
 result=expr()
 if i!=len(tokens):raise Unsupported('Unsupported expression suffix')
 return result

def evaluate(text,beans,user,context=None):
 context=context or {};tree=parse(text)
 def run(node):
  kind=node[0]
  if kind.startswith('backend-'):
   from .call_context import ACTIVE
   from .backend_calls import SkipCall
   execution=ACTIVE.get()
   if execution is None or execution.current_field is None:raise SkipCall()
   if kind=='backend-object':return execution.object(node[1])
   if kind=='backend-property':return execution.property(node[1],node[2])
   if not node[1]:raise ValueError('call needs a class ID.')
   class_id=run(node[1][0])
   from .backend_calls import resolve
   if not isinstance(class_id,str):raise ValueError('call needs a class record ID.')
   if not resolve(class_id):raise SkipCall()
   values=[class_id]+[run(arg) for arg in node[1][1:]]
   if not values:raise ValueError('call needs a class ID.')
   return execution.invoke(values[0],values[1:])
  if kind=='array':return [run(item) for item in node[1]]
  if kind=='literal':return node[1]
  if kind=='settings':
   if not context.get('settingsLoaded'):raise Unsupported('The session settings record is not loaded')
   return run(('field','MF4000',node[1]))
  if kind=='field':
   table,field=node[1:]
   if not re.fullmatch(r'[ANC][0-9]{3}',field):raise Unsupported('Java bean method needs an adapter')
   if table not in beans or field not in beans[table]:raise Unsupported('Referenced record is not loaded')
   value=beans[table][field]
   if field.startswith('N') and value not in [None,''] and not isinstance(value,bool):
    try:return decimal(value)
    except Unsupported:return value # ISO dates retain their semantic value.
   return value
  if kind=='session':
   mapping={'Global.username':'username','Global.userGroup':'group','Global.sessionSiteId':'company','Global.userLocation':'location'}
   if node[1] not in mapping:raise Unsupported('Java session member needs an adapter')
   return user.get(mapping[node[1]],'')
  if kind=='conditional':return run(node[2] if truth(run(node[1])) else node[3])
  if kind=='unary':
   value=run(node[2]);return not truth(value) if node[1]=='!' else -decimal(value) if node[1]=='-' else decimal(value)
  if kind=='cast':
   value=decimal(run(node[2]));return Decimal(int(value)) if node[1] in ['int','long'] else value
  if kind=='binary':
   op=node[1];left=run(node[2])
   if op=='&&':return truth(left) and truth(run(node[3]))
   if op=='||':return truth(left) or truth(run(node[3]))
   right=run(node[3])
   if op=='+' and (isinstance(left,str) or isinstance(right,str)):return rendered(left)+rendered(right)
   if op in ['+','-','*','/','%']:
    a,b=decimal(left),decimal(right)
    if op in ['/','%'] and not b:raise Unsupported('Division by zero')
    return {'+':lambda:a+b,'-':lambda:a-b,'*':lambda:a*b,'/':lambda:a/b,'%':lambda:a%b}[op]()
   a,b=left,right
   if isinstance(a,Decimal) or isinstance(b,Decimal):
    if a is not None and b is not None:a,b=decimal(a),decimal(b)
   if op in ['<','>','<=','>='] and (a is None or b is None):raise Unsupported('Cannot order a null value')
   return {'==':lambda:a==b,'!=':lambda:a!=b,'<':lambda:a<b,'>':lambda:a>b,'<=':lambda:a<=b,'>=':lambda:a>=b}[op]()
  if kind=='method':
   value=run(node[1]);name=node[2];arguments=[run(arg) for arg in node[3]]
   if name=='equals' and len(arguments)==1:return value==arguments[0]
   if name=='equalsIgnoreCase' and len(arguments)==1:return str(value).casefold()==str(arguments[0]).casefold()
   if name in ['trim','isEmpty','toUpperCase','toLowerCase','length'] and not arguments:
    if value is None:raise Unsupported('Cannot call a string method on null')
    s=rendered(value);return {'trim':lambda:s.strip(),'isEmpty':lambda:s=='','toUpperCase':lambda:s.upper(),'toLowerCase':lambda:s.lower(),'length':lambda:Decimal(len(s))}[name]()
   raise Unsupported('Java method needs an adapter')
  if kind=='call':
   name=node[1];values=[run(arg) for arg in node[2]]
   if name in ['Global.getNow','Global.getDate','Global.getDay']:
    if name=='Global.getDate' and len(values)!=1 or name in ['Global.getNow','Global.getDay'] and len(values)>2:raise Unsupported('Date helper overload needs an adapter')
    now=context.get('now')
    if now is None:raise Unsupported('A request clock is required')
    if len(values)==2:now+=timedelta(milliseconds=float(decimal(values[1])))
    return now.date().isoformat() if name=='Global.getDay' else now.replace(tzinfo=None).isoformat(timespec='milliseconds')
   if name=='String.valueOf' and len(values)==1:return rendered(values[0])
   if name in ['Integer.parseInt','Long.parseLong'] and len(values)==1:
    if not re.fullmatch(r'[+-]?\d+',str(values[0])):raise Unsupported('Invalid integer')
    return decimal(values[0])
   if name in ['Double.parseDouble','Double.valueOf'] and len(values)==1:return decimal(values[0])
   if name in ['Math.min','Math.max'] and len(values)==2:return (min if name=='Math.min' else max)(decimal(values[0]),decimal(values[1]))
   if name=='Math.abs' and len(values)==1:return abs(decimal(values[0]))
   raise Unsupported('Java function needs an adapter')
  raise Unsupported('Unsupported expression node')
 try:
  with localcontext() as arithmetic:
   arithmetic.prec=80;value=run(tree)
 except (TypeError,InvalidOperation,OverflowError,RecursionError) as ex:raise Unsupported('Expression type or range mismatch') from ex
 if isinstance(value,str) and len(value)>100000:raise Unsupported('Expression result is too large')
 return rendered(value) if isinstance(value,Decimal) else value

def truth(value):return value not in [None,False,'','0',0,'false']

def default_value(plan,beans,user,context=None):
 if plan.get('expression'):return evaluate(plan['expression'],beans,user,context)
 text=plan.get('legacy') or plan.get('dictionary') or ''
 if not text:raise Unsupported('No default')
 if text.strip().startswith('call('):return evaluate(text,beans,user,context)
 if text.upper() in ['TRUE','FALSE']:return text.upper()=='TRUE'
 if text.upper() in ['TODAY','@TODAY']:
  if not context or not context.get('now'):raise Unsupported('A request clock is required')
  return context['now'].date().isoformat()
 if text.startswith('{') and text.endswith('}'):
  body=text[1:-1].strip();session={'BDK_COMPANY$':'company','BDK_FILE_SYSTEM$':'fileSystem','BDK_LOCATION$':'location','BDK_USER_ID$':'username'}
  if body in session:return user.get(session[body],'')
  if re.fullmatch(r'JUL\(\s*0\s*,\s*0\s*,\s*0\s*\)',body,re.I):
   if not context or not context.get('now'):raise Unsupported('A request clock is required')
   return str(context['now'].date().toordinal()+1721425)
  converted=re.sub(r'([A-Z][A-Z0-9][0-9]{4})(\$?)\[(\d{1,3})\]',lambda m:m[1]+('.A' if m[2] else '.N')+m[3].zfill(3),body)
  return evaluate(converted,beans,user,context)
 if '{' in text or '}' in text:raise Unsupported('Legacy expression needs an adapter')
 return text
