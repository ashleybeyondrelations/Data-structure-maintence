"""Default-discovery browser regression for native child tabs and touch authoring.

Requires the running prototype, local MySQL, Chromium and Playwright, like the
other live integration tests. All records/accounts are disposable; no samples
or existing designs are changed. Credentials are passed only through stdin.
"""
import json,os,shutil,subprocess,tempfile,unittest,uuid
from pathlib import Path
from erp import native
import test_sessions as sessions

ROOT=Path(__file__).resolve().parents[2]
USER={'username':'UI_REGRESSION','studio':True,'group':'Z'}

class ParentTouchBrowserTests(unittest.TestCase):
 def setUp(self):
  self.created=[]
  self.addCleanup(self.cleanup_records)
  sessions.SessionTests.setUpClass()
  self.addCleanup(sessions.SessionTests.tearDownClass)
  self.artifacts=tempfile.TemporaryDirectory(prefix='erp-parent-touch-')
  self.addCleanup(self.artifacts.cleanup)
  self.parent=self.create('AZ1791',name='Disposable UI regression parent')
  other=self.create('AZ1791',name='Different UI regression parent')
  self.children=[self.create('AZ1792',name='UI regression child',parent_id=self.parent) for _ in range(2)]
  self.create('AZ1792',name='Must not appear under first parent',parent_id=other)
 def create(self,table,**values):
  spec=native.definition(table);fields={c['name']:c['field'] for c in spec['columns']}
  values['sample_code']='UIREG-'+uuid.uuid4().hex[:18]
  result=native.save(table,'',{fields[k]:v for k,v in values.items()},None,spec['token'],USER)
  self.created.append((table,result['key']));return result['key']
 def cleanup_records(self):
  for table,key in reversed(self.created):
   row=native.get(table,key,USER)
   if row:native.save(table,key,{},row['version'],native.definition(table)['token'],USER,'delete')
 def test_children_render_and_touch_drag_does_not_scroll(self):
  node=os.environ.get('ERP_NODE_BIN') or shutil.which('node') or str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
  self.assertTrue(Path(node).is_file(),'Install Node or set ERP_NODE_BIN for the browser regression.')
  env=os.environ.copy();env.setdefault('ERP_CHROMIUM_BIN',shutil.which('chromium') or '/snap/bin/chromium')
  body={'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password,'parent':self.parent,'children':self.children,'artifactDir':self.artifacts.name}
  result=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],cwd=ROOT,env=env,input=json.dumps(body),text=True,capture_output=True,timeout=240)
  self.assertEqual(result.returncode,0,'Browser regression failed:\n'+result.stdout+result.stderr)
  report=json.loads((Path(self.artifacts.name)/'validation.json').read_text())
  for check in ['passed','childContainerReturnPassed','childListDragResizePassed','childListPanelMovePassed','childListInspectorPassed','childColumnsEditorPassed','addChildListUndoPassed','browserOnlyTabRendered','noLayoutFallbackRendered','realTouchDragPassed','touchScrollUnchanged','undoPassed','touchCancelPassed','mouseDragPassed','noDesignOrBusinessSaves']:
   self.assertTrue(report[check],check)
  self.assertEqual(report['scopedChildren'],2)
  self.assertEqual(report['javascriptErrors'],[])

if __name__=='__main__':unittest.main(verbosity=2)
