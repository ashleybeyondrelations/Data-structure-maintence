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
