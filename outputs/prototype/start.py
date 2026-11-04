"""Idempotent local launch; keeps the preview on port 8766."""
import json,subprocess,sys,time,urllib.request,os,signal
from pathlib import Path
ROOT=Path(__file__).resolve().parent
subprocess.run([sys.executable,str(ROOT/'start_mysql.py')],check=True)
if '--restart' in sys.argv:
 stopping=[]
 for entry in Path('/proc').iterdir():
  if not entry.name.isdigit():continue
  try:
   args=(entry/'cmdline').read_bytes().split(b'\0')
   if len(args)>1 and args[1].decode()==str(ROOT/'server.py'):
    os.kill(int(entry.name),signal.SIGTERM);stopping.append(entry)
  except (OSError,UnicodeError):pass
 deadline=time.monotonic()+15
 def running(entry):
  try:return (entry/'stat').read_text().split()[2]!='Z'
  except OSError:return False
 while any(running(entry) for entry in stopping):
  if time.monotonic()>deadline:raise SystemExit('The server is still saving/shutting down. Retry after it finishes; it was not force-killed.')
  time.sleep(.1)
try:
 with urllib.request.urlopen('http://127.0.0.1:8766/api/session',timeout=5) as response:
  if 'authenticated' in json.load(response):print('Prototype already running: http://127.0.0.1:8766/');raise SystemExit(0)
except (OSError,ValueError):pass
log=(ROOT.parents[1]/'work/server.log').open('a')
process=subprocess.Popen([sys.executable,str(ROOT/'server.py')],cwd=ROOT,stdout=log,stderr=log,start_new_session=True)
for _ in range(20):
 if process.poll() is not None:raise SystemExit('Server did not start. Check work/server.log; another service may be using port 8766.')
 try:
  with urllib.request.urlopen('http://127.0.0.1:8766/api/session',timeout=1) as response:
   if response.status==200:print('Prototype running: http://127.0.0.1:8766/');break
 except OSError:time.sleep(.5)
else:raise SystemExit('Server is starting; check work/server.log.')
