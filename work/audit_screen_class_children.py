import sys,json,collections
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query
from migrate_c5 import keydefs,tuplekey
p=json.load(open('work/screen-class-consumer-audit.json'));screen={r['id'] for r in p['screenClasses']};classes={r['key_text'].strip():r for r in m.records('AZ1036')}
for key in list(screen)[:4]:
 r=classes[key];print('SAMPLE',key,{str(i):r['strings'][i].strip() for i in [2,3,4,5,7,8,9,10,15,16]})
for table in ['AZ1136','AZ1236','AZ1336']:
 defs=m.records('AZ1002',prefix=table);keydef=next((d for d in keydefs(defs) if ''.join(v.strip() for v in d['strings'][17:19])=='AZ1036'),None);matches=[]
 if keydef:
  start=int(float(keydef['numbers'][3]))-1;width=int(float(keydef['numbers'][4]))
  for source in query('SELECT id,path,row_count FROM sources WHERE table_id=%s',(table,)):
   rows=query('SELECT key_text FROM legacy_records WHERE source_id=%s',(source['id'],));matches.extend({'sourceId':source['id'],'record':r['key_text']} for r in rows if r['key_text'][start:start+width].strip() in screen)
 print('CHILD',table,'description',m.records('AZ1001',keys=[table])[0]['strings'][1].strip(),'count',len(matches),'examples',matches[:3])
self_mismatch=[];swap_retained=[]
for c in p['consumers']:
 target=next(x for x in p['screenClasses'] if x['id']==c['legacyClass'])
 if c['field']=='AZ1039A006' and c['record'].strip()!=target['module']+target['table']+target['container']:self_mismatch.append(c)
 if c['field']=='AZ1036A010' and c['record'].strip() not in screen:swap_retained.append(c)
print('FRAME_SELF_MISMATCH',len(self_mismatch),self_mismatch[:3]);print('RETAINED_SWAP',len(swap_retained),swap_retained[:3])
print('Modules',query('SELECT id,path,row_count,revision FROM sources WHERE table_id=%s',('AZ1036',)))
