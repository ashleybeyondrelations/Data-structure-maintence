"""Metadata-defined focus calls into a bounded directory of trusted Python modules."""
import copy,importlib,inspect,re
from pathlib import Path
from . import metadata as m,native,dictionary_schema as ds,frames,controls
ROOT=Path(__file__).resolve().parents[1]/'backend_methods'
class RecordObject(dict):
 def __init__(self,values,is_new):super().__init__(values);self.is_new=is_new

def resolve(class_id):
 rows=m.records('AZ1036',keys=[class_id.ljust(60)])
 if not rows:return None
 s=rows[0]['strings'];path=s[90].strip() if len(s)>90 else '';method=s[91].strip() if len(s)>91 else ''
 if not re.fullmatch(r'backend_methods(?:\.[A-Za-z][A-Za-z0-9_]*)+',path) or not re.fullmatch(r'[A-Za-z][A-Za-z0-9_]*',method):return None
 module_path=path;class_name=None
 target=ROOT.joinpath(*module_path.split('.')[1:]).with_suffix('.py')
 if not target.is_file():
  module_path,class_name=path.rsplit('.',1);target=ROOT.joinpath(*module_path.split('.')[1:]).with_suffix('.py')
 if not target.is_file() or not target.resolve().is_relative_to(ROOT.resolve()):return None
 importlib.invalidate_caches()
 try:module=importlib.import_module(module_path)
 except ModuleNotFoundError as error:
  if error.name==module_path:return None
  raise
 owner=getattr(module,class_name,None) if class_name else module
 if class_name and (not inspect.isclass(owner) or owner.__module__!=module_path):return None
 fn=getattr(owner,method,None)
 return fn if callable(fn) and (inspect.isfunction(fn) or inspect.ismethod(fn)) and fn.__module__==module_path else None

def focus(frame,user,body,selected_records=None):
 fid=body.get('field');field=next((f for sm in frame['screens'].values() for f in sm['fields'] if f['id']==fid),None)
 if not field:raise ValueError('Unknown focus field.')
 hook=field.get('afterCall') or {};fn=resolve(hook.get('classId','')) if hook.get('classId') else None
 if not fn:return {'called':False,'changes':{}}
 evaluated=frames.run(frame,user,str(body.get('key','')),body.get('values'),event='change',selected=body.get('selectedPanel'),previous_keys=body.get('recordKeys'),_selected_records=selected_records,_temporary_objects=body.get('temporaryObjects'))
 state=evaluated['controls'].get(fid,{})
 if not state.get('visible') or not state.get('enabled'):raise PermissionError('This field cannot invoke its focus method.')
 # Pass parameters name SQL objects, never executable expressions or client objects.
 names=[p.strip() for p in hook.get('parameters','').split(',') if p.strip()]
 if not names or len(names)>16 or any(not re.fullmatch('[A-Za-z][A-Za-z0-9_]*',p) for p in names):return {'called':False,'changes':{}}
 tables={t for t in evaluated['recordKeys']};specs={ds.definition(t)['sqlName']:ds.definition(t) for t in tables if ds.definition(t)}
 if any(n not in specs for n in names):return {'called':False,'changes':{}}
 objects=[];before=[]
 for name in names:
  spec=specs[name];table=spec['table'];key=evaluated['recordKeys'].get(table);record=None
  if key:
   ns=native.definition(table)
   record=native.get(table,key,user) if ns else next(iter(m.records(table,keys=[key])),None)
  values={};dictionary={r['key_text'][6:]:r for r in m.records('AZ1002',prefix=table)}
  for c in spec['columns']:
   code=c['code'];fk=table+code
   if m.sensitive({'name':c['name'],'label':c.get('label','')}):continue
   value=evaluated['values'].get(fk)
   if fk not in evaluated['values']:value=record['native'].get(c['name']) if record and 'native' in record else frames.field_value(record,m.slot(fk,dictionary.get(code))) if record else ''
   values[c['name']]=value
  objects.append(RecordObject(values,not bool(key)));before.append(copy.deepcopy(values))
 returned=fn(*objects)
 if returned is not None:
  if len(objects)==1 and isinstance(returned,dict):objects=[returned]
  else:raise ValueError('Backend methods must mutate passed objects or return one object.')
 changes={}
 fields={f['key']:f for sm in frame['screens'].values() for f in sm['fields'] if not f['sensitive'] and not f['ignored']}
 for name,obj,old in zip(names,objects,before):
  spec=specs[name]
  for c in spec['columns']:
   col=c['name'];fk=spec['table']+c['code']
   if col not in obj or obj[col]==old.get(col):continue
   f=fields.get(fk)
   if not f:raise ValueError('Backend changed a field that is not bound on this screen: '+fk)
   if not any(evaluated['controls'].get(ff['id'],{}).get('enabled') for sm in frame['screens'].values() for ff in sm['fields'] if ff['key']==fk):raise PermissionError('Backend changed a noneditable field: '+fk)
   changes[fk]=controls.validate(f,obj[col])
 return {'called':True,'changes':changes}
