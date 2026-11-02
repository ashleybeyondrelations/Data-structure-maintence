import sys
sys.path.insert(0,'outputs/prototype')
from erp import screen_designer as s,metadata as m,native,frames
from erp.db import connect,query
cid='AZ1790VNPAN1';assert not m.records('AZ1039',keys=[cid]) and not m.records('AZ1033',keys=[cid])
model={'id':cid,'title':'Disposable native panel screen','new':True,'width':900,'height':600,'header':cid,'tabs':[],'buttons':[],'base':{},'screens':{cid:{'id':cid,'title':'Native panel content','fields':[{'id':'new:field','field':'AZ1790C000','label':'Node','control':'INPUTE','x':80,'y':57,'labelX':16,'labelY':57,'descX':300,'descY':57,'width':24,'rows':4,'enabled':True,'unpinned':True,'defaultMode':'inherit','defaultValue':''}],'panels':[{'id':'new:panel','title':'Native group','kind':'horizontal','x':8,'y':19,'width':500,'height':190,'border':'LINE_BORDER'}]}}}
try:
 result=s.save({'studio':True},{'document':model,'base':{}});frame=frames.definition(cid);content=frame['screens'][cid];assert content.get('native') and content['layout']['panels'];assert content['layout']['panels'][0]['title']=='Native group';print('PASS native SQL screens honor explicitly authored panel objects while preserving native field bindings')
finally:
 with connect() as db,db.cursor() as q:
  db.begin()
  for table in reversed(s.TABLES):
   source=m.source(table);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[source['id']])[0];q.execute('DELETE FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key LIKE %s',[cid+'%']);q.execute('DELETE FROM cleared_legacy_records WHERE source_id=%s AND key_text LIKE %s',[source['id'],cid+'%']);q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_text LIKE %s',[source['id'],cid+'%']);count=q.rowcount
   if count:q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',[count,source['id']]);q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=source_revision+1 WHERE source_id=%s',[count,source['id']])
  db.commit()
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
