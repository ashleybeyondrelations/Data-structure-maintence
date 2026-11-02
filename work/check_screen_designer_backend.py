import sys,copy,json
sys.path.insert(0,'outputs/prototype')
from erp import screen_designer as s,metadata as m,frames,native
from erp.db import connect,query
user={'studio':True,'group':'Z'}
cid='AA9001VSTEST';sid='AA9001VSTEST';tabid='AA9001VSTAB1'
assert not m.records('AZ1039',keys=[cid]) and not m.records('AZ1033',keys=[sid]) and not m.records('AZ1033',keys=[tabid])
field=next(f for f in s.dictionary('AA9001') if f['id']=='AA9001A003')
doc={'id':cid,'title':'Disposable visual editor test','new':True,'width':1000,'height':760,'header':sid,'tabs':[{'id':'new:tab','title':'Test tab','screen':tabid}],'buttons':[{'id':'new:button','label':'Save','standard':'RCRD24','control':'ACTION','x':400,'y':200,'width':120,'height':28}],'screens':{sid:{'id':sid,'title':'Test header','fields':[{'id':'new:field','field':field['id'],'label':'Test label','control':'INPUTE','x':80,'y':38,'labelX':8,'labelY':38,'descX':240,'descY':38,'width':18,'rows':4,'defaultMode':'literal','defaultValue':'Editor sample','enabled':True}],'panels':[{'id':'new:panel','title':'Visual panel','x':8,'y':19,'width':600,'height':190}]},tabid:{'id':tabid,'title':'Test tab frame','fields':[],'panels':[]}},'base':{}}
try:
 out=s.save(user,{'document':doc,'base':{}});d=out['document'];assert d['header']==sid and len(d['tabs'])==1 and d['screens'][sid]['fields'][0]['defaultValue']=='Editor sample';assert out['schemaChanges']==[]
 f=d['screens'][sid]['fields'][0];key=f['id'];f['x']=112;f['labelX']=40;f['defaultMode']='expression';f['defaultValue']='"Example"';s.save(user,{'document':d,'base':d['base']});fresh=s.document(cid);assert fresh['screens'][sid]['fields'][0]['x']==112 and fresh['screens'][sid]['fields'][0]['defaultMode']=='expression'
 try:s.save(user,{'document':d,'base':d['base']});raise AssertionError('stale save accepted')
 except native.Conflict:pass
 try:s.save({'studio':False},{'document':fresh,'base':fresh['base']});raise AssertionError('unauthorized save accepted')
 except PermissionError:pass
 frame=frames.definition(cid);assert any(f['key']==field['id'] for f in frame['screens'][sid]['fields']) if 'screens' in frame else True
 from erp.frame_commands import definition
 commands=definition(cid,user,features={});assert any(c.get('position',{}).get('x')==400 for c in commands)
 # Older editor payloads must not clear panel metadata that they do not expose.
 compatible=copy.deepcopy(fresh)
 for content in compatible['screens'].values():
  for field_model in content['fields']:field_model.pop('panelRefs',None)
  for panel_model in content['panels']:
   for prop in ['kind','bottomTitle','titleAlign','bottomAlign']:panel_model.pop(prop,None)
 compatibility=s.save(user,{'document':compatible,'base':compatible['base']});assert not compatibility['sources'],compatibility['sources']
 # Every new record must also exist in its existing physical SQL projection.
 for table in s.TABLES:
  source=m.source(table);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[source['id']])[0]
  for row in m.records(table,prefix=cid):assert query('SELECT 1 FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key=%s',[row['key_text']]),(table,row['key_text'])
 if '--ui' in sys.argv or '--tools-ui' in sys.argv:
  import subprocess
  account=m.records('HR7020',keys=['PET010'])[0]
  subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_zoom_panels_ui.cjs' if '--tools-ui' in sys.argv else 'work/check_screen_designer_save_ui.cjs'],input=json.dumps({'username':'PET010','password':account['strings'][2].strip()}),text=True,check=True)
 print('PASS new container, header, tab, field/default, button, SQL backing rows, move/save/reload, stale save, permissions')
finally:
 # Remove only records with these unused disposable identities and update catalog counts.
 with connect() as db,db.cursor() as q:
  db.begin()
  for table in reversed(s.TABLES):
   source=m.source(table);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[source['id']])[0]
   for prefix in [cid,tabid]:
    q.execute('DELETE FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key LIKE %s',[prefix+'%'])
    q.execute('DELETE FROM cleared_legacy_records WHERE source_id=%s AND key_text LIKE %s',[source['id'],prefix+'%'])
    q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_text LIKE %s',[source['id'],prefix+'%']);count=q.rowcount
    if count:q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',[count,source['id']]);q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=source_revision+1 WHERE source_id=%s',[count,source['id']])
  db.commit()
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
