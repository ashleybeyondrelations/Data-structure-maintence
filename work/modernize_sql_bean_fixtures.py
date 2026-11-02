from pathlib import Path
p=Path('outputs/prototype/test_sql_beans.py');s=p.read_text().replace('from erp import beans,metadata as m,native,frames,lifecycle','from erp import beans,metadata as m,native,frames,lifecycle,sql_storage')
s=s.replace("  records=lambda t", "  self.storage_signature=None;self.original_storage=sql_storage.definition\n  records=lambda t")
s=s.replace("patch('erp.dictionary_schema.require_current')]", "patch('erp.dictionary_schema.require_current'),patch.object(sql_storage,'definition',side_effect=self.storage)]")
s=s.replace("   q.execute('DELETE FROM c5_migration_sources WHERE source_id=%s',(self.sid,));q.execute('DELETE FROM legacy_records WHERE source_id=%s',(self.sid,));q.execute('DELETE FROM sources WHERE id=%s',(self.sid,))", "   q.execute('DELETE FROM sources WHERE id=%s',(self.sid,))")
start=s.index(' def save(self,key,');s=s[:start]+''' def storage(self,sid):
  if int(sid)!=self.sid:return self.original_storage(sid)
  signature=[(d['key_text'],d['strings'][2],d['strings'][3],d['strings'][17:19],d['numbers'][2:5]) for d in self.fields]
  keys=[d for d in self.fields if d['key_text'][6]=='C'];auto=len(keys)==1 and keys[0]['strings'][2]=='C5';columns={};converted=[]
  for d in self.fields:
   code=d['key_text'][6:];binding=m.slot(d['key_text'],d);related=''.join(d['strings'][17:19])==self.table
   if related:d['strings'][3]='parentId'
   typ='bigint unsigned' if auto and code.startswith('C') or related else 'bigint' if d['strings'][2]=='C5' else 'varchar('+str(int(d['numbers'][2]))+')'
   columns[code]={'column':d['strings'][3],'binding':binding,'sqlType':typ}
   if d['strings'][2]=='C5' or related:converted.append(code)
  if self.storage_signature!=signature:
   with connect() as db,db.cursor() as q:
    q.execute('DROP TABLE IF EXISTS '+native.ident(self.name))
    definitions=['__legacy_hash BINARY(32) PRIMARY KEY',"__legacy_key TEXT NOT NULL DEFAULT ('')",'_legacy_key TEXT','_legacy_key_hex TEXT','_bdk_strings JSON','_bdk_numbers JSON','_bdk_converted JSON','_bdk_description VARCHAR(512)','_bdk_interpreted BOOLEAN DEFAULT FALSE']
    for code,c in columns.items():definitions.append(native.ident(c['column'])+' '+c['sqlType']+(' NOT NULL AUTO_INCREMENT UNIQUE' if auto and code==keys[0]['key_text'][6:] else ' NULL'))
    if any(''.join(d['strings'][17:19])==self.table for d in self.fields):definitions.append('FOREIGN KEY(parentId) REFERENCES '+native.ident(self.name)+'('+native.ident(columns[keys[0]['key_text'][6:]]['column'])+')')
    q.execute('CREATE TABLE '+native.ident(self.name)+' ('+','.join(definitions)+')')
   # The related column rename is part of the fixture's declared physical schema.
   self.storage_signature=[(d['key_text'],d['strings'][2],d['strings'][3],d['strings'][17:19],d['numbers'][2:5]) for d in self.fields]
  return {'source':self.sid,'table':self.table,'sqlName':self.name,'fields':columns,'converted':converted,'nativeAutoKey':auto,'sqlLifecycleInstalled':False}
'''+s[start:]
s=s.replace("q.execute('UPDATE legacy_records SET raw_record=%s WHERE source_id=%s AND key_text=%s',(b'original-import-bytes',self.sid,'NEW'))", "q.execute('UPDATE '+native.ident(self.name)+\" SET _bdk_strings=JSON_SET(_bdk_strings,'$[5]',%s) WHERE __legacy_key=%s\",('undeclared payload','NEW'))")
s=s.replace("self.assertEqual(row['raw_record'],b'original-import-bytes')", "self.assertEqual(row['strings'][5],'undeclared payload')")
s=s.replace("self.assertEqual(query('SELECT row_count FROM sources WHERE id=%s',(self.sid,))[0]['row_count'],1)", "self.assertEqual(query('SELECT COUNT(*) n FROM '+native.ident(self.name))[0]['n'],1)")
# The allocator/reference fixtures now use the same physical table as the records.
for method in ['test_auto_increment_allocates_only_at_save_and_syncs_projection','test_self_reference_uses_converted_sql_identity_and_rejects_missing_parent']:
 start=s.index(' def '+method);create=s.index('  with connect() as db,db.cursor() as q:',start);end=s.index('\n  p=beans.definition',create) if method.startswith('test_auto') else s.index('\n  parent=self.save',create)
 s=s[:create]+s[end:]
s=s.replace("   q.execute('UPDATE legacy_records SET key_hash=%s,key_text=%s WHERE source_id=%s',(digest,'0000010',self.sid))\n",'')
s=s.replace("self.assertFalse(query('SELECT key_text FROM legacy_records WHERE source_id=%s',(self.sid,)))", "self.assertFalse(query('SELECT __legacy_key FROM '+native.ident(self.name)))")
p.write_text(s)
