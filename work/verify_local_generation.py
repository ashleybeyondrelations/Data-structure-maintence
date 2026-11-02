"""Read-only generation smoke test with remote sockets and subprocesses denied."""
import sys,json,socket,subprocess,ipaddress,hashlib,ast,re
from pathlib import Path
from unittest.mock import patch
sys.path.insert(0,'outputs/prototype')
connections=[];denied=[]
def local(host):
 if isinstance(host,bytes):host=host.decode()
 if host=='localhost':return True
 try:return ipaddress.ip_address(host).is_loopback
 except ValueError:return False
def destination(address):
 if isinstance(address,(str,bytes)):return # Unix-domain local socket
 if not local(address[0]):
  denied.append(str(address));raise AssertionError('Remote network access attempted: '+str(address))
 connections.append({'host':address[0],'port':address[1]})
original_connect=socket.socket.connect;original_ex=socket.socket.connect_ex;original_dns=socket.getaddrinfo;original_sendto=socket.socket.sendto
def connect(s,address):destination(address);return original_connect(s,address)
def connect_ex(s,address):destination(address);return original_ex(s,address)
def dns(host,*args,**kwargs):
 if not local(host):denied.append('DNS '+str(host));raise AssertionError('Remote DNS attempted')
 return original_dns(host,*args,**kwargs)
def sendto(s,data,*args):destination(args[-1]);return original_sendto(s,data,*args)
def no_process(*args,**kwargs):denied.append('subprocess');raise AssertionError('Generation attempted to launch a subprocess')
results=[]
with patch.object(socket.socket,'connect',connect),patch.object(socket.socket,'connect_ex',connect_ex),patch.object(socket,'getaddrinfo',dns),patch.object(socket.socket,'sendto',sendto),patch.object(subprocess,'Popen',no_process):
 from erp import metadata as m,frames,beans,frame_variants,screen_designer,column_appearance,interpretation,native_schema,menu_designer
 from generate_menus import build
 from register_native import snapshot
 user={'username':'LOCAL_GENERATION_AUDIT','group':'Z','studio':True}
 content=screen_designer.content('AR2011ADMINS');results.append({'path':'screen definition / designer','fields':len(content['fields'])})
 frame=frames.definition('AR2011ADMINS');assert frames.definition('AR2011ADMINS')['cacheToken']==frame['cacheToken'];results.append({'path':'compiled frame and cache','screens':len(frame['screens'])})
 plan=beans.definition('AR2011');results.append({'path':'SQL bean descriptor','fields':len(plan['fields'])})
 raw=m.records('AZ1633',prefix='AR2011ADMINS')
 mobile=frame_variants.reflow(content,raw,352);assert mobile==frame_variants.reflow(content,raw,352);results.append({'path':'mobile layout conversion','deterministic':True,'fields':len(mobile[0]['fields'])})
 menus=build();assert menus==build();results.append({'path':'BDK / Java menu generation','deterministic':True,'nodes':len(menus[0])})
 library=menu_designer.library();results.append({'path':'menu designer library','loaded':bool(library)})
 columns=column_appearance.catalog('AZ1792','AZ1792MASTER','browser',user);results.append({'path':'browser / lookup columns','columns':len(columns[0])})
 schema=native_schema.plan('AZ1792');assert schema['matches'];adoption=snapshot('AZ1792','interface_test_children');results.append({'path':'SQL schema generation / adoption planning','matches':schema['matches'],'columns':len(adoption['fields'])})
 assert interpretation.field_profile(['1.25','2.50'])['maxScale']==2;results.append({'path':'sample-based field inference','localRules':True})
assert not denied
files=[*Path('outputs/prototype/erp').glob('*.py'),Path('outputs/prototype/server.py'),*Path('outputs/prototype').glob('generate*.py'),*Path('outputs/prototype').glob('install*.py'),Path('outputs/prototype/register_native.py'),Path('outputs/prototype/import_workflow_menus.py'),*Path('outputs/prototype/web').glob('*.js')]
provider=re.compile(r'\b(?:openai|anthropic|ollama|langchain|litellm|huggingface|transformers|gemini|bedrock|llm)\b|api\.openai|chat/completions|generativelanguage',re.I)
hits=[str(p) for p in files if provider.search(p.read_text())]
assert not hits,hits
report={'verified':True,'scope':'Current web runtime, generation entry points, local menu importer, metadata adapters and browser scripts. No writes performed.','checks':results,'guards':{'nonLoopbackSockets':'denied','remoteDns':'denied','subprocesses':'denied'},'deniedAttempts':denied,'observedConnections':sorted({(x['host'],x['port']) for x in connections}),'sourceFilesScanned':len(files),'providerReferences':hits,'runtimeDependencies':Path('outputs/prototype/requirements.txt').read_text().splitlines(),'sourceHashes':{str(p):hashlib.sha256(p.read_bytes()).hexdigest() for p in files},'networkDistinctions':['Browser fetch calls target the same-origin application API.','The database connector is fixed to 127.0.0.1.','An optional Cloudflare tunnel provides external access to the local server; it is not a generation dependency.','Initial pip dependency installation or Docker image acquisition may require network access; generation itself does not.'],'limits':'Representative generation paths were executed under in-process guards, not every possible workflow or a kernel-level offline environment. Original legacy generator listings were inspected separately; they are not executed by the web runtime.'}
Path('outputs/local-generation-verification.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps({k:v for k,v in report.items() if k!='sourceHashes'},indent=2))
