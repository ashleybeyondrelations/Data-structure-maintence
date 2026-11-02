"""Materialize direct toolbar frame references; keep original metadata intact."""
import json
from erp import metadata as m
from erp.db import connect,ROOT
from erp.toolbar import converted_target

def run():
 classes={r['key_text'].strip():r for r in m.records('AZ1036')};refs=[]
 for tool in m.records('AZ1312'):
  c=classes.get(tool['strings'][9].strip())
  if c:
   ref=converted_target(tool,c)
   if ref:refs.append(ref)
 inserted=0
 with connect() as db,db.cursor() as q:
  q.execute('''CREATE TABLE IF NOT EXISTS toolbar_frame_targets(toolbar_key VARCHAR(64) PRIMARY KEY,frame_id VARCHAR(128) NOT NULL,tab_id BIGINT UNSIGNED NULL,legacy_class VARCHAR(128),origin VARCHAR(32) NOT NULL DEFAULT 'legacy_import')''')
  db.begin()
  try:
   for ref in refs:
    q.execute('INSERT IGNORE INTO toolbar_frame_targets(toolbar_key,frame_id,tab_id,legacy_class) VALUES(%s,%s,%s,%s)',(ref['toolbarKey'],ref['screen'],ref['tab'],ref['legacyClass']));inserted+=q.rowcount
   q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1');db.commit()
  except BaseException:db.rollback();raise
 report={'convertedFrameActions':len(refs),'newReferences':inserted,'runtimeRegistry':'toolbar_frame_targets','runtimeReadsJavaClassRegistry':False,'originalMetadataUnchanged':True,'reimportPolicy':'Existing direct targets are retained; new legacy screen actions can be imported without replacing edited direct targets.','references':refs}
 (ROOT.parent/'toolbar-frame-conversion.json').write_text(json.dumps(report,indent=2));print(json.dumps({k:v for k,v in report.items() if k!='references'},indent=2))
if __name__=='__main__':run()
