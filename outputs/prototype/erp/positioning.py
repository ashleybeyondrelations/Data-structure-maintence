"""Independent web pixels and legacy Java grid coordinates, in shared SQL metadata."""
import math
GRID=(8,19)
# property, absolute slot, legacy grid slot, pixel tweak slot, grid unit
PARTS=[('x',90,1,22,8),('y',91,2,23,19),('labelX',92,7,12,8),('labelY',93,8,13,19),('descX',94,4,32,8),('descY',95,5,33,19)]
def value(numbers,i):
 try:return float(numbers[i] or 0) if i<len(numbers) else 0
 except (ValueError,TypeError):return 0

def extend(numbers):
 if len(numbers)<97:numbers.extend(['0']*(97-len(numbers)))
def nearest(pixel,unit):return math.floor(pixel/unit+0.5)
def field_layout(record,placement):
 n=record.get('numbers') or [];absolute=bool(value(n,96));placement['absolute']=absolute
 for name,part,start in [('data','data',90),('label','label',92),('description','description',94)]:
  p=placement[part];p['javaX']=p['x'];p['javaY']=p['y']
  if absolute:p['x']=int(value(n,start));p['y']=int(value(n,start+1))
 return placement

def object_position(record):
 n=record.get('numbers') or [];legacy={'javaX':value(n,0)*8,'javaY':value(n,2)*19}
 return {**legacy,'x':int(value(n,90)) if value(n,96) else legacy['javaX'],'y':int(value(n,91)) if value(n,96) else legacy['javaY'],'absolute':bool(value(n,96))}

def gui_field(numbers,model,original):
 changed=[p for p in PARTS if original is None or model.get(p[0])!=original.get(p[0])]
 if not changed:return
 extend(numbers)
 for prop,absolute,legacy,tweak,unit in PARTS:
  pixel=model.get(prop,0)
  if (original is None or any(p[0]==prop for p in changed)) and (type(pixel) not in (int,float) or not math.isfinite(pixel) or not -200<=pixel<=5000):raise ValueError('Positions must be finite pixels between -200 and 5000.')
  if (original is None or any(p[0]==prop for p in changed)) and pixel!=int(pixel):raise ValueError('Positions must be whole pixels.')
  numbers[absolute]=str(int(pixel))
  if any(p[0]==prop for p in changed):numbers[legacy]=str(nearest(pixel,unit));numbers[tweak]='0'
 numbers[96]='1'

def gui_object(numbers,model,original):
 if original and all(model.get(p)==original.get(p) for p in ['x','y']):return
 extend(numbers)
 for prop,absolute,legacy,unit in [('x',90,0,8),('y',91,2,19)]:
  pixel=model[prop]
  if type(pixel) not in (int,float) or not math.isfinite(pixel) or not 0<=pixel<=5000:raise ValueError('Object positions must be finite pixels between 0 and 5000.')
  if pixel!=int(pixel):raise ValueError('Object positions must be whole pixels.')
  numbers[absolute]=str(int(pixel))
  if not original or pixel!=original.get(prop):numbers[legacy]=str(nearest(pixel,unit))
 numbers[96]='1'

def reconcile(table,record,changed,current):
 """Standard Details/bean writes synchronize coordinates in their edit direction."""
 if table not in ['AZ1333','AZ1633']:return
 n=record['numbers'];before=(current or {}).get('numbers') or [];extend(n)
 parts=PARTS if table=='AZ1333' else [('x',90,0,None,8),('y',91,2,None,19)]
 relevant={f'N{i:03}' for p in parts for i in [p[1],p[2]]}
 if not (changed&(relevant|{'N096'})):return
 active=bool(value(before,96));absolute_changes={p[1] for p in parts if f'N{p[1]:03}' in changed}
 if 'N096' in changed and not value(n,96):
  if changed&relevant:raise ValueError('Cannot disable absolute positioning and edit coordinates in the same save.')
  return
 if not active:
  for _,a,l,t,u in parts:
   if a not in absolute_changes:n[a]=str(nearest(value(before,l)*u+(value(before,t) if t is not None else 0),1));changed.add(f'N{a:03}')
 for _,a,l,t,u in parts:
  ac=a in absolute_changes;lc=f'N{l:03}' in changed;offset=value(n,t) if t is not None else 0
  if (ac and value(n,a)!=int(value(n,a))) or (lc and value(n,l)!=int(value(n,l))):raise ValueError('Coordinates must be whole numbers.')
  if ac and (not math.isfinite(value(n,a)) or not -200<=value(n,a)<=5000):raise ValueError('Absolute positions must be finite pixels between -200 and 5000.')
  if ac and lc and nearest(value(n,a),u)!=value(n,l):raise ValueError('Absolute and row/column edits conflict. Edit one coordinate system at a time.')
  if ac:
   n[a]=str(int(value(n,a)))
   n[l]=str(nearest(value(n,a),u));changed.add(f'N{l:03}')
  elif lc:n[l]=str(int(value(n,l)));n[a]=str(int(value(n,l))*u);changed.add(f'N{a:03}')
  if (ac or lc) and t is not None:n[t]='0';changed.add(f'N{t:03}')
 n[96]='1';changed.add('N096')
