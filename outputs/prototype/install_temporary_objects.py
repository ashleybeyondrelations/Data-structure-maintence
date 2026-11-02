"""Install only the protected storage/binding infrastructure, not object schemas."""
import subprocess
from erp.db import query,connect
from erp import native
from register_runtime_support import run as register_support

def install():
 statements=[
 '''CREATE TABLE IF NOT EXISTS temporary_objects(object_id VARCHAR(36) COLLATE utf8mb4_bin PRIMARY KEY,object_name VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,session_hash BINARY(32) NULL,request_scope BINARY(32) NULL,revision BIGINT NOT NULL DEFAULT 0,created_at BIGINT NOT NULL,updated_at BIGINT NOT NULL,expires_at BIGINT NOT NULL,KEY temporary_owner(session_hash),KEY temporary_expiry(expires_at),FOREIGN KEY(session_hash) REFERENCES web_sessions(token_hash) ON DELETE CASCADE) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin''',
 '''CREATE TABLE IF NOT EXISTS temporary_object_values(object_id VARCHAR(36) COLLATE utf8mb4_bin NOT NULL,property_name VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,value_type VARCHAR(16) COLLATE utf8mb4_bin NOT NULL,value_json JSON NULL,is_sensitive BOOLEAN NOT NULL DEFAULT FALSE,PRIMARY KEY(object_id,property_name),FOREIGN KEY(object_id) REFERENCES temporary_objects(object_id) ON DELETE CASCADE) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin''',
 '''CREATE TABLE IF NOT EXISTS temporary_control_bindings(control_hash BINARY(32) PRIMARY KEY,control_id VARCHAR(18) COLLATE utf8mb4_bin NOT NULL UNIQUE,object_slot VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,property_name VARCHAR(64) COLLATE utf8mb4_bin NOT NULL,value_type VARCHAR(16) COLLATE utf8mb4_bin NOT NULL,is_sensitive BOOLEAN NOT NULL DEFAULT FALSE,default_json JSON NULL,FOREIGN KEY(control_hash) REFERENCES azScreenField(__legacy_hash) ON DELETE CASCADE) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin''']
 with connect() as db,db.cursor() as q:
  for sql in statements:q.execute(sql)
 existing={r['TRIGGER_NAME'] for r in query('SELECT TRIGGER_NAME FROM information_schema.TRIGGERS WHERE TRIGGER_SCHEMA=DATABASE()')};ddl=[]
 for action in ['INSERT','UPDATE','DELETE']:
  name='temporary_binding_epoch_'+action.lower()
  if name not in existing:ddl.append('CREATE TRIGGER '+name+' AFTER '+action+' ON temporary_control_bindings FOR EACH ROW UPDATE metadata_epoch SET revision=revision+1 WHERE id=1;')
 if ddl:
  p=subprocess.run(['docker','exec','-i','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot bdk'],input='\n'.join(ddl),text=True,capture_output=True)
  if p.returncode:raise ValueError(p.stderr)
 register_support();print('Temporary-object infrastructure installed; dynamic properties need no dictionary entries.')
if __name__=='__main__':install()
