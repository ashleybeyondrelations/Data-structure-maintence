import unittest
from server import allowed_origin
class LanOriginTests(unittest.TestCase):
 def test_browser_origin_matches_the_address_used_for_access(self):
  for host in ['10.67.24.47:8766','127.0.0.1:8766','localhost:8766','erp.local:8766']:
   self.assertTrue(allowed_origin('http://'+host,host))
  self.assertTrue(allowed_origin('https://erp.example','erp.example'))
  self.assertTrue(allowed_origin(None,'10.67.24.47:8766'))
 def test_cross_origin_and_non_origin_values_are_rejected(self):
  for origin in ['http://evil.example','http://10.67.24.47:9999','null','file://10.67.24.47:8766','http://user@10.67.24.47:8766','http://10.67.24.47:8766/path']:
   self.assertFalse(allowed_origin(origin,'10.67.24.47:8766'))
