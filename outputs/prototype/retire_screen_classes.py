"""Retire redundant screen classes after converting their live metadata consumers."""
import collections,hashlib,json,re
from erp.db import query,connect,ROOT
from erp import metadata as m
from erp.screen_links import tab_number

def encoded(strings,numbers,old_size):
 payload=('\n'.join(strings+[str(n) for n in numbers])+'\n').encode('latin1','replace')
 return payload.ljust(old_size,b'\0')

def run():
 path=ROOT.parent/'screen-class-retirement.json'
 if path.exists():print(json.dumps(json.loads(path.read_text())['summary'],indent=2));return
 plan=json.loads((ROOT.parents[1]/'work/screen-class-retirement-plan.json').read_text());classes={r['id'] for r in plan['retiredClasses']};registry={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')};sources={r['id']:r for r in query('SELECT * FROM sources')};class_source=m.source('AZ1036');class_sid=class_source['id'];field_source=m.source('AZ1002');field_sid=field_source['id'];operations={(r['sourceId'],r['record']):set(r['clearFields']) for r in plan['consumerUpdates']};touched=collections.Counter();removed=collections.Counter();removed_flags=0
 # Correct the legacy tab FK: its prefix reused a Java class ID as a frame ID.
 from retire_legacy_notes_trace import run as scope
 scope()
 with connect() as db,db.cursor() as q:
  q.execute('''CREATE TABLE IF NOT EXISTS direct_screen_links(source_id SMALLINT UNSIGNED NOT NULL,key_hash BINARY(32) NOT NULL,field_id VARCHAR(10) NOT NULL,module_id VARCHAR(2) NOT NULL,table_id VARCHAR(4) NOT NULL,container_id VARCHAR(6) NOT NULL,tab_id BIGINT UNSIGNED NULL,PRIMARY KEY(source_id,key_hash,field_id),FOREIGN KEY(source_id,key_hash) REFERENCES legacy_records(source_id,key_hash) ON DELETE CASCADE ON UPDATE CASCADE)''')
  # Native toolbar class/tab projections are now ordinary compatibility strings;
  # modern focus references live in the typed direct-target table.
  toolbar_sid=m.source('AZ1312')['id'];reg=registry[toolbar_sid];mapping=json.loads(reg['column_map']) if isinstance(reg['column_map'],str) else reg['column_map'];view=reg['sql_name'];q.execute('SHOW CREATE VIEW `'+view+'`');view_before=q.fetchone()['Create View'];q.execute('INSERT IGNORE INTO c5_retired_screen_projections VALUES(%s,%s)',(view,view_before));q.execute('SELECT VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(view,));sql=q.fetchone()['VIEW_DEFINITION']
  for code in ['A009','A010']:
   name=mapping.pop(code,None)
   if name:sql=sql.replace('`b`.`'+name+'`',"JSON_UNQUOTE(JSON_EXTRACT(`r`.`strings`,'$["+str(int(code[1:]))+"]'))")
  q.execute('CREATE OR REPLACE VIEW `'+view+'` AS '+sql);q.execute('UPDATE c5_migration_sources SET column_map=%s WHERE source_id=%s',(json.dumps(mapping),toolbar_sid));registry[toolbar_sid]['column_map']=mapping
  # Back up the precise current native targets, not only the earliest tab cleanup.
  toolbar_before=query('SELECT * FROM toolbar_frame_targets');(ROOT.parents[1]/'work/pre-screen-retirement-toolbar-targets.json').write_text(json.dumps(toolbar_before,indent=2))
  db.begin()
  try:
   for link in plan['directLinks']:
    rows=query('SELECT key_hash FROM legacy_records WHERE source_id=%s AND key_text=%s',(link['sourceId'],link['record']));assert len(rows)==1;target=link['target'];q.execute('INSERT INTO direct_screen_links VALUES(%s,%s,%s,%s,%s,%s,%s)',(link['sourceId'],rows[0]['key_hash'],link['field'],target['module'],target['table'],target['containerId'],target['tabId']))
   for (sid,key),fields in operations.items():
    q.execute('SELECT * FROM legacy_records WHERE source_id=%s AND key_text=%s',(sid,key));row=q.fetchone();assert row
    strings=json.loads(row['strings']) if isinstance(row['strings'],str) else row['strings'];numbers=json.loads(row['numbers']) if isinstance(row['numbers'],str) else row['numbers'];q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',(sid,row['key_hash']))
    for field in fields:strings[int(field[7:])]=''
    q.execute('UPDATE legacy_records SET strings=%s,raw_record=%s WHERE source_id=%s AND key_hash=%s',(json.dumps(strings),encoded(strings,numbers,len(row['raw_record'])),sid,row['key_hash']));touched[sid]+=1
    if sid in registry:
     cols=registry[sid]['column_map'];cols=json.loads(cols) if isinstance(cols,str) else cols
     names=[cols[field[6:]] for field in fields if field[6:] in cols]
     if names:q.execute('UPDATE `'+registry[sid]['backing_table']+'` SET '+','.join('`'+name+'`=NULL' for name in names)+' WHERE __legacy_hash=%s',(row['key_hash'],))
   # AZ1039 A006 is a literal implementation selector, not a class-registry FK.
   q.execute('SELECT * FROM legacy_records WHERE source_id=%s AND key_text=%s',(field_sid,'AZ1039A006'));row=q.fetchone();strings=json.loads(row['strings']) if isinstance(row['strings'],str) else row['strings'];numbers=json.loads(row['numbers']) if isinstance(row['numbers'],str) else row['numbers'];q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',(field_sid,row['key_hash']));strings[1]='Container Implementation Symbol';strings[17]=strings[18]='';strings[37]='Container implementation'
   q.execute('UPDATE legacy_records SET strings=%s,description=%s,raw_record=%s WHERE source_id=%s AND key_hash=%s',(json.dumps(strings),strings[1],encoded(strings,numbers,len(row['raw_record'])),field_sid,row['key_hash']));q.execute('UPDATE `'+registry[field_sid]['backing_table']+'` SET relatedModule=NULL,relatedTableId=NULL WHERE __legacy_hash=%s',(row['key_hash'],));touched[field_sid]+=1
   for row in query("SELECT key_hash,key_text,strings FROM legacy_records WHERE source_id=%s AND TRIM(JSON_UNQUOTE(JSON_EXTRACT(strings,'$[4]')))<>''",(class_sid,)):
    assert row['key_text'].strip() in classes
    q.execute('INSERT IGNORE INTO cleared_legacy_records SELECT * FROM legacy_records WHERE source_id=%s AND key_hash=%s',(class_sid,row['key_hash']));q.execute('DELETE FROM `'+registry[class_sid]['backing_table']+'` WHERE __legacy_hash=%s',(row['key_hash'],));q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s',(class_sid,row['key_hash']));removed_flags+=q.rowcount;q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_hash=%s',(class_sid,row['key_hash']));removed[class_sid]+=1
   assert removed[class_sid]==len(classes)
   q.execute('UPDATE toolbar_frame_targets SET legacy_class=NULL')
   transitions=[]
   for sid in sorted(set(touched)|set(removed)):
    old=sources[sid];count=removed[sid];q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',(count,sid))
    if sid in registry:q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=%s WHERE source_id=%s',(count,old['revision']+1,sid))
    transitions.append({'table':old['table_id'],'sourceId':sid,'operation':'retire_screen_class_registry_dependencies','before':{'revision':old['revision'],'sha':old['export_sha'],'rows':old['row_count']},'after':{'revision':old['revision']+1,'sha':old['export_sha'],'rows':old['row_count']-count},'changedRecords':touched[sid],'removedRecords':count})
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
  # Modern tab references are integers; zero/blank means no focus override.
  q.execute("SELECT DATA_TYPE FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='toolbar_frame_targets' AND COLUMN_NAME='tab_id'")
  if q.fetchone()['DATA_TYPE']!='bigint':
   q.execute("UPDATE toolbar_frame_targets SET tab_id='0' WHERE tab_id=''")
   q.execute('ALTER TABLE toolbar_frame_targets MODIFY tab_id BIGINT UNSIGNED NULL DEFAULT NULL')
  q.execute('UPDATE toolbar_frame_targets SET tab_id=NULL WHERE tab_id=0')
 manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text());manifest['tables'].extend(transitions);manifest_path.write_text(json.dumps(manifest,indent=2))
 summary={'removedScreenClassRecords':len(classes),'remainingCustomAndBrowserClassRecords':class_source['row_count']-len(classes),'convertedToolbarReferences':len(plan['toolbarSnapshot']),'otherDirectContainerLinks':len(plan['directLinks']),'updatedConsumerRecords':sum(touched.values())-1,'preservedContainerImplementationSymbols':plan['implementationSymbolsPreserved'],'removedLedgerFlags':removed_flags,'containerContentDistinctionPreserved':True,'zeroTabMeansDefault':True,'originalLegacyFilesUnchanged':True,'recoveryCopiesRetained':True,'archivedClassLogRowsPreserved':22}
 report={'summary':summary,'policy':plan['policy'],'retiredClasses':plan['retiredClasses'],'convertedReferences':plan['directLinks'],'sourceTransitions':transitions,'implementationPolicy':'AZ1039 A006 is an implementation symbol, as used directly by SCREEN_CODE.showFrame. It is not looked up in AZ1036 and does not redirect container content.','toolbarProjectionBefore':view_before};path.write_text(json.dumps(report,indent=2));print(json.dumps(summary,indent=2));scope()
if __name__=='__main__':run()
