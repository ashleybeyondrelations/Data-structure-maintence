"""Read-only comparison of AZ1001/AZ1002 editors, schema inputs and Java references."""
import argparse,json,re,sys,datetime
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import frames,dictionary_schema as ds,metadata as m
p=argparse.ArgumentParser();p.add_argument('--java-source',type=Path,required=True);args=p.parse_args();java=args.java_source
TABLES=['AZ1001','AZ1002'];result={};getters={};constants={};properties={};metadata_version=m.epoch();java_files=sorted(java.rglob('*.java'))
for table in TABLES:
 bean=(java/'rise'/('bean'+table+'.java')).read_text()
 getters[table]={name:code for code,name in re.findall(r'/\*\* ([ACN]\d{3}) \*/[^\n]*\n\s*public [\w.<>]+ ((?:get|set)\w+)\(',bean)}
 getters[table].update({'set'+name[3:]:code for name,code in list(getters[table].items()) if name.startswith('get') and re.search(r'\bset'+name[3:]+r'\(',bean)})
 properties[table]={code:name for name,code in re.findall(r'/\*\* (\w+);[^\n]*\n\s*public [\w.<>]+ ([ACN]\d{3})\s*=',bean)}
 constants[table]={'sn'+name[0].upper()+name[1:]:code for code,name in properties[table].items()}
 result[table]={'editors':{},'fields':{c['code']:{'id':c['field'],'name':c['name'],'label':c['label'],'web':{},'javaScreen':[],'java':[],'dbfixfields':[],'generator':[]} for c in ds.definition(table)['columns']}}
 containers={row['key_text']:row for row in m.records('AZ1039',prefix=table)}
 ordered=[table+s for s in ['MASTER','JAVAED','CREATE','ADMINS','W00001'] if table+s in containers]+sorted(cid for cid in containers if cid[6:] not in ['MASTER','JAVAED','CREATE','ADMINS','W00001'])
 for cid in ordered:
  try:frame=frames.definition(cid)
  except (KeyError,ValueError) as error:
   result[table].setdefault('unavailableContainers',{})[cid]=str(error);continue
  labels={frame['header']:'Header',**{tab['screen']:tab['label'] for tab in frame['panels']}};items=[]
  for sid,screen in frame['screens'].items():
   for f in screen['fields']:
    if f.get('table')!=table or f.get('ignored'):continue
    code=f['key'][6:];entry={'screen':sid,'tab':labels.get(sid,sid),'enabled':f['enabled'],'hidden':f.get('placement',{}).get('data',{}).get('hidden',False),'condition':f.get('visibility',{}),'control':f['id']};items.append({'field':f['key'],**entry})
    if code in result[table]['fields']:result[table]['fields'][code]['web'].setdefault(cid,[]).append(entry)
  result[table]['editors'][cid]={'title':frame['title'],'tabs':labels,'controls':items}
# Strip comments while preserving source line numbers. Strings remain for sn constants/SQL references.
def uncomment(s):
 return re.sub(r'/\*.*?\*/|//[^\n]*',lambda match:'\n'*match[0].count('\n'),s,flags=re.S)
for path in java_files:
 text=uncomment(path.read_text(errors='replace'));rel=str(path.relative_to(java))
 if path.name in ['beanAZ1001.java','beanAZ1002.java']:continue # own serialization is structural, not evidence of a consumer
 for table in TABLES:
  fields=result[table]['fields'];vars={table,*re.findall(r'\bbean'+table+r'\s+(\w+)',text)}
  own_screen=path.name.startswith(('edit'+table,'lookup'+table,'browser'+table))
  for lineno,line in enumerate(text.splitlines(),1):
   codes=set()
   for var in vars:
    for member in re.findall(r'\b'+re.escape(var)+r'\.((?:get|set)\w+|[ACN]\d{3})\b',line):
     code=getters[table].get(member,member if re.fullmatch('[ACN]\\d{3}',member) else None)
     if code:codes.add(code)
   for member in re.findall(r'\bbean'+table+r'\.(sn\w+)\b',line):
    if member in constants[table]:codes.add(constants[table][member])
   for code in codes:
    if code not in fields:continue
    evidence={'file':rel,'line':lineno,'source':line.strip()[:260]}
    category='javaScreen' if own_screen else 'java';fields[code][category].append(evidence)
    if path.name=='DbFixFields.java':fields[code]['dbfixfields'].append(evidence)
  if path.name in ['edit'+table+'MASTER.java','edit'+table+'JAVAED.java']:
   for code in set(re.findall(table+r'([ACN]\d{3})_',text)):
    if code in fields:fields[code].setdefault('javaMasterControls',[]).append(rel)
# Direct references in local BDK source (aliases/dynamic indexes are outside this scan).
for path in (ROOT/'references/bdk-generators').glob('*.BBR'):
 for line in path.read_text(errors='replace').splitlines():
  if re.match(r'^\s*\d+\s+(REM|DIM)\b',line,re.I):continue
  references=re.findall(r'\b(AZ100[12])(\$?)\[(\d+)\]',line)
  if path.name.startswith(('AZBEAN','AZJAVA','AZJFRM','AZJBRO')):
   aliases={'FF':'AZ1001','JF_FF':'AZ1001','RFF':'AZ1001','DD':'AZ1002','J_DD':'AZ1002','JF_DD':'AZ1002','JF_DDD':'AZ1002','J_DDD':'AZ1002','OCFIELD':'AZ1002','OC_FIELD':'AZ1002'}
   references +=[(aliases[alias],dollar,index) for alias,dollar,index in re.findall(r'\b('+ '|'.join(aliases)+r')(\$?)\[(\d+)\]',line)]
  for table,dollar,index in references:
   code=('A' if dollar else 'N')+index.zfill(3)
   if code in result[table]['fields']:result[table]['fields'][code]['generator'].append({'file':str(path.relative_to(ROOT)),'statement':line.split()[0],'source':line.strip()[:260]})
# Reviewed compiler inputs: distinguish SQL structure from record codec and presentation labels.
roles={'AZ1001':{'tableKey':'identity','moduleId':'identity','tableId':'identity','sqlName':'DDL table name','tableDesc':'declaration title (not DDL)'},'AZ1002':{'fieldKey':'identity','moduleId':'identity','tableId':'identity','fieldId':'identity','sqlName':'DDL column name','fieldDesc':'column label (not DDL)','sQLDataType':'DDL type','fieldTypeId':'type fallback; CT conflict check','maximumLength':'DDL width/precision','dataPrecision':'DDL scale/time precision','beginSubstring':'record codec key slicing','fieldLength':'record codec key slicing'}}
for table,part in result.items():
 for code,f in part['fields'].items():
  f['appSchemaRole']=roles[table].get(f['name'],'')
  for key in ['java','javaScreen','dbfixfields','generator']:
   entries=f[key];f[key+'Count']=len(entries);f[key]=entries[:12]
  f['masterEditable']=any(c['enabled'] and not c['hidden'] for c in f['web'].get(table+'MASTER',[]))
 part['summary']={'fields':len(part['fields']),'masterEditable':sum(f['masterEditable'] for f in part['fields'].values()),'javaConsumers':sum(bool(f['javaCount']) for f in part['fields'].values()),'dbfixfieldsInputs':sum(bool(f['dbfixfieldsCount']) for f in part['fields'].values()),'javaUsedNotMasterEditable':[f['id'] for f in part['fields'].values() if f['javaCount'] and not f['masterEditable']]}
if m.epoch()!=metadata_version:raise RuntimeError('Metadata changed during the comparison; rerun for a consistent snapshot.')
output={'metadataVersion':metadata_version,'scannedJavaFiles':len(java_files),'generatedUTC':datetime.datetime.now(datetime.timezone.utc).isoformat(),'javaSource':str(java),'scope':'Current native dictionary and compiled metadata screens; static Java member/constant reads and writes excluding the two beans being audited; direct BDK array references plus reviewed FF/DD-related aliases within AZBEAN/AZJAVA/AZJFRM/AZJBRO sources. Not proof of execution or exhaustive dynamic/reflection reachability.','tables':result}
(ROOT/'validation/table-field-schema-comparison.json').write_text(json.dumps(output,indent=2,default=str)+'\n')
print(json.dumps({t:p['summary'] for t,p in result.items()},indent=2))
