import json,subprocess,textwrap,concurrent.futures,sys
from pathlib import Path
import imageio_ffmpeg
OUT=Path('outputs/editor-comparison');SEG=OUT/'segments';SEG.mkdir(exist_ok=True)
paths=json.loads((OUT/'raw-paths.json').read_text());FF=imageio_ffmpeg.get_ffmpeg_exe();plan=[]
def add(id,source,start,end,chapter,caption,duration=None):plan.append(dict(id=id,source=source,start=start,end=end,chapter=chapter,caption=caption,duration=duration or max(6,end-start)))
add('intro','legacy',107.8,114.8,'Recorded comparison | Three editing tasks','Original BDK (PRO/5) and the new visual editors. Actual software recordings, using separate demo copies.',7)
add('intro-note','legacy',210,215,'What you will see','Menu caption; add and move a field; rename and resize a column. Pauses and navigation are shortened; this is not a speed benchmark.',7)
add('bdk-menu-caption','legacy',93.8,98.2,'1 / 6 | Menu editing — original BDK','Open the menu-line record, enter edit mode, and change “Menu Page” to “Menu definitions”.',7)
add('bdk-menu-save','legacy',100,106.5,'1 / 6 | Menu editing — original BDK','Accept the remaining record options, then use Proceed to save the menu metadata.',7)
add('bdk-menu-after','legacy',108,114.5,'1 / 6 | Menu editing — saved result','Open the BDK menu preview. The first entry now reads “Menu definitions”.',7)
add('visual-menu-before','menu','before','open-editor','2 / 6 | Menu editing — visual editor','The same caption change, using a demonstration copy of the menu page.',6)
add('visual-menu-edit','menu','open-editor','save','2 / 6 | Menu editing — visual editor','Select the button on the canvas and type its new caption in the inspector.',8)
add('visual-menu-save','menu','save','save+4','2 / 6 | Menu editing — visual editor','Save the menu to SQL metadata. The remainder of the save/refresh wait is cut.',6)
add('visual-menu-after','menu','live-after','end','2 / 6 | Menu editing — saved result','Reopen the live menu after saving. “Menu definitions” is now visible on the actual button.',7)
add('bdk-field-before','legacy',210,215,'3 / 6 | Add and move a field — original BDK','Start with the Testing form. Address 1 is not yet on this layout.',6)
add('bdk-field-copy','legacy',235.5,244.5,'3 / 6 | Add and move a field — original BDK','Create layout control 001500 by copying an existing control as a starting point.',9)
add('bdk-field-binding','legacy',249.5,257.5,'3 / 6 | Add and move a field — original BDK','Change the binding to the existing Address 1 field, AA9001A003. This adds a control, not a new data column.',8)
add('bdk-field-position','legacy',318.2,323.5,'3 / 6 | Add and move a field — original BDK','Enter the label/data coordinates and display length numerically: row 14, length 30.',7)
add('bdk-field-save','legacy',346.5,352.5,'3 / 6 | Add and move a field — added result','Proceed to save. The original BDK preview now includes Address 1 below the existing fields.',7)
add('bdk-field-move','legacy',401.8,412,'3 / 6 | Add and move a field — original BDK','Use Move Fields and restrict the operation to control 001500.',10.2)
add('bdk-field-offset','legacy',419,425,'3 / 6 | Add and move a field — original BDK','Choose DOWN and move both label and data four rows, then Proceed.',7)
add('bdk-field-after','legacy',431,437,'3 / 6 | Add and move a field — moved result','The saved BDK preview shows Address 1 lower on the form, at row 18.',7)
add('visual-field-before','visual',1076.4,1081.4,'4 / 6 | Add and move a field — visual editor','Open the corresponding form in the visual screen-container editor.',6)
add('visual-field-drop','visual',1123.8,1130.3,'4 / 6 | Add and move a field — visual editor','Find Address 1 in the field dictionary and drag it onto the canvas.',7)
add('visual-field-added','visual',1156.8,1163.3,'4 / 6 | Add and move a field — visual editor','Set the control width to 30 characters and save the new layout control.',7)
add('visual-field-drag','visual',1235.8,1242.5,'4 / 6 | Add and move a field — visual editor','Drag the control to its final position. The label follows the input, with grid snapping.',8)
add('visual-field-live','visual',1271.3,1277.3,'4 / 6 | Add and move a field — saved result','Save and reopen the live form. Address 1 appears at the position chosen in the editor.',7)
add('bdk-column-before','legacy',499.8,505,'5 / 6 | Column editing — original BDK','The Table browser starts with a “Label” column and a 20-character width. BDK previews use placeholder values.',7)
add('bdk-column-caption','legacy',549.5,562,'5 / 6 | Column editing — original BDK','Open column 001500 and change its header to “Table description”. Caption, position and length are separate settings.',12.5)
add('bdk-column-width','legacy',569.5,579.5,'5 / 6 | Column editing — original BDK','Change Fixed Width from 20 to 35 characters, accept the remaining options, then save.',10)
add('bdk-column-after','legacy',587,593,'5 / 6 | Column editing — saved result','Reopen the original BDK preview to see the saved heading and longer placeholder field.',7)
add('visual-column-before','visual',1327,1332,'6 / 6 | Column editing — visual editor','Open the corresponding Table browser and choose Columns.',6)
add('visual-column-open','visual',1363.5,1368.5,'6 / 6 | Column editing — visual editor','Select “Label” in the visual browser/lookup designer. Its properties appear alongside the preview.',6)
add('visual-column-caption','visual',1388.3,1392.3,'6 / 6 | Column editing — visual editor','Rename the header to “Table description”. The preview updates while editing.',6)
add('visual-column-resize','visual',1391.7,1398,'6 / 6 | Column editing — visual editor','Drag the header edge to 35 characters. Adjacent columns follow the new width automatically.',7)
add('visual-column-save','visual',1424.2,1428.2,'6 / 6 | Column editing — visual editor','Save the column layout to its existing SQL metadata. The refresh wait is shortened.',6)
add('visual-column-after','visual',1455.5,1461,'6 / 6 | Column editing — saved result','The live browser shows “Table description” at the saved width: 35 characters / 350 pixels.',7)
add('closing','visual',1455.5,1461,'Verified in both interfaces','Menu caption updated; Address 1 added and moved; column caption and width changed. All software imagery comes from real recordings.',8)

def ass_time(sec):
 hours=int(sec//3600);minutes=int(sec%3600//60);seconds=sec%60
 return f'{hours}:{minutes:02}:{seconds:05.2f}'
def clean(s):return s.replace('\\','\\\\').replace('{','\\{').replace('}','\\}')
def caption_lines(s):
 from PIL import ImageFont
 font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',28);lines=[];line=''
 for word in s.split():
  candidate=(line+' '+word).strip()
  if font.getlength(candidate)>1420 and line:lines.append(line);line=word
  else:line=candidate
 if line:lines.append(line)
 return '\\N'.join(clean(x) for x in lines)
def write_ass(path,item):
 end=ass_time(item['duration']);path.write_text('''[Script Info]
ScriptType: v4.00+
PlayResX: 1600
PlayResY: 1080
WrapStyle: 2
[V4+ Styles]
Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding
Style: Title,DejaVu Sans,23,&H00B5EDE4,&H000000FF,&H00101A29,&H00101A29,-1,0,0,0,100,100,0,0,1,0,0,7,0,0,0,1
Style: Caption,DejaVu Sans,28,&H00F3F6FA,&H000000FF,&H00101A29,&H00101A29,0,0,0,0,100,100,0,0,1,0,0,7,0,0,0,1
[Events]
Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
'''+f'Dialogue: 0,0:00:00.00,{end},Title,,0,0,0,,{{\\pos(80,9)}}'+clean(item['chapter'])+'\n'+f'Dialogue: 0,0:00:00.00,{end},Caption,,0,0,0,,{{\\pos(80,963)}}'+caption_lines(item['caption'])+'\n',encoding='utf8')

def resolve(item):
 item=dict(item)
 if item['source']=='menu':
  meta=json.loads((OUT/'menu-retake-path.json').read_text());marks={m['label']:m['t'] for m in json.loads((OUT/'menu-retake-marks.json').read_text())}
  def stamp(x):
   if isinstance(x,(int,float)):return x
   if '+' in x:key,offset=x.rsplit('+',1);return marks[key]+float(offset)
   return marks[x]
  item['start']=stamp(item['start']);item['end']=stamp(item['end']);item['path']=meta['path']
 else:item['path']=paths[item['source']]
 return item

def render(item):
 path=SEG/(item['id']+'.mp4')
 if path.exists():return item['id']+' cached'
 ass=SEG/(item['id']+'.ass');write_ass(ass,item);duration=item['end']-item['start'];scale=item['duration']/duration
 vf=f'setpts={scale:.9f}*(PTS-STARTPTS),fps=25,pad=1600:1080:80:44:color=0x101a29,subtitles=filename={ass.as_posix()},format=yuv420p'
 args=[FF,'-hide_banner','-loglevel','error','-y','-ss',str(item['start']),'-t',str(duration),'-i',item['path'],'-vf',vf,'-an','-t',str(item['duration']),'-c:v','libx264','-threads','2','-preset','veryfast','-crf','20','-pix_fmt','yuv420p','-movflags','+faststart',str(path)]
 r=subprocess.run(args,capture_output=True,text=True)
 if r.returncode:raise RuntimeError(item['id']+': '+r.stderr[-4000:])
 return item['id']+' rendered'
selected=[resolve(i) for i in plan if '--base' not in sys.argv or i['source']!='menu']
with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
 for result in pool.map(render,selected):print(result,flush=True)
if '--base' in sys.argv:sys.exit(0)
# Preserve the edit decision list and export captions as a separate editable track too.
resolved=[resolve(i) for i in plan];(OUT/'edit-decision-list.json').write_text(json.dumps(resolved,indent=2))
concat=SEG/'concat.txt';concat.write_text('\n'.join("file '"+(OUT.parent.parent/SEG/(i['id']+'.mp4')).resolve().as_posix()+"'" for i in []))
concat.write_text('\n'.join("file '"+(SEG/(i['id']+'.mp4')).resolve().as_posix()+"'" for i in plan)+'\n')
def srt_time(t):
 milliseconds=int(round(t*1000));h,milliseconds=divmod(milliseconds,3600000);m,milliseconds=divmod(milliseconds,60000);s,ms=divmod(milliseconds,1000);return f'{h:02}:{m:02}:{s:02},{ms:03}'
position=0;srt=[];chapters=[';FFMETADATA1'];previous=None
for index,item in enumerate(plan,1):
 end=position+item['duration'];srt.append(f'{index}\n{srt_time(position)} --> {srt_time(end)}\n{item["chapter"]}\n{item["caption"]}\n')
 position=end
(OUT/'captions.srt').write_text('\n'.join(srt))
subprocess.run([FF,'-hide_banner','-loglevel','error','-y','-f','concat','-safe','0','-i',str(concat),'-c','copy','-movflags','+faststart',str(OUT/'BDK-vs-visual-editors.mp4')],check=True)
print(json.dumps({'video':str(OUT/'BDK-vs-visual-editors.mp4'),'durationSeconds':position,'clips':len(plan)}),flush=True)
