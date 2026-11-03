"""Java-compatible frame-class Create: blank form now, insert only on Save."""
from functools import lru_cache
from . import metadata as m,native,dictionary_schema as ds
from .auth import allowed

@lru_cache(maxsize=2)
def registry(version):
 def names(table):
  spec=ds.definition(table);return native.ident(spec['sqlName']),{c['code']:native.ident(c['name']) for c in spec['columns']}
 table,c=names('AZ1036');classes={}
 for r in m.query('SELECT __legacy_key,'+c['A002']+' module_id,'+c['A003']+' table_id,'+c['A004']+' frame_id FROM '+table):
  target=str(r['module_id']).strip()+str(r['table_id']).strip().zfill(4)+str(r['frame_id']).strip() if r['module_id'] and r['table_id'] and r['frame_id'] else None
  classes[r['__legacy_key'].strip()]={'target':target}
 table,c=names('AZ1039')
 frames={r['__legacy_key'].strip():{'key':r['__legacy_key'],'group':r['group_id'] or '','hidden':bool(r['hidden'])} for r in m.query('SELECT __legacy_key,'+c['A039']+' group_id,'+c['N092']+' hidden FROM '+table)}
 return classes,frames

def action(browser,tool,user,version=None):
 if not float(tool['numbers'][8] or 0):return None
 class_id=tool['strings'][9].strip()
 # Custom Java business commands and Clone keep their dedicated adapters.
 if not class_id:return None
 classes,frames=registry(version or m.epoch());row=classes.get(class_id);target=None;reason=None
 if not class_id.startswith('EDIT') and (not row or not row['target']):return None
 if not row:reason='The Java Create frame class is not registered.'
 else:
  target=row['target']
  frame=frames.get(target)
  if frame:target=frame['key']
  if not target:reason='The Java Create class has no frame target.'
  elif not frame:reason='The Create editor has not been built for this table.'
  elif tool['strings'][16].strip():reason='This Create action requires a conditional Java action adapter.'
  elif tool['strings'][17].strip():reason='This Create action requires Java argument handling.'
  elif float(tool['numbers'][3] or 0):reason='A view-only action cannot create records.'
  elif not allowed(user['group'],frame['group']):reason='Your group cannot use this Create editor.'
  elif frame['hidden']:reason='This Create editor is hidden by its metadata.'
  if not reason:
   row=ds.data()['tableRows'].get(target[:6])
   spec={'role':row['role'],'adapter':row['adapter'],'allowCreate':bool(row['allow_create']),'access':{'write':row['write_policy']}} if row else None
   if not spec or spec['role']=='platform':reason='Creation is not available for this storage.'
   elif spec['adapter']=='columns':
    try:
     native.require_access(spec,user,'write')
     if not spec.get('allowCreate'):reason='Creation is not enabled for this table.'
    except PermissionError as error:reason=str(error)
 from .toolbar import new_record_action
 descriptor=new_record_action({'classId':class_id,'source':'AZ1312 / AZ1036','reason':reason,'offerCopyLookupInJava':not bool(float(tool['numbers'][10] or 0))},target)
 return descriptor


def validate_scope(state,submitted):
 from .embedded import identity
 for key,value in state.get('createScope',{}).items():
  if key in (submitted or {}):
   dictionary=m.records('AZ1002',keys=[key])[0]
   if identity(submitted[key],dictionary)!=identity(value,dictionary):raise PermissionError('The parent context cannot be changed while creating this related record.')
