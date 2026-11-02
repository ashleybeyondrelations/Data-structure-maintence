"""Conservative whole-inventory audit for removal of unnamed N/A dictionary fields."""
import collections,hashlib,json,re,sys,time
from pathlib import Path
import pymysql
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m
from erp.db import query,connect
OUT=ROOT/'outputs/na-field-cleanup-plan.json'
D=m.records('AZ1002');defs={d['key_text']:d for d in D};candidates={k:d for k,d in defs.items() if re.fullmatch(r'N[\s./_-]*A',d['strings'][1].strip(),re.I)}
reasons=collections.defaultdict(set);evidence=collections.defaultdict(list)
def mark(key,why,where):
 if key not in candidates:return
 reasons[key].add(why)
 if len(evidence[key])<8 and where not in evidence[key]:evidence[key].append(where)
def tablemark(table,kind,why,where):
 for k in bytable.get(table,[]):
  if kind is None or k[6]==kind:mark(k,why,where)
bytable=collections.defaultdict(list)
for k,d in candidates.items():
 bytable[k[:6]].append(k)
 if d['strings'][3].strip():mark(k,'has_explicit_SQL_name','AZ1002.A003')
 if k[6] not in 'ANX':mark(k,'not_a_value_slot','dictionary')
 # Any declared semantic expression, key relationship or exact native definition needs review.
 if any(d['strings'][i].strip() for i in [12,17,20,21,22,23,24,58]) or d['strings'][18].strip() not in ('','0000'):mark(k,'dictionary_semantics','AZ1002 default/relationship/native descriptor')
bycode=collections.defaultdict(list)
for key in candidates:bycode[key[6:]].append(key)
FIELD=re.compile(r'(?<![A-Z0-9])([A-Z][A-Z0-9]{5})([ANCX]\d{3})(?!\d)')
ARRAY=re.compile(r'\b([A-Z][A-Z_0-9]*)(\$?)\[\s*([^\]]+)\]')
TABLE=re.compile(r'(?<![A-Z0-9])([A-Z][A-Z0-9]{5})(?![A-Z0-9])')
CODE=re.compile(r'(?<![A-Z0-9])([ANCX]\d{3})(?![A-Z0-9])')
alias={'DD':'AZ1002','J_DD':'AZ1002','JF_DD':'AZ1002','FF':'AZ1001','JF_FF':'AZ1001','RFF':'AZ1001'}
def references(text,where,owner=None,conservative_suffix=False,suffix_literals=False):
 for mt in FIELD.finditer(text):mark(mt[1]+mt[2],'explicit_field_reference',where)
 for mt in ARRAY.finditer(text):
  table=alias.get(mt[1],mt[1]);kind='A' if mt[2] else 'N';index=mt[3].strip()
  if index.isdigit():mark(table+kind+f'{int(index):03}','literal_slot_reference',where)
  elif index.upper()!='ALL' and table in bytable:tablemark(table,kind,'dynamic_slot_reference',where)
 if conservative_suffix:
  ts=set(TABLE.findall(text));ts.update(mt[1] for mt in FIELD.finditer(text));ts &= bytable.keys()
  if owner:ts.add(owner)
  codes=set(re.findall(r"[\"']([ANCX]\d{3})[\"']",text)) if suffix_literals else set(CODE.findall(text))
  if codes and not ts and not owner:
   for code in codes:
    for key in bycode.get(code,[]):mark(key,'unresolved_table_for_field_code',where)
  for table in ts:
   for code in codes:mark(table+code,'contextual_field_reference',where)
# Remove REM statements only outside quoted literals, preserving code generated inside strings.
def statements(line):
 line=re.sub(r'^\d+\s*','',line);parts=[];start=0;quote=False;i=0
 while i<len(line):
  if line[i]=='"':
   if quote and i+1<len(line) and line[i+1]=='"':i+=2;continue
   quote=not quote
  if line[i]==';' and not quote:parts.append(line[start:i]);start=i+1
  i+=1
 parts.append(line[start:]);result=[]
 for part in parts:
  part=part.strip()
  if re.match(r'^REM\b',part,re.I):break
  if not re.match(r'^DIM\b',part,re.I):result.append(part)
 return ';'.join(result)
files=[]
for p in sorted((ROOT/'work/na-all-program-listings').rglob('*')):
 if not p.is_file():continue
 raw=p.read_bytes();files.append({'path':str(p.relative_to(ROOT)),'sha256':hashlib.sha256(raw).hexdigest()})
 for n,line in enumerate(raw.decode(errors='replace').splitlines(),1):
  code=statements(line)
  # Generated flag editors copy changed elements across the old preallocated
  # array. This is structural persistence, not a dependency on every slot.
  bulk=re.fullmatch(r'IF SFLAG(\$?)\[K\]<>FLAG\1\[K\] THEN LET [A-Z][A-Z0-9]{5}\1\[K\]=FLAG\1\[K\]',code)
  if code and not bulk:references(code,f'{p.relative_to(ROOT)}:{n}',owner=p.name[:6] if p.name[:6] in bytable else None,conservative_suffix=True,suffix_literals=True)
print('BASIC listings scanned',len(files),flush=True)
# Rewrite source: table/code string references, plus conservative numeric accesses for any table mentioned in the file.
rewrite=[]
for p in sorted((ROOT/'outputs/prototype').rglob('*')):
 if p.suffix not in {'.py','.js','.json'} or p.name.startswith('test_') or '__pycache__' in p.parts:continue
 text=p.read_text(errors='replace');tables=set(TABLE.findall(text)) & bytable.keys();rewrite.append(str(p.relative_to(ROOT)))
 references(text,str(p.relative_to(ROOT)),conservative_suffix=True)
 # Generic numeric indexing may read strings or numbers. Preserve both where provenance is not certain.
 indices={int(x) for x in re.findall(r'\[\s*(\d+)\s*\]',text)} | {int(x) for x in re.findall(r'\b(?:number|text|_value)\([^,\n]*,\s*(\d+)\s*\)',text)}
 for table in tables:
  for index in indices:
   for kind in 'AN':mark(table+kind+f'{index:03}','rewrite_numeric_access_candidate',str(p.relative_to(ROOT)))
print('Rewrite sources scanned',len(rewrite),flush=True)
# Java: do not count bean field declarations, but preserve field accesses and strings in available reference sources.
java=[]
for base in ['work/java-reference','work/interpreted-java-beans','work/java-menus']:
 for p in (ROOT/base).rglob('*.java'):
  text=p.read_text(errors='replace');java.append(str(p.relative_to(ROOT)))
  text=re.sub(r'/\*.*?\*/','',text,flags=re.S);text=re.sub(r'(?m)^\s*public\s+[\w.]+\s+[ANCX]\d{3}\s*=.*$','',text)
  references(text,str(p.relative_to(ROOT)),owner=(re.search(r'bean([A-Z][A-Z0-9]{5})',p.name)[1] if re.search(r'bean([A-Z][A-Z0-9]{5})',p.name) else None),conservative_suffix=True)
print('Java sources scanned',len(java),flush=True)
# Existing SQL constraints and non-projection dependencies.
regs=query('SELECT * FROM c5_migration_sources');regbysource={r['source_id']:r for r in regs}
constraints=query('SELECT TABLE_NAME,COLUMN_NAME,REFERENCED_TABLE_NAME,REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE()')
protectedcols={(r['TABLE_NAME'],r['COLUMN_NAME']) for r in constraints}|{(r['REFERENCED_TABLE_NAME'],r['REFERENCED_COLUMN_NAME']) for r in constraints if r['REFERENCED_TABLE_NAME']}
for reg in regs:
 cm=json.loads(reg['column_map']) if isinstance(reg['column_map'],str) else reg['column_map']
 for code,column in cm.items():
  if (reg['backing_table'],column) in protectedcols:mark(reg['table_id']+code,'SQL_key_or_constraint',reg['backing_table']+'.'+column)
# Scan every imported source and every slot that can have data; no business values enter the report.
sources=query("SELECT id,table_id,path,row_count,status FROM sources WHERE status='complete' ORDER BY id")
data_counts=collections.Counter();opaque=set();rowschecked=0;meta_recs=0
with connect() as db:
 for source in sources:
  table=source['table_id'].removesuffix('J') if source['table_id'].endswith('J') and len(source['table_id'])==7 else source['table_id']
  ismeta=table.startswith('AZ')
  if table not in bytable and not ismeta:continue
  with db.cursor(pymysql.cursors.SSDictCursor) as q:
   q.execute('SELECT key_text,strings,numbers FROM legacy_records WHERE source_id=%s',(source['id'],))
   for record in q:
    rowschecked+=1
    arrays={a:json.loads(record[a]) if isinstance(record[a],str) else record[a] for a in ['strings','numbers']}
    if table in bytable:
     if arrays['strings'] is None or arrays['numbers'] is None:opaque.add(table)
     else:
      for key in bytable[table]:
       arr=arrays['strings' if key[6]=='A' else 'numbers'] if key[6] in 'AN' else [];i=int(key[7:]);v=arr[i] if i<len(arr) else None
       if v is not None and str(v).strip() not in (('',) if key[6]=='A' else ('','0','0.0','0.00')):data_counts[key]+=1
    if ismeta:
     s=arrays['strings'] or []
     # Skip field dictionary self-ID; inspect all meaningful remaining attributes.
     values=s[1:] if table=='AZ1002' else s
     text='\n'.join(str(x) for x in values)
     pairs=[str(s[i]).strip()+str(s[i+1]).strip() for i in range(len(s)-1) if re.fullmatch('[A-Z][A-Z0-9]',str(s[i]).strip()) and re.fullmatch('[0-9]{4}',str(s[i+1]).strip())]
     text+='\n'+'\n'.join(pairs)
     references(text,source['path']+':'+record['key_text'],owner=record['key_text'][:6],conservative_suffix=True)
     meta_recs+=1
  if rowschecked and rowschecked%50000<source['row_count']:print('rows checked',rowschecked,flush=True)
for key,n in data_counts.items():mark(key,'stored_nondefault_value',f'{n} records across all imported sources')
for table in opaque:tablemark(table,None,'unparsed_records',table)
# Audit generic metadata JSON that can contain field references.
for tab,col in [('layout_overrides','definition'),('prototype_drafts','values_json'),('app_menu_nodes','parameters')]:
 try:
  for row in query(f'SELECT `{col}` value FROM `{tab}`'):
   references(str(row['value']),tab+'.'+col,conservative_suffix=True)
 except Exception as error:
  # Missing schema fields must not silently weaken coverage; retain exact note for manual follow-up.
  print('Optional config scan unavailable',tab,col,type(error).__name__,flush=True)
remove=sorted(set(candidates)-reasons.keys())
report={'candidateCount':len(candidates),'removableCount':len(remove),'retainedCount':len(candidates)-len(remove),'remove':remove,'retained':{k:{'reasons':sorted(reasons[k]),'evidence':evidence[k],'populatedRecords':data_counts[k]} for k in sorted(reasons)},'coverage':{'basicFiles':len(files),'rewriteFiles':len(rewrite),'javaFiles':len(java),'recordRows':rowschecked,'AZMetadataRows':meta_recs,'allCompleteSourcesConsidered':len(sources)},'basicManifest':files,'sourceSnapshot':query('SELECT id,revision,row_count,export_sha FROM sources WHERE status="complete" ORDER BY id'),'dictionaryEpoch':m.epoch(),'policy':'Remove only unnamed N/A slots with no stored nondefault value, declared semantics, source/metadata reference, dynamic table-slot use, rewrite numeric candidate or SQL key constraint; retain uncertainty.'}
OUT.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({k:v for k,v in report.items() if k not in ['remove','retained','basicManifest','sourceSnapshot']},indent=2));print('removable tables',len({k[:6] for k in remove}));print('retained reasons',collections.Counter(reason for k in reasons for reason in reasons[k]))
