import unittest
from audit_workflo_menu_launches import literal_launch
class LiteralMenuLaunchTests(unittest.TestCase):
 def test_browser_index_and_conditions_are_literal_data(self):
  self.assertEqual(literal_launch('INTERPRET.menuBrowser("MF4317ATABLE"); // Tables')['browser'],'MF4317ATABLE')
  parsed=literal_launch('INTERPRET.menuBrowser("MF4050MASTER", "MASTER", "workOrderStatus=\'R\'");');self.assertEqual(parsed['index'],'MASTER');self.assertEqual(parsed['conditions'],"workOrderStatus='R'")
 def test_explicit_production_reference(self):
  self.assertEqual(literal_launch('SCREEN_CODE.launchBrowser("SYSTEM", "0030");')['reference'],{'group':'SYSTEM','item':'0030'})
 def test_multiple_or_conditional_or_dynamic_code_is_not_guessed(self):
  for body in ['INTERPRET.menuBrowser("MF4317ATABLE"); INTERPRET.menuBrowser("AZ1001JAVA01");','if(flag) INTERPRET.menuBrowser("MF4317ATABLE");','INTERPRET.menuBrowser(getBrowser());','doBusinessWork(); INTERPRET.menuBrowser("MF4317ATABLE");']:
   self.assertIsNone(literal_launch(body))
if __name__=='__main__':unittest.main(verbosity=2)
