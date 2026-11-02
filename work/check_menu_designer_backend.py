import sys,copy,json,uuid,subprocess
sys.path.insert(0,'outputs/prototype')
from erp import menu_designer as d,metadata as m,native,menu_generator,navigation as nav
from erp.db import connect,query
user={'studio':True,'group':'Z'};created=[];rid=None;browser='AA9001MDTEST';inline_title='Disposable inline menu '+uuid.uuid4().hex;owner='new:testroot';child='new:testchild'
assert not m.records('AZ1018',keys=[browser]) and not m.records('AZ1018',keys=['AA9001MDUI01'])
def page(id,title):return {'id':id,'title':title,'requiredGroup':'Z','new':True,'groups':[{'id':id,'title':'Page buttons','direct':True,'parent':None,'buttons':[]}],'base':None}
def button(id,title,kind,target):return {'id':id,'title':title,'kind':kind,'target':target,'requiredGroup':'','feature':'','permission':'','disabledReason':'','parameters':{}}
root=page(owner,'Disposable menu designer');sub=page(child,'Disposable submenu');root['groups'].append({'id':'new:group','title':'Vertical group','direct':False,'parent':owner,'buttons':[button('new:link','Open submenu','menu',child),button('new:browser','Open new browser','browser',browser)],'requiredGroup':'','feature':'','permission':'','disabledReason':''});sub['groups'][0]['buttons']=[button('new:existing','Existing browser','browser','AA9001MASTER')]
try:
 result=d.save(user,{'pages':[root,sub],'browsers':[{'id':browser,'title':'Disposable browser','template':'AA9001MASTER'}]});created=list(result['ids'].values());rid=result['ids'][owner];cid=result['ids'][child];assert result['schemaChanges']==[];doc=d.document(rid);assert doc['groups'][1]['buttons'][0]['target']==cid;assert m.records('AZ1018',keys=[browser]);assert m.records('AZ1318',prefix=browser.ljust(12));assert query("SELECT browser_key FROM app_menu_links WHERE node_id=%s",[result['ids']['new:browser']])[0]['browser_key']==browser
 # Hidden source groups and their active descendants must remain untouched by visual saves.
 hidden='APP:MDHIDDEN:'+uuid.uuid4().hex;hidden_button='APP:MDHIDDENBUTTON:'+uuid.uuid4().hex
 with connect() as db,db.cursor() as q:
  q.execute("INSERT INTO app_menu_nodes(node_id,parent_id,node_kind,title,source_system,local_override,active) VALUES(%s,%s,'group','Hidden source group','app',TRUE,FALSE)",[hidden,rid]);q.execute("INSERT INTO app_menu_nodes(node_id,parent_id,node_kind,title,target_menu_id,source_system,local_override,active) VALUES(%s,%s,'menu','Hidden descendant',%s,'app',TRUE,TRUE)",[hidden_button,hidden,cid])
 created.extend([hidden,hidden_button]);doc=d.document(rid);hidden_before=query('SELECT * FROM app_menu_nodes WHERE node_id IN (%s,%s) ORDER BY node_id',[hidden,hidden_button]);d.save(user,{'pages':[doc]});assert hidden_before==query('SELECT * FROM app_menu_nodes WHERE node_id IN (%s,%s) ORDER BY node_id',[hidden,hidden_button]);doc=d.document(rid)
 # Legacy layout groups legitimately have no caption; preserve that SQL value.
 group_key=doc['groups'][1]['id']
 with connect() as db,db.cursor() as q:q.execute('UPDATE app_menu_nodes SET title=%s WHERE node_id=%s',['',group_key])
 blank=d.document(rid);d.save(user,{'pages':[blank]});assert d.document(rid)['groups'][1]['title']==''
 with connect() as db,db.cursor() as q:q.execute('UPDATE app_menu_nodes SET title=%s WHERE node_id=%s',['Vertical group',group_key])
 doc=d.document(rid)
 # Reorder, caption, and move between vertical groups, then reopen.
 original=copy.deepcopy(doc);g=doc['groups'][1];g['buttons'].reverse();g['buttons'][0]['title']='Changed caption';doc['groups'][0]['buttons'].append(g['buttons'].pop());saved=d.save(user,{'pages':[doc]});fresh=d.document(rid);assert fresh['groups'][1]['buttons'][0]['title']=='Changed caption';assert len(fresh['groups'][0]['buttons'])==1
 try:d.save(user,{'pages':[original]});raise AssertionError('stale save accepted')
 except native.Conflict:pass
 try:d.save({'studio':False},{'pages':[fresh]});raise AssertionError('unauthorized save accepted')
 except PermissionError:pass
 # Existing query/toolbar parameters and browser/template records are preserved.
 untouched={r['node_id']:copy.deepcopy(r) for r in d.scope(query('SELECT * FROM app_menu_nodes'),rid)}
 before=query('SELECT * FROM app_menu_nodes WHERE node_id=%s',[fresh['groups'][1]['buttons'][0]['id']])[0];fresh['groups'][1]['buttons'][0]['title']='Caption only';d.save(user,{'pages':[fresh]});after=query('SELECT * FROM app_menu_nodes WHERE node_id=%s',[before['node_id']])[0];assert before['parameters']==after['parameters'];assert before['browser_id']==after['browser_id'];assert before['source_system']==after['source_system']
 for r in d.scope(query('SELECT * FROM app_menu_nodes'),rid):
  if r['node_id']!=before['node_id']:assert r==untouched[r['node_id']],('unrelated menu metadata changed',r['node_id'])
 no_op=d.document(rid);d.save(user,{'pages':[no_op]});assert d.document(rid)['base']==no_op['base']
 # Render an isolated root to verify the same SQL nodes produce vertical groups and launch targets.
 rows=query('SELECT * FROM app_menu_links');r=next(r for r in rows if r['node_id']==rid);r['parent_id']=rid;r['node_id']='APP:ROOT'
 for row in rows:
  if row['parent_id']==rid:row['parent_id']='APP:ROOT'
 rows=[r for r in rows if r['node_id'] in set(created)|{'APP:ROOT'} and (r['node_id']!='APP:ROOT' or r['title']=='Disposable menu designer')]
 browsers={r['key_text']:r for r in m.records('AZ1018')};_,rendered,routes=menu_generator.render(rows,user,browsers,lambda key:{'kind':'browser','browser':key},{});assert rendered['APP:ROOT']['layout']=='vertical-groups';assert any(r['browser']==browser for r in routes.values())
 # Make the disposable page reachable without changing any existing row.
 link='APP:MDTESTLINK:'+uuid.uuid4().hex
 with connect() as db,db.cursor() as q:q.execute("INSERT INTO app_menu_nodes(node_id,parent_id,node_kind,title,target_menu_id,source_system,local_override,active) VALUES(%s,'APP:DESIGN','menu','Disposable visual editor test',%s,'app',TRUE,TRUE)",[link,rid])
 created.append(link)
 if '--ui' in sys.argv:
  account=m.records('HR7020',keys=['PET010'])[0];subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_menu_designer_ui.cjs'],input=json.dumps({'username':'PET010','password':account['strings'][2].strip(),'page':rid,'child':cid,'browser':browser,'pageTitle':inline_title}),text=True,check=True)
 print('PASS menu creation, group moves/order, inline page/browser creation, backing browser/column metadata, live rendering, caption preservation, stale saves and studio permission')
finally:
 for extra in query("SELECT node_id FROM app_menu_nodes WHERE node_kind='page' AND title=%s AND source_system='app' AND local_override=TRUE",[inline_title]):
  created.extend(r['node_id'] for r in d.scope(query('SELECT * FROM app_menu_nodes'),extra['node_id']))
 if rid:
  created=list(set(created)|{r['node_id'] for r in d.scope(query('SELECT * FROM app_menu_nodes'),rid)})
 with connect() as db,db.cursor() as q:
  db.begin()
  # Self-references must be cleared before deleting these disposable menu nodes.
  if created:
   slots=','.join(['%s']*len(created));q.execute('UPDATE app_menu_nodes SET parent_id=NULL,target_menu_id=NULL WHERE node_id IN ('+slots+')',created);q.execute('DELETE FROM app_menu_nodes WHERE node_id IN ('+slots+')',created)
  for table,browser in [(t,b) for t in ['AZ1318','AZ1018'] for b in ['AA9001MDTEST','AA9001MDUI01']]:
   src=m.source(table);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[src['id']])[0];q.execute('DELETE FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key LIKE %s',[browser+'%']);q.execute('DELETE FROM cleared_legacy_records WHERE source_id=%s AND key_text LIKE %s',[src['id'],browser+'%']);q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_text LIKE %s',[src['id'],browser+'%']);count=q.rowcount
   if count:q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',[count,src['id']]);q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=source_revision+1 WHERE source_id=%s',[count,src['id']])
  db.commit()
 m.CACHE.clear();native.invalidate();nav.CACHE.clear()
