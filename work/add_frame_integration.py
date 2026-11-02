from pathlib import Path
p=Path('outputs/prototype/test_runtime.py');s=p.read_text();pos=s.index(' def test_write_origin_')
s=s[:pos]+''' def test_native_frame_fallback_and_whole_frame_draft(self):
  frame,_=request('/api/frame?screen=AA9001MASTER');self.assertFalse(frame['synthetic']);self.assertEqual(frame['header'],'AA9001TABCTL');self.assertEqual(len(frame['panels']),2)
  fallback,_=request('/api/frame?screen=HR7020TABSEC');self.assertTrue(fallback['synthetic']);self.assertEqual(fallback['header'],'HR7020TABSEC');self.assertEqual(fallback['panels'],[])
  runtime,_=request('/api/frame/evaluate',{'screen':'AA9001MASTER','key':'MASTER','event':'open'});self.assertEqual(runtime['values']['AA9001C000'],'MASTER')
  runtime['values']['AA9001A001']='Frame header test';runtime['values']['AA9001A003']='Panel test'
  changed,_=request('/api/frame/evaluate',{'screen':'AA9001MASTER','key':'MASTER','values':runtime['values'],'recordKeys':runtime['recordKeys'],'selectedPanel':frame['panels'][1]['id'],'event':'change'})
  self.assertEqual(changed['values']['AA9001A003'],'Panel test');self.assertEqual(changed['values']['AA9001A001'],'Frame header test')
  fields={f['id']:changed['values'].get(f['key'],'') for sm in frame['screens'].values() for f in sm['fields'] if not f['sensitive']}
  draft,_=request('/api/draft',{'screen':'AA9001MASTER','frame':True,'key':'MASTER','values':fields})
  try:
   saved=json.loads(query('SELECT values_json FROM prototype_drafts WHERE id=%s',(draft['id'],))[0]['values_json']);self.assertEqual(saved['AA9001TABCTL001100'],'Frame header test');self.assertEqual(saved['AA9001TAB010001000'],'Panel test')
  finally:
   with connect() as c,c.cursor() as q:q.execute('DELETE FROM prototype_drafts WHERE id=%s',(draft['id'],))
 def test_imported_metadata_defaults(self):
  runtime,_=request('/api/frame/evaluate',{'screen':'AA9011TAB000','event':'new'})
  for code in ['N001','N002','N003']:self.assertTrue(runtime['values']['AA9011'+code])

'''+s[pos:];p.write_text(s)
