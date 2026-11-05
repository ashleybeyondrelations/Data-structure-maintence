"""The bounded Java AZ1018 selection -> INTERPRET.menuBrowser adapter."""
import re
from . import metadata as m
from .auth import allowed
EXPRESSION='AZ1018.C000+AZ1018.C001+((!AZ1018.C002.trim().isEmpty())?AZ1018.C002:"MASTER")'
IDENT=re.compile(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{0,6}')

def action(browser,tool):
 s=tool['strings']
 if s[19].strip() and s[20].strip() not in ('','0000'):return None
 if browser[:6]!='AZ1018' or s[9].strip().upper()!='INTERPRET MENUBROWSER' or re.sub(r'\s+','',s[17])!=EXPRESSION:return None
 reason='This browser launch needs a conditional Java adapter.' if s[16].strip() else None
 return {'kind':'browser','selectedBrowser':True,'containerKey':None,'screen':None,'tab':None,'create':False,'requiresSelection':True,'selection':'single','reason':reason}

def target(key):
 if not isinstance(key,str) or not IDENT.fullmatch(key.rstrip(' ')):raise ValueError('Select a valid browser definition.')
 return key[:6]+(key[6:].strip() or 'MASTER')

def destination(key):
 if not m.records('AZ1018',keys=[key]):raise ValueError('The selected browser definition no longer exists.')
 return 'BROWSER:'+target(key)

def description(header,user,indexes=()):
 s,n=header['strings'],header['numbers']
 if not allowed(user['group'],s[22].strip()) or float(n[146] or 0):return None
 key=header['key_text'];browser=target(key)
 # A blank browser ID selects MASTER, rather than rewriting the selected record.
 if not key[6:].strip():return None
 index=s[4].strip() or 'MASTER'
 parameters={'queryIndex':index} if browser[:6]+index in indexes or index!='MASTER' or any(s[i].strip() for i in [47,48,49]) else {}
 return {'id':'BROWSER:'+browser,'title':s[1].strip() or browser,'parameters':parameters}

def candidates(origin,headers,*,version=None,production_rows=None):
 """Keep production-catalog scope, including its ordered record cap."""
 if not (origin.get('productionKey') or origin.get('queryIndex')):return headers.values()
 from .production import query_plan
 row=next((r for r in production_rows if r['key_text'].strip()==origin.get('productionKey')),None) if production_rows is not None else None
 header=next((r for r in headers.values() if r['key_text'].rstrip()==origin.get('browser','').rstrip()),None)
 plan=query_plan(origin,row=row,header=header,version=version)
 if not plan:return headers.values()
 sql='SELECT r.key_text FROM '+plan['from']+' WHERE '+plan['where'];args=list(plan['args'])
 if plan['cap'] is not None:sql+=' ORDER BY '+plan['order']+' LIMIT '+str(plan['cap']);args+=plan['orderArgs']
 keys={r['key_text'].rstrip() for r in m.query(sql,args)}
 return [row for row in headers.values() if row['key_text'].rstrip() in keys]
