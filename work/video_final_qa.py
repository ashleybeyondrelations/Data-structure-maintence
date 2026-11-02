import json,subprocess,re,concurrent.futures
from pathlib import Path
from PIL import Image,ImageDraw
import imageio_ffmpeg
out=Path('outputs/editor-comparison');ff=imageio_ffmpeg.get_ffmpeg_exe();video=out/'BDK-vs-visual-editors.mp4';plan=json.loads((out/'edit-decision-list.json').read_text());position=0;times=[]
for clip in plan:
 times.append((clip['id'],position+clip['duration']/2,clip['chapter']));position+=clip['duration']
result=subprocess.run([ff,'-hide_banner','-i',str(video)],capture_output=True,text=True)
report={'durationExpected':position,'metadata':[line.strip() for line in result.stderr.splitlines() if 'Duration:' in line or 'Stream #' in line],'bytes':video.stat().st_size,'chapters':[]}
selected={'intro','bdk-menu-after','visual-menu-after','bdk-field-binding','bdk-field-after','visual-field-drag','visual-field-live','bdk-column-width','bdk-column-after','visual-column-resize','visual-column-after','closing'}
jobs=[x for x in times if x[0] in selected]
def extract(job):
 id,t,title=job;path=out/'qa'/('final-'+id+'.png');subprocess.run([ff,'-hide_banner','-loglevel','error','-y','-ss',str(t),'-i',str(video),'-frames:v','1',str(path)],capture_output=True,check=True);return path
with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:paths=list(pool.map(extract,jobs))
sheet=Image.new('RGB',(1600,390*((len(paths)+2)//3)),'#dde5eb');d=ImageDraw.Draw(sheet)
for i,(path,(id,t,title)) in enumerate(zip(paths,jobs)):
 image=Image.open(path);image.thumbnail((528,356));x=i%3*534;y=i//3*390;sheet.paste(image,(x,y+30));d.text((x+6,y+5),f'{t:.1f}s / {id}',fill='#152b3a')
sheet.save(out/'qa/final-contact.png')
check=subprocess.run([ff,'-hide_banner','-v','error','-i',str(video),'-f','null','-'],capture_output=True,text=True);report['fullDecodePassed']=check.returncode==0 and not check.stderr.strip();report['decodeErrors']=check.stderr[-2000:]
(out/'verification.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
