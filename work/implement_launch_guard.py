from pathlib import Path
p=Path('outputs/prototype/erp/frames.py');s=p.read_text();s+='''
def launch_problem(frame):
 """Browser launches need complete screen references; studio may inspect gaps."""
 from .migration_policy import TRANSIENT_OBJECTS
 if any(w.get('code')=='missing-screen' for w in frame.get('warnings',[])):
  return 'The edit screen is unavailable because its screen reference data is missing.'
 for screen in frame['screens'].values():
  table=screen['table']
  if table not in TRANSIENT_OBJECTS and not m.records('AZ1001',keys=[table]):
   return 'The edit screen is unavailable because its table reference data is missing.'
  for field in screen['fields']:
   if field.get('resolved') is False and not field.get('ignored') and field.get('control') in {'INPUTE','INPUTN','INPUTD','INPUTX','INPUTB','CHECKB','RADIOB','LISTBN'}:
    return 'The edit screen is unavailable because its field reference data is missing.'
 return None
''';p.write_text(s)
p=Path('outputs/prototype/server.py');s=p.read_text();needle="    return self.reply(frame,etag=frame['cacheToken'])";s=s.replace(needle,"    if arg('launch')=='browser':\n     problem=frames.launch_problem(frame)\n     if problem:return self.reply({'error':problem,'code':'missing-frame-reference'},409)\n"+needle);p.write_text(s)
p=Path('outputs/prototype/web/app.js');s=p.read_text().replace('async function load(id,keep=false,key=undefined){try{','async function load(id,keep=false,key=undefined,fromBrowser=false){const originRoute=currentRoute;try{')
s=s.replace("api('/api/frame?screen='+encodeURIComponent(id))","api('/api/frame?screen='+encodeURIComponent(id)+(fromBrowser?'&launch=browser':''))")
s=s.replace("activeFrame=instance;syncFrame();showPane('screenStudio');", "if(fromBrowser&&currentRoute!==originRoute)return false;activeFrame=instance;syncFrame();showPane('screenStudio');")
s=s.replace("return true;}catch(e){status(e.message);return false;}finally", "return true;}catch(e){if(fromBrowser){if(currentRoute===originRoute)warnFrameLaunch(e.message);}else status(e.message);return false;}finally")
s=s.replace("b=el('button','',route.screen?'Open':'No screen mapped');b.disabled=!route.screen;", "b=el('button','','Open');")
s=s.replace("async function openRuntimeRecord(key){await load(currentRoute.screen,false,key);}", "function warnFrameLaunch(message){showPane('runtimeBrowser');$('browserStatus').textContent=message;$('frameLaunchMessage').textContent=message+' You can continue browsing.';if(!$('frameLaunchWarning').open)$('frameLaunchWarning').showModal();}\nasync function openRuntimeRecord(key){if(!currentRoute)return;if(!currentRoute.screen){warnFrameLaunch('No edit screen has been defined for this browser.');return;}await load(currentRoute.screen,false,key,true);}\n$('dismissFrameLaunchWarning').onclick=()=>$('frameLaunchWarning').close();")
p.write_text(s)
p=Path('outputs/prototype/web/index.html');s=p.read_text().replace('<script src="frames.js">','<dialog id="frameLaunchWarning" aria-labelledby="frameLaunchTitle" aria-describedby="frameLaunchMessage"><h2 id="frameLaunchTitle">Edit screen unavailable</h2><p id="frameLaunchMessage"></p><form method="dialog"><button id="dismissFrameLaunchWarning" autofocus>Return to browser</button></form></dialog>\n<script src="frames.js">');p.write_text(s)
