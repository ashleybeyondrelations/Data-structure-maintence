"""Reviewed, atomic dictionary setup for previously unkeyed tables. No DDL."""
import copy,hashlib,json,re
from . import metadata as m,native,dictionary_schema as ds,schema_defaults
from .db import connect,query
from .interpretation import field_record

def record_type(record,attributes=None):
 return ds.sql_type({'fieldKey':record['key_text'],'fieldTypeId':record['strings'][2].strip(),'sQLDataType':record['strings'][16].strip(),'maximumLength':int(float(record['numbers'][2] or 0)),'dataPrecision':int(float(record['numbers'][5] or 0))},attributes or {})

def header(table,tool='Setup keys'):
 if not re.fullmatch('[A-Z0-9]{2}[0-9]{4}',table):raise ValueError('Select a saved table.')
 rows=m.records('AZ1001',keys=[table])
 if not rows:raise ValueError('Save the table first.')
 row=rows[0];name=row['strings'][3].strip()
 if not name:raise ValueError('Set and save the table SQL name before running '+tool+'.')
 native.ident(name)
 if name in native.PLATFORM_TABLES:raise PermissionError('Platform storage cannot use '+tool+'.')
 return row

def prepare(table):
 row=header(table)
 source=m.source(table)
 if source and source['metadata_file']:raise PermissionError('System metadata tables require an explicit schema migration; Setup keys is for application tables.')
 fields=m.records('AZ1002',prefix=table);has_keys=any(re.fullmatch('C[0-9]{3}',r['key_text'][6:]) for r in fields)
 spec=ds.definition(table)
 if not has_keys and spec and spec['primaryKey']:raise ValueError('This table has a declared SQL key but missing C metadata. Repair it explicitly before setup.')
 return {'interaction':'tableKeys','table':table,'title':row['strings'][1].strip(),'sqlName':row['strings'][3].strip(),'hasKeys':has_keys}

def plan(table,size,parent=None):
 info=prepare(table);row=header(table);revision=m.epoch()
 if not info['hasKeys'] and (type(size) is not int or not 1<=size<=255):raise ValueError('Key size must be a whole number from 1 to 255.')
 if parent is not None and not isinstance(parent,str):raise ValueError('Select a valid parent table.')
 parent=parent.strip() if parent else None
 if info['hasKeys'] and parent:raise ValueError('Existing keys are preserved; do not select a new parent.')
 if parent==table:raise ValueError('A table cannot be its own parent.')
 inherited=[]
 if parent:
  header(parent)
  inherited=sorted([r for r in m.records('AZ1002',prefix=parent) if re.fullmatch('C[0-9]{3}',r['key_text'][6:])],key=lambda r:r['key_text'])
  if not inherited:raise ValueError('Set up the parent keys first.')
  if [r['key_text'][6:] for r in inherited]!=['C'+str(i).zfill(3) for i in range(len(inherited))]:raise ValueError('The parent keys are incomplete. Repair their sequence first.')
  if len(inherited)>4:raise ValueError('A parent with more than four key segments needs an explicit Java key-read mapping.')
 existing=m.records('AZ1002',prefix=table);names={r['strings'][3].strip().casefold() for r in existing if r['strings'][3].strip()};records=[];start=1
 def append(code,name,title,width,kind='VARCHAR',source=None):
  nonlocal start
  native.ident(name)
  if name.casefold() in names:raise ValueError('SQL name '+name+' is already used by another field. Resolve it before setting up keys.')
  names.add(name.casefold());record=field_record(table,code,name,title,width,kind,key_width=width if code.startswith('C') else 0,flag=False)
  record['numbers'].extend(['0']*max(0,37-len(record['numbers'])));s=record['strings'];n=record['numbers'];n[14]='1';n[35]='1' if code.startswith('C') else '0';n[36]='1'
  if code.startswith('C'):
   s[2]=source['strings'][2].strip() if source else 'C1';s[4]='COMPLT' if source else 'NOTDOM';n[3]=str(start);n[4]=str(width);n[6]=source['numbers'][6] if source and int(float(source['numbers'][6] or 0)) else '32';n[34]='1' if kind!='VARCHAR' else '0'
   s[17]=source['strings'][17].strip() or parent[:2] if source else table[:2]
   s[18]=source['strings'][18].strip() if source and source['strings'][18].strip() not in ['','0000'] else (parent[2:] if source else table[2:])
   previous=['C'+str(i).zfill(3) for i in range(int(code[1:]))]
   for i,part in enumerate(previous[-4:]):s[20+i]=part
   start+=width
  else:s[2]='CA'
  records.append(record)
 for i,source in enumerate(inherited):
  typ=record_type(source)
  if not typ.startswith(('varchar(','char(')):raise ValueError('Parent keys must be character fields for Java-compatible setup.')
  width=int(float(source['numbers'][4] or source['numbers'][2] or 0));sql_width=int(typ.split('(')[1].split(')')[0])
  if width!=sql_width or width<1:raise ValueError('Parent SQL width and Java key width must match before copying.')
  append('C'+str(i).zfill(3),source['strings'][3].strip(),source['strings'][1].strip(),width,typ.split('(')[0].upper(),source)
 if not info['hasKeys']:append('C'+str(len(inherited)).zfill(3),info['sqlName'][:58]+'Id',info['title']+' ID',size)
 if start-1>768:raise ValueError('The combined key exceeds 768 characters. Choose a smaller size for a portable MySQL key.')
 if not any(r['key_text']==table+'A001' for r in existing):append('A001',info['sqlName'][:56]+'Desc',info['title']+' Desc',90)
 notes=next((r for r in existing if r['key_text']==table+'MD01'),None)
 if notes and (notes['strings'][3].strip()!='notes' or not record_type(notes).endswith('text')):raise ValueError('MD01 is occupied by a different definition. Resolve it explicitly; Setup keys will not overwrite it.')
 if not notes:
  append('MD01','notes','Notes',90,'TEXT');records[-1]['strings'][2]='CT';records[-1]['strings'][29]='INPUTB';records[-1]['numbers'][14]='0'
 existing_keys=[r for r in existing if re.fullmatch('C[0-9]{3}',r['key_text'][6:])]
 key_segments=len(existing_keys) if info['hasKeys'] else len(inherited)+1
 key_length=sum(int(float(r['numbers'][4] or r['numbers'][2] or 0)) for r in existing_keys) if info['hasKeys'] else start-1
 token=hashlib.sha256(json.dumps({'table':table,'size':size,'parent':parent,'revision':revision,'records':records},sort_keys=True).encode()).hexdigest()
 return {**info,'interaction':'tableKeysPreview','parent':parent,'size':size,'keySegments':key_segments,'keyLength':key_length,'descriptionAdded':any(r['key_text'].endswith('A001') for r in records),'notesAdded':any(r['key_text'].endswith('MD01') for r in records),'token':token,'revision':revision,'records':records,'fields':[{'id':r['key_text'][6:],'sqlName':r['strings'][3],'description':r['strings'][1],'fieldType':r['strings'][2],'sqlType':r['strings'][16],'width':int(r['numbers'][2]),'start':int(r['numbers'][3]) if r['key_text'][6:].startswith('C') else None} for r in records]}

def create(table,size,parent,token):
 proposal=plan(table,size,parent)
 if not isinstance(token,str) or token!=proposal['token']:raise native.Conflict('The setup inputs or metadata changed. Review keys again.')
 if not proposal['records']:return {'interaction':'tableKeysCreated','table':table,'fields':[],'message':'Keys, Description and Notes already exist; no changes were made.'}
 from register_native import Registrar
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   if m.epoch()!=proposal['revision']:raise native.Conflict('Metadata changed. Review keys again.')
   q.execute('SELECT fieldKey FROM azField WHERE moduleId=%s AND tableId=%s AND fieldId LIKE %s FOR UPDATE',[table[:2],table[2:],'C%'])
   if q.fetchall() and not proposal['hasKeys']:raise native.Conflict('Key fields were added by another user. Reopen the table.')
   reg=Registrar(q,['AZ1001','AZ1002'])
   for record in proposal['records']:reg.put('AZ1002',record)
   if not proposal['hasKeys']:
    row=copy.deepcopy(header(table));row['numbers'][52]=str(proposal['keySegments']);row['numbers'][2]=str(proposal['keyLength']);reg.put('AZ1001',row,replace=True)
   reg.finish()
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 from .schema_authoring import invalidate
 invalidate()
 return {'interaction':'tableKeysCreated','table':table,'fields':proposal['fields'],'message':'Created '+', '.join(f['id'] for f in proposal['fields'])+'. Run Update schema to apply the saved definitions to SQL.'}
