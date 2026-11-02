"""Derive default implementations; retain only native container implementation aliases."""
import collections,json,re
from erp.db import query,connect,ROOT
from erp import metadata as m
from erp.screen_links import implementation_target
from retire_screen_classes import encoded

def run():
 path=ROOT.parent/'container-implementation-normalization.json'
 if path.exists():print(path.read_text());return
 header_source=m.source('AZ1039');field_source=m.source('AZ1002');registry={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')};changes=[];counts=collections.Counter()
 for row in query('SELECT * FROM legacy_records WHERE source_id=%s',(header_source['id'],)):
  strings=json.loads(row['strings']) if isinstance(row['strings'],str) else row['strings'];symbol=strings[6].strip();target=implementation_target(row['key_text'],symbol)
  if not symbol:continue
  if target['kind']=='java_implementation_symbol':continue
  alias='' if target['id']==row['key_text'].strip() else target['containerId'];changes.append((row,strings,alias));counts['derivedSelfImplementations' if not alias else 'explicitImplementationAliases']+=1
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text());transitions=[]
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   for row,strings,alias in changes:
    nums=json.loads(row['numbers']) if isinstance(row['numbers'],str) else row['numbers'];q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',(header_source['id'],row['key_hash']));strings[6]=alias;q.execute('UPDATE legacy_records SET strings=%s,raw_record=%s WHERE source_id=%s AND key_hash=%s',(json.dumps(strings),encoded(strings,nums,len(row['raw_record'])),header_source['id'],row['key_hash']))
   q.execute('SELECT * FROM legacy_records WHERE source_id=%s AND key_text=%s',(field_source['id'],'AZ1039A006'));row=q.fetchone();strings=json.loads(row['strings']) if isinstance(row['strings'],str) else row['strings'];nums=json.loads(row['numbers']) if isinstance(row['numbers'],str) else row['numbers'];q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',(field_source['id'],row['key_hash']));strings[1]='Implementation Container ID';strings[3]='implementationContainerId';strings[6]=strings[7]='XXXXXX';nums[2]='6';q.execute('UPDATE legacy_records SET strings=%s,description=%s,raw_record=%s WHERE source_id=%s AND key_hash=%s',(json.dumps(strings),strings[1],encoded(strings,nums,len(row['raw_record'])),field_source['id'],row['key_hash']))
   for source in [header_source,field_source]:
    sid=source['id'];q.execute('UPDATE sources SET revision=revision+1 WHERE id=%s',(sid,));q.execute('UPDATE c5_migration_sources SET source_revision=%s WHERE source_id=%s',(source['revision']+1,sid));transitions.append({'table':source['table_id'],'sourceId':sid,'operation':'native_container_implementation_references','before':{'revision':source['revision'],'sha':source['export_sha'],'rows':source['row_count']},'after':{'revision':source['revision']+1,'sha':source['export_sha'],'rows':source['row_count']}})
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
  # Publish the native field plus a derived compatibility symbol for Java readers.
  view=registry[header_source['id']]['sql_name'];q.execute('SHOW CREATE VIEW `'+view+'`');old=q.fetchone()['Create View'];q.execute('INSERT IGNORE INTO c5_retired_screen_projections VALUES(%s,%s)',(view,old));q.execute('SELECT VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(view,));sql=q.fetchone()['VIEW_DEFINITION'];sql,n=re.subn(r'\bas\s+`javaClassId`','as `implementationContainerId`',sql,count=1,flags=re.I);assert n==1
  raw="TRIM(COALESCE(JSON_UNQUOTE(JSON_EXTRACT(`r`.`strings`,'$[6]')),''))";compat="CASE WHEN "+raw+"='' THEN CONCAT('EDIT',`r`.`key_text`) WHEN CHAR_LENGTH("+raw+")>10 AND UPPER(LEFT("+raw+",4))='EDIT' THEN "+raw+" ELSE CONCAT('EDIT',LEFT(`r`.`key_text`,6),"+raw+") END AS `javaClassId`";loc=re.search(r'\sfrom\s',sql,re.I).start();sql=sql[:loc]+','+compat+sql[loc:];q.execute('CREATE OR REPLACE VIEW `'+view+'` AS '+sql)
 manifest['tables'].extend(transitions);manifest_path.write_text(json.dumps(manifest,indent=2));report={'summary':dict(counts),'updatedContainerRows':len(changes),'field':'AZ1039A006','sqlName':'implementationContainerId','legacySymbolComputedOnly':True,'containerContentLinksUnchanged':True,'sourceTransitions':transitions};path.write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
 retirement=ROOT.parent/'screen-class-retirement.json';data=json.loads(retirement.read_text());data['summary'].pop('preservedContainerImplementationSymbols',None);data['summary'].update(dict(counts));data['implementationNormalization']='container-implementation-normalization.json';retirement.write_text(json.dumps(data,indent=2))
if __name__=='__main__':run()
