import re,json,collections,ast
from pathlib import Path
root=Path.cwd();fields={r['field'] for r in json.load(open('outputs/na-generator-retirement.json'))['relabels']};hits=collections.defaultdict(list)
def add(key,kind,p,line,code):
 if key in fields:hits[key].append({'kind':kind,'path':str(p.relative_to(root)),'line':line,'code':code.strip()[:650]})
def strip_comments(text):
 out=list(text);i=0;quote=None
 while i<len(text):
  if quote:
   if text[i]=='\\':i+=2;continue
   if text[i]==quote:quote=None
  elif text[i] in '\"\'':quote=text[i]
  elif text[i:i+2]=='//':
   end=text.find('\n',i);end=len(text) if end<0 else end
   for j in range(i,end):out[j]=' '
   i=end;continue
  elif text[i:i+2]=='/*':
   end=text.find('*/',i+2);end=len(text) if end<0 else end+2
   for j in range(i,end):
    if text[j]!='\n':out[j]=' '
   i=end;continue
  i+=1
 return ''.join(out)
javafiles=list((root/'work/na-java-source').rglob('*.java'))
for p in javafiles:
 text=strip_comments(p.read_text(errors='replace'));aliases=collections.defaultdict(set)
 for mt in re.finditer(r'\bbean([A-Z][A-Z0-9]{5})\s+([A-Za-z_$][\w$]*)',text):aliases[mt[2]].add(mt[1])
 own=re.fullmatch(r'bean([A-Z][A-Z0-9]{5})\.java',p.name)
 for n,line in enumerate(text.splitlines(),1):
  if own:
   for mt in re.finditer(r'\b(?:public|private|protected)\s+[\w.<>, ?]+\s+([AN]\d{3})\s*(?:=|;|,)',line):add(own[1]+mt[1],'java_bean_declaration',p,n,line)
  for mt in re.finditer(r'\b([A-Za-z_$][\w$]*)\s*\.\s*([AN]\d{3})\b',line):
   if re.fullmatch('[A-Z][A-Z0-9]{5}',mt[1]):add(mt[1]+mt[2],'java_direct_value_access',p,n,line)
   for table in aliases.get(mt[1],[]):add(table+mt[2],'java_typed_alias_access' if len(aliases[mt[1]])==1 else 'java_ambiguous_alias_candidate',p,n,line)
   if mt[1]=='this' and own:add(own[1]+mt[2],'java_this_value_access',p,n,line)
  for mt in re.finditer(r'getSqlName\(\s*"([A-Z][A-Z0-9]{5})"\s*,\s*"([AN]\d{3})"',line):add(mt[1]+mt[2],'java_sql_name_lookup',p,n,line)
  for mt in re.finditer(r'(?<![A-Z0-9])([A-Z][A-Z0-9]{5})([AN]\d{3})(?!\d)',line):add(mt[1]+mt[2],'java_identifier_or_string_reference',p,n,line)
  for mt in re.finditer(r'\b([A-Za-z_$][\w$]*)\s*\.\s*(?:get|set|read|write|value|setField|getField|setValue|getValue)\w*\(\s*"([AN]\d{3})"',line):
   for table in aliases.get(mt[1],[]):add(table+mt[2],'java_reflective_access_candidate',p,n,line)
appfiles=[]
for p in (root/'outputs/prototype').rglob('*'):
 if p.suffix not in ['.py','.js'] or p.name.startswith('test_') or '__pycache__' in p.parts:continue
 # Audit only application/runtime and active schema generation, excluding one-off cleanup reports.
 if p.parent==root/'outputs/prototype' and p.name not in ['server.py','migrate_c5.py','correct_child_keys.py','generate_menus.py','register_native.py']:continue
 appfiles.append(p);text=p.read_text(errors='replace')
 for n,line in enumerate(text.splitlines(),1):
  for mt in re.finditer(r'(?<![A-Z0-9])([A-Z][A-Z0-9]{5})[.]?([AN]\d{3})(?!\d)',line):add(mt[1]+mt[2],'app_explicit_field_reference',p,n,line)
 if p.suffix=='.py':
  tree=ast.parse(text)
  for node in ast.walk(tree):
   if not isinstance(node,(ast.FunctionDef,ast.AsyncFunctionDef)):continue
   constants={x.value for x in ast.walk(node) if isinstance(x,ast.Constant) and isinstance(x.value,str)}
   tables={x for x in constants if re.fullmatch('[A-Z][A-Z0-9]{5}',x)};codes={x for x in constants if re.fullmatch(r'[AN]\d{3}',x)}
   for table in tables:
    for code in codes:add(table+code,'app_function_context_candidate',p,node.lineno,node.name)
summary={'fields':452,'javaFiles':len(javafiles),'appSourceFiles':len(appfiles),'byKind':{kind:{'fields':sum(any(h['kind']==kind for h in hs) for hs in hits.values()),'occurrences':sum(h['kind']==kind for hs in hits.values() for h in hs)} for kind in sorted({h['kind'] for hs in hits.values() for h in hs})},'anySourceReferenceFields':len(hits),'noMatchedReferenceFields':452-len(hits)}
report={'summary':summary,'fields':dict(sorted(hits.items())),'limits':['Static source audit, not an execution trace.','Typed aliases are file-level; ambiguous aliases are candidates, not proven matches.','Metadata-driven generic access is reported separately in retained-452-breakdown.json.','Reflection and computed field IDs can require runtime tracing. No whole-file table/code cross-products were counted as confirmed use.']}
Path('outputs/retained-452-code-usage.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(summary,indent=2))
for key,hs in sorted(hits.items()):print(key,[(h['kind'],h['path'],h['line']) for h in hs[:4]])
