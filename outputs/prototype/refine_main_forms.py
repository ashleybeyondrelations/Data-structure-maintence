"""Refine MAIN metadata with ordinary screens/tabs/fields/lookups; no runtime changes.

Dry-run by default. Apply takes a full metadata backup, checks the revision and
preserves original records as inactive definitions. Existing field hooks/defaults
are copied intact. No AZ1001/AZ1002 schema or legacy UI records are edited.
"""
import argparse,copy,hashlib,json,re
from pathlib import Path
from collections import Counter
from erp import metadata as m,positioning
from erp.db import connect
from register_native import Registrar
from install_main_workspace import TITLES,GROUPS,CHILDREN

TABLES=['AZ1033','AZ1039','AZ1333','AZ1439','AZ1633','AZ1018','AZ1003','AZ1012','AZ1318','AZ1303']
HEAD={'AZ1001':['A001','A003','N027'],'AZ1002':['A001','A003','A002'],
      'AZ1339':['A002'],'AZ1312':['A002'],'MF4317':['A001','A002','A003','A004']}
CHILD_GROUPS={
 'AZ1001':[('Fields',['AZ1002']),('Views',['AZ1018','AZ1003']),('Screens',['AZ1039','AZ1033']),('Rules',['AZ1004','AZ1005']),('Actions',['AZ1012'])],
 'AZ1018':[('Columns',['AZ1318']),('Actions',['AZ1918'])],
 'AZ1003':[('Columns',['AZ1303'])], 'AZ1039':[('Tabs',['AZ1439']),('Buttons',['AZ1339'])],
 'AZ1033':[('Fields',['AZ1333']),('Objects',['AZ1633'])],
 'AZ1012':[('Tools',['AZ1312'])],'AZ1004':[('Rules',['AZ1504'])],
 'AZ1005':[('Rules',['AZ1505'])],'MF4017':[('Items',['MF4317'])]}
LISTS={
 'AZ1001':'A001 C000 C001 A003 N027','AZ1002':'A001 C002 A003 A002 N002 N005',
 'AZ1004':'A001 C002 A002 A003 N005','AZ1005':'A001 C002',
 'AZ1018':'A001 C002 A004 A005 A027','AZ1003':'A001 C002 A004 A005 N018 N019',
 'AZ1303':'A003 C003 A008 A009 A002 N004','AZ1318':'A008 C003 A002 A003 A004 N017',
 'AZ1039':'A001 C002 A015 A006 N003','AZ1033':'A001 C002 N016 N017',
 'AZ1439':'A002 N044 C003 A011 A012 A013 N000','AZ1333':'A008 N055 C003 A002 A003 A004',
 'AZ1633':'A001 N020 C003 N005 A010 A011 A012','AZ1339':'A002 C003 A020 A014',
 'AZ1012':'A001 C002 N002','AZ1312':'A002 C003 A009 A090 N008',
 'AZ1036':'A001 C000 A090 A091 A015 A016','MF4017':'A001 C000 A002 A003',
 'MF4317':'A001 C001 A002 A003 A004 A007','AZ1504':'A001 C003 A002 A003 A004 A009',
 'AZ1918':'A001 C003 A002 A004 N004','AZ1505':'A001 C003 A002 A003 A004 A005'}
LABELS={
 'AZ1001A001':'Description','AZ1002A001':'Description','AZ1002A002':'Field type',
 'AZ1002A016':'SQL data type','AZ1002N002':'Length','AZ1002N005':'Decimal places',
 'AZ1002N003':'Substring start','AZ1002N004':'Substring length',
 'AZ1333A002':'Field module','AZ1333A003':'Field table','AZ1333A004':'Field',
 'AZ1333A040':'Lookup module','AZ1333A041':'Lookup table','AZ1333A042':'Lookup',
 'AZ1333A068':'Key source module','AZ1333A069':'Key source table',
 'AZ1333A013':'Vertical panel','AZ1333A014':'Horizontal panel','AZ1333N055':'Ignore control',
 'AZ1318A002':'Source module','AZ1318A003':'Source table','AZ1318A004':'Source field',
 'AZ1318A008':'Heading','AZ1318A013':'Key source module','AZ1318A014':'Key source table',
 'AZ1303A008':'Source module','AZ1303A009':'Source table','AZ1303A002':'Source field','AZ1303A003':'Heading',
 'AZ1439A011':'Content module','AZ1439A012':'Content table','AZ1439A013':'Content frame',
 'AZ1633A010':'Child module','AZ1633A011':'Child table','AZ1633A012':'Lookup','AZ1633A014':'Editor',
 'AZ1039A001':'Description','AZ1039A015':'Header content','AZ1039A006':'Frame class',
 'AZ1033A001':'Description','AZ1339A002':'Caption','AZ1312A002':'Caption',
 'AZ1312A009':'Class call','AZ1312A017':'Call parameters','AZ1312A090':'Toolbar tab',
 'MF4317A001':'Title','MF4317A002':'Browser module','MF4317A003':'Browser table','MF4317A004':'Browser','MF4317A007':'Index',
 'AZ1036C000':'Class ID','AZ1036A015':'Java class','AZ1036A016':'Java method',
 'AZ1039C002':'Container ID','AZ1033C002':'Content ID','AZ1333C002':'Content ID',
 'AZ1633C002':'Content ID','AZ1439C002':'Container ID','AZ1339C002':'Container ID',
 'MF4017C000':'Production view','MF4317C000':'Production view','MF4317C001':'Item ID',
 'AZ1036A090':'Backend code path','AZ1036A091':'Backend method'}
GUIDES={
 'AZ1001':['Save definition → Setup keys / Add Field → Update schema → Build interface.',
           'Add Field guides creation. Fields → Add record opens the full definition form.'],
 'AZ1002':['After field changes, use Update schema on the owning table.'],
 'AZ1018':['Choose columns and actions, then query settings. Visual editor arranges the list.'],
 'AZ1003':['Choose columns and selection behavior. Related key scope still applies.'],
 'AZ1039':['Choose header content, tabs and buttons. GUI editor arranges the selected screen.'],
 'AZ1033':['Maintain fields and objects here; a container attaches this content as header or tab.'],
 'AZ1333':['Bind a field. Ignored controls remain listed for restoring older definitions.'],
 'AZ1633':['Choose kind and target. Hidden objects remain listed for restoring older layouts.'],
 'AZ1439':['Set tab order and content. Hidden tabs remain listed for restoring older layouts.'],
 'AZ1312':['Choose a registered class and parameters. TOOLBAR and STUDIO are separate tabs.'],
 'AZ1036':['Register frame targets or callable methods; web and Java targets are distinct.'],
 'MF4017':['Group production items here; each item selects a browser and its query.'],
 'MF4317':['Choose the browser target, then its index and optional query restrictions.']}

def digest(r):return hashlib.sha256(json.dumps(r,sort_keys=True,default=str).encode()).hexdigest()
def active(r):return not float(r['numbers'][55] or 0)
def code(r):return r['strings'][4].strip()
def clone(r,key):
 r=copy.deepcopy(r);r['key_text']=key;r['strings'][0]=key
 r['numbers']+=['0']*max(0,100-len(r['numbers']));return r
def caption(t,c,label):
 java=label.endswith(' (Java)');label=LABELS.get(t+c,'Description' if c=='A001' else label.replace(' (Java)',''))
 label=re.sub(r'^Is\s+','',label);label=label.replace('S Q L','SQL').replace('WorkFlo','Workflo').replace('hieght','height').replace('Backround','Background')
 return label+(' (Java)' if java else '')

def column_width(t,c,d,label,embedded=False):
 length=max(float(d['numbers'][2] or 0),float(d['numbers'][4] or 0) if c.startswith('C') else 0)
 if c.startswith('C'):return 4 if length<=2 else 6 if length<=4 else 8 if length<=6 else min(26,int(length)+2)
 if re.search(r'description|caption|heading|sql name|^label$|^title$',label,re.I):return 20 if embedded else 24
 if c.startswith('N') or d['strings'][16].strip() in ['BOOLEAN','BOOL']:return 6
 if length and length<=6:return max(4,int(length)+2)
 if re.search(r'class|method|path',label,re.I):return 18
 return 10

def help_text(t,c,row,title,d):
 old=row['strings'][90].strip();label=caption(t,c,row['strings'][8].strip() or row['strings'][1].strip())
 if old and 'Shared ' not in old:return old
 if label.endswith('(Java)'):return old
 name=d['strings'][3].strip();low=(label+' '+name).lower()
 hints={
  'AZ1001A001':'Name used to identify the table in maintenance lists. A new description can suggest a SQL name.',
  'AZ1001A003':'Native SQL table name. Save this definition before Setup keys, Add Field or Update schema. Renaming existing SQL storage is a separate operation.',
  'AZ1002A002':'Type definition supplies storage and control defaults. Guided Add Field requests only the dimensions required by this type.',
  'AZ1002A016':'SQL storage type inferred from the field type unless Explicit SQL type is selected. Review the actual schema with Update schema.',
  'AZ1002N002':'Storage length for types that require it. Dates and text types can have different dimension rules; guided Add Field handles those rules.',
  'AZ1002N005':'Digits after the decimal point for numeric storage. This is separate from the screen display precision.',
  'AZ1002A003':'SQL column name. For a new field the description suggests camelCase; change it before saving if needed.',
  'AZ1002A017':'Module containing the related table. Its table and saved key chain determine the foreign reference.',
  'AZ1002A018':'Related table whose key this field stores. Configure the preceding parent segments for a child table.',
  'AZ1002A015':'Lookup definition used to find a related record. The field key mapping supplies its parent scope.',
  'AZ1002N034':'Use the explicitly entered SQL type instead of the normal inferred storage type. Review schema compatibility before applying it.',
  'AZ1002N035':'Require a non-null SQL value when the schema supports this setting. Existing data may need repair before schema changes can apply.',
  'AZ1002N036':'Derive the SQL default from the field definition where supported; review the schema plan to see the applied default.',
  'AZ1002N003':'Legacy substring start used for key/field extraction. Setup keys populates the key layout; ordinary new fields normally use the guided defaults.',
  'AZ1002N004':'Legacy substring length used with the start position. Keep consistent with the key layout expected by Java.',
  'AZ1312A090':'TOOLBAR displays ordinary record actions; STUDIO keeps authoring tools separate. This setting does not grant user permissions.',
  'AZ1312A009':'Registered AZ1036 class called by this tool. Its frame target or backend implementation determines the operation.',
  'AZ1312A017':'Arguments passed to the registered call, including the selected SQL object where required. Preserve valid Java parameters for Java consumers.',
  'AZ1036A090':'Python backend implementation module for this registered call. It must resolve through the approved backend dispatcher.',
  'AZ1036A091':'Method on the registered backend implementation. Missing implementations are skipped according to the call policy.',
  'AZ1039A015':'Content frame used as the persistent header. Tabs below reference separate content frames.',
  'AZ1439A013':'Content frame displayed on this tab, qualified by Content module and Content table.',
  'MF4317A004':'Browser definition launched for this production item. The index and query settings refine the displayed records.',
 }
 if t+c in hints:return hints[t+c]
 if c.startswith('C'):return 'Identity segment for this '+TITLES[t].lower()+' record. Nested creation supplies owning key segments; existing record keys are protected.'
 if c=='A001':return 'Description used to identify this '+TITLES[t].lower()+' record in maintenance lists. Captions, SQL names and implementation targets are configured separately.'
 if 'rows' in low:return 'Configured display-row count for this list. The selected table and query determine membership; use the list paging controls to browse further results.'
 if 'toolbar' in low:return 'Toolbar definition supplying actions for this browser or view. Maintain its tools from the Toolbars and calls area.'
 if 'mnemonic' in low:return 'Keyboard mnemonic associated with the button caption. Keep it distinct from the full keyboard shortcut and modifier settings.'
 if 'shortcut' in low:return 'Keyboard shortcut assigned to this action. Keep combinations distinct within the same view; Java and web support may differ.'
 if 'program' in low or ' pass' in low or 'focus' in low or 'subroutine' in low or 'action' in low or 'command' in low or 'event' in low:
  return 'Action or event configuration for '+label+'. Use the expected command or registered routine and matching arguments. Legacy Java programs and cell handlers need a supported adapter for web execution.'
 if c in ['A012','A013','A014'] and t=='AZ1036' or 'comment' in low:return 'Authoring notes explaining the purpose or usage of this definition. These notes do not execute code or change the target method.'
 if 'margin' in low:return 'Space reserved at this edge of the Java content frame. Preserve the existing units and review generated placement after changing it.'
 if 'offset' in low or 'location' in low or ' pos' in low:return 'Placement offset or location for '+label+'. Use the units indicated by the property; web absolute field coordinates and Java row/column values are maintained separately.'
 if 'alignment' in low:return 'Alignment of the column contents. Keep consistent with the Left, Center and Right options in this definition.'
 if t=='AZ1303' and c=='N001':return 'Sequence of this lookup column. Lower values appear earlier in the list; reordering in the visual editor updates the column metadata.'
 if t=='AZ1312' and c=='N000':return 'Display order of this toolbar tool. Lower values appear earlier; tool identity and keyboard shortcut are separate properties.'
 if t=='AZ1439' and c=='N000':return 'Tab sequence within the owning container. Lower values appear earlier; the target content frame is selected separately.'
 if 'frame tab' in low or 'tab control id' in low:return 'Tab identifier inside the target container. Use the stored tab ID rather than its display caption; the container must expose that tab.'
 if 'browser id' in low or 'production browser' in low or 'pro browser' in low:return 'Browser or production-view reference used by this action. Keep its complete owning-key context consistent and review the selected launch destination.'
 if 'control type' in low:return 'Control catalog entry used for this field or button, such as text, numeric, checkbox, static text or an action. Choose one supported by the intended renderer.'
 if 'xml tag' in low or 'display code variable' in low:return 'Legacy Java expression/display configuration. Retained for emission; arbitrary Java or XML expressions are not executed by the web renderer.'
 if 'keyword' in low or 'documentation' in low or 'help file' in low or 'menu tag' in low:return 'Documentation or legacy navigation reference for '+label+'. It does not replace the registered class target or the rendered field-help content.'
 if 'company' in low or 'site id' in low:return 'Legacy company/site context for this definition. User and table authorization remain enforced independently of this value.'
 if 'wait time' in low or 'seconds' in low:return 'Timing interval for the configured refresh or scan behavior. Verify the associated behavior is supported before relying on this setting.'
 if 'flag' in low:return 'Comparison flag used by this rule. Use an operator supported by the index/filter interpreter and review the resulting record set.'
 if 'from' in low or 'thru' in low or 'after string' in low:return 'Rule comparison boundary or expression fragment. Keep consistent with the selected field type and comparison flag; test both matching and excluded records.'
 if 'logical operator' in low:return 'Combines this rule with the surrounding conditions, such as AND or OR. Review grouping and the resulting selection before using the filter.'
 if 'type' in low:return 'Classification for this production definition. Preserve the expected catalog value; this is separate from a database field’s SQL type.'
 if 'rgb' in low:return 'Color code used to present this production item. The palette/color reference is configured separately; this does not affect query membership.'
 if 'key segment' in low:return 'Existing source field supplying this preceding component of the related table key. Every required ancestor must resolve through the saved key chain.'
 if 'where' in low:return 'Optional SQL predicate for the selected query. Unsupported expressions require an adapter; verify the resulting browser scope.'
 if 'join' in low:return 'Related-table join configuration for this query or column. Keep aliases and complete key segments consistent; web support depends on the query adapter.'
 if 'order' in low or 'sort' in low:return 'Ordering for this definition. Review the browser or lookup using it; the user can also apply supported interactive sorting.'
 if 'class' in low or 'parameters' in low or 'arguments' in low or 'method' in low:return 'Call configuration for '+label+'. Use a registered class and the parameters its method expects. Java-specific routines require a supported web adapter.'
 if 'hidden' in low or 'invisible' in low or low.startswith('hide '):return 'When enabled, hides the indicated '+label.replace('Hide ','').replace('Hidden','record').lower()+'. The metadata remains stored; authorization is handled separately.'
 if 'label' in low or 'caption' in low or 'title' in low or 'heading' in low:return 'Text presented for this '+TITLES[t].lower()+' definition. Use a short task-specific caption; underlying identifiers and SQL names are separate.'
 if 'color' in low or 'font' in low or 'border' in low or 'image' in low:return 'Presentation setting for '+label+'. This affects supported screen/list styling or Java output, not SQL storage.'
 if 'width' in low or 'height' in low or 'length' in low or 'size' in low:return 'Sizing setting for '+label+'. Review its units and the rendered preview; presentation sizes are separate from field storage dimensions.'
 if 'precision' in low or 'format' in low or 'mask' in low:return 'Display formatting for '+label+'. It does not change the underlying SQL field type or numeric storage precision.'
 if 'feature' in low or 'security' in low or 'access' in low:return 'Access or feature condition for '+label+'. The runtime also applies user, table and screen permissions; this value alone does not grant access.'
 if 'default' in low:return 'Default behavior for '+label+'. Review whether it applies only to new/blank values or overwrites existing values before changing it.'
 if 'index' in low:return 'Index definition used for ordering and applicable query scope. Choose one belonging to the indicated table.'
 if 'filter' in low:return 'Filter definition or filter behavior used by this view. Parent-key scope and access restrictions still apply.'
 if 'module' in low or 'table' in low or 'field' in low or 'lookup' in low:return label+' identifies part of this definition’s data or target reference. Select within the owning key context and keep the complete reference consistent.'
 if d['strings'][16].upper() in ['BOOLEAN','BOOL'] or low.startswith(('enable','allow','may ','lock','freeze')):return 'Enables the '+label.lower()+' option for this definition. Check the view using it; Java-only behavior needs the corresponding runtime support.'
 return 'Configure '+label+' in the '+title.lower()+' section of '+TITLES[t]+'. Review the consuming view after Save; applying SQL schema is a separate table action.'

def sections(t,fields):
 available=set(fields);head=sorted(c for c in available if c.startswith('C'))+HEAD.get(t,['A001'])
 head=list(dict.fromkeys(c for c in head if c in available));used=set(head);groups=[]
 def add(title,codes):
  selected=[c for c in codes.split() if c in available and c not in used]
  if selected:groups.append((title,selected));used.update(selected)
 if t=='AZ1001':
  add('Storage','A090 A091 N052 N002');add('Presentation','A018 A025 A026 A034 A035')
  add('Behavior','N035 N036 N038 N039 N042 N057 A019');add('Compatibility','A009 A017 A030')
 elif t=='AZ1002':
  add('Storage','A016 N002 N005 N034 N035 N036 A012 N014')
  add('Relationship','A017 A018 A015 A020 A021 A022 A023')
  add('Presentation','A010 A009 A037 A029 N025 N022 N023 A046 A048 A053 A054 A007 A035')
  add('Behavior','N008 N009 N011 N012 N017 N027 A047');add('Legacy extraction','N003 N004')
 elif t=='AZ1333':
  add('Binding','A002 A003 A004 A005 A030 A040 A041 A042 A068 A069 N038 N062 N067 N071 A000')
  add('Input layout','A013 A014 N001 N002 N003 N020 N022 N023 N028 N029 N061 N090 N091 N096 A007 A055 A056 A057 A058 N025 N027 N039 N066 N069 N072 N073')
  add('Label','A008 A011 A050 A051 A052 A053 N007 N008 N009 N012 N013 N015 N017 N092 N093')
  add('Description','A060 A061 A062 A063 N004 N005 N032 N033 N035 N037 N094 N095')
  add('Defaults & behavior','A025 A045 A048 A054 A059 A064 N047 N052 N055 N057 N068 N070 A090')
  add('Calls','A031 A032 A043 A044')
 elif t=='AZ1633':
  add('Binding & kind','A000 A010 A011 A012 A013 A014 N005 N006 N007 N015 N016 N017 N020')
  add('Position & size','N000 N001 N002 N003 N090 N091 N096')
  add('Titles & border','A003 A004 A005 A006 A008')
 else:
  for title,codes in GROUPS[t]:add({'Definition':'Definition','Labels & controls':'Presentation','Labels':'Presentation'}.get(title,title),codes)
 rest=sorted(available-used)
 # Group extras by purpose rather than arbitrary numbered Java option pages.
 for title,pattern in [('Date formatting',r'date|time'),('Window & chrome',r'window|location|margin|maximiz|resize|size|header|toolbox'),('Access & tools',r'may |hidden|feature|security|access|tool|lock|enable'),('Java calls',r'class|method|parameters|program|event|scan|refresh')]:
  choices=[c for c in rest if re.search(pattern,fields[c]['strings'][8],re.I)]
  add(title,' '.join(choices));rest=[c for c in rest if c not in used]
 add('Compatibility',' '.join(rest))
 merges={
  'AZ1018':{'Window & chrome':'Appearance','Java calls':'Behavior','Compatibility':'Access & tools'},
  'AZ1003':{'Window & chrome':'Display','Compatibility':'Display','Access & tools':'Behavior'},
  'AZ1039':{'Window & chrome':'Size & placement','Java calls':'Behavior','Access & tools':'Behavior','Compatibility':'Behavior'},
  'AZ1033':{'Window & chrome':'Content frame','Java calls':'Calls & defaults','Access & tools':'Calls & defaults','Compatibility':'Calls & defaults'}}.get(t,{})
 compact={}
 for title,codes in groups:compact.setdefault(merges.get(title,title),[]).extend(codes)
 groups=list(compact.items())
 children=CHILD_GROUPS.get(t,[])
 # Everyday child collections precede advanced properties.
 child_sections=[(title,('children',tables)) for title,tables in children]
 if t in ['AZ1001','AZ1012','MF4017']:return head,child_sections+groups
 return head,groups[:1]+child_sections+groups[1:]

def build():
 revision=m.epoch();original={t:m.records(t) for t in TABLES};planned={};report={'revision':revision,'forms':{},'scope':'MAIN containers/content and MAIN/MAINEM list definitions only'}
 defs={r['key_text']:r for r in m.records('AZ1002')}
 def put(t,r):planned[(t,r['key_text'])]=r;return r
 def new(t,key):
  example=original[t][0];r=clone(example,key);r['strings']=['']*len(r['strings']);r['strings'][0]=key;r['numbers']=['0']*len(r['numbers']);return r
 for t in TITLES:
  frame=next(r for r in original['AZ1039'] if r['key_text']==t+'MAIN')
  tabs=[r for r in original['AZ1439'] if r['key_text'][:12].strip()==t+'MAIN']
  owned={t+'MAINHD'}|{''.join(v.strip() for v in r['strings'][11:14]) for r in tabs}
  active_tabs=[r for r in tabs if not float(r['numbers'][44] or 0)]
  fields={}
  for r in original['AZ1333']:
   if r['key_text'][:12].strip() in owned and active(r) and r['strings'][30].strip()!='STATIC':
    c=code(r)
    if c in fields:raise ValueError('Duplicate active binding '+t+c)
    fields[c]=r
  head,groups=sections(t,fields)
  assert Counter(head+[c for _,items in groups if not isinstance(items,tuple) for c in items])==Counter(fields.keys()),t
  for r in tabs:
   rr=clone(r,r['key_text']);rr['numbers'][44]='1';put('AZ1439',rr)
  for r in original['AZ1333']:
   if r['key_text'][:12].strip() in owned:
    rr=clone(r,r['key_text']);rr['numbers'][55]='1';put('AZ1333',rr)
  for r in original['AZ1633']:
   if r['key_text'][:12].strip() in owned:
    rr=clone(r,r['key_text']);rr['numbers'][20]='1';put('AZ1633',rr)
  def content(sid,title):
   found=next((r for r in original['AZ1033'] if r['key_text']==sid),None)
   r=clone(found,sid) if found else new('AZ1033',sid)
   r['strings'][1]=title;r['numbers'][16]='880';put('AZ1033',r);return r
  def controls(sid,title,codes):
   y=12;col=0;row_height=40
   for i,c in enumerate(codes):
    old=fields[c];r=clone(old,sid.ljust(12)+str(500000+i*1000).zfill(6));s,n=r['strings'],r['numbers']
    label=caption(t,c,s[8].strip() or s[1].strip());s[8]=label;s[90]=help_text(t,c,old,title,defs[t+c])
    textarea=s[30].strip() in ['INPUTB','JTEXTA'];wide=textarea or len(label)>26 or c in ['A090','A091'] and t=='AZ1036'
    if wide and col:y+=row_height;col=0;row_height=40
    x=280 if wide else 180+440*col
    n[3]='52' if wide else '22';n[9]='30';n[29]='3' if textarea else n[29];n[35]='1';n[55]='0'
    positioning.gui_field(n,{'x':x,'y':y,'labelX':0 if wide else col*440,'labelY':y+2,'descX':x+200,'descY':y},None)
    n[61]='0';n[17]=n[27]='12'
    target=''.join(v.strip() for v in defs[t+c]['strings'][17:19])
    parent_keys=sorted(k for k in fields if k.startswith('C'))
    if title=='Identity' and len(parent_keys)>1 and c==parent_keys[-2] and target in TITLES and target!=t:
     n[35]='0';n[6]='30';n[61]='1';n[94]=str(x);n[95]=str(y+24)
     n[4]=str(positioning.nearest(x,8));n[5]=str(positioning.nearest(y+24,19));row_height=68
    put('AZ1333',r)
    if wide:y+=76 if textarea else row_height;row_height=40
    elif col:col=0;y+=row_height;row_height=40
    else:col=1
   return y+(row_height if col else 0)
  hd=content(t+'MAINHD',TITLES[t]+' identity');height=controls(t+'MAINHD','Identity',head)
  if t=='AZ1002':
   preview=next(r for r in original['AZ1333'] if r['key_text']=='AZ1002SIDENT099000')
   r=clone(preview,(t+'MAINHD').ljust(12)+'200000');n=r['numbers'];n[3]='36';n[17]=n[27]='12'
   positioning.gui_field(n,{'x':180,'y':height,'labelX':0,'labelY':height+2,'descX':500,'descY':height},None)
   put('AZ1333',r)
   report['temporaryBindings']={r['key_text']:{'object':'fieldSchemaPreview','property':'sqlType','type':'string','sensitive':False,'default':'invalid'}}
   height+=40
  lines=GUIDES.get(t,['Maintain this definition here; open related lists to configure its child records.'])
  # STATIC presents its caption, never the bound value. A valid unused local
  # field keeps these ordinary controls authorable by the existing GUI emitter.
  placeholders=sorted(k[6:] for k,d in defs.items() if k[:6]==t and k[6:7]=='A' and k[6:] not in fields and not d['strings'][12].strip() and d['strings'][2].strip()!='C9')
  if not placeholders:raise ValueError('No unused local STATIC binding for '+t)
  for j,line in enumerate(lines):
   r=new('AZ1333',(t+'MAINHD').ljust(12)+str(100000+j*1000));s,n=r['strings'],r['numbers'];s[1]=s[8]=line;s[2:4]=[t[:2],t[2:]];s[30]='STATIC'
   s[4]=placeholders[0]
   n[3]='100';n[52]='0';n[35]='1';n[61]='1';n[17]=n[27]='12'
   positioning.gui_field(n,{'x':0,'y':height+j*24,'labelX':0,'labelY':height+j*24,'descX':0,'descY':0},None);put('AZ1333',r)
  hd['numbers'][17]=str(height+len(lines)*24+12)
  names=[]
  for i,(title,items) in enumerate(groups):
   suffix='MAINR'+'0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ'[i];sid=t+suffix;body=content(sid,title)
   if isinstance(items,tuple):
    for j,child in enumerate(items[1]):
     r=new('AZ1633',sid.ljust(12)+str((j+1)*1000).zfill(6));s,n=r['strings'],r['numbers'];s[1]=s[3]=TITLES[child];s[10:13]=[child[:2],child[2:],'MAINEM'];s[14]='MAIN';n[1]='108';n[3]='14';n[5]='1'
     positioning.gui_object(n,{'x':0,'y':j*320},None);put('AZ1633',r)
    body['numbers'][17]=str(len(items[1])*320)
   else:body['numbers'][17]=str(controls(sid,title,items)+12)
   r=new('AZ1439',(t+'MAIN').ljust(12)+str(500000+i*1000));s,n=r['strings'],r['numbers'];s[1]=s[2]=title;s[11:14]=[t[:2],t[2:],suffix];n[0]=str(i+1);n[7]='12';put('AZ1439',r);names.append(title)
  root=clone(frame,frame['key_text']);root['numbers'][1]=str(len(groups));root['numbers'][22]='900';put('AZ1039',root)
  report['forms'][t]={'title':TITLES[t],'header':head,'tabs':names,'preservedBindings':sorted(fields)}
  # Keep compact embedded lookups separate from full selection/global catalogs.
  for catalog in ['AZ1318','AZ1303']:
   for row in original[catalog]:
    if row['key_text'][:12].strip()==t+'MAIN':
     r=clone(row,row['key_text']);r['numbers'][68 if catalog=='AZ1318' else 44]='1';put(catalog,r)
  codes=LISTS[t].split();keys=sorted(c for c in fields if c.startswith('C'));global_codes=list(dict.fromkeys(codes+keys))
  for suffix,selected in [('MAIN',global_codes),('MAINEM',codes)]:
   for i,c in enumerate(selected):
    d=defs[t+c];label=caption(t,c,LABELS.get(t+c,d['strings'][1].strip()))[:30]
    width=column_width(t,c,d,label,suffix=='MAINEM')
    for catalog in ['AZ1318','AZ1303'] if suffix=='MAIN' else ['AZ1303']:
     prior=next((r for r in original[catalog] if catalog=='AZ1318' and r['key_text'][:12].strip()==t+'MAIN' and r['strings'][4].strip()==c),None)
     r=clone(prior,prior['key_text']) if prior else new(catalog,(t+suffix).ljust(12)+str(500000+i*1000))
     s,n=r['strings'],r['numbers'];s[1]=label;n[1]=str(i+1)
     if catalog=='AZ1318':s[2:5]=[t[:2],t[2:],c];s[8]=label;n[3]=n[17]=str(width);n[15]='1';n[25]='1';n[68]='0'
     else:s[2]=c;s[3]=label;s[8:10]=[t[:2],t[2:]];n[4]=n[7]=str(width)
     put(catalog,r)
  lookup=next(r for r in original['AZ1003'] if r['key_text']==t+'MAIN')
  r=clone(lookup,t+'MAINEM');r['strings'][1]=TITLES[t]+' in context';put('AZ1003',r)
  browser=next(r for r in original['AZ1018'] if r['key_text']==t+'MAIN');r=clone(browser,t+'MAINEM');r['strings'][1]=TITLES[t]+' in context';r['strings'][27]='MAINEM';put('AZ1018',r)
  r=new('AZ1012',t+'MAINEM');r['strings'][1]=TITLES[t]+' embedded actions';put('AZ1012',r)
 if m.epoch()!=revision:raise ValueError('Metadata changed during planning; rebuild before applying.')
 report['records']=len(planned)
 return revision,original,planned,report

def install(backup):
 revision,original,planned,report=build()
 existing={(t,r['key_text']):r for t,rows in original.items() for r in rows}
 # Reserved new identities must not replace somebody else's design.
 for (t,key),r in planned.items():
  if (t,key) in existing and (key[6:11]=='MAINR' or key[6:12]=='MAINEM' or t in ['AZ1333','AZ1439','AZ1318','AZ1303'] and key[12:].strip().isdigit() and 500000<=int(key[12:])<600000):
   raise ValueError('Reserved refinement identity exists; review before reapplying: '+t+':'+key)
 with Path(backup).open('x') as f:json.dump({'revision':revision,'records':original},f,indent=2,default=str)
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   if m.epoch()!=revision:raise ValueError('Metadata changed during planning; rebuild before applying.')
   reg=Registrar(q,TABLES)
   for (t,key),row in sorted(planned.items(),key=lambda pair:TABLES.index(pair[0][0])):
    if (t,key) in existing and digest(existing[t,key])==digest(row):continue
    reg.put(t,row,replace=(t,key) in existing)
   from erp.temporary_objects import bind
   for key,binding in report.get('temporaryBindings',{}).items():bind(q,key,binding)
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear()
 return report

if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--apply',action='store_true');p.add_argument('--backup');p.add_argument('--report');a=p.parse_args()
 if a.apply and not a.backup:p.error('--apply needs a new --backup path')
 report=install(a.backup) if a.apply else build()[3]
 if a.report:Path(a.report).write_text(json.dumps(report,indent=2)+'\n')
 print(json.dumps(report,indent=2))
