"""Isolated app process: same-login collaboration, agent publishing, and graceful restart."""
import json,os,socket,subprocess,sys,tempfile,time,unittest,urllib.request,signal
from pathlib import Path
from erp.bridge import Store
from erp.db import query
import test_sessions as sessions
class BridgeLiveTests(unittest.TestCase):
 @classmethod
 def setUpClass(cls):
  cls.temp=tempfile.TemporaryDirectory(prefix='bridge-live-');cls.directory=Path(cls.temp.name);cls.snapshots=cls.directory/'snapshots';cls.process=None;cls.log=(cls.directory/'server.log').open('w+')
  with socket.socket() as s:s.bind(('127.0.0.1',0));cls.port=s.getsockname()[1]
  cls.base='http://127.0.0.1:'+str(cls.port);cls.old_base=sessions.BASE;sessions.BASE=cls.base;sessions.SessionTests.setUpClass()
  cls.start()
 @classmethod
 def start(cls):
  env={**os.environ,'ERP_PORT':str(cls.port),'ERP_BIND_HOST':'127.0.0.1','ERP_BRIDGE_DIR':str(cls.snapshots),'ERP_SCHEMA_JOURNAL_DIR':str(cls.directory/'schema-journals'),'ERP_CACHE_WARMUP':'0'}
  cls.process=subprocess.Popen([sys.executable,str(Path(__file__).with_name('server.py'))],env=env,stdout=cls.log,stderr=cls.log)
  for _ in range(100):
   if cls.process.poll() is not None:raise RuntimeError('Isolated Bridge server exited.')
   try:
    with urllib.request.urlopen(cls.base+'/api/session',timeout=1):return
   except OSError:time.sleep(.1)
  raise RuntimeError('Isolated Bridge server did not start.')
 @classmethod
 def stop(cls):
  if cls.process and cls.process.poll() is None:cls.process.send_signal(signal.SIGTERM);cls.process.wait(timeout=15)
 @classmethod
 def tearDownClass(cls):
  cls.stop();sessions.SessionTests.tearDownClass();sessions.BASE=cls.old_base;cls.log.close();cls.temp.cleanup()
 def test_collaborate_publish_and_restore_after_graceful_restart(self):
  a=sessions.SessionTests().user('admin');b=sessions.SessionTests().user('admin');other=sessions.SessionTests().user('other');low=sessions.SessionTests().user('low')
  sessions.SessionTests().expect_status(sessions.Client(),'/api/bridge',401);sessions.SessionTests().expect_status(low,'/api/bridge',403)
  first=a.request('/api/bridge')[0];self.assertEqual(first['owner'],sessions.SessionTests.users['admin'])
  op=lambda key,value:{'operation':'patch','contentVersion':first['contentVersion'],'client':'API test','changes':[{'path':['placements',key],'exists':False,'base':None,'value':value}]}
  a.request('/api/bridge',op('testA','data'));b.request('/api/bridge',op('testB','layout'))
  self.assertEqual(b.request('/api/bridge')[0]['state']['placements'],{'testA':'data','testB':'layout'})
  sessions.SessionTests().expect_status(a,'/api/bridge',409,op('testA','java'))
  self.assertEqual(other.request('/api/bridge')[0]['state']['placements'],{})
  sessions.SessionTests().expect_status(a,'/api/bridge',400,{**op('bad','x'),'owner':sessions.SessionTests.users['other']})
  self.assertEqual(a.request('/api/bridge?owner='+sessions.SessionTests.users['other'])[0]['owner'],first['owner'])
  node=os.environ.get('ERP_NODE_BIN') or str(Path.home()/'.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node')
  payload={'base':self.base,'username':sessions.SessionTests.users['admin'],'password':sessions.SessionTests.password}
  run=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps(payload),capture_output=True,text=True,timeout=240)
  self.assertEqual(run.returncode,0,run.stdout+'\n'+run.stderr)
  # A separate local process publishes a completely custom JS form, preserving data.
  html=self.directory/'custom.html';html.write_text('<h1 id="custom">On-the-fly canvas</h1><input id="answer"><button onclick="Bridge.update([\'answer\'],document.querySelector(\'#answer\').value)">Share answer</button><p id="shared"></p><script>Bridge.onChange(s=>document.querySelector("#shared").textContent=s.answer||"")</script>')
  tool=Path(__file__).resolve().parents[2]/'tools/bridge_workspace.py'
  published=subprocess.run([sys.executable,str(tool),'--directory',str(self.snapshots),'--user',first['owner'],'publish','--html',str(html),'--title','Custom trial'],capture_output=True,text=True)
  self.assertEqual(published.returncode,0,published.stderr);current=a.request('/api/bridge')[0];self.assertIn('On-the-fly',current['html']);self.assertEqual(current['state']['placements']['testA'],'data')
  # Exercise a full process stop/start without restarting the user's running app.
  self.stop();self.assertEqual(self.process.returncode,0);self.start();restored=b.request('/api/bridge')[0];self.assertEqual(restored['state'],current['state']);self.assertEqual(restored['html'],current['html']);self.assertEqual(restored['version'],current['version'])
  run=subprocess.run([node,str(Path(__file__).with_suffix('.cjs'))],input=json.dumps({**payload,'custom':True}),capture_output=True,text=True,timeout=180)
  self.assertEqual(run.returncode,0,run.stdout+'\n'+run.stderr)
  self.assertEqual(a.request('/api/bridge')[0]['state']['answer'],'Shared after restart')
  self.assertFalse(query("SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME LIKE %s",['app_bridge%']) )
if __name__=='__main__':unittest.main(verbosity=2)
