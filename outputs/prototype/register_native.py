"""Adopt a known SQL table into AZ1001/AZ1002 and generate ordinary metadata screens.
Usage: register_native.py --table-id AZ1790 --sql-table app_menu_nodes [--apply]
Inspection is the default. No schema/record-data changes occur during adoption.
"""
import argparse,hashlib,json,re
from collections import defaultdict
from pathlib import Path
from erp.db import ROOT,query,connect
from erp import metadata as m,native,native_schema,sql_storage
from erp.interpretation import field_record

def raw(record):return ('\n'.join(record['strings']+[str(x) for x in record['numbers']])+'\n').encode('latin1','replace')
def title(name):return re.sub(r'(?<=[a-z0-9])(?=[A-Z])',' ',name).replace('_',' ').strip().capitalize()

def snapshot(table_id,sql_name,caption=None,role='application'):
 if not re.fullmatch('[A-Z]{2}[0-9]{4}',table_id):raise ValueError('Use an unused module/table metadata ID')
 if sql_name in native.PLATFORM_TABLES and role!='platform':raise ValueError('Use --role platform for protected infrastructure')
 actual=native_schema.inspect(sql_name)
 if not actual:raise ValueError('The source table does not exist')
 primary=[r['COLUMN_NAME'] for r in actual['constraints'] if r['CONSTRAINT_NAME']=='PRIMARY']
 if not primary:raise ValueError('Native adoption needs an explicit primary key')
 if len(primary)>1 and any('auto_increment' in c['EXTRA'] for c in actual['columns']):raise ValueError('Composite keys cannot auto increment')
 fields=[];codes={};normal_index=0;number_index=0
 for c in actual['columns']:
  name=c['COLUMN_NAME'];is_key=name in primary;numeric=bool(re.match(r'(tinyint|smallint|mediumint|int|bigint|decimal|float|double)',c['COLUMN_TYPE']))
  if is_key:code='C'+str(primary.index(name)).zfill(3)
  elif numeric:number_index+=1;code='N'+str(number_index).zfill(3)
  else:normal_index+=1;code='A'+str(normal_index).zfill(3)
  codes[name]=code;typ=c['COLUMN_TYPE'];length=re.search(r'\((\d+)\)',typ);width=int(length[1]) if length else 65535 if typ in ['json','text','mediumtext','longtext'] else 30
  if is_key and not (typ.startswith(('varchar','char')) or typ.startswith(('bigint','int','smallint')) or role=='platform' and typ.startswith(('binary','varbinary'))):raise ValueError('Opaque primary keys need a protected/custom editor before adoption')
  descriptor={'version':1,'position':c['ORDINAL_POSITION'],'sqlType':typ,'nullable':c['IS_NULLABLE']=='YES','default':c['default'],'extra':native_schema.extra(c['EXTRA']), 'charset':c['CHARACTER_SET_NAME'],'collation':c['COLLATION_NAME'],'readOnly':bool(role=='platform' or 'auto_increment' in c['EXTRA'] or 'DEFAULT_GENERATED' in c['EXTRA'] or 'on update' in c['EXTRA'].lower()),'sensitive':bool(re.search('password|secret|token',name,re.I)),'browse':False}
  dtype='BOOLEAN' if typ=='tinyint(1)' else 'NUMBER' if numeric else 'JSON' if typ=='json' else 'CHAR'
  if is_key and typ.startswith(('binary','varbinary')):width*=2
  record=field_record(table_id,code,name,title(name),width,dtype,key_width=width if is_key else 0,flag=False)
  if is_key:record['strings'][2]='C5' if numeric and (len(primary)>1 or 'auto_increment' in c['EXTRA']) else 'C1' if numeric else 'C0'
  fields.append({'code':code,'name':name,'record':record,'descriptor':descriptor})
 foreign=defaultdict(list)
 for r in actual['constraints']:
  if r['REFERENCED_TABLE_NAME']:foreign[r['CONSTRAINT_NAME']].append(r)
 catalog={r['strings'][3].strip():r['key_text'] for r in m.records('AZ1001')};fks=[]
 for name,parts in foreign.items():
  target=parts[0]['REFERENCED_TABLE_NAME'];refs=[r['REFERENCED_COLUMN_NAME'] for r in parts]
  if target==sql_name:target_table=table_id;target_fields=[codes[c] for c in refs]
  elif target in catalog and native.definition(catalog[target]):
   target_table=catalog[target];reverse={c['name']:c['code'] for c in native.definition(target_table)['columns']};target_fields=[reverse[c] for c in refs]
  elif target in catalog and m.source(catalog[target]) and sql_storage.definition(m.source(catalog[target])['id']):
   target_table=catalog[target];physical=sql_storage.definition(m.source(target_table)['id']);reverse={c['column']:code for code,c in physical['fields'].items()}
   from erp import dictionary_schema
   reverse.update({c['column_name']:'@'+c['column_name'] for c in dictionary_schema.definition(target_table)['technicalColumns']})
   target_fields=[reverse[c] for c in refs]
  else:raise ValueError('Register the FK parent first: '+target)
  fks.append({'name':name,'fields':[codes[r['COLUMN_NAME']] for r in parts],'targetTable':target_table,'targetFields':target_fields,'onUpdate':parts[0]['UPDATE_RULE'],'onDelete':parts[0]['DELETE_RULE']})
 indexes={}
 for r in actual['indexes']:
  if r['INDEX_NAME']=='PRIMARY':continue
  indexes.setdefault(r['INDEX_NAME'],{'name':r['INDEX_NAME'],'unique':not r['NON_UNIQUE'],'fields':[]})['fields'].append({'field':codes[r['COLUMN_NAME']],'prefix':r['SUB_PART']})
 description=next((c for c in ['title','description','name','label'] if c in codes),primary[0]);spec={'version':1,'storage':'native','adoptedSqlName':sql_name,'role':role,'engine':actual['ENGINE'],'charset':actual['TABLE_COLLATION'].split('_')[0],'collation':actual['TABLE_COLLATION'],'primaryKey':[codes[c] for c in primary],'descriptionField':codes[description],'foreignKeys':fks,'indexes':list(indexes.values()),'checks':[{'name':r['CONSTRAINT_NAME'],'expression':r['CHECK_CLAUSE']} for r in actual['checks']],'access':{'read':'studio' if role=='application' else 'protected','write':'studio' if role=='application' else 'protected'},'allowCreate':role=='application','allowDelete':role=='application','editor':table_id+'MASTER','hooks':{'metadataEpoch':any('metadata_epoch' in t['ACTION_STATEMENT'] for t in actual['triggers'])}}
 header={'key_text':table_id,'strings':['']*41,'numbers':['0']*63};header['strings'][0]=table_id;header['strings'][1]=caption or title(sql_name);header['strings'][3]=sql_name;header['strings'][8]='';header['strings'][25]=header['strings'][1][:30]
 # Preserve ordinary AZ1002 relationship metadata as well as exact SQL constraints.
 by={f['code']:f for f in fields}
 for fk in fks:
  anchor=by[fk['fields'][-1]];s=anchor['record']['strings'];s[17:19]=[fk['targetTable'][:2],fk['targetTable'][2:]]
  for i,part in enumerate(fk['fields'][:-1]):s[20+i]=part
  for part in fk['fields']:by[part]['descriptor']['blankIsNull']=True
 return {'table':table_id,'sqlName':sql_name,'header':header,'fields':fields,'spec':spec,'physicalSchemaFingerprint':hashlib.sha256(json.dumps(actual,sort_keys=True,default=str).encode()).hexdigest()}

class Registrar:
 def __init__(self,q,tables=None):
  self.q=q;self.sources={t:m.source(t) for t in (tables or ['AZ1001','AZ1002','AZ1033','AZ1333','AZ1039','AZ1018','AZ1318'])};self.fields={t:m.records('AZ1002',prefix=t) for t in self.sources};self.added=defaultdict(int);self.changed=set();self.templates={};self.foreign_keys={}
 def put(self,table,record,replace=False):
  q=self.q;source=self.sources[table];key=record['key_text'];digest=hashlib.sha256(key.encode('latin1')).digest();stored=sql_storage.definition(source['id']);q.execute('SELECT * FROM '+m.record_sql(source['id'])+' WHERE source_id=%s AND key_hash=%s FOR UPDATE',(source['id'],digest));old=q.fetchone()
  if old and not replace:raise ValueError('Refusing to overwrite '+key)
  if not stored:raise ValueError('Metadata registration requires a native SQL table: '+table)
  if not old:self.added[table]+=1
  if stored:
   definitions={r['key_text'][6:]:r for r in self.fields[table]};physical={};changed=None
   if old:
    old=m.unpack(old);changed=set()
    for code,field in stored['fields'].items():
     b=field['binding']
     if b['kind']=='key':continue
     index=b['index'];before=old[b['kind']][index] if index<len(old[b['kind']]) else None;after=record[b['kind']][index] if index<len(record[b['kind']]) else None
     def normal(v):return str(v or ('0' if b['kind']=='numbers' else ''))
     if normal(before)!=normal(after):changed.add(code)
   for code in stored['converted']:
    if changed is not None and code not in changed:continue
    field=stored['fields'][code];binding=field['binding'];value=key[binding['start']:binding['start']+binding['length']].strip() if binding['kind']=='key' else record[binding['kind']][binding['index']] if binding['index']<len(record[binding['kind']]) else ''
    if str(value).strip()=='':value=None
    elif field['sqlType'].startswith(('bigint','int','smallint','tinyint','mediumint')):value=int(value)
    physical[field['column']]=value
   if table not in self.foreign_keys:
    grouped=defaultdict(list)
    for fk in query('SELECT CONSTRAINT_NAME,COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND REFERENCED_TABLE_NAME IS NOT NULL ORDER BY CONSTRAINT_NAME,ORDINAL_POSITION',[stored['sqlName']]):grouped[fk['CONSTRAINT_NAME']].append(fk['COLUMN_NAME'])
    self.foreign_keys[table]=list(grouped.values())
   identity={f['column'] for f in stored['fields'].values() if f['binding']['kind']=='key'}
   for parts in self.foreign_keys[table]:
    if old and not any(c in physical for c in parts):continue
    complete=physical
    if old and any(c not in physical for c in parts):
     q.execute('SELECT '+','.join(native.ident(c) for c in parts)+' FROM '+native.ident(stored['sqlName'])+' WHERE __legacy_hash=%s',[digest]);complete={**q.fetchone(),**physical}
    if any(complete.get(c) is None for c in parts):
     # Optional references may reuse an owning key (for example screenFormId).
     # MATCH SIMPLE permits the reference to be absent without erasing identity.
     # Keep valid prefixes: they may also bind the field's data source. A NULL
     # anchor is enough to omit an optional MATCH SIMPLE relationship.
     if parts[-1] not in identity:physical[parts[-1]]=None
   sql_storage.put(q,source['id'],{**record,'key_hash':digest},physical,changed=changed);self.changed.add(table);return
 def record(self,table,key):
  if table not in self.templates:
   sample=query('SELECT strings,numbers FROM '+m.record_sql(self.sources[table]['id'])+' WHERE source_id=%s LIMIT 1',(self.sources[table]['id'],))[0];self.templates[table]=(len(native.decode(sample['strings'])),len(native.decode(sample['numbers'])))
  sc,nc=self.templates[table];return {'key_text':key,'strings':['']*sc,'numbers':['0']*nc}
 def finish(self):
  transitions=[]
  for table in sorted(self.changed):
   s=self.sources[table];count=self.added[table]
   if sql_storage.definition(s['id']):
    self.q.execute('SELECT revision,row_count FROM sources WHERE id=%s',[s['id']]);live=self.q.fetchone();revision=live['revision'];row_count=live['row_count']
   else:raise ValueError('Metadata registration requires native SQL storage.')
   transitions.append({'table':table,'sourceId':s['id'],'operation':'explicit_native_metadata_registration','before':{'revision':s['revision'],'sha':s['export_sha'],'rows':s['row_count']},'after':{'revision':revision,'sha':s['export_sha'],'rows':row_count},'addedRecords':count})
  return transitions

def register(plan):
 table=plan['table'];manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text())
 collisions=[d['key_text'] for d in m.records('AZ1001') if d['strings'][3].strip().casefold()==plan['sqlName'].casefold() and d['key_text']!=table]
 if collisions:raise ValueError('SQL name is already assigned to '+', '.join(collisions))
 if m.records('AZ1001',keys=[table]):
  current=native.definition(table)
  if current and current['sqlName']==plan['sqlName']:
   if current.get('role')=='application' and current.get('allowCreate'):
    from install_create_tools import install as create_tools
    create_tools([table])
   report_path=ROOT.parent/('native-registration-'+table+'.json');report=json.loads(report_path.read_text()) if report_path.exists() else {'table':table,'sqlName':current['sqlName'],'columns':len(current['columns'])};return {**report,'alreadyRegistered':True}
  raise ValueError('Metadata table ID is already assigned')
 if query('SELECT 1 FROM sources WHERE table_id=%s',(table,)):raise ValueError('Metadata ID belongs to an existing source')
 if plan['sqlName']=='app_menu_nodes':
  # This lifecycle rule is declared metadata, not a special-case storage adapter.
  codes={f['name']:f['code'] for f in plan['fields']};spec=plan['spec'];spec.update(insertDefaults={codes['source_system']:'app',codes['local_override']:True,codes['active']:True},onWrite={codes['local_override']:True},affectsMenus=True)
  groups={'node_id':'Identity','title':'Identity','node_kind':'Identity','parent_id':'Identity','sort_order':'Identity','active':'Identity','target_menu_id':'Destination','requested_target':'Destination','browser_module':'Destination','browser_table':'Destination','browser_id':'Destination','container_module':'Destination','container_table':'Destination','container_id':'Destination','required_group':'Access','feature_id':'Access','permission_flag':'Access','disabled_reason':'Access','parameters':'Launch options'}
  for f in plan['fields']:
   d=f['descriptor'];d['browse']=f['name'] in ['node_id','title','node_kind','parent_id','active','source_system'];d['readOnly']=f['name'] in ['source_system','source_key','source_panel','source_sha','local_override'];f['record']['strings'][34]=groups.get(f['name'],'Provenance')
   if f['name']=='parameters':d['jsonType']='object'
   if f['name']=='node_kind':d['choices']=['page','group','menu','browser','frame','unavailable']
 from erp.dictionary_registration import prepare,install
 prepare(plan)
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   r=Registrar(q)
   r.put('AZ1001',plan['header'])
   for f in plan['fields']:r.put('AZ1002',f['record'])
   screen=table+'MASTER'
   if plan['spec']['role']=='application':
    screen=table+'MASTER';content=r.record('AZ1033',screen);content['strings'][0]=screen;content['strings'][1]=plan['header']['strings'][1];r.put('AZ1033',content)
    container=r.record('AZ1039',screen);container['strings'][0]=screen;container['strings'][1]=content['strings'][1];container['strings'][15]='MASTER';r.put('AZ1039',container)
    browser=r.record('AZ1018',screen);browser['strings'][0]=screen;browser['strings'][1]=content['strings'][1];browser['strings'][22]='Z';r.put('AZ1018',browser)
    for i,f in enumerate(plan['fields'],1):
     key=screen+str(i*1000).zfill(6);control=r.record('AZ1333',key);s,n=control['strings'],control['numbers'];s[0]=key;s[1]=f['record']['strings'][1];s[2:5]=[table[:2],table[2:],f['code']];s[8]=s[1];s[30]=f['record']['strings'][29];n[1]=str((i-1)%2);n[2]=str((i-1)//2);n[3]='34';n[52]='1';r.put('AZ1333',control)
    for i,f in enumerate([f for f in plan['fields'] if f['descriptor']['browse']],1):
     key=screen+str(i*1000).zfill(6);column=r.record('AZ1318',key);s=column['strings'];s[0]=key;s[1]=f['record']['strings'][1];s[2:5]=[table[:2],table[2:],f['code']];s[8]=s[1];r.put('AZ1318',column)
   install(q,plan)
   transitions=r.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 manifest['tables'].extend(transitions);manifest_path.write_text(json.dumps(manifest,indent=2))
 from erp.dictionary_schema import invalidate
 invalidate();sql_storage.invalidate();native.invalidate()
 if plan['spec']['role']=='application' and plan['spec'].get('allowCreate'):
  from install_create_tools import install as create_tools
  create_tools([table])
 report={'table':table,'sqlName':plan['sqlName'],'explicitlyDefined':True,'interpretedFromData':False,'columns':len(plan['fields']),'dictionaryExtensions':[],'schemaAuthority':'standard dictionary plus relational SQL attributes','sourceTransitions':transitions,'screen':screen,'spec':plan['spec'],'fields':[{'code':f['code'],'name':f['name']} for f in plan['fields']]};(ROOT.parent/('native-registration-'+table+'.json')).write_text(json.dumps(report,indent=2));return report

def main():
 parser=argparse.ArgumentParser();parser.add_argument('--table-id',required=True);parser.add_argument('--sql-table',required=True);parser.add_argument('--title');parser.add_argument('--role',choices=['application','platform'],default='application');parser.add_argument('--apply',action='store_true');args=parser.parse_args();plan=snapshot(args.table_id,args.sql_table,args.title,args.role)
 path=ROOT.parent/('native-adoption-plan-'+args.table_id+'.json')
 if args.apply and path.exists():
  reviewed=json.loads(path.read_text())
  if reviewed['physicalSchemaFingerprint']!=plan['physicalSchemaFingerprint']:raise ValueError('Live schema changed. Inspect and review a fresh plan before adoption.')
  plan=reviewed
 if not args.apply:path.write_text(json.dumps(plan,indent=2))
 if args.apply:result=register(plan);print(json.dumps({k:v for k,v in result.items() if k not in ['spec','fields','sourceTransitions']},indent=2))
 else:print('Inspection only: '+str(path)+'; review before using --apply.')
if __name__=='__main__':main()
