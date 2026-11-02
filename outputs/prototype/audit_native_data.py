"""Read-only audit of native tables, source counts, keys and enforced relations."""
import collections,json,time
from erp import dictionary_schema as d
from erp.db import query,ROOT
from erp.native import ident as I

def audit():
 started=time.monotonic();state=d.data();failures=[];key_findings=[];tables=[];rows_total=0
 source_counts={r['id']:r['row_count'] for r in query('SELECT id,row_count FROM sources')}
 for index,table in enumerate(sorted(state['tableRows']),1):
  spec=d.definition(table,_refresh=False);name=spec['sqlName'];n=query('SELECT COUNT(*) n FROM '+I(name))[0]['n'];rows_total+=n;tables.append({'metadataId':table,'sqlTable':name,'rows':n})
  if spec['source'] is not None and n!=source_counts.get(spec['source']):failures.append({'table':table,'problem':'Source/native row count mismatch','actual':n,'catalog':source_counts.get(spec['source'])})
  cols={c['code']:c for c in spec['columns']};keys=[cols[k]['name'] for k in spec.get('primaryKey',[])]
  if keys and n:
   present=' AND '.join(I(k)+' IS NOT NULL' for k in keys);missing=query('SELECT COUNT(*) n FROM '+I(name)+' WHERE NOT ('+present+')')[0]['n']
   duplicate=query('SELECT COUNT(*) n FROM (SELECT '+','.join(map(I,keys))+' FROM '+I(name)+' WHERE '+present+' GROUP BY '+','.join(map(I,keys))+' HAVING COUNT(*)>1) duplicate_keys')[0]['n']
   if missing:key_findings.append({'table':table,'sqlTable':name,'rowsWithNullLogicalKey':missing,'policy':'Preserved/quarantined original identities remain available through the technical primary key.'})
   if duplicate:failures.append({'table':table,'problem':'Duplicate complete logical keys','groups':duplicate})
  if index%300==0:print('Checked native row counts/keys:',index,flush=True)
 constraints=query('SELECT k.TABLE_NAME,k.CONSTRAINT_NAME,k.COLUMN_NAME,k.REFERENCED_TABLE_SCHEMA,k.REFERENCED_TABLE_NAME,k.REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE k WHERE k.TABLE_SCHEMA=DATABASE() AND k.REFERENCED_TABLE_NAME IS NOT NULL ORDER BY k.TABLE_NAME,k.CONSTRAINT_NAME,k.ORDINAL_POSITION');groups=collections.defaultdict(list)
 for row in constraints:groups[(row['TABLE_NAME'],row['CONSTRAINT_NAME'])].append(row)
 for (table,key),parts in groups.items():
  if parts[0]['REFERENCED_TABLE_SCHEMA']!='bdk':failures.append({'table':table,'problem':'Cross-database runtime foreign key','constraint':key});continue
  target=parts[0]['REFERENCED_TABLE_NAME'];join=' AND '.join('s.'+I(p['COLUMN_NAME'])+'=t.'+I(p['REFERENCED_COLUMN_NAME']) for p in parts);present=' AND '.join('s.'+I(p['COLUMN_NAME'])+' IS NOT NULL' for p in parts)
  n=query('SELECT COUNT(*) n FROM '+I(table)+' s LEFT JOIN '+I(target)+' t ON '+join+' WHERE '+present+' AND t.'+I(parts[0]['REFERENCED_COLUMN_NAME'])+' IS NULL')[0]['n']
  if n:failures.append({'table':table,'problem':'Foreign-key orphan records','constraint':key,'rows':n})
 checks=query('SELECT t.TABLE_NAME,t.CONSTRAINT_NAME,c.CHECK_CLAUSE,t.ENFORCED FROM information_schema.TABLE_CONSTRAINTS t JOIN information_schema.CHECK_CONSTRAINTS c ON c.CONSTRAINT_SCHEMA=t.CONSTRAINT_SCHEMA AND c.CONSTRAINT_NAME=t.CONSTRAINT_NAME WHERE t.TABLE_SCHEMA=DATABASE()')
 for check in checks:
  n=query('SELECT COUNT(*) n FROM '+I(check['TABLE_NAME'])+' WHERE NOT ('+check['CHECK_CLAUSE']+')')[0]['n']
  if n or check['ENFORCED']!='YES':failures.append({'table':check['TABLE_NAME'],'problem':'Invalid/unenforced CHECK constraint','constraint':check['CONSTRAINT_NAME'],'rows':n})
 # Link hashes now reference concrete native records, not the archival row store.
 for row in query('SELECT DISTINCT source_id FROM direct_screen_links'):
  sid=row['source_id'];table=state['sourceTables'].get(sid)
  if not table:failures.append({'problem':'Unmapped direct-screen link source','source':sid});continue
  spec=d.definition(table,_refresh=False);n=query('SELECT COUNT(*) n FROM direct_screen_links l LEFT JOIN '+I(spec['sqlName'])+' t ON t.__legacy_hash=l.key_hash WHERE l.source_id=%s AND t.__legacy_hash IS NULL',[sid])[0]['n']
  if n:failures.append({'problem':'Direct-screen links without a native record','source':sid,'rows':n})
 objects=query('SELECT TABLE_NAME,TABLE_TYPE FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE()');views=[r['TABLE_NAME'] for r in objects if r['TABLE_TYPE']!='BASE TABLE'];historical=[r['TABLE_NAME'] for r in objects if r['TABLE_NAME'].startswith(('c5_','_sql_prior_')) or r['TABLE_NAME'] in ['legacy_records','cleared_legacy_records','interpreted_record_arrays','sql_table_migrations','sql_dictionary_azfield_backup','sql_dictionary_aztable_backup','preserved_text_files','retired_toolbar_frame_targets','workflow_menu_entries']]
 if views:failures.append({'problem':'Non-table objects remain in runtime database','objects':views})
 if historical:failures.append({'problem':'Historical stores remain in runtime database','objects':historical})
 from erp.db import connect
 from erp import metadata as m
 from erp.migration_policy import retired_kind
 headers={r['key_text']:r for r in m.records('AZ1001')}
 retired_live=[t for t in state['tableRows'] if t in headers and retired_kind(headers[t]) in {'inline_notes','application_trace'}]
 if retired_live:failures.append({'problem':'Archived legacy note/log tables were republished into live SQL','tables':retired_live})
 for finding in key_findings:finding['scope']='archival_business' if retired_kind(headers[finding['table']]) else 'active'
 for finding in key_findings:
  if finding['scope']=='active' and finding['rowsWithNullLogicalKey']:
   failures.append({'table':finding['table'],'problem':'Active records have incomplete logical keys','rows':finding['rowsWithNullLogicalKey']})
 archive_denied=False
 try:query('SELECT 1 FROM bdk_migration_archive_20261101.archive_manifest LIMIT 1')
 except Exception as e:
  if getattr(e,'args',[None])[0] in [1044,1142]:archive_denied=True
  else:raise
 if not archive_denied:failures.append({'problem':'Runtime database credentials can read the archive'})
 report={'passed':not failures,'mappedNativeTables':len(tables),'nativeRows':rows_total,'liveBaseTables':len(objects),'liveViews':len(views),'historicalStoresRemaining':historical,'foreignKeysChecked':len(groups),'checkConstraintsChecked':len(checks),'runtimeArchiveAccessDenied':archive_denied,'logicalKeyFindings':key_findings,'activeIncompleteKeyRows':sum(f['rowsWithNullLogicalKey'] for f in key_findings if f['scope']=='active'),'preservedNullLogicalKeyRows':sum(f['rowsWithNullLogicalKey'] for f in key_findings),'previouslyRecordedReferenceIssues':json.loads((ROOT.parent/'migration-archive.json').read_text()).get('knownReferenceIssues',{}).get('count'),'failures':failures,'tables':tables,'seconds':round(time.monotonic()-started,1)}
 (ROOT.parent/'native-data-audit.json').write_text(json.dumps(report,indent=2));print(json.dumps({k:len(v) if isinstance(v,list) else v for k,v in report.items() if k!='tables'},indent=2),flush=True)
 if failures:raise SystemExit(1)
 return report
if __name__=='__main__':audit()
