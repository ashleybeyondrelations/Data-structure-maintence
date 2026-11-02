import sys,json,uuid
sys.path.insert(0,'outputs/prototype')
import migrate_sql_tables as mt
from erp import sql_storage as s
from erp.db import query,connect
sid=query('SELECT MAX(id)+1 n FROM sources')[0]['n'];name='_sql_life_'+uuid.uuid4().hex[:10]
p={'source':sid,'table':'ZZ9902','sqlName':name,'converted':['C000'],'fields':{'C000':{'column':'id','binding':{'kind':'key','start':0,'length':6},'sqlType':'bigint unsigned'},'A001':{'column':'name','binding':{'kind':'strings','index':1},'sqlType':'varchar(90)'},'N001':{'column':'amount','binding':{'kind':'numbers','index':1},'sqlType':'decimal(65,30)'}}}
try:
 with connect() as db,db.cursor() as q:
  q.execute('INSERT INTO sources(id,path,table_id,schema_json,status,metadata_file,revision,row_count) VALUES(%s,%s,%s,%s,%s,1,0,0)',[sid,'test/'+name,'ZZ9902','{}','complete'])
  q.execute('CREATE TABLE '+s.ident(name)+' (__legacy_hash BINARY(32) PRIMARY KEY,__legacy_key TEXT NOT NULL,id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT UNIQUE,name VARCHAR(90),amount DECIMAL(65,30),_legacy_key TEXT,_legacy_key_hex TEXT,_bdk_strings JSON,_bdk_numbers JSON,_bdk_converted JSON,_bdk_description VARCHAR(512),_bdk_interpreted BOOLEAN)')
  q.execute('INSERT INTO c5_migration_sources(source_id,table_id,backing_table,identity_column,owner_field,column_map,sql_name,active,source_revision,row_count,auto_increment_key,key_columns) VALUES(%s,%s,%s,%s,%s,%s,%s,0,0,0,1,%s)',[sid,'ZZ9902',name,'id','C000','{"C000":"id"}',name,'["id"]'])
  q.execute('INSERT INTO sql_table_migrations(source_id,table_id,sql_name,stage_name,prior_name,phase,descriptor,original_view) VALUES(%s,%s,%s,%s,%s,%s,%s,%s)',[sid,'ZZ9902',name,name+'_stage',name+'_old','published',json.dumps(p),'fixture'])
 mt.install_sql_lifecycle(only_sources={sid})
 epoch=query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']
 with connect() as db,db.cursor() as q:q.execute('INSERT INTO '+s.ident(name)+' (name,amount) VALUES(%s,%s)',['Ordinary SQL insert','8.75'])
 row=query('SELECT * FROM '+s.source_sql(sid)+' WHERE key_text=%s',['1'])[0]
 assert s.decode(row['strings'])[1]=='Ordinary SQL insert',row
 assert float(s.decode(row['numbers'])[1])==8.75,row
 assert query('SELECT row_count FROM sources WHERE id=%s',[sid])[0]['row_count']==1
 assert query('SELECT revision FROM metadata_epoch WHERE id=1')[0]['revision']>epoch
 with connect() as db,db.cursor() as q:q.execute('UPDATE '+s.ident(name)+' SET name=%s WHERE id=1',['Direct SQL change'])
 assert s.decode(query('SELECT strings FROM '+s.source_sql(sid))[0]['strings'])[1]=='Direct SQL change'
 with connect() as db,db.cursor() as q:q.execute('DELETE FROM '+s.ident(name)+' WHERE id=1')
 assert query('SELECT row_count FROM sources WHERE id=%s',[sid])[0]['row_count']==0
 print('PASS: SQL auto-ID insert, runtime read/update, cache invalidation and insert/delete counts',flush=True)
finally:
 with connect() as db,db.cursor() as q:
  q.execute('DROP TABLE IF EXISTS '+s.ident(name));q.execute('DELETE FROM sql_table_migrations WHERE source_id=%s',[sid]);q.execute('DELETE FROM c5_migration_sources WHERE source_id=%s',[sid]);q.execute('DELETE FROM sources WHERE id=%s',[sid])
 s.invalidate()
