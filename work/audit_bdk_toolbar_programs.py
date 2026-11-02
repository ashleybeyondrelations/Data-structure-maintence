import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
frames={r['key_text'] for r in m.records('AZ1039')};converted={r['toolbar_key'] for r in query('SELECT toolbar_key FROM toolbar_frame_targets')};by_program=collections.defaultdict(list)
for r in m.records('AZ1033'):
 if r['strings'][3].strip():by_program[r['strings'][3].strip()].append(r['key_text'])
items=[];programs=collections.Counter()
for r in m.records('AZ1312'):
 s=r['strings'];program=s[3].strip();programs[program]+=1
 if program in by_program:
  items.append({'toolbar':r['key_text'],'title':s[1].strip(),'program':program,'converted':r['key_text'] in converted,'contentTargets':by_program[program],'withoutContainer':[k for k in by_program[program] if k not in frames]})
report={'programMatchedLaunches':items,'programs':dict(programs),'unconvertedContentWithoutContainer':[r for r in items if not r['converted'] and r['withoutContainer']]}
Path('outputs/bdk-toolbar-launch-audit.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
