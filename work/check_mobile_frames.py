import sys,copy,json,subprocess
sys.path.insert(0,'outputs/prototype')
from erp import screen_designer as sd,frame_variants as v,metadata as m,native,frames
from erp.db import connect,query
from test_sessions import SessionTests,Client
user={'studio':True,'group':'Z'}
cid='AA9001VMDSK1';sid='AA9001VMPAN1';tab='AA9001VMSTAB';mid='AA9001VMMOB1';prefixes={cid,sid,tab,mid}
for table in sd.TABLES:
 for key in prefixes:assert not m.records(table,prefix=key),(table,key)
panel={'id':'new:outer','title':'Contact','x':8,'y':19,'width':700,'height':350,'kind':'vertical'}
inner={'id':'new:inner','title':'Details','x':24,'y':38,'width':650,'height':260,'kind':'horizontal'}
fields=[{'id':'new:f'+str(i),'field':'AA9001'+code,'label':label,'control':'INPUTE','x':80+i*250,'y':80,'labelX':80+i*250,'labelY':57,'descX':80+i*250,'descY':110,'width':22,'rows':4,'defaultMode':'literal','defaultValue':'Preserved default '+str(i),'enabled':True,'panelRefs':{'horizontal':'new:inner','vertical':'new:outer'}} for i,(code,label) in enumerate([('A003','Country'),('A004','Customer reference')])]
doc={'id':cid,'title':'Mobile variant test','new':True,'width':1000,'height':760,'header':sid,'tabs':[{'id':'new:tab','title':'Extra','screen':tab}],'buttons':[{'id':'new:button','label':'Save','standard':'RCRD24','control':'ACTION','x':500,'y':250,'width':120,'height':28}],'screens':{sid:{'id':sid,'title':'Desktop header','fields':fields,'panels':[panel,inner]},tab:{'id':tab,'title':'Extra','fields':[],'panels':[]}},'base':{}}
accounts=False
try:
 desktop=sd.save(user,{'document':doc,'base':{}})['document'];baseline={t:[copy.deepcopy(r) for prefix in prefixes for r in m.records(t,prefix=prefix)] for t in sd.TABLES}
 try:v.create({'studio':False},{'source':cid});raise AssertionError('non-studio copy accepted')
 except PermissionError:pass
 try:v.create(user,{'source':cid,'id':mid,'base':{}});raise AssertionError('stale source accepted')
 except native.Conflict:pass
 result=v.create(user,{'source':cid,'id':mid,'width':352,'base':desktop['base']});prefixes.update(result['panelCopies'].values());mobile=result['document'];assert mobile['width']==352 and mobile['isMobile'];assert mobile['alternateFrameId']==cid;assert sd.document(cid)['alternateFrameId']==mid
 assert set(result['panelCopies']).isdisjoint(result['panelCopies'].values())
 for t,rows in baseline.items():
  for old in rows:
   fresh=m.records(t,keys=[old['key_text']])[0]
   if t=='AZ1039' and old['key_text']==cid:old['strings'][38]=mid[6:]
   assert fresh['strings']==old['strings'] and fresh['numbers']==old['numbers'],(t,old['key_text'])
 header=mobile['screens'][mobile['header']];assert header['fields'][0]['x']==header['fields'][1]['x'];assert header['fields'][1]['y']>header['fields'][0]['y']+32
 assert all(f['defaultValue'].startswith('Preserved default') for f in header['fields']);assert len(header['panels'])==2
 assert sd.save(user,{'document':mobile,'base':mobile['base']})['sources']==[],'no-op mobile save rewrote data'
 changed=sd.document(mid);changed['screens'][changed['header']]['fields'][0]['label']='Mobile country';sd.save(user,{'document':changed,'base':changed['base']});assert sd.document(cid)['screens'][sid]['fields'][0]['label']=='Country'
 assert v.select(cid,'mobile',user)==mid and v.select(cid,'desktop',user)==cid
 for t in sd.TABLES:
  src=m.source(t);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[src['id']])[0]
  for prefix in prefixes:
   for row in m.records(t,prefix=prefix):assert query('SELECT 1 FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key=%s',[row['key_text']]),(t,row['key_text'])
 SessionTests.setUpClass();accounts=True;client=Client();client.login(SessionTests.users['admin'],SessionTests.password)
 definition=client.request('/api/frame?screen='+cid+'&mode=mobile')[0];assert definition['id']==mid and definition['requestedFrameId']==cid
 evaluated=client.request('/api/frame/evaluate',{'screen':mid,'event':'new'})[0];assert 'values' in evaluated
 if '--ui' in sys.argv:
  extra=copy.deepcopy(doc);extra_ids={cid:'AA9001VMDSK2',sid:'AA9001VMPAN2',tab:'AA9001VMSTA2'};extra['id']=extra_ids[cid];extra['header']=extra_ids[sid];extra['tabs'][0]['screen']=extra_ids[tab];extra['screens']={extra_ids[k]:{**value,'id':extra_ids[k]} for k,value in extra['screens'].items()};prefixes.update(extra_ids.values());prefixes.add('AA9001VMMOB2');sd.save(user,{'document':extra,'base':{}})
  output=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_mobile_frames.cjs'],input=json.dumps({'username':SessionTests.users['admin'],'password':SessionTests.password,'desktop':cid,'mobile':mid,'createSource':'AA9001VMDSK2','createMobile':'AA9001VMMOB2'}),text=True,capture_output=True);print(output.stdout);print(output.stderr);assert output.returncode==0
 print('PASS isolated clone, nested vertical layout, unchanged desktop, reciprocal SQL links, defaults, no-op save, mobile edits, physical backing rows, permission/stale guards, HTTP mobile launch/evaluate')
finally:
 if accounts:SessionTests.tearDownClass()
 for mobile_id in [mid,'AA9001VMMOB2']:
  rows=m.records('AZ1039',keys=[mobile_id])
  if rows:
   if rows[0]['strings'][15].strip():prefixes.add(mobile_id[:6]+rows[0]['strings'][15].strip())
   prefixes.update(sd.ref(t) for t in m.records('AZ1439',prefix=mobile_id))
 with connect() as db,db.cursor() as q:
  db.begin()
  for t in reversed(sd.TABLES):
   src=m.source(t);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',[src['id']])[0]
   for prefix in prefixes:
    q.execute('DELETE FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key LIKE %s',[prefix+'%']);q.execute('DELETE FROM cleared_legacy_records WHERE source_id=%s AND key_text LIKE %s',[src['id'],prefix+'%']);q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_text LIKE %s',[src['id'],prefix+'%']);count=q.rowcount
    if count:q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',[count,src['id']]);q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=source_revision+1 WHERE source_id=%s',[count,src['id']])
  db.commit()
 m.CACHE.clear();frames.CACHE.clear();native.invalidate()
