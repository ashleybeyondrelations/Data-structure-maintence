"""Write inspected SQL attributes alongside ordinary AZ dictionary records."""
import json,re

def prepare(plan):
 plan['header']['strings'][8]=''
 for f in plan['fields']:
  d=f['record'];c=f['descriptor'];typ=c['sqlType'].lower();kind=typ.split('(')[0].split()[0];dims=re.search(r'\((\d+)(?:,(\d+))?\)',typ)
  d['strings'][58]='';d['strings'][16]='BOOLEAN' if typ=='tinyint(1)' else kind.upper()
  if kind in ['varchar','char','binary','varbinary']:d['numbers'][2]=dims[1]
  elif kind=='decimal':d['numbers'][2]=str(int(dims[1])-1);d['numbers'][5]=dims[2]
  elif kind in ['datetime','timestamp']:d['numbers'][5]=dims[1] if dims else '0'
 return plan

def install(q,plan):
 t=plan['table'];spec=plan['spec'];a=spec['access']
 q.execute('INSERT INTO sql_dictionary_tables VALUES ('+','.join(['%s']*15)+')',[t,None,'columns',spec['role'],spec['engine'],spec['charset'],spec['collation'],spec['descriptionField'],a['read'],a['write'],spec['allowCreate'],spec['allowDelete'],spec.get('affectsMenus',False),spec.get('editor'),spec.get('hooks',{}).get('metadataEpoch',False)])
 for f in plan['fields']:
  c=f['descriptor'];fid=t+f['code'];default=c.get('default',{'kind':'none'})
  q.execute('INSERT INTO sql_dictionary_fields VALUES ('+','.join(['%s']*19)+')',[fid,c['position'],c['nullable'],default['kind'],default.get('value'),c.get('extra',''),c.get('charset'),c.get('collation'),c.get('readOnly',False),c.get('sensitive',False),c.get('browse',False),c.get('blankIsNull',False),'unsigned' in c['sqlType'],None,False,None,None,None,c.get('jsonType')])
  for i,value in enumerate(c.get('choices',[])):q.execute('INSERT INTO sql_dictionary_choices VALUES(%s,%s,%s)',[fid,i,value])
 def key(name,kind,parts,target=None,on_update=None,on_delete=None,expression=None):
  identity=kind+':'+name if kind in ['FOREIGN','CHECK'] else name
  q.execute('INSERT INTO sql_dictionary_keys VALUES(%s,%s,%s,%s,NULL,%s,%s,%s)',[t,identity,kind,target,on_update,on_delete,expression])
  for i,(field,remote,prefix) in enumerate(parts,1):q.execute('INSERT INTO sql_dictionary_key_parts VALUES(%s,%s,%s,%s,%s,%s)',[t,identity,i,field,remote,prefix])
 key('PRIMARY','PRIMARY',[(c,None,None) for c in spec['primaryKey']])
 for index in spec.get('indexes',[]):key(index['name'],'UNIQUE' if index['unique'] else 'INDEX',[(p['field'],None,p.get('prefix')) for p in index['fields']])
 for fk in spec.get('foreignKeys',[]):key(fk['name'],'FOREIGN',[(c,target,None) for c,target in zip(fk['fields'],fk['targetFields'])],fk['targetTable'],fk['onUpdate'],fk['onDelete'])
 for c in spec.get('checks',[]):key(c['name'],'CHECK',[],expression=c['expression'])
 for phase,name in [('insert','insertDefaults'),('write','onWrite')]:
  for c,value in spec.get(name,{}).items():q.execute('INSERT INTO sql_dictionary_rules VALUES(%s,%s,%s,%s)',[t,c,phase,json.dumps(value)])
