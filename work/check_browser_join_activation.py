import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
for d in m.records('AZ1002',prefix='AZ1318'):
 if any(x in d['strings'][3].lower() for x in ['fieldforkey','keymodule','keytable','columnmodule','columntable']):print(d['key_text'],d['strings'][3].strip(),d['strings'][1].strip())
for key in ['AA9068MASTER001300','M54450ANIMAT001300']:
 r=m.records('AZ1318',keys=[key])[0];print(key,json.dumps({str(i):x.strip() for i,x in enumerate(r['strings'][:20])}))
