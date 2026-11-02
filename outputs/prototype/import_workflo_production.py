"""Import only MF4017/MF4317 from a workflo mysqldump into existing metadata.

The dump is read-only. Two connection-local TEMPORARY tables decode its SQL;
the rest of the dump is never executed. Run without --apply to inspect a plan.
"""
import argparse,datetime,decimal,gzip,hashlib,json,re
from collections import Counter
from pathlib import Path
from erp import metadata as m
from erp.db import connect,query,ROOT

TABLES={'apmfProductionBrowser':'MF4017','apmfProBrowserItems':'MF4317'}
def normal(value):
 if isinstance(value,(bytes,bytearray)):return int.from_bytes(value,'big')
 if isinstance(value,(datetime.date,datetime.datetime)):return value.isoformat()
 if isinstance(value,decimal.Decimal):return str(value)
 return value

def stage(cursor,path):
 create=None;buffer=[]
 with gzip.open(path,'rt',encoding='utf-8') as stream:
  for line in stream:
   match=re.match(r'CREATE TABLE `([^`]+)`',line)
   if match and match[1] in TABLES:create=match[1];buffer=[]
   if create:
    buffer.append(line)
    if line.rstrip().endswith(';'):
     sql=''.join(buffer).replace('CREATE TABLE `'+create+'`','CREATE TEMPORARY TABLE `_workflo_'+TABLES[create]+'`',1)
     cursor.execute(sql);create=None
    continue
   match=re.match(r'INSERT INTO `([^`]+)` VALUES ',line)
   if match and match[1] in TABLES:
    cursor.execute(line.replace('INSERT INTO `'+match[1]+'`','INSERT INTO `_workflo_'+TABLES[match[1]]+'`',1))
 result={}
 for table in TABLES.values():
  cursor.execute('SELECT * FROM `_workflo_'+table+'`');result[table]=cursor.fetchall()
 return result

def make_record(table,row,fields,lengths):
 parent=str(row['productionBrowserId']).strip()
 if not parent or len(parent)>12:raise ValueError('Invalid production-browser group key')
 key=parent.ljust(12)
 if table=='MF4317':
  child=str(row['proBrowserItemsId']).strip()
  if len(child)>4:raise ValueError('Production-browser child exceeds its four-character source key: '+parent+':'+child)
  key+=str(int(child)).zfill(4) if child.isdigit() else child.ljust(4)
 ss=['']*lengths[0];nn=['0']*lengths[1];lookup={k.casefold():v for k,v in row.items()}
 for field in fields:
  code=field['key_text'][6:];name=field['strings'][3].strip().casefold()
  if code[:1] not in ('A','N') or not code[1:].isdigit() or name not in lookup:continue
  value=lookup[name];index=int(code[1:]);array=ss if code[0]=='A' else nn
  if index>=len(array):raise ValueError('Field extends past the source array: '+field['key_text'])
  if value is None:value='' if code[0]=='A' else '0'
  elif isinstance(value,(datetime.date,datetime.datetime)):value=value.toordinal()+1721425
  else:value=normal(value)
  array[index]=str(value)
 ss[0]=key
 return {'key_text':key,'strings':ss,'numbers':nn,'description':ss[1][:512],
         'raw_record':json.dumps({'format':'workflo-sql-import-v1','table':table,'columns':{k:normal(v) for k,v in row.items()}},ensure_ascii=False).encode('utf-8')}

def run(path,apply=False):
 from erp.sql_storage import catalog
 if apply and catalog():raise ValueError('SQL tables are authoritative. This initial-import tool cannot overwrite migrated records; use the SQL record writer.')
 digest=hashlib.sha256(path.read_bytes()).hexdigest();checksum=Path(str(path)+'.sha256')
 if checksum.exists() and checksum.read_text().split()[0]!=digest:raise ValueError('Dump checksum mismatch')
 output=ROOT.parent/'workflo-production-import.json';manifest_path=ROOT.parent/'unused-business-data-clearing.json'
 if output.exists() and json.loads(output.read_text()).get('dumpSha256')==digest and apply:
  return {**json.loads(output.read_text()),'alreadyImported':True}
 sources={t:m.source(t) for t in TABLES.values()};fields={t:m.records('AZ1002',prefix=t) for t in sources};existing={t:{r['key_text']:r for r in m.records(t)} for t in sources}
 registry={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')};table_keys={(r['moduleId'],int(r['tableId'])) for r in query('SELECT moduleId,tableId FROM c5_numeric_12')}
 plan={'dump':path.name,'dumpSha256':digest,'policy':'merge by composite identity; workflo replaces matching definitions; existing unmatched BDK definitions retained; nonnumeric child keys preserved and flagged, never assigned invented IDs','tables':{},'transitions':[],'unresolvedTableReferences':[],'nonnumericChildKeys':[]}
 with connect() as db,db.cursor() as q:
  q.execute("SET SESSION sql_mode='NO_ENGINE_SUBSTITUTION'")
  staged=stage(q,path);prepared={}
  for table,rows in staged.items():
   schema=json.loads(sources[table]['schema_json']);lengths=(schema['string_upper']+1,schema['numeric_upper']+1)
   prepared[table]=[make_record(table,r,fields[table],lengths) for r in rows]
   keys=[r['key_text'] for r in prepared[table]]
   if len(keys)!=len(set(keys)):raise ValueError('Duplicate normalized keys in '+table)
   added=updated=unchanged=0
   for r in prepared[table]:
    old=existing[table].get(r['key_text'])
    if not old:added+=1
    elif old['strings']==r['strings'] and old['numbers']==r['numbers']:unchanged+=1
    else:updated+=1
   plan['tables'][table]={'sourceId':sources[table]['id'],'dumpRows':len(rows),'beforeRows':len(existing[table]),'inserted':added,'updated':updated,'unchanged':unchanged,'afterRows':len(existing[table])+added,'unmappedColumns':sorted({k for r in rows for k in r}-{f['strings'][3].strip() for f in fields[table]})}
  for r in prepared['MF4317']:
   if not r['key_text'][12:].strip().isdigit():plan['nonnumericChildKeys'].append(r['key_text'])
   module,number=r['strings'][2].strip(),r['strings'][3].strip()
   if module and number not in ('','0000') and (not number.isdigit() or (module,int(number)) not in table_keys):plan['unresolvedTableReferences'].append({'key':r['key_text'],'table':module+number})
  plan['productionItemGroups']=dict(Counter(r['strings'][0][:12].strip() for r in prepared['MF4317']))
  plan['queryExpressionRows']=sum(any(r['strings'][i].strip() for i in [5,6,8]) for r in prepared['MF4317'])
  if not apply:
   (ROOT.parent/'workflo-production-import-plan.json').write_text(json.dumps(plan,indent=2));return plan
  manifest=json.loads(manifest_path.read_text());q.execute('SET SESSION sql_mode=DEFAULT');db.begin()
  try:
   for table in ['MF4017','MF4317']:
    source=sources[table];sid=source['id'];reg=registry.get(sid);mapping=json.loads(reg['column_map']) if reg else {};defs={f['key_text'][6:]:f for f in fields[table]}
    q.execute('SELECT revision,row_count FROM sources WHERE id=%s FOR UPDATE',(sid,));current=q.fetchone()
    if current['revision']!=source['revision'] or current['row_count']!=source['row_count']:raise ValueError('Source changed during import planning; retry')
    types={c['COLUMN_NAME']:c['DATA_TYPE'] for c in query('SELECT COLUMN_NAME,DATA_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(reg['backing_table'],))} if reg else {}
    bindings={code:m.slot(table+code,defs[code]) for code in mapping}
    for record in prepared[table]:
     key=record['key_text'];old=existing[table].get(key)
     if old and old['strings']==record['strings'] and old['numbers']==record['numbers']:continue
     key_bytes=key.encode('latin1');key_hash=hashlib.sha256(key_bytes).digest()
     if old:q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',(sid,key_hash))
     q.execute('INSERT INTO legacy_records(source_id,key_hash,key_bytes,key_text,raw_record,strings,numbers,description) VALUES(%s,%s,%s,%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE raw_record=VALUES(raw_record),strings=VALUES(strings),numbers=VALUES(numbers),description=VALUES(description)',(sid,key_hash,key_bytes,key,record['raw_record'],json.dumps(record['strings']),json.dumps(record['numbers']),record['description']))
     if reg:
      values={'__legacy_hash':key_hash,'__legacy_key':key}
      for code,name in mapping.items():
       binding=bindings[code];value=key[binding['start']:binding['start']+binding['length']].strip() if binding['kind']=='key' else record[binding['kind']][binding['index']].strip()
       if types[name] in ('bigint','int','smallint','tinyint','mediumint'):
        if value and not re.fullmatch(r'[+-]?\d+',value):
         values[name]=None;q.execute('INSERT INTO c5_numeric_issues(source_id,key_hash,field_id,reason,legacy_value) VALUES(%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE reason=VALUES(reason),legacy_value=VALUES(legacy_value)',(sid,key_hash,table+code,'Invalid numeric key',json.dumps(value)))
        else:values[name]=int(value) if value else None
       else:values[name]=value or None
      module,number=values.get('moduleid'),values.get('tableid')
      if not module or not number or (module,number) not in table_keys:
       values['moduleid']=values['tableid']=None
       if module and number:q.execute('INSERT INTO c5_numeric_issues(source_id,key_hash,field_id,reason,legacy_value) VALUES(%s,%s,%s,%s,%s) ON DUPLICATE KEY UPDATE reason=VALUES(reason),legacy_value=VALUES(legacy_value)',(sid,key_hash,'MF4317A003','Target record not found',json.dumps([module,str(number)])))
      names=list(values);q.execute('INSERT INTO `'+reg['backing_table']+'` ('+','.join('`'+n+'`' for n in names)+') VALUES ('+','.join(['%s']*len(names))+') ON DUPLICATE KEY UPDATE '+','.join('`'+n+'`=VALUES(`'+n+'`)' for n in names),list(values.values()))
    stats=plan['tables'][table]
    if stats['inserted'] or stats['updated']:
     q.execute('UPDATE sources SET row_count=%s,revision=revision+1 WHERE id=%s',(stats['afterRows'],sid))
     if reg:q.execute('UPDATE c5_migration_sources SET row_count=%s,source_revision=%s WHERE source_id=%s',(stats['afterRows'],source['revision']+1,sid))
     before={'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']};after={**before,'revision':source['revision']+1,'rows':stats['afterRows']};plan['transitions'].append({'table':table,'sourceId':sid,'operation':'import_workflo_production_metadata','before':before,'after':after,'dumpSha256':digest})
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
  manifest['tables'].extend(plan['transitions']);manifest_path.write_text(json.dumps(manifest,indent=2));plan['applied']=True;output.write_text(json.dumps(plan,indent=2));return plan

if __name__=='__main__':
 parser=argparse.ArgumentParser();parser.add_argument('dump',type=Path);parser.add_argument('--apply',action='store_true');args=parser.parse_args();result=run(args.dump,args.apply);print(json.dumps({k:v for k,v in result.items() if k not in ('productionItemGroups','transitions','unresolvedTableReferences')},indent=2));print('Unresolved table references:',len(result['unresolvedTableReferences']))
