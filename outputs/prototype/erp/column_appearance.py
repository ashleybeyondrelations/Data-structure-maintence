"""Column presentation read and written through the existing SQL metadata catalogs."""
import copy,hashlib,json,re
from . import metadata as m,native,controls
from .controls import text
from .browser_columns import owned
from .layout import number
from .db import connect

def token(row):return hashlib.sha256(json.dumps([row.get('strings'),row.get('numbers')],sort_keys=True).encode()).hexdigest()
def boolean(row,index):return bool(number(row,index))

def presentation(row,kind,dictionary=None):
 lookup=kind=='AZ1303'
 width=number(row,4) if lookup else number(row,17)
 display_width=width if lookup else width or number(row,3)
 align='center' if boolean(row,24 if lookup else 23) else 'right' if boolean(row,25 if lookup else 24) else 'left' if boolean(row,23 if lookup else 22) else 'auto'
 return {'order':max(0,int(number(row,1))),'width':max(0,int(width)),'displayWidth':max(0,int(display_width)),'align':align,'visible':width>0 and not boolean(row,44) if lookup else not boolean(row,68),'wrap':boolean(row,27 if lookup else 50),'mask':text(row,17 if lookup else 21),'precision':max(0,min(30,int(number(row,19 if lookup else 31))))}

def cell_spec(dictionary,appearance):
 datatype=text(dictionary,16).upper();code=text(dictionary,2)
 kind='datetime' if 'TIME' in datatype else 'date' if 'DATE' in datatype else 'boolean' if datatype in ['BOOLEAN','BOOL'] else 'integer' if 'INT' in datatype else 'decimal' if any(x in datatype for x in ['NUMBER','NUMERIC','DECIMAL','DOUBLE','FLOAT']) else 'text'
 return {'kind':kind,'scale':appearance['precision'],'mask':appearance['mask'] or text(dictionary,35),'storage':'legacy'}

def catalog(table,browser,context='browser',user=None):
 if context not in ['browser','lookup']:raise ValueError('Invalid column context.')
 if not isinstance(table,str) or not isinstance(browser,str):raise ValueError('Invalid table or browser reference.')
 if not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',browser) or not browser.startswith(table):raise ValueError('Invalid browser or lookup reference.')
 from . import definition_cache as dc
 access=dc.digest({k:user.get(k) for k in ['group','studio','settingsId','menuFlags','menuAccess']}) if user else None
 value,_=dc.get('lookup' if context=='lookup' else 'browser',(table,browser,context,access),lambda:_catalog(table,browser,context,user))
 return copy.deepcopy(value)

def _catalog(table,browser,context='browser',user=None):
 if context not in ['browser','lookup']:raise ValueError('Invalid column context.')
 if not isinstance(table,str) or not isinstance(browser,str):raise ValueError('Invalid table or browser reference.')
 if not re.fullmatch(r'[A-Z][A-Z0-9][0-9]{4}[A-Z0-9_-]{1,6}',browser) or not browser.startswith(table):raise ValueError('Invalid browser or lookup reference.')
 kind='AZ1303' if context=='lookup' and owned('AZ1303',browser) else 'AZ1318'
 definitions={d['key_text']:d for d in m.records('AZ1002',prefix=table)};result=[];omitted=0
 if kind=='AZ1318':
  from .browser_columns import validated,references
  rows,_,invalid=validated(browser);omitted=len(invalid)
 else:rows=[r for r in owned(kind,browser) if not boolean(r,44)]
 features=None
 if user and any(text(r,15 if kind=='AZ1303' else 20) for r in rows):
  from . import menu_permissions
  features=menu_permissions.state(user)[0]
 masked=m.masked_fields(table) if rows else set()
 for row in rows:
  feature=text(row,15 if kind=='AZ1303' else 20)
  if features is not None and feature and not features.get(feature,False):continue
  if kind=='AZ1318':
   ref=next((r for r in references(row) if r['role']=='display column' and r['field']),None)
   if not ref:omitted+=1;continue
   key=ref['table']+ref['field'];label=text(row,8) or text(row,1)
  else:
   code=text(row,2);target=(text(row,8) or table[:2])+(text(row,9) or table[2:])
   if not re.fullmatch('(?:[ACN][0-9]{3}|MD[0-9]{2})',code) or any(text(row,i) for i in [24,25]):omitted+=1;continue
   key=target+code;label=text(row,3) or text(row,1)
  from .related_columns import reference
  relation=reference(row,kind,table)
  related=key[:6]!=table or bool(relation['key']) or (kind=='AZ1318' and relation['to']!=0)
  if related and key not in definitions:
   definitions.update({d['key_text']:d for d in m.records('AZ1002',prefix=key[:6])})
  d=definitions.get(key)
  if not d or key in masked or text(d,2)=='C9' or m.sensitive({'name':text(d,3),'label':label}):continue
  a=presentation(row,kind,d)
  binding=m.slot(key,d);format_=cell_spec(d,{**a,'mask':a['mask'] or text(row,5 if kind=='AZ1303' else 7) or text(d,35)})
  if binding and binding['kind']=='native':format_['storage']='iso'
  result.append({**({'relation':relation} if related else {}),'id':row['key_text'],'key':key,'label':label or text(d,1),'type':text(d,16),'binding':binding,'dictionary':d,'appearance':a,'format':format_,'revision':token(row),'source':kind,'native':False,'suggestedWidth':max(1,min(200,int(number(d,22) or number(d,2) or number(row,7) or 12)))})
 if any(c.get('relation') for c in result):
  from .related_columns import Plan
  plan=Plan(table,result,user);omitted+=len(plan.errors)
  result=[c for c in result if c['id'] not in plan.errors]
  for c in result:
   if c.get('relation'):
    c['binding']={'kind':'related','column':c['id']}
    if c['format']['kind'] in ['date','datetime']:c['format']['storage']='iso'
 fallback={c['id']:i+1 for i,c in enumerate(result)};result.sort(key=lambda c:(c['appearance'].get('order') or fallback[c['id']],c['id']))
 return result,kind,omitted

def public(column):return {k:v for k,v in column.items() if k not in ['dictionary','native']}

def settings(table,browser,context,user):
 native.require_access(table,user)
 columns,source,omitted=catalog(table,browser,context,user)
 present={c['key'] for c in columns};masked=m.masked_fields(table)
 available=[{'key':d['key_text'],'label':text(d,10) or text(d,1),'width':min(60,max(6,int(number(d,22) or number(d,2) or 18))),'format':cell_spec(d,{'precision':int(number(d,5)),'mask':text(d,35)})} for d in m.records('AZ1002',prefix=table) if d['key_text'] not in present and d['key_text'] not in masked and re.fullmatch(r'(?:[ACN][0-9]{3}|MD[0-9]{2})',d['key_text'][6:]) and text(d,2)!='C9' and not m.sensitive({'name':text(d,3),'label':text(d,1)})] if source!='AZ1002' else []
 return {'labelMaxLength':30 if source!='AZ1002' else 90,'table':table,'browser':browser,'context':context,'source':source,'columns':[public(c) for c in columns],'availableFields':available,'omitted':omitted,'editable':bool(user.get('studio'))}

def validate(a):
 if not isinstance(a,dict) or not {'width','precision','align','visible','wrap','mask'}<=a.keys():raise ValueError('Invalid column appearance.')
 width=a.get('width',0);precision=a.get('precision',0)
 if type(width)!=int or not 0<=width<=200 or type(precision)!=int or not 0<=precision<=30:raise ValueError('Use a width from 0 to 200 and precision from 0 to 30.')
 if a.get('align') not in ['auto','left','center','right'] or type(a.get('visible'))!=bool or type(a.get('wrap'))!=bool:raise ValueError('Invalid column visibility or alignment.')
 mask=a.get('mask','')
 if not isinstance(mask,str) or len(mask)>120 or any(ord(c)<32 for c in mask):raise ValueError('The format mask is invalid.')
 # Display masks remain data; the renderer interprets its supported mask subset.
 result={k:a[k] for k in ['width','precision','align','visible','wrap','mask']}
 if 'label' in a:
  if not isinstance(a['label'],str) or not a['label'].strip() or len(a['label'])>90:raise ValueError('Column captions must have 1–90 characters.')
  result['label']=a['label']
 return result

def save(table,browser,context,changes,user,order=None,additions=None,revisions=None):
 if not user.get('studio'):raise PermissionError('Application studio access is required to edit column definitions.')
 native.require_access(table,user);columns,source,_=catalog(table,browser,context,user);by={c['id']:c for c in columns};additions=additions or []
 if not isinstance(changes,list) or len(changes)>300 or not isinstance(additions,list) or len(additions)>100 or not (changes or additions or order):raise ValueError('Invalid column changes.')
 if revisions is not None and (not isinstance(revisions,dict) or set(revisions)!=set(by) or any(revisions[k]!=by[k]['revision'] for k in by)):raise native.Conflict('Columns changed in another session. Reopen the designer.')
 edits={}
 for change in changes:
  if not isinstance(change,dict) or change.get('id') not in by or change['id'] in edits:raise ValueError('This column is not part of the current definition.')
  edits[change['id']]=(validate(change.get('appearance')),change.get('revision'))
 added={};available={d['key']:d for d in settings(table,browser,context,user)['availableFields']}
 for item in additions:
  if not isinstance(item,dict) or not isinstance(item.get('id'),str) or not item['id'].startswith('new:') or item['id'] in by or item['id'] in added or item.get('key') not in available:raise ValueError('Choose an available field from the existing SQL dictionary.')
  if source=='AZ1002':raise ValueError('Native columns already exist; show a hidden dictionary column instead.')
  added[item['id']]={'key':item['key'],'label':available[item['key']]['label'],'appearance':validate(item['appearance'])}
 expected=set(by)|set(added)
 if order is not None and (not isinstance(order,list) or len(order)!=len(expected) or len(set(order))!=len(order) or set(order)!=expected):raise ValueError('Column order must contain every current column exactly once.')
 if not any(edits.get(c['id'],(c['appearance'],None))[0]['visible'] for c in columns) and not any(c['appearance']['visible'] for c in added.values()):raise ValueError('Keep at least one column visible.')
 fork=context=='lookup' and source=='AZ1318';target='AZ1303' if fork else source
 from register_native import Registrar
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   registrar=Registrar(q,list(set([source,target,'AZ1003'])))
   # Lock/check the complete snapshot when ordering; unrelated columns cannot move silently.
   rows={}
   for c in columns:
    if c['id'] not in edits and order is None and not fork:continue
    src=registrar.sources[c['source']];q.execute('SELECT key_text,strings,numbers FROM '+m.record_sql(src['id'])+' WHERE source_id=%s AND key_text=%s FOR UPDATE',[src['id'],c['id']]);row=q.fetchone()
    if not row:raise native.Conflict('A column definition no longer exists.')
    row=m.unpack(row);revision=edits[c['id']][1] if c['id'] in edits else c['revision']
    if token(row)!=revision:raise native.Conflict('Column definitions changed in another session. Reopen the designer.')
    rows[c['id']]=row
   if fork:
    # A lookup gets its own declared column rows on first edit, preserving the browser layout.
    if owned('AZ1303',browser):raise native.Conflict('A lookup layout was created in another session. Reopen the designer.')
   if target=='AZ1303' and not m.records('AZ1003',keys=[browser]):
    header=registrar.record('AZ1003',browser);header['strings'][0]=browser;header['strings'][1]='Lookup '+table;registrar.put('AZ1003',header)
   src=registrar.sources[target];q.execute('SELECT key_text FROM '+m.record_sql(src['id'])+' WHERE source_id=%s AND key_text LIKE %s FOR UPDATE',[src['id'],browser.ljust(12)+'%']);suffix=max([int(r['key_text'][12:]) for r in q.fetchall() if r['key_text'][12:].isdigit()]+[0])
   def allocate():
    nonlocal suffix
    suffix=(suffix//100+1)*100
    if suffix>999999:raise ValueError('No column IDs remain in this definition.')
    return browser.ljust(12)+str(suffix).zfill(6)
   sequence=order or [*by,*added]
   for position,cid in enumerate(sequence,1):
    c=by.get(cid) or added[cid];new=cid in added or fork;a=edits.get(cid,(c['appearance'],None))[0].copy()
    if not new and cid not in edits and order is None:continue
    row=registrar.record(target,allocate()) if new else rows[cid];s,n=row['strings'],row['numbers'];s[0]=row['key_text'];lookup=target=='AZ1303'
    if new:
     s[1]=c['label'];n[1]=str(position)
     if lookup:s[2]=c['key'][6:];s[3]=c['label'];s[8]=table[:2];s[9]=table[2:];n[4]=str(a.get('displayWidth') or a['width'] or c.get('suggestedWidth',12))
     else:s[2:5]=[table[:2],table[2:],c['key'][6:]];s[8]=c['label'];n[3]=str(a['width'] or 18)
     if fork:s[15]=text(rows[cid],20)
    # Existing nonappearance metadata (including joins and business routines) is preserved.
    if cid in edits or new:
     label=a.get('label') or c['label'][:30]
     if len(label)>30:raise ValueError('Column captions must fit the existing 30-character metadata field.')
     s[3 if lookup else 8]=label
     if lookup:
      if not fork and a['visible'] and a['width']==0:raise ValueError('Visible lookup columns need a positive width.')
      width=a['width'] or a.get('displayWidth') or c['appearance'].get('displayWidth') or c.get('suggestedWidth',12)
      if a['visible'] and not width:raise ValueError('Visible lookup columns need a positive width.')
      n[4]=str(width if a['visible'] else 0)
     else:n[17]=str(a['width']);n[68]=str(int(not a['visible']))
     for i,v in [(19 if lookup else 31,a['precision']),(27 if lookup else 50,int(a['wrap']))]:n[i]=str(v)
     for name,i in [('left',23 if lookup else 22),('center',24 if lookup else 23),('right',25 if lookup else 24)]:n[i]=str(int(a['align']==name))
     masks=m.records('AZ1002',keys=[target+('A017' if lookup else 'A021')])
     if masks and number(masks[0],2)>0 and len(a['mask'])>number(masks[0],2):raise ValueError('The format mask exceeds its SQL field length.')
     s[17 if lookup else 21]=a['mask']
    if order is not None:n[1]=str(position)
    registrar.put(target,row,replace=not new)
   registrar.finish();db.commit()
  except BaseException:db.rollback();raise
 native.invalidate();m.CACHE.clear()
 return settings(table,browser,context,user)
