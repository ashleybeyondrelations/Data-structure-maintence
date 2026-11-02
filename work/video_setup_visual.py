import sys,json,copy,secrets,os,hashlib
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,screen_designer as sd,menu_designer as md,native,auth
from erp.db import connect,query
from register_native import Registrar
cid='AA9001VDFRM1';browser='AZ1001VDCL01';page='APP:VIDEO:MENU'
assert not m.records('AZ1039',keys=[cid]) and not m.records('AZ1018',keys=[browser]);assert not query('SELECT 1 FROM app_menu_nodes WHERE node_id LIKE %s',('APP:VIDEO:%',))
template=sd.content('AA9001TESTER')
for f in template['fields']:f['id']='new:'+f['id'];f['panelRefs']={'vertical':'','horizontal':''}
for panel in template['panels']:panel['id']='new:'+panel['id']
template.update(id=cid,title='Site layout - comparison',base={})
sd.save({'studio':True,'group':'Z'},{'document':{'id':cid,'title':'Site layout - comparison','new':True,'width':800,'height':650,'header':cid,'tabs':[],'buttons':[],'screens':{cid:template},'base':{}},'base':{}})
with connect() as db,db.cursor() as q:
 db.begin();reg=Registrar(q,sd.TABLES+['AZ1018','AZ1318'])
 def clone(row,key):
  r=copy.deepcopy(row);r['key_text']=key;r['strings'][0]=key;return r
 for table in ['AZ1018','AZ1318']:
  for row in m.records(table,prefix='AZ1001MASTER'):
   r=clone(row,browser+row['key_text'][12:]);reg.put(table,r)
 reg.finish()
 rows=query('SELECT * FROM app_menu_nodes ORDER BY sort_order,node_id');owned=md.scope(rows,'AZ10');ids={r['node_id']:page if r['node_id']=='AZ10' else 'APP:VIDEO:'+hashlib.sha256(r['node_id'].encode()).hexdigest()[:12] for r in owned}
 def insert(row):
  fields=list(row);q.execute('INSERT INTO app_menu_nodes ('+','.join(native.ident(f) for f in fields)+') VALUES ('+','.join(['%s']*len(fields))+')',[row[f] for f in fields])
 for old in owned:
  r=dict(old);r['node_id']=ids[old['node_id']];r['parent_id']=ids.get(old['parent_id']) if old['node_id']!='AZ10' else None;r['source_system']='app';r['source_key']=None;r['local_override']=True
  if old['node_id']=='AZ10':r['parameters']=json.dumps({'layout':'vertical-groups'})
  insert(r)
 for node,kind,title,parent in [('OPEN','menu','Editing comparison','APP:DESIGN'),('COL','browser','Table browser comparison',page)]:
  r={k:None for k in owned[0]};r.update(node_id='APP:VIDEO:'+node,node_kind=kind,title=title,parent_id=parent,required_group='Z',sort_order=9900,source_system='app',local_override=True,active=True,parameters='{}')
  if kind=='menu':r['target_menu_id']=page
  else:r.update(browser_module='AZ',browser_table='1001',browser_id='VDCL01')
  insert(r)
 password=secrets.token_urlsafe(24);username='VIDEO_DEMO_'+secrets.token_hex(3).upper();salt=secrets.token_bytes(16);profile={'username':username,'name':'Design demonstration','group':'Z','company':'DEMO','fileSystem':'CUBE','location':'MASTER','enabled':True}
 q.execute('INSERT INTO web_accounts(username,salt,password_hash,origin,profile) VALUES(%s,%s,%s,"local",%s)',(username,salt,auth.password_hash(password,salt),json.dumps(profile)));db.commit()
config={'username':username,'password':password,'menu':page,'frame':cid,'browser':browser,'column':browser+'001500','route':'APP:VIDEO:COL'}
path=Path('work/video-private.json');path.write_text(json.dumps(config));path.chmod(0o600)
Path('outputs/editor-comparison/demo-identities.json').write_text(json.dumps({k:v for k,v in config.items() if k not in ['password','username']},indent=2))
print('Prepared isolated menu, screen layout and column definitions; private demo account ready.')
