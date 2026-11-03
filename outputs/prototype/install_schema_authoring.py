"""Metadata-only Table/Field editor organization and registered schema inference calls."""
import json
from erp import metadata as m,dictionary_schema as ds,native,sql_storage,frames
from erp.db import connect,query
from erp.interpretation import field_record
from erp import schema_defaults
from register_native import Registrar
TABLE_EXTENSIONS=[('A090','sqlCharacterSet','SQL character set',32),('A091','sqlCollation','SQL collation',64)]
EXTENSIONS=[('N034','sqlTypeOverride','Explicit SQL type'),('N035','sqlRequired','SQL required'),('N036','deriveSqlDefault','Infer SQL default')]
CLASSES={
 'SCHEMA:FIELD_DEFAULTS':('backend_methods.schema_authoring.SchemaAuthoring','fieldDefaults'),
 'SCHEMA:FIELD_TYPE_OVERRIDE':('backend_methods.schema_authoring.SchemaAuthoring','fieldTypeOverride'),
 'SCHEMA:FIELD_VALIDATE':('backend_methods.schema_authoring.SchemaAuthoring','validateField'),
 'SCHEMA:TABLE_DEFAULTS':('backend_methods.schema_authoring.SchemaAuthoring','tableDefaults'),
 'SCHEMA:TABLE_VALIDATE':('backend_methods.schema_authoring.SchemaAuthoring','validateTable'),
 'DATA_MAINTENANCE:GENERATE_INTERFACE':('backend_methods.data_maintenance.dataMaintenance','generateTableInterface')}
GROUPS={
 'AZ1001':{
  'SDEFIN':('Definition',['A001','A003','N027','N052','N002','A019','A090','A091']),
  'SBEHAV':('Behavior',['A009','A017','A030','N035','N036','N038','N039','N042','N057']),
  'SSTYLE':('Appearance',['A018','A025','A026','A034','A035','N006','N007'])},
 'AZ1002':{
  'SDEFIN':('Definition',['A001','A002','A003','A016','N002','N005','A012','N034','N035','N036','N003','N004','N014']),
  'SBEHAV':('Relationships & behavior',['A017','A018','A015','A020','A021','A022','A023','N008','N009','N011','N012','N017','N027','A047']),
  'SSTYLE':('Appearance',['A006','A007','A009','A010','A025','A026','A028','A029','A031','A032','A034','A035','A037','A039','A041','A042','A043','A044','A046','A048','A050','A051','A052','A053','A054','A055','N016','N019','N022','N023','N025'])}}
HELP={
 'sqlName':'SQL identifier. New descriptions suggest camelCase names. Save metadata first; Update schema never silently renames an existing table or column.',
 'tableDesc':'Required table title. For a new table this suggests a SQL name; you can replace it before saving.',
 'fieldDesc':'Required field title. For a new field this suggests a SQL name. Labels may be customized separately on Appearance.',
 'sqlCharacterSet':'Native SQL character set. New tables default to utf8mb4. To reproduce a reference schema, use its character set; changing an existing table profile needs a migration.',
 'sqlCollation':'Comparison and sort rules for SQL text columns. Inferred from the character set unless explicitly supplied. Match the source collation when reproducing an old schema.',
 'fieldTypeId':'Semantic BDK field type. Supplies SQL type unless Explicit SQL type is on. C0 is text; N2 is a quantity; CT is long text stored as TEXT.',
 'sQLDataType':'Effective SQL base type. Inferred from Field type by default. Editing this to a different value enables Explicit SQL type. CT must remain TEXT for Java compatibility.',
 'maximumLength':'Character width. For DECIMAL/NUMBER, SQL precision is this value plus one, matching DbFixFields. TEXT has no character-width declaration.',
 'dataPrecision':'Digits after the decimal point. A length of 9 and precision of 2 creates DECIMAL(10,2).',
 'defaultValue':'Screen default and, when Infer SQL default is on, the source for a typed SQL default. Blank text defaults to an empty string; blank numbers to zero. call(...) remains screen logic and is never executed as SQL.',
 'sqlTypeOverride':'Leave off to keep SQL type inferred from Field type. Enable for a deliberate base-type override. Changing field type will preserve an explicit override.',
 'sqlRequired':'NOT NULL in native SQL. Key fields are always required. Changing an existing column to required may need a backfill and is reported rather than forced.',
 'deriveSqlDefault':'Use the typed Default value to infer the SQL column default. Existing imported SQL defaults are preserved with this off. TEXT has no literal SQL default.',
 'beginSubstring':'Legacy Java key position, starting at 1. A new key infers its position from the widths of previous saved C key fields. Preserve intentional legacy positions.',
 'fieldLength':'Java key width. A new C key defaults this from Maximum length. Keep key widths aligned unless you deliberately need a different legacy representation.',
 'keySegments':'Inferred from saved C000/C001/etc. fields when Update schema succeeds. This is a logical key count, not a count of lookup components.',
 'keyLength':'Inferred total key width, refreshed by Update schema. Existing native key changes require explicit review.',
 'isJava':'Includes this metadata in Java generation/DbFixFields. New definitions default on. The web app stores native SQL independently of this flag.',
 'schemaNote':'Java generation uses the exact value BEY 3104 to add compareAndComplainWhenChanged in a bean setter. This property can change generated behavior.',
 'isLogChanges':'Java field change logging. The table must also enable its change log. This does not alter the physical SQL column.',
 'isEnableChangeLog':'Java table-level change logging switch. Field-level Is log changes selects which fields are recorded.',
 'lastKey':'Operational sequence state used by Java. Shown readonly here; it is not a schema requirement.',
 'maskSeparationCharacter':'BDK Java key separation character. Keep established legacy separators; it is independent of native SQL column types.'}
READONLY={'A000','A040','A062','N060','N061','N062','N030','N031','N033'}

def install():
 # Extend the ordinary AZ1002 dictionary first, then reconcile its own native columns.
 with connect() as db,db.cursor() as q:
  db.begin();reg=Registrar(q,['AZ1002'])
  for code,name,title in EXTENSIONS:
   old=m.records('AZ1002',keys=['AZ1002'+code])
   if old and old[0]['strings'][3].strip()!=name:raise ValueError('Occupied dictionary field: AZ1002'+code)
   if not old:
    row=field_record('AZ1002',code,name,title,1,'BOOLEAN',flag=False);row['strings'][2]='B0';reg.put('AZ1002',row)
  for code,name,title,width in TABLE_EXTENSIONS:
   old=m.records('AZ1002',keys=['AZ1001'+code])
   if old and old[0]['strings'][3].strip()!=name:raise ValueError('Occupied dictionary field: AZ1001'+code)
   if not old:
    row=field_record('AZ1001',code,name,title,width,'VARCHAR',flag=False);row['strings'][2]='C0';reg.put('AZ1002',row)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 ds.invalidate();sql_storage.refresh();m.CACHE.clear();plan=ds.plan('AZ1002')
 if plan['blocked']:raise ValueError(str(plan['blocked']))
 with connect() as db,db.cursor() as q:
  for statement in plan['steps']:q.execute(statement)
 ds.invalidate();sql_storage.refresh();m.CACHE.clear();table_plan=ds.plan('AZ1001')
 if table_plan['blocked']:raise ValueError(str(table_plan['blocked']))
 with connect() as db,db.cursor() as q:
  for statement in table_plan['steps']:q.execute(statement)
  q.execute('UPDATE azTable t JOIN sql_dictionary_tables d ON d.table_id=t.tableKey SET t.sqlCharacterSet=d.charset,t.sqlCollation=d.collation WHERE t.sqlCharacterSet IS NULL AND t.sqlCollation IS NULL')
 # NULL marks a newly added flag. Preserve user choices on repeated installation.
 with connect() as db,db.cursor() as q:
  q.execute('UPDATE azField f LEFT JOIN sql_dictionary_fields s ON s.field_id=f.fieldKey SET f.sqlRequired=IF(s.field_id IS NULL,LEFT(f.fieldId,1)="C",NOT s.nullable) WHERE f.sqlRequired IS NULL')
  q.execute('UPDATE azField SET deriveSqlDefault=0 WHERE deriveSqlDefault IS NULL')
  q.execute('''UPDATE azField f LEFT JOIN azFieldType t ON TRIM(t.fieldTypeKey)=TRIM(f.fieldTypeId)
   LEFT JOIN azSqlDataType s ON TRIM(s.sqlDataTypeKey)=TRIM(t.sqlDataTypeId)
   SET f.sqlTypeOverride=(TRIM(COALESCE(f.sQLDataType,''))<>'' AND UPPER(TRIM(f.sQLDataType))<>
    CASE WHEN TRIM(f.fieldTypeId)='CT' THEN 'TEXT' WHEN UPPER(TRIM(s.sqlDataTypeDesc)) IN ('BOOL','BIT') THEN 'BOOLEAN'
     WHEN UPPER(TRIM(s.sqlDataTypeDesc)) IN ('NUMERIC','TIME') THEN 'NUMBER' ELSE UPPER(TRIM(COALESCE(s.sqlDataTypeDesc,''))) END)
   WHERE f.sqlTypeOverride IS NULL''')
 ds.invalidate();sql_storage.refresh();m.CACHE.clear()
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   reg=Registrar(q,['AZ1036','AZ1033','AZ1333','AZ1039','AZ1439','AZ1312'])
   def upsert(t,key,s=None,n=None):
    existing=m.records(t,keys=[key]);row=existing[0] if existing else reg.record(t,key);row['strings'][0]=key
    for i,v in (s or {}).items():row['strings'][i]=v
    for i,v in (n or {}).items():row['numbers'][i]=str(v)
    reg.put(t,row,replace=bool(existing));return row
   for cid,(path,method) in CLASSES.items():upsert('AZ1036',cid.ljust(60),{1:method,90:path,91:method})
   for table,groups in GROUPS.items():
    columns={c['code']:c for c in ds.definition(table)['columns']};identity=['C000','C001']+(['C002'] if table=='AZ1002' else [])
    accounted=set(identity)|{'A000'}|{code for _,codes in groups.values() for code in codes}
    groups={**groups,'SLEGAC':('Legacy',[code for code in sorted(columns) if code not in accounted])}
    prefix='SCHEMA:FIELD' if table=='AZ1002' else 'SCHEMA:TABLE';obj='azField' if table=='AZ1002' else 'azTable'
    upsert('AZ1033',table+'SIDENT',{1:'Record identity',77:prefix+'_DEFAULTS',25:'call("'+prefix+'_DEFAULTS", '+obj+')',79:prefix+'_VALIDATE',27:'call("'+prefix+'_VALIDATE", '+obj+')'},{16:1100,17:64})
    def control(sid,i,code,x,y,legacy=False):
     c=columns[code];label=c['label'];name=c['name'];dictionary=m.records('AZ1002',keys=[table+code])[0]
     kind='CHECKB' if c['sqlType']=='tinyint(1)' else 'INPUTN' if code.startswith('N') else 'INPUTB' if c['sqlType'].endswith('text') and name in ['userHelp','hoverText'] else 'INPUTE'
     help_text=HELP.get(name) or ((label+' is retained for legacy BDK compatibility. It is not needed for native schema creation.') if legacy else label+' controls '+('field and browser presentation; it does not change SQL structure.' if sid.endswith('SSTYLE') else 'shared BDK/Java metadata behavior.'))
     s={1:label,8:label,2:table[:2],3:table[2:],4:code,30:kind,90:help_text,43:'',44:'',31:'',32:''}
     if name in ['fieldDesc','fieldTypeId','maximumLength','fieldId']:
      s.update({44:'SCHEMA:FIELD_DEFAULTS',32:'call("SCHEMA:FIELD_DEFAULTS", azField)'})
     elif name=='sQLDataType':s.update({44:'SCHEMA:FIELD_TYPE_OVERRIDE',32:'call("SCHEMA:FIELD_TYPE_OVERRIDE", azField)'})
     elif name in ['tableDesc','sqlCharacterSet']:s.update({44:'SCHEMA:TABLE_DEFAULTS',32:'call("SCHEMA:TABLE_DEFAULTS", azTable)'})
     enabled=code not in READONLY and not (table=='AZ1001' and code in ['A017','N052','N002'])
     return upsert('AZ1333',sid+str(i*1000).zfill(6),s,{1:int((x+240)/8),2:int(y/19),3:(max(4,min(12,int(float(dictionary['numbers'][2] or 4)))) if code.startswith('C') else 30),7:int(x/8),8:int(y/19),15:0,25:0,35:1,52:int(enabled),55:0,61:1,90:x+240,91:y,92:x,93:y,96:1})
    for i,code in enumerate(identity):control(table+'SIDENT',i+1,code,i*360,19)
    for suffix,(title,codes) in groups.items():
     sid=table+suffix;upsert('AZ1033',sid,{1:title})
     for i,code in enumerate(codes):control(sid,i+1,code,(i%2)*600,(i//2)*57+19,suffix=='SLEGAC')
    for container in [table+s for s in ['MASTER','JAVAED','CREATE','ADMINS','W00001'] if m.records('AZ1039',keys=[table+s])]:
     child_count=sum(1 for row in m.records('AZ1439',prefix=container) if ''.join(v.strip() for v in row['strings'][11:13])!=table and not float(row['numbers'][44] or 0))
     upsert('AZ1039',container,{15:'SIDENT'},{1:len(groups)+child_count,15:1,22:1100,23:880})
     # Keep related child/attachment tabs, but retire the prior own-table flat tabs.
     for tab in m.records('AZ1439',prefix=container):
      if ''.join(v.strip() for v in tab['strings'][11:13])==table and tab['strings'][13].strip() not in groups:
       tab['numbers'][44]='1';reg.put('AZ1439',tab,replace=True)
      elif ''.join(v.strip() for v in tab['strings'][11:13])!=table:
       tab['numbers'][0]=str(max(10,float(tab['numbers'][0] or 0)));reg.put('AZ1439',tab,replace=True)
     for index,(suffix,(title,codes)) in enumerate(groups.items()):upsert('AZ1439',container+str(910000+index*1000).zfill(6),{1:title,2:title,11:table[:2],12:table[2:],13:suffix},{0:index,7:13,44:0})
   for prefix in ['AZ1001MASTER','AZ1001JAVAED']:
    tools=m.records('AZ1312',prefix=prefix);existing=next((r for r in tools if r['strings'][9].strip()=='DATA_MAINTENANCE:GENERATE_INTERFACE'),None)
    occupied={r['key_text'] for r in tools};key=existing['key_text'] if existing else next(prefix+str(i).zfill(2) for i in range(25,99) if prefix+str(i).zfill(2) not in occupied)
    upsert('AZ1312',key,{1:'Generate browser and editor',2:'Build interface',9:'DATA_MAINTENANCE:GENERATE_INTERFACE',17:'call("DATA_MAINTENANCE:GENERATE_INTERFACE", azTable)',90:'TOOLBAR'},{0:3,8:0,9:0})
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 ds.invalidate();native.invalidate();sql_storage.refresh();m.CACHE.clear();frames.COMPILED.clear()
 from install_table_editor_header import install as install_header
 install_header()
 from install_field_relationship_tab import install as install_relationships
 install_relationships()
 return {'dictionaryFields':EXTENSIONS,'classes':list(CLASSES),'groups':{t:list(g) for t,g in GROUPS.items()},'schemaDDL':plan['steps']+table_plan['steps'],'tableDictionaryFields':TABLE_EXTENSIONS}
if __name__=='__main__':print(json.dumps(install(),indent=2))
