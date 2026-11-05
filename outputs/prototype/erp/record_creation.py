"""Class-backed frame opening for Java-compatible Create and Edit tools."""
from functools import lru_cache
from . import metadata as m,native,dictionary_schema as ds
from .auth import allowed

@lru_cache(maxsize=2)
def registry(version):
 def names(table):
  spec=ds.definition(table);return native.ident(spec['sqlName']),{c['code']:native.ident(c['name']) for c in spec['columns']}
 table,c=names('AZ1036');classes={}
 for r in m.query('SELECT __legacy_key,'+c['A002']+' module_id,'+c['A003']+' table_id,'+c['A004']+' frame_id,'+c['A005']+' frame_tab,'+c['A016']+' java_method FROM '+table):
  target=str(r['module_id']).strip()+str(r['table_id']).strip().zfill(4)+str(r['frame_id']).strip() if r['module_id'] and r['table_id'] and r['frame_id'] else None
  from .screen_links import tab_number
  try:tab=tab_number(r['frame_tab'] or '')
  except ValueError:tab=None
  classes[r['__legacy_key'].strip()]={'target':target,'tab':tab,'javaMethod':str(r['java_method'] or '').strip()}
 table,c=names('AZ1039')
 frames={r['__legacy_key'].strip():{'key':r['__legacy_key'],'group':r['group_id'] or '','hidden':bool(r['hidden'])} for r in m.query('SELECT __legacy_key,'+c['A039']+' group_id,'+c['N092']+' hidden FROM '+table)}
 return classes,frames

def action(browser,tool,user,version=None):
 from .definition_cache import revision
 revision('AZ1036');revision('AZ1039')
 create=bool(float(tool['numbers'][8] or 0));kind='Create' if create else 'Edit'
 class_id=tool['strings'][9].strip()
 # Specialized commands keep their adapters; an explicit frame registration
 # supplies the target for ordinary Edit as well as Create.
 if not class_id:return None
 classes,frames=registry(version or m.epoch());row=classes.get(class_id);target=None;reason=None
 if not class_id.startswith('EDIT') and (not row or not row['target']):return None
 if not row:reason='The Java '+kind+' frame class is not registered.'
 else:
  target=row['target'];frame=frames.get(target)
  if frame:target=frame['key']
  if not target:reason='The Java '+kind+' class has no frame target.'
  elif not frame:reason='The '+kind+' editor has not been built for this table.'
  elif tool['strings'][16].strip():reason='This '+kind+' action requires a conditional Java action adapter.'
  elif tool['strings'][17].strip():reason='This '+kind+' action requires Java argument handling.'
  elif not create and row.get('javaMethod'):reason='This class also invokes a Java method that needs an action adapter.'
  elif float(tool['numbers'][3] or 0):reason='This action needs a view-only screen adapter.' if not create else 'A view-only action cannot create records.'
  elif not allowed(user['group'],frame['group']):reason='Your group cannot use this '+kind+' editor.'
  elif frame['hidden']:reason='This '+kind+' editor is hidden by its metadata.'
  elif not create and target[:6]!=browser[:6]:reason='This action requires a related-record key mapping that is not available yet.'
  if not reason:
   declaration=ds.data()['tableRows'].get(target[:6])
   spec={'role':declaration['role'],'adapter':declaration['adapter'],'allowCreate':bool(declaration['allow_create']),'access':{'write':declaration['write_policy'],'read':declaration['read_policy']}} if declaration else None
   if not spec or spec['role']=='platform':reason='Opening this editor is not available for this storage.'
   elif spec['adapter']=='columns':
    try:
     native.require_access(spec,user,'write' if create else 'read')
     if create and not spec.get('allowCreate'):reason='Creation is not enabled for this table.'
    except PermissionError as error:reason=str(error)
 descriptor={'classId':class_id,'source':'AZ1312 / AZ1036','reason':reason}
 tab=row.get('tab') if row else None
 if create:
  from .toolbar import new_record_action
  return new_record_action({**descriptor,'offerCopyLookupInJava':not bool(float(tool['numbers'][10] or 0))},target,tab)
 return {**descriptor,'kind':'frame','containerKey':target,'screen':target,'tab':tab,'create':False}


def validate_scope(state,submitted):
 from .embedded import identity
 for key,value in state.get('createScope',{}).items():
  if key in (submitted or {}):
   dictionary=m.records('AZ1002',keys=[key])[0]
   if identity(submitted[key],dictionary)!=identity(value,dictionary):raise PermissionError('The parent context cannot be changed while creating this related record.')
