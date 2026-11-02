import sys,copy,json
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,native,column_appearance as c,navigation as nav
from erp.db import connect,query
from register_native import Registrar
user={'studio':True,'group':'Z'};browser='AA9001VGRID1';assert not m.records('AZ1018',keys=[browser]);original_native=[];route='APP:VGRIDTEST'
try:
 with connect() as db,db.cursor() as q:
  db.begin();r=Registrar(q,['AZ1018','AZ1318']);header=copy.deepcopy(m.records('AZ1018',keys=['AA9001MASTER'])[0]);header['key_text']=browser;header['strings'][0]=browser;header['strings'][1]='Disposable visual grid';r.put('AZ1018',header)
  for column in m.records('AZ1318',prefix='AA9001MASTER'):
   col=copy.deepcopy(column);col['key_text']=browser+column['key_text'][12:];col['strings'][0]=col['key_text'];r.put('AZ1318',col)
  r.finish();db.commit()
 initial=c.settings('AA9001',browser,'browser',user);columns=initial['columns'];assert len(columns)>1
 order=[x['id'] for x in reversed(columns)];first=columns[-1];a={**first['appearance'],'width':31,'label':'Visual caption'}
 out=c.save('AA9001',browser,'browser',[{'id':first['id'],'revision':first['revision'],'appearance':a}],user,order=order,revisions={x['id']:x['revision'] for x in columns});assert [x['id'] for x in out['columns']]==order;assert out['columns'][0]['appearance']['width']==31;assert out['columns'][0]['label']=='Visual caption'
 live=m.lookup('AA9001',browser=browser,user=user);assert live['columns'][0]['id']==order[0]
 # Lookup fallback materializes the existing dedicated lookup catalogs, leaving its browser untouched.
 before=c.settings('AA9001',browser,'browser',user);lookup=c.settings('AA9001',browser,'lookup',user);assert lookup['source']=='AZ1318';f=lookup['columns'][0];after=c.save('AA9001',browser,'lookup',[{'id':f['id'],'revision':f['revision'],'appearance':{**f['appearance'],'width':19}}],user);assert after['source']=='AZ1303';assert after['columns'][0]['appearance']['width']==19;assert c.settings('AA9001',browser,'browser',user)['columns']==before['columns'];assert m.lookup('AA9001',browser=browser,context='lookup',user=user)['columns'][0]['appearance']['width']==19
 # Add a control row for an existing dictionary field, never a business column.
 field=next(f for f in out['availableFields'] if f['key']=='AA9001A003');current=c.settings('AA9001',browser,'browser',user);addition={'id':'new:column','key':field['key'],'appearance':{'width':22,'align':'left','visible':True,'wrap':False,'mask':'','precision':0}};new_order=[addition['id']]+[x['id'] for x in current['columns']];result=c.save('AA9001',browser,'browser',[],user,order=new_order,additions=[addition],revisions={x['id']:x['revision'] for x in current['columns']});assert result['columns'][0]['key']==field['key']
 try:c.save('AA9001',browser,'browser',[],user,order=new_order,additions=[addition],revisions={x['id']:x['revision'] for x in current['columns']});raise AssertionError('stale snapshot accepted')
 except native.Conflict:pass
 for table in ['AZ1003','AZ1303','AZ1318']:
  source=m.source(table);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[source['id']])[0]
  for row in m.records(table,prefix=browser):assert query('SELECT 1 FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key=%s',[row['key_text']])
 # Native dictionary descriptors keep browser and lookup layouts independent.
 native_columns=c.settings('AZ1790','AZ1790MASTER','browser',user)['columns'];n=native_columns[0];original_native=[copy.deepcopy(m.records('AZ1002',keys=[n['id']])[0])]
 c.save('AZ1790','AZ1790VGRID1','browser',[{'id':n['id'],'revision':n['revision'],'appearance':{**n['appearance'],'width':26}}],user)
 n2=c.settings('AZ1790','AZ1790VGRID1','lookup',user)['columns'];n2=next(x for x in n2 if x['id']==n['id']);c.save('AZ1790','AZ1790VGRID1','lookup',[{'id':n2['id'],'revision':n2['revision'],'appearance':{**n2['appearance'],'width':13}}],user)
 assert next(x for x in c.settings('AZ1790','AZ1790VGRID1','browser',user)['columns'] if x['id']==n['id'])['appearance']['width']==26
 assert next(x for x in native.lookup('AZ1790',browser='AZ1790VGRID1',context='lookup',user=user)['columns'] if x['id']==n['id'])['appearance']['width']==13
 if '--ui' in sys.argv:
  import subprocess
  with connect() as db,db.cursor() as q:q.execute("INSERT INTO app_menu_nodes(node_id,parent_id,node_kind,title,browser_module,browser_table,browser_id,source_system,local_override,active) VALUES(%s,'APP:DESIGN','browser','Disposable visual grid','AA',9001,'VGRID1','app',TRUE,TRUE)",[route])
  account=m.records('HR7020',keys=['PET010'])[0];subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_visual_columns_ui.cjs'],input=json.dumps({'username':'PET010','password':account['strings'][2].strip(),'route':route}),text=True,check=True)
 print('PASS column resize, caption, order, existing-field add, lookup independence/fallback, native view independence, stale snapshot protection, and SQL projection rows')
finally:
 with connect() as db,db.cursor() as q:
  db.begin();q.execute('DELETE FROM app_menu_nodes WHERE node_id=%s',[route])
  if original_native:
   r=Registrar(q,['AZ1002'])
   for row in original_native:r.put('AZ1002',row,replace=True)
   r.finish()
  for table in ['AZ1303','AZ1318','AZ1003','AZ1018']:
   source=m.source(table);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[source['id']])[0];q.execute('DELETE FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key LIKE %s',[browser+'%']);q.execute('DELETE FROM cleared_legacy_records WHERE source_id=%s AND key_text LIKE %s',[source['id'],browser+'%']);q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_text LIKE %s',[source['id'],browser+'%']);count=q.rowcount
   if count:q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',[count,source['id']]);q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=source_revision+1 WHERE source_id=%s',[count,source['id']])
  db.commit()
 m.CACHE.clear();native.invalidate();nav.CACHE.clear()
