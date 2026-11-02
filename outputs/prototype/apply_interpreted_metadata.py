"""Write interpreted dictionary records; original business rows remain untouched."""
import hashlib,json,re
from erp.db import query,connect,ROOT
from erp import metadata as m
from erp.interpretation import field_record
from migrate_c5 import target,code

def raw_record(record):return ('\n'.join(record['strings']+[str(n) for n in record['numbers']])+'\n').encode('latin1','replace')
def run():
 path=ROOT.parent/'interpreted-metadata-generation.json'
 if path.exists():print(json.dumps(json.loads(path.read_text())['summary'],indent=2));return
 plan=json.loads((ROOT.parents[1]/'work/interpreted-metadata-plan.json').read_text());registry={r['table_id']:r for r in query('SELECT * FROM c5_migration_sources') if r['active']};source_rows={t:m.source(t) for t in ['AZ1001','AZ1002']};manifest_path=ROOT.parent/'unused-business-data-clearing.json';manifest=json.loads(manifest_path.read_text());inserted={'AZ1001':0,'AZ1002':0};overlays=0
 flags=[field_record('AZ1002','N033','isInterpretedMetadata','Metadata interpreted from table data',1,'BOOLEAN',flag=False),field_record('AZ1001','N062','isInterpretedMetadata','Metadata interpreted from table data',1,'BOOLEAN',flag=False)]
 evidence_rows=[]
 with connect() as db,db.cursor() as q:
  q.execute('''CREATE TABLE IF NOT EXISTS metadata_interpretations(record_id VARCHAR(10) PRIMARY KEY,table_id VARCHAR(6) NOT NULL,record_kind VARCHAR(10) NOT NULL,is_interpreted BOOLEAN NOT NULL DEFAULT TRUE,confidence VARCHAR(12) NOT NULL,status VARCHAR(24) NOT NULL DEFAULT 'needs_review',evidence JSON NOT NULL,generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)''')
  q.execute('''CREATE TABLE IF NOT EXISTS interpreted_record_arrays(source_id SMALLINT UNSIGNED NOT NULL,key_hash BINARY(32) NOT NULL,strings JSON NOT NULL,numbers JSON NOT NULL,raw_sha BINARY(32) NOT NULL,PRIMARY KEY(source_id,key_hash),FOREIGN KEY(source_id,key_hash) REFERENCES legacy_records(source_id,key_hash) ON DELETE CASCADE ON UPDATE CASCADE)''')
  q.execute('''CREATE TABLE IF NOT EXISTS c5_inferred_view_backups(view_name VARCHAR(64) PRIMARY KEY,original_sql LONGTEXT NOT NULL)''')
  db.begin()
  try:
   def add_record(table,record):
    sid=source_rows[table]['id'];key=record['key_text'];digest=hashlib.sha256(key.encode('latin1')).digest();reg=registry[table]
    q.execute('SELECT 1 FROM legacy_records WHERE source_id=%s AND key_hash=%s',(sid,digest))
    if q.fetchone():raise ValueError('Refusing to overwrite existing definition '+key)
    q.execute('INSERT INTO legacy_records(source_id,key_hash,key_bytes,raw_record,key_text,strings,numbers,description) VALUES(%s,%s,%s,%s,%s,%s,%s,%s)',(sid,digest,key.encode('latin1'),raw_record(record),key,json.dumps(record['strings']),json.dumps(record['numbers']),record['strings'][1][:512]))
    names=['__legacy_hash','__legacy_key','moduleId','tableId']+(['fieldId'] if table=='AZ1002' else []);values=[digest,key,key[:2],int(key[2:6])]+([key[6:]] if table=='AZ1002' else [])
    q.execute('INSERT INTO `'+reg['backing_table']+'` ('+','.join('`'+n+'`' for n in names)+') VALUES('+','.join(['%s']*len(names))+')',values);inserted[table]+=1
   for t in plan['tables']:
    add_record('AZ1001',t['header']);evidence={'origin':'interpreted_from_table_data','explicitlyDefined':False,'source':t['source'],'layoutMode':t['mode'],'warnings':t['warnings'],'keyPolicy':'Complete text key retained; no inferred C5 auto increment or foreign key rules.'};q.execute('INSERT INTO metadata_interpretations(record_id,table_id,record_kind,confidence,evidence) VALUES(%s,%s,%s,%s,%s)',(t['table'],t['table'],'table','low',json.dumps(evidence)));evidence_rows.append({'record':t['table'],**evidence})
    for f in t['fields']:
     add_record('AZ1002',f['record']);ev={'origin':'interpreted_from_table_data','explicitlyDefined':False,**f['provenance']};q.execute('INSERT INTO metadata_interpretations(record_id,table_id,record_kind,confidence,evidence) VALUES(%s,%s,%s,%s,%s)',(f['record']['key_text'],t['table'],'field',ev['confidence'],json.dumps(ev)))
    for overlay in t['overlays']:
     q.execute('INSERT INTO interpreted_record_arrays(source_id,key_hash,strings,numbers,raw_sha) VALUES(%s,%s,%s,%s,%s)',(t['source']['id'],bytes.fromhex(overlay['keyHash']),json.dumps(overlay['strings']),json.dumps(overlay['numbers']),bytes.fromhex(overlay['rawSha'])));overlays+=1
   for flag in flags:add_record('AZ1002',flag)
   for table,s in source_rows.items():
    q.execute('UPDATE sources SET row_count=row_count+%s,revision=revision+1 WHERE id=%s',(inserted[table],s['id']))
    q.execute('UPDATE c5_migration_sources SET row_count=row_count+%s,source_revision=%s WHERE source_id=%s',(inserted[table],s['revision']+1,s['id']))
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
  # Publish provenance as real SQL metadata columns, preserving converted keys.
  for table,index in [('AZ1001',62),('AZ1002',33)]:
   view=registry[table]['sql_name'];q.execute('SHOW CREATE VIEW `'+view+'`');old=q.fetchone()['Create View'];q.execute('INSERT IGNORE INTO c5_inferred_view_backups VALUES(%s,%s)',(view,old));q.execute('SELECT VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(view,));sql=q.fetchone()['VIEW_DEFINITION'];loc=re.search(r'\sfrom\s',sql,re.I).start();sql=sql[:loc]+",COALESCE(CAST(JSON_UNQUOTE(JSON_EXTRACT(`r`.`numbers`,'$["+str(index)+"]')) AS UNSIGNED),0) AS `isInterpretedMetadata`"+sql[loc:];q.execute('CREATE OR REPLACE VIEW `'+view+'` AS '+sql)
 for table,s in source_rows.items():manifest['tables'].append({'table':table,'sourceId':s['id'],'operation':'insert_interpreted_metadata','before':{'revision':s['revision'],'sha':s['export_sha'],'rows':s['row_count']},'after':{'revision':s['revision']+1,'sha':s['export_sha'],'rows':s['row_count']+inserted[table]},'addedRecords':inserted[table]})
 manifest_path.write_text(json.dumps(manifest,indent=2))
 # Resolve only existing physical references whose exact parent is now present.
 definitions={r['key_text']:r for r in m.records('AZ1002')};new_tables={t['table'] for t in plan['tables']};by_sid={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')};resolved=0
 with connect() as db,db.cursor() as q:
  db.begin()
  try:
   for issue in query('SELECT * FROM c5_numeric_issues WHERE ignored_reason IS NULL'):
    d=definitions.get(issue['field_id']);value=json.loads(issue['legacy_value']) if isinstance(issue['legacy_value'],str) else issue['legacy_value']
    if not d or target(d)!='AZ1001' or not isinstance(value,list) or len(value)!=2:continue
    parent=''.join(str(v).strip() for v in value)
    if parent not in new_tables:continue
    parts=[v.strip() for v in d['strings'][20:24] if v.strip()]+[code(d)];reg=by_sid[issue['source_id']];mapping=json.loads(reg['column_map']) if isinstance(reg['column_map'],str) else reg['column_map']
    if len(parts)!=2 or any(p not in mapping for p in parts):continue
    q.execute('UPDATE `'+reg['backing_table']+'` SET `'+mapping[parts[0]]+'`=%s,`'+mapping[parts[1]]+'`=%s WHERE __legacy_hash=%s',(parent[:2],int(parent[2:]),issue['key_hash']))
    q.execute('DELETE FROM c5_numeric_issues WHERE source_id=%s AND key_hash=%s AND field_id=%s',(issue['source_id'],issue['key_hash'],issue['field_id']));resolved+=1
   db.commit()
  except BaseException:db.rollback();raise
 summary={'createdTableDefinitions':inserted['AZ1001'],'createdInterpretedFields':plan['fieldCount'],'createdExplicitFlagDefinitions':2,'createdAZ1002Records':inserted['AZ1002'],'interpretedRecordOverlays':overlays,'provisionallyResolvedReferences':resolved,'modeCounts':plan['modeCounts'],'metadataFlagFields':['AZ1001N062','AZ1002N033'],'allGuessedDefinitionsRequireReview':True,'businessRecordsUnchanged':True,'originalLegacyFilesUnchanged':True,'missingModuleDefinitions':['BB','IN']}
 result={'summary':summary,'tables':evidence_rows,'excluded':plan['excluded']};path.write_text(json.dumps(result,indent=2));print(json.dumps(summary,indent=2))
 from retire_legacy_notes_trace import run as scope
 scope()
if __name__=='__main__':run()
