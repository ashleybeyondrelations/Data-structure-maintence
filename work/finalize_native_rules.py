import sys,json
sys.path.insert(0,'outputs/prototype')
from erp import native,metadata as m
from erp.db import connect,ROOT
from register_native import Registrar
spec=native.definition('AZ1790');field=next(c['field'] for c in spec['columns'] if c['name']=='parameters');row=m.records('AZ1002',keys=[field])[0];d=json.loads(row['strings'][58])
if d.get('jsonType')!='object':
 d['jsonType']='object';row['strings'][58]=json.dumps(d)
 with connect() as db,db.cursor() as q:
  db.begin()
  try:r=Registrar(q);r.put('AZ1002',row,replace=True);transitions=r.finish();db.commit()
  except BaseException:db.rollback();raise
 path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(path.read_text());manifest['tables'].extend(transitions);path.write_text(json.dumps(manifest,indent=2))
 print('Declared JSON object validation for menu launch parameters.')
