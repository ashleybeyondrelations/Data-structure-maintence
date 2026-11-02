from pathlib import Path
base=Path('outputs/prototype');erp=base/'erp'
p=erp/'sql_storage.py';s=p.read_text();start=s.index('   exists=query(');end=s.index('  return _STATE',start);s=s[:start]+"   raise ValueError('The native SQL dictionary is not initialized; archival storage is never a runtime fallback.')\n"+s[end:];s=s.replace("if not spec:return 'legacy_records'+(' '+alias if alias else '')", "if not spec:raise ValueError('No metadata-derived native SQL table is mapped to source '+str(source))")
start=s.index("  regs=query('SELECT * FROM c5_migration_sources");end=s.index('  from . import metadata as m',start)
s=s[:start]+'''  spec=dictionary.definition(table);columns={c['code']:c for c in spec['columns']};owner=next((c for c in spec['primaryKey'] if 'auto_increment' in columns[c].get('extra','')),None)
  if owner:result['migration']={'identityColumn':columns[owner]['name'],'ownerField':owner,'backingTable':result['view'],'convertedFields':[c['code'] for c in spec['columns'] if c['converted']],'autoIncrement':True,'keyColumns':[columns[c]['name'] for c in spec['primaryKey']],'keyPolicyVersion':2}
'''+s[end:];s=s.replace('Journal descriptors are retained only for pre-bootstrap recovery.','Migration journals and original records are offline archive evidence only.');p.write_text(s)
p=erp/'metadata.py';s=p.read_text().replace('SELECT * FROM sources WHERE table_id', 'SELECT s.* FROM sources s JOIN sql_dictionary_tables d ON d.source_id=s.id WHERE s.table_id');start=s.index(" if r.get('strings') is None and source_id");end=s.index(' return r',start);s=s[:start]+s[end:]
start=s.index(" missing=[r['key_hash']");end=s.index(' result=[unpack(r)',start);s=s[:start]+s[end:]
start=s.index(" table_fields=records('AZ1002',prefix=table);key_count=",s.index('def schema_plan'));s=s[:start]+" raise ValueError('No metadata-derived native SQL schema exists for '+table+'. Archival projections cannot be generated.')\n";p.write_text(s)
p=erp/'beans.py';s=p.read_text();start=s.index(' else:\n  regs=query(');end=s.index(' if migration:',start);# this finds inner if migration on one line, remove whole legacy branch explicitly
old=" else:\n  regs=query('SELECT * FROM c5_migration_sources WHERE source_id=%s AND active=TRUE',(source['id'],));migration=regs[0] if regs else None\n  if migration:migration={**migration,'column_map':native.decode(migration['column_map'])}\n"
s=s.replace(old," else:raise ValueError('No metadata-derived native SQL storage exists for '+table)\n")
start=s.index(' elif current:\n  if changed:\n',s.index('def write('));end=s.index(" result={'key':key",start);s=s[:start]+" else:raise ValueError('No native SQL record storage is configured.')\n"+s[end:];p.write_text(s)
p=erp/'native_schema.py';s=p.read_text();start=s.index(" rows=query('SELECT backing_table,column_map");end=s.index('\ndef literal(',start);s=s[:start]+" raise ValueError('Foreign table has no metadata-derived native SQL mapping: '+table)\n"+s[end:];p.write_text(s)
p=base/'register_native.py';s=p.read_text();s=s.replace(" registry={r['backing_table']:r for r in query('SELECT * FROM c5_migration_sources')};catalog=", " catalog=")
start=s.index('  elif target in registry:');end=s.index('  elif target in catalog',start);s=s[:start]+s[end:]
s=s.replace(";self.regs={r['source_id']:r for r in query('SELECT * FROM c5_migration_sources')}", '')
start=s.index('  if stored:\n   if not old:');end=s.index('  if stored:\n   definitions=',start);s=s[:start]+"  if not stored:raise ValueError('Metadata registration requires a native SQL table: '+table)\n  if not old:self.added[table]+=1\n"+s[end:]
start=s.index("  reg=self.regs[source['id']]");end=s.index(' def record(',start);s=s[:start]+s[end:]
start=s.index('   else:\n    self.q.execute(\'UPDATE sources');end=s.index('   transitions.append',start);s=s[:start]+"   else:raise ValueError('Metadata registration requires native SQL storage.')\n"+s[end:];p.write_text(s)
p=erp/'query_adapters.py';s=p.read_text();start=s.index('   return f"(SELECT b.key_text');end=s.index("  sql=source(self.table",start);s=s[:start]+"   raise Unsupported('No metadata-derived native SQL storage is available for '+table+'.')\n"+s[end:];p.write_text(s)
p=erp/'embedded.py';s=p.read_text();s=s.replace("rows=m.query('SELECT r.key_text FROM '+(m.record_sql(plan['source']['id'],'r') if plan.get('source') else 'legacy_records r')", "rows=m.query('SELECT r.key_text FROM '+m.record_sql(plan['source']['id'],'r')");p.write_text(s)
