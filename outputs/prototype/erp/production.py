"""Production-browser launches from existing AZ1312 and MF4317 metadata."""
import json,re
from . import metadata as m
from .auth import allowed


def validate_reference(ref):
 if not isinstance(ref,dict) or set(ref)!={'group','item'}:raise ValueError('Choose a production-browser group and item.')
 group,item=ref['group'],ref['item']
 if not isinstance(group,str) or not 1<=len(group.strip())<=12 or not isinstance(item,str) or not 1<=len(item.strip())<=4:raise ValueError('Invalid production-browser identity.')
 return {'group':group.strip(),'item':item.strip()}

def reference(tool):
 s=tool['strings'];name=s[9].strip().upper();args=s[17].strip()
 if s[19].strip() and s[20].strip() not in ('','0000'):
  return {'group':s[19].strip(),'item':s[20].strip()}
 if name=='SCREEN_CODE LAUNCH_PROBR' and args=='MF4317':return {'selected':True}
 if name=='SCREEN_CODE LAUNCHBROWSER':
  match=re.fullmatch(r'\s*("(?:\\.|[^"\\])*")\s*,\s*("(?:\\.|[^"\\])*")\s*',args)
  if match:return {'group':json.loads(match[1]),'item':json.loads(match[2])}
 return None

def identity(key):
 group,item=key[:12].strip(),key[12:].strip()
 return group.casefold(),str(int(item)) if item.isdigit() else item

def reference_identity(ref):
 item=str(ref.get('item','')).strip()
 return str(ref.get('group','')).strip().casefold(),str(int(item)) if item.isdigit() else item

def matches(row,ref):return identity(row['key_text'])==reference_identity(ref)

def destination(action,key,rows=None):
 ref=action['productionReference'];rows=m.records('MF4317') if rows is None else rows
 row=next((r for r in rows if r['key_text'].strip()==key.strip()),None) if ref.get('selected') else next((r for r in rows if matches(r,ref)),None)
 if not row:raise ValueError('The production-browser definition is missing from MF4317. Import its definition before launching this action.')
 if any(row['strings'][i].strip() for i in [5,6,8]):query_plan({'productionKey':row['key_text'].strip(),'browser':''.join(v.strip() for v in row['strings'][2:5])},row=row)
 return 'PRODUCTION:'+row['key_text'].strip()

def description(row,user,features,headers,groups,version=None):
 s,n=row['strings'],row['numbers'];group=groups.get(row['key_text'][:12].strip().casefold())
 if float(n[28] or 0) or s[10].strip() and not features.get(s[10].strip(),False):return None
 if group and (float(group['numbers'][4] or 0) or group['strings'][3].strip() and not features.get(group['strings'][3].strip(),False)):return None
 browser=''.join(v.strip() for v in s[2:5]);header=headers.get(browser)
 if not header or not allowed(user['group'],header['strings'][22].strip()) or float(header['numbers'][146] or 0):return None
 # A filtered browser must never silently open as an unrestricted browser.
 configured=[s[i].strip() for i in [5,6,8]]+[header['strings'][i].strip() for i in [47,48,49]]
 reason=None
 if any(configured):
  from . import query_adapters
  try:
   plan=query_adapters.plan(row,header,version=version)
   if not allowed(user['group'],plan['securityGroup']):return None
  except query_adapters.Unsupported as e:reason='This production query needs an adapter: '+str(e)
 return {'id':'PRODUCTION:'+row['key_text'].strip(),'browser':browser,'title':s[1].strip() or header['strings'][1].strip(),'productionKey':row['key_text'].strip(),'index':s[7].strip() or 'MASTER','reason':reason}


def query_plan(route,row=None,*,header=None,version=None):
 from . import query_adapters
 if not route.get('productionKey'):
  index=route.get('queryIndex')
  if not isinstance(index,str) or not re.fullmatch(r'[A-Z0-9_-]{1,6}',index):raise ValueError('Invalid browser query index.')
  browser=route['browser'];headers=[header] if header is not None else m.records('AZ1018',keys=[browser])
  exists=browser[:6]+index in query_adapters.catalog(version)['indexes'] if version is not None else bool(m.records('AZ1004',keys=[browser[:6]+index]))
  if not headers or not exists:raise ValueError('The browser query index is missing.')
  synthetic={'key_text':'MENU:'+browser+':'+index,'strings':['']*21}
  synthetic['strings'][2:5]=[browser[:2],browser[2:6],browser[6:]];synthetic['strings'][7]=index
  return query_adapters.plan(synthetic,headers[0],version=version)
 rows=[row] if row is not None else m.records('MF4317',keys=[route['productionKey']])
 headers=[header] if header is not None else m.records('AZ1018',keys=[route['browser']])
 if not rows or not headers:raise ValueError('The production-browser definition is missing.')
 from . import native
 if native.table_definition(route['browser'][:6]):
  if any(rows[0]['strings'][i].strip() for i in [5,6,8]) or any(headers[0]['strings'][i].strip() for i in [47,48,49]):raise ValueError('Production queries over native tables need a storage adapter.')
  return None
 return query_adapters.plan(rows[0],headers[0],version=version)


def require_members(route,keys):
 """A forged toolbar selection must not escape the production query scope."""
 if not isinstance(keys,list) or len(keys)>250 or any(not isinstance(key,str) or len(key)>4096 for key in keys):raise ValueError('Invalid record selection.')
 plan=query_plan(route)
 if not plan:return
 for key in keys:
  sql='SELECT r.key_text FROM '+plan['from']+' WHERE '+plan['where']
  if plan['cap'] is not None:
   sql='SELECT scoped.key_text FROM ('+sql+' ORDER BY '+plan['order']+' LIMIT '+str(plan['cap'])+') scoped WHERE scoped.key_text=%s'
   args=plan['args']+plan['orderArgs']+[key]
  else:sql+=' AND r.key_text=%s LIMIT 1';args=plan['args']+[key]
  if not m.query(sql,args):raise PermissionError('The selected record is outside this production browser.')
