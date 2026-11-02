"""Read-only breakdown of references/data retaining the 452 relabeled fields."""
import sys,json,re,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m
from erp.db import query,connect
from erp.browser_columns import references
import pymysql
kept={r['field']:r for r in json.load(open('outputs/na-generator-retirement.json'))['relabels']};detail={k:{'field':k,'description':v['label'],'references':collections.defaultdict(list),'populatedRows':0,'nonzeroContentRows':0,'zeroLikeTextRows':0} for k,v in kept.items()}
def add(key,kind,row,**extra):
 if key in detail:detail[key]['references'][kind].append({'record':row['key_text'],**extra})
for row in m.records('AZ1333'):
 s=row['strings'];add(''.join(x.strip() for x in s[2:5]),'screen',row,ignored=len(row['numbers'])>55 and float(row['numbers'][55] or 0)!=0,control=s[30].strip())
for row in m.records('AZ1318'):
 for ref in references(row):
  if ref['field']:add(ref['table']+ref['field'],'browser',row,role=ref['role'])
for table,kind in [('AZ1303','lookup'),('AZ1304','template')]:
 for row in m.records(table):
  s=[x.strip() for x in row['strings']];owner=row['key_text'][:6]
  key=((s[8] or owner[:2])+(s[9] if s[9] not in ('','0000') else owner[2:])+s[2]) if table=='AZ1303' else owner+s[2]
  add(key,kind,row)
for row in m.records('AZ1004'):
 s=[x.strip() for x in row['strings']];owner=row['key_text'][:6]
 for i in range(2,10):
  key=(s[i+11] or owner[:2])+(s[i+15] if s[i+15] not in ('','0000') else owner[2:])+s[i] if i<6 else owner+s[i]
  add(key,'index',row,slot=i)
for row in m.records('AZ1504'):
 s=[x.strip() for x in row['strings']];owner=row['key_text'][:6];add((s[7] or owner[:2])+(s[8] if s[8] not in ('','0000') else owner[2:])+s[2],'filter',row,ignored=len(row['numbers'])>4 and float(row['numbers'][4] or 0)!=0)
bytable=collections.defaultdict(list)
for key in detail:bytable[key[:6]].append(key)
for source in query("SELECT id,table_id FROM sources WHERE status='complete' AND row_count>0"):
 table=source['table_id'];table=table[:-1] if len(table)==7 and table.endswith('J') else table
 if table not in bytable:continue
 with connect() as db,db.cursor(pymysql.cursors.SSDictCursor) as q:
  q.execute('SELECT strings,numbers FROM legacy_records WHERE source_id=%s',(source['id'],))
  for row in q:
   arrays={a:json.loads(row[a]) if isinstance(row[a],str) else row[a] for a in ['strings','numbers']}
   for key in bytable[table]:
    a=arrays['strings' if key[6]=='A' else 'numbers'] or [];i=int(key[7:]);value=str(a[i]).strip() if i<len(a) and a[i] is not None else ''
    if not value:continue
    zero=bool(re.fullmatch(r'[+-]?0+(?:\.0+)?',value))
    if key[6]=='A' or not zero:
     detail[key]['populatedRows']+=1
     if zero:detail[key]['zeroLikeTextRows']+=1
     else:detail[key]['nonzeroContentRows']+=1
# Distinguish published SQL columns from metadata-only definitions.
columns=collections.defaultdict(set)
for row in query('SELECT TABLE_NAME,COLUMN_NAME FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE()'):columns[row['TABLE_NAME']].add(row['COLUMN_NAME'])
regs={r['table_id']:r['sql_name'] for r in query('SELECT table_id,sql_name FROM c5_migration_sources WHERE active=1')}
for key,row in detail.items():
 view=regs.get(key[:6]);row['sqlView']=view;row['sqlColumn']=('legacy_'+key[6:]) if view and ('legacy_'+key[6:]) in columns[view] else None
counts={kind:{'fields':sum(bool(r['references'].get(kind)) for r in detail.values()),'records':sum(len(r['references'].get(kind,[])) for r in detail.values())} for kind in ['screen','browser','lookup','template','index','filter']}
exclusive=collections.Counter();combos=collections.Counter()
for row in detail.values():
 refs=row['references'];screen=bool(refs.get('screen'));display=bool(refs.get('browser') or refs.get('lookup') or refs.get('template'));query=bool(refs.get('index') or refs.get('filter'));data=row['populatedRows']>0
 category='screen bindings' if screen else 'browser/lookup/template only' if display else 'index/filter only' if query else 'stored data only' if data else 'no current evidence'
 exclusive[category]+=1;row['primaryReason']=category
 combos[' + '.join([kind for kind in ['screen','browser','lookup','template','index','filter'] if refs.get(kind)]+(['data'] if data else []))]+=1
summary={'total':len(detail),'exclusiveCategories':dict(exclusive),'overlappingReferences':counts,'data':{'fieldsWithAnyStoredNondefault':sum(r['populatedRows']>0 for r in detail.values()),'fieldsWithNonzeroContent':sum(r['nonzeroContentRows']>0 for r in detail.values()),'fieldsWithOnlyZeroLikeText':sum(r['populatedRows']>0 and r['nonzeroContentRows']==0 for r in detail.values())},'exposedSQLViewFields':sum(bool(r['sqlColumn']) for r in detail.values()),'metadataWithoutPublishedSQLColumn':sum(not r['sqlColumn'] for r in detail.values()),'combinations':dict(combos),'tableCounts':dict(collections.Counter(k[:6] for k in kept))}
report={'summary':summary,'fields':list(detail.values()),'limits':['Metadata references do not establish current runtime use or prove persistence is necessary.','Stored-content checks are aggregate counts only; no business values are included.','Exclusive categories prioritize screen, then display/template, then index/filter, then data. Reference counts overlap.']}
Path('outputs/retained-452-breakdown.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(summary,indent=2))
for category in exclusive:
 print('EXAMPLES',category,[(r['field'],r['description'],r['populatedRows'],list(r['references'])) for r in detail.values() if r['primaryReason']==category][:5])
