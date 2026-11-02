import json,subprocess,concurrent.futures
from pathlib import Path
from PIL import Image,ImageDraw
import imageio_ffmpeg
out=Path('outputs/editor-comparison');source=json.loads((out/'raw-paths.json').read_text())['legacy'];ff=imageio_ffmpeg.get_ffmpeg_exe();times=[195,200,205,210,215,220,245,250,255,260,305,310,315,320]
def run(t):
 path=out/'qa'/f'legacy-extra-{t}.png';subprocess.run([ff,'-loglevel','error','-y','-ss',str(t),'-i',source,'-frames:v','1','-vf','scale=432:270',str(path)],check=True,capture_output=True)
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:list(pool.map(run,times))
sheet=Image.new('RGB',(1728,300*((len(times)+3)//4)),'#dde5eb');d=ImageDraw.Draw(sheet)
for i,t in enumerate(times):x=i%4*432;y=i//4*300;sheet.paste(Image.open(out/'qa'/f'legacy-extra-{t}.png'),(x,y+28));d.text((x+8,y+6),str(t),fill='#102030')
sheet.save(out/'qa/legacy-extra-contact.png')
