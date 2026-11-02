"""Audit/apply shared Java/web Create metadata. No business records are inserted."""
import argparse,json
from pathlib import Path
from collections import defaultdict
from erp import metadata as m,dictionary_schema as ds,native,sql_storage
from erp.db import connect,query
from erp.migration_policy import archived_note_log_tables,retired_kind,TRANSIENT_OBJECTS
from erp.toolbar_tabs import category
from register_native import Registrar

def plan(tables=None):
 frames={r['key_text'].strip():r for r in m.records('AZ1039')};contents={r['key_text'].strip() for r in m.records('AZ1033')};headers={r['key_text']:r for r in m.records('AZ1001')};state=ds.data();archived=archived_note_log_tables()
 tools=m.records('AZ1312');by=defaultdict(list)
 for r in tools:by[r['key_text'][:12]].append(r)
 links={r['toolbar_key']:r for r in query('SELECT * FROM toolbar_frame_targets')};classes={r['key_text'].strip():r for r in m.records('AZ1036')};groups={};changes={};custom=[];missing=[]
 for browser in m.records('AZ1018'):
  table=browser['key_text'][:6];spec=state['tableRows'].get(table)
  if tables and table not in tables:continue
  if not spec or spec['role']=='platform' or table in archived or table in TRANSIENT_OBJECTS or retired_kind(headers[table]) or float(browser['numbers'][146] or 0):continue
  if spec['adapter']=='columns' and not spec['allow_create']:continue
  prefix=table+(browser['strings'][27].strip() or 'MASTER').ljust(6);groups.setdefault(prefix,[]).append(browser)
 def target_for(prefix,preferred=None):
  table=prefix[:6];spec=ds.definition(table)
  candidates=[preferred,spec.get('editor')]
  candidates += [links[r['key_text']]['frame_id'] for r in by[prefix] if r['key_text'] in links and r['key_text'].endswith('01')]
  candidates += [table+'CREATE',table+'MASTER',table+'ADMINS']
  candidates += sorted(k for k in frames if k[:6]==table)
  return next((k.strip() for k in candidates if k and k.strip() in frames and k[:6]==table and not float(frames[k.strip()]['numbers'][38] or 0) and not float(frames[k.strip()]['numbers'][92] or 0)),table+'MASTER')
 def update(row,target,added=False):
  key=row['key_text'];class_id='EDIT'+target.strip();old=classes.get(class_id)
  if old and old['strings'][4].strip() and ''.join(v.strip() for v in old['strings'][2:5])!=target.strip():raise ValueError('Conflicting Java frame class: '+class_id)
  if old and not old['strings'][4].strip() and old['strings'][15].strip() not in ['', 'edit'+target.strip()+'.java']:raise ValueError('Class belongs to a custom implementation: '+class_id)
  changes[key]={'key':key,'target':target,'classId':class_id,'added':added,'beforeClass':row['strings'][9].strip(),'beforeCreate':bool(float(row['numbers'][8] or 0)),'beforeCopyLookup':not bool(float(row['numbers'][10] or 0))}
  if target not in frames:missing.append({'toolbar':key[:12],'editor':target,'reason':'No editor container exists; Create remains visibly unavailable.'})
 # Normalize ordinary Create actions, including the former web-only new-container shortcut.
 for prefix in groups:
  existing=[]
  for row in by[prefix]:
   if category(row)!='TOOLBAR' or not float(row['numbers'][8] or 0):continue
   cid=row['strings'][9].strip();c=classes.get(cid)
   if row['strings'][16].strip():custom.append({'tool':row['key_text'],'classId':cid,'actionId':row['strings'][16].strip()});continue
   ordinary=not cid or cid=='WEB:SCREEN:NEW' or cid.startswith('EDIT') or c and c['strings'][4].strip()
   if not ordinary:custom.append({'tool':row['key_text'],'classId':cid});continue
   linked=links.get(row['key_text']);preferred=''.join(v.strip() for v in c['strings'][2:5]) if c and c['strings'][4].strip() else linked['frame_id'] if linked else None
   target=preferred.strip() if preferred and preferred[:6]!=prefix[:6] else target_for(prefix,preferred);update(row,target)
   if target[:6]==prefix[:6] and not row['strings'][17].strip() and not float(row['numbers'][3] or 0):existing.append(row)
  if existing:continue
  # One ordinary record Create per effective BDK toolbar; keep specialized commands too.
  occupied={r['key_text'][12:] for r in by[prefix]}
  slot=next((i for i in [2,*range(25,99),*range(3,25)] if str(i).zfill(2) not in occupied),None)
  if slot is None:raise ValueError('No free toolbar slot for '+prefix)
  fake={'key_text':prefix+str(slot).zfill(2),'strings':['']*91,'numbers':['0']*30}
  update(fake,target_for(prefix),True)
 return {'toolChanges':list(changes.values()),'specializedJavaActions':custom,'missingEditors':missing,'toolbarCount':len(groups)}

def install(tables=None):
 report=plan(tables)
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   q.execute('SELECT revision FROM metadata_epoch WHERE id=1 FOR UPDATE');q.fetchone()
   reg=Registrar(q,['AZ1036','AZ1312','AZ1012']);rows={r['key_text']:r for r in m.records('AZ1312')};classes={r['key_text'].strip():r for r in m.records('AZ1036')};frames={r['key_text'].strip():r for r in m.records('AZ1039')}
   toolbar_headers={r['key_text']:r for r in m.records('AZ1012')}
   for item in report['toolChanges']:
    key=item['key'];target=item['target'];cid=item['classId'];frame=frames.get(target);existing=rows.get(key)
    if key[:12] not in toolbar_headers:
     header=reg.record('AZ1012',key[:12]);header['strings'][0]=header['key_text'];header['strings'][1]='Record toolbar';reg.put('AZ1012',header);toolbar_headers[key[:12]]=header
    elif not toolbar_headers[key[:12]]['strings'][0]:
     header=toolbar_headers[key[:12]];header['strings'][0]=header['key_text'];reg.put('AZ1012',header,replace=True)
    if cid not in classes:
     r=reg.record('AZ1036',cid.ljust(60));r['strings'][0]=r['key_text'];r['strings'][1]=('Create / edit '+(frame['strings'][1].strip() if frame else target))[:90];r['strings'][2:6]=[target[:2],target[2:6],target[6:],''];r['strings'][15]='edit'+target+'.java';reg.put('AZ1036',r);classes[cid]=r
    else:
     r=classes[cid]
     if r['strings'][2:5]!=[target[:2],target[2:6],target[6:]] or not r['strings'][0]:r['strings'][0]=r['key_text'];r['strings'][2:5]=[target[:2],target[2:6],target[6:]];reg.put('AZ1036',r,replace=True)
    r=existing or reg.record('AZ1312',key)
    r['strings'][0]=key
    if len(r['strings'])<91:r['strings'].extend(['']*(91-len(r['strings'])))
    r['strings'][2]=('Create '+(frame['strings'][1].strip() if frame else target))[:20] if target[:6]!=key[:6] else 'Create record';r['strings'][3]='';r['strings'][9]=cid;r['strings'][90]='TOOLBAR';r['numbers'][8]='1';r['numbers'][9]='1';r['numbers'][10]='1'
    if not existing:
     r['strings'][1]=('Create '+(frame['strings'][1].strip() if frame else target))[:90];r['strings'][4]=frame['strings'][39].strip() if frame else 'Z';r['numbers'][0]='2'
    reg.put('AZ1312',r,replace=bool(existing))
    # Create uses the actual Java class target; no second frame-target authority.
    q.execute('DELETE FROM toolbar_target_provenance WHERE toolbar_key=%s',[key]);q.execute('DELETE FROM toolbar_frame_targets WHERE toolbar_key=%s',[key])
   reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 m.CACHE.clear();native.invalidate();sql_storage.refresh()
 return report
if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('--apply',action='store_true');parser.add_argument('--report',type=Path);args=parser.parse_args();result=install() if args.apply else plan()
 if args.report:args.report.write_text(json.dumps(result,indent=2)+'\n')
 print(json.dumps({'toolChanges':len(result['toolChanges']),'added':sum(i['added'] for i in result['toolChanges']),'toolbars':result['toolbarCount'],'specializedJavaActions':len(result['specializedJavaActions']),'missingEditors':result['missingEditors']},indent=2))
