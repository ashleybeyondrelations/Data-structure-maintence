import json,subprocess,re,concurrent.futures
from pathlib import Path
import imageio_ffmpeg
from PIL import Image,ImageDraw,ImageFont
ROOT=Path.cwd();out=ROOT/'outputs/editor-comparison';paths=json.loads((out/'raw-paths.json').read_text());ff=imageio_ffmpeg.get_ffmpeg_exe();qa=out/'qa';qa.mkdir(exist_ok=True)
for key in ['legacy','visual']:
 r=subprocess.run([ff,'-hide_banner','-i',paths[key]],capture_output=True,text=True);print(key,re.search(r'Duration: ([^,]+)',r.stderr).group(1))
points={'legacy':[94,96,101,108,117,226,234,261,292,323,347,363,403,411,423,434,550,560,577,587,1065,1068,1071],'visual':[974,976,997,999,1002,1077,1124,1126,1129,1161,1236,1239,1243,1272,1328,1364,1389,1391,1394,1397,1425,1457]}
jobs=[(key,t) for key,ts in points.items() for t in ts]
def extract(job):
 key,t=job;p=qa/f'{key}-{t}.png';subprocess.run([ff,'-loglevel','error','-y','-ss',str(t),'-i',paths[key],'-frames:v','1','-vf','scale=432:270',str(p)],check=True,capture_output=True);return key,t,p
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:results=list(pool.map(extract,jobs))
for key,ts in points.items():
 sheet=Image.new('RGB',(432*4,300*((len(ts)+3)//4)), '#dde5eb');draw=ImageDraw.Draw(sheet)
 for i,t in enumerate(ts):
  image=Image.open(qa/f'{key}-{t}.png');x=i%4*432;y=i//4*300;sheet.paste(image,(x,y+28));draw.text((x+8,y+6),f'{key} / raw {t}s',fill='#102030')
 sheet.save(qa/f'{key}-contact.png')
