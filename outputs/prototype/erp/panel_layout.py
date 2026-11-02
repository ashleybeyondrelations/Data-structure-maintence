"""Panel hierarchy derived from existing absolute bounds and AZ1333 pane references."""
def contains(outer,inner):
 return outer['x']<=inner['x'] and outer['y']<=inner['y'] and outer['x']+outer['width']>=inner['x']+inner['width'] and outer['y']+outer['height']>=inner['y']+inner['height']
def parents(panels):
 visible=[p for p in panels if not p.get('hidden') and not p.get('removed')];result={}
 for p in visible:
  area=p['width']*p['height'];owners=[q for q in visible if q['id']!=p['id'] and q['width']*q['height']>area and contains(q,p)]
  result[p['id']]=min(owners,key=lambda q:(q['width']*q['height'],q['id']))['id'] if owners else None
 return result
