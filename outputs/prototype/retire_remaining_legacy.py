"""Retire Java-obsolete metadata projections while preserving raw values."""
import json,re
from erp.db import connect,query,ROOT
from erp.migration_policy import retired_relationship

def run():
 rows=query('SELECT * FROM c5_migration_sources');changes=[]
 with connect() as db,db.cursor() as q:
  q.execute('CREATE TABLE IF NOT EXISTS c5_retired_screen_projections(view_name VARCHAR(64) PRIMARY KEY,original_sql LONGTEXT NOT NULL)')
  for row in rows:
   mapping=json.loads(row['column_map']) if isinstance(row['column_map'],str) else row['column_map'];retired={c:name for c,name in mapping.items() if retired_relationship(row['table_id']+c)}
   if not retired:continue
   if row['active']:
    view=row['sql_name'];q.execute(f'SHOW CREATE VIEW `{view}`');original=q.fetchone()['Create View'];q.execute('INSERT IGNORE INTO c5_retired_screen_projections VALUES(%s,%s)',(view,original))
    q.execute('SELECT VIEW_DEFINITION FROM information_schema.VIEWS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',(view,));definition=q.fetchone()['VIEW_DEFINITION']
    for c,name in retired.items():definition=definition.replace(f'`b`.`{name}`',f"json_unquote(json_extract(`r`.`strings`,'$[{int(c[1:])}]'))")
    q.execute(f'CREATE OR REPLACE VIEW `{view}` AS '+definition)
   for c in retired:mapping.pop(c)
   q.execute('UPDATE c5_migration_sources SET column_map=%s WHERE source_id=%s',(json.dumps(mapping),row['source_id']))
   changes.append({'source':row['source_id'],'view':row['sql_name'],'compatibilityFields':retired})
 # Shared scope logic drops the obsolete FK and flags its old issues; archives
 # remain readable and future migrations use the same explicit field policy.
 from retire_legacy_notes_trace import run as apply_scope
 apply_scope()
 result={'retiredFields':sorted({r['table_id']+c for r in rows for c in (json.loads(r['column_map']) if isinstance(r['column_map'],str) else r['column_map']) if retired_relationship(r['table_id']+c)}),'replacement':'Java owning-record notes, application trace, JFRM geometry, and AZ1002 dictionary relationships','preservedOriginalValues':True,'sources':changes}
 (ROOT.parent/'remaining-legacy-retirement.json').write_text(json.dumps(result,indent=2));print(json.dumps(result,indent=2))
if __name__=='__main__':run()
