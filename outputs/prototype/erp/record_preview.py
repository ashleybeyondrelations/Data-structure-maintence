"""Read-only record inspection through authorized routes and declared relationships."""
from . import metadata as m,native,browser_query as b,frames,navigation as nav,production,column_appearance,embedded
from .controls import text

def row(schema,table,key):
 info=schema.table(table)
 if info['spec']:
  data=native.get(table,key,schema.user)
  if not data:raise ValueError('The record no longer exists.')
  return data
 data=m.records(table,keys=[key])
 if not data:raise ValueError('The record no longer exists.')
 return data[0]

def read(schema,table,record,key):
 f=schema.table(table)['fields'][key]
 if f['column']:return record['native'].get(f['column']['name'])
 from .frames import field_value
 return field_value(record,m.slot(key,f['definition']))

def related(schema,target,remote,values):
 if not remote or len(remote)!=len(values):raise ValueError('The related key mapping is incomplete.')
 if any(v in [None,''] for v in values):raise ValueError('Choose or enter the complete related-record key first.')
 info=schema.table(target);terms=[];args=[]
 for key,value in zip(remote,values):
  f=info['fields'].get(key)
  if not f:raise ValueError('A related key field is unavailable.')
  terms.append(schema.expression(target,key,'r')+'=%s')
  if f['kind'] in ['date','datetime']:
   from .controls import date_display
   value=date_display(value,{'kind':f['kind']})['value']
  args.append(b.value(str(value),f))
 select='r.*' if info['spec'] else 'r.key_text'
 found=m.query('SELECT '+select+' FROM '+schema.source(target,'r')+' WHERE '+' AND '.join(terms)+' LIMIT 2',args)
 if not found:raise ValueError('The related record was not found.')
 if len(found)>1:raise ValueError('The related key is ambiguous.')
 key=native.record_key(info['spec'],found[0]) if info['spec'] else found[0]['key_text']
 return row(schema,target,key)

def form_lookup(schema,user,origin):
 screen=origin.get('screen');nav.require_screen(user,screen);frame=frames.definition(screen)
 field=next((f for s in frame['screens'].values() for f in s['fields'] if f['id']==origin.get('field')),None)
 if not field or field.get('sensitive') or not field.get('lookup'):raise PermissionError('This field has no available lookup preview.')
 target=field['lookup']['table'];nav.require_table(user,target)
 values=origin.get('values',{})
 if not isinstance(values,dict) or len(values)>10:raise ValueError('Invalid related-record key values.')
 lookup=field['lookup'];info=schema.table(target)
 if lookup.get('components'):
  pairs=[(p['sourceKey'],target+p['targetField']) for p in lookup['components']]
 else:
  local=[field['table']+c for c in field.get('keyParts',[])]+[field['key']]
  remote=[target+c for c in info['spec']['primaryKey']] if info['spec'] else sorted(k for k in info['definitions'] if k[6]=='C')
  if len(local)!=len(remote):raise ValueError('The complete lookup key mapping is not defined.')
  pairs=list(zip(local,remote))
 target_keys=[target+c for c in info['spec']['primaryKey']] if info['spec'] else sorted(k for k in info['definitions'] if k[6]=='C')
 if len(pairs)!=len(target_keys) or {r for _,r in pairs}!=set(target_keys):raise ValueError('The lookup does not define the complete target key.')
 for source,_ in pairs:
  if not isinstance(values.get(source),(str,int,bool)) or len(str(values[source]))>1024:raise ValueError('Choose or enter the complete related-record key first.')
 return target,related(schema,target,[r for _,r in pairs],[values[s] for s,_ in pairs])

def preview(user,body):
 origin=body.get('origin');path=body.get('path',[])
 if not isinstance(origin,dict):raise ValueError('Invalid record preview context.')
 schema=b.Schema(user)
 if origin.get('object'):
  nav.require_screen(user,origin.get('screen'));frame=frames.definition(origin['screen']);plan=embedded.prepare(frame,user,origin);key=embedded.member(plan,origin.get('recordKey'));table=plan['item']['table'];record=row(schema,table,key)
 elif origin.get('screen'):
  table,record=form_lookup(schema,user,origin)
 else:
  key=origin.get('key')
  if not isinstance(key,str) or not key or len(key)>4096:raise ValueError('Invalid record key.')
  if origin.get('route'):
   if not isinstance(origin['route'],str):raise ValueError('Invalid browser route.')
   route=nav.graph(user)['routes'].get(origin['route'])
   if not route or route.get('kind')!='browser':raise PermissionError('This browser is unavailable.')
   table=route['table']
   if route.get('productionKey') or route.get('queryIndex'):production.require_members(route,[key])
  else:
   table=origin.get('table')
   if not isinstance(table,str) or not b.TABLE.fullmatch(table):raise ValueError('Invalid lookup table.')
   nav.require_table(user,table)
   browser=origin.get('browser') or table+'MASTER'
   if not isinstance(browser,str) or not browser.startswith(table):raise ValueError('Invalid lookup preview reference.')
  record=row(schema,table,key)
 root=table;_,links=schema.resolve(root,path);trail=[{'label':schema.table(root)['label'],'path':[]}]
 for i,link in enumerate(links):
  record=related(schema,link['table'],link['remote'],[read(schema,table,record,k) for k in link['local']]);table=link['table'];trail.append({'label':link['label']+' → '+schema.table(table)['label'],'path':path[:i+1]})
 info=schema.table(table);relations={r['id']:r for r in schema.relations(table)};fields=[]
 for key,f in sorted(info['fields'].items(),key=lambda item:(item[0][6]!='C',item[0])):
  if not text(f['definition'],3) and f['label'].strip().upper() in ['N/A','RESERVED BDK']:continue
  if not f['column'] and float((f['definition'].get('numbers') or ['0']*28)[27] or 0):continue
  a={'precision':int(float((f['definition'].get('numbers') or ['0']*6)[5] or 0)),'mask':text(f['definition'],35)}
  relation=relations.get(key)
  fields.append({'id':key,'label':f['label'],'value':native.normal(read(schema,table,record,key)),'format':{**column_appearance.cell_spec(f['definition'],a),'storage':'iso' if f['column'] else 'legacy'},'related':{'id':relation['id'],'label':relation['tableLabel']} if relation else None})
 return {'table':table,'title':info['label'],'key':record['key_text'],'fields':fields,'breadcrumbs':trail,'path':path,'readOnly':True}
