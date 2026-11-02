import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
classes={r['key_text'].strip():r for r in m.records('AZ1036')};screen_classes={k:r for k,r in classes.items() if r['strings'][4].strip()};refs=[r for r in m.records('AZ1002') if ''.join(v.strip() for v in r['strings'][17:19])=='AZ1036'];print('Classes',len(classes),'screen launch',len(screen_classes),'mixed',sum(bool(r['strings'][15].strip() or r['strings'][16].strip()) for r in screen_classes.values()));print('Reference fields',len(refs))
for r in refs:print(r['key_text'],r['strings'][1].strip(),r['strings'][3].strip())
by_table=collections.defaultdict(list)
for d in refs:by_table[d['key_text'][:6]].append(d)
consumers=[]
for table,defs in by_table.items():
 sources=query('SELECT id,path FROM sources WHERE table_id=%s AND status=%s',(table,'complete'))
 for source in sources:
  for row in query("SELECT key_hash,key_text,strings FROM legacy_records WHERE source_id=%s AND JSON_TYPE(strings)='ARRAY'",(source['id'],)):
   s=json.loads(row['strings']) if isinstance(row['strings'],str) else row['strings']
   for d in defs:
    code=d['key_text'][6:]
    if code.startswith('A'):
     i=int(code[1:]);value=s[i].strip() if len(s)>i else ''
     if value in screen_classes:consumers.append({'sourceId':source['id'],'source':source['path'],'record':row['key_text'],'field':d['key_text'],'label':d['strings'][1].strip(),'legacyClass':value})
summary=collections.Counter(x['field'] for x in consumers);print('Consumer counts',dict(summary));print('Total',len(consumers));Path('work/screen-class-consumer-audit.json').write_text(json.dumps({'screenClasses':[{'id':k,'module':r['strings'][2].strip(),'table':r['strings'][3].strip(),'container':r['strings'][4].strip(),'tab':r['strings'][5].strip(),'javaClass':r['strings'][15].strip(),'javaMethod':r['strings'][16].strip()} for k,r in screen_classes.items()],'consumers':consumers,'summary':dict(summary)},indent=2))
