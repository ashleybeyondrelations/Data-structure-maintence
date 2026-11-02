"""Selective MF4017/MF4317 merge from an isolated reference DB into native SQL.
Inspection is the default; unrelated data and metadata are never imported.
"""
import argparse,copy,datetime,decimal,json,re
from collections import Counter
from pathlib import Path
from erp import metadata as m,production,native
from erp.db import connect,query
from import_workflo_production import make_record
from register_native import Registrar
TABLES={'MF4017':'apmfProductionBrowser','MF4317':'apmfProBrowserItems'}
def identity(table,key):return production.identity(key) if table=='MF4317' else key.strip().casefold()
def equal(a,b,numeric=False):
 if numeric:
  try:return decimal.Decimal(a or 0)==decimal.Decimal(b or 0)
  except decimal.InvalidOperation:pass
 return str(a or '')==str(b or '')
def run(database,apply=False):
 if not re.fullmatch('beycube_reference_[a-z0-9_]+',database):raise ValueError('Choose an isolated reference database.')
 plan={'referenceDatabase':database,'policy':'merge only mapped MF4017/MF4317 fields by composite identity; preserve unmatched local records and unmapped fields; no business records or dictionary import','tables':{},'menuReferences':[],'ambiguousMenus':[],'deferredItems':[]};changes=[];reference_items=set();revisions={};table_ids={r['key_text'] for r in m.records('AZ1001')}
 for table,sqlname in TABLES.items():
  rows=query('SELECT * FROM `'+database+'`.`'+sqlname+'`');fields=m.records('AZ1002',prefix=table);existing={identity(table,r['key_text']):r for r in m.records(table)};source=m.source(table);schema=json.loads(source['schema_json']);revisions[table]=source['revision'];counts=Counter();mapped={f['strings'][3].strip().casefold() for f in fields};unmapped=sorted({k for r in rows for k in r if k.casefold() not in mapped and k not in ['productionBrowserId','proBrowserItemsId']});seen=set()
  for row in rows:
   decoded=make_record(table,row,fields,(schema['string_upper']+1,schema['numeric_upper']+1));ident=identity(table,decoded['key_text'])
   if ident in seen:raise ValueError('Duplicate normalized source identity: '+str(ident))
   seen.add(ident);old=existing.get(ident)
   if table=='MF4317':
    target=''.join(v.strip() for v in decoded['strings'][2:4])
    if target and target not in table_ids:
     plan['deferredItems'].append({'group':row['productionBrowserId'],'item':row['proBrowserItemsId'],'targetTable':target,'reason':'Target table is absent from the active dictionary (including intentionally archived tables). Definition retained in reference DB.'});counts['deferred']+=1;continue
   if old:
    merged=copy.deepcopy(old);changed=False;columns={k.casefold() for k in row}
    for field in fields:
     code=field['key_text'][6:]
     if code[0] not in 'AN' or code=='A000' or field['strings'][3].strip().casefold() not in columns:continue
     kind='strings' if code[0]=='A' else 'numbers';index=int(code[1:]);value=decoded[kind][index]
     if not equal(old[kind][index],value,kind=='numbers'):merged[kind][index]=value;changed=True
    if not changed:counts['unchanged']+=1;continue
    changes.append((table,merged,True));counts['updated']+=1
   else:changes.append((table,decoded,False));counts['inserted']+=1
  if table=='MF4317':reference_items=seen
  plan['tables'][table]={'referenceRows':len(rows),'beforeRows':len(existing),'unmatchedLocalPreserved':len(set(existing)-seen),'unmappedReferenceColumns':unmapped,**counts}
 # Match the legacy INTERPRET.menuBrowser SYSTEM/Menu override rule, but store
 # the selected identity explicitly rather than relying on runtime guessing.
 allitems={identity('MF4317',r['key_text']):r for r in m.records('MF4317')}
 for table,r,_ in changes:
  if table=='MF4317':allitems[identity(table,r['key_text'])]=r
 for node in query("SELECT node_id,parameters,browser_module,browser_table,browser_id FROM app_menu_nodes WHERE node_kind='browser' AND source_system='java' AND active=TRUE"):
  params=json.loads(node['parameters']) if isinstance(node['parameters'],str) else node['parameters'] or {}
  if params.get('productionReference'):continue
  browser=(node['browser_module'] or '')+str(node['browser_table'] or '').zfill(4)+(node['browser_id'] or '');index=params.get('index') or 'MASTER'
  candidates=[r for r in allitems.values() if identity('MF4317',r['key_text']) in reference_items and r['key_text'][:12].strip().upper()=='SYSTEM' and 'menu override' in r['strings'][1].lower() and ''.join(v.strip() for v in r['strings'][2:5])==browser and r['strings'][7].strip() in (index,'MASTER')]
  if len(candidates)==1:
   r=candidates[0];params={**params,'productionReference':{'group':r['key_text'][:12].strip(),'item':r['key_text'][12:].strip()}};plan['menuReferences'].append({'node':node['node_id'],'browser':browser,'parameters':params})
  elif len(candidates)>1:plan['ambiguousMenus'].append({'node':node['node_id'],'browser':browser,'candidates':[{'group':r['key_text'][:12].strip(),'item':r['key_text'][12:].strip()} for r in candidates]})
 if apply:
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    for table,revision in revisions.items():
     q.execute('SELECT revision FROM sources WHERE table_id=%s FOR UPDATE',[table])
     if q.fetchone()['revision']!=revision:raise ValueError('Production metadata changed during planning. Retry.')
    reg=Registrar(q,list(TABLES))
    for table,row,replace in changes:reg.put(table,row,replace=replace)
    for node in plan['menuReferences']:q.execute('UPDATE app_menu_nodes SET parameters=%s,local_override=TRUE WHERE node_id=%s',[json.dumps(node['parameters']),node['node']])
    for node in plan['ambiguousMenus']:q.execute('UPDATE app_menu_nodes SET disabled_reason=%s,local_override=TRUE WHERE node_id=%s AND (disabled_reason IS NULL OR disabled_reason=%s)',['Choose an explicit production-browser item: multiple SYSTEM Menu override records match.',node['node'],''])
    plan['sources']=reg.finish();db.commit()
   except BaseException:db.rollback();raise
  m.CACHE.clear();native.invalidate()
 plan['applied']=apply;return plan
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--database',default='beycube_reference_20261102');p.add_argument('--apply',action='store_true');p.add_argument('--report',type=Path,default=Path('validation/beycube-production-plan.json'));a=p.parse_args();report=run(a.database,a.apply);a.report.write_text(json.dumps(report,indent=2,default=str)+'\n');print(json.dumps(report,indent=2,default=str))
