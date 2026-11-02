from pathlib import Path
import json,struct,subprocess,hashlib,re
import imageio_ffmpeg
out=Path('outputs/editor-comparison');plan=json.loads((out/'edit-decision-list.json').read_text());ff=imageio_ffmpeg.get_ffmpeg_exe()
def atoms(data):
 p=0
 while p+8<=len(data):
  n=int.from_bytes(data[p:p+4],'big');kind=data[p+4:p+8];head=8
  if n==1:n=int.from_bytes(data[p+8:p+16],'big');head=16
  if not n:n=len(data)-p
  if n<head:break
  yield kind,data[p+head:p+n];p+=n

def duration(path):
 data=Path(path).read_bytes();moov=next(v for k,v in atoms(data) if k==b'moov');mvhd=next(v for k,v in atoms(moov) if k==b'mvhd')
 if mvhd[0]==0:scale=int.from_bytes(mvhd[12:16],'big');ticks=int.from_bytes(mvhd[16:20],'big')
 else:scale=int.from_bytes(mvhd[20:24],'big');ticks=int.from_bytes(mvhd[24:32],'big')
 return ticks/scale
position=0;sections=[];srt=[]
def stamp(sec):
 ms=round(sec*1000);h,ms=divmod(ms,3600000);m,ms=divmod(ms,60000);s,ms=divmod(ms,1000);return f'{h:02}:{m:02}:{s:02},{ms:03}'
for index,clip in enumerate(plan,1):
 d=duration(out/'segments'/(clip['id']+'.mp4'));clip['encodedDuration']=d;clip['finalStart']=position
 match=re.match(r'(\d) / 6',clip['chapter']);group=match[1] if match else 'close' if clip['id']=='closing' else 'intro'
 names={'intro':'Overview','1':'Menu editing - original BDK','2':'Menu editing - visual editor','3':'Add and move a field - original BDK','4':'Add and move a field - visual editor','5':'Column caption and width - original BDK','6':'Column caption and width - visual editor','close':'Verified results'}
 if not sections or sections[-1]['group']!=group:sections.append({'group':group,'title':names[group],'start':position})
 srt.append(f'{index}\n{stamp(position)} --> {stamp(position+d)}\n{clip["chapter"]}\n{clip["caption"]}\n');position+=d
for i,c in enumerate(sections):c['end']=sections[i+1]['start'] if i+1<len(sections) else position
meta=[';FFMETADATA1','title=BDK vs visual editors - recorded comparison','comment=Actual software recordings with explanatory captions; isolated demo copies.']
for c in sections:meta+=['[CHAPTER]','TIMEBASE=1/1000',f'START={round(c["start"]*1000)}',f'END={round(c["end"]*1000)}','title='+c['title']]
meta_path=out/'chapters.ffmetadata';meta_path.write_text('\n'.join(meta)+'\n');(out/'captions.srt').write_text('\n'.join(srt));(out/'edit-decision-list.json').write_text(json.dumps(plan,indent=2))
video=out/'BDK-vs-visual-editors.mp4';temp=out/'chaptered.mp4';subprocess.run([ff,'-loglevel','error','-y','-i',str(video),'-f','ffmetadata','-i',str(meta_path),'-map','0:v:0','-map_metadata','1','-map_chapters','1','-c','copy','-movflags','+faststart',str(temp)],check=True);temp.replace(video)
report=json.loads((out/'verification.json').read_text());report.update(actualDuration=duration(video),bytes=video.stat().st_size,sha256=hashlib.sha256(video.read_bytes()).hexdigest(),chapters=sections);(out/'verification.json').write_text(json.dumps(report,indent=2))
lines=['BDK vs visual editors - recording notes','','Video: BDK-vs-visual-editors.mp4','Approximate length: 4 minutes; H.264, 1600 x 1080, 25 fps.','Explanatory captions are burned in. captions.srt provides an editable text track.','','Software shown:','- Original BDK: actual PRO/5 application running on an isolated copy of the supplied runtime/data. Its real PTY output is displayed by the xterm.js terminal emulator. This is the terminal BDK, not the Java Swing client.','- Rewrite: actual Chromium recordings of the running ERP web application and its menu, screen-container, and browser/lookup visual editors.','','No AI-generated or recreated software screenshots were used. Text headings/captions were added over recorded footage. Short segments are slowed for readability; pauses, navigation and retakes are cut. This is a functional comparison, not a timed performance benchmark.','','Demonstrated edits:','- Menu Page -> Menu definitions, saved and shown in each application. The visual menu demo uses a relevant excerpt of the original menu.','- Add Address 1 (existing dictionary field AA9001A003) to the Testing form, move it, save, and reopen the layout. The visual example uses an independent copied frame.','- Label -> Table description; width 20 -> 35 characters. Original BDK uses its own placeholder-data preview; the rewrite shows its actual live browser after saving.','','The two demonstrations use independent data copies; this video does not claim cross-application synchronization. No business records were edited. Temporary demo metadata and the temporary web account are cleaned up after capture.','','Chapters:']
for c in sections:lines.append(stamp(c['start']).split(',')[0]+'  '+c['title'])
lines+=['','Raw recordings, time markers, the edit decision list, screenshots and verification.json are retained locally for provenance.']
(out/'README.txt').write_text('\n'.join(lines)+'\n')
print(json.dumps({'duration':report['actualDuration'],'bytes':report['bytes'],'chapters':len(sections)}))
