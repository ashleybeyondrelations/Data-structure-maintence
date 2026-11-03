"""Read-only inventory of Java defaults/hooks and shared-call migration scope."""
import sys,re,json,collections
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp import metadata as m,expressions
from erp.db import query
REF='beycube_reference_20261102'
classes=m.records('AZ1036');classmap={r['key_text'].strip():r for r in classes}
fields=m.records('AZ1333');frames=m.records('AZ1039');contents=set()
for r in frames:
 if not float(r['numbers'][92] or 0) and r['strings'][15].strip():contents.add(r['key_text'][:6]+r['strings'][15].strip())
for r in m.records('AZ1439'):
 if not float(r['numbers'][44] or 0):contents.add(''.join(s.strip() for s in r['strings'][11:14]))
active=[r for r in fields if not float(r['numbers'][55] or 0) and r['key_text'][:12] in contents]
CALL=re.compile(r'(?<![\w])((?:[A-Za-z_][\w]*\.)*[A-Za-z_][\w]*)\s*\(')
def summarize(rows):
 defaults=collections.defaultdict(list);hooks=collections.defaultdict(list);params=collections.Counter()
 for r in rows:
  s=r['strings'];key=r['key_text']
  if s[45].strip():defaults[s[45].strip()].append(key)
  for slot,pslot,event in [(43,31,'before'),(44,32,'after')]:
   if s[slot].strip():hooks[s[slot].strip()].append({'field':key,'event':event,'parameters':s[pslot].strip()});params[s[pslot].strip()]+=1
  
 shapes=collections.Counter()
 for uses in hooks.values():
  for use in uses:
   p=use['parameters']
   kind='no arguments' if not p else 'beans only' if all(re.fullmatch(r'(?:Global\.beans\.)?[A-Z][A-Z0-9][0-9]{4}',v.strip()) for v in p.split(',')) else 'UI/frame/event context' if re.search(r'\b(this|evt|cachedEnabledFeatures)\b',p) else 'expressions/scalars/arrays'
   shapes[kind]+=1
 inventory=[]
 for expr,uses in defaults.items():
  try:expressions.parse(expr);parsed=True
  except expressions.Unsupported:parsed=False
  calls=CALL.findall(re.sub(r'"(?:\\.|[^"\\])*"','""',expr))
  inventory.append({'expression':expr,'uses':len(uses),'fields':uses,'parseableByWeb':parsed,'callNames':calls})
 return {'fields':len(rows),'hookParameterShapes':dict(shapes),'defaultOccurrences':sum(map(len,defaults.values())),'uniqueDefaults':len(defaults),'defaultsWithCallSyntax':sum(x['uses'] for x in inventory if x['callNames']),'uniqueDefaultsWithCallSyntax':sum(bool(x['callNames']) for x in inventory),'defaultsOutsideWebParser':sum(x['uses'] for x in inventory if not x['parseableByWeb']),'uniqueDefaultsOutsideWebParser':sum(not x['parseableByWeb'] for x in inventory),'hookOccurrences':sum(map(len,hooks.values())),'uniqueHookClasses':len(hooks),'unresolvedHookClasses':[k for k in hooks if k not in classmap],'hookClasses':dict(hooks),'parameters':params.most_common(),'defaults':sorted(inventory,key=lambda x:-x['uses'])}
production_fields=query("SELECT CONCAT(moduleId,LPAD(tableId,4,'0'),RPAD(screenFormId,6,' '),screenFieldId) screenFieldKey,javaDefault,javaBeforeClass,javaAfterClass,beforeParameters,afterParameters,isIgnoreControl FROM "+REF+'.apazScreenField')
production_classes=query('SELECT javaClassId javaClassKey,javaClass,javaMethod,isStaticMethodReference FROM '+REF+'.apazJavaClass')
pc={r['javaClassKey'].strip():{k:bool(int.from_bytes(v,'big')) if isinstance(v,bytes) else v for k,v in r.items()} for r in production_classes}
prodrows=[]
for r in production_fields:
 s=['']*92;n=['0']*100
 for i,k in [(45,'javaDefault'),(43,'javaBeforeClass'),(44,'javaAfterClass'),(31,'beforeParameters'),(32,'afterParameters')]:s[i]=str(r.get(k) or '').strip()
 n[55]=str(int.from_bytes(r['isIgnoreControl'],'big') if isinstance(r['isIgnoreControl'],bytes) else int(r['isIgnoreControl'] or 0));prodrows.append({'key_text':r['screenFieldKey'].strip(),'strings':s,'numbers':n})
report={'scopeNotes':['Active means nonignored controls referenced by visible container headers or nonignored tab definitions; not a proof of menu reachability or feature/security access.','Parser acceptance is syntax coverage only, not proof that every expression/method executes in web.','Reference production metadata is read-only; current app reflects previous migrations.'],'currentAll':summarize(fields),'currentReferencedNonignored':summarize(active),'productionAll':summarize(prodrows),'productionNonignored':summarize([r for r in prodrows if not float(r['numbers'][55] or 0)]),'existingClasses':len(classes),'productionClasses':len(production_classes)}
for scope in ['currentAll','currentReferencedNonignored','productionAll','productionNonignored']:
 part=report[scope];part['hookClassDetails']={k:pc.get(k) or {'currentOnly':True} for k in part['hookClasses']};part['unresolvedInProductionClasses']=[k for k in part['hookClasses'] if k not in pc]
(ROOT/'validation/shared-call-inventory.json').write_text(json.dumps(report,indent=2,default=str)+'\n')
print(json.dumps({k:{a:b for a,b in v.items() if a not in ['defaults','hookClasses','hookClassDetails','parameters']} if isinstance(v,dict) else v for k,v in report.items()},indent=2))
