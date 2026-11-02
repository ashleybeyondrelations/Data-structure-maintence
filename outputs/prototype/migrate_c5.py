"""C5 migration entry point and legacy dictionary helpers.

Only single-part C5 owners allocate IDs. Multipart C5 components remain numeric.
The implementation lives in correct_child_keys.py; imported bytes are preserved.
"""
import re
from erp import metadata as m
IDENT=re.compile(r'[A-Za-z_][A-Za-z0-9_]{0,63}')
def valid(name):return bool(IDENT.fullmatch(name))
def code(d):return d['key_text'][6:]
def target(d):return ''.join(v.strip() for v in d['strings'][17:19])
def keydefs(fields):return sorted((d for d in fields if re.fullmatch('C[0-9]{3}',code(d))),key=code)
def owner(table,fields):return next((d for d in keydefs(fields) if d['strings'][2].strip()=='C5' and target(d) in ['',table]),None)
def tuplekey(key,fields):return tuple(key[int(float(d['numbers'][3]))-1:int(float(d['numbers'][3]))-1+int(float(d['numbers'][4]))].strip() for d in keydefs(fields))
def expression(d):
 b=m.slot(d['key_text'],d)
 if not b:return None
 if b['kind']=='key':return f"SUBSTRING(r.key_text,{b['start']+1},{b['length']})" if b['length'] else 'r.key_text'
 return f"JSON_UNQUOTE(JSON_EXTRACT(r.{b['kind']},'$[{b['index']}]'))"
def columns(fields):
 used={'__row_id','__legacy_hash','__legacy_key'};result={};renamed=[]
 for d in fields:
  if not re.fullmatch('[ANC][0-9]{3}',code(d)):continue
  original=d['strings'][3].strip();name=original or 'legacy_'+code(d)
  if not valid(name):name=re.sub('[^A-Za-z0-9_]','_',name)[:54]+'_'+code(d)
  if name.casefold() in used:name=name[:55]+'_'+code(d)
  if name.casefold() in used:raise ValueError('Duplicate SQL column '+d['key_text'])
  used.add(name.casefold());result[code(d)]=name
  if original and name!=original:renamed.append({'field':d['key_text'],'original':original,'column':name})
 return result,renamed

def migrate():
 """Use the corrected single-key/compound-key migration for all future runs."""
 from erp.sql_storage import catalog
 if catalog():raise ValueError('SQL table migration is complete. Legacy projection rebuilds cannot replace authoritative SQL tables.')
 from retire_legacy_notes_trace import run as retire
 retire()
 from correct_child_keys import repair
 repair()
 from apply_related_read_policy import run as apply_related_sources
 result=apply_related_sources()
 retire()
 return result
if __name__=='__main__':migrate()
