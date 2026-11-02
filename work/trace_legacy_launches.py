import sys,json,re,subprocess,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
root=Path('work/bdk-runtime/programs');out=Path('work/legacy-launch-listings');out.mkdir(exist_ok=True)
contents={r['key_text']:r for r in m.records('AZ1033')};frames={r['key_text'] for r in m.records('AZ1039')};known={r['toolbar_key'] for r in query('SELECT toolbar_key FROM toolbar_frame_targets')};tools=m.records('AZ1312');programs={r['strings'][3].strip() for r in tools if r['key_text'] not in known and r['strings'][3].strip()};paths={};listings={}
for program in sorted(programs):
 if not re.fullmatch('[A-Z0-9_.]+',program) or program.startswith(('JAVA','SCREEN_CODE')):continue
 options=[root/('prog'+program[:2])/'EN'/program,root/('prog'+program[:2])/program,root/program]
 path=next((p for p in options if p.is_file()),None)
 if not path:continue
 paths[program]=str(path)
for chunk in [list(paths)[i:i+100] for i in range(0,len(paths),100)]:subprocess.run(['/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/runtime-test/vendor/installFiles/pro5/pro5lst','-d'+str(out)]+[paths[p] for p in chunk],capture_output=True,check=True)
for program in paths:
 p=out/program
 if p.exists():listings[program]=p.read_text(errors='replace')
resolved=[];ambiguous=[]
for tool in tools:
 key=tool['key_text'];s=tool['strings'];program=s[3].strip()
 if key in known or not program or program.startswith(('JAVA','SCREEN_CODE')):continue
 text=listings.get(program,'');matches=set(re.findall(r'LET\s+SCREEN_DUMP\$\s*=\s*"([A-Z0-9_-]+)"',text,re.I));literal=matches&contents.keys()
 form=s[11].strip();owner=(s[7].strip()+s[8].strip()) or key[:6];explicit=owner+form if form else None
 if explicit in contents:target=explicit;evidence='AZ1312 A007/A008/A011 as consumed by AZTOOL12.BBR'
 elif len(literal)==1 and len(matches)==1:target=next(iter(literal));evidence='Literal SCREEN_DUMP$ in '+paths[program]
 else:
  candidates=[k for k,r in contents.items() if r['strings'][3].strip()==program]
  if candidates:ambiguous.append({'toolbar':key,'program':program,'form':form,'literalScreens':sorted(matches),'candidates':candidates,'reason':'No single authoritative screen target'})
  continue
 resolved.append({'toolbar':key,'program':program,'target':target,'title':contents[target]['strings'][1].strip(),'existingContainer':target in frames,'evidence':evidence,'listing':paths.get(program),'tab':None})
report={'resolved':resolved,'ambiguous':ambiguous,'programsListed':len(listings),'newContainers':sorted({r['target'] for r in resolved if not r['existingContainer']})};Path('work/legacy-launch-plan.json').write_text(json.dumps(report,indent=2));print(json.dumps({'resolvedToolbarActions':len(resolved),'ambiguous':len(ambiguous),'newContainers':len(report['newContainers']),'programsListed':len(listings)},indent=2))
