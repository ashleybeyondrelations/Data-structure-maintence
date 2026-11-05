"""Studio toolbar authoring over existing AZ1018/AZ1312 records and the shared writer."""
import re
from . import metadata as m,native,navigation as nav,beans
from .controls import text
from .db import connect
FIELDS=['A001','A002','A003','A004','A009','A017','A090','N000','N008','N009','N019']
def require(user,browser):
 nav.require_studio(user)
 if not isinstance(browser,str) or not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',browser):raise ValueError('Choose a valid browser.')
 nav.require_table(user,browser[:6]);rows=m.records('AZ1018',keys=[browser.ljust(12)])
 if not rows:raise ValueError('The browser definition no longer exists.')
 native.require_access('AZ1312',user)
 return rows[0]
def toolbar_key(row,override=None):
 key=row['key_text'][:6]+(text(row,27) or 'MASTER').ljust(6)
 if override:
  if not isinstance(override,str) or not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',override) or override[:6]!=key[:6]:raise ValueError('Invalid toolbar reference.')
  key=override.ljust(12)
 return key

def settings(user,browser,override=None):
 header=require(user,browser);key=toolbar_key(header,override);spec=beans.definition('AZ1312');cols=spec['fields']
 fields=[{'key':'AZ1312'+code,'label':cols[code]['label'],'kind':'boolean' if code in ['N008','N009','N019'] else 'number' if code=='N000' else 'text','maxLength':cols[code].get('maxLength',120)} for code in FIELDS if code in cols]
 tools=[]
 for row in m.records('AZ1312',prefix=key):
  live=beans.read(spec,row['key_text'])
  tools.append({'id':row['key_text'],'version':beans.version(live),'values':{f['key']:beans.value(live,cols[f['key'][6:]]) for f in fields}})
 tools.sort(key=lambda t:(float(t['values'].get('AZ1312N000') or 0),t['id']))
 return {'browser':browser,'toolbar':key,'fields':fields,'tools':tools,'schemaToken':spec['token']}

def save(user,body):
 header=require(user,body.get('browser'));key=toolbar_key(header,body.get('toolbar'));record=body.get('id');values=body.get('values')
 if not isinstance(record,str) or not record.startswith(key) or len(record)!=14:raise ValueError('Choose a tool from this toolbar.')
 if not isinstance(values,dict) or not values or set(values)-{'AZ1312'+c for c in FIELDS}:raise ValueError('Choose supported toolbar properties.')
 if 'AZ1312A090' in values and values['AZ1312A090'] not in ['TOOLBAR','STUDIO']:raise ValueError('Tool tab must be TOOLBAR or STUDIO.')
 plan=beans.definition('AZ1312')
 if body.get('schemaToken')!=plan['token']:raise native.Conflict('Toolbar metadata changed. Reload before saving.')
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE')
   q.fetchone()
   if m.epoch()!=plan['metadataVersion']:raise native.Conflict('Metadata changed. Reload before saving.')
   result=beans.write(plan,record,{k[6:]:v for k,v in values.items()},body.get('version'),q)
   if result['metadataChanged']:q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
   db.commit()
  except BaseException:db.rollback();raise
 return settings(user,body['browser'],body.get('toolbar'))

def preview(user,body):
 """Read a bounded real-data page, ordering the entire query by value length."""
 from . import column_appearance,browser_query,production
 from .db import query
 nav.require_studio(user)
 browser=body.get('browser');context=body.get('context','browser')
 if not isinstance(browser,str) or not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',browser):raise ValueError('Choose a valid definition.')
 table=browser[:6];nav.require_table(user,table);settings_=column_appearance.settings(table,browser,context,user)
 fields=body.get('fields',[]);sort=body.get('sort',[]);offset=body.get('offset',0)
 if not isinstance(fields,list) or not 1<=len(fields)<=200 or any(not isinstance(k,str) for k in fields) or len(set(fields))!=len(fields):raise ValueError('Choose up to 200 distinct preview fields.')
 if not isinstance(sort,list) or len(sort)>200 or any(not isinstance(k,str) for k in sort) or len(set(sort))!=len(sort) or set(sort)-set(fields):raise ValueError('Choose valid preview sort columns.')
 if type(offset) is not int or not 0<=offset<=1000000:raise ValueError('Invalid preview page.')
 configured,_,_=column_appearance.catalog(table,browser,context,user)
 related_columns={c['id']:c for c in configured if c.get('relation')}
 allowed={c['key'] for c in settings_['columns']}|set(related_columns)|{f['key'] for f in settings_['availableFields']}
 schema=browser_query.Schema(user);root=schema.table(table)
 if set(fields)-allowed or set(fields)-set(root['fields'])-set(related_columns):raise PermissionError('A preview field is unavailable or sensitive.')
 route={'table':table,'browser':browser};base=None
 if body.get('route'):
  route=nav.graph(user)['routes'].get(body['route'])
  if not route or route.get('kind')!='browser' or route.get('browser')!=browser:raise PermissionError('The preview route does not match this browser.')
 if context=='browser' and (route.get('productionKey') or route.get('queryIndex')):base=production.query_plan(route)
 plan=browser_query.compose(route,user,{},base)
 from .related_columns import Plan
 related=Plan(table,configured,user) if related_columns else None
 if related:plan['from']=related.source(plan['from'])
 def expression(key):
  if key in related_columns:return related.expressions[key]
  binding=m.slot(key,root['definitions'][key])
  if not root['spec'] and binding['kind'] in ['strings','numbers']:
   return "JSON_UNQUOTE(NULLIF(JSON_EXTRACT(r."+binding['kind']+",'$["+str(binding['index'])+"]'),CAST('null' AS JSON)))"
  if not root['spec'] and binding['kind']=='key':
   return 'SUBSTRING(r.key_text,'+str(binding['start']+1)+','+str(binding['length'])+')' if binding['length'] else 'r.key_text'
  return schema.expression(table,key,'r')
 expressions={key:expression(key) for key in fields}
 if sort:
  tie=','.join('r.'+native.ident(c['name']) for c in native.key_columns(root['spec'])) if root['spec'] else 'r.key_text'
  plan['order']=','.join(["CHAR_LENGTH(TRIM(COALESCE(CAST("+expressions[key]+" AS CHAR),''))) DESC" for key in sort]+[tie]);plan['orderArgs']=[]
 key_expression='JSON_ARRAY('+','.join('r.'+native.ident(c['name']) for c in native.key_columns(root['spec']))+')' if root['spec'] else 'r.key_text'
 total=query('SELECT COUNT(*) n FROM '+plan['from']+' WHERE '+plan['where'],plan['args'])[0]['n']
 if plan.get('cap') is not None:total=min(total,plan['cap'])
 selection=','.join(expressions[k]+' AS v'+str(i) for i,k in enumerate(fields))
 rows=query('SELECT '+key_expression+' AS preview_key,'+selection+' FROM '+plan['from']+' WHERE '+plan['where']+' ORDER BY '+plan['order']+' LIMIT %s OFFSET %s',[*plan['args'],*plan.get('orderArgs',[]),min(25,max(0,total-offset)),offset])
 return {'rows':[{'key':r['preview_key'],'values':{key:(r['v'+str(i)].strip() if isinstance(r['v'+str(i)],str) else native.normal(r['v'+str(i)])) for i,key in enumerate(fields)}} for r in rows],'total':total,'offset':offset,'limit':25,'sort':sort,'lengthMode':'trimmed value characters'}
