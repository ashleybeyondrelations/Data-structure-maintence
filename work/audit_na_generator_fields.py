"""Read-only static audit; does not run generators or mutate SQL metadata."""
import collections, hashlib, json, re
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
na={r['key_text']:r for r in json.loads((ROOT/'work/na-field-inventory.json').read_text())['fields']}
# Verified shared dictionary/table arrays: AZJAVA45/46/51 load these from channels 2/3.
aliases={'DD':'AZ1002','J_DD':'AZ1002','JF_DD':'AZ1002','FF':'AZ1001','JF_FF':'AZ1001','RFF':'AZ1001'}
hits=[]; manifest=[]
for p in sorted((ROOT/'work/na-generator-listings').glob('*')):
 manifest.append({'path':str(p.relative_to(ROOT)),'sha256':hashlib.sha256(p.read_bytes()).hexdigest()})
 for lineno,line in enumerate(p.read_text(errors='replace').splitlines(),1):
  # REM ends a BASIC statement; generated code string literals remain evidence.
  code=re.split(r'(?:^\d+\s+|;)\s*REM\b',line,maxsplit=1)[0]
  if not code.strip():continue
  for m in re.finditer(r'\b([A-Z][A-Z_0-9]*)(\$?)\[\s*(\d+)\s*\]',code):
   table=aliases.get(m[1],m[1]); key=table+('A' if m[2] else 'N')+f'{int(m[3]):03}'
   if key not in na:continue
   statement=re.split(';',code[:m.start()])[-1]
   if re.search(r'\bDIM\b',statement): category='allocation_only'
   elif re.match(r'(?:\([^)]*\))?\s*=(?!=)',code[m.end():]) and code[:m.start()].rfind('LET ') > code[:m.start()].rfind('IF '):category='write_or_initialization'
   else:category='read'
   hits.append({'field':key,'category':category,'alias':m[1] if table!=m[1] else None,'path':str(p.relative_to(ROOT)),'line':lineno,'statement':line[:4],'code':line.strip()})
by=collections.defaultdict(list)
for h in hits:by[h['field']].append(h)
# Explicit field-ID references in rewrite source are candidates, not inferred numeric-slot reads.
web=[]
for p in (ROOT/'outputs/prototype').rglob('*'):
 if p.suffix not in {'.py','.js'} or p.name.startswith('test_'):continue
 for n,line in enumerate(p.read_text(errors='replace').splitlines(),1):
  for key in set(re.findall(r'\b[A-Z][A-Z0-9]{5}[ANCX]\d{3}\b',line)) & na.keys():
   web.append({'field':key,'path':str(p.relative_to(ROOT)),'line':n})
report={'naDictionaryFields':len(na),'generatorFiles':len(manifest),'categories':{},'fields':dict(sorted(by.items())),'rewriteExplicitFieldIdCandidates':web,'manifest':manifest,'limits':['Static source audit of listed Java frame/browser/bean generators and shared helpers; not every historical BDK generator.','Reads do not prove a feature is currently exercised. AZ1518A012/A014 are copied into STOP$/EDIT$ with no later use in AZJBRO04.','DIM declarations and blank initialization are not semantic generator dependencies.','Verified DD/FF aliases included; dynamic indices, arbitrary aliases, business logic, expressions, data occupancy and all numeric-slot reads in the rewrite are not exhaustively resolved.','No reference found is not a safe-to-delete determination. No SQL data or metadata changed.']}
for category in ('read','write_or_initialization','allocation_only'):
 rows=[h for h in hits if h['category']==category]; report['categories'][category]={'fields':len({h['field'] for h in rows}),'occurrences':len(rows)}
(ROOT/'outputs/na-generator-field-audit.json').write_text(json.dumps(report,indent=2)+'\n')
lines=['N/A field generator audit','=========================','',f'Current dictionary N/A fields: {len(na):,}',f'Original generator/helper listings inspected: {len(manifest)}','',json.dumps(report['categories'],indent=2),'']
for key,rows in sorted(by.items()):
 lines.append(key+' | '+', '.join(sorted({h['category'] for h in rows})))
 for h in rows:lines.append(f"  {h['path']}:{h['line']} (BASIC {h['statement']}): {h['code']}")
lines+=['','Limits:']+report['limits']
(ROOT/'outputs/na-generator-field-audit.txt').write_text('\n'.join(lines)+'\n')
print(json.dumps({k:v for k,v in report.items() if k not in ('fields','manifest','limits')},indent=2))
for key,rows in sorted(by.items()):print(key,sorted({h['category'] for h in rows}),rows[0]['code'])
