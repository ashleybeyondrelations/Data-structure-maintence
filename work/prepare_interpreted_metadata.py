import json,re,subprocess,tarfile
from pathlib import Path
report=json.load(open('outputs/sources-without-key-metadata.json'));excluded=set(json.load(open('outputs/source-table-dispositions.json')));obsolete=set(json.load(open('outputs/program-cleanup.json'))['removedTableIds']);tables=[t['table'] for t in report['tables'] if t['table'] not in excluded|obsolete]
Path('work/interpreted-target-tables.json').write_text(json.dumps({'tables':tables,'excludedAbandoned':sorted(excluded),'excludedConfirmedObsolete':sorted({t['table'] for t in report['tables']} & obsolete)},indent=2))
assert all(re.fullmatch('[A-Z0-9]{6}',t) for t in tables)
args=['docker','exec','devops_1310801108_devops_ubuntu','tar','-cf','-','-C','/opt/workspace/projects/erp-snapshot-20261030/projects/instance-projects/core-client/src/main/java']+['rise/bean'+t+'.java' for t in tables]
with open('work/interpreted-java-beans.tar','wb') as out,open('work/interpreted-java-beans-missing.log','w') as err:result=subprocess.run(args,stdout=out,stderr=err)
folder=Path('work/interpreted-java-beans');folder.mkdir(exist_ok=True)
with tarfile.open('work/interpreted-java-beans.tar') as archive:archive.extractall(folder,filter='data')
print('Candidates',len(tables),'Java beans found',len(list(folder.rglob('*.java'))),'excluded obsolete',sorted({t['table'] for t in report['tables']} & obsolete))
