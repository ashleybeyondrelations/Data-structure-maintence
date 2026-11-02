"""Parse the stylesheets in HTML load order; report cascade candidates, not bugs.
Install audit-only dependencies from work/css-audit-requirements.txt.
"""
from pathlib import Path
from html.parser import HTMLParser
from collections import defaultdict,Counter
import json,re,sys
import tinycss2,cssselect2
ROOT=Path('outputs/prototype/web')
class Links(HTMLParser):
 def __init__(self):super().__init__();self.files=[]
 def handle_starttag(self,tag,attrs):
  a=dict(attrs)
  if tag=='link' and a.get('rel')=='stylesheet':self.files.append(a['href'])
links=Links();links.feed((ROOT/'index.html').read_text())
errors=[];selector_errors=[];selector_limitations=[];rules=[];imports=[];empty=[]
def walk(nodes,file,context=()):
 for rule in nodes:
  if rule.type=='error':errors.append({'file':file,'line':rule.source_line,'message':rule.message});continue
  if rule.type=='at-rule':
   head='@'+rule.lower_at_keyword+' '+tinycss2.serialize(rule.prelude).strip()
   if rule.lower_at_keyword=='import':imports.append({'file':file,'line':rule.source_line,'rule':head})
   if rule.content is not None:
    nested=tinycss2.parse_rule_list(rule.content,skip_comments=True,skip_whitespace=True)
    if not nested:empty.append({'file':file,'line':rule.source_line,'context':head})
    walk(nested,file,context+(head,))
  if rule.type!='qualified-rule':continue
  selector=tinycss2.serialize(rule.prelude).strip()
  try:cssselect2.compile_selector_list(selector)
  except cssselect2.SelectorError as e:
   target=selector_limitations if '::backdrop' in selector else selector_errors
   target.append({'file':file,'line':rule.source_line,'selector':selector,'message':str(e)})
  ds=[]
  for d in tinycss2.parse_declaration_list(rule.content,skip_comments=True,skip_whitespace=True):
   if d.type=='error':errors.append({'file':file,'line':d.source_line,'message':d.message})
   if d.type=='declaration':ds.append({'property':d.lower_name,'value':tinycss2.serialize(d.value).strip(),'important':d.important,'line':d.source_line})
  rules.append({'file':file,'line':rule.source_line,'selector':selector,'context':context,'declarations':ds})
for name in links.files:walk(tinycss2.parse_stylesheet((ROOT/name).read_text(),skip_comments=True,skip_whitespace=True),name)
# Split comma lists using tokens, so commas inside :is/:has never split selectors.
def selectors(text):
 groups=['']
 for t in tinycss2.parse_component_value_list(text):
  if t.type=='literal' and t.value==',':groups.append('')
  else:groups[-1]+=tinycss2.serialize([t])
 return [x.strip() for x in groups]
by=defaultdict(list);vars_defined=set();vars_used=set();colors=Counter()
for r in rules:
 for d in r['declarations']:
  if d['property'].startswith('--'):vars_defined.add(d['property'])
  vars_used.update(re.findall(r'var\(\s*(--[\w-]+)',d['value']))
  colors.update(re.findall(r'#[0-9a-fA-F]{3,8}\b',d['value']))
  for selector in selectors(r['selector']):by[(tuple(r['context']),selector,d['property'])].append({'file':r['file'],**d})
conflicts=[{'context':k[0],'selector':k[1],'property':k[2],'declarations':v} for k,v in by.items() if len({(d['value'],d['important']) for d in v})>1]
redundant=[{'context':k[0],'selector':k[1],'property':k[2],'declarations':v} for k,v in by.items() if len(v)>1 and len({(d['value'],d['important']) for d in v})==1]
runtime_vars=set()
for js in ROOT.glob('*.js'):runtime_vars.update(re.findall(r'''setProperty\(['"](--[\w-]+)['"]''',js.read_text()))
report={'runtimeDefinedVariables':sorted(runtime_vars),'selectorParserLimitations':selector_limitations,'stylesheets':links.files,'rules':len(rules),'parseErrors':errors,'selectorErrors':selector_errors,'emptyAtRules':empty,'imports':imports,'unresolvedVariables':sorted(vars_used-vars_defined-runtime_vars),'conflictingDeclarations':conflicts,'redundantDeclarations':redundant,'breakpoints':sorted({c for r in rules for c in r['context'] if c.startswith('@media')}),'colors':dict(colors.most_common()),'interpretation':'Conflicts are same-selector/property in the same at-rule context. Responsive, authored metadata geometry, editor affordances and scoped component overrides require review; findings alone are not defects.'}
path=Path(sys.argv[1] if len(sys.argv)>1 else 'outputs/site-css-audit.json');path.write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps({k:report[k] for k in ['stylesheets','rules','parseErrors','selectorErrors','unresolvedVariables']}))
print('Conflicting selector/property groups:',len(conflicts),'redundant groups:',len(redundant))
for r in conflicts:print(r['context'],r['selector'],r['property'],' => '.join(x['value'] for x in r['declarations']))
