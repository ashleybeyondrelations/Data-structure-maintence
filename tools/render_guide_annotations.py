"""Render numbered vector annotations over untouched interface screenshots.

Only the highlights/legend are authored here; the screenshot image is referenced
unchanged by editable SVG. ImageMagick rasterizes that SVG for Markdown viewers.
"""
import hashlib,html,json,subprocess,textwrap
from pathlib import Path
from PIL import Image
ROOT=Path(__file__).resolve().parents[1]/'docs/images'
COLORS=['#c45112','#007c91','#7552a2','#237243','#ae315f']
def esc(s):return html.escape(str(s),quote=True)
def render(item):
 raw=ROOT/'raw'/(item['name']+'.jpg')
 with Image.open(raw) as image:w,h=image.size
 entries=item['highlights'];legend=76+((len(entries)+1)//2)*76
 svg=[f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" width="{w}" height="{h+legend}" viewBox="0 0 {w} {h+legend}">',f'<rect width="{w}" height="{h+legend}" fill="white"/>',f'<image width="{w}" height="{h}" xlink:href="raw/{item['name']}.jpg"/>']
 for i,e in enumerate(entries):
  x=max(2,e['x']-3);y=max(2,e['y']-3);bw=min(e['width']+6,w-x-2);bh=min(e['height']+6,h-y-2);color=COLORS[i%len(COLORS)]
  if bw<=0 or bh<=0:raise ValueError('Highlight is outside screenshot: '+e['title'])
  left_badge=e.get('selector','').startswith(('#sdNew','[id=')) or e.get('selector') in ['#studioNav','#screenSearch']
  badge_x=max(14,x-14) if left_badge else x+10;badge_y=y+min(20,bh/2) if left_badge else max(14,y-8)
  svg += [f'<rect x="{x}" y="{y}" width="{bw}" height="{bh}" rx="6" fill="{color}" fill-opacity="0.04" stroke="none"/><line x1="{x}" y1="{y}" x2="{x+bw}" y2="{y}" opacity="1" stroke="{color}" stroke-opacity="1" stroke-width="3"/><line x1="{x+bw}" y1="{y}" x2="{x+bw}" y2="{y+bh}" opacity="1" stroke="{color}" stroke-opacity="1" stroke-width="3"/><line x1="{x}" y1="{y+bh}" x2="{x+bw}" y2="{y+bh}" opacity="1" stroke="{color}" stroke-opacity="1" stroke-width="3"/><line x1="{x}" y1="{y}" x2="{x}" y2="{y+bh}" opacity="1" stroke="{color}" stroke-opacity="1" stroke-width="3"/>',f'<circle cx="{badge_x}" cy="{badge_y}" r="12" fill="{color}" stroke="white" stroke-width="2"/>',f'<text x="{badge_x}" y="{badge_y+5}" text-anchor="middle" font-family="DejaVu Sans" font-size="14" font-weight="bold" fill="white">{i+1}</text>']
 svg += [f'<line x1="0" x2="{w}" y1="{h}" y2="{h}" stroke="#cbd5e1"/>',f'<text x="24" y="{h+33}" font-family="DejaVu Sans" font-size="21" font-weight="bold" fill="#17383a">{esc(item["title"])}</text>']
 for i,e in enumerate(entries):
  x=24+(i%2)*(w//2);y=h+67+(i//2)*76;color=COLORS[i%len(COLORS)]
  svg += [f'<circle cx="{x+11}" cy="{y-5}" r="11" fill="{color}"/>',f'<text x="{x+11}" y="{y}" text-anchor="middle" font-family="DejaVu Sans" font-size="13" font-weight="bold" fill="white">{i+1}</text>',f'<text x="{x+31}" y="{y}" font-family="DejaVu Sans" font-size="15" font-weight="bold" fill="#17383a">{esc(e["title"])}</text>']
  for j,line in enumerate(textwrap.wrap(e['text'],width=max(45,(w//2-70)//7))):svg.append(f'<text x="{x+31}" y="{y+20+j*17}" font-family="DejaVu Sans" font-size="13" fill="#334155">{esc(line)}</text>')
 svg.append('</svg>');target=ROOT/(item['name']+'.svg');target.write_text('\n'.join(svg)+'\n')
 subprocess.run(['convert','-background','white',target.name,target.with_suffix('.png').name],cwd=ROOT,check=True,capture_output=True)
 return {'name':item['name'],'width':w,'height':h+legend,'highlights':len(entries),'rawSHA256':hashlib.sha256(raw.read_bytes()).hexdigest()}
if __name__=='__main__':
 items=json.loads((ROOT/'annotations.json').read_text())
 if (ROOT/'login-annotations.json').exists():items=json.loads((ROOT/'login-annotations.json').read_text())+items
 results=[render(item) for item in items];(ROOT/'render-manifest.json').write_text(json.dumps(results,indent=2)+'\n');print(json.dumps(results,indent=2))
