"""Build the reviewed Details allowlist from generator inputs and Java reads.
Generated metadata editors and bean declarations are excluded as usage evidence.
"""
import csv,json,re
from pathlib import Path
import argparse
parser=argparse.ArgumentParser();parser.add_argument('--java-source',type=Path,required=True);args=parser.parse_args()
root=Path(__file__).resolve().parents[1];java=args.java_source
tables=['AZ1033','AZ1333','AZ1633']; refs={t:{} for t in tables}
def add(t,c,e):refs[t].setdefault(c,[]).append(e)
for path in sorted({*(root/'references/bdk-generators').glob('AZJFRM*.BBR'),*(root/'references/bdk-generators').glob('AZJAVA*.BBR')}):
 for line in path.read_text(errors='replace').splitlines():
  if re.match(r'^\s*\d+\s+(REM|DIM)\b',line,re.I):continue
  statement=re.match(r'^\s*(\d+)',line)
  for table,dollar,index in re.findall(r'\b(AZ\d{4})(\$?)\[(\d+)\]',line):
   if table in refs:add(table,('A' if dollar else 'N')+index.zfill(3),'generator: '+str(path.relative_to(root))+':BASIC '+(statement[1] if statement else '?'))
getters={}
for t in tables:
 source=(java/'rise'/('bean'+t+'.java')).read_text()
 getters[t]={name:code for code,name in re.findall(r'/\*\* ([ANC]\d{3}) \*/[^\n]*\n\s*public [\w.<>]+ (get\w+)\(',source)}
for path in java.rglob('*.java'):
 if path.name.startswith(('bean','editAZ1033','editAZ1333','editAZ1633','lookupAZ1033','lookupAZ1333','lookupAZ1633','browserAZ1033','browserAZ1333','browserAZ1633')):continue
 content=path.read_text(errors='replace')
 for t in tables:
  names={t,*re.findall(r'\bbean'+t+r'\s+(\w+)',content)}
  for lineno,line in enumerate(content.splitlines(),1):
   if line.lstrip().startswith('//'):continue
   for var in names:
    for member in re.findall(r'\b'+re.escape(var)+r'\.(get\w+|[AN]\d{3})\b',line):
     code=getters[t].get(member,member if re.fullmatch('[AN]\\d{3}',member) else None)
     if code:add(t,code,'Java: '+str(path.relative_to(java))+':'+str(lineno))
# Explicit web runtime extensions: positioning, part visibility, binding and help.
web={'AZ1333':{'A007':'input mask','A013':'vertical panel membership','A014':'horizontal panel membership','A090':'rendered-screen help','N090':'web absolute input X','N091':'web absolute input Y','N092':'web label X','N093':'web label Y','N094':'web description X','N095':'web description Y','N096':'web absolute position flag','N015':'label visibility','N025':'input visibility','N035':'description visibility','N052':'field enabled','N055':'ignored control','N062':'related read cancellation','N067':'lookup availability','A068':'related key module','A069':'related key table'},'AZ1633':{'A003':'panel title','A004':'title alignment','A005':'bottom title','A006':'bottom alignment','A013':'child default command','N090':'web absolute X','N091':'web absolute Y','N096':'web absolute position flag','A014':'child editor screen','N020':'hidden object'},'AZ1033':{}}
for t,cols in web.items():
 for c,reason in cols.items():add(t,c,'web runtime: '+reason)
(root/'outputs/prototype/erp/details_usage.json').write_text(json.dumps({t:{c:sorted(set(e))[:4] for c,e in sorted(cols.items())} for t,cols in refs.items()},indent=2)+'\n')
print({t:len(cols) for t,cols in refs.items()})
