"""Read-only static consumer coverage for MAIN authoring; never a claim of reachability."""
import argparse,json,re,sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from install_main_workspace import TITLES
from erp import dictionary_schema as ds

def audit(java,only=None):
 members={};constants={};used={t:{} for t in TITLES}
 for t in TITLES:
  path=java/'rise'/('bean'+t+'.java')
  if not path.exists():continue
  text=path.read_text(errors='replace')
  members[t]={name:code for code,name in re.findall(r'/\*\* ([ACN]\d{3}) \*/[^\n]*\n\s*public [\w.<>\[\]]+ ((?:get|set)\w+)\(',text)}
  props={code:name for name,code in re.findall(r'/\*\* (\w+);[^\n]*\n\s*public [\w.<>]+ ([ACN]\d{3})\s*=',text)}
  constants[t]={'sn'+name[0].upper()+name[1:]:code for code,name in props.items()}
 files=0
 for path in java.rglob('*.java'):
  if only and path.name.lower()!=only.lower():continue
  # Generated authoring forms and bean serialization cannot prove a property is needed.
  if re.match(r'(?:bean|edit|browser|lookup)(?:AZ|MF)\d{4}',path.name):continue
  raw=path.read_text(errors='replace')
  if not any('bean'+t in raw or t+'.' in raw for t in members):continue
  files+=1;text=re.sub(r'/\*.*?\*/|//[^\n]*',lambda x:'\n'*x[0].count('\n'),raw,flags=re.S)
  for t in members:
   variables={t,*re.findall(r'\bbean'+t+r'\s+(\w+)',text)}
   pattern=r'\b(?:'+'|'.join(map(re.escape,variables))+r')\.((?:get|set)\w+|[ACN]\d{3})\b|\bbean'+t+r'\.(sn\w+)\b'
   for line_no,line in enumerate(text.splitlines(),1):
    for member,const in re.findall(pattern,line):
     code=constants[t].get(const) if const else members[t].get(member,member if re.fullmatch('[ACN]\\d{3}',member) else None)
     if code and len(used[t].setdefault(code,[]))<4:used[t][code].append({'file':str(path.relative_to(java)),'line':line_no,'source':line.strip()[:220]})
 return {'scope':'Static non-generated Java member/constant consumers, excluding generated metadata authoring forms and bean codecs; dynamic/reflection access cannot be proven by this scan. App Details usage is separately retained.','javaSource':str(java),'consumerFiles':files,'tables':used}
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--java-source',type=Path,default=Path('/home/devuser/beyondrelations-workflo/src/main/java'));p.add_argument('--only');p.add_argument('--output',type=Path,default=ROOT/'validation/main-consumer-audit.json');a=p.parse_args();report=audit(a.java_source,a.only);a.output.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({'consumerFiles':report['consumerFiles'],'usedFields':{t:len(v) for t,v in report['tables'].items()}}))
