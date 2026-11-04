"""Checkpoint orchestration: hold schema lock and bundle matching private journals."""
import contextlib,gzip,hashlib,io,json,runpy,sys,tempfile,unittest
from pathlib import Path
from unittest.mock import patch
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
class BackupJournalTests(unittest.TestCase):
 def test_checkpoint_bundles_journals_and_releases_schema_lock(self):
  class Cursor:
   def __init__(self):self.calls=[];self.locked=False
   def __enter__(self):return self
   def __exit__(self,*args):pass
   def execute(self,sql,args):self.calls.append(sql);self.locked='GET_LOCK' in sql
   def fetchone(self):return {'acquired':1}
  cursor=Cursor()
  class Connection:
   def __enter__(self):return self
   def __exit__(self,*args):pass
   def cursor(self):return cursor
  payload=b'-- disposable SQL checkpoint\n'
  class Process:
   def __init__(self,*args,**kwargs):
    assert cursor.locked;self.stdout=io.BytesIO(payload);self.stderr=io.BytesIO()
   def wait(self):return 0
  with tempfile.TemporaryDirectory() as output,tempfile.TemporaryDirectory() as journals:
   content=b'{"field":"AA9999A001","column":"description"}';(Path(journals)/'field-test.json').write_bytes(content)
   script=Path(__file__).with_name('backup_active_database.py')
   with patch.object(sys,'argv',[str(script),output]),patch('erp.db.config',return_value={'root_password':'disposable-test-password'}),patch('erp.db.connect',return_value=Connection()),patch('erp.db.query',return_value=[]),patch('erp.dictionary_delete.directory',return_value=Path(journals)),patch('subprocess.Popen',Process),contextlib.redirect_stdout(io.StringIO()):runpy.run_path(str(script),run_name='__main__')
   manifest=json.loads((Path(output)/'manifest.json').read_text());self.assertFalse(manifest['archiveIncluded']);self.assertEqual(gzip.decompress((Path(output)/manifest['file']).read_bytes()),payload)
   entry=manifest['schemaJournals'][0];self.assertEqual((Path(output)/entry['file']).read_bytes(),content);self.assertEqual(entry['sha256'],hashlib.sha256(content).hexdigest());self.assertEqual((Path(output)/entry['file']).stat().st_mode&0o777,0o600)
  self.assertFalse(cursor.locked);self.assertIn('GET_LOCK',cursor.calls[0]);self.assertIn('RELEASE_LOCK',cursor.calls[-1])
if __name__=='__main__':unittest.main()
