import unittest
from erp import layout
class LayoutTests(unittest.TestCase):
 def test_geometry_and_independent_label(self):
  r={'numbers':[0]*80,'strings':['']*70};r['numbers'][1:10]=[20,3,40,62,3,20,11,3,7];r['numbers'][15]=1;r['numbers'][61]=1
  p=layout.field(r)
  self.assertEqual(p['data']['x'],160);self.assertEqual(p['data']['y'],57)
  self.assertEqual(p['label']['x'],88);self.assertTrue(p['label']['hidden']);self.assertTrue(p['unpinned'])
 def test_panes_and_extent(self):
  r={'key_text':'pane','strings':['','','','Contact'],'numbers':[1,98,2,6]+[0]*17};r['numbers'][16]=1
  p=layout.screen([r],[])
  self.assertEqual(p['panels'][0]['width'],784);self.assertEqual(p['panels'][0]['y'],38)
 def test_optional_metadata(self):
  self.assertEqual(layout.field({})['data']['fontSize'],13)
  self.assertEqual(layout.screen([],[])['mode'],'java-desktop')
 def test_styles_are_resolved_without_java_execution(self):
  r={'strings':['']*70};r['strings'][50]='TAHOMA';r['strings'][52]='RED'
  f={'placement':layout.field(r)}
  layout.styles([f],[r],{'AZ1070':{'TAHOMA':{'strings':['','','','Tahoma']}},'AZ1066':{'RED':{'numbers':[255,0,0]}}})
  self.assertEqual(f['placement']['label']['fontFace'],'Tahoma');self.assertEqual(f['placement']['label']['color'],'rgb(255,0,0)')
