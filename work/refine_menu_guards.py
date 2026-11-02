import sys
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from import_workflow_menus import extract,CLASSES
from erp.db import connect
count=0
with connect() as db,db.cursor() as q:
 for name in CLASSES:
  for r in extract(Path('work/java-menus/'+name+'.java').read_text(),name):
   if r['permission']=='UNRESOLVED':q.execute('UPDATE workflow_menu_entries SET permission_flag=%s WHERE entry_id=%s',('UNRESOLVED',r['id']));count+=1
 q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
print('Preserved unresolved dynamic visibility rules:',count)
