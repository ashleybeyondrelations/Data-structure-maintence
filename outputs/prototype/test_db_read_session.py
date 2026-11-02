import unittest
from unittest.mock import MagicMock,patch
from erp import db
class ReadSessionTests(unittest.TestCase):
 def test_nested_reads_share_one_connection_and_release_it(self):
  connection=MagicMock();connection.cursor.return_value.__enter__.return_value.fetchall.return_value=[{'ok':1}]
  with patch.object(db,'connect',return_value=connection) as connect:
   with db.read_session():
    self.assertEqual(db.query('SELECT 1'),[{'ok':1}])
    with db.read_session():db.query('SELECT 2')
    self.assertIs(db._READ_SESSION.get(),connection)
   self.assertIsNone(db._READ_SESSION.get());connect.assert_called_once_with();connection.close.assert_called_once_with()
 def test_exception_releases_connection_without_leaking_context(self):
  connection=MagicMock()
  with patch.object(db,'connect',return_value=connection):
   with self.assertRaises(ValueError):
    with db.read_session():raise ValueError('fixture')
  self.assertIsNone(db._READ_SESSION.get());connection.close.assert_called_once_with()
 def test_explicit_writer_connection_is_not_borrowed(self):
  reader=MagicMock();writer=MagicMock()
  with patch.object(db,'connect',side_effect=[reader,writer]) as connect:
   with db.read_session():
    self.assertIs(db.connect(),writer);self.assertIs(db._READ_SESSION.get(),reader)
   self.assertEqual(connect.call_count,2);writer.close.assert_not_called()

 def test_threads_do_not_share_borrowed_connections(self):
  import threading
  from concurrent.futures import ThreadPoolExecutor
  barrier=threading.Barrier(2)
  def run():
   with db.read_session():
    connection=db._READ_SESSION.get();barrier.wait(timeout=5);return connection
  with patch.object(db,'connect',side_effect=lambda:MagicMock()):
   with ThreadPoolExecutor(max_workers=2) as pool:
    first=pool.submit(run);second=pool.submit(run);self.assertIsNot(first.result(),second.result())
  self.assertIsNone(db._READ_SESSION.get())
