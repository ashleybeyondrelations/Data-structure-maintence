"""Build a reviewable plan before writing any interpreted dictionary rows."""
import collections,json,re,hashlib
from pathlib import Path
from erp import metadata as m
from erp.db import query,ROOT
from erp.interpretation import raw_parts,field_profile,bean_fields,label,field_record

def plan():
 target=json.loads((ROOT.parents[1]/'work/interpreted-target-tables.json').read_text());report={t['table']:t for t in json.loads((ROOT.parent/'sources-without-key-metadata.json').read_text())['tables']};tables=[]
 for table in target['tables']:
  if m.records('AZ1002',prefix=table):raise ValueError('Existing field definitions: '+table)
  source=m.source(table);records=query('SELECT key_hash,key_text,strings,numbers,raw_record FROM legacy_records WHERE source_id=%s ORDER BY key_text',(source['id'],));native=[];raw=[]
  for row in records:
   st=json.loads(row['strings']) if isinstance(row['strings'],str) else row['strings'];nu=json.loads(row['numbers']) if isinstance(row['numbers'],str) else row['numbers']
   if isinstance(st,list) and isinstance(nu,list):native.append((row,st,nu))
   else:raw.append((row,raw_parts(row['raw_record'],row['key_text'])))
  mode='native_arrays' if len(native)==len(records) else 'raw_delimited_text';overlays=[];decoded=[];warnings=[]
  if mode=='native_arrays':decoded=native
  else:
   counts=collections.Counter(len(parts) for _,parts in raw if parts);size,count=counts.most_common(1)[0] if counts else (0,0)
   if count>=max(1,len(records)*.95):
    for row,parts in raw:
     if parts and len(parts)==size:decoded.append((row,parts,[]));overlays.append({'keyHash':row['key_hash'].hex(),'rawSha':hashlib.sha256(row['raw_record']).hexdigest(),'strings':parts,'numbers':[]})
    warnings.append('Raw delimiter positions interpreted as text slots; native string/number boundary and semantic names are unknown.')
   else:mode='key_only';warnings.append('No reliable body layout; only the complete legacy key is defined.')
   if len(decoded)<len(records):warnings.append(str(len(records)-len(decoded))+' record bodies require layout review and are not decoded.')
  bean_path=ROOT.parents[1]/'work/interpreted-java-beans/rise'/('bean'+table+'.java');bean=bean_fields(bean_path.read_text()) if bean_path.exists() and mode=='native_arrays' else {}
  maxkey=max((len(r['key_text']) for r in records),default=1);keybean=bean.get('C000',{}) if len([c for c in bean if c.startswith('C')])==1 else {};name=keybean.get('name','recordId')
  fields=[{'record':field_record(table,'C000',name,label(name),maxkey,key_width=maxkey),'provenance':{'confidence':'medium','basis':'Complete observed key retained as text; component boundaries and C5 ownership are not inferred.','reviewRequired':True,'profile':field_profile([r['key_text'] for r in records])}}]
  for axis,prefix in [(1,'A'),(2,'N')]:
   count=max((len(x[axis]) for x in decoded),default=0)
   for index in range(1 if prefix=='A' else 0,count):
    code=prefix+str(index).zfill(3);values=[x[axis][index] if index<len(x[axis]) else '' for x in decoded];profile=field_profile(values);hint=bean.get(code);name=hint['name'] if hint else ('text' if prefix=='A' else 'number')+str(index).zfill(3);kind='BOOLEAN' if hint and hint['javaType']=='Boolean' else 'NUMBER' if prefix=='N' else 'CHAR';width=max(profile['maxLength'],hint['length'] if hint else 1)
    record=field_record(table,code,name,label(name),width,kind=kind,hidden=not hint and profile['nonempty']==0);record['numbers'][5]=str(profile['maxScale']) if prefix=='N' else '0'
    fields.append({'record':record,'provenance':{'confidence':'high' if hint else 'medium' if mode=='native_arrays' else 'low','basis':'Existing Java bean + observed data' if hint else 'Observed native array position; semantic name provisional' if mode=='native_arrays' else 'Observed raw delimiter position; semantic name provisional','reviewRequired':True,'profile':profile}})
  s=['']*41;n=['0']*63;s[0]=table;s[1]=report[table]['description'][:90];s[3]='interpreted_'+table.lower();s[18]='Interpreted';s[24]=source['path'].split('/')[0];s[32]='INPUTE';s[40]='INTERPRETED';n[62]='1'
  tables.append({'table':table,'header':{'key_text':table,'strings':s,'numbers':n},'source':{'id':source['id'],'path':source['path'],'rowCount':len(records),'revision':source['revision'],'exportSha':source['export_sha']},'mode':mode,'decodedRecordBodies':len(decoded),'warnings':warnings,'fields':fields,'overlays':overlays})
 result={'status':'planned','origin':'interpreted_from_table_data','explicitlyDefined':False,'tables':tables,'excluded':{k:v for k,v in target.items() if k!='tables'},'fieldCount':sum(len(t['fields']) for t in tables),'tableCount':len(tables),'modeCounts':dict(collections.Counter(t['mode'] for t in tables)),'businessRecordsUnchanged':True}
 (ROOT.parents[1]/'work/interpreted-metadata-plan.json').write_text(json.dumps(result,indent=2));summary={k:v for k,v in result.items() if k!='tables'};(ROOT.parent/'interpreted-metadata-plan-summary.json').write_text(json.dumps(summary,indent=2));print(json.dumps(summary,indent=2))
if __name__=='__main__':plan()
