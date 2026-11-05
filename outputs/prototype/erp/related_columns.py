"""Java column relationships compiled independently of display order.

Only complete forward primary-key joins are accepted. SQL identifiers come from
validated dictionary/schema definitions; column identities remain distinct.
"""
import re
from . import native
from .controls import text
from .layout import number

def reference(row,kind,root):
 lookup=kind=='AZ1303'
 target=(text(row,8 if lookup else 2) or root[:2])+(text(row,9 if lookup else 3) or root[2:])
 key=text(row,10 if lookup else 5)
 source=root if lookup else (text(row,13) or root[:2])+(text(row,14) or root[2:])
 return {'table':target,'field':text(row,2 if lookup else 4),'sourceTable':source,'key':key,
         'from':0 if lookup else int(number(row,14)),
         'to':text(row,33) if lookup else int(number(row,19)), 'lookup':lookup}

class Plan:
 def __init__(self,root,columns,user):
  from .browser_query import Schema
  self.schema=Schema({'studio':True,'group':'Z'} if user is None else user);self.root=root
  self.schema.table(root);self.joins=[];self.expressions={};self.fields={};self.errors={}
  self.aliases={(root,0):'r'};self.links={};self.pending={c['id']:c for c in columns}
  # Resolve graph dependencies, never infer a relationship from column order.
  for _ in range(min(49,len(columns)+1)):
   progress=False
   for cid,c in list(self.pending.items()):
    try:
     if self.add(c):del self.pending[cid];progress=True
    except (ValueError,PermissionError) as e:self.errors[cid]=str(e);del self.pending[cid];progress=True
   if not progress:break
  for cid in self.pending:self.errors[cid]='Missing or cyclic related-column join source.'
 def add(self,c):
  ref=c.get('relation');target=c['key'][:6];record=self.schema.table(target)
  field=record['fields'].get(c['key'])
  if not field:raise ValueError('Related display field is unavailable or masked.')
  alias='r'
  if ref:
   source=ref['sourceTable'];lookup=ref['lookup'];key=ref['key']
   if lookup:
    parent='r';identity=('lookup',source,key,target,ref['to'])
   else:
    parent=self.aliases.get((source,ref['from']))
    if not parent:return False
    identity=('browser',source,ref['from'],target,ref['to'])
   if not key:
    alias=self.aliases.get((target,ref['to'])) if not lookup else None
    if not alias:return False
   elif identity in self.links:
    previous,alias=self.links[identity]
    if previous!=key:raise ValueError('One join alias names conflicting source keys.')
   else:
    source_record=self.schema.table(source);source_field=source_record['fields'].get(source+key)
    if not source_field:raise ValueError('Related join source field is unavailable.')
    d=source_field['definition']
    declared=text(d,17)+text(d,18)
    if declared not in ['', '0000',target] and declared.strip('0 '):raise ValueError('Join source points to another table.')
    keys=record['spec']['primaryKey'] if record['spec'] else sorted(k[6:] for k in record['definitions'] if k[6]=='C')
    parts=[(text(d,20+i) if i<4 else key) or key for i in range(len(keys))]
    if not keys or len(keys)>5 or len(set(parts))!=len(parts):raise ValueError('Related column needs a complete, distinct key mapping.')
    for local,remote in zip(parts,keys):
     a=source_record['fields'].get(source+local);b=record['fields'].get(target+remote)
     if not a or not b or a['kind']!=b['kind']:raise ValueError('Related key segment is missing, masked or incompatible.')
    if len(self.joins)>=48:raise ValueError('Too many related-column joins.')
    alias='dc'+str(len(self.joins)+1)
    if not lookup and (target,ref['to']) in self.aliases:raise ValueError('Join alias conflicts with an existing table instance.')
    terms=[self.schema.expression(source,source+a,parent)+' = '+self.schema.expression(target,target+b,alias) for a,b in zip(parts,keys)]
    self.joins.append(' LEFT JOIN '+self.schema.source(target,alias)+' ON '+' AND '.join(terms))
    self.links[identity]=(key,alias)
    if not lookup:self.aliases[target,ref['to']]=alias
  self.expressions[c['id']]=self.schema.expression(target,c['key'],alias);self.fields[c['id']]=field
  return True
 def selection(self,columns):
  if any(c['id'] not in self.expressions for c in columns):raise ValueError('Related-column metadata changed or contains an unresolved join. Reopen the view.')
  return ''.join(','+self.expressions[c['id']]+' AS '+native.ident('display_'+str(i)) for i,c in enumerate(columns))
 def source(self,source):
  result=source+''.join(j for j in self.joins if j not in source)
  if len(re.findall(r'\bJOIN\b',result,re.I))>48:raise ValueError('This view uses too many relationships.')
  return result
