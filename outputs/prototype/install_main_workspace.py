"""Additive MAIN authoring workspace. Plan/audit by default; --apply writes metadata only.

No old screens, SQL dictionary fields, business rows or Java source are changed.
"""
import argparse,copy,hashlib,json,re
from collections import defaultdict
from pathlib import Path
from erp import metadata as m,dictionary_schema as ds,frames,native,embedded,frame_classes
from erp.db import connect,query
from register_native import Registrar

# Each list is a logical property tab, not a second implementation of its controls.
GROUPS={
'AZ1001':[('Definition','A001 A003 N027 A090 A091 N052 N002'),('Labels','A018 A025 A026 A034 A035'),('Behavior','N035 N036 N038 N039 N042 N057 A019')],
'AZ1002':[('Definition','A001 A003 A002 A016 N002 N005 N034 N035 N036 A012 N014 N003 N004'),('Relationship','A017 A018 A015 A020 A021 A022 A023'),('Labels & controls','A010 A009 A037 A029 N025 N022 N023 A046 A048'),('Behavior','N008 N009 N011 N012 N017 N027 A047 A035')],
'AZ1004':[('Index','A001 A002 A003 A004 A005 A006 A007 A008 A009 A011 N005'),('Related fields','A013 A017 A014 A018 A015 A019 A016 A020 N012')],
'AZ1003':[('Lookup','A001 A004 A005 A013 A014 N016 N018 N019 N020'),('Display','A021 A022 A023 N004 N009 N021 N022 N033 N015 N012 N027'),('Behavior','A007 A008 A017 A018 A019 A020 N024 N025 N030 N044')],
'AZ1303':[('Column','A001 A008 A009 A002 A010 A003 A007 N004 N007'),('Appearance','N018 N019 N022 N023 N024 N025 N027 A012 A013 A014 A017 A027 A028 A029 A030 A031 A032'),('Behavior','N000 N015 N017 A015 A016 A018 A019 A020 A021 A025')],
'AZ1018':[('Browser','A001 A004 A005 A027 A022 N006 N034'),('Query','A049 A048 A047 N104 N130'),('Appearance','N023 N028 N014 N016 N067 N108 N109 N146'),('Behavior','A052 A053 A057 A058 N106 N107 N110 N103 N136 N137')],
'AZ1318':[('Column','A001 A002 A003 A004 A005 A013 A014 A008 A006 N003 N017'),('Appearance','N015 N016 N018 N020 N021 N022 N023 N024 A019 A026 A021 A027 A028 A029 A030 A031 A032'),('Behavior','A020 A022 A023 A024 A025')],
'AZ1039':[('Container','A001 A015 A006 A039 N003 N013 N028'),('Size & placement','N022 N023 N040 N041 N042 N043'),('Behavior','A007 A008 A009 A010 A011 A012')],
'AZ1033':[('Content frame','A001 N016 N017 N086 N075'),('Calls & defaults','A025 A026 A027 A028 A077 A078 A079 A080')],
'AZ1439':[('Tab','A001 A002 A011 A012 A013 N000 N004 N007'),('Appearance & access','A005 A006 A007 A008 A009 A020 N044')],
'AZ1339':[('Button','A001 A002 A011 A012 A013 A014 A020 A021'),('Appearance','N000 N001 N002 N003 N007 A005 A006 A007 A008 A009 A019 A025'),('Behavior','A026 N010 N011 N025 N026 N027 N028 N029 N030 N031')],
'AZ1012':[('Toolbar','A001 N002 N003 N008')],
'AZ1312':[('Tool','A001 A002 A009 A017 A090 N000 N008 N009 N010'),('Access & routing','A004 A006 A010 A019 A020 N003 N019')],
'AZ1036':[('Call','A001 A090 A091 A015 A016'),('Frame target','A002 A003 A004 A005 A007'),('Documentation','A012 A013 A014 N000 N004 N006 N020')],
'MF4017':[('Production browser','A001 A002 A003 A011 N004')],
'MF4317':[('Browser item','A001 A002 A003 A004 A007 A011'),('Query','A005 A006 A008'),('Appearance & access','A009 A010 A012 A013 N028')],
'AZ1005':[('Filter','A001')],
'AZ1918':[('Action','A001 A002 A003 A004 A005 A006 N004')],
'AZ1505':[('Rule','A001 A002 A003 A004 A005 N001 N005')],
'AZ1504':[('Rule','A001 A002 A003 A004 A005 A006 A007 A008 A009 A010 A011')],
}
TITLES={'AZ1001':'Tables','AZ1002':'Fields','AZ1004':'Indexes','AZ1003':'Lookups','AZ1303':'Lookup columns','AZ1018':'Browsers','AZ1318':'Browser columns','AZ1039':'Screen containers','AZ1033':'Content frames','AZ1439':'Tabs','AZ1333':'Screen fields','AZ1633':'Screen objects','AZ1339':'Screen buttons','AZ1012':'Toolbars','AZ1312':'Toolbar tools','AZ1036':'Classes and calls','MF4017':'Production browsers','MF4317':'Production browser items','AZ1005':'Filters','AZ1504':'Index rules','AZ1918':'Browser actions','AZ1505':'Filter rules'}
CHILDREN={'AZ1001':['AZ1002','AZ1004','AZ1003','AZ1018','AZ1039','AZ1033','AZ1012','AZ1005'], 'AZ1003':['AZ1303'], 'AZ1018':['AZ1318','AZ1918'], 'AZ1039':['AZ1439','AZ1339'], 'AZ1033':['AZ1333','AZ1633'], 'AZ1012':['AZ1312'], 'AZ1004':['AZ1504'], 'MF4017':['MF4317'], 'AZ1005':['AZ1505']}
COLUMNS={'AZ1001':'C000 C001 A001 A003 N027','AZ1002':'C002 A001 A003 A002 A016 N002 N005 A017 A018','AZ1004':'C002 A001 A002 A003 A004 A011','AZ1003':'C002 A001 A004 A005 N018 N019','AZ1303':'C003 A001 A002 A003 N004 N019','AZ1018':'C002 A001 A004 A027 A022','AZ1318':'C003 A008 A002 A003 A004 N003 N017','AZ1039':'C002 A001 A015 A006 N003','AZ1033':'C002 A001 N016 N017','AZ1439':'C003 A002 A011 A012 A013 N000','AZ1333':'C003 A001 A002 A003 A004 A008 A013 A014','AZ1633':'C003 A001 A002 A010 A011 A012 N005','AZ1339':'C003 A002 A014 A020 A021','AZ1012':'C002 A001 N002','AZ1312':'C003 A002 A009 A090 N008 A017','AZ1036':'C000 A001 A090 A091 A015 A016','MF4017':'C000 A001 A002 A003','MF4317':'C001 A001 A002 A003 A004 A007 A006','AZ1005':'C002 A001','AZ1504':'C003 A002 A003 A004 A009','AZ1918':'C003 A001 A002 A003 A004','AZ1505':'C003 A002 A003 A004 A005 N001'}
STORAGE=['AZ1033','AZ1039','AZ1004','AZ1003','AZ1012','AZ1036','AZ1018','AZ1333','AZ1439','AZ1633','AZ1339','AZ1318','AZ1312','AZ1303']


def build():
 all_controls=m.records('AZ1333');all_dictionary=m.records('AZ1002');dictionary_rows={r['key_text']:r for r in all_dictionary}
 specs={t:ds.definition(t) for t in TITLES};columns={t:{c['code']:c for c in d['columns']} for t,d in specs.items()}
 audit_path=Path(__file__).resolve().parents[2]/'validation/main-consumer-audit.json'
 consumers=json.loads(audit_path.read_text())['tables'] if audit_path.exists() else {}
 browserall_path=audit_path.with_name('browserall-consumer-audit.json')
 browserall_consumers=json.loads(browserall_path.read_text())['tables'] if browserall_path.exists() else {}
 for t,fields in browserall_consumers.items():
  for c,refs in fields.items():consumers.setdefault(t,{}).setdefault(c,[]).extend(refs)
 java_only=json.loads(Path(__file__).with_name('erp').joinpath('main_workspace_properties.json').read_text())
 planned={};report={'gaps':[],'tables':{},'policy':'Additive MAIN metadata only; existing screens and defaults remain unchanged.'}
 def put(t,key,s=None,n=None):
  r={'table':t,'key':key,'strings':s or {},'numbers':n or {}};identity=(t,key)
  if identity in planned:raise ValueError('Duplicate planned identity '+str(identity))
  planned[identity]=r;return r
 def content(t,suffix,title):put('AZ1033',t+suffix,{1:title},{16:1080})
 def control(t,suffix,i,code,template=None):
  c=columns[t][code];x=(i%2)*530;y=(i//2)*40+12
  dictionary=dictionary_rows[t+code];kind=dictionary['strings'][29].strip() or ('CHECKB' if c['sqlType']=='tinyint(1)' else 'INPUTN' if code.startswith('N') else 'INPUTE')
  s={1:c['label'],8:c['label'],2:t[:2],3:t[2:],4:code,30:kind,90:c['label']+' ('+code+'). Shared '+specs[t]['title']+' metadata; Save updates the existing definition used by web and Java generation.'}
  n={1:(x+220)//8,2:y//19,3:24,7:x//8,8:y//19,12:x%8,13:y%19,22:(x+220)%8,23:y%19,35:1,52:1,61:1,90:x+220,91:y,92:x,93:y,96:1}
  if template and t in ['AZ1001','AZ1002']:
   for slot in [30,31,32,43,44,45,90]:
    if len(template['strings'])>slot and template['strings'][slot].strip():s[slot]=template['strings'][slot]
  if c.get('readOnly') or c.get('sensitive'):n[52]=0
  if t in ['AZ1333','AZ1633']:
   from erp.details_properties import enabled,help_content
   if not enabled(t,code):n[52]=0
   s[90]=help_content(t,c)
  if t+code in java_only:
   s[8]=c['label']+' (Java)';s[90]=java_only[t+code]
  # MAIN lookup definitions carry useful columns without replacing old lookup records.
  related=dictionary['strings'][17].strip()+dictionary['strings'][18].strip()
  if related in TITLES:s.update({40:related[:2],41:related[2:],42:'MAIN'})
  put('AZ1333',(t+suffix).ljust(12)+str((i+1)*1000).zfill(6),s,n)
 def tab(t,index,suffix,title):put('AZ1439',(t+'MAIN').ljust(12)+str(index*1000).zfill(6),{1:title,2:title,11:t[:2],12:t[2:],13:suffix},{0:index,7:13})
 from erp.details_properties import FIELD_GROUPS,OBJECT_GROUPS,used,group
 for t in ['AZ1333','AZ1633']:
  groups=FIELD_GROUPS if t=='AZ1333' else OBJECT_GROUPS
  GROUPS[t]=[(title,' '.join(c for c in columns[t] if not c.startswith('C') and used(t,c) and group(t,c)==suffix)) for suffix,title in groups]
 for t in TITLES:
  if not specs[t]:raise ValueError('No native metadata for '+t)
  keys=sorted(c for c in columns[t] if c.startswith('C'));groups=list(GROUPS[t])
  core=set(keys)|{code for _,codes in groups for code in codes.split()}
  from erp.details_properties import usage
  required=set(consumers.get(t,{}))|set(usage().get(t,{}))
  extra=[c for c in sorted(required) if c in columns[t] and c not in core and c!='A000' and not columns[t][c].get('readOnly') and not re.search(r'revised|generateDate|siteId|legacy_|isSelect|lineCount|handCodeDate|records$',columns[t][c]['name'],re.I)]
  for offset in range(0,len(extra),14):groups.append(('Java options'+(' '+str(offset//14+1) if len(extra)>14 else ''),' '.join(extra[offset:offset+14])))
  # Preserve schema defaults and validation hooks, but copy controls into new identities.
  originals=all_controls;templates={}
  for row in originals:
   if ''.join(v.strip() for v in row['strings'][2:4])==t and not float(row['numbers'][55] or 0):
    code=row['strings'][4].strip()
    if row['key_text'].startswith(t+'S') or code not in templates:templates[code]=row
  content(t,'MAINHD',TITLES[t]+' identity')
  for i,c in enumerate(keys):control(t,'MAINHD',i,c)
  exposed=set(keys);index=0
  for title,codes in groups:
   codes=[c for c in codes.split() if c in columns[t] and c not in exposed];exposed.update(codes)
   if not codes:continue
   index+=1;suffix='MAIN'+str(index).zfill(2)
   content(t,suffix,title)
   for i,c in enumerate(codes):control(t,suffix,i,c,templates.get(c))
   tab(t,index,suffix,title)
  for child in CHILDREN.get(t,[]):
   # Preflight parent matching; do not use skip-parent-read to bypass a missing relationship.
   try:embedded.parent_bindings(embedded.keys(child),t,embedded.keys(t))
   except ValueError as error:report['gaps'].append({'parent':t,'child':child,'error':str(error)});continue
   index+=1;suffix='MAINL'+str(CHILDREN[t].index(child)+1);content(t,suffix,TITLES[child]);tab(t,index,suffix,TITLES[child])
   put('AZ1633',(t+suffix).ljust(12)+'001000',{1:TITLES[child],3:TITLES[child],10:child[:2],11:child[2:],12:'MAIN',14:'MAIN'},{1:130,3:16,5:1})
  browserall={c:refs for c,refs in consumers.get(t,{}).items() if any(ref['file'].lower().endswith('/browserall.java') for ref in refs)}
  missing_browserall=[c for c in sorted(browserall) if c in columns[t] and c not in exposed and c!='A000']
  if missing_browserall:
   content(t,'MAINBA','Java browserAll');tab(t,900,'MAINBA','Java browserAll')
   for i,c in enumerate(missing_browserall):control(t,'MAINBA',i,c)
   exposed.update(missing_browserall);index+=1
  put('AZ1039',t+'MAIN',{1:TITLES[t]+' — MAIN',15:'MAINHD',39:'Z'},{1:index,3:0,15:1,16:1,22:1080,23:480})
  # The standard AZ1039 save hook registers EDIT<table>MAIN in this transaction.
  put('AZ1339',(t+'MAIN').ljust(12)+'001000',{1:'Save',2:'Save',11:'TOOLBN',14:'SAVE_RECORD'},{2:100,3:28})
  # Schema inference and validation are already supported backend calls, not Java hooks.
  if t in ['AZ1001','AZ1002']:
   source=m.records('AZ1033',keys=[t+'SIDENT'])[0]
   planned[('AZ1033',t+'MAINHD')]['strings'].update({slot:source['strings'][slot] for slot in [25,26,27,28,77,78,79,80] if source['strings'][slot].strip()})
  if t=='AZ1001':
   for i,(label,cid) in enumerate([('Setup keys','SETUP_KEYS'),('Add Field','ADD_FIELD'),('Update schema','UPDATE_TABLE_SCHEMA'),('Build interface','GENERATE_INTERFACE')],2):
    cid='DATA_MAINTENANCE:'+cid
    put('AZ1339',(t+'MAIN').ljust(12)+str(i*1000).zfill(6),{1:label,2:label,11:'TOOLBN',20:cid,21:'call("'+cid+'", azTable)'},{2:130,3:28})
  bkey=t+'MAIN'
  put('AZ1018',bkey,{1:TITLES[t]+' — MAIN',4:'MAIN',22:'Z',27:'MAIN'},{6:20,34:1,136:1,137:1})
  put('AZ1004',bkey,{1:TITLES[t]+' by key',**{i+2:c for i,c in enumerate(keys)},11:'Z'})
  put('AZ1003',bkey,{1:TITLES[t]+' — MAIN',4:'MAIN'},{9:12,16:1,25:1})
  visible=list(dict.fromkeys(keys+COLUMNS[t].split()))
  for i,c in enumerate(visible,1):
   if c not in columns[t]:report['gaps'].append({'table':t,'column':c,'error':'Unknown maintenance-list field'});continue
   label=columns[t][c]['label'];width=10 if c.startswith('C') else 28 if c in ['A001','A003'] else 18
   put('AZ1318',bkey.ljust(12)+str(i*1000).zfill(6),{1:label,2:t[:2],3:t[2:],4:c,8:label},{1:i,3:width,17:width,15:1,25:1})
   put('AZ1303',bkey.ljust(12)+str(i*1000).zfill(6),{1:label,2:c,3:label,8:t[:2],9:t[2:]},{1:i,4:width,7:width})
  put('AZ1012',bkey,{1:TITLES[t]+' maintenance'},{2:1})
  for i,label,create in [(1,'Edit',False),(2,'Create',True)]:put('AZ1312',bkey.ljust(12)+str(i).zfill(2),{1:label,2:label,4:'Z',9:'EDIT'+t+'MAIN',90:'TOOLBAR'},{0:i,8:int(create),9:int(create),10:1})
  designer={'AZ1039':('GUI editor','WEB:SCREEN:EDIT'),'AZ1018':('Visual editor','WEB:BROWSER:LAYOUT'),'AZ1003':('Visual editor','WEB:LOOKUP:LAYOUT')}.get(t)
  if designer:put('AZ1312',bkey.ljust(12)+'03',{1:designer[0],2:designer[0],4:'Z',9:designer[1],90:'TOOLBAR'},{0:3})
  report['tables'][t]={'title':TITLES[t],'editor':bkey.strip(),'fields':sorted(exposed),'tabs':index,'listColumns':visible,'notExposed':[c for c in columns[t] if c not in exposed and c!='A000']}
 report['records']=len(planned);return list(planned.values()),report


def install(extend=False):
 rows,report=build()
 if report['gaps']:raise ValueError(json.dumps(report['gaps']))
 # Never replace an existing MAIN identity: a rerun preserves all user-authored edits.
 before={(t,r['key_text']):hashlib.sha256(json.dumps(r,sort_keys=True,default=str).encode()).hexdigest() for t in STORAGE for r in m.records(t)}
 collisions=[t+':'+key for t,key in before if any(r['table']==t and r['key']==key for r in rows)]
 owned_path=Path(__file__).resolve().parents[2]/'validation/main-workspace-installed.json'
 owned=set()
 if extend:
  for path in [owned_path,owned_path.with_name('main-workspace-extension.json'),owned_path.with_name('main-workspace-browserall.json')]:
   if path.exists():owned.update(json.loads(path.read_text()).get('added',[]))
 unknown=[key for key in collisions if key not in owned]
 if unknown:raise ValueError('MAIN identities already exist; review before updating: '+str(unknown[:20]))
 for t in TITLES:
  if ('AZ1036',('EDIT'+t+'MAIN').ljust(60)) in before and 'AZ1039:'+t+'MAIN' not in owned:raise ValueError('MAIN class identity already exists: EDIT'+t+'MAIN')
 added=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone();reg=Registrar(q,STORAGE)
   for item in sorted(rows,key=lambda r:STORAGE.index(r['table'])):
    t,key=item['table'],item['key']
    if (t,key) in before:continue
    r=reg.record(t,key);r['strings'][0]=key
    for slot,value in item['strings'].items():r['strings'][slot]=value
    for slot,value in item['numbers'].items():r['numbers'][slot]=str(value)
    reg.put(t,r);added.append(t+':'+key)
   reg.finish()
   nodes=[('APP:MAIN','APP:ROOT','page','Design workspace',5,None),('APP:MAINOPEN','APP:ROOT','menu','Design workspace',5,None)]
   for i,(t,title) in enumerate(TITLES.items(),1):nodes.append(('APP:MAIN:'+t,'APP:MAIN','browser',title,i,t))
   for node,parent,kind,title,order,t in nodes:
    q.execute('SELECT node_kind,title FROM app_menu_nodes WHERE node_id=%s',[node]);old=q.fetchone()
    if old:
     if old['node_kind']!=kind:raise ValueError('Occupied menu identity '+node)
     continue
    q.execute('INSERT INTO app_menu_nodes(node_id,parent_id,node_kind,title,sort_order,required_group,parameters,source_system,local_override,active,target_menu_id,browser_module,browser_table,browser_id) VALUES(%s,%s,%s,%s,%s,\'Z\',\'{}\',\'app\',TRUE,TRUE,%s,%s,%s,%s)',[node,parent,kind,title,order,'APP:MAIN' if kind=='menu' else None,t[:2] if t else None,int(t[2:]) if t else None,'MAIN' if t else None])
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();native.invalidate();ds.invalidate()
 changed=[]
 for t in STORAGE:
  for r in m.records(t):
   key=(t,r['key_text'])
   if key in before and hashlib.sha256(json.dumps(r,sort_keys=True,default=str).encode()).hexdigest()!=before[key]:changed.append(t+':'+r['key_text'])
 if changed:raise RuntimeError('Existing metadata changed: '+str(changed))
 report.update(added=added,existingRecordsPreserved=len(before),changedExisting=changed)
 return report
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--apply',action='store_true');p.add_argument('--extend',action='store_true');p.add_argument('--report',type=Path);a=p.parse_args();result=install(a.extend) if a.apply else build()[1]
 if a.report:a.report.write_text(json.dumps(result,indent=2)+'\n')
 print(json.dumps(result,indent=2))
