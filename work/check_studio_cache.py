import sys,json,copy
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,studio_actions
from erp.db import query,connect
key='WEB:SCREEN:EDIT';source=m.source('AZ1036');row=query('SELECT key_text,strings,raw_record FROM legacy_records WHERE source_id=%s AND TRIM(key_text)=%s',(source['id'],key))[0]
original=row['strings'];values=json.loads(original) if isinstance(original,str) else original;changed=copy.deepcopy(values);changed[16]='unimplementedCacheProbe'
tool={'strings':['']*20};tool['strings'][9]=key;user={'studio':True};before=m.epoch();assert studio_actions.action('AZ1039VISUAL',tool,user)['reason'] is None
try:
 with connect() as db,db.cursor() as q:q.execute('UPDATE legacy_records SET strings=%s WHERE source_id=%s AND key_text=%s',(json.dumps(changed),source['id'],row['key_text']))
 during=m.epoch();assert during!=before;assert studio_actions.action('AZ1039VISUAL',tool,user)['reason'] is not None
finally:
 with connect() as db,db.cursor() as q:q.execute('UPDATE legacy_records SET strings=%s,raw_record=%s WHERE source_id=%s AND key_text=%s',(original,row['raw_record'],source['id'],row['key_text']))
after=m.epoch();assert after!=before;assert studio_actions.action('AZ1039VISUAL',tool,user)['reason'] is None
result={'passed':True,'databaseClassEditsInvalidateCache':True,'unsupportedMethodRejected':True,'originalClassRestored':True};Path('outputs/studio-wiring-cache-check.json').write_text(json.dumps(result,indent=2)+'\n');print('PASS: SQL class changes invalidate the catalog; unsupported methods are blocked; original class restored.')
