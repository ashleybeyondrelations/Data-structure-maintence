"""Conservatively add full Java source dependencies to the cleanup plan."""
from pathlib import Path
import collections,json,re,hashlib
root=Path.cwd();p=root/'outputs/na-field-cleanup-plan.json';report=json.loads(p.read_text());candidates=set(report['remove'])|report['retained'].keys();found=collections.defaultdict(list);files=[]
field=re.compile(r'(?<![A-Z0-9])([A-Z][A-Z0-9]{5})[.]?([ANCX]\d{3})(?!\d)')
for file in sorted((root/'work/na-java-source').rglob('*.java')):
 raw=file.read_bytes();files.append({'path':str(file.relative_to(root)),'sha256':hashlib.sha256(raw).hexdigest()});text=raw.decode(errors='replace')
 text=re.sub(r'/\*.*?\*/','',text,flags=re.S);text=re.sub(r'(?m)//[^\n]*','',text)
 # Generated field declarations merely describe the record layout.
 text=re.sub(r'(?m)^\s*public\s+[\w.]+\s+[ANCX]\d{3}\s*=.*$','',text)
 tables=set(re.findall(r'(?<![A-Z0-9])([A-Z][A-Z0-9]{5})(?![A-Z0-9])',text))|set(re.findall(r'bean([A-Z][A-Z0-9]{5})\b',text))
 owner=re.search(r'bean([A-Z][A-Z0-9]{5})',file.name)
 if owner:tables.add(owner[1])
 codes=set(re.findall(r'(?<![A-Z0-9])([ANCX]\d{3})(?![A-Z0-9])',text))
 keys={table+code for table in tables for code in codes}&candidates
 keys|={mt[1]+mt[2] for mt in field.finditer(text)}&candidates
 for key in keys:
  if len(found[key])<8:found[key].append(str(file.relative_to(root)))
for key,evidence in found.items():
 record=report['retained'].setdefault(key,{'reasons':[],'evidence':[],'populatedRecords':0})
 record['reasons']=sorted(set(record['reasons'])|{'full_Java_source_reference'})
 record['evidence']+=evidence[:max(0,8-len(record['evidence']))]
report['remove']=sorted(candidates-report['retained'].keys());report['removableCount']=len(report['remove']);report['retainedCount']=len(report['retained']);report['coverage']['fullJavaFiles']=len(files);report['javaManifest']=files
p.write_text(json.dumps(report,indent=2)+'\n');print('Full Java sources',len(files),'referenced N/A fields',len(found),'remaining removable',len(report['remove']));print(collections.Counter(k[:6] for k in report['remove']).most_common(12))
