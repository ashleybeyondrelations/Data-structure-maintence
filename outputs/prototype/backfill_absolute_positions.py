"""Initialize only missing web coordinates, preserving all legacy positioning."""
import hashlib,json
from erp import dictionary_schema as ds,native,metadata as m,sql_storage
from erp.db import connect
from erp.positioning import PARTS

def backfill():
 reports={}
 for table in ['AZ1333','AZ1633']:
  spec=ds.definition(table);by={c['code']:c['name'] for c in spec['columns']};name=native.ident(spec['sqlName'])
  parts=PARTS if table=='AZ1333' else [('x',90,0,None,8),('y',91,2,None,19)]
  legacy=sorted({l for _,a,l,t,u in parts}|{t for _,a,l,t,u in parts if t is not None}|({61} if table=='AZ1333' else set()))
  columns=[native.ident(by[f'N{i:03}']) for i in legacy];flag=native.ident(by['N096']);assignments=[];mismatches=[]
  for _,a,l,t,u in parts:
   dest=native.ident(by[f'N{a:03}']);expr='COALESCE('+native.ident(by[f'N{l:03}'])+',0)*'+str(u)
   if t is not None:expr+='+COALESCE('+native.ident(by[f'N{t:03}'])+',0)'
   expr='FLOOR(('+expr+')+0.5)'
   assignments.append(dest+'='+expr);mismatches.append('NOT ('+dest+' <=> ('+expr+'))')
  with connect() as db,db.cursor() as q:
   db.begin()
   try:
    # Lock this dataset while computing the baseline and performing its backfill.
    q.execute('SELECT __legacy_hash,'+','.join(columns)+' FROM '+name+' ORDER BY __legacy_hash FOR UPDATE');before=hashlib.sha256(json.dumps(q.fetchall(),default=str,sort_keys=True).encode()).hexdigest()
    q.execute('SELECT COUNT(*) n FROM '+name+' WHERE '+flag+'=1 AND ('+' OR '.join(mismatches)+')');previous_differences=q.fetchone()['n']
    q.execute('UPDATE '+name+' SET '+','.join(assignments+[flag+'=1'])+' WHERE '+flag+' IS NULL OR '+flag+'=0');updated=q.rowcount
    q.execute('SELECT __legacy_hash,'+','.join(columns)+' FROM '+name+' ORDER BY __legacy_hash');after=hashlib.sha256(json.dumps(q.fetchall(),default=str,sort_keys=True).encode()).hexdigest()
    q.execute('SELECT COUNT(*) n FROM '+name+' WHERE '+flag+'=1 AND ('+' OR '.join(mismatches)+')');differences=q.fetchone()['n']
    if before!=after or differences!=previous_differences:raise ValueError('Backfill validation failed: legacy values or placement changed.')
    db.commit();reports[table]={'initialized':updated,'legacyUnchanged':before==after,'legacySHA256':before,'newPlacementMismatches':differences-previous_differences}
   except BaseException:db.rollback();raise
 sql_storage.invalidate();native.invalidate();m.CACHE.clear()
 return reports
if __name__=='__main__':print(json.dumps(backfill(),indent=2))
