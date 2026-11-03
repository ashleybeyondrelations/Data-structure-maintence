"""Pace the real UI recording to locally synthesized narration; add chapters/captions."""
import json,subprocess,tempfile,wave,textwrap,shutil
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];ART=ROOT/'validation/schema-authoring-ui';OUT=ROOT/'docs/videos';OUT.mkdir(exist_ok=True)
data=json.loads((ART/'chapters.json').read_text());assert data['success'];raw=Path((ART/'raw-video-path.txt').read_text().strip());chapters=data['chapters'];cuts=data.get('cuts',[])
def execute(args):
 p=subprocess.run(args,text=True,capture_output=True)
 if p.returncode:raise RuntimeError(p.stderr[-6000:])
def stamp(seconds,comma=False):
 n=int(round(seconds*1000));h,n=divmod(n,3600000);m,n=divmod(n,60000);s,ms=divmod(n,1000);return f'{h:02}:{m:02}:{s:02}{"," if comma else "."}{ms:03}'
subtitles=[];transcript=['# Create a native table through the BDK interface','', 'Actual local browser recording. Narration is synthesized locally with eSpeak NG. Save/menu waits are shortened and playback is paced to the narration; no creation steps are substituted with API or SQL scripts.',''];timeline=[];offset=0
with tempfile.TemporaryDirectory(prefix='schema-authoring-video-') as tmpdir:
 tmp=Path(tmpdir);clips=[]
 for index,chapter in enumerate(chapters,1):
  textfile=tmp/f'{index}.txt';voice=tmp/f'{index}.wav';title=tmp/f'{index}-title.txt';textfile.write_text(chapter['narration']);title.write_text(str(index)+'. '+chapter['title'])
  execute(['espeak-ng','-v','en-us+m3','-s','153','-p','43','-w',str(voice),'-f',str(textfile)])
  with wave.open(str(voice)) as wav:duration=wav.getnframes()/wav.getframerate()
  parts=[(chapter['start'],chapter['end'])]
  for cut in cuts:
   next_parts=[]
   for start,end in parts:
    if cut['end']<=start or cut['start']>=end:next_parts.append((start,end));continue
    if cut['start']>start:next_parts.append((start,min(end,cut['start'])))
    if cut['end']<end:next_parts.append((max(start,cut['end']),end))
   parts=next_parts
  parts=[(a,b) for a,b in parts if b-a>.05];active=sum(b-a for a,b in parts);assert active>0
  trims=';'.join(f'[0:v]trim=start={a:.3f}:end={b:.3f},setpts=PTS-STARTPTS[v{i}]' for i,(a,b) in enumerate(parts))
  join=''.join(f'[v{i}]' for i in range(len(parts)))+f'concat=n={len(parts)}:v=1:a=0[active]'
  video=(f'[active]setpts={duration/active:.9f}*(PTS-STARTPTS),fps=25,pad=1440:1080:0:52:color=0x153c39,'
   f'drawtext=fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf:textfile={title}:fontcolor=white:fontsize=24:x=18:y=12,'
   'drawtext=fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf:text=Actual UI recording - local narration - waits shortened:fontcolor=white:fontsize=13:x=18:y=1060[out]')
  clip=tmp/f'{index:02}.mp4';execute(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(raw),'-i',str(voice),'-filter_complex',trims+';'+join+';'+video,'-map','[out]','-map','1:a','-t',str(duration),'-c:v','libx264','-preset','veryfast','-crf','22','-pix_fmt','yuv420p','-c:a','aac','-b:a','128k','-movflags','+faststart',str(clip)])
  clips.append(clip);timeline.append({'chapter':index,'title':chapter['title'],'start':round(offset,3),'end':round(offset+duration,3),'sourceStart':chapter['start'],'sourceEnd':chapter['end'],'activeRecordingSeconds':round(active,3)})
  # Sentence timings are proportional estimates; narration/chapter start/end are exact.
  import re
  sentences=re.split(r'(?<=[.!?])\s+',chapter['narration']);total=sum(len(s) for s in sentences);at=offset
  for sentence in sentences:
   end=at+duration*len(sentence)/total;subtitles.append((at,end,sentence));at=end
  transcript+=['## '+chapter['title'],'',stamp(offset)+' – '+stamp(offset+duration),'',chapter['narration'],''];offset+=duration;print('Encoded chapter',index,chapter['title'],flush=True)
 listing=tmp/'concat.txt';listing.write_text(''.join("file '"+str(clip)+"'\n" for clip in clips));joined=tmp/'joined.mp4'
 execute(['ffmpeg','-hide_banner','-loglevel','error','-y','-f','concat','-safe','0','-i',str(listing),'-c','copy',str(joined)])
 srt=OUT/'create-native-table.srt';srt.write_text('\n\n'.join(f'{i}\n{stamp(a,True)} --> {stamp(b,True)}\n'+textwrap.fill(text,88) for i,(a,b,text) in enumerate(subtitles,1))+'\n')
 (OUT/'create-native-table.vtt').write_text('WEBVTT\n\n'+'\n\n'.join(f'{stamp(a)} --> {stamp(b)}\n'+textwrap.fill(text,88) for a,b,text in subtitles)+'\n')
 meta=tmp/'chapters.ffmeta';meta.write_text(';FFMETADATA1\n'+''.join(f'[CHAPTER]\nTIMEBASE=1/1000\nSTART={int(c["start"]*1000)}\nEND={int(c["end"]*1000)}\ntitle={c["title"]}\n' for c in timeline))
 target=OUT/'create-native-table.mp4';execute(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(joined),'-i',str(srt),'-i',str(meta),'-map','0:v','-map','0:a','-map','1:s','-map_metadata','2','-map_chapters','2','-c:v','copy','-c:a','copy','-c:s','mov_text','-metadata:s:s:0','language=eng','-movflags','+faststart',str(target)])
(OUT/'create-native-table-transcript.md').write_text('\n'.join(transcript)+'\n');(ROOT/'validation/schema-authoring-video.json').write_text(json.dumps({'file':str(target.relative_to(ROOT)),'seconds':round(offset,3),'narration':'local eSpeak NG en-us+m3','recording':'real Chromium UI; source waits shortened; paced to narration','chapters':timeline},indent=2)+'\n')
print('Created',target,'duration',round(offset,1),'seconds; includes AAC narration, subtitles and chapter markers.')
