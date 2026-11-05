"""Generate/edit/reload disposable mobile metadata, then remove its reserved records.
Run from the repository root with ERP_DB_CONFIG and PYTHONPATH=outputs/prototype.
No existing application definitions or business rows are edited.
"""
import copy,json,secrets
from pathlib import Path
from erp import screen_designer as sd,frame_variants as v,metadata as m,native,sql_storage
from erp.db import connect
suffix=secrets.token_hex(2).upper();cid='AA9001Q'+suffix;sid='AA9001H'+suffix;mid='AA9001R'+suffix
owners={cid,sid,mid};user={'studio':True,'group':'Z'};report={'desktop':cid,'mobile':mid}
for owner in owners:assert not m.records('AZ1036',prefix='EDIT'+owner)
for t in sd.TABLES:
 for key in owners:assert not m.records(t,prefix=key)
fields=[{'id':'new:'+str(i),'field':'AA9001'+code,'label':label,'control':'INPUTE','x':80+i*250,'y':80,'labelX':80+i*250,'labelY':57,'descX':80+i*250,'descY':110,'width':width,'rows':4,'defaultMode':'literal','defaultValue':'Preserved '+str(i),'enabled':True,'panelRefs':{'horizontal':'new:inner','vertical':'new:outer'}} for i,(code,label,width) in enumerate([('A003','Country',6),('A004','Reference',6),('A001','Description',40)])]
panels=[{'id':'new:outer','title':'Identity','x':8,'y':19,'width':1000,'height':350,'kind':'vertical'},{'id':'new:inner','title':'Identity','x':24,'y':38,'width':950,'height':260,'kind':'horizontal'}]
doc={'id':cid,'title':'Disposable mobile generation validation','new':True,'width':1100,'height':760,'header':sid,'tabs':[],'buttons':[{'id':'new:save','label':'Save','standard':'RCRD24','control':'ACTION','x':500,'y':400,'width':120,'height':28}],'screens':{sid:{'id':sid,'title':'Identity','fields':fields,'panels':panels}},'base':{}}
try:
 desktop=sd.save(user,{'document':doc,'base':{}})['document']
 before={t:m.records(t,prefix=cid if t in ['AZ1039','AZ1439','AZ1339'] else sid) for t in sd.TABLES}
 result=v.create(user,{'source':cid,'id':mid,'width':352,'base':desktop['base']});owners.update(result['panelCopies'].values());mobile=result['document'];header=mobile['screens'][mobile['header']]
 assert header['fields'][0]['labelY']==header['fields'][1]['labelY'];assert header['fields'][0]['x']!=header['fields'][1]['x']
 assert [f['defaultValue'] for f in header['fields']]==['Preserved 0','Preserved 1','Preserved 2']
 assert all(f['placement']['absolute'] for f in header['fields'])
 assert sd.save(user,{'document':mobile,'base':mobile['base']})['sources']==[]
 for t,rows in before.items():
  for old in rows:
   fresh=m.records(t,keys=[old['key_text']])[0]
   if t=='AZ1039':old['strings'][38]=mid[6:]
   assert old['strings']==fresh['strings'] and old['numbers']==fresh['numbers'],(t,old['key_text'])
 changed=sd.document(mid);changed['screens'][changed['header']]['fields'][0]['label']='Mobile country';sd.save(user,{'document':changed,'base':changed['base']})
 try:v.create(user,{'source':cid,'id':'RETRY','width':352,'base':sd.document(cid)['base']});raise AssertionError('Existing mobile overwritten')
 except native.Conflict:pass
 assert sd.document(mid)['screens'][mobile['header']]['fields'][0]['label']=='Mobile country'
 model=m.definition(mobile['header'])[0]
 Path('validation/mobile-generator/generated-model.json').write_text(json.dumps(model,default=str,indent=2)+'\n')
 report.update(savedAndReloaded=True,noOpSave=True,desktopUnchangedExceptAlternate=True,manualEditPreserved=True,existingAlternateRejected=True,fieldDefaultsPreserved=True)
finally:
 # Remove only records belonging to the newly reserved disposable identities.
 with connect() as db,db.cursor() as q:
  db.begin()
  for table in ['AZ1333','AZ1633','AZ1439','AZ1339','AZ1039','AZ1033','AZ1036']:
   source=m.source(table);spec=sql_storage.definition(source['id'])
   for owner in owners:
    if table=='AZ1036':
     q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE TRIM(__legacy_key)=%s',['EDIT'+owner])
    else:q.execute('DELETE FROM '+native.ident(spec['sqlName'])+' WHERE LEFT(__legacy_key,12)=%s',[owner.ljust(12)])
  q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
 m.CACHE.clear();native.invalidate()
 report['disposableRecordsRemoved']=True
 Path('validation/mobile-generator/sql-roundtrip.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(report))
