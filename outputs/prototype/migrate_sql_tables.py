"""Resumable view-to-table conversion. Originals remain as rollback snapshots.

Use --plan, then --apply. --verify checks the live physical storage. The SQL
dictionary supplies field names/semantics; existing converted identities and
constraints are retained. Publication is one RENAME TABLE statement.
"""
import argparse,collections,hashlib,json,re,time,subprocess
import pymysql
from pathlib import Path
from erp import metadata as m,sql_storage as storage
from erp.db import query,connect,ROOT
from migrate_c5 import columns,expression

OUT=ROOT.parent/'sql-table-migration.json'
MARKER=ROOT.parents[1]/'work/sql-table-migration.lock'
I=storage.ident
def dumps(value):return json.dumps(value,default=str)
def journal():
 from erp.dictionary_schema import available
 if available() and not query("SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sql_table_migrations'"):
  raise ValueError('Migration history is archived. This retired bootstrap cannot recreate staging tables in the native database.')
 with connect() as db,db.cursor() as q:
  q.execute('''CREATE TABLE IF NOT EXISTS sql_table_migrations (
   source_id SMALLINT UNSIGNED PRIMARY KEY,table_id VARCHAR(6) NOT NULL,
   sql_name VARCHAR(64) NOT NULL UNIQUE,stage_name VARCHAR(64) NOT NULL,
   prior_name VARCHAR(64) NOT NULL,phase VARCHAR(16) NOT NULL,
   descriptor JSON NOT NULL,original_view LONGTEXT NOT NULL,
   original_backing VARCHAR(64),verified_rows BIGINT NOT NULL DEFAULT 0,
   updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
  ) ENGINE=InnoDB''')
def type_for(field,profile,existing):
 if existing:return existing.lower(),None
 dtype=field['strings'][16].strip().upper();code=field['key_text'][6:]
 numeric=code.startswith('N') or dtype in ['BOOLEAN','INT','INTEGER','NUMBER','DECIMAL','FLOAT','DOUBLE']
 if numeric and not profile.get('bad'):
  if dtype=='BOOLEAN' and not profile.get('notbool'):return 'tinyint(1)',None
  if dtype in ['INT','INTEGER','BOOLEAN'] and not profile.get('fraction') and (profile.get('width') or 0)<19:return 'bigint',None
  if (profile.get('integerWidth') or 0)<=35 and (profile.get('scale') or 0)<=30:return 'decimal(65,30)',None
 width=max(profile.get('width') or 0,int(float(field['numbers'][2] or 0)),1)
 typ='varchar('+str(width)+')' if width<=512 else 'text' if width<=16383 else 'longtext'
 return typ,('Existing numeric values require lossless text storage' if numeric else None)

def plan():
 journal()
 if query("SELECT 1 FROM sql_table_migrations WHERE phase='published' LIMIT 1"):
  result={'status':'already_published','message':'Existing publication journal retained; use --verify for live checks.','tables':query("SELECT COUNT(*) n FROM sql_table_migrations WHERE phase='published'")[0]['n']}
  print(dumps(result),flush=True);return result
 views=query('SELECT TABLE_NAME,VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE()')
 headers={r['strings'][3].strip():r for r in m.records('AZ1001')};fields=collections.defaultdict(list)
 for f in m.records('AZ1002'):
  if re.fullmatch(r'[ACN]\d{3}',f['key_text'][6:]):fields[f['key_text'][:6]].append(f)
 # Some SQL-backed metadata definitions had never had their projection applied.
 # Include them too, so the runtime has no remaining operational array store.
 from erp.migration_policy import retired_kind,TRANSIENT_OBJECTS
 existing={r['TABLE_NAME'] for r in query('SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')}
 for name,header in headers.items():
  table=header['key_text']
  if name in existing or not re.fullmatch(r'[A-Za-z_][A-Za-z0-9_]{0,63}',name) or retired_kind(header) or table in TRANSIENT_OBJECTS or not fields[table]:continue
  source=m.source(table)
  if not source:continue
  names,_=columns(fields[table]);selects=['r.key_text AS _legacy_key','HEX(r.key_bytes) AS _legacy_key_hex']
  selects.extend(expression(f)+' AS '+I(names[f['key_text'][6:]]) for f in fields[table])
  resolved="(SELECT b.source_id,b.key_text,b.key_bytes,IF(JSON_TYPE(b.strings)='ARRAY',b.strings,i.strings) strings,IF(JSON_TYPE(b.numbers)='ARRAY',b.numbers,i.numbers) numbers FROM legacy_records b LEFT JOIN interpreted_record_arrays i ON i.source_id=b.source_id AND i.key_hash=b.key_hash AND i.raw_sha=UNHEX(SHA2(b.raw_record,256))) r"
  select='SELECT '+','.join(selects)+' FROM '+resolved+' WHERE r.source_id='+str(source['id'])
  views.append({'TABLE_NAME':name,'VIEW_DEFINITION':select,'virtualSource':source['id']})
 regs={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')};plans=[];exceptions=[]
 with connect() as db,db.cursor() as q:
  for v in views:
   name=v['TABLE_NAME'];header=headers.get(name)
   if not header:continue # Platform/alias views are not dictionary tables.
   sid_values=[str(v['virtualSource'])] if v.get('virtualSource') else re.findall(r'`source_id`\s*=\s*(\d+)',v['VIEW_DEFINITION'])
   if len(set(sid_values))!=1:raise ValueError('No unambiguous source for '+name)
   sid=int(sid_values[0]);table=header['key_text'];reg=regs.get(sid);fs=fields[table];names,_=columns(fs)
   input_sql='('+v['VIEW_DEFINITION']+') input_records' if v.get('virtualSource') else I(name)
   if v.get('virtualSource'):
    q.execute('SELECT * FROM '+input_sql+' LIMIT 0');actual={c[0]:{} for c in q.description}
   else:actual={r['COLUMN_NAME']:r for r in query('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[name])}
   converted=storage.decode(reg['column_map']) if reg else {}
   backing_columns={r['COLUMN_NAME']:r['COLUMN_TYPE'] for r in query('SELECT COLUMN_NAME,COLUMN_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[reg['backing_table']])} if reg else {}
   profiles=[];numeric=[]
   for i,f in enumerate(fs):
    code=f['key_text'][6:];column=converted.get(code,names[code]);binding=m.slot(f['key_text'],f)
    if column not in actual:
     exact=f['strings'][3].strip()
     if exact in actual:column=exact
     elif code in actual:column=code
     else:raise ValueError('Dictionary field missing from published SQL: '+f['key_text']+' / '+column)
    names[code]=column
    col=I(column);profiles.append('MAX(CHAR_LENGTH('+col+')) w'+str(i))
    if code.startswith('N') or f['strings'][16].strip().upper() in ['BOOLEAN','INT','INTEGER','NUMBER','DECIMAL','FLOAT','DOUBLE']:
     numeric.append(i);clean="TRIM("+col+")";valid=clean+" REGEXP '^[+-]?([0-9]+([.][0-9]*)?|[.][0-9]+)([Ee][+-]?[0-9]+)?$'"
     profiles.extend(["SUM("+col+" IS NOT NULL AND "+clean+"<>'' AND NOT ("+valid+')) b'+str(i),"SUM("+clean+" NOT IN ('','0','1')) o"+str(i),"SUM("+valid+" AND INSTR("+clean+",'.')>0) f"+str(i),"MAX(CHAR_LENGTH(SUBSTRING_INDEX(REPLACE(REPLACE("+clean+",'-',''),'+',''),'.',1))) i"+str(i),"MAX(IF(INSTR("+clean+",'.')>0,CHAR_LENGTH(SUBSTRING_INDEX("+clean+",'.',-1)),0)) s"+str(i)])
   q.execute('SELECT COUNT(*) n'+(','+','.join(profiles) if profiles else '')+' FROM '+input_sql);profile=q.fetchone();spec={'table':table,'source':sid,'sqlName':name,'fields':{},'converted':list(converted),'oldBacking':reg['backing_table'] if reg else None,'rows':profile['n'],'sourceRevision':query('SELECT revision FROM sources WHERE id=%s',[sid])[0]['revision'],'extraColumns':[],'virtual':bool(v.get('virtualSource'))}
   for i,f in enumerate(fs):
    code=f['key_text'][6:];column=names[code];p={'width':profile.get('w'+str(i)),'bad':profile.get('b'+str(i)),'notbool':profile.get('o'+str(i)),'fraction':profile.get('f'+str(i)),'integerWidth':profile.get('i'+str(i)),'scale':profile.get('s'+str(i))}
    typ,issue=type_for(f,p,backing_columns.get(column) if code in converted else None)
    if issue:exceptions.append({'field':f['key_text'],'reason':issue,'profile':p})
    spec['fields'][code]={'column':column,'binding':m.slot(f['key_text'],f),'sqlType':typ,'target':''.join(s.strip() for s in f['strings'][17:19]),'parts':[s.strip() for s in f['strings'][20:24] if s.strip()]}
   for c,d in actual.items():
    if c not in {'_legacy_key','_legacy_key_hex'}|set(names.values()):spec['extraColumns'].append({'column':c,'sqlType':'longtext'})
   spec['originalView']='CREATE VIEW '+I(name)+' AS '+v['VIEW_DEFINITION'];spec['stage']='_sql_full_'+str(sid);spec['prior']='_sql_prior_'+str(sid)
   plans.append(spec)
   if len(plans)%100==0:print('Profiled',len(plans),'tables',flush=True)
 by_table={p['table']:p for p in plans}
 for p in plans:
  for code,f in p['fields'].items():
   target=by_table.get(f['target']);parts=f['parts']+[code]
   if code.startswith('C') or code not in p['converted'] or not target:continue
   keys=sorted(c for c in target['fields'] if c.startswith('C'))
   if len(parts)!=len(keys) or any(c not in p['fields'] for c in parts):continue
   if any(c not in p['converted'] for c in parts):continue
   f['reverse']={'source':target['source'],'columns':[(p['fields'][c]['column'],target['fields'][k]['column']) for c,k in zip(parts,keys)],'binding':target['fields'][keys[-1]]['binding']}
 with connect() as db,db.cursor() as q:
  for p in plans:
   q.execute('INSERT INTO sql_table_migrations(source_id,table_id,sql_name,stage_name,prior_name,phase,descriptor,original_view,original_backing) VALUES(%s,%s,%s,%s,%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE descriptor=IF(phase="planned",VALUES(descriptor),descriptor)',[p['source'],p['table'],p['sqlName'],p['stage'],p['prior'],'planned',dumps(p),p['originalView'],p['oldBacking']])
 report={'status':'planned','tables':len(plans),'rows':sum(p['rows'] for p in plans),'numericStorageExceptions':exceptions,'compatibilityViews':[v['TABLE_NAME'] for v in views if v['TABLE_NAME'] not in headers],'tablesDetail':plans}
 OUT.write_text(json.dumps(report,indent=2,default=str));print(dumps({k:v for k,v in report.items() if k!='tablesDetail'}),flush=True)

def build(q,p):
 sid=p['source'];name=p['sqlName'];stage=p['stage'];q.execute('DROP TABLE IF EXISTS '+I(stage))
 input_sql='('+p['originalView'].split(' AS ',1)[1]+')' if p.get('virtual') else I(name)
 if p['oldBacking']:q.execute('CREATE TABLE '+I(stage)+' LIKE '+I(p['oldBacking']))
 else:q.execute('CREATE TABLE '+I(stage)+' (__legacy_hash BINARY(32) NOT NULL PRIMARY KEY,__legacy_key TEXT COLLATE utf8mb4_bin NOT NULL) ENGINE=InnoDB')
 q.execute('SHOW COLUMNS FROM '+I(stage));existing={r['Field']:r for r in q.fetchall()}
 defs={f['column']:f['sqlType'] for f in p['fields'].values()};defs.update({e['column']:e['sqlType'] for e in p['extraColumns']})
 defs.update(_legacy_key='text',_legacy_key_hex='text',_bdk_strings='json',_bdk_numbers='json',_bdk_converted='json',_bdk_description='varchar(512)',_bdk_interpreted='tinyint(1)')
 additions=['ADD COLUMN '+I(c)+' '+t+(' COLLATE utf8mb4_bin' if t.startswith(('varchar','char','text','longtext')) else '')+' NULL' for c,t in defs.items() if c not in existing]
 converted_names={p['fields'][c]['column'] for c in p['converted']}
 additions+=['MODIFY COLUMN '+I(c)+' '+t+(' COLLATE utf8mb4_bin' if t.startswith(('varchar','char','text','longtext')) else '')+' NULL' for c,t in defs.items() if c in existing and c not in converted_names and existing[c]['Type'].lower()!=t.lower()]
 if additions:
  try:q.execute('ALTER TABLE '+I(stage)+' '+','.join(additions))
  except pymysql.OperationalError as error:
   if error.args[0]!=1118 or p.get('wideRowCompact'):raise
   # Wide utility/configuration tables exceed InnoDB's row limit with broad
   # numeric defaults and short inline VARCHARs. Keep indexed keys unchanged;
   # use off-page text and dictionary/data precision for other values.
   dictionaries={d['key_text'][6:]:d for d in m.records('AZ1002',prefix=p['table'])};datatypes={d['key_text'].strip():d for d in m.records('AZ1028')}
   if p.get('wideRowAdjusted'):
    for code,f in p['fields'].items():
     if f['sqlType']!='text' or code in p['converted'] or code.startswith('C'):continue
     q.execute('SELECT MAX(CHAR_LENGTH('+I(f['column'])+')) width FROM '+input_sql+' v');width=max(int(q.fetchone()['width'] or 0),int(float(dictionaries[code]['numbers'][2] or 0)),1)
     if width<=10:f['sqlType']='varchar('+str(width)+')'
    p['wideRowCompact']=True;q.execute('UPDATE sql_table_migrations SET descriptor=%s WHERE source_id=%s',[dumps(p),sid]);print('Compacted short fields',p['table'],flush=True);return build(q,p)
   from erp.controls import definition as control_definition
   for code,f in p['fields'].items():
    if code in p['converted'] or code.startswith('C'):continue
    if f['sqlType'].startswith('varchar'):f['sqlType']='text'
    elif f['sqlType'].startswith('decimal'):
     col='v.'+I(f['column']);cast='CAST(CAST('+col+' AS DECIMAL(65,30)) AS CHAR)'
     q.execute('SELECT MAX(CHAR_LENGTH(REPLACE(SUBSTRING_INDEX('+cast+",'.',1),'-',''))) digits,MAX(CHAR_LENGTH(TRIM(TRAILING '0' FROM SUBSTRING_INDEX("+cast+",'.',-1)))) scale FROM "+input_sql+' v');observed=q.fetchone()
     d=dictionaries[code];ui=control_definition({},d,datatypes.get(d['strings'][2].strip(),{}));scale=max(int(observed['scale'] or 0),ui['scale'],4);digits=max(int(observed['digits'] or 0),min(ui['maxDigits'] or 18,35),8)
     f['sqlType']='decimal('+str(min(65,digits+scale))+','+str(scale)+')'
   p['wideRowAdjusted']=True;q.execute('UPDATE sql_table_migrations SET descriptor=%s WHERE source_id=%s',[dumps(p),sid]);print('Adjusted wide SQL row',p['table'],flush=True);return build(q,p)
 q.execute('ALTER TABLE '+I(stage)+' ADD KEY sql_record_key (__legacy_key(191))')
 if not p['oldBacking']:
  keys=[p['fields'][c]['column'] for c in sorted(p['fields']) if c.startswith('C')]
  if keys:q.execute('ALTER TABLE '+I(stage)+' ADD UNIQUE KEY business_key ('+','.join(map(I,keys))+')')
 view_columns=list({f['column']:None for f in p['fields'].values()})+[e['column'] for e in p['extraColumns']]+['_legacy_key','_legacy_key_hex']
 select=[]
 types={f['column']:f['sqlType'] for f in p['fields'].values()}
 for c in view_columns:
  val='v.'+I(c);typ=types.get(c,'')
  if typ.startswith(('decimal','bigint','int','smallint','tinyint','mediumint','float','double')):val="NULLIF(TRIM("+val+"),'')"
  select.append(val)
 snapshot='JSON_OBJECT('+','.join("'"+c+"',v."+I(p['fields'][c]['column']) for c in p['converted'])+')'
 columns_sql=view_columns+['__legacy_hash','__legacy_key','_bdk_strings','_bdk_numbers','_bdk_converted','_bdk_description','_bdk_interpreted']
 q.execute('INSERT INTO '+I(stage)+' ('+','.join(map(I,columns_sql))+') SELECT '+','.join(select)+",r.key_hash,r.key_text,IF(JSON_TYPE(r.strings)='ARRAY',r.strings,i.strings),IF(JSON_TYPE(r.numbers)='ARRAY',r.numbers,i.numbers),"+snapshot+",r.description,IF(JSON_TYPE(r.strings)='ARRAY',0,1) FROM "+input_sql+' v JOIN legacy_records r ON r.source_id='+str(sid)+' AND r.key_hash=UNHEX(SHA2(UNHEX(v._legacy_key_hex),256)) LEFT JOIN interpreted_record_arrays i ON i.source_id=r.source_id AND i.key_hash=r.key_hash AND i.raw_sha=UNHEX(SHA2(r.raw_record,256))')
 # Old records can predate newly declared slots. MySQL JSON_SET appends an
 # out-of-range array path instead of filling gaps, so normalize their shape
 # before compiling record serialization. Existing slots remain byte-exact.
 for kind in ['strings','numbers']:
  fs=[f for f in p['fields'].values() if f['binding']['kind']==kind]
  required=max([f['binding']['index']+1 for f in fs] or [0]);base=I('_bdk_'+kind)
  q.execute('SELECT DISTINCT JSON_LENGTH('+base+') n FROM '+I(stage))
  for length_row in q.fetchall():
   length=length_row['n']
   if length is None:
    if not required:
     q.execute('UPDATE '+I(stage)+' SET '+base+'=JSON_ARRAY() WHERE '+base+' IS NULL OR JSON_TYPE('+base+")='NULL'");continue
    raise ValueError('A record has no verified decoded layout in '+name)
   if length>=required:continue
   padded='JSON_MERGE_PRESERVE('+base+',CAST(%s AS JSON))';params=[dumps([None]*(required-length))]
   parts=[]
   for f in fs:
    if f['binding']['index']>=length:parts.extend(["'$["+str(f['binding']['index'])+"]'",'CAST('+I(f['column'])+' AS CHAR)'])
   if parts:padded='JSON_SET('+padded+','+','.join(parts)+')'
   q.execute('UPDATE '+I(stage)+' SET '+base+'='+padded+' WHERE JSON_LENGTH('+base+')=%s',params+[length])
 q.execute('SELECT COUNT(*) n FROM '+I(stage));n=q.fetchone()['n']
 if n!=p['rows']:raise ValueError('Row count mismatch building '+name+': '+str(n)+' != '+str(p['rows']))
 # Compatibility names are aliases of real columns, never another writable
 # copy. Java implementation names retain their original derived semantics.
 aliases=[]
 for e in p['extraColumns']:
  c=e['column'];match=re.fullmatch(r'legacy_([AN]\d{3})',c);expression=None
  if match and match[1] in p['fields']:expression='CAST('+I(p['fields'][match[1]]['column'])+' AS CHAR)'
  elif p['table']=='AZ1039' and c=='javaClassId':
   raw='TRIM(COALESCE('+I(p['fields']['A006']['column'])+",''))"
   expression="CASE WHEN "+raw+"='' THEN CONCAT('EDIT',__legacy_key) WHEN CHAR_LENGTH("+raw+")>10 AND UPPER(LEFT("+raw+",4))='EDIT' THEN "+raw+" ELSE CONCAT('EDIT',LEFT(__legacy_key,6),"+raw+") END"
  if expression:aliases.append('MODIFY COLUMN '+I(c)+' LONGTEXT GENERATED ALWAYS AS ('+expression+') STORED')
 if aliases:q.execute('ALTER TABLE '+I(stage)+' '+','.join(aliases))
 # Every public projected field must agree with the prior view. Numeric text is
 # compared numerically; all other values are compared byte-for-byte.
 checks=[]
 for c in view_columns:
  typ=types.get(c,'');a='s.'+I(c);b='v.'+I(c)
  if typ.startswith(('decimal','bigint','int','smallint','tinyint','mediumint','float','double')):b="CAST(NULLIF(TRIM("+b+"),'') AS DECIMAL(65,30))"
  else:a='BINARY '+a;b='BINARY '+b
  checks.append('NOT ('+a+' <=> '+b+')')
 q.execute('SELECT COUNT(*) n FROM '+I(stage)+' s JOIN '+input_sql+' v ON s.__legacy_hash=UNHEX(SHA2(UNHEX(v._legacy_key_hex),256)) WHERE '+' OR '.join(checks))
 if q.fetchone()['n']:raise ValueError('Field comparison failed for '+name)
 q.execute('UPDATE sql_table_migrations SET phase="built",verified_rows=%s WHERE source_id=%s',[n,sid])
 return n

def apply():
 journal();MARKER.write_text('SQL table migration in progress; writes temporarily paused.\n');started=time.time()
 rows=query('SELECT * FROM sql_table_migrations ORDER BY source_id')
 if not rows:raise ValueError('Run --plan first')
 # The marker remains on failure: never reopen writes into a partial migration.
 with connect() as db,db.cursor() as q:
  q.execute('SELECT GET_LOCK("erp_sql_table_migration",0) ok')
  if not q.fetchone()['ok']:raise ValueError('Another SQL migration is running')
  for index,row in enumerate(rows,1):
   p=storage.decode(row['descriptor'])
   if row['phase'] not in ['built','published']:build(q,p)
   if index%50==0:print('Built',index,'/',len(rows),flush=True)
  current=query('SELECT * FROM sql_table_migrations ORDER BY source_id');pending=[r for r in current if r['phase']!='published']
  for row in pending:
   p=storage.decode(row['descriptor']);q.execute('SELECT revision FROM sources WHERE id=%s',[row['source_id']])
   if q.fetchone()['revision']!=p['sourceRevision']:raise ValueError('Source changed since planning: '+p['table'])
  renames=[]
  for row in pending:
   q.execute('SELECT TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[row['sql_name']]);found=q.fetchone();typ=found['TABLE_TYPE'] if found else None
   if typ=='VIEW':renames.extend([I(row['sql_name'])+' TO '+I(row['prior_name']),I(row['stage_name'])+' TO '+I(row['sql_name'])])
   elif typ is None:
    p=storage.decode(row['descriptor']);q.execute('CREATE OR REPLACE VIEW '+I(row['prior_name'])+' AS '+p['originalView'].split(' AS ',1)[1]);renames.append(I(row['stage_name'])+' TO '+I(row['sql_name']))
   elif typ!='BASE TABLE':raise ValueError('Unexpected publication state')
  if renames:q.execute('RENAME TABLE '+','.join(renames))
  db.begin()
  try:
   for row in pending:
    q.execute('UPDATE c5_migration_sources SET backing_table=%s WHERE source_id=%s',[row['sql_name'],row['source_id']])
    q.execute('UPDATE sql_table_migrations SET phase="published" WHERE source_id=%s',[row['source_id']])
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 storage.invalidate()
 restore_constraints()
 install_sql_lifecycle()
 align_allocators()
 migrate_datetime_fields()
 old=json.loads(OUT.read_text());result=verify(snapshot=old.get('status')!='verified');result['elapsedSeconds']=round(time.time()-started,2)
 old.update(result);old['tablesDetail']=[storage.decode(r['descriptor']) for r in query('SELECT descriptor FROM sql_table_migrations ORDER BY source_id')];OUT.write_text(json.dumps(old,indent=2,default=str))
 if result['failures']:raise ValueError('Verification failed; writes remain paused')
 MARKER.unlink(missing_ok=True);print(dumps(result),flush=True)

def restore_constraints():
 rows=query('SELECT * FROM sql_table_migrations WHERE phase="published"');by_old={r['original_backing']:r['sql_name'] for r in rows if r['original_backing']}
 with connect() as db,db.cursor() as q:
  for row in rows:
   old=row['original_backing']
   if not old:continue
   foreign=query('SELECT k.CONSTRAINT_NAME,k.COLUMN_NAME,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME,k.ORDINAL_POSITION,r.DELETE_RULE,r.UPDATE_RULE FROM information_schema.KEY_COLUMN_USAGE k JOIN information_schema.REFERENTIAL_CONSTRAINTS r ON r.CONSTRAINT_SCHEMA=k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME=k.CONSTRAINT_NAME AND r.TABLE_NAME=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() AND k.TABLE_NAME=%s AND k.REFERENCED_TABLE_NAME IS NOT NULL ORDER BY k.CONSTRAINT_NAME,k.ORDINAL_POSITION',[old])
   groups=collections.defaultdict(list)
   for f in foreign:groups[f['CONSTRAINT_NAME']].append(f)
   for name,parts in groups.items():
    newname='sqfk_'+str(row['source_id'])+'_'+hashlib.sha256(name.encode()).hexdigest()[:12]
    if query('SELECT 1 FROM information_schema.TABLE_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME=%s AND CONSTRAINT_NAME=%s',[row['sql_name'],newname]):continue
    target=by_old.get(parts[0]['REFERENCED_TABLE_NAME'],parts[0]['REFERENCED_TABLE_NAME'])
    q.execute('ALTER TABLE '+I(row['sql_name'])+' ADD CONSTRAINT '+I(newname)+' FOREIGN KEY ('+','.join(I(f['COLUMN_NAME']) for f in parts)+') REFERENCES '+I(target)+' ('+','.join(I(f['REFERENCED_COLUMN_NAME']) for f in parts)+') ON DELETE '+parts[0]['DELETE_RULE']+' ON UPDATE '+parts[0]['UPDATE_RULE'])
  # Native application/platform tables may also point at the former key-only
  # backing tables. Repoint those constraints while retaining their names and
  # update/delete rules, so native schema verification sees the same relation.
  external=query('SELECT k.TABLE_NAME,k.CONSTRAINT_NAME,k.COLUMN_NAME,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME,k.ORDINAL_POSITION,r.DELETE_RULE,r.UPDATE_RULE FROM information_schema.KEY_COLUMN_USAGE k JOIN information_schema.REFERENTIAL_CONSTRAINTS r ON r.CONSTRAINT_SCHEMA=k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME=k.CONSTRAINT_NAME AND r.TABLE_NAME=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() AND k.REFERENCED_TABLE_NAME IS NOT NULL ORDER BY k.TABLE_NAME,k.CONSTRAINT_NAME,k.ORDINAL_POSITION')
  groups=collections.defaultdict(list)
  for f in external:
   if f['REFERENCED_TABLE_NAME'] not in by_old or f['TABLE_NAME'] in by_old or f['TABLE_NAME'].startswith(('c5_','_sql_')):continue
   groups[(f['TABLE_NAME'],f['CONSTRAINT_NAME'])].append(f)
  backup=ROOT.parent/'sql-external-foreign-keys-before.json'
  if groups and not backup.exists():backup.write_text(json.dumps(list(groups.values()),indent=2,default=str))
  if backup.exists():
   for parts in json.loads(backup.read_text()):groups.setdefault((parts[0]['TABLE_NAME'],parts[0]['CONSTRAINT_NAME']),parts)
  for (table,name),parts in groups.items():
   target=by_old[parts[0]['REFERENCED_TABLE_NAME']]
   q.execute('SELECT REFERENCED_TABLE_NAME FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE() AND TABLE_NAME=%s AND CONSTRAINT_NAME=%s',[table,name]);current=q.fetchone()
   if current and current['REFERENCED_TABLE_NAME']==target:continue
   if current:
    if current['REFERENCED_TABLE_NAME']!=parts[0]['REFERENCED_TABLE_NAME']:raise ValueError('External foreign key changed: '+table+'.'+name)
    q.execute('ALTER TABLE '+I(table)+' DROP FOREIGN KEY '+I(name))
   q.execute('ALTER TABLE '+I(table)+' ADD CONSTRAINT '+I(name)+' FOREIGN KEY ('+','.join(I(f['COLUMN_NAME']) for f in parts)+') REFERENCES '+I(target)+' ('+','.join(I(f['REFERENCED_COLUMN_NAME']) for f in parts)+') ON DELETE '+parts[0]['DELETE_RULE']+' ON UPDATE '+parts[0]['UPDATE_RULE'])
  # MySQL may rename an automatically managed supporting index when a foreign
  # key is recreated. Preserve the index names declared in native metadata.
  from erp import native
  catalog={r['strings'][3].strip():r['key_text'] for r in m.records('AZ1001')}
  for table in {table for table,_ in groups}:
   spec=native.definition(catalog[table]) if table in catalog else None
   if not spec:continue
   actual=collections.defaultdict(list)
   for index in query('SHOW INDEX FROM '+I(table)):actual[index['Key_name']].append(index)
   columns=native.by_code(spec)
   for wanted in spec.get('indexes',[]):
    if wanted['name'] in actual:continue
    shape=[(columns[f['field']]['name'],f.get('prefix')) if isinstance(f,dict) else (columns[f]['name'],None) for f in wanted['fields']]
    candidates=[name for name,parts in actual.items() if name!='PRIMARY' and bool(parts[0]['Non_unique'])==(not wanted['unique']) and [(f['Column_name'],f['Sub_part']) for f in sorted(parts,key=lambda r:r['Seq_in_index'])]==shape]
    if len(candidates)!=1:raise ValueError('Cannot restore native supporting index '+table+'.'+wanted['name'])
    old=candidates[0];q.execute('ALTER TABLE '+I(table)+' RENAME INDEX '+I(old)+' TO '+I(wanted['name']));actual[wanted['name']]=actual.pop(old)

def install_sql_lifecycle(only_sources=None):
 """Ordinary SQL INSERTs need no BDK payload; direct SQL edits invalidate caches."""
 regs={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')}
 source_rows={r['id']:r for r in query('SELECT id,metadata_file,table_id FROM sources')}
 with connect() as db,db.cursor() as q:
  statements=[];completed=[]
  def flush():
   if not completed:return
   if statements:
    # Same privileged bootstrap used by native_schema_tool.py. Keep binary-log
    # protections and application account privileges unchanged.
    result=subprocess.run(['docker','exec','-i','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot bdk'],input='DELIMITER $$\n'+'$$\n'.join(statements)+'$$\n',text=True,capture_output=True)
    if result.returncode:raise ValueError('SQL lifecycle bootstrap failed: '+result.stderr)
   for p in completed:
    p['sqlLifecycleInstalled']=True;q.execute('UPDATE sql_table_migrations SET descriptor=%s WHERE source_id=%s',[dumps(p),p['source']])
   statements.clear();completed.clear()
  for index,row in enumerate(query('SELECT * FROM sql_table_migrations WHERE phase="published" ORDER BY source_id'),1):
   p=storage.decode(row['descriptor']);sid=p['source'];name=p['sqlName']
   if only_sources is not None and sid not in only_sources:continue
   if p.get('sqlLifecycleInstalled'):continue
   q.execute('ALTER TABLE '+I(name)+" MODIFY __legacy_hash BINARY(32) NOT NULL DEFAULT (RANDOM_BYTES(32)),MODIFY __legacy_key TEXT COLLATE utf8mb4_bin NOT NULL DEFAULT (''),MODIFY _bdk_strings JSON DEFAULT (JSON_ARRAY()),MODIFY _bdk_numbers JSON DEFAULT (JSON_ARRAY()),MODIFY _bdk_converted JSON DEFAULT (JSON_OBJECT()),MODIFY _bdk_interpreted TINYINT(1) DEFAULT 0")
   q.execute('SELECT TRIGGER_NAME FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE() AND EVENT_OBJECT_TABLE=%s',[name]);existing={r['TRIGGER_NAME'] for r in q.fetchall()}
   reg=regs.get(sid);auto=reg and reg['auto_increment_key'];p['nativeAutoKey']=bool(auto);key=storage.key_expression(p,'NEW',derive=True);guard=''
   keys=[f for c,f in p['fields'].items() if c.startswith('C')]
   if auto:
    owner=I(p['fields'][reg['owner_field']]['column']);guard=' AND NEW.'+owner+'<>0'
   elif keys:
    missing=' OR '.join('NEW.'+I(f['column'])+" IS NULL OR TRIM(CAST(NEW."+I(f['column'])+" AS CHAR))=''" for f in keys)
    guard="; IF NEW.__legacy_key='' AND ("+missing+") THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='A complete record key is required'; END IF"
   body="BEGIN "+(guard.lstrip('; ')+'; ' if not auto and guard else '')+"IF NEW.__legacy_key=''"+(guard if auto else '')+' THEN SET NEW.__legacy_key='+key+"; IF NEW.__legacy_key IS NOT NULL AND NEW.__legacy_key<>'' THEN SET NEW.__legacy_hash=UNHEX(SHA2(CONVERT(NEW.__legacy_key USING latin1),256)); END IF; END IF; IF NEW.__legacy_key IS NULL THEN SET NEW.__legacy_key=''; END IF; IF NEW.__legacy_key<>'' AND NEW._legacy_key IS NULL THEN SET NEW._legacy_key=NEW.__legacy_key; SET NEW._legacy_key_hex=HEX(CONVERT(NEW.__legacy_key USING latin1)); END IF; END"
   trigger='sqlsr_'+str(sid)+'_bi'
   if trigger not in existing:statements.append('CREATE TRIGGER '+I(trigger)+' BEFORE INSERT ON '+I(name)+' FOR EACH ROW '+body)
   metadata=bool(source_rows[sid]['metadata_file'] or p['table'] in m.RUNTIME_METADATA_TABLES)
   for action,delta in [('INSERT',1),('UPDATE',0),('DELETE',-1)]:
    trigger='sqlsr_'+str(sid)+'_'+action[0].lower()
    if trigger in existing:continue
    body='BEGIN UPDATE sources SET revision=revision+1,row_count=row_count+('+str(delta)+') WHERE id='+str(sid)+'; UPDATE c5_migration_sources SET source_revision=source_revision+1,row_count=row_count+('+str(delta)+') WHERE source_id='+str(sid)+'; '+('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1; ' if metadata else '')+'END'
    statements.append('CREATE TRIGGER '+I(trigger)+' AFTER '+action+' ON '+I(name)+' FOR EACH ROW '+body)
   completed.append(p)
   if len(completed)>=50:flush()
   if index%100==0:print('Installed SQL lifecycle',index,flush=True)
  flush()
  q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 storage.invalidate()

def align_allocators():
 """New SQL IDs must not collide with preserved numeric record spellings."""
 with connect() as db,db.cursor() as q:
  for row in query('SELECT j.source_id,j.sql_name,j.descriptor,c.identity_column FROM sql_table_migrations j JOIN c5_migration_sources c ON c.source_id=j.source_id WHERE j.phase="published" AND c.auto_increment_key=1'):
   p=storage.decode(row['descriptor'])
   if p.get('allocatorAligned'):continue
   name=I(row['sql_name']);column=I(row['identity_column'])
   q.execute('SELECT MAX('+column+') modern,MAX(CASE WHEN TRIM(__legacy_key) REGEXP \'^[0-9]+$\' THEN CAST(TRIM(__legacy_key) AS DECIMAL(65,0)) ELSE NULL END) original FROM '+name);maximum=q.fetchone();floor=max(int(maximum['modern'] or 0),int(maximum['original'] or 0))+1
   if floor>18446744073709551615:raise ValueError('Record identity range exhausted: '+row['sql_name'])
   q.execute('SELECT AUTO_INCREMENT n FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[row['sql_name']]);current=int(q.fetchone()['n'] or 1)
   if floor>current:q.execute('ALTER TABLE '+name+' AUTO_INCREMENT='+str(floor))
   p['allocatorAligned']=True;p['allocatorFloor']=max(floor,current);q.execute('UPDATE sql_table_migrations SET descriptor=%s WHERE source_id=%s',[dumps(p),row['source_id']])
 storage.invalidate()

def migrate_datetime_fields():
 """J2 writes ISO timestamps; use native datetime where its encoding is known.

Unverified fractional BDK timestamps stay lossless text instead of guessing a
timezone/fraction convention. Their scalar serialization remains unchanged.
"""
 plans={r['table_id']:storage.decode(r['descriptor']) for r in query('SELECT table_id,descriptor FROM sql_table_migrations WHERE phase="published"')};changed=0;preserved=[]
 fields=[d for d in m.records('AZ1002') if d['key_text'][:6] in plans and d['key_text'][6] in 'AN' and d['strings'][16].strip()=='DATETIME']
 with connect() as db,db.cursor() as q:
  def alter_temporal(p,statement):
   try:q.execute(statement)
   except pymysql.OperationalError as error:
    if error.args[0]!=1118:raise
    booleans=[f for c,f in p['fields'].items() if f['sqlType']=='tinyint(1)' and c not in p['converted'] and not c.startswith('C')]
    if not booleans:
     if 'MODIFY COLUMN' in statement and 'DATETIME(6)' in statement:
      q.execute(statement.replace('DATETIME(6)','DATETIME(0)'));return
     raise
    # BIT(1) packs exact 0/1 flags without changing their meaning. This leaves
    # space for native microsecond timestamps in unusually wide utility tables.
    q.execute('ALTER TABLE '+I(p['sqlName'])+' '+','.join('MODIFY COLUMN '+I(f['column'])+' BIT(1) NULL' for f in booleans))
    for f in booleans:f['sqlType']='bit(1)'
    p['wideBooleanPacked']=True;q.execute('UPDATE sql_table_migrations SET descriptor=%s WHERE source_id=%s',[dumps(p),p['source']])
    try:q.execute(statement)
    except pymysql.OperationalError as final_error:
     if final_error.args[0]!=1118 or 'MODIFY COLUMN' not in statement or 'DATETIME(6)' not in statement:raise
     q.execute(statement.replace('DATETIME(6)','DATETIME(0)'))
  for d in fields:
   table=d['key_text'][:6];code=d['key_text'][6:];p=plans[table];f=p['fields'].get(code)
   if not f or code in p['converted'] or f.get('temporalReviewed'):continue
   name=I(p['sqlName']);column=I(f['column']);q.execute('SELECT DISTINCT '+column+' value FROM '+name+' WHERE '+column+' IS NOT NULL');values=q.fetchall();converted=[];unknown=0
   for row in values:
    try:converted.append((row['value'],storage.temporal_value(row['value'])))
    except ValueError:unknown+=1
   if unknown:
    old=f['sqlType'];alter_temporal(p,'ALTER TABLE '+name+' MODIFY COLUMN '+column+' LONGTEXT COLLATE utf8mb4_bin NULL');f['sqlType']='longtext';f['preserveNumericEncoding']=old.startswith(('decimal','bigint','int','float','double'));f['temporalEncoding']='unverified_legacy_preserved';preserved.append(d['key_text'])
   else:
    shadow='_sql_dt_'+code;q.execute('SELECT DATA_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[p['sqlName'],f['column']]);actual=q.fetchone()
    if actual['DATA_TYPE']!='datetime':
     if not any(value is not None for _,value in converted):
      q.execute('UPDATE '+name+' SET '+column+'=NULL WHERE '+column+' IS NOT NULL');alter_temporal(p,'ALTER TABLE '+name+' MODIFY COLUMN '+column+' DATETIME(6) NULL')
     else:
      if not query('SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[p['sqlName'],shadow]):alter_temporal(p,'ALTER TABLE '+name+' ADD COLUMN '+I(shadow)+' DATETIME(6) NULL')
      for original,value in converted:
       if value is not None:q.execute('UPDATE '+name+' SET '+I(shadow)+'=%s WHERE '+column+' <=> %s AND NOT ('+I(shadow)+' <=> %s)',[value,original,value])
      q.execute('ALTER TABLE '+name+' DROP COLUMN '+column+', CHANGE COLUMN '+I(shadow)+' '+column+' DATETIME(6) NULL')
    q.execute('SELECT COLUMN_TYPE,DATETIME_PRECISION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND COLUMN_NAME=%s',[p['sqlName'],f['column']]);actual=q.fetchone();f['sqlType']=actual['COLUMN_TYPE'];f['codec']={'kind':'datetime','precision':actual['DATETIME_PRECISION']};changed+=1
   f['temporalReviewed']=True;q.execute('UPDATE sql_table_migrations SET descriptor=%s WHERE source_id=%s',[dumps(p),p['source']])
   if (changed+len(preserved))%100==0:print('Reviewed timestamp columns',changed+len(preserved),flush=True)
  for p in plans.values():
   if not p.get('wideBooleanPacked'):continue
   flags=[f for f in p['fields'].values() if f['sqlType']=='bit(1)']
   if flags:
    try:q.execute('ALTER TABLE '+I(p['sqlName'])+' '+','.join('MODIFY COLUMN '+I(f['column'])+' TINYINT(1) NULL' for f in flags))
    except pymysql.OperationalError as error:
     if error.args[0]!=1118:raise
    else:
     for f in flags:f['sqlType']='tinyint(1)'
     p['wideBooleanPacked']=False;q.execute('UPDATE sql_table_migrations SET descriptor=%s WHERE source_id=%s',[dumps(p),p['source']])
  q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
 storage.invalidate();print(dumps({'nativeDatetimeColumns':changed,'preservedCustomTimestampColumns':preserved}),flush=True)

def verify(snapshot=False):
 storage.invalidate();failures=[];count=0;rows=0
 for sid,p in storage.catalog().items():
  typ=query('SELECT TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[p['sqlName']])
  if not typ or typ[0]['TABLE_TYPE']!='BASE TABLE':failures.append({'table':p['table'],'reason':'Not a base table'});continue
  n=query('SELECT COUNT(*) n FROM '+I(p['sqlName']))[0]['n'];count+=1;rows+=n
  if n!=query('SELECT row_count FROM sources WHERE id=%s',[sid])[0]['row_count']:failures.append({'table':p['table'],'reason':'Source row count differs'})
  # Lossless serialization comparison is against the immutable cutover snapshot.
  result=query('SELECT COUNT(*) n FROM '+storage.source_sql(sid,'s')+' JOIN '+I(p['sqlName'])+' t ON t.__legacy_hash=s.key_hash WHERE NOT (s.strings <=> t._bdk_strings) OR NOT (s.numbers <=> t._bdk_numbers)')[0]['n'] if snapshot else 0
  if result:failures.append({'table':p['table'],'reason':'Record serialization differs from snapshot','rows':result})
 return {'status':'verified' if not failures else 'verification_failed','tables':count,'rows':rows,'failures':failures,'rollback':'Original view definitions, _sql_prior_* views, original backing tables and immutable legacy_records retained.'}

if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('--plan',action='store_true');parser.add_argument('--apply',action='store_true');parser.add_argument('--verify',action='store_true');a=parser.parse_args()
 if a.plan:plan()
 elif a.apply:apply()
 elif a.verify:print(dumps(verify()))
 else:parser.error('Choose --plan, --apply or --verify')
