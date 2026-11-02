"""Save/load a dynamic screen property without adding dictionary fields."""
import sys
sys.path.insert(0,'outputs/prototype')
from erp import screen_designer as sd, metadata as m, native, frames, sql_storage
from erp.db import query,connect
cid='AA9001TMPTST'
assert not m.records('AZ1039',keys=[cid])
before=query('SELECT COUNT(*) n FROM azField')[0]['n']
doc={'id':cid,'title':'Disposable temporary property test','new':True,'width':600,'height':400,'header':cid,'tabs':[],'buttons':[],'screens':{cid:{'id':cid,'title':'Temporary property','fields':[{'id':'new:temporary','field':'','label':'Dynamic count','control':'INPUTE','x':100,'y':40,'labelX':8,'labelY':40,'descX':250,'descY':40,'width':12,'rows':1,'enabled':True,'temporaryBinding':{'object':'context','property':'count','type':'integer','sensitive':False,'default':7}}],'panels':[]}},'base':{}}
try:
 result=sd.save({'username':'TEST','studio':True,'group':'Z'},{'document':doc,'base':{}})
 fresh=sd.document(cid);field=fresh['screens'][cid]['fields'][0]
 assert field['field']=='' and field['temporaryBinding']['default']==7
 assert field['temporaryBinding']['property']=='count'
 compiled,_=m.definition(cid)
 assert compiled['fields'][0]['temporaryBinding']['type']=='integer'
 assert query('SELECT COUNT(*) n FROM azField')[0]['n']==before
 # Keep Java expressions through web-only temporary binding and label edits.
 from erp.native import ident
 control=fresh['screens'][cid]['fields'][0]['id']
 java_col=query('SELECT sqlName FROM azField WHERE fieldKey=%s',['AZ1333A045'])[0]['sqlName']
 with connect() as db,db.cursor() as q:q.execute('UPDATE azScreenField SET '+ident(java_col)+'=%s WHERE __legacy_key=%s',['JAVA_COMPAT_SENTINEL',control])
 fresh=sd.document(cid);f=fresh['screens'][cid]['fields'][0]
 f['field']='AZ1030N001';f['control']='CHECKB';f['temporaryBinding'].update(type='boolean',default=False);f['defaultMode']='literal';f['defaultValue']='false'
 sd.save({'username':'TEST','studio':True,'group':'Z'},{'document':fresh,'base':fresh['base']})
 fresh=sd.document(cid);f=fresh['screens'][cid]['fields'][0];assert f['field']=='AZ1030N001';f['label']='Shared Java/web boolean'
 sd.save({'username':'TEST','studio':True,'group':'Z'},{'document':fresh,'base':fresh['base']})
 raw=m.records('AZ1333',keys=[control])[0];assert raw['strings'][45].strip()=='JAVA_COMPAT_SENTINEL'
 runtime=m.definition(cid)[0]['fields'][0];assert runtime['dictionaryField']=='AZ1030N001' and runtime['binding']['kind']=='temporary' and not runtime['default']['expression']
 fresh=sd.document(cid);fresh['screens'][cid]['fields'][0]['field']=''
 sd.save({'username':'TEST','studio':True,'group':'Z'},{'document':fresh,'base':fresh['base']})
 assert not sd.document(cid)['screens'][cid]['fields'][0]['field']
 print('PASS: dictionary-free and dual-bound temporary fields saved/reloaded/compiled; Java expression preserved; no dictionary field added.')
finally:
 with connect() as db,db.cursor() as q:
  for table in reversed(sd.TABLES):
   backing=sql_storage.definition(m.source(table)['id'])['sqlName']
   q.execute('DELETE FROM '+native.ident(backing)+' WHERE __legacy_key LIKE %s',[cid+'%'])
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
