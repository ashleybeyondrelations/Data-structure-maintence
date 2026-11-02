import sys,json,collections,re
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
tables=['AZ1039','AZ1439','AZ1033','AZ1333','AZ1633','AZ1339','AZ1433','AZ1533','AZ1063','AZ1069','AZ1342']
rows={t:m.records(t) for t in tables};dictionary=m.records('AZ1002');defs={r['key_text']:r for r in dictionary};screens={r['key_text'] for r in rows['AZ1033']};frames={r['key_text'] for r in rows['AZ1039']}
linked=set();missing=[]
for r in rows['AZ1039']:
 if r['strings'][15].strip():
  target=r['key_text'][:6]+r['strings'][15].strip();linked.add(target)
  if target not in screens:missing.append({'frame':r['key_text'],'screen':target,'role':'header'})
for r in rows['AZ1439']:
 if r['key_text'][:12] in frames:
  target=''.join(v.strip() for v in r['strings'][11:14]);linked.add(target)
  if target not in screens:missing.append({'frame':r['key_text'][:12],'screen':target,'role':'tab'})
fields=[r for r in rows['AZ1333'] if r['key_text'][:12] in linked&screens]
effective=[];counts=collections.Counter();lookup_modules=collections.Counter();examples=collections.defaultdict(list)
for r in fields:
 s,n=r['strings'],r['numbers'];key=''.join(v.strip() for v in s[2:5]);d=defs.get(key);control=s[30].strip() or (d['strings'][29].strip() if d else '')
 if float(n[55] or 0):counts['ignoredFields']+=1;continue
 effective.append(r);counts['controls:'+control]+=1
 for label,index in [('focusGainedHooks',43),('focusLostHooks',44),('javaDefaults',45),('javaVisibilityConditions',48),('featureTaggedFields',64)]:
  if s[index].strip():
   counts[label]+=1
   if len(examples[label])<5:examples[label].append({'screen':r['key_text'][:12],'field':r['key_text'],'label':s[8].strip() or s[1].strip()})
 if d:
  target=s[40].strip()+s[41].strip() if s[41].strip() not in ('','0000') else ''.join(v.strip() for v in d['strings'][17:19])
  if re.fullmatch('[A-Z0-9]{2}[0-9]{4}',target) and target[2:]!='0000':
   counts['relatedFields']+=1;lookup_modules[target[:2]]+=1
   if not re.fullmatch('[A-Z]{2}[0-9]{4}',target):counts['relatedFieldsRejectedByLetterOnlyModuleRegex']+=1
 if not d:counts['fieldsWithoutDictionaryDefinition']+=1
 if float(n[52] or 0)==0:counts['staticallyDisabledFields']+=1
 for label,index in [('dataXConfigured',1),('dataYConfigured',2),('descriptionXConfigured',4),('descriptionYConfigured',5),('labelXConfigured',7),('labelYConfigured',8),('dataFontSizeConfigured',27)]:
  if float(n[index] or 0):counts[label]+=1
 for label,indices in [('labelFontOrColor',[50,51,52]),('dataFontOrColor',[55,56,57]),('descriptionFontOrColor',[60,61,62])]:
  if any(s[i].strip() for i in indices):counts[label]+=1
objects=[r for r in rows['AZ1633'] if r['key_text'][:12] in linked&screens]
object_flags={str(i):{'field':defs.get('AZ1633N'+str(i).zfill(3),{}).get('strings',['',''])[1].strip(),'records':sum(float(r['numbers'][i] or 0)!=0 for r in objects)} for i in [4,5,6,7,8,9,10,15,16]}
metadata_fields={t:[{'id':d['key_text'],'label':d['strings'][1].strip(),'sqlName':d['strings'][3].strip()} for d in dictionary if d['key_text'].startswith(t)] for t in ['AZ1039','AZ1439','AZ1333','AZ1633','AZ1339','AZ1433','AZ1533']}
report={'scope':'Canonical imported metadata, all declared containers and content linked to them; not a claim that every definition is used or valid in production','tableCounts':{t:len(rs) for t,rs in rows.items()},'linkedContentScreens':len(linked&screens),'unlinkedContentScreens':len(screens-linked),'missingContentReferences':missing,'connectedFieldRecords':len(fields),'nonIgnoredConnectedFieldRecords':len(effective),'controlCounts':{k[9:]:v for k,v in counts.items() if k.startswith('controls:')},'fieldCapabilities':{k:v for k,v in counts.items() if not k.startswith('controls:')},'lookupModuleCounts':dict(lookup_modules),'connectedObjectRecords':len(objects),'objectFlags':object_flags,'featureTaggedTabs':sum(bool(r['strings'][20].strip()) for r in rows['AZ1439'] if r['key_text'][:12] in frames),'configuredFrameSizes':sum(float(r['numbers'][22] or 0)!=0 and float(r['numbers'][23] or 0)!=0 for r in rows['AZ1039']),'examples':dict(examples),'metadataFieldCatalog':metadata_fields}
report.update(containersWithoutSameNamedContentScreen=len(frames-screens),sameNamedContentScreenExamples=sorted(frames-screens)[:6],connectedFrameButtonRecords=sum(r['key_text'][:12] in frames for r in rows['AZ1339']),connectedTabRecords=sum(r['key_text'][:12] in frames for r in rows['AZ1439']))
Path('outputs/java-screen-gap-inventory.json').write_text(json.dumps(report,indent=2));print(json.dumps({k:v for k,v in report.items() if k not in ('metadataFieldCatalog','missingContentReferences','examples')},indent=2));print('Missing content references',len(missing))
