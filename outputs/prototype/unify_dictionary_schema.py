"""Bootstrap one relational SQL dictionary; retain an immutable metadata backup."""
import json,re,sys
from collections import defaultdict
from erp import metadata as m,native,sql_storage
from erp.db import query,connect,ROOT

DDL=[
'''CREATE TABLE IF NOT EXISTS sql_dictionary_tables(table_id VARCHAR(6) PRIMARY KEY,source_id SMALLINT UNSIGNED UNIQUE,adapter VARCHAR(12) NOT NULL,role VARCHAR(16) NOT NULL,engine VARCHAR(24) NOT NULL,charset VARCHAR(32) NOT NULL,collation VARCHAR(64) NOT NULL,description_field VARCHAR(4),read_policy VARCHAR(24) NOT NULL,write_policy VARCHAR(24) NOT NULL,allow_create BOOLEAN NOT NULL,allow_delete BOOLEAN NOT NULL,affects_menus BOOLEAN NOT NULL,editor VARCHAR(128),metadata_hook BOOLEAN NOT NULL) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_fields(field_id VARCHAR(10) PRIMARY KEY,ordinal_position INT NOT NULL,nullable BOOLEAN NOT NULL,default_kind VARCHAR(16) NOT NULL,default_value LONGTEXT,extra VARCHAR(128),charset VARCHAR(32),collation VARCHAR(64),read_only BOOLEAN NOT NULL,`sensitive` BOOLEAN NOT NULL,browse BOOLEAN NOT NULL,blank_is_null BOOLEAN NOT NULL,`unsigned` BOOLEAN NOT NULL,encoding VARCHAR(24),converted BOOLEAN NOT NULL,reverse_source SMALLINT UNSIGNED,reverse_start INT,reverse_length INT,json_type VARCHAR(16)) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_keys(table_id VARCHAR(6) NOT NULL,key_name VARCHAR(128) NOT NULL,kind VARCHAR(12) NOT NULL,target_table VARCHAR(6),target_sql_name VARCHAR(64),on_update VARCHAR(16),on_delete VARCHAR(16),check_expression LONGTEXT,PRIMARY KEY(table_id,key_name)) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_key_parts(table_id VARCHAR(6) NOT NULL,key_name VARCHAR(128) NOT NULL,ordinal_position INT NOT NULL,field_code VARCHAR(68) NOT NULL,target_field VARCHAR(68),prefix_length INT,PRIMARY KEY(table_id,key_name,ordinal_position)) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_rules(table_id VARCHAR(6) NOT NULL,field_code VARCHAR(4) NOT NULL,phase VARCHAR(12) NOT NULL,scalar_value LONGTEXT NOT NULL,PRIMARY KEY(table_id,field_code,phase)) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_choices(field_id VARCHAR(10) NOT NULL,ordinal_position INT NOT NULL,scalar_value VARCHAR(255) NOT NULL,PRIMARY KEY(field_id,ordinal_position)) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_reference_parts(field_id VARCHAR(10) NOT NULL,ordinal_position INT NOT NULL,local_field VARCHAR(4) NOT NULL,remote_field VARCHAR(4) NOT NULL,PRIMARY KEY(field_id,ordinal_position)) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_technical_columns(table_id VARCHAR(6) NOT NULL,column_name VARCHAR(64) NOT NULL,ordinal_position INT NOT NULL,sql_type VARCHAR(80) NOT NULL,nullable BOOLEAN NOT NULL,default_kind VARCHAR(16) NOT NULL,default_value LONGTEXT,extra VARCHAR(128),charset VARCHAR(32),collation VARCHAR(64),generation_expression LONGTEXT,PRIMARY KEY(table_id,column_name)) ENGINE=InnoDB''',
'''CREATE TABLE IF NOT EXISTS sql_dictionary_state(id INT PRIMARY KEY,status VARCHAR(24) NOT NULL) ENGINE=InnoDB''']

def bootstrap():
 if query("SELECT 1 FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sql_dictionary_state'") and query("SELECT 1 FROM sql_dictionary_state WHERE id=1 AND status='complete'"):return {'status':'already_complete'}
 stored=list(sql_storage.catalog().values());registered=[];headers={r['key_text']:r for r in m.records('AZ1001')};defs={r['key_text']:r for r in m.records('AZ1002')}
 for t in ['AZ1790','AZ1791','AZ1792']:
  h=headers[t];spec=json.loads(h['strings'][8]);spec.update(table=t,sqlName=h['strings'][3].strip(),columns=[])
  for d in defs.values():
   if d['key_text'][:6]==t:
    c=json.loads(d['strings'][58]);c.update(code=d['key_text'][6:],field=d['key_text'],name=d['strings'][3].strip(),label=d['strings'][1].strip());spec['columns'].append(c)
  registered.append(spec)
 tables={p['table']:{'sqlName':p['sqlName'],'source':p['source'],'adapter':'record','old':p} for p in stored}
 for spec in registered:tables[spec['table']]={'sqlName':spec['sqlName'],'source':None,'adapter':'columns','old':spec}
 names={v['sqlName']:t for t,v in tables.items()};columns=defaultdict(list);indexes=defaultdict(list);fks=defaultdict(list);checks=defaultdict(list)
 for r in query('SELECT TABLE_NAME,COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT,EXTRA,CHARACTER_SET_NAME,COLLATION_NAME,ORDINAL_POSITION,GENERATION_EXPRESSION FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE()'):columns[r['TABLE_NAME']].append(r)
 infos={r['TABLE_NAME']:r for r in query('SELECT TABLE_NAME,ENGINE,TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()')}
 for r in query('SELECT TABLE_NAME,INDEX_NAME,NON_UNIQUE,COLUMN_NAME,SEQ_IN_INDEX,SUB_PART FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() ORDER BY TABLE_NAME,INDEX_NAME,SEQ_IN_INDEX'):indexes[r['TABLE_NAME']].append(r)
 for r in query('SELECT k.TABLE_NAME,k.CONSTRAINT_NAME,k.COLUMN_NAME,k.ORDINAL_POSITION,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME,r.UPDATE_RULE,r.DELETE_RULE FROM information_schema.KEY_COLUMN_USAGE k JOIN information_schema.REFERENTIAL_CONSTRAINTS r ON r.CONSTRAINT_SCHEMA=k.CONSTRAINT_SCHEMA AND r.CONSTRAINT_NAME=k.CONSTRAINT_NAME AND r.TABLE_NAME=k.TABLE_NAME WHERE k.TABLE_SCHEMA=DATABASE() ORDER BY k.TABLE_NAME,k.CONSTRAINT_NAME,k.ORDINAL_POSITION'):fks[r['TABLE_NAME']].append(r)
 for r in query('SELECT t.TABLE_NAME,c.CONSTRAINT_NAME,c.CHECK_CLAUSE FROM information_schema.CHECK_CONSTRAINTS c JOIN information_schema.TABLE_CONSTRAINTS t ON t.CONSTRAINT_SCHEMA=c.CONSTRAINT_SCHEMA AND t.CONSTRAINT_NAME=c.CONSTRAINT_NAME WHERE t.TABLE_SCHEMA=DATABASE()'):checks[r['TABLE_NAME']].append(r)
 maps={}
 for t,v in tables.items():maps[t]={f['column']:code for code,f in v['old']['fields'].items()} if v['adapter']=='record' else {f['name']:f['code'] for f in v['old']['columns']}
 updates=[];counts=defaultdict(int)
 with connect() as db,db.cursor() as q:
  for sql in DDL:q.execute(sql)
  q.execute('ALTER TABLE sql_dictionary_keys MODIFY key_name VARCHAR(128) NOT NULL')
  q.execute('ALTER TABLE sql_dictionary_key_parts MODIFY key_name VARCHAR(128) NOT NULL')
  # Recoverable pre-normalization evidence, including the old JSON extensions.
  q.execute('CREATE TABLE IF NOT EXISTS sql_dictionary_azfield_backup AS SELECT fieldKey,sqlName,sQLDataType,maximumLength,dataPrecision,nativeColumnDefinition FROM azField')
  q.execute('CREATE TABLE IF NOT EXISTS sql_dictionary_aztable_backup AS SELECT tableKey,nativeTableDefinition FROM azTable')
  db.begin()
  try:
   for t,v in sorted(tables.items()):
    name=v['sqlName'];old=v['old'];direct=v['adapter']=='columns';info=infos[name];access=old.get('access',{'read':'authenticated','write':'authenticated'})
    q.execute('INSERT INTO sql_dictionary_tables VALUES ('+','.join(['%s']*15)+')',[t,v['source'],v['adapter'],old.get('role','application'),info['ENGINE'],info['TABLE_COLLATION'].split('_')[0],info['TABLE_COLLATION'],old.get('descriptionField','A001'),access['read'],access['write'],old.get('allowCreate',True),old.get('allowDelete',False),old.get('affectsMenus',False),old.get('editor',t+'MASTER'),old.get('hooks',{}).get('metadataEpoch',bool(m.source(t).get('metadata_file'))) if not direct else old.get('hooks',{}).get('metadataEpoch',False)])
    for c in sorted(columns[name],key=lambda c:c['ORDINAL_POSITION']):
     col=c['COLUMN_NAME'];code=maps[t].get(col);nullable=c['IS_NULLABLE']=='YES';default=c['COLUMN_DEFAULT'];default_kind='expression' if default is not None and 'DEFAULT_GENERATED' in c['EXTRA'] else 'literal' if default is not None else 'null' if nullable else 'none';extra=' '.join(c['EXTRA'].lower().replace('default_generated','').split())
     if not code:
      q.execute('INSERT INTO sql_dictionary_technical_columns VALUES ('+','.join(['%s']*11)+')',[t,col,c['ORDINAL_POSITION'],c['COLUMN_TYPE'],nullable,default_kind,default,extra,c['CHARACTER_SET_NAME'],c['COLLATION_NAME'],c['GENERATION_EXPRESSION']]);continue
     fid=t+code;d=defs[fid];f=next(x for x in old['columns'] if x['code']==code) if direct else old['fields'][code];typ=c['COLUMN_TYPE'].lower();kind=typ.split('(')[0].split()[0];dimensions=re.search(r'\((\d+)(?:,(\d+))?\)',typ);maximum=int(d['numbers'][2] or 0);scale=int(d['numbers'][5] or 0);encoding=f.get('codec',{}).get('kind') or ('numeric_text' if f.get('preserveNumericEncoding') else None)
     semantic=d['strings'][16].strip().upper()
     if semantic=='DATE' and kind not in ['date','datetime','timestamp']:encoding='julian'
     dtype='BOOLEAN' if typ=='tinyint(1)' else 'DATE' if encoding=='julian' else kind.upper()
     if kind in ['varchar','char','binary','varbinary']:maximum=int(dimensions[1])
     elif kind=='decimal':maximum=int(dimensions[1])-1;scale=int(dimensions[2])
     elif kind in ['datetime','timestamp']:scale=int(dimensions[1]) if dimensions else 0
     reverse=f.get('reverse') or {}
     q.execute('INSERT INTO sql_dictionary_fields VALUES ('+','.join(['%s']*19)+')',[fid,c['ORDINAL_POSITION'],nullable,default_kind,default,extra,c['CHARACTER_SET_NAME'],c['COLLATION_NAME'],f.get('readOnly',False),f.get('sensitive',False),f.get('browse',False),f.get('blankIsNull',False),'unsigned' in typ,encoding,code in old.get('converted',[]),reverse.get('source'),reverse.get('binding',{}).get('start'),reverse.get('binding',{}).get('length'),f.get('jsonType')])
     for i,(local,remote) in enumerate(reverse.get('columns',[])):q.execute('INSERT INTO sql_dictionary_reference_parts VALUES (%s,%s,%s,%s)',[fid,i,maps[t][local],maps[next(v['table'] for v in stored if v['source']==reverse['source'])][remote]])
     for i,choice in enumerate(f.get('choices',[])):q.execute('INSERT INTO sql_dictionary_choices VALUES (%s,%s,%s)',[fid,i,choice])
     updates.append((col,dtype,maximum,scale,fid));counts['fields']+=1
    grouped=defaultdict(list)
    for idx in indexes[name]:grouped[idx['INDEX_NAME']].append(idx)
    for key,parts in grouped.items():
     q.execute('INSERT INTO sql_dictionary_keys(table_id,key_name,kind) VALUES (%s,%s,%s)',[t,key,'PRIMARY' if key=='PRIMARY' else 'INDEX' if parts[0]['NON_UNIQUE'] else 'UNIQUE'])
     for p in parts:q.execute('INSERT INTO sql_dictionary_key_parts VALUES (%s,%s,%s,%s,NULL,%s)',[t,key,p['SEQ_IN_INDEX'],maps[t].get(p['COLUMN_NAME'],'@'+p['COLUMN_NAME']),p['SUB_PART']])
    grouped=defaultdict(list)
    for fk in fks[name]:grouped[fk['CONSTRAINT_NAME']].append(fk)
    for key,parts in grouped.items():
     key='FOREIGN:'+key
     p=parts[0];target=names.get(p['REFERENCED_TABLE_NAME']);q.execute('INSERT INTO sql_dictionary_keys VALUES (%s,%s,%s,%s,%s,%s,%s,NULL)',[t,key,'FOREIGN',target,p['REFERENCED_TABLE_NAME'],p['UPDATE_RULE'],p['DELETE_RULE']])
     for p in parts:q.execute('INSERT INTO sql_dictionary_key_parts VALUES (%s,%s,%s,%s,%s,NULL)',[t,key,p['ORDINAL_POSITION'],maps[t].get(p['COLUMN_NAME'],'@'+p['COLUMN_NAME']),maps.get(target,{}).get(p['REFERENCED_COLUMN_NAME'],'@'+p['REFERENCED_COLUMN_NAME'])])
    for c in checks[name]:q.execute('INSERT INTO sql_dictionary_keys(table_id,key_name,kind,check_expression) VALUES (%s,%s,%s,%s)',[t,'CHECK:'+c['CONSTRAINT_NAME'],'CHECK',c['CHECK_CLAUSE']])
    for phase,key in [('insert','insertDefaults'),('write','onWrite')]:
     for code,value in old.get(key,{}).items():q.execute('INSERT INTO sql_dictionary_rules VALUES (%s,%s,%s,%s)',[t,code,phase,json.dumps(value)])
    counts['tables']+=1
   q.executemany('UPDATE azField SET sqlName=%s,sQLDataType=%s,maximumLength=%s,dataPrecision=%s WHERE __legacy_key=%s',updates)
   q.execute("UPDATE azField SET nativeColumnDefinition='' WHERE LEFT(fieldKey,6) IN ('AZ1790','AZ1791','AZ1792')")
   q.execute("UPDATE azTable SET nativeTableDefinition='' WHERE tableKey IN ('AZ1790','AZ1791','AZ1792')")
   q.execute("INSERT INTO sql_dictionary_state VALUES(1,'complete')")
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 report={'status':'complete',**counts,'authority':'AZ1001/AZ1002 plus normalized SQL attributes','backupTables':['sql_dictionary_azfield_backup','sql_dictionary_aztable_backup']};(ROOT.parent/'dictionary-schema-unification.json').write_text(json.dumps(report,indent=2));return report
if __name__=='__main__':
 result=bootstrap()
 from finish_dictionary_metadata import finish
 from install_dictionary_hooks import install
 result['dictionaryCompletion']=finish();install();print(json.dumps(result,indent=2))
