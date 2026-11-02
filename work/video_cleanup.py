import sys,json
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,native,layout
from erp.db import connect,query
cfg=json.loads(Path('work/video-private.json').read_text());report_path=Path('outputs/editor-comparison/verification.json');report=json.loads(report_path.read_text())
field=next(r for r in m.records('AZ1333',prefix=cfg['frame']) if r['strings'][2].strip()+r['strings'][3].strip()+r['strings'][4].strip()=='AA9001A003');geometry=layout.field(field)
column=m.records('AZ1318',keys=[cfg['column']])[0];menu=query("SELECT title FROM app_menu_nodes WHERE node_id='APP:VIDEO:d0fcb3c22849'")[0]
assert menu['title']=='Menu definitions';assert geometry['data']['x']==160 and geometry['data']['y']==342;assert column['strings'][8].strip()=='Table description' and float(column['numbers'][17])==35
report['savedDataChecks']={'menuCaption':menu['title'],'fieldBinding':'AA9001A003','fieldPosition':{'x':160,'y':342},'columnCaption':column['strings'][8].strip(),'columnWidthCharacters':35}
removed={}
with connect() as db,db.cursor() as q:
 db.begin()
 q.execute("DELETE FROM app_menu_nodes WHERE node_id LIKE 'APP:VIDEO:%' AND node_kind<>'page'");removed['menuNodes']=q.rowcount
 q.execute("DELETE FROM app_menu_nodes WHERE node_id LIKE 'APP:VIDEO:%'");removed['menuNodes']+=q.rowcount
 for table in ['AZ1339','AZ1333','AZ1633','AZ1439','AZ1039','AZ1033','AZ1318','AZ1018']:
  src=m.source(table);reg=query('SELECT * FROM c5_migration_sources WHERE source_id=%s',(src['id'],))[0];count=0
  for prefix in [cfg['frame'],cfg['browser']]:
   q.execute('DELETE FROM '+native.ident(reg['backing_table'])+' WHERE __legacy_key LIKE %s',(prefix+'%',));q.execute('DELETE FROM cleared_legacy_records WHERE source_id=%s AND key_text LIKE %s',(src['id'],prefix+'%'));q.execute('DELETE FROM legacy_records WHERE source_id=%s AND key_text LIKE %s',(src['id'],prefix+'%'));count+=q.rowcount
  if count:
   q.execute('UPDATE sources SET row_count=row_count-%s,revision=revision+1 WHERE id=%s',(count,src['id']));q.execute('UPDATE c5_migration_sources SET row_count=row_count-%s,source_revision=(SELECT revision FROM sources WHERE id=%s) WHERE source_id=%s',(count,src['id'],src['id']));removed[table]=count
 q.execute('DELETE FROM prototype_drafts WHERE owner_user=%s',(cfg['username'],));q.execute('DELETE FROM web_sessions WHERE username=%s',(cfg['username'],));q.execute('DELETE FROM web_accounts WHERE username=%s',(cfg['username'],));q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
report['temporaryDemoDataRemoved']=removed;report['businessRecordsEdited']=False;report_path.write_text(json.dumps(report,indent=2));print(json.dumps({'savedResultsVerified':True,'temporaryRecordsRemoved':removed}))
