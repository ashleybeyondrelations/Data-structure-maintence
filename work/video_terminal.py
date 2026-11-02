import asyncio,os,pty,fcntl,termios,struct,json,time
from pathlib import Path
from aiohttp import web
import pyte
ROOT=Path(__file__).resolve().parent
runtime=ROOT/'video-bdk-runtime'
pid,fd=pty.fork()
if pid==0:
 os.chdir(runtime/'programs')
 config=runtime/'config-video.bbx';config.write_text('ALIAS T0 '+os.ttyname(0)+' linux-l\nFCBS=512\nCIBS=1024\nSTBLEN=32768\n')
 env=os.environ.copy();env.update(TERM='linux-l',TERMCAP=str(runtime/'termcap-original'),BDK_COMPANY='JDK',BDK_FILE_SYSTEM='CUBE',BDK_HOME=str(runtime),LOGNAME='devuser',BDK_HOSTNAME='brs-swordfish.workflo.local')
 vendor='/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/runtime-test/vendor/installFiles/pro5/pro5s'
 os.execve(vendor,[vendor,'-tT0','-c'+str(config),'-q','-m5000','AZBEGIN'],env)
fcntl.ioctl(fd,termios.TIOCSWINSZ,struct.pack('HHHH',35,100,0,0));os.set_blocking(fd,False)
screen=pyte.Screen(100,35);stream=pyte.Stream(screen);history=bytearray();sockets=set()
async def pump(app):
 while True:
  try:data=os.read(fd,65536)
  except BlockingIOError:await asyncio.sleep(.02);continue
  except OSError:return
  if not data:return
  history.extend(data);stream.feed(data.decode('latin1'))
  for ws in list(sockets):
   try:await ws.send_bytes(data)
   except Exception:sockets.discard(ws)
async def ws(request):
 socket=web.WebSocketResponse();await socket.prepare(request);await socket.send_bytes(bytes(history));sockets.add(socket)
 try:
  async for msg in socket:
   if msg.type==web.WSMsgType.TEXT:os.write(fd,msg.data.encode('latin1'))
 finally:sockets.discard(socket)
 return socket
async def key(request):
 data=await request.json();os.write(fd,data.get('keys','').encode('latin1'));await asyncio.sleep(.15);return web.json_response({'ok':True})
async def state(request):return web.json_response({'text':'\n'.join(screen.display),'cursor':[screen.cursor.x,screen.cursor.y]})
async def index(request):return web.Response(text='''<!doctype html><meta charset="utf-8"><title>Original BDK · Live PRO/5 terminal</title><link rel="stylesheet" href="/assets/xterm.css"><style>*{box-sizing:border-box}html,body{margin:0;background:#101827;color:#dce6f7;font-family:Arial}header{height:46px;display:flex;align-items:center;justify-content:space-between;padding:0 28px;background:#172236;font-size:14px}header b{font-size:17px}header span{color:#b8c6dc}main{padding:20px 56px}#terminal{margin:auto;width:1280px;height:810px}.xterm-viewport{overflow:hidden!important}</style><header><b>BDK · Original application</b><span>Live PRO/5 terminal · isolated demonstration copy</span></header><main><div id="terminal"></div></main><script src="/assets/xterm.js"></script><script>const terminal=new Terminal({cols:100,rows:35,fontSize:21,fontFamily:'DejaVu Sans Mono,monospace',lineHeight:1.08,cursorBlink:true,theme:{background:'#101827',foreground:'#e4eaf3',black:'#101827',white:'#f3f7ff',blue:'#5775d8',brightBlue:'#8cafff',cyan:'#77d5d0',green:'#9be0a4'}});terminal.open(document.getElementById('terminal'));const socket=new WebSocket('ws://'+location.host+'/ws');socket.binaryType='arraybuffer';socket.onmessage=e=>terminal.write(new Uint8Array(e.data));terminal.onData(d=>socket.send(d));window.terminal=terminal;</script>''',content_type='text/html')
async def start(app):app['pump']=asyncio.create_task(pump(app))
app=web.Application();app.router.add_get('/',index);app.router.add_get('/ws',ws);app.router.add_post('/key',key);app.router.add_get('/state',state);app.router.add_static('/assets',ROOT/'video-assets');app.on_startup.append(start)
web.run_app(app,host='127.0.0.1',port=8788,print=lambda *args:None)
