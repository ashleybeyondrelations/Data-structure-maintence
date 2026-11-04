"""Real pointer events: modal selection vs authorized embedded Edit, without writes."""
import json,os,subprocess,unittest,uuid
from pathlib import Path
from erp import native
import test_sessions as sessions
USER={'username':'LOOKUP_DBL','studio':True,'group':'Z'}
class LookupDoubleClickTests(unittest.TestCase):
 def setUp(self):
  self.created=[];self.addCleanup(self.cleanup)
  sessions.SessionTests.setUpClass();self.addCleanup(sessions.SessionTests.tearDownClass)
  self.parent=self.create('AZ1791',name='Double click parent');self.child=self.create('AZ1792',name='Double click child',parent_id=self.parent)
 def create(self,table,**values):
  spec=native.definition(table);fields={c['name']:c['field'] for c in spec['columns']};values['sample_code']='DBL-'+uuid.uuid4().hex[:18]
  r=native.save(table,'',{fields[k]:v for k,v in values.items()},None,spec['token'],USER);self.created.append((table,r['key']));return r['key']
 def cleanup(self):
  for table,key in reversed(self.created):
   record=native.get(table,key,USER)
   if record:native.save(table,key,{},record['version'],native.definition(table)['token'],USER,'delete')
 def test_modal_select_and_embedded_edit_on_double_click(self):
  node=os.environ.get('ERP_NODE_BIN') or str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
  body={'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'parent':self.parent,'child':self.child}
  result=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps(body),capture_output=True,text=True,timeout=240)
  self.assertEqual(result.returncode,0,result.stdout+'\n'+result.stderr)
if __name__=='__main__':unittest.main(verbosity=2)
