import sys
sys.path.insert(0,'outputs/prototype')
from erp import beans
from erp.db import connect
from test_save_lifecycle import remove_fixture,trace_rows_for
PARENT='WBLIFE01';KEY=beans.pack_key(beans.definition('AR2011'),{'C000':PARENT,'C001':'BROWSE'})
if sys.argv[1]=='setup':
 assert beans.read(beans.definition('AR2010'),PARENT) is None
 with connect() as db,db.cursor() as q:
  db.begin();beans.write(beans.definition('AR2010'),'',{'C000':PARENT,'A001':'Disposable browser lifecycle parent'},None,q);db.commit()
 print('Disposable parent ready:',PARENT)
else:
 for table,key in [('AR2011',KEY),('AR2010',PARENT)]:
  for row in trace_rows_for(table,key):remove_fixture('AA9088',row['key_text'])
  remove_fixture(table,key)
 print('Browser lifecycle fixtures and traces removed.')
