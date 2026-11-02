import sys,json
sys.path.insert(0,'outputs/prototype')
from erp.db import connect,query
with connect() as db,db.cursor() as q:
 q.execute("SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='interpreted_record_arrays' AND COLUMN_NAME='raw_sha'")
 if not q.fetchone():q.execute('ALTER TABLE interpreted_record_arrays ADD COLUMN raw_sha BINARY(32) NULL')
 q.execute('UPDATE interpreted_record_arrays i JOIN legacy_records r ON r.source_id=i.source_id AND r.key_hash=i.key_hash SET i.raw_sha=UNHEX(SHA2(r.raw_record,256)) WHERE i.raw_sha IS NULL')
 print('Derived record layouts fingerprinted:',q.rowcount)
 # Record the immutable source version that was interpreted.
 rows=query("SELECT record_id,evidence FROM metadata_interpretations WHERE record_kind='table'")
 for row in rows:
  evidence=json.loads(row['evidence']) if isinstance(row['evidence'],str) else row['evidence'];source=query('SELECT revision,export_sha FROM sources WHERE id=%s',(evidence['source']['id'],))[0];evidence['source']['revision']=source['revision'];evidence['source']['exportSha']=source['export_sha'];q.execute('UPDATE metadata_interpretations SET evidence=%s WHERE record_id=%s',(json.dumps(evidence),row['record_id']))
